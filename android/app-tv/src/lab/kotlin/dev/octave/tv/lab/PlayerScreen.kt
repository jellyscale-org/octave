package dev.octave.tv.lab

import android.net.Uri
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.octave.player.Media
import dev.octave.player.PlayerPhase
import dev.octave.player.PlayerState
import dev.octave.player.VideoPlayer
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import java.io.File
import java.util.Locale

private const val SEEK_STEP_MS = 10_000L

/** Select plays or pauses, Left and Right seek, Up hides or shows the facts. */
@Composable
internal fun PlayerScreen(file: File, onBack: () -> Unit) {
    val context = LocalContext.current
    // The library asks for a client. The lab loads files only and has no INTERNET permission.
    val player = remember { VideoPlayer(context, OkHttpClient()) }
    var state by remember { mutableStateOf(player.state) }
    var positionMs by remember { mutableLongStateOf(0) }
    var factsShown by remember { mutableStateOf(true) }
    val focus = remember { FocusRequester() }

    DisposableEffect(player) {
        player.setListener { state = it }
        player.load(Media(Uri.fromFile(file).toString()))
        onDispose { player.release() }
    }
    LaunchedEffect(player) {
        focus.requestFocus()
        while (true) {
            positionMs = player.positionMs()
            delay(250)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { player.pause() }
    BackHandler(onBack = onBack)

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                    factsShown = !factsShown
                    return@onKeyEvent true
                }
                player.handleKey(event)
            }
            .focusRequester(focus)
            .focusable(),
    ) {
        val shape = state.pictureAspectRatio?.let { Modifier.aspectRatio(it) } ?: Modifier.fillMaxSize()
        AndroidView(
            factory = { SurfaceView(it).also(player::show) },
            update = { it.keepScreenOn = state.playWhenReady && state.phase != PlayerPhase.ENDED },
            modifier = Modifier.align(Alignment.Center).then(shape),
        )
        if (factsShown) {
            BasicText(
                text = facts(file.name, state, positionMs),
                style = labText(Color.White),
                modifier = Modifier.padding(48.dp).background(Color.Black.copy(alpha = 0.7f)).padding(8.dp),
            )
        }
    }
}

private fun VideoPlayer.handleKey(event: KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    when (event.key) {
        // A held Select must not flicker between play and pause.
        Key.DirectionCenter, Key.Enter -> if (event.nativeKeyEvent.repeatCount == 0) playOrPause()
        Key.DirectionLeft -> seekBy(-SEEK_STEP_MS)
        Key.DirectionRight -> seekBy(SEEK_STEP_MS)
        else -> return false
    }
    return true
}

private fun VideoPlayer.playOrPause() {
    if (state.phase == PlayerPhase.FAILED) return
    if (state.phase == PlayerPhase.ENDED) {
        seekTo(0)
        play()
        return
    }
    if (state.playWhenReady) pause() else play()
}

private fun VideoPlayer.seekBy(stepMs: Long) {
    val end = state.durationMs ?: return
    seekTo((positionMs() + stepMs).coerceIn(0, end))
}

// Only what the player reports. What it does not report yet reads Unknown.
private fun facts(name: String, state: PlayerState, positionMs: Long): String {
    val duration = state.durationMs?.let(::seconds) ?: "Unknown"
    val aspectRatio = state.pictureAspectRatio?.let { String.format(Locale.ROOT, "%.3f", it) } ?: "Unknown"
    return listOf(
        name,
        "Phase: ${state.phase}",
        "Play when ready: ${state.playWhenReady}",
        "First frame shown: ${state.firstFrameShown}",
        "Failure: ${state.failure ?: "none"}",
        "Position: ${seconds(positionMs)} of $duration",
        "Picture aspect ratio: $aspectRatio",
        "Picture size: Unknown",
        "Video format: Unknown",
        "Video decoder: Unknown",
        "Dolby Vision profile: Unknown",
        "HDR: Unknown",
        "Audio output: Unknown",
    ).joinToString("\n")
}

private fun seconds(timeMs: Long) = String.format(Locale.ROOT, "%.1f s", timeMs / 1000.0)
