package dev.octave.player

import android.view.SurfaceView
import android.view.ViewGroup

/**
 * Plays one media link at a time. It knows nothing of accounts or titles and calls no API.
 * Call everything, [release] included, on the main thread.
 */
interface VideoPlayer {
    val state: PlayerState

    /** Hears every change of [state]. */
    fun setListener(listener: ((PlayerState) -> Unit)?)

    /** Shows the picture on [view], or nowhere. The caller sizes it to [PlayerState.pictureAspectRatio]. */
    fun show(view: SurfaceView?)

    /**
     * Draws subtitles in [container], or nowhere. The caller lays it exactly over the picture.
     */
    fun showSubtitles(container: ViewGroup?)

    /** Applies at once, and to later loads. */
    fun setSubtitleLook(look: SubtitleLook)

    /** Plays the sound track with this [AudioTrack.id]. An id the media does not offer leaves the player's own pick. */
    fun selectAudio(id: String)

    fun selectSubtitles(choice: SubtitleChoice)

    /** 1 is normal; the pitch stays. Kept across loads until this player is released. */
    // shortcut: sound passed through to a sound system keeps normal speed; decode it at other speeds when surround lands.
    fun setSpeed(speed: Float)

    /** Replaces whatever was playing and starts playing. */
    fun load(media: Media)

    fun play()

    fun pause()

    fun seekTo(positionMs: Long)

    fun positionMs(): Long

    /** Ends this player; it cannot be used again. */
    fun release()
}

/**
 * [link] is an `http`, `https` or `file` address. It is secret: never log, cache, save or show it.
 * The caller decides which servers may be reached, and over plain HTTP.
 * [audioId] and [subtitles] are the viewer's choices to start with; without them the player picks.
 * [chapters] come from the caller; none are read from the file.
 */
class Media(
    val link: String,
    val startPositionMs: Long = 0,
    val audioId: String? = null,
    val subtitles: SubtitleChoice = SubtitleChoice.Automatic,
    chapters: List<Chapter> = emptyList(),
) {
    /** In order of their start. */
    val chapters = chapters.sortedBy { it.startMs }

    init {
        require(startPositionMs >= 0)
    }

    override fun toString(): String = "Media([redacted])"
}

/** A null [name] means the chapter has none. */
data class Chapter(val startMs: Long, val name: String? = null)

data class PlayerState(
    val phase: PlayerPhase = PlayerPhase.IDLE,
    /** Whether it plays when it can; false while paused. */
    val playWhenReady: Boolean = false,
    val firstFrameShown: Boolean = false,
    /** Null until known. */
    val durationMs: Long? = null,
    /** Width over height of the picture as it should look. Null until known. */
    val pictureAspectRatio: Float? = null,
    /** Set only in [PlayerPhase.FAILED]. */
    val failure: PlayerFailure? = null,
    /** Held back although not paused, as while another app has the audio focus for a moment. */
    val suppressed: Boolean = false,
    /** Empty until known. */
    val audioTracks: List<AudioTrack> = emptyList(),
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val speed: Float = 1f,
    /** The index in [Media.chapters] of the one playing; null before the first, or without chapters. */
    val chapter: Int? = null,
) {
    /** Whether the media is moving now. */
    val isPlaying get() = phase == PlayerPhase.READY && playWhenReady && !suppressed
}

/** [BUFFERING] covers the first load and a stall; [PlayerState.durationMs] and the first frame tell them apart. */
enum class PlayerPhase { IDLE, BUFFERING, READY, ENDED, FAILED }

enum class PlayerFailure {
    NETWORK,

    /** The link was refused, redirected or leads to nothing. */
    SOURCE,
    MALFORMED_MEDIA,

    /** This device cannot play the file's picture or sound. */
    DECODER_UNAVAILABLE,
    DECODER_FAILED,
    AUDIO_OUTPUT_FAILED,
    UNSUPPORTED,
    UNKNOWN,
}
