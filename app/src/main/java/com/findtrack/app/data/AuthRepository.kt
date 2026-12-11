package com.findtrack.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

/** Result of a sign-in or sign-up step. The app is local-only, so no account is ever created. */
sealed interface AuthOutcome {
    data object SignedIn : AuthOutcome
    data object CodeSent : AuthOutcome
    data class Failed(val message: String) : AuthOutcome
}

/** Result of an account deletion request. */
data class DeleteResult(val ok: Boolean, val message: String? = null)

/**
 * Local-only repository. There are no accounts and no cloud sync:
 * all user data stays on this phone. Every sign-in/up call fails so the UI
 * falls back to the offline path.
 */
class AuthRepository(private val context: Context) {

    val configured: Boolean = false
    val cloudConfigured: Boolean = false

    fun initialize() {
    }

    val ready: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

    val user: StateFlow<Nothing?> = MutableStateFlow<Nothing?>(null).asStateFlow()

    val emailFlow: Flow<String?> = flow { emit(null) }

    val email: String? get() = null

    suspend fun signUp(email: String, password: String): AuthOutcome =
        AuthOutcome.Failed("Sign-in is not set up in this build.")

    suspend fun verifyEmailCode(code: String): AuthOutcome =
        AuthOutcome.Failed("Start the sign-up again.")

    suspend fun resendCode(): AuthOutcome =
        AuthOutcome.Failed("Start the sign-up again.")

    suspend fun signIn(email: String, password: String): AuthOutcome =
        AuthOutcome.Failed("Sign-in is not set up in this build.")

    suspend fun signOut() = Unit

    suspend fun deleteAccount(): DeleteResult =
        DeleteResult(false, "Sign-in is not set up in this build.")

    private suspend fun activate(sessionId: String?) {
    }

    private companion object {
        const val NOT_SET_UP = "Sign-in is not set up in this build."
        const val NETWORK_ERROR = "No connection. Check your network and try again."
    }
}
