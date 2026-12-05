package dev.octave.tv

import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import dev.octave.tv.signin.approvalLink
import dev.octave.tv.signin.approvalPage
import dev.octave.tv.signin.qrModules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val QUIET_ZONE = 4
private const val WHITE = 0xFFFFFF
private const val SCALE = 4

// What the QR code on the TV opens: the server's approval page with the code after #code=, which no browser sends.
class ApprovalLinkTest {
    @Test
    fun theQrCodeOpensTheApprovalPageWithTheCode() {
        val page = approvalPage("https://watch.example.com/tv") ?: error("an https page is linked")

        val link = approvalLink(page, "BDFG-HJKL")

        assertEquals("https://watch.example.com/tv#code=BDFG-HJKL", link)
        assertEquals(link, decode(link))
    }

    @Test
    fun onlyHttpsOrPlainHttpAtHomeIsLinked() {
        listOf("https://watch.example.com/tv", "http://watch.home.arpa/tv", "http://192.168.1.20:8096/tv").forEach {
            assertEquals(it, approvalPage(it)?.let { page -> approvalLink(page, "X").substringBefore('#') })
        }
        listOf("http://watch.example.com/tv", "octave://approve", "javascript:alert(1)", "", "https://x.example/tv#a")
            .forEach { assertNull(it, approvalPage(it)) }
    }

    // Reads the modules back as a camera would, with the light margin a reader needs around them.
    private fun decode(link: String): String {
        val modules = qrModules(link)
        val side = (modules.width + 2 * QUIET_ZONE) * SCALE
        val pixels = IntArray(side * side) { index ->
            val column = index % side / SCALE - QUIET_ZONE
            val row = index / side / SCALE - QUIET_ZONE
            val inside = column in 0 until modules.width && row in 0 until modules.height
            if (inside && modules[column, row]) 0 else WHITE
        }
        val bitmap = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(side, side, pixels)))
        return QRCodeReader().decode(bitmap).text
    }
}
