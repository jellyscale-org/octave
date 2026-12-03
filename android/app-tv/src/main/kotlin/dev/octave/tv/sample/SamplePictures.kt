package dev.octave.tv.sample

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.CoroutineContext

// A picture as it is drawn: its file in `sample-art`, and its size on screen in pixels.
data class DrawnPicture(val name: String, val width: Int, val height: Int)

// More than every sample picture Home draws at once, at the sizes it draws them.
private const val CACHE_BYTES = 16 * 1024 * 1024
private const val BYTES_PER_PIXEL = 4

// The invented pictures, each decoded at the size it is drawn and never larger, off the main thread, and kept while
// there is room.
object SamplePictures {
    private val cache = object : LruCache<DrawnPicture, ImageBitmap>(CACHE_BYTES) {
        override fun sizeOf(key: DrawnPicture, value: ImageBitmap) = value.width * value.height * BYTES_PER_PIXEL
    }

    // Where pictures are decoded: off the main thread. Tests decode where they ask, to draw each frame alike.
    internal var decodeContext: CoroutineContext = Dispatchers.IO

    fun cached(picture: DrawnPicture): ImageBitmap? = cache.get(picture)

    suspend fun load(assets: AssetManager, picture: DrawnPicture): ImageBitmap? {
        cached(picture)?.let { return it }
        val decoded = withContext(decodeContext) { decode(assets, picture) } ?: return null
        cache.put(picture, decoded)
        return decoded
    }

    // A missing file draws nothing, leaving the slot's placeholder tone.
    private fun decode(assets: AssetManager, picture: DrawnPicture): ImageBitmap? = try {
        val stored = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        assets.open(path(picture)).use { BitmapFactory.decodeStream(it, null, stored) }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(stored, picture) }
        assets.open(path(picture)).use { BitmapFactory.decodeStream(it, null, options) }
            ?.let { toSize(it, picture) }
            ?.asImageBitmap()
    } catch (unreadable: IOException) {
        null
    }

    private fun path(picture: DrawnPicture) = "sample-art/${picture.name}"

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
    val assets = LocalContext.current.assets
    // Keyed by the picture, so a slot never shows the picture it showed before for a frame.
    val loaded = remember(picture) { mutableStateOf(picture?.let(SamplePictures::cached)) }
    LaunchedEffect(picture) {
        if (picture == null || loaded.value != null) return@LaunchedEffect
        loaded.value = SamplePictures.load(assets, picture)
    }
    return loaded.value
}
