package com.findtrack.app.data

import android.content.Context
import com.clerk.api.Clerk
import com.clerk.api.network.model.error.ClerkErrorResponse
import com.clerk.api.network.serialization.ClerkResult
import com.clerk.api.network.serialization.errorMessage
import com.clerk.api.signup.SignUp
import com.clerk.api.signup.attemptVerification
import com.clerk.api.signup.prepareVerification
import com.clerk.api.user.User
import com.clerk.api.user.delete
import com.findtrack.app.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/** Result of one step in the sign-in or sign-up flow. */
sealed interface AuthOutcome {
    /** The user is signed in; a session is active. */
    data object SignedIn : AuthOutcome

    /** Clerk sent a code to the email; ask the user for it. */
    data object CodeSent : AuthOutcome

    /** The step failed. [message] is safe to show to the user. */
    data class Failed(val message: String) : AuthOutcome
}

/** Result of an account deletion request. */
data class DeleteResult(val ok: Boolean, val message: String? = null)

/**
 * Clerk account handling: email + password sign-up with an email code, and
 * sign-in with email + password.
 *
 * The publishable key comes from local.properties (clerk.publishable.key) and
 * is baked into BuildConfig. With no key the repository stays inert, so builds
 * without a Clerk app keep working in offline mode.
 */
class AuthRepository(private val context: Context) {

    val configured: Boolean = BuildConfig.CLERK_PUBLISHABLE_KEY.isNotBlank()

    /** True when a Convex deployment URL is set too, so cloud sync can run. */
    val cloudConfigured: Boolean = BuildConfig.CONVEX_DEPLOYMENT_URL.isNotBlank()

    /** Starts the Clerk SDK once per process. Safe to call when not configured. */
    fun initialize() {
        if (!configured) return
        runCatching { Clerk.initialize(context, BuildConfig.CLERK_PUBLISHABLE_KEY) }
    }

    /** False until Clerk has loaded the cached session. */
    val ready: StateFlow<Boolean> get() = Clerk.isInitialized

    /** The signed-in user, or null. */
    val user: StateFlow<User?> get() = Clerk.userFlow

    /** Primary email of the signed-in user, or null. */
    val emailFlow: Flow<String?> = Clerk.userFlow.map { user ->
        user?.primaryEmailAddress?.emailAddress
    }

    val email: String? get() = Clerk.user?.primaryEmailAddress?.emailAddress

    suspend fun signUp(email: String, password: String): AuthOutcome {
        if (!configured) return AuthOutcome.Failed(NOT_SET_UP)
        return try {
            when (
                val result = Clerk.auth.signUp {
                    this.email = email
                    this.password = password
                }
            ) {
                is ClerkResult.Success -> {
                    val signUp = result.value
                    if (signUp.status == SignUp.Status.COMPLETE) {
                        activate(signUp.createdSessionId)
                        AuthOutcome.SignedIn
                    } else {
                        sendEmailCode(signUp)
                    }
                }

                is ClerkResult.Failure -> AuthOutcome.Failed(result.userMessage())
            }
        } catch (t: Throwable) {
            AuthOutcome.Failed(t.message ?: NETWORK_ERROR)
        }
    }

    suspend fun verifyEmailCode(code: String): AuthOutcome {
        if (!configured) return AuthOutcome.Failed(NOT_SET_UP)
        val signUp = Clerk.auth.currentSignUp
            ?: return AuthOutcome.Failed("Start the sign-up again.")
        return try {
            when (
                val result = signUp.attemptVerification(
                    SignUp.AttemptVerificationParams.EmailCode(code.trim())
                )
            ) {
                is ClerkResult.Success -> {
                    val done = result.value
                    activate(done.createdSessionId)
                    if (done.createdSessionId != null || Clerk.user != null) {
                        AuthOutcome.SignedIn
                    } else {
                        AuthOutcome.Failed("That code did not work. Try again.")
                    }
                }

                is ClerkResult.Failure -> AuthOutcome.Failed(result.userMessage())
            }
        } catch (t: Throwable) {
            AuthOutcome.Failed(t.message ?: NETWORK_ERROR)
        }
    }

    suspend fun resendCode(): AuthOutcome {
        if (!configured) return AuthOutcome.Failed(NOT_SET_UP)
        val signUp = Clerk.auth.currentSignUp
            ?: return AuthOutcome.Failed("Start the sign-up again.")
        return try {
            when (
                val result = signUp.prepareVerification(
                    SignUp.PrepareVerificationParams.Strategy.EmailCode()
                )
            ) {
                is ClerkResult.Success -> AuthOutcome.CodeSent
                is ClerkResult.Failure -> AuthOutcome.Failed(result.userMessage())
            }
        } catch (t: Throwable) {
            AuthOutcome.Failed(t.message ?: NETWORK_ERROR)
        }
    }

    suspend fun signIn(email: String, password: String): AuthOutcome {
        if (!configured) return AuthOutcome.Failed(NOT_SET_UP)
        return try {
            when (
                val result = Clerk.auth.signInWithPassword {
                    this.identifier = email
                    this.password = password
                }
            ) {
                is ClerkResult.Success -> {
                    val signIn = result.value
                    if (signIn.status == com.clerk.api.signin.SignIn.Status.COMPLETE) {
                        activate(signIn.createdSessionId)
                        AuthOutcome.SignedIn
                    } else {
                        AuthOutcome.Failed("This account needs another step. Finish it in the browser.")
                    }
                }

                is ClerkResult.Failure -> AuthOutcome.Failed(result.userMessage())
            }
        } catch (t: Throwable) {
            AuthOutcome.Failed(t.message ?: NETWORK_ERROR)
        }
    }

    suspend fun signOut() {
        if (!configured) return
        runCatching { Clerk.auth.signOut() }
    }

    /**
     * Deletes the signed-in Clerk account. Store rules need this inside the app,
     * so a user never has to write an email to remove the account.
     *
     * The cloud rows are removed by the caller before this call, because the
     * session is no longer valid after the account is gone.
     */
    suspend fun deleteAccount(): DeleteResult {
        if (!configured) return DeleteResult(false, NOT_SET_UP)
        val user = Clerk.user ?: return DeleteResult(false, "Sign in first.")
        return try {
            when (val result = user.delete()) {
                is ClerkResult.Success -> {
                    runCatching { Clerk.auth.signOut() }
                    DeleteResult(true)
                }

                is ClerkResult.Failure -> DeleteResult(false, result.userMessage())
            }
        } catch (t: Throwable) {
            DeleteResult(false, t.message ?: NETWORK_ERROR)
        }
    }

    /** Activates the new session so [user] updates at once. */
    private suspend fun activate(sessionId: String?) {
        if (sessionId == null) return
        runCatching { Clerk.auth.setActive(sessionId = sessionId) }
    }

    private suspend fun sendEmailCode(signUp: SignUp): AuthOutcome = try {
        when (
            val result = signUp.prepareVerification(
                SignUp.PrepareVerificationParams.Strategy.EmailCode()
            )
        ) {
            is ClerkResult.Success -> AuthOutcome.CodeSent
            is ClerkResult.Failure -> AuthOutcome.Failed(result.userMessage())
        }
    } catch (t: Throwable) {
        AuthOutcome.Failed(t.message ?: NETWORK_ERROR)
    }

    private fun ClerkResult.Failure<ClerkErrorResponse>.userMessage(): String {
        val short = errorMessage.ifBlank { null }
            ?: throwable?.message
            ?: "That did not work. Check your details and try again."
        return short
    }

    private companion object {
        const val NOT_SET_UP = "Sign-in is not set up in this build."
        const val NETWORK_ERROR = "No connection. Check your network and try again."
    }
}
