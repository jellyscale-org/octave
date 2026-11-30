package dev.octave.player

import android.os.Build
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView

private const val NO_RATE = 0f

/**
 * The rate to ask the display for: the film's while it moves, none while paused, ended or failed, as
 * Android advises for a picture left on screen unused.
 */
internal fun frameRateToAsk(filmFps: Float?, moving: Boolean): Float? = filmFps?.takeIf { moving && it > 0f }

/**
 * Asks the display to run at the film's frame rate while it plays. From Android 12 the display may switch
 * even with a moment of black, but only where the viewer's own "match content frame rate" setting allows.
 * On Android 11 the platform decides alone; before it nothing is asked. Main thread only.
 */
// shortcut: Android 11 TVs such as the Shield may need the window's display mode instead; check on the box.
internal class FrameRate : SurfaceHolder.Callback {
    private var view: SurfaceView? = null
    private var rate = NO_RATE

    fun show(next: SurfaceView?) {
        if (next === view) return
        clear()
        view?.holder?.removeCallback(this)
        view = next
        next?.holder?.addCallback(this)
    }

    /** The film's rate, or null to let the display go back to its own. */
    fun request(fps: Float?) {
        val next = fps?.takeIf { it > 0f } ?: NO_RATE
        if (next == rate) return
        rate = next
        apply()
    }

    fun clear() = request(null)

    // A new surface holds no request.
    override fun surfaceCreated(holder: SurfaceHolder) = apply()

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) = Unit

    private fun apply() {
        val surface = view?.holder?.surface?.takeIf { it.isValid } ?: return
        // The surface may go between the check and the call.
        runCatching { vote(surface, rate) }
    }

    private fun vote(surface: Surface, fps: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            surface.setFrameRate(fps, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE, Surface.CHANGE_FRAME_RATE_ALWAYS)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) surface.setFrameRate(fps, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE)
    }
}
