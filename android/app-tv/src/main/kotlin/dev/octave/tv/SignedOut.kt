package dev.octave.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import dev.octave.contract.Action
import dev.octave.session.TvSignIn
import dev.octave.tv.library.Library
import dev.octave.tv.library.LibraryLists
import dev.octave.tv.library.Loaded
import dev.octave.tv.pictures.LocalPictureSource
import dev.octave.tv.signin.SignInScreen
import dev.octave.tv.title.MessagePage
import dev.octave.tv.title.TitlePageState
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.launch
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// SignedOut: the server ended the sign-in. SignedOutHere: the viewer signed out. ChangingServer: Use another server,
// still signed in until the new sign-in succeeds.
private enum class Stage { SigningIn, App, SignedOut, SigningInAgain, SignedOutHere, SigningInAfterSignOut, ChangingServer }

// What Octave opens on: where its titles come from, the sign-in that comes first where the build has one, whether
// a sign-in is held already, and the account Settings can sign out.
internal class Opening(
    val library: Library,
    val signIn: TvSignIn?,
    val signedIn: Boolean = false,
    val account: Account? = null,
)

// Octave on what it `opened` on before, or once `open` has said. Until then only the ground shows: no sign-in screen,
// while a sign-in may yet be found held.
@Composable
internal fun Octave(opened: Opening?, open: suspend () -> Opening) {
    var opening by remember { mutableStateOf(opened) }
    LaunchedEffect(Unit) {
        if (opening == null) opening = open()
    }
    val shown = opening
    if (shown == null) {
        Box(Modifier.fillMaxSize().background(OctaveColors.ground))
        return
    }
    val assets = LocalContext.current.assets
    val pictures = remember(shown.library) { shown.library.pictures(assets) }
    CompositionLocalProvider(LocalPictureSource provides pictures) {
        Octave(shown.library, shown.signIn, shown.signedIn, shown.account)
    }
}

// Sign-in first, where the build has one and holds none, then the app. Once the server ends the TV's sign-in, the
// app gives way to the signed-out screen, and from there to sign-in again (the TV supplement, E6 and E7). Signing out
// in Settings forgets the sign-in and shows that the TV is signed out (screen 08, B9); Use another server opens the
// address step and forgets nothing until a new sign-in succeeds (B11).
@Composable
internal fun Octave(library: Library, signIn: TvSignIn?, signedIn: Boolean = false, account: Account? = null) {
    if (signIn == null) {
        AppShell(library, signInEnded = null)
        return
    }
    var stage by rememberSaveable { mutableStateOf(if (signedIn) Stage.App else Stage.SigningIn) }
    val gate = LocalKeyGate.current
    // Outlives the app's screens, so a sign-out the server is slow to hear still finishes.
    val scope = rememberCoroutineScope()

    // Presses wait for the next screen's opening focus.
    fun moveTo(next: Stage) {
        stage = next
        gate.close()
    }

    // A TV holds one person: a new sign-in ends any it replaces.
    fun opened() {
        stage = Stage.App
        account?.let { scope.launch { it.endAllButLatest() } }
    }

    // The sign-in is forgotten here before the server is asked, so the screen changes at once.
    fun signOut() {
        val held = account ?: return
        scope.launch { held.signOut() }
        moveTo(Stage.SignedOutHere)
    }

    val choices = account?.let { AccountChoices(it, ::signOut) { moveTo(Stage.ChangingServer) } }
    when (stage) {
        Stage.SigningIn -> SignInScreen(signIn, signedIn = ::opened)
        Stage.SigningInAgain -> SignInScreen(signIn, signedIn = ::opened, again = true)
        Stage.App -> AppShell(library, signInEnded = { moveTo(Stage.SignedOut) }, choices)
        Stage.SignedOut -> SignedOutScreen(ended = true, onSignIn = { moveTo(Stage.SigningInAgain) })
        Stage.SignedOutHere -> SignedOutScreen(ended = false, onSignIn = { moveTo(Stage.SigningInAfterSignOut) })
        Stage.SigningInAfterSignOut ->
            SignInScreen(signIn, signedIn = ::opened, again = true, onBack = { moveTo(Stage.SignedOutHere) })
        Stage.ChangingServer ->
            SignInScreen(signIn, signedIn = ::opened, again = true, atAddress = true, onBack = { moveTo(Stage.App) })
    }
}

// Answers whether the server has said the TV must sign in again, for a list or the page shown.
internal fun hasSignInEnded(lists: LibraryLists, page: TitlePageState?): Boolean {
    val pageProblem = (page as? MessagePage)?.problem
    val answers = listOf(lists.home, lists.films, lists.shows, pageProblem)
    return answers.any { it is Loaded.Problem && it.action == Action.SIGN_IN }
}

// The reason's words as a screen, Sign in focused (E6), once the server has ended the sign-in; once the viewer signed
// out, "You're signed out" (screen 09, N7: the TV shows the title only). Back is the system's: it leaves Octave (E9,
// N9).
// shortcut: Sign in opens the code screen in place of Who's watching? with no one (screen 09, N1 to N10); build that
// screen once a TV holds several people.
@Composable
private fun SignedOutScreen(ended: Boolean, onSignIn: () -> Unit) {
    val button = remember { FocusRequester() }
    val openGate = rememberOpenGate()
    LaunchedEffect(Unit) {
        button.requestFocus()
        withFrameNanos {}
        openGate()
    }
    val problem = Loaded.Problem(NOT_SIGNED_IN, Action.SIGN_IN)
    val heading = if (ended) reasonHeading(problem) else sharedWords(SharedR.string.sign_in_signed_out_title)
    val body = if (ended) reasonBody(problem) else null
    Box(
        Modifier
            .fillMaxSize()
            .background(OctaveColors.ground)
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
    ) {
        Message(heading, body, MessageButton(SharedR.string.action_sign_in, button, onSignIn))
    }
}

private const val NOT_SIGNED_IN = "not-signed-in"
