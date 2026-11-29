package dev.octave.tv.ui.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.octave.design.OctaveTokensTvDark as Tokens

// A token `px` is a pixel of the 1920x1080 canvas: half a dp on Android TV.
val Int.tvDp: Dp get() = (this / 2f).dp

private fun tokenColor(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

object OctaveColors {
    val ground = tokenColor(Tokens.sysColorGround)
    val textPrimary = tokenColor(Tokens.sysColorTextPrimary)
    val textSecondary = tokenColor(Tokens.sysColorTextSecondary)
    val textOnFocus = tokenColor(Tokens.sysColorTextOnFocus)
    val accentMark = tokenColor(Tokens.sysColorAccentMark)
    val focusFill = tokenColor(Tokens.sysColorFocusFill)
    val focusRing = tokenColor(Tokens.compCardRing)
    val captionFillFocus = tokenColor(Tokens.compCardCaptionFillFocus)
    val captionTextFocus = tokenColor(Tokens.compCardCaptionTextFocus)
    val placeholder = tokenColor(Tokens.compCardPlaceholder)
    val surfaceControl = tokenColor(Tokens.sysColorSurfaceControl)
    val tabTextRest = tokenColor(Tokens.compTabTextRest)
    val tabTextSelected = tokenColor(Tokens.compTabTextSelected)
    val tabIndicator = tokenColor(Tokens.compTabIndicator)
    val progressTrack = tokenColor(Tokens.compProgressTrack)
    val progressFill = tokenColor(Tokens.compProgressFill)
}

// shortcut: the system's serif and sans stand in for Noto Serif Display and Noto Sans until the apps bundle the faces.
private fun serif(size: Int, lineHeight: Double, letterSpacing: Double) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontWeight = FontWeight.Bold,
    fontSize = (size / 2f).sp,
    lineHeight = lineHeight.em,
    letterSpacing = (letterSpacing / 2).sp,
)

private fun sans(size: Int, lineHeight: Double, weight: Int) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight(weight),
    fontSize = (size / 2f).sp,
    lineHeight = lineHeight.em,
)

object OctaveType {
    val title = serif(
        Tokens.sysTypeTitleFontSize,
        Tokens.sysTypeTitleLineHeight,
        Tokens.sysTypeTitleLetterSpacing,
    )
    val subheading = serif(
        Tokens.sysTypeSubheadingFontSize,
        Tokens.sysTypeSubheadingLineHeight,
        Tokens.sysTypeSubheadingLetterSpacing,
    )
    val cardTitle = serif(
        Tokens.sysTypeCardTitleFontSize,
        Tokens.sysTypeCardTitleLineHeight,
        Tokens.sysTypeCardTitleLetterSpacing.toDouble(),
    )
    val lead = sans(Tokens.sysTypeLeadFontSize, Tokens.sysTypeLeadLineHeight, Tokens.sysTypeLeadFontWeight)
    val note = sans(Tokens.sysTypeNoteFontSize, Tokens.sysTypeNoteLineHeight, Tokens.sysTypeNoteFontWeight)
    val label = sans(Tokens.sysTypeLabelFontSize, Tokens.sysTypeLabelLineHeight, Tokens.sysTypeLabelFontWeight)
    val meta = sans(Tokens.sysTypeMetaFontSize, Tokens.sysTypeMetaLineHeight, Tokens.sysTypeMetaFontWeight)
}

// Android TV's settings offer up to 130%, where the large-text layouts start.
@Composable
fun isLargeText(): Boolean = LocalDensity.current.fontScale >= 1.3f

@Composable
fun OctaveText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = OctaveColors.textPrimary,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

// A picture's ring sits outside it, past a gap of ground.
fun Modifier.focusRing(focused: Boolean): Modifier = drawBehind {
    if (!focused) return@drawBehind
    val width = Tokens.sysFocusRingWidth.tvDp.toPx()
    val outset = Tokens.sysFocusRingOffset.tvDp.toPx() + width / 2
    drawRect(
        color = OctaveColors.focusRing,
        topLeft = Offset(-outset, -outset),
        size = Size(size.width + 2 * outset, size.height + 2 * outset),
        style = Stroke(width),
    )
}
