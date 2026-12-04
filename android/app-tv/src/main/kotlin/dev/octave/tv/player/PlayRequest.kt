package dev.octave.tv.player

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.saveable.Saver
import dev.octave.tv.sample.SampleFilms
import java.io.File

// A film file bundled with the app, in its assets, and how long it runs.
internal data class TestFilm(val asset: String, val lengthMs: Long)

// A film being played: its title, its file, and the place the player is at, kept as it plays so that the player
// starts there again after Octave is put away or Android rebuilds the screen. `returning` is set while Octave is put
// away, and on a request Android rebuilt: the next player waits paused, with the band showing (the TV supplement, P3).
internal class PlayRequest(val title: String, val film: TestFilm, startMs: Long, var returning: Boolean = false) {
    var positionMs: Long = startMs
}

// shortcut: plays the test film bundled with a debug build, never the title's own file; play from the server once the
// Playback library and jellyscale's playback exist. A release build has no test film, so it plays nothing.
internal fun playRequest(title: String, watched: Float?): PlayRequest? {
    val film = SampleFilms.film(title) ?: return null
    // The sample's place, as a share of the test film.
    val startMs = watched?.let { (it * film.lengthMs).toLong() } ?: 0L
    return PlayRequest(title, film, startMs)
}

internal val PlayRequestSaver: Saver<PlayRequest?, Any> = Saver(
    save = { request -> request?.let { listOf(it.title, it.positionMs) } },
    restore = { saved ->
        val (title, position) = saved as List<*>
        val film = SampleFilms.film(title as String)
        film?.let { PlayRequest(title, it, position as Long, returning = true) }
    },
)

// The player reads files only by their path, so the asset is copied out once. Call it off the main thread.
internal fun TestFilm.link(context: Context): String {
    val file = File(context.noBackupFilesDir, asset)
    if (!file.exists()) {
        file.parentFile?.mkdirs()
        val partial = File(file.path + ".part")
        context.assets.open(asset).use { input -> partial.outputStream().use(input::copyTo) }
        partial.renameTo(file)
    }
    return Uri.fromFile(file).toString()
}
