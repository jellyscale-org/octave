package dev.octave.tv.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.octave.session.ParsedAddress
import dev.octave.session.ServerAddress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Octave tries a server that doesn't answer again this often (screen 01, B4).
internal const val RETRY_SECONDS = 15

// A busy server's wait shorter than this shows no screen, until it happens this many times in a row.
private const val SHORT_BUSY_MILLIS = 5_000L
private const val SHORT_BUSIES_SHOWN = 3

// How long "You're signed in" shows before Home.
private const val SIGNED_IN_MILLIS = 1_500L

private const val ACCOUNT_OFF = "account-off"
private const val INVALID_REQUEST = "invalid-request"
private const val VERSION_NOT_SERVED = "version-not-served"

internal class Server(val address: ServerAddress) {
    val shown = shownAddress(address)
}

internal sealed interface AddressProblem {
    data object Invalid : AddressProblem

    data object PlainHttpRefused : AddressProblem

    class NotOctave(val shown: String) : AddressProblem
}

// A line above the steps that keeps the code in place.
internal enum class CodeNote { Restarted, AccountOff, UpdateApp, CantApprove }

internal sealed interface Step {
    data object Opening : Step

    class Address(val problem: AddressProblem? = null) : Step

    class Connecting(val server: Server) : Step

    class PlainWarning(val server: Server) : Step

    class CantReach(val server: Server) : Step {
        // Zero while Octave is asking.
        var secondsLeft by mutableIntStateOf(RETRY_SECONDS)
    }

    class CantApprove(val server: Server) : Step

    class Busy(val server: Server, val retryAtMillis: Long) : Step

    class Refused(val server: Server, val reason: String, val action: String) : Step

    // Never saved: the code and its link live only here, while the screen shows.
    class Code(val server: Server, val waiting: SignInState.Waiting, val note: CodeNote?) : Step

    data object SignedIn : Step
}

// The TV's sign-in, one step at a time (screen 01 and the TV sign-in frames). `holdPresses` is called as one screen
// replaces another, so presses wait for its focus; `signedIn` once Home may open.
internal class SignInModel(
    private val signIn: TvSignIn,
    private val remembered: RememberedServer,
    private val scope: CoroutineScope,
    private val holdPresses: () -> Unit,
    private val signedIn: () -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
) {
    val typed = TextFieldState()

    var step: Step by mutableStateOf(Step.Opening)
        private set

    // Counts the screens shown, so each takes its opening focus once.
    var screen by mutableIntStateOf(0)
        private set

    // The code screen opened straight after a restart is the first screen: Back there leaves Octave.
    var isFirstScreen = false
        private set

    // The note every code screen carries, after a restart in a build that can't keep a sign-in.
    private var lastingNote: CodeNote? = null
    private var work: Job? = null

    fun open() {
        work = scope.launch {
            val server = remembered.read()?.let(::usableServer)
            if (server == null) {
                show(Step.Address())
                return@launch
            }
            typed.setTextAndPlaceCursorAtEnd(server.shown)
            isFirstScreen = true
            lastingNote = CodeNote.Restarted.takeUnless { signIn.keepsSignIn }
            show(Step.Connecting(server))
            follow(server)
        }
    }

    // Continue, or the keyboard's own key, on the address step.
    fun submit() {
        if (step !is Step.Address) return
        when (val parsed = ServerAddress.parse(withScheme(typed.text.toString()))) {
            ParsedAddress.Invalid -> show(Step.Address(AddressProblem.Invalid))
            ParsedAddress.PublicPlainHttp -> show(Step.Address(AddressProblem.PlainHttpRefused))
            is ParsedAddress.NeedsWarning -> show(Step.PlainWarning(Server(parsed.address)))
            is ParsedAddress.Ready -> connect(Server(parsed.address))
        }
    }

    fun continuePlain() {
        val shown = step as? Step.PlainWarning ?: return
        connect(shown.server)
    }

    fun tryAgain() {
        when (val shown = step) {
            is Step.CantReach -> askAgain(shown)
            is Step.CantApprove -> connect(shown.server)
            is Step.Refused -> connect(shown.server)
            else -> Unit
        }
    }

    // A new code at once, in place: the old one shows, without a refusal's note, until it comes.
    fun newCode() {
        val shown = step as? Step.Code ?: return
        show(Step.Code(shown.server, shown.waiting, lastingNote))
        restart { follow(shown.server) }
    }

    // The address step, the address kept (screen 01, B20).
    fun useAnotherServer() {
        work?.cancel()
        isFirstScreen = false
        lastingNote = null
        show(Step.Address())
    }

    // Answers whether Back stayed in sign-in; otherwise it leaves Octave.
    fun back(): Boolean {
        val shown = step
        if (shown == Step.Opening || shown is Step.Address) return false
        if (shown == Step.SignedIn) return true
        if (shown is Step.Code && isFirstScreen) return false
        useAnotherServer()
        return true
    }

    private fun usableServer(kept: String): Server? = when (val parsed = ServerAddress.parse(kept)) {
        is ParsedAddress.Ready -> Server(parsed.address)
        is ParsedAddress.NeedsWarning -> Server(parsed.address)
        ParsedAddress.PublicPlainHttp, ParsedAddress.Invalid -> null
    }

    private fun connect(server: Server) {
        show(Step.Connecting(server))
        restart { check(server) }
    }

    private suspend fun check(server: Server) {
        when (signIn.check(server.address)) {
            ServerCheck.Ready -> follow(server)
            ServerCheck.NoAnswer -> {
                val shown = Step.CantReach(server)
                show(shown)
                waitToAskAgain(shown)
            }
            ServerCheck.NotJellyscale -> show(Step.Address(AddressProblem.NotOctave(server.shown)))
            ServerCheck.VersionNotServed, ServerCheck.CantApproveTvs -> show(Step.CantApprove(server))
        }
    }

    // Can't reach stays on screen while Octave asks again, so focus stays where the viewer left it.
    private fun askAgain(shown: Step.CantReach) = restart { askQuietly(shown) }

    private suspend fun waitToAskAgain(shown: Step.CantReach) {
        for (left in RETRY_SECONDS downTo 1) {
            shown.secondsLeft = left
            delay(1_000)
        }
        askQuietly(shown)
    }

    private suspend fun askQuietly(shown: Step.CantReach) {
        shown.secondsLeft = 0
        when (signIn.check(shown.server.address)) {
            ServerCheck.NoAnswer -> waitToAskAgain(shown)
            else -> check(shown.server)
        }
    }

    private suspend fun follow(server: Server) {
        var shortBusies = 0
        signIn.signIn(server.address).collect { state ->
            when (state) {
                is SignInState.Waiting -> {
                    shortBusies = 0
                    showCode(server, state)
                }
                is SignInState.Busy -> {
                    if (isShort(state)) shortBusies++
                    busy(server, state, shortBusies)
                }
                is SignInState.Refused -> refused(server, state)
                SignInState.SignedIn -> finish(server)
            }
        }
    }

    // A new code replaces the old in place, its note kept until the viewer asks for another.
    private fun showCode(server: Server, waiting: SignInState.Waiting) {
        val note = (step as? Step.Code)?.note ?: lastingNote
        show(Step.Code(server, waiting, note))
    }

    private fun isShort(busy: SignInState.Busy) = busy.retryAtMillis - now() < SHORT_BUSY_MILLIS

    // While a code shows it stays, and the library waits. Before one, a short wait shows nothing.
    private fun busy(server: Server, busy: SignInState.Busy, shortBusies: Int) {
        if (step is Step.Code) return
        if (isShort(busy) && shortBusies < SHORT_BUSIES_SHOWN) return
        show(Step.Busy(server, busy.retryAtMillis))
    }

    private fun refused(server: Server, refusal: SignInState.Refused) {
        val shown = step
        val note = noteFor(refusal.reason)
        if (shown is Step.Code && note != null) {
            show(Step.Code(server, shown.waiting, note))
            return
        }
        if (refusal.reason == VERSION_NOT_SERVED) {
            show(Step.CantApprove(server))
            return
        }
        show(Step.Refused(server, refusal.reason, refusal.action))
    }

    private fun noteFor(reason: String): CodeNote? = when (reason) {
        ACCOUNT_OFF -> CodeNote.AccountOff
        INVALID_REQUEST -> CodeNote.UpdateApp
        VERSION_NOT_SERVED -> CodeNote.CantApprove
        else -> null
    }

    private suspend fun finish(server: Server) {
        remembered.keep(server.address)
        show(Step.SignedIn)
        delay(SIGNED_IN_MILLIS)
        signedIn()
    }

    private fun restart(next: suspend () -> Unit) {
        work?.cancel()
        work = scope.launch { next() }
    }

    // A new screen takes its opening focus, and presses wait for it. A new code or note, or a busy server's new wait,
    // keeps the screen and the viewer's focus.
    private fun show(next: Step) {
        val sameScreen = (step is Step.Code && next is Step.Code) || (step is Step.Busy && next is Step.Busy)
        step = next
        // Back at the address, typing goes on from the end of the address kept.
        if (next is Step.Address) typed.edit { placeCursorAtEnd() }
        if (sameScreen) return
        screen++
        holdPresses()
    }
}
