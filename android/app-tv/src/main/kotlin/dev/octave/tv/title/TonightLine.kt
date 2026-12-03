package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.octave.tv.R
import dev.octave.tv.grid.Icon
import dev.octave.tv.grid.MINUTE_MILLIS
import dev.octave.tv.home.clockTime
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A choice's height and padding, and how much they grow with the text, in canvas pixels. A choice holds a single
// digit, so it is padded wider than a quick filter, to the design's width.
private const val CHIP_HEIGHT = 64
private const val CHIP_GROWTH = 32
private const val CHECK_SIZE = 28
private const val CHECK_GAP = 10
private const val CHIP_PADDING = 28
private const val CHIP_PADDING_GROWTH = 19
private val OUTLINE = 2.tvDp

private val LINE_GAP = 16.tvDp
private val LABEL_END = 8.tvDp
private val STOP_AFTER_START = 24.tvDp
private val STOP_AFTER_PADDING_X = 18.tvDp
private val STOP_AFTER_GAP = 14.tvDp

// The switch: its track, and the knob inside it.
private val TRACK_WIDTH = 64.tvDp
private val TRACK_HEIGHT = 36.tvDp
private val KNOB = 22.tvDp
private val KNOB_INSET = 5.tvDp

private fun canvas(pixels: Float): Dp = (pixels / 2f).dp

// "Tonight", the choices of 1, 2 or 3 episodes (only as many as are left), "episodes", then the Stop after switch,
// on one line that wraps, whole, at larger text.
@Composable
internal fun TonightLine(state: ShowPageState) {
    // Where the first choice and Stop after sit, so Up and Down know when Stop after has a line of its own.
    val lines = remember(state) { FloatArray(2) }
    FlowRow(
        // One group for screen readers, after its visible name.
        Modifier
            .semantics { isTraversalGroup = true }
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(LINE_GAP),
        verticalArrangement = Arrangement.spacedBy(LINE_GAP),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(stringResource(SharedR.string.heading_tonight), OctaveType.label, Modifier.padding(end = LABEL_END))
        (1..state.tonight.size).forEach { count ->
            val placed = if (count == 1) Modifier.onPlaced { lines[0] = it.positionInParent().y } else Modifier
            CountChip(state, count, placed)
        }
        OctaveText(stringResource(R.string.tonight_episodes), OctaveType.label)
        StopAfter(
            state,
            Modifier
                .padding(start = STOP_AFTER_START)
                .onPlaced {
                    lines[1] = it.positionInParent().y
                    state.stopAfterBelow = lines[1] > lines[0] + it.size.height / 2
                },
        )
    }
}

// A radio choice drawn as a quick filter: the chosen one has the check and rose words on the rose tint, and every
// choice keeps its width either way. Choosing one never plays and never moves focus.
@Composable
private fun CountChip(state: ShowPageState, count: Int, modifier: Modifier) {
    var focused by remember { mutableStateOf(false) }
    val chosen = state.tonightCount == count
    val scale = LocalDensity.current.fontScale
    val height = canvas(CHIP_HEIGHT + CHIP_GROWTH * (scale - 1f))
    val check = canvas(CHECK_SIZE * scale)
    val padding = canvas(CHIP_PADDING + CHIP_PADDING_GROWTH * scale)
    val checkRoom = check + CHECK_GAP.tvDp
    val colors = OctaveColors
    val words = if (chosen) colors.textAccent else colors.textPrimary
    val name = sharedWords(SharedR.string.tonight_episode_count, "count" to count)
    Row(
        modifier
            .heightIn(min = height)
            .focusRequester(state.counts[count - 1])
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Count(count))
            }
            .semantics { contentDescription = name }
            .selectable(chosen, interactionSource = null, indication = null, role = Role.RadioButton) {
                state.chooseCount(count)
            }
            .focusRing(focused, colors.focusRing, corner = height / 2)
            .background(if (chosen) colors.accentTint else Color.Transparent, CircleShape)
            .border(OUTLINE, if (chosen) colors.accentMark else colors.lineStrong, CircleShape)
            .padding(horizontal = if (chosen) padding - checkRoom / 2 else padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (chosen) {
            Icon(SharedR.drawable.ic_check, check, words)
            Spacer(Modifier.width(CHECK_GAP.tvDp))
        }
        OctaveText(count.toString(), OctaveType.label, color = words)
    }
}

// "Stop after E5", its word On or Off, and the switch.
@Composable
private fun StopAfter(state: ShowPageState, modifier: Modifier) {
    var focused by remember { mutableStateOf(false) }
    val page = state.page
    val episode = episodeInSentence(page, state.stopsAfter, state.next.season)
    val name = sharedWords(SharedR.string.tonight_stop_after, "episode" to episode)
    val on = state.stopAfter
    val shape = cornerShape(OctaveCorners.small)
    val height = if (isLargeText()) Tokens.sysLargeTextControl else Tokens.sysSizeControl
    Row(
        modifier
            .heightIn(min = height.tvDp)
            .focusRequester(state.stopAfterSwitch)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.StopAfter)
            }
            .semantics { contentDescription = name }
            .toggleable(on, interactionSource = null, indication = null, role = Role.Switch) {
                state.switchStopAfter()
            }
            .focusRing(focused, OctaveColors.focusRing)
            .border(OUTLINE, OctaveColors.lineStrong, shape)
            .padding(horizontal = STOP_AFTER_PADDING_X),
        horizontalArrangement = Arrangement.spacedBy(STOP_AFTER_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(name, OctaveType.label)
        OctaveText(stringResource(if (on) SharedR.string.state_on else SharedR.string.state_off), OctaveType.meta)
        Switch(on)
    }
}

@Composable
private fun Switch(on: Boolean) {
    val colors = OctaveColors
    val track = RoundedCornerShape(TRACK_HEIGHT / 2)
    val knobAt = if (on) TRACK_WIDTH - KNOB - KNOB_INSET - OUTLINE else KNOB_INSET - OUTLINE
    Box(
        Modifier
            .size(TRACK_WIDTH, TRACK_HEIGHT)
            .background(if (on) colors.accentTint else Color.Transparent, track)
            .border(OUTLINE, if (on) colors.accentMark else colors.lineStrong, track),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = knobAt + OUTLINE)
                .size(KNOB)
                .background(if (on) colors.focusRing else colors.textSecondary, CircleShape),
        )
    }
}

// "E4 and E5, finished by 22:46": which episodes, and when they finish from the viewer's place. Announced as it
// changes.
@Composable
internal fun TonightSentence(state: ShowPageState) {
    val page = state.page
    val chosen = state.tonight.take(state.tonightCount)
    val names = chosen.map { episodeInSentence(page, it, state.next.season) }
    val minutes = chosen.mapIndexed { index, at ->
        val facts = page.episode(at)
        if (index == 0) facts.minutesToGo() else facts.minutes
    }.sum()
    val list = sharedWords(
        SharedR.string.format_episode_list,
        "count" to names.size,
        "first" to names.first(),
        "middle" to names.drop(1).dropLast(1).joinToString(", "),
        "last" to names.last(),
    )
    val finished = clockTime(currentMinute() + minutes * MINUTE_MILLIS)
    OctaveText(
        sharedWords(SharedR.string.tonight_finished_by, "episodes" to list, "time" to finished),
        OctaveType.body.copy(fontFeatureSettings = "ss05, tnum"),
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
