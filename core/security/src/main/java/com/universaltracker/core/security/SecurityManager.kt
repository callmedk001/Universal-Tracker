package com.universaltracker.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

enum class BiometricStatus {
    AVAILABLE,
    NONE_ENROLLED,
    NO_HARDWARE,
    UNAVAILABLE,
}

sealed interface PinVerifyResult {
    data object Success : PinVerifyResult
    data class Incorrect(val attemptsRemaining: Int) : PinVerifyResult
    data class LockedOut(val secondsRemaining: Int) : PinVerifyResult
}

/**
 * Handles native AndroidX BiometricPrompt, PBKDF2WithHmacSHA256 PIN hashing & rate limiting
 * in EncryptedSharedPreferences, 24-char Recovery Key, and client-side AES-256-GCM encryption.
 */
@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val random = SecureRandom()

    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    // ---- App Lock & Biometrics ----

    fun isAppLockEnabled(): Boolean = encryptedPrefs.getBoolean(KEY_APP_LOCK, false)

    fun setAppLockEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_APP_LOCK, enabled).apply()
    }

    fun isBiometricEnabled(): Boolean = encryptedPrefs.getBoolean(KEY_BIOMETRIC, false)

    fun setBiometricEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
    }

    fun getBiometricStatus(): BiometricStatus {
        val manager = BiometricManager.from(context)
        return when (
            manager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK,
            )
        ) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NONE_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> BiometricStatus.NO_HARDWARE
            else -> BiometricStatus.UNAVAILABLE
        }
    }

    fun canAuthenticateBiometric(): Boolean = getBiometricStatus() == BiometricStatus.AVAILABLE

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Unlock Universal Tracker",
        subtitle: String = "Verify your fingerprint or biometric",
        negativeButtonText: String = "Use PIN instead",
        onSuccess: () -> Unit,
        onFallbackToPin: (reason: String?) -> Unit,
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                resetPinFailures()
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                val reason = when (errorCode) {
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> null
                    BiometricPrompt.ERROR_LOCKOUT -> "Too many biometric attempts. Use your PIN."
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> "Biometric is locked. Unlock using your PIN."
                    BiometricPrompt.ERROR_NO_BIOMETRICS -> "No biometric enrolled. Use your PIN."
                    else -> errString.toString()
                }
                onFallbackToPin(reason)
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK,
            )
            .build()
        prompt.authenticate(info)
    }

    // ---- PIN (PBKDF2WithHmacSHA256, 120k iterations + Rate Limiting) ----

    fun hasPin(): Boolean = encryptedPrefs.contains(KEY_PIN_HASH)

    fun setPin(pin: String) {
        require(pin.length in 4..6 && pin.all(Char::isDigit)) { "PIN must be 4 to 6 digits." }
        val salt = ByteArray(16).also(random::nextBytes)
        val hash = derivePinHash(pin, salt)
        encryptedPrefs.edit()
            .putString(KEY_PIN_SALT, salt.toHex())
            .putString(KEY_PIN_HASH, hash.toHex())
            .putInt(KEY_PIN_ALGO, 2)
            .apply()
        resetPinFailures()
    }

    fun verifyPin(pin: String): Boolean = verifyPinWithRateLimit(pin) is PinVerifyResult.Success

    fun verifyPinWithRateLimit(pin: String): PinVerifyResult {
        val now = System.currentTimeMillis()
        val lockedUntil = encryptedPrefs.getLong(KEY_PIN_LOCKED_UNTIL, 0L)
        if (now < lockedUntil) {
            val sec = ((lockedUntil - now) / 1000L).toInt().coerceAtLeast(1)
            return PinVerifyResult.LockedOut(sec)
        }

        val saltHex = encryptedPrefs.getString(KEY_PIN_SALT, null) ?: return PinVerifyResult.Incorrect(MAX_PIN_ATTEMPTS)
        val expectedHashHex = encryptedPrefs.getString(KEY_PIN_HASH, null) ?: return PinVerifyResult.Incorrect(MAX_PIN_ATTEMPTS)
        val algo = encryptedPrefs.getInt(KEY_PIN_ALGO, 1)

        val computedBytes = if (algo >= 2) {
            derivePinHash(pin, saltHex.fromHex())
        } else {
            MessageDigest.getInstance("SHA-256").digest(saltHex.fromHex() + pin.toByteArray(Charsets.UTF_8))
        }
        val computedHex = computedBytes.toHex()
        val matches = MessageDigest.isEqual(
            computedHex.toByteArray(Charsets.US_ASCII),
            expectedHashHex.toByteArray(Charsets.US_ASCII),
        )

        if (matches) {
            if (algo < 2) setPin(pin) else resetPinFailures()
            return PinVerifyResult.Success
        }

        val failures = encryptedPrefs.getInt(KEY_PIN_FAILURES, 0) + 1
        return if (failures >= MAX_PIN_ATTEMPTS) {
            val until = now + LOCKOUT_MS
            encryptedPrefs.edit()
                .putInt(KEY_PIN_FAILURES, 0)
                .putLong(KEY_PIN_LOCKED_UNTIL, until)
                .apply()
            PinVerifyResult.LockedOut((LOCKOUT_MS / 1000L).toInt())
        } else {
            encryptedPrefs.edit().putInt(KEY_PIN_FAILURES, failures).apply()
            PinVerifyResult.Incorrect(MAX_PIN_ATTEMPTS - failures)
        }
    }

    private fun resetPinFailures() {
        encryptedPrefs.edit()
            .putInt(KEY_PIN_FAILURES, 0)
            .putLong(KEY_PIN_LOCKED_UNTIL, 0L)
            .apply()
    }

    private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    // ---- 24-Char Recovery Key & Client-Side AES-256-GCM ----

    fun getOrCreateRecoveryKey(): String {
        val existing = encryptedPrefs.getString(KEY_RECOVERY_KEY, null)
        if (existing != null) return existing
        val generated = generateRecoveryKey()
        encryptedPrefs.edit().putString(KEY_RECOVERY_KEY, generated).apply()
        return generated
    }

    fun generateRecoveryKey(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).joinToString("-") {
            (1..4).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        }
    }

    fun encryptForCloud(plaintext: ByteArray, recoveryKey: String = getOrCreateRecoveryKey()): ByteArray {
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val key = deriveAesKey(recoveryKey, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(plaintext)
        return ByteBuffer.allocate(salt.size + iv.size + ciphertext.size)
            .put(salt)
            .put(iv)
            .put(ciphertext)
            .array()
    }

    fun decryptFromCloud(payload: ByteArray, recoveryKey: String = getOrCreateRecoveryKey()): ByteArray {
        require(payload.size > 28) { "Encrypted payload is invalid or truncated." }
        val buffer = ByteBuffer.wrap(payload)
        val salt = ByteArray(16).also(buffer::get)
        val iv = ByteArray(12).also(buffer::get)
        val ciphertext = ByteArray(buffer.remaining()).also(buffer::get)
        val key = deriveAesKey(recoveryKey, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return cipher.doFinal(ciphertext)
    }

    fun wipeAllSecurityData() {
        encryptedPrefs.edit().clear().apply()
    }

    fun getProfileEmail(): String = encryptedPrefs.getString(KEY_PROFILE_EMAIL, "").orEmpty()

    fun setProfileEmail(email: String) {
        encryptedPrefs.edit().putString(KEY_PROFILE_EMAIL, email).apply()
    }

    private fun deriveAesKey(recoveryKey: String, salt: ByteArray): SecretKeySpec {
        val normalized = recoveryKey.replace("-", "").trim()
        val spec = PBEKeySpec(normalized.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val secret = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec)
        return SecretKeySpec(secret.encoded, "AES")
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    companion object {
        private const val PREFS_FILE = "ut_security_prefs"
        private const val KEY_APP_LOCK = "app_lock_enabled"
        private const val KEY_BIOMETRIC = "biometric_enabled"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_ALGO = "pin_algo_version"
        private const val KEY_PIN_FAILURES = "pin_failures"
        private const val KEY_PIN_LOCKED_UNTIL = "pin_locked_until_ms"
        private const val KEY_RECOVERY_KEY = "recovery_key"
        private const val KEY_PROFILE_EMAIL = "profile_email"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val MAX_PIN_ATTEMPTS = 5
        private const val LOCKOUT_MS = 30_000L
    }
}
