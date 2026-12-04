package dev.octave.tv.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.octave.tv.grid.TonightClock
import dev.octave.tv.home.clockTime
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val TRACK_AREA = 40.tvDp
private val TRACK_HEIGHT = 12.tvDp
private val TRACK_LINE = 2.tvDp
private val THUMB = 28.tvDp
private val MARK_WIDTH = 4.tvDp
private val TIMES_GAP = 24.tvDp
private val TIMES_TOP = 8.tvDp

// The timeline: a hollow track, the rose fill to the place and the thumb, with the times either side. On it Left and
// Right choose a place, marked by the thumb, the old place marked until Select.
@Composable
internal fun Timeline(controls: PlayerControls) {
    val duration = controls.state.durationMs
    val position = controls.positionMs
    val shownAt = controls.seekingTo ?: position
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val spoken = spokenTimeOf(shownAt, duration)
    val name = sharedWords(SharedR.string.player_timeline)
    val trackColors = TrackColors(colors.playerTextSecondary, colors.playerFill, colors.scrubberThumb)
    Column(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(TRACK_AREA)
                .focusRequester(controls.requesters.getValue(BandControl.Timeline))
                .focusProperties { canFocus = controls.shown == Shown.Band && !controls.failed }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) controls.focused(BandControl.Timeline)
                }
                .semantics {
                    contentDescription = name
                    stateDescription = spoken
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = shownAt.toFloat(),
                        range = 0f..(duration ?: 0L).toFloat().coerceAtLeast(1f),
                    )
                }
                .clickable(interactionSource = null, indication = null, role = Role.Button) {
                    controls.activate(BandControl.Timeline)
                }
                .focusRing(focused, colors.focusRing),
        ) {
            drawTrack(trackColors, share(shownAt, duration), controls.seekingTo?.let { share(position, duration) })
        }
        Times(shownAt, duration)
    }
}

private fun share(at: Long, duration: Long?): Float {
    if (duration == null || duration <= 0) return 0f
    return (at.toFloat() / duration).coerceIn(0f, 1f)
}

private class TrackColors(val track: Color, val fill: Color, val thumb: Color)

private fun DrawScope.drawTrack(colors: TrackColors, place: Float, oldPlace: Float?) {
    val trackHeight = TRACK_HEIGHT.toPx()
    val top = (size.height - trackHeight) / 2
    val corner = CornerRadius(trackHeight / 2)
    val line = TRACK_LINE.toPx()
    drawRoundRect(
        colors.track,
        topLeft = Offset(line / 2, top + line / 2),
        size = Size(size.width - line, trackHeight - line),
        cornerRadius = corner,
        style = Stroke(line),
    )
    drawRoundRect(colors.fill, topLeft = Offset(0f, top), size = Size(size.width * place, trackHeight), cornerRadius = corner)
    oldPlace?.let { old ->
        val mark = MARK_WIDTH.toPx()
        drawRect(colors.track, topLeft = Offset(size.width * old - mark / 2, 0f), size = Size(mark, size.height))
    }
    val thumb = THUMB.toPx()
    val thumbX = (size.width * place - thumb / 2).coerceIn(0f, size.width - thumb)
    drawRoundRect(
        colors.thumb,
        topLeft = Offset(thumbX, (size.height - thumb) / 2),
        size = Size(thumb, thumb),
        cornerRadius = CornerRadius(thumb / 4),
    )
}

// The time played at the left; at the right when the film ends and the time left, with a minus.
@Composable
private fun Times(at: Long, duration: Long?) {
    val colors = OctaveColors
    Row(
        Modifier.fillMaxWidth().padding(top = TIMES_TOP),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(clockOf(at), OctaveType.time, color = colors.playerTextPrimary)
        if (duration == null) return@Row
        val left = (duration - at).coerceAtLeast(0)
        Row(horizontalArrangement = Arrangement.spacedBy(TIMES_GAP)) {
            val ends = clockTime(TonightClock.now() + left)
            OctaveText(sharedWords(SharedR.string.player_ends_at, "time" to ends), OctaveType.time, color = colors.playerTextSecondary)
            OctaveText(sharedWords(SharedR.string.player_remaining, "time" to clockOf(left)), OctaveType.time, color = colors.playerTextPrimary)
        }
    }
}
