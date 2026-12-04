package dev.octave.tv.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import dev.octave.tv.grid.Icon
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

private val BAND_TOP = Tokens.sysSpaceL.tvDp
private val PART_GAP = Tokens.sysSpaceM.tvDp
private val BUTTON_GAP = Tokens.sysSpaceS.tvDp
private val BUTTON_PADDING_X = 28.tvDp
private val ICON_GAP = 14.tvDp

// The band along the foot of the screen, on its solid ground: the title, a line saying what is happening, the
// timeline, then the buttons. It is always composed, so that a key can focus a control in the same step as the band
// appears; hidden, it draws nothing and nothing in it can take focus. With only the timeline asked for, the buttons
// take no room.
@Composable
internal fun BoxScope.Band(title: String, controls: PlayerControls, waiting: Boolean) {
    val shown = controls.shown
    val visible = (shown != Shown.Nothing || waiting) && !controls.failed
    val colors = OctaveColors
    Column(
        Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .drawWithContent { if (visible) drawContent() }
            .then(if (visible) Modifier else Modifier.clearAndSetSemantics {})
            .background(colors.playerBand)
            .padding(
                start = Tokens.sysSpaceInsetX.tvDp,
                end = Tokens.sysSpaceInsetX.tvDp,
                top = BAND_TOP,
                bottom = Tokens.sysSpaceInsetY.tvDp,
            ),
        verticalArrangement = Arrangement.spacedBy(PART_GAP),
    ) {
        TitleLines(title, statusLine(controls, waiting))
        Timeline(controls)
        BandButtons(controls, Modifier.collapsed { controls.shown != Shown.Band && controls.shown != Shown.Tracks })
    }
}

// The title, and under it what is happening, if anything: a wait, or where the film resumed.
@Composable
private fun TitleLines(title: String, status: String?) {
    Column {
        OctaveText(title, OctaveType.subheading, color = OctaveColors.playerTextPrimary, maxLines = 1)
        status?.let { OctaveText(it, OctaveType.meta, color = OctaveColors.playerTextSecondary) }
    }
}

@Composable
private fun statusLine(controls: PlayerControls, waiting: Boolean): String? {
    if (waiting) return sharedWords(SharedR.string.state_buffering)
    val resumed = controls.resumedAt ?: return null
    return sharedWords(SharedR.string.player_resumed_at, "time" to clockOf(resumed))
}

// Back and Forward by the skip step, and Pause or Play, at the left; Subtitles and audio at the right.
@Composable
private fun BandButtons(controls: PlayerControls, modifier: Modifier) {
    val step = (controls.skipMs() / 1000).toInt()
    val playing = !controls.paused
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Row(horizontalArrangement = Arrangement.spacedBy(BUTTON_GAP)) {
            IconButton(
                controls,
                BandControl.SkipBack,
                skipBackIcon(step),
                sharedWords(SharedR.string.action_skip_back, "count" to step),
            )
            IconButton(
                controls,
                BandControl.PlayPause,
                if (playing) SharedR.drawable.ic_pause else SharedR.drawable.ic_play,
                sharedWords(if (playing) SharedR.string.action_pause else SharedR.string.action_play),
            )
            IconButton(
                controls,
                BandControl.SkipForward,
                skipForwardIcon(step),
                sharedWords(SharedR.string.action_skip_forward, "count" to step),
            )
        }
        // shortcut: Playback (speed and the sleep timer) and How it plays are not in the band yet; speed waits for
        // Playback, so the player's normal-speed guard for passed-through DTS and TrueHD is never asked to act.
        TextButton(
            controls,
            BandControl.Tracks,
            SharedR.drawable.ic_subtitles_and_audio,
            sharedWords(SharedR.string.action_subtitles_and_audio),
        )
    }
}

// The pair for the step in use, so an icon never shows a number the press doesn't skip (foundations, §7).
private fun skipBackIcon(seconds: Int): Int = when (seconds) {
    5 -> SharedR.drawable.ic_skip_back_5
    30 -> SharedR.drawable.ic_skip_back_30
    else -> SharedR.drawable.ic_skip_back_10
}

private fun skipForwardIcon(seconds: Int): Int = when (seconds) {
    5 -> SharedR.drawable.ic_skip_forward_5
    30 -> SharedR.drawable.ic_skip_forward_30
    else -> SharedR.drawable.ic_skip_forward_10
}

@Composable
private fun IconButton(controls: PlayerControls, control: BandControl, icon: Int, name: String) {
    BandButton(controls, control, name, Modifier.widthIn(min = controlSize())) {
        Icon(icon, iconSize(), OctaveColors.playerTextPrimary)
    }
}

@Composable
private fun TextButton(controls: PlayerControls, control: BandControl, icon: Int, label: String) {
    BandButton(controls, control, label, Modifier.padding(horizontal = BUTTON_PADDING_X)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ICON_GAP), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, iconSize(), OctaveColors.playerTextPrimary)
            OctaveText(label, OctaveType.label, color = OctaveColors.playerTextPrimary)
        }
    }
}

// A button on the control tone, the ring round it when focused.
@Composable
private fun BandButton(
    controls: PlayerControls,
    control: BandControl,
    name: String,
    inner: Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    Box(
        Modifier
            .heightIn(min = controlSize())
            .focusRequester(controls.requesters.getValue(control))
            .focusProperties { canFocus = controls.shown == Shown.Band && !controls.failed }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) controls.focused(control)
            }
            .semantics { contentDescription = name }
            .clickable(interactionSource = null, indication = null, role = Role.Button) { controls.activate(control) }
            .focusRing(focused, colors.focusRing)
            .background(colors.surfaceControl, cornerShape(OctaveCorners.small))
            .then(inner),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
internal fun controlSize(): Dp = (if (isLargeText()) Tokens.sysLargeTextControl else Tokens.sysSizeControl).tvDp

@Composable
private fun iconSize(): Dp = (if (isLargeText()) Tokens.sysLargeTextIcon else Tokens.sysSizeIcon).tvDp

// Laid out and placed, so it can take focus at once, but with no room and nothing drawn while `hidden`.
private fun Modifier.collapsed(hidden: () -> Boolean): Modifier = this
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = if (hidden()) 0 else placeable.height
        layout(placeable.width, height) { placeable.place(0, 0) }
    }
    .drawWithContent { if (!hidden()) drawContent() }
