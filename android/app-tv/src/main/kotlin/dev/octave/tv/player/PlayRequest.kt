package dev.octave.tv.player

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.saveable.Saver
import dev.octave.session.SignIns
import dev.octave.tv.library.Plays
import dev.octave.tv.sample.SampleFilms
import java.io.File

// A film file bundled with the app, in its assets, and how long it runs.
internal data class TestFilm(val asset: String, val lengthMs: Long)

// What a title's page asks to play. `place` is the sample's share of the title watched, for Resume; `fromStart` is
// Start over. `kind` is film or episode, for the words when it can't play. `poster` names the picture the player takes
// the title's color from, and `showName` the show an episode belongs to, whose poster and name give its color too.
internal data class PlayAsk(
    val title: String,
    val titleId: String,
    val kind: String,
    val place: Float? = null,
    val fromStart: Boolean = false,
    val poster: String? = null,
    val showName: String? = null,
)

internal const val KIND_FILM = "film"
internal const val KIND_EPISODE = "episode"

// Where the film comes from: the test film bundled with a debug build, or the title's own film from the server the TV
// is signed in to.
internal sealed interface PlaySource {
    data class Bundled(val film: TestFilm) : PlaySource

    data class Server(val titleId: String, val signIns: SignIns) : PlaySource
}

// A film being played: its title, where it comes from, whose picture and name give its color, and the place the
// player is at, kept as it plays so that the player starts there again after Octave is put away or Android rebuilds the
// screen. `returning` is set while Octave is put away, and on a request Android rebuilt: the next player waits paused,
// with the band showing (the TV supplement, P3). From the server, a null place asks it for the viewer's own.
internal class PlayRequest(
    val title: String,
    val kind: String,
    val source: PlaySource,
    startMs: Long?,
    var returning: Boolean = false,
    val poster: String? = null,
    val showName: String? = null,
) {
    // On the player's own clock.
    var positionMs: Long? = startMs
}

// The request for what the library plays; none where it plays nothing, as a build with neither a test film nor a
// server to ask.
internal fun PlayAsk.request(plays: Plays): PlayRequest? = when (plays) {
    Plays.Nothing -> null
    Plays.TestFilm -> SampleFilms.film(title)?.let { film ->
        // The sample's place, as a share of the test film.
        val startMs = place?.let { (it * film.lengthMs).toLong() } ?: 0L
        PlayRequest(title, kind, PlaySource.Bundled(film), startMs, poster = poster, showName = showName)
    }
    // The server keeps the viewer's place, which the page doesn't know: only Start over says where.
    is Plays.FromServer -> {
        val startMs = if (fromStart) 0L else null
        val server = PlaySource.Server(titleId, plays.signIns)
        PlayRequest(title, kind, server, startMs, poster = poster, showName = showName)
    }
}

// Kept across Android rebuilding the screen. A film from the server starts again at the viewer's place, which leaving
// the player reported.
internal fun playRequestSaver(plays: Plays): Saver<PlayRequest?, Any> = Saver(
    save = { request ->
        request?.let {
            listOf(
                it.title, it.kind, titleIdOf(it.source), it.positionMs ?: NO_PLACE, it.poster ?: "", it.showName ?: "",
            )
        }
    },
    restore = { saved ->
        val fields = saved as List<*>
        restored(
            plays = plays,
            title = fields[0] as String,
            kind = fields[1] as String,
            titleId = fields[2] as String,
            positionMs = fields[3] as Long,
            poster = fields[4] as String,
            showName = fields[5] as String,
        )
    },
)

private const val NO_PLACE = -1L

private fun titleIdOf(source: PlaySource): String = when (source) {
    is PlaySource.Bundled -> ""
    is PlaySource.Server -> source.titleId
}

private fun restored(
    plays: Plays,
    title: String,
    kind: String,
    titleId: String,
    positionMs: Long,
    poster: String,
    showName: String,
): PlayRequest? =
    when (plays) {
        Plays.Nothing -> null
        Plays.TestFilm -> SampleFilms.film(title)?.let { film ->
            PlayRequest(
                title,
                kind,
                PlaySource.Bundled(film),
                positionMs.takeIf { it >= 0 },
                returning = true,
                poster = poster.ifEmpty { null },
                showName = showName.ifEmpty { null },
            )
        }
        is Plays.FromServer -> PlayRequest(
            title,
            kind,
            PlaySource.Server(titleId, plays.signIns),
            startMs = null,
            returning = true,
            poster = poster.ifEmpty { null },
            showName = showName.ifEmpty { null },
        )
    }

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
