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
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private enum class Stage { SigningIn, App, SignedOut, SigningInAgain }

// What Octave opens on: where its titles come from, the sign-in that comes first where the build has one, and whether
// a sign-in is held already.
internal class Opening(val library: Library, val signIn: TvSignIn?, val signedIn: Boolean = false)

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
        Octave(shown.library, shown.signIn, shown.signedIn)
    }
}

// Sign-in first, where the build has one and holds none, then the app. Once the server ends the TV's sign-in, the
// app gives way to the signed-out screen, and from there to sign-in again (the TV supplement, E6 and E7).
@Composable
internal fun Octave(library: Library, signIn: TvSignIn?, signedIn: Boolean = false) {
    if (signIn == null) {
        AppShell(library, signInEnded = null)
        return
    }
    var stage by rememberSaveable { mutableStateOf(if (signedIn) Stage.App else Stage.SigningIn) }
    val gate = LocalKeyGate.current

    // Presses wait for the next screen's opening focus.
    fun moveTo(next: Stage) {
        stage = next
        gate.close()
    }

    when (stage) {
        Stage.SigningIn -> SignInScreen(signIn, signedIn = { stage = Stage.App })
        Stage.SigningInAgain -> SignInScreen(signIn, signedIn = { stage = Stage.App }, again = true)
        Stage.App -> AppShell(library, signInEnded = { moveTo(Stage.SignedOut) })
        Stage.SignedOut -> SignedOutScreen(onSignIn = { moveTo(Stage.SigningInAgain) })
    }
}

// Answers whether the server has said the TV must sign in again, for a list or the page shown.
internal fun hasSignInEnded(lists: LibraryLists, page: TitlePageState?): Boolean {
    val pageProblem = (page as? MessagePage)?.problem
    val answers = listOf(lists.home, lists.films, lists.shows, pageProblem)
    return answers.any { it is Loaded.Problem && it.action == Action.SIGN_IN }
}

// The reason's words as a screen, Sign in focused (E6). Back is the system's: it leaves Octave (E9).
// shortcut: a TV holds one person, so Back leaves Octave; Who's watching? comes first once a TV holds several (E8).
@Composable
private fun SignedOutScreen(onSignIn: () -> Unit) {
    val button = remember { FocusRequester() }
    val openGate = rememberOpenGate()
    LaunchedEffect(Unit) {
        button.requestFocus()
        withFrameNanos {}
        openGate()
    }
    val problem = Loaded.Problem(NOT_SIGNED_IN, Action.SIGN_IN)
    Box(
        Modifier
            .fillMaxSize()
            .background(OctaveColors.ground)
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
    ) {
        Message(
            reasonHeading(problem),
            reasonBody(problem),
            MessageButton(SharedR.string.action_sign_in, button, onSignIn),
        )
    }
}

private const val NOT_SIGNED_IN = "not-signed-in"
