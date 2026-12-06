package dev.octave.tv.pictures

import android.graphics.Bitmap
import android.util.LruCache
import dev.octave.tv.ui.theme.TitleColour
import dev.octave.tv.ui.theme.colourOf
import dev.octave.tv.ui.theme.decodeColour
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Far more posters than a viewer browses in a sitting; each is a few bytes.
private const val KEPT_AT_MOST = 2_000

// Each poster's colour, worked out once and kept in memory: by server and poster name together, since two servers can
// give the same name. So a title's page usually knows its colour as it opens.
object KeptColours {
    private val kept = LruCache<String, TitleColour>(KEPT_AT_MOST)

    fun kept(server: String, name: String): TitleColour? = kept.get(keyOf(server, name))

    // A card that has decoded the poster already gives its colour from that picture.
    fun keepFrom(server: String, name: String, picture: Bitmap) {
        if (kept(server, name) != null) return
        kept.put(keyOf(server, name), colourOf(picture))
    }

    // Kept, or fetched and worked out off the main thread. Null while the poster can't be had, so it is asked again
    // next time.
    suspend fun load(server: String, name: String, source: PictureSource): TitleColour? {
        kept(server, name)?.let { return it }
        val fetched = source.fetch(name) as? Fetched.Bytes ?: return null
        val colour = withContext(Dispatchers.Default) { decodeColour(fetched.bytes) } ?: return null
        kept.put(keyOf(server, name), colour)
        return colour
    }

    private fun keyOf(server: String, name: String) = "$server $name"
}
