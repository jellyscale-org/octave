package dev.octave.tv.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// The designed state for a title with no picture: sample data has no artwork. Screen readers get the words beside it.
@Composable
internal fun TypeCard(
    title: String,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    showTitle: () -> Boolean = { false },
) {
    // The initial is drawn, not read: it keeps its share of the picture at every text size.
    val initialSize = with(LocalDensity.current) { (height * 0.8f).toSp() }
    Box(
        modifier
            .size(width, height)
            .background(OctaveColors.placeholder)
            .clipToBounds()
            .clearAndSetSemantics {},
    ) {
        BasicText(
            text = title.take(1),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .wrapContentSize(unbounded = true)
                .padding(end = Tokens.sysSpaceS.tvDp),
            style = TextStyle(
                color = OctaveColors.surfaceControl,
                fontFamily = OctaveType.title.fontFamily,
                fontWeight = OctaveType.title.fontWeight,
                fontSize = initialSize,
            ),
        )
        OctaveText(
            title,
            OctaveType.cardTitle,
            Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = Tokens.sysSpaceXs.tvDp, vertical = Tokens.sysSpaceS.tvDp)
                .graphicsLayer { alpha = if (showTitle()) 1f else 0f },
            maxLines = 3,
        )
    }
}

@Composable
internal fun PlaceLine(watched: Float, width: Dp, modifier: Modifier = Modifier) {
    val height = Tokens.sysSizeProgress.tvDp
    val gap = Tokens.sysFocusRingOffset.tvDp
    val fill = OctaveColors.progressFill
    val track = OctaveColors.progressTrack
    Canvas(
        modifier
            .size(width, height)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(watched, 0f..1f) },
    ) {
        val fillEnd = size.width * watched.coerceIn(0f, 1f)
        // Nothing watched: the whole track, with no gap before it.
        val trackStart = if (fillEnd > 0f) fillEnd + gap.toPx() else 0f
        // The gap shows the ground, so it is left unpainted; the fill keeps its true length.
        drawSpan(fill, 0f, fillEnd)
        drawSpan(track, trackStart, size.width)
    }
}

// Draws a span measured from the start edge, mirrored in a right-to-left layout.
private fun DrawScope.drawSpan(color: Color, start: Float, end: Float) {
    if (end <= start) return
    val left = if (layoutDirection == LayoutDirection.Rtl) size.width - end else start
    drawRect(color, Offset(left, 0f), Size(end - start, size.height))
}
