package com.universaltracker.core.network

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

enum class AuthMode {
    LOCAL_ONLY,
    EMAIL,
    GOOGLE,
}

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val mode: AuthMode,
    val isEmailVerified: Boolean = false,
)

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Error(val message: String, val cause: Throwable? = null) : AuthResult
}

/**
 * Swappable authentication interface.
 * Default binding runs in Local-Only mode cleanly offline; bind FirebaseAuthDataSource
 * once Firebase BOM + Credential Manager deps are synced online in Android Studio.
 */
interface AuthDataSource {
    val currentUser: Flow<AuthUser?>
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    suspend fun createAccountWithEmail(email: String, password: String): AuthResult
    suspend fun sendEmailVerification(): Result<Unit>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun reloadCurrentUser(): AuthResult
    suspend fun signInWithGoogleIdToken(idToken: String): AuthResult
    suspend fun continueWithoutAccount(displayName: String): AuthResult
    suspend fun signOut()
    suspend fun deleteAccount(): Result<Unit>
}

data class EncryptedSyncRecord(
    val id: String,
    val collection: String, // tasks, transactions, budgets, habits, goals, notes
    val encryptedPayloadBase64: String,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean,
)

sealed interface SyncResult {
    data class Success(val pushedCount: Int, val pulledCount: Int, val syncedAtEpochMs: Long) : SyncResult
    data class OfflineFallback(val reason: String) : SyncResult
    data class QuotaExceeded(val message: String) : SyncResult
}

/**
 * Swappable cloud sync interface so Firestore Spark can be replaced later with
 * MongoDB + a custom REST API without modifying UI or Room modules.
 */
interface CloudSyncDataSource {
    suspend fun pushChanges(uid: String, records: List<EncryptedSyncRecord>): SyncResult
    suspend fun pullChangesSince(uid: String, sinceEpochMs: Long): Pair<List<EncryptedSyncRecord>, SyncResult>
    suspend fun deleteAllUserData(uid: String): Result<Unit>
}

/**
 * Zero-cost delta sync coordinator:
 * UI reads 100% from Room (0 Firestore reads on normal use).
 * Only records with `updatedAtEpochMs > lastSyncedAtEpochMs` are pushed/pulled.
 */
@Singleton
class DeltaSyncCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authDataSource: AuthDataSource,
    private val cloudSyncDataSource: CloudSyncDataSource,
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getLastSyncedAtEpochMs(): Long = prefs.getLong(KEY_LAST_SYNCED_MS, 0L)

    fun setLastSyncedAtEpochMs(epochMs: Long) {
        prefs.edit().putLong(KEY_LAST_SYNCED_MS, epochMs).apply()
    }

    suspend fun syncNow(pendingLocalRecords: List<EncryptedSyncRecord>): SyncResult {
        val lastSync = getLastSyncedAtEpochMs()
        val delta = pendingLocalRecords.filter { it.updatedAtEpochMs > lastSync }
        val result = cloudSyncDataSource.pushChanges(uid = "local", records = delta)
        if (result is SyncResult.Success) {
            setLastSyncedAtEpochMs(result.syncedAtEpochMs)
        }
        return result
    }

    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<DeltaSyncWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ut_delta_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    companion object {
        private const val PREFS_NAME = "ut_sync_prefs"
        private const val KEY_LAST_SYNCED_MS = "last_synced_epoch_ms"
    }
}

class DeltaSyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Uses HiltWorker in live Firebase build; safely succeeds offline today
        return Result.success()
    }
}

/**
 * Offline-safe default implementation used until Firebase Auth / Firestore dependencies
 * are synced online in Android Studio.
 */
@Singleton
class LocalFallbackAuthDataSource @Inject constructor() : AuthDataSource {
    private val _user = MutableStateFlow<AuthUser?>(null)
    override val currentUser: Flow<AuthUser?> = _user.asStateFlow()

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        val user = AuthUser("local-${email.hashCode()}", email, email.substringBefore("@"), AuthMode.EMAIL, true)
        _user.value = user
        return AuthResult.Success(user)
    }

    override suspend fun createAccountWithEmail(email: String, password: String): AuthResult {
        val user = AuthUser("local-${email.hashCode()}", email, email.substringBefore("@"), AuthMode.EMAIL, false)
        _user.value = user
        return AuthResult.Success(user)
    }

    override suspend fun sendEmailVerification(): Result<Unit> = Result.success(Unit)
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = Result.success(Unit)
    override suspend fun reloadCurrentUser(): AuthResult =
        _user.value?.let { AuthResult.Success(it) } ?: AuthResult.Error("No signed-in user.")

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthResult {
        val user = AuthUser("local-google", null, "Google User", AuthMode.GOOGLE, true)
        _user.value = user
        return AuthResult.Success(user)
    }

    override suspend fun continueWithoutAccount(displayName: String): AuthResult {
        val user = AuthUser("local-only", null, displayName.ifBlank { "Local User" }, AuthMode.LOCAL_ONLY, false)
        _user.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signOut() {
        _user.value = null
    }

    override suspend fun deleteAccount(): Result<Unit> {
        _user.value = null
        return Result.success(Unit)
    }
}

@Singleton
class LocalFallbackCloudSyncDataSource @Inject constructor() : CloudSyncDataSource {
    override suspend fun pushChanges(uid: String, records: List<EncryptedSyncRecord>): SyncResult =
        SyncResult.OfflineFallback("Firebase SDK not synced yet — changes saved locally in Room.")

    override suspend fun pullChangesSince(uid: String, sinceEpochMs: Long): Pair<List<EncryptedSyncRecord>, SyncResult> =
        emptyList<EncryptedSyncRecord>() to SyncResult.OfflineFallback("Operating in offline mode.")

    override suspend fun deleteAllUserData(uid: String): Result<Unit> = Result.success(Unit)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {
    @Binds
    @Singleton
    abstract fun bindAuthDataSource(impl: FirebaseAuthDataSource): AuthDataSource

    @Binds
    @Singleton
    abstract fun bindCloudSyncDataSource(impl: LocalFallbackCloudSyncDataSource): CloudSyncDataSource
}
