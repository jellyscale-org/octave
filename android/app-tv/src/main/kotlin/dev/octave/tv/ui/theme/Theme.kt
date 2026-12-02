package dev.octave.tv.ui.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.octave.design.OctaveTokensTvDarkMoreContrast
import dev.octave.design.OctaveTokensTvDarkMoreContrastReducedMotion
import dev.octave.design.OctaveTokensTvDarkReducedMotion
import dev.octave.design.TvDarkTokens
import dev.octave.design.OctaveTokensTvDark as Tokens

// A token `px` is a pixel of the 1920x1080 canvas: half a dp on Android TV.
val Int.tvDp: Dp get() = (this / 2f).dp

private fun tokenColor(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

class OctavePalette(tokens: TvDarkTokens) {
    val ground = tokenColor(tokens.sysColorGround)
    val textPrimary = tokenColor(tokens.sysColorTextPrimary)
    val textSecondary = tokenColor(tokens.sysColorTextSecondary)
    val textOnFocus = tokenColor(tokens.sysColorTextOnFocus)
    val accentMark = tokenColor(tokens.sysColorAccentMark)
    val focusFill = tokenColor(tokens.sysColorFocusFill)
    val focusRing = tokenColor(tokens.compCardRing)
    val placeholder = tokenColor(tokens.compCardPlaceholder)
    val surfaceControl = tokenColor(tokens.sysColorSurfaceControl)
    val tabTextRest = tokenColor(tokens.compTabTextRest)
    val tabTextSelected = tokenColor(tokens.compTabTextSelected)
    val tabIndicator = tokenColor(tokens.compTabIndicator)
    val progressTrack = tokenColor(tokens.compProgressTrack)
    val progressFill = tokenColor(tokens.compProgressFill)
}

// The design's variant for the device's contrast and motion settings.
internal class ThemeVariant(val tokens: TvDarkTokens, val reducedMotion: Boolean) {
    val colors = OctavePalette(tokens)
}

private fun tokensFor(higherContrast: Boolean, reducedMotion: Boolean): TvDarkTokens = when {
    higherContrast && reducedMotion -> OctaveTokensTvDarkMoreContrastReducedMotion
    higherContrast -> OctaveTokensTvDarkMoreContrast
    reducedMotion -> OctaveTokensTvDarkReducedMotion
    else -> Tokens
}

private val LocalOctaveTheme = staticCompositionLocalOf { ThemeVariant(Tokens, reducedMotion = false) }

@Composable
internal fun OctaveTheme(higherContrast: Boolean, reducedMotion: Boolean, content: @Composable () -> Unit) {
    val theme = remember(higherContrast, reducedMotion) {
        ThemeVariant(tokensFor(higherContrast, reducedMotion), reducedMotion)
    }
    CompositionLocalProvider(LocalOctaveTheme provides theme, content = content)
}

// Follows the device's settings for as long as it is shown.
@Composable
internal fun DeviceOctaveTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val settings = remember(context) { DeviceSettings(context) }
    DisposableEffect(settings) {
        val stop = settings.watch()
        onDispose { stop() }
    }
    OctaveTheme(settings.higherContrast, settings.reducedMotion, content)
}

val OctaveColors: OctavePalette
    @Composable @ReadOnlyComposable get() = LocalOctaveTheme.current.colors

// The tokens of the variant in use: the colours and motion durations that differ by the device's settings.
internal val OctaveTokens: TvDarkTokens
    @Composable @ReadOnlyComposable get() = LocalOctaveTheme.current.tokens

// Scrolling jumps instead of gliding.
@Composable
@ReadOnlyComposable
internal fun isReducedMotion(): Boolean = LocalOctaveTheme.current.reducedMotion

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
fun Modifier.focusRing(focused: Boolean, color: Color): Modifier = drawBehind {
    if (!focused) return@drawBehind
    val width = Tokens.sysFocusRingWidth.tvDp.toPx()
    val outset = Tokens.sysFocusRingOffset.tvDp.toPx() + width / 2
    drawRect(
        color = color,
        topLeft = Offset(-outset, -outset),
        size = Size(size.width + 2 * outset, size.height + 2 * outset),
        style = Stroke(width),
    )
}
