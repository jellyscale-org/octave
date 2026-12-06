package dev.octave.tv.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import dev.octave.tv.grid.Icon
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.capLineBelow
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.hangsOut
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private val SHEET_PADDING_X = 56.tvDp

// From the sheet's edge to the heading's cap line, and from the hint's baseline to the edge.
private val SHEET_PADDING_Y = Tokens.sysSpaceXl.tvDp
private val COLUMN_GAP = 48.tvDp
private val COLUMN_WIDTH = 560.tvDp
private val LARGE_COLUMN_WIDTH = 760.tvDp
private val ROW_PADDING_X = 24.tvDp
private val ROW_GAP = Tokens.sysSpaceXs.tvDp
private val CHECK_GAP = 16.tvDp
private const val NAME_LINES = 2

// Subtitles and audio in the middle of the screen over the scrim: Subtitles at the left, Audio at the right, each
// a list with a rose check on the track in use. Always composed, like the band, and drawn only while open.
//
// shortcut: the Size and Style columns and their sample line are not built; subtitles look as the TV's caption
// settings say. Every track is listed: "Show only my languages" waits for Settings.
@Composable
internal fun BoxScope.TracksOverlay(controls: PlayerControls) {
    val open = controls.shown == Shown.Tracks && !controls.failed
    val colors = OctaveColors
    Box(
        Modifier
            .matchParentSize()
            .drawWithContent { if (open) drawContent() }
            .then(if (open) Modifier else Modifier.clearAndSetSemantics {})
            .background(colors.scrim),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(vertical = Tokens.sysSpaceInsetY.tvDp, horizontal = Tokens.sysSpaceInsetX.tvDp)
                .background(colors.sheetFill, cornerShape(OctaveCorners.large))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SHEET_PADDING_X, vertical = SHEET_PADDING_Y),
        ) {
            OctaveText(
                sharedWords(SharedR.string.heading_subtitles_and_audio),
                OctaveType.heading,
                Modifier.capLineBelow(0.dp, OctaveType.heading).semantics { heading() },
                color = colors.textDisplay,
            )
            // The lists' words sit on the heading's edge, their rings hanging out.
            Row(Modifier.hangsOut(ROW_PADDING_X), horizontalArrangement = Arrangement.spacedBy(COLUMN_GAP)) {
                TrackColumn(controls, TrackColumn.Subtitles, sharedWords(SharedR.string.heading_subtitles))
                TrackColumn(controls, TrackColumn.Audio, sharedWords(SharedR.string.heading_audio))
            }
            OctaveText(
                sharedWords(SharedR.string.player_tracks_hint_tv),
                OctaveType.meta,
                Modifier.capLineBelow(Tokens.sysSpaceL.tvDp, OctaveType.meta),
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun TrackColumn(controls: PlayerControls, column: TrackColumn, heading: String) {
    val width = if (isLargeText()) LARGE_COLUMN_WIDTH else COLUMN_WIDTH
    Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
        OctaveText(
            heading,
            OctaveType.subheading,
            Modifier
                .padding(start = ROW_PADDING_X, bottom = Tokens.sysSpaceM.tvDp - ROW_GAP)
                .capLineBelow(Tokens.sysSpaceL.tvDp, OctaveType.subheading)
                .semantics { heading() },
            color = OctaveColors.textSecondary,
        )
        controls.rows(column).forEachIndexed { index, row ->
            TrackRowItem(controls, column, index, row)
        }
    }
}

// A track's name and, on the one in use, the rose check. Focus is the ring, never a fill. Every row keeps room for
// two lines of name and for the check, so the rows keep one pitch and nothing moves as focus or the choice moves.
@Composable
private fun TrackRowItem(controls: PlayerControls, column: TrackColumn, index: Int, row: TrackRow) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val name = trackName(row)
    val label = OctaveType.label
    val twoLines = with(LocalDensity.current) { (label.fontSize * label.lineHeight.value * NAME_LINES).toDp() }
    val check = Tokens.sysSizeIcon.tvDp
    Row(
        Modifier
            .fillMaxWidth()
            .height(max(controlSize(), twoLines))
            .focusRequester(controls.rowRequester(row))
            .focusProperties { canFocus = controls.shown == Shown.Tracks && !controls.failed }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) controls.focusedRow(column, index)
            }
            .semantics {
                contentDescription = name
                selected = row.inUse
            }
            .clickable(interactionSource = null, indication = null, role = Role.RadioButton) { controls.choose(row) }
            .focusRing(focused, colors.focusRing)
            .padding(horizontal = ROW_PADDING_X),
        horizontalArrangement = Arrangement.spacedBy(CHECK_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(name, label, Modifier.weight(1f), maxLines = NAME_LINES)
        Box(Modifier.size(check)) {
            if (row.inUse) Icon(SharedR.drawable.ic_check, check, colors.accentMark)
        }
    }
}
