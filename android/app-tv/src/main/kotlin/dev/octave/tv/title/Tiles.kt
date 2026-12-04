package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import dev.octave.tv.grid.Icon
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val TILE_GAP = 24.tvDp
private val TILE_PADDING_X = 8.tvDp
private val TILE_PADDING_Y = 14.tvDp
private val ICON_GAP = 8.tvDp
private const val ICON = 36

// Tall enough for an icon over two lines of words, so every tile is one height at the default text size.
private const val TILE_HEIGHT = 144

// The tiles in one row, each `width` wide, as tall as the tallest: an icon over its label, on the control tone.
// Start over plays from the start. shortcut: Mark as watched and More do nothing yet; they need the server's place
// actions.
@Composable
internal fun FilmTiles(state: FilmPageState, width: Dp, modifier: Modifier = Modifier) {
    Row(modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) {
        state.tiles.forEach { tile ->
            val (label, icon) = tileFace(state, tile)
            Tile(
                label,
                icon,
                width,
                Modifier.focusRequester(state.tileRequesters.getValue(tile)),
                onFocused = { state.focused(FilmSpot.Tile(tile)) },
                onClick = { if (tile == FilmTile.StartOver) state.startOver() },
            )
        }
    }
}

@Composable
private fun tileFace(state: FilmPageState, tile: FilmTile): Pair<String, Int> = when (tile) {
    FilmTile.StartOver -> stringResource(SharedR.string.action_start_over) to SharedR.drawable.ic_start_over
    FilmTile.Mark -> markFace(state.page.film.watched)
    FilmTile.More -> stringResource(SharedR.string.action_more) to SharedR.drawable.ic_more
}

@Composable
private fun markFace(watched: Boolean): Pair<String, Int> {
    if (watched) return stringResource(SharedR.string.action_mark_not_watched) to SharedR.drawable.ic_mark_not_watched
    return stringResource(SharedR.string.action_mark_watched) to SharedR.drawable.ic_check
}

// Named by its label; the icon is decorative.
@Composable
private fun Tile(label: String, icon: Int, width: Dp, modifier: Modifier, onFocused: () -> Unit, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    Column(
        modifier
            .drawnOnlyWhole()
            .width(width)
            .heightIn(min = scaled(TILE_HEIGHT))
            .fillMaxHeight()
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics { contentDescription = label }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .focusRing(focused, colors.focusRing)
            .background(colors.surfaceControl, cornerShape(OctaveCorners.small))
            .padding(horizontal = TILE_PADDING_X, vertical = TILE_PADDING_Y),
        verticalArrangement = Arrangement.spacedBy(ICON_GAP, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, scaled(ICON), colors.textPrimary)
        OctaveText(
            label,
            OctaveType.label.copy(textAlign = TextAlign.Center),
            maxLines = if (isLargeText()) Int.MAX_VALUE else 2,
        )
    }
}
