package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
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
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.runningTime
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

private val BUTTONS_GAP = 16.tvDp
private val BUTTON_PADDING_X = 28.tvDp
private val ICON_GAP = 14.tvDp
private const val ICON_SIZE = 32

// Resume (or Play) on its own line, the play button carrying the place; under it the watched button and More,
// wrapping at large text as buttons do. `fill` takes the column's width.
@Composable
internal fun FilmActions(state: FilmPageState, fill: Boolean, modifier: Modifier = Modifier) {
    Column(modifier) {
        FilmPlayButton(state, if (fill) Modifier.fillMaxWidth() else Modifier)
        FlowRow(
            Modifier.padding(top = BUTTONS_GAP).drawnOnlyWhole(),
            horizontalArrangement = Arrangement.spacedBy(BUTTONS_GAP),
            verticalArrangement = Arrangement.spacedBy(BUTTONS_GAP),
        ) {
            state.underPlay.forEach { button -> UnderPlayButton(state, button) }
        }
    }
}

// "Resume" with "1 h 12 min left, ends at 22:52" and the ring; or "Play" with "Ends at 23:14".
@Composable
private fun FilmPlayButton(state: FilmPageState, modifier: Modifier) {
    val film = state.page.film
    val place = film.place?.takeIf { state.hasPlace }
    val now = currentMinute()
    val action = stringResource(if (place != null) SharedR.string.action_resume else SharedR.string.action_play)
    val spoken = spokenPlay(action, spokenPlayLine(place?.minutesLeft, film.minutes, now))
    PlayButton(
        action,
        playLine(place?.minutesLeft, film.minutes, now),
        spoken,
        place?.watched,
        state.buttonRequesters.getValue(FilmButton.Primary),
        modifier.drawnOnlyWhole(),
        onFocused = { state.focused(FilmSpot.Button(FilmButton.Primary)) },
        onClick = state::playPrimary,
    )
}

@Composable
private fun UnderPlayButton(state: FilmPageState, button: FilmButton) {
    val onFocused = { state.focused(FilmSpot.Button(button)) }
    when (button) {
        FilmButton.Primary -> Unit
        FilmButton.Watched -> WatchedButton(state, onFocused)
        FilmButton.More -> MoreButton(
            stringResource(SharedR.string.action_more),
            state.buttonRequesters.getValue(button),
            onFocused = onFocused,
            onClick = state::openMore,
        )
    }
}

// Start over in More gives the running time and when it ends from now: "2 h 28 min, ends at 00:08".
@Composable
internal fun startOverDetail(state: FilmPageState, action: SheetAction): SheetDetail? {
    if (action != SheetAction.StartOver) return null
    val minutes = state.page.film.minutes ?: return null
    val now = currentMinute()
    return SheetDetail(endsAt(runningTime(minutes), now, minutes), endsAt(spokenLength(minutes), now, minutes))
}

// "Mark watched", then "Watched" with its check in rose on the rose tint. For a screen reader it is a toggle named
// "Watched", read as on or off.
@Composable
private fun WatchedButton(state: FilmPageState, onFocused: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val on = state.watched
    val named = stringResource(SharedR.string.state_watched)
    val label = if (on) named else stringResource(SharedR.string.action_mark_watched_short)
    val height = if (isLargeText()) Tokens.sysLargeTextControl else Tokens.sysSizeControl
    Box(
        Modifier
            .heightIn(min = height.tvDp)
            .focusRequester(state.buttonRequesters.getValue(FilmButton.Watched))
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics { contentDescription = named }
            .toggleable(on, interactionSource = null, indication = null, role = Role.Switch) {
                state.toggleWatched()
            }
            .focusRing(focused, colors.focusRing)
            .background(if (on) colors.accentTint else colors.surfaceControl, cornerShape(OctaveCorners.small))
            .padding(horizontal = BUTTON_PADDING_X),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(ICON_GAP), verticalAlignment = Alignment.CenterVertically) {
            Icon(SharedR.drawable.ic_check, scaled(ICON_SIZE), if (on) colors.textAccent else colors.textPrimary)
            OctaveText(label, OctaveType.label)
        }
    }
}
