package dev.octave.tv

import dev.octave.session.SignIns
import dev.octave.tv.signin.shownAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// The account this TV is signed in with, for Settings' Account group: the server's address, signing out, and ending
// the sign-in a new server's sign-in replaces. A TV holds one person; the latest sign-in is theirs.
internal class Account(private val signIns: SignIns) {
    // The address of the server signed in to, as the sign-in screens show it; null while none is held.
    val address: String? get() = signIns.signedIn.value.lastOrNull()?.let { shownAddress(it.server) }

    // Ends every sign-in this TV holds. Each is forgotten here, in memory and in the protected store, before the
    // server is asked, so a sign-out the server didn't hear still signs this TV out.
    suspend fun signOut() = withContext(Dispatchers.IO) {
        signIns.signedIn.value.forEach { it.signOut() }
    }

    // Once a sign-in to another server succeeds, the one before it ends (screen 01, B20).
    suspend fun endAllButLatest() = withContext(Dispatchers.IO) {
        signIns.signedIn.value.dropLast(1).forEach { it.signOut() }
    }
}

// What Settings' Account group can do: show the account, sign out, and open the address step for another server.
internal class AccountChoices(val account: Account, val signOut: () -> Unit, val useAnotherServer: () -> Unit)
