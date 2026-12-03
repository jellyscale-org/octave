package dev.octave.tv.title

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.octave.tv.grid.Icon
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.TightText
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A title past three lines at title size is set at subheading size; at large text, one past this many characters.
private const val TITLE_LINES = 3
private const val LARGE_TEXT_TITLE_CHARACTERS = 45

private val CHEVRON = 44.tvDp
private val SHEET_START_PADDING = 48.tvDp
private val EDGE = 2.tvDp

// The page's heading: the title in Geist Serif, whole, wrapping as it needs. A long one is set smaller, in the
// display weight, so the actions stay in view; it is never cut. `width` is the column's, or none for the whole width.
@Composable
internal fun PageTitle(title: String, width: Dp?) {
    val long = isLongTitle(title, width)
    val modifier = Modifier.semantics { heading() }
    if (long) {
        TightText(title, OctaveType.subheading.copy(fontWeight = FontWeight.Bold), modifier, OctaveColors.textDisplay)
        return
    }
    TightText(title, OctaveType.title, modifier, OctaveColors.textDisplay)
}

@Composable
private fun isLongTitle(title: String, width: Dp?): Boolean {
    if (isLargeText()) return title.length > LARGE_TEXT_TITLE_CHARACTERS
    val measurer = rememberTextMeasurer()
    val pixels = with(LocalDensity.current) { width?.roundToPx() } ?: return false
    return remember(title, pixels, measurer) {
        measurer.measure(title, OctaveType.title, constraints = Constraints(maxWidth = pixels)).lineCount > TITLE_LINES
    }
}

// The down chevron in secondary text, where more follows below. It takes its room either way, so nothing moves as
// it comes and goes; it takes no focus.
@Composable
internal fun MoreBelow(shown: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .alpha(if (shown) 1f else 0f)
            .clearAndSetSemantics {},
    ) {
        Icon(SharedR.drawable.ic_down, CHEVRON, OctaveColors.textSecondary)
    }
}

// A sheet from the right over a scrim, fading in and out. It is always there, unseen and unfocusable while closed,
// so that focus can move into it in the same step as it opens; focus stays inside it while it is open.
@Composable
internal fun PageSheet(
    open: Boolean,
    heading: String,
    isOpen: () -> Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = OctaveTokens
    val duration = if (open) tokens.sysMotionDurationEnter else tokens.sysMotionDurationExit
    val easing = if (open) tokens.sysMotionEasingEnter else tokens.sysMotionEasingExit
    val shown by animateFloatAsState(
        if (open) 1f else 0f,
        tween(duration, easing = CubicBezierEasing(easing[0], easing[1], easing[2], easing[3])),
        label = "sheet",
    )
    val width = if (isLargeText()) Tokens.sysLargeTextSheetWidth else Tokens.sysSizeSheetWidth
    val colors = OctaveColors
    val hidden = if (open) Modifier.semantics { paneTitle = heading } else Modifier.clearAndSetSemantics {}
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = shown }
            .then(hidden)
            .background(colors.scrim),
        contentAlignment = Alignment.TopEnd,
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .width(width.tvDp)
                .background(colors.sheetFill)
                .drawBehind {
                    val line = EDGE.toPx()
                    drawLine(colors.lineSubtle, Offset(line / 2, 0f), Offset(line / 2, size.height), line)
                }
                .focusProperties { onExit = { if (isOpen()) cancelFocusChange() } }
                .focusGroup()
                .padding(
                    start = SHEET_START_PADDING,
                    end = Tokens.sysSpaceInsetX.tvDp,
                    top = Tokens.sysSpaceInsetY.tvDp,
                    bottom = Tokens.sysSpaceInsetY.tvDp,
                ),
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceXs.tvDp),
        ) {
            TightText(
                heading,
                OctaveType.heading,
                Modifier
                    .padding(bottom = Tokens.sysSpaceL.tvDp - Tokens.sysSpaceXs.tvDp)
                    .semantics { heading() },
            )
            content()
        }
    }
}
