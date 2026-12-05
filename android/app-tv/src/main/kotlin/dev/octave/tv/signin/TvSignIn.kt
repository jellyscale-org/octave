package dev.octave.tv.signin

import dev.octave.session.ServerAddress
import kotlinx.coroutines.flow.Flow

// What the sign-in screens need from the Session library's sign-in by approval (screen 01). The library keeps the
// credential; nothing here carries it.
internal interface TvSignIn {
    // Whether this build keeps a sign-in in the device's protected store. Without it, a restart asks for approval again.
    val keepsSignIn: Boolean

    // Asks the server at the address whether it can sign in a TV.
    suspend fun check(address: ServerAddress): ServerCheck

    // One sign-in by approval at the address, from its first code until it ends. The library replaces a code that runs
    // out with a new one, waits out a busy server's retry time and asks again, and goes on asking while the code waits
    // and the server fails for a moment. Once a code is waiting, a refusal is reported and asking goes on with the same
    // code: someone else may still approve it. The screens keep the code for account-off, invalid-request and
    // version-not-served, and stop following for any other. Before a code, a refusal ends it, as SignedIn does.
    // Cancelling the collection abandons it.
    fun signIn(address: ServerAddress): Flow<SignInState>
}

internal enum class ServerCheck { Ready, NoAnswer, NotJellyscale, VersionNotServed, CantApproveTvs }

internal sealed interface SignInState {
    // A code for a signed-in person to approve at `approveAt`, the server's own page, which the server names. Times
    // are milliseconds since the epoch.
    data class Waiting(val code: String, val expiresAtMillis: Long, val approveAt: String) : SignInState {
        // The code and the page never reach a log by way of this.
        override fun toString(): String = "Waiting([redacted])"
    }

    // The server is too busy; the library asks again at `retryAtMillis`.
    data class Busy(val retryAtMillis: Long) : SignInState

    // The contract's reason and action, as the server sent them, known to Octave or not; empty where the answer
    // wasn't jellyscale's.
    data class Refused(val reason: String, val action: String) : SignInState

    data object SignedIn : SignInState
}
