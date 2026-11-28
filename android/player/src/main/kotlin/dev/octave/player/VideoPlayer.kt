package dev.octave.player

import android.view.SurfaceView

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
 */
class Media(val link: String, val startPositionMs: Long = 0) {
    init {
        require(startPositionMs >= 0)
    }

    override fun toString(): String = "Media([redacted])"
}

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
)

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
