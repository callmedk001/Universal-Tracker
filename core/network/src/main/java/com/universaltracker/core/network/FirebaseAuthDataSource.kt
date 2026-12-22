package com.universaltracker.core.network

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Genuine Firebase Authentication implementation supporting:
 * - Google Sign-In via Android Credential Manager ID token
 * - Email/Password sign-in & registration
 * - Built-in Firebase Email Verification link
 * - Password reset email
 * - Local-only mode fallback
 * - Sign-out & Account deletion
 */
@Singleton
class FirebaseAuthDataSource @Inject constructor() : AuthDataSource {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toAuthUser())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        return runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign-in succeeded but user was null.")
            AuthResult.Success(user.toAuthUser(AuthMode.EMAIL))
        }.getOrElse { ex ->
            AuthResult.Error(ex.localizedMessage ?: "Email sign-in failed.", ex)
        }
    }

    override suspend fun createAccountWithEmail(email: String, password: String): AuthResult {
        return runCatching {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Account creation succeeded but user was null.")
            // Automatically send free built-in Firebase email verification link
            runCatching { user.sendEmailVerification().await() }
            AuthResult.Success(user.toAuthUser(AuthMode.EMAIL))
        }.getOrElse { ex ->
            AuthResult.Error(ex.localizedMessage ?: "Could not create account.", ex)
        }
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return runCatching {
            val user = auth.currentUser ?: error("No signed-in user.")
            user.sendEmailVerification().await()
            Unit
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return runCatching {
            auth.sendPasswordResetEmail(email.trim()).await()
            Unit
        }
    }

    override suspend fun reloadCurrentUser(): AuthResult {
        return runCatching {
            val user = auth.currentUser ?: error("No signed-in user.")
            user.reload().await()
            AuthResult.Success(user.toAuthUser())
        }.getOrElse { ex ->
            AuthResult.Error(ex.localizedMessage ?: "Could not refresh account status.", ex)
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthResult {
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: error("Google sign-in succeeded but user was null.")
            AuthResult.Success(user.toAuthUser(AuthMode.GOOGLE))
        }.getOrElse { ex ->
            AuthResult.Error(ex.localizedMessage ?: "Google sign-in failed.", ex)
        }
    }

    override suspend fun continueWithoutAccount(displayName: String): AuthResult {
        return AuthResult.Success(
            AuthUser(
                uid = "local-only",
                email = null,
                displayName = displayName.ifBlank { "Friend" },
                mode = AuthMode.LOCAL_ONLY,
                isEmailVerified = false,
            ),
        )
    }

    override suspend fun signOut() {
        runCatching { auth.signOut() }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return runCatching {
            auth.currentUser?.delete()?.await()
            Unit
        }
    }

    private fun FirebaseUser.toAuthUser(overrideMode: AuthMode? = null): AuthUser {
        val detectedMode = overrideMode ?: if (providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) {
            AuthMode.GOOGLE
        } else {
            AuthMode.EMAIL
        }
        return AuthUser(
            uid = uid,
            email = email,
            displayName = displayName,
            mode = detectedMode,
            isEmailVerified = isEmailVerified,
        )
    }
}
