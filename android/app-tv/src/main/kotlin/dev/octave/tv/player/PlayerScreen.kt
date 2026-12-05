package dev.octave.tv.player

import android.content.Context
import android.view.SurfaceView
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.octave.player.Media
import dev.octave.player.PlayerPhase
import dev.octave.player.VideoPlayer
import dev.octave.tv.rememberOpenGate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import kotlin.coroutines.CoroutineContext
import dev.octave.design.OctaveTokensTvDark as Tokens

// How the player screen makes its player. Tests hand in their own.
internal object Players {
    // shortcut: a client of its own, enough for the test film's file link, as the app asks for no INTERNET
    // permission; hand in Session's one client once the player plays from the server.
    var make: (Context) -> VideoPlayer = { VideoPlayer(it, OkHttpClient()) }

    // Where the film's link is read: off the main thread. Tests read it in step with the screen.
    var linkContext: CoroutineContext = Dispatchers.IO
}

private const val BAND_HIDES_MS = 5_000L
private const val POSITION_EVERY_MS = 250L

// The keys the player acts on. Their release is taken too, so that nothing else acts on half a press.
private val PLAYER_KEYS = setOf(
    Key.DirectionCenter, Key.Enter, Key.NumPadEnter,
    Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
    Key.MediaPlayPause, Key.MediaPlay, Key.MediaPause, Key.MediaRewind, Key.MediaFastForward, Key.MediaPrevious,
)

// A film playing over the whole screen (screen 07 and the TV supplement's player). The player is made when Octave
// is in front and released when it is put away, the screen goes off or the viewer leaves; Back reaches the player
// through `back`, from the app's one Back handler.
//
// shortcut: nothing is reported to the server (B17) and nothing plays next; both need the server's playback.
@Composable
internal fun PlayerScreen(request: PlayRequest, controls: PlayerControls, onLeave: () -> Unit) {
    val context = LocalContext.current
    val surface = remember { SurfaceView(context) }
    val subtitles = remember { FrameLayout(context) }
    // A try again after a failure loads the film afresh.
    var attempt by remember { mutableStateOf(0) }
    // Read again on a try again, as the film may not have been readable the first time. The same link changes nothing.
    val link by produceState<Result<String>?>(null, request, attempt) {
        value = withContext(Players.linkContext) { runCatching { request.film.link(context) } }
    }
    val leave by rememberUpdatedState(onLeave)

    LaunchedEffect(link) { controls.linkFailed = link?.isFailure == true }
    PlayerLifecycle(request, controls, surface, subtitles, link?.getOrNull(), attempt)
    PlayerTimers(request, controls)
    OpeningFocus(controls)
    SideEffect { surface.keepScreenOn = controls.keepsScreenOn }
    LaunchedEffect(controls.state.phase) {
        // The end of a film returns to its page (screen 07, B15).
        if (controls.state.phase == PlayerPhase.ENDED) leave()
    }

    // The band and the overlay stay composed under the message, so that a player made afresh can focus them at once.
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { event -> !controls.failed && controls.handle(event) },
    ) {
        Picture(request.title, controls, surface, subtitles)
        Band(request.title, controls, waiting = waiting(link, controls))
        TracksOverlay(controls)
        if (controls.failed) {
            CantPlay(
                onTryAgain = {
                    controls.tryAgain()
                    attempt++
                },
                onBack = { leave() },
            )
        }
    }
}

private fun PlayerControls.handle(event: KeyEvent): Boolean {
    if (event.key !in PLAYER_KEYS) return false
    if (event.type == KeyEventType.KeyUp) return true
    if (event.type != KeyEventType.KeyDown) return false
    return press(event.key)
}

// The player, made each time Octave comes to the front and released each time it goes, keeping the place between.
@Composable
private fun PlayerLifecycle(
    request: PlayRequest,
    controls: PlayerControls,
    surface: SurfaceView,
    subtitles: FrameLayout,
    link: String?,
    attempt: Int,
) {
    LifecycleStartEffect(link, attempt) {
        if (link == null) return@LifecycleStartEffect onStopOrDispose {}
        val player = Players.make(surface.context)
        player.setListener { controls.state = it }
        player.show(surface)
        player.showSubtitles(subtitles)
        player.load(Media(link, startPositionMs = request.positionMs))
        controls.opened(player, returning = request.returning)
        onStopOrDispose {
            request.positionMs = player.positionMs()
            controls.player = null
            // Put away, as opposed to a try again making a new player.
            request.returning = !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            player.release()
        }
    }
}

// Where the film is, read as it plays; the band hiding after five quiet seconds; "Resumed at" for a while.
@Composable
private fun PlayerTimers(request: PlayRequest, controls: PlayerControls) {
    LaunchedEffect(controls) {
        while (true) {
            controls.player?.let { player ->
                controls.positionMs = player.positionMs()
                request.positionMs = controls.positionMs
            }
            delay(POSITION_EVERY_MS)
        }
    }
    LaunchedEffect(controls.shown, controls.presses, controls.paused) {
        delay(BAND_HIDES_MS)
        controls.quiet()
    }
    LaunchedEffect(controls.resumedAt) {
        if (controls.resumedAt == null) return@LaunchedEffect
        delay(Tokens.sysMotionDurationLinger.toLong())
        controls.resumedAt = null
    }
}

// Presses wait until the picture has focus.
@Composable
private fun OpeningFocus(controls: PlayerControls) {
    val openGate = rememberOpenGate()
    LaunchedEffect(controls) {
        controls.picture.requestFocus()
        withFrameNanos {}
        openGate()
    }
}

// "Buffering…" shows only once a wait has lasted `duration.patience`.
@Composable
private fun waiting(link: Result<String>?, controls: PlayerControls): Boolean {
    val phase = controls.state.phase
    val loading = link == null || phase == PlayerPhase.BUFFERING || phase == PlayerPhase.IDLE
    val waited by produceState(false, loading) {
        value = false
        if (!loading) return@produceState
        delay(Tokens.sysMotionDurationPatience.toLong())
        value = true
    }
    return waited
}

// The picture at its own shape, centred on black, with its subtitles laid exactly over it. It holds focus while
// nothing is on screen. Nothing else in the player may be focusable round the band: Compose turns a Back no one
// takes into a move to the focusable around what has focus, and Back would then never reach the app.
@Composable
private fun BoxScope.Picture(title: String, controls: PlayerControls, surface: SurfaceView, subtitles: FrameLayout) {
    val shape = controls.state.pictureAspectRatio?.let { Modifier.aspectRatio(it) } ?: Modifier.fillMaxSize()
    Box(
        Modifier
            .matchParentSize()
            .focusRequester(controls.picture)
            .focusProperties { canFocus = !controls.failed }
            .focusable()
            .semantics { contentDescription = title },
    ) {
        Box(Modifier.align(Alignment.Center).then(shape)) {
            AndroidView(factory = { surface }, modifier = Modifier.fillMaxSize())
            AndroidView(factory = { subtitles }, modifier = Modifier.fillMaxSize())
        }
    }
}
