package dev.octave.tv.signin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.floor

private val QR_PADDING = 16.tvDp
private val QR_CORNER = 12.tvDp

// The link as a QR code's modules, with no margin of its own: the light frame around it is the quiet zone.
internal fun qrModules(link: String): BitMatrix = QRCodeWriter().encode(
    link,
    BarcodeFormat.QR_CODE,
    0,
    0,
    mapOf(EncodeHintType.MARGIN to 0, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M),
)

// Dark modules on a light square, each a whole number of pixels so a camera reads clean edges.
@Composable
internal fun QrCode(link: String, spoken: String, size: Dp, modifier: Modifier = Modifier) {
    val modules = remember(link) { qrModules(link) }
    Box(
        modifier
            .size(size)
            .background(OctaveColors.textPrimary, cornerShape(QR_CORNER))
            .padding(QR_PADDING)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cell = floor(this.size.minDimension / modules.width)
            val start = (this.size.minDimension - cell * modules.width) / 2
            for (row in 0 until modules.height) {
                for (column in 0 until modules.width) {
                    if (!modules[column, row]) continue
                    drawRect(Color.Black, Offset(start + column * cell, start + row * cell), Size(cell, cell))
                }
            }
        }
    }
}
