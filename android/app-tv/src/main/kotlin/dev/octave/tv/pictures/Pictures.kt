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
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

// More than every picture Home draws at once, at the sizes it draws them.
private const val CACHE_BYTES = 16 * 1024 * 1024
private const val BYTES_PER_PIXEL = 4

// How many pictures are fetched and decoded at once, so their bytes in memory stay bounded.
private const val AT_ONCE = 3

// A server too busy to send a picture is asked again after 1 second, then each time after twice as long, up to 16.
private const val FIRST_BUSY_WAIT_MS = 1_000L
private const val LONGEST_BUSY_WAIT_MS = 16_000L

// A picture far out of its slot's shape still decodes far larger than it is drawn: it is not drawn at all.
private const val MOST_PIXELS_PER_DRAWN_PIXEL = 16L

// One try at drawing a picture.
private sealed interface Attempt {
    class Drawn(val picture: ImageBitmap) : Attempt

    data object Busy : Attempt

    data object Missing : Attempt
}

// Pictures, each decoded at the size it is drawn and never larger, off the main thread, and kept while there is room.
object Pictures {
    private val cache = object : LruCache<DrawnPicture, ImageBitmap>(CACHE_BYTES) {
        override fun sizeOf(key: DrawnPicture, value: ImageBitmap) = value.width * value.height * BYTES_PER_PIXEL
    }

    // Where pictures are fetched and decoded: off the main thread. Tests decode where they ask, to draw each frame
    // alike.
    internal var decodeContext: CoroutineContext = Dispatchers.IO.limitedParallelism(AT_ONCE)

    fun cached(picture: DrawnPicture): ImageBitmap? = cache.get(picture)

    // Too busy is asked again for as long as the picture is wanted, never shown as no picture.
    suspend fun load(source: PictureSource, picture: DrawnPicture): ImageBitmap? {
        cached(picture)?.let { return it }
        var wait = FIRST_BUSY_WAIT_MS
        while (true) {
            when (val attempt = withContext(decodeContext) { attempt(source, picture) }) {
                is Attempt.Drawn -> return attempt.picture.also { cache.put(picture, it) }
                Attempt.Missing -> return null
                Attempt.Busy -> delay(wait)
            }
            wait = (wait * 2).coerceAtMost(LONGEST_BUSY_WAIT_MS)
        }
    }

    private fun attempt(source: PictureSource, picture: DrawnPicture): Attempt =
        when (val fetched = source.fetch(picture.name)) {
            is Fetched.Bytes -> decode(fetched.bytes, picture)?.let(Attempt::Drawn) ?: Attempt.Missing
            Fetched.Busy -> Attempt.Busy
            Fetched.Missing -> Attempt.Missing
        }

    // Anything that isn't a picture of a sensible size draws nothing, leaving the slot's placeholder tone.
    private fun decode(bytes: ByteArray, picture: DrawnPicture): ImageBitmap? {
        if (picture.width <= 0 || picture.height <= 0) return null
        val stored = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, stored)
        if (stored.outWidth <= 0 || stored.outHeight <= 0) return null
        val sample = sampleSize(stored, picture)
        val decodedPixels = (stored.outWidth / sample).toLong() * (stored.outHeight / sample)
        if (decodedPixels > picture.width.toLong() * picture.height * MOST_PIXELS_PER_DRAWN_PIXEL) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?.let { toSize(it, picture) }
            ?.asImageBitmap()
    }

    // The largest halving that still leaves the picture at least as large as it is drawn.
    private fun sampleSize(stored: BitmapFactory.Options, picture: DrawnPicture): Int {
        var size = 1
        while (stored.outWidth / (size * 2) >= picture.width && stored.outHeight / (size * 2) >= picture.height) {
            size *= 2
        }
        return size
    }

    private fun toSize(decoded: Bitmap, picture: DrawnPicture): Bitmap {
        if (decoded.width == picture.width && decoded.height == picture.height) return decoded
        val scaled = Bitmap.createScaledBitmap(decoded, picture.width, picture.height, true)
        decoded.recycle()
        return scaled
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
