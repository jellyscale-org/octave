package dev.octave.tv.pictures

import android.content.res.AssetManager
import androidx.compose.runtime.staticCompositionLocalOf
import java.io.IOException

// A picture as it is drawn: its name where its source keeps it, and its size on screen in pixels.
data class DrawnPicture(val name: String, val width: Int, val height: Int)

// What a source gave for one picture's name.
sealed interface Fetched {
    class Bytes(val bytes: ByteArray) : Fetched

    // The server is too busy just now: the same request may succeed shortly.
    data object Busy : Fetched

    // No picture to draw: none by that name, or none could be read. The slot keeps its placeholder tone.
    data object Missing : Fetched
}

// Where the pictures a library's titles name come from. A fetch blocks, so it belongs off the main thread.
fun interface PictureSource {
    fun fetch(name: String): Fetched
}

// The sample's invented pictures, by their names in the app's `sample-art` assets.
class AssetPictures(private val assets: AssetManager) : PictureSource {
    override fun fetch(name: String): Fetched = try {
        Fetched.Bytes(assets.open("sample-art/$name").use { it.readBytes() })
    } catch (missing: IOException) {
        Fetched.Missing
    }
}

// A library whose titles name pictures nobody can fetch, as the contract's example answers do.
val NoPictures = PictureSource { Fetched.Missing }

// Where the screens' pictures come from: the shown library's own.
val LocalPictureSource = staticCompositionLocalOf { NoPictures }
