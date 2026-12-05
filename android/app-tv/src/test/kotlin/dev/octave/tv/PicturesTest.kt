package dev.octave.tv

import android.graphics.Bitmap
import dev.octave.tv.pictures.DrawnPicture
import dev.octave.tv.pictures.Fetched
import dev.octave.tv.pictures.PictureSource
import dev.octave.tv.pictures.Pictures
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// How a picture a library names is fetched and decoded for the slot that draws it. Each test names its own pictures:
// decoded ones are kept.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class PicturesTest {
    @Before
    fun inStep() = drawPicturesInStep()

    @Test
    fun aPictureIsDecodedAtTheSizeItIsDrawn() = runBlocking {
        val source = PictureSource { Fetched.Bytes(png(2000, 3000)) }

        val drawn = Pictures.load(source, DrawnPicture("large", 216, 324))

        assertEquals(216 to 324, drawn?.let { it.width to it.height })
    }

    @Test
    fun tooBusyIsAskedAgainUntilThePictureIsSent() = runBlocking {
        val asked = AtomicInteger()
        val source = PictureSource { if (asked.incrementAndGet() <= 2) Fetched.Later else Fetched.Bytes(png(200, 300)) }

        val drawn = Pictures.load(source, DrawnPicture("busy", 200, 300))

        assertEquals(3, asked.get())
        assertEquals(200, drawn?.width)
    }

    // A picture of another shape is drawn whole inside its slot, never stretched to it.
    @Test
    fun aPictureOfAnotherShapeKeepsItsShape() = runBlocking {
        val square = PictureSource { Fetched.Bytes(png(600, 600)) }
        val tall = PictureSource { Fetched.Bytes(png(100, 20_000)) }

        val drawnSquare = Pictures.load(square, DrawnPicture("square", 200, 300))
        val drawnTall = Pictures.load(tall, DrawnPicture("tall", 100, 150))

        assertEquals(200 to 200, drawnSquare?.let { it.width to it.height })
        assertEquals(1 to 150, drawnTall?.let { it.width to it.height })
    }

    @Test
    fun whatIsNotAPictureIsNotDrawn() = runBlocking {
        val source = PictureSource { Fetched.Bytes("<html>not a picture</html>".toByteArray()) }

        assertNull(Pictures.load(source, DrawnPicture("words", 200, 300)))
    }
}

private fun png(width: Int, height: Int): ByteArray {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
}
