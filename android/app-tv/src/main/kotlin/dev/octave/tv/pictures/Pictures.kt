package dev.octave.tv.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.math.roundToInt

// More than every picture Home draws at once, at the sizes it draws them.
private const val CACHE_BYTES = 16 * 1024 * 1024
private const val BYTES_PER_PIXEL = 4

// A picture with more pixels than this is not drawn: a few compressed bytes can name billions of pixels, and every row
// is read to decode even a small copy. It is larger than an 8K picture (33 megapixels), far past any poster.
private const val LARGEST_PICTURE_PIXELS = 40_000_000L

// How many pictures are fetched and decoded at once, so their bytes in memory stay bounded. A picture no longer
// wanted, its slot gone from the screen, gives its place up at once.
private const val AT_ONCE = 3

// A server that says to try again is asked again after 1 second, then each time after twice as long, up to 16.
private const val FIRST_RETRY_WAIT_MS = 1_000L
private const val LONGEST_RETRY_WAIT_MS = 16_000L

// One try at drawing a picture.
private sealed interface Attempt {
    class Drawn(val picture: ImageBitmap) : Attempt

    data object Later : Attempt

    data object Missing : Attempt
}

// Pictures, each decoded at the size it is drawn and never larger, its shape kept, off the main thread, and kept
// while there is room.
object Pictures {
    private val cache = object : LruCache<DrawnPicture, ImageBitmap>(CACHE_BYTES) {
        override fun sizeOf(key: DrawnPicture, value: ImageBitmap) = value.width * value.height * BYTES_PER_PIXEL
    }

    private val places = Semaphore(AT_ONCE)

    // Each picture being loaded, and how many want it: a second slot drawing the same picture waits for the first.
    private class Wanted {
        val turn = Mutex()
        var wanting = 0
    }

    private val wanted = HashMap<DrawnPicture, Wanted>()

    // Where pictures are decoded: off the main thread. Tests decode where they ask, to draw each frame alike.
    internal var decodeContext: CoroutineContext = Dispatchers.IO

    // How many times every picture was forgotten: a picture fetched before the latest time is not kept.
    private var forgotten = 0

    fun cached(picture: DrawnPicture): ImageBitmap? = cache.get(picture)

    // Every decoded picture is forgotten, as when the server they came from is no longer the one signed in.
    fun forgetAll() = synchronized(cache) {
        forgotten++
        cache.evictAll()
    }

    private fun keep(picture: DrawnPicture, drawn: ImageBitmap, fetchedAfter: Int) = synchronized(cache) {
        if (fetchedAfter == forgotten) cache.put(picture, drawn)
    }

    // Asked again for as long as the picture is wanted while the source says to try later, never shown as no
    // picture. Cancelling the caller stops the fetch.
    suspend fun load(source: PictureSource, picture: DrawnPicture): ImageBitmap? {
        cached(picture)?.let { return it }
        return oneAtATime(picture) { cached(picture) ?: fetchAndDecode(source, picture) }
    }

    private suspend fun <T> oneAtATime(picture: DrawnPicture, load: suspend () -> T): T {
        val entry = synchronized(wanted) { wanted.getOrPut(picture, ::Wanted).also { it.wanting++ } }
        try {
            return entry.turn.withLock { load() }
        } finally {
            synchronized(wanted) { if (--entry.wanting == 0) wanted.remove(picture) }
        }
    }

    private suspend fun fetchAndDecode(source: PictureSource, picture: DrawnPicture): ImageBitmap? {
        var wait = FIRST_RETRY_WAIT_MS
        while (true) {
            val fetchedAfter = synchronized(cache) { forgotten }
            when (val attempt = places.withPermit { attempt(source, picture) }) {
                is Attempt.Drawn -> return attempt.picture.also { keep(picture, it, fetchedAfter) }
                Attempt.Missing -> return null
                Attempt.Later -> delay(wait)
            }
            wait = (wait * 2).coerceAtMost(LONGEST_RETRY_WAIT_MS)
        }
    }

    private suspend fun attempt(source: PictureSource, picture: DrawnPicture): Attempt =
        withContext(decodeContext) {
            when (val fetched = source.fetch(picture.name)) {
                is Fetched.Bytes -> decode(fetched.bytes, picture)?.let(Attempt::Drawn) ?: Attempt.Missing
                Fetched.Later -> Attempt.Later
                Fetched.Missing -> Attempt.Missing
            }
        }

    // Anything that isn't a picture of a sensible size, or that the TV has no memory left to decode, draws nothing,
    // leaving the slot's placeholder tone.
    private fun decode(bytes: ByteArray, picture: DrawnPicture): ImageBitmap? = try {
        decoded(bytes, picture)?.asImageBitmap()
    } catch (full: OutOfMemoryError) {
        null
    }

    private fun decoded(bytes: ByteArray, picture: DrawnPicture): Bitmap? {
        if (picture.width <= 0 || picture.height <= 0) return null
        val stored = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, stored)
        if (stored.outWidth <= 0 || stored.outHeight <= 0) return null
        if (stored.outWidth.toLong() * stored.outHeight > LARGEST_PICTURE_PIXELS) return null
        val turn = Turn.of(bytes)
        val (width, height) = fitted(turn.shown(stored.outWidth, stored.outHeight), picture)
        // Halved to no more than twice the fitted size each way, whatever the picture's shape, before it is decoded.
        val (storedWidth, storedHeight) = turn.shown(width, height)
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(stored, storedWidth, storedHeight) }
        val sampled = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        return toSize(sampled, turn, width, height)
    }

    // The largest the picture is inside its slot, its shape kept: a picture of another shape is never stretched.
    private fun fitted(shown: Pair<Int, Int>, picture: DrawnPicture): Pair<Int, Int> {
        val (shownWidth, shownHeight) = shown
        val scale = minOf(picture.width.toFloat() / shownWidth, picture.height.toFloat() / shownHeight)
        val width = (shownWidth * scale).roundToInt().coerceIn(1, picture.width)
        val height = (shownHeight * scale).roundToInt().coerceIn(1, picture.height)
        return width to height
    }

    // The largest halving that still leaves the picture at least as large as it is drawn.
    private fun sampleSize(stored: BitmapFactory.Options, width: Int, height: Int): Int {
        var size = 1
        while (stored.outWidth / (size * 2) >= width && stored.outHeight / (size * 2) >= height) {
            size *= 2
        }
        return size
    }

    // Turned upright as the picture says, then scaled to the size it is drawn, in one step.
    private fun toSize(decoded: Bitmap, turn: Turn, width: Int, height: Int): Bitmap {
        val (turnedWidth, turnedHeight) = turn.shown(decoded.width, decoded.height)
        val matrix = turn.matrix().apply { postScale(width.toFloat() / turnedWidth, height.toFloat() / turnedHeight) }
        val drawn = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (drawn !== decoded) decoded.recycle()
        return drawn
    }
}

// The picture once decoded; null until then, or for no picture.
@Composable
fun rememberPicture(picture: DrawnPicture?): ImageBitmap? {
    val source = LocalPictureSource.current
    // Keyed by the picture, so a slot never shows the picture it showed before for a frame.
    val loaded = remember(picture) { mutableStateOf(picture?.let(Pictures::cached)) }
    LaunchedEffect(picture) {
        if (picture == null || loaded.value != null) return@LaunchedEffect
        loaded.value = Pictures.load(source, picture)
    }
    return loaded.value
}
