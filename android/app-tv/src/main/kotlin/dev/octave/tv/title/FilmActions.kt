package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import dev.octave.tv.R
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.timeLeft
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

// Resume, the page's one primary, is never narrower than this.
private const val PRIMARY_LEAST = 300

// Resume (or Play), the watched button and More in one row, wrapping at large text as buttons do; then the place
// line, where there is a place: "From 1:16:00, 1 h 12 min left".
@Composable
internal fun FilmActions(state: FilmPageState, modifier: Modifier = Modifier) {
    val film = state.page.film
    val place = film.place?.takeIf { state.hasPlace }
    val position = place?.let { film.minutes?.minus(it.minutesLeft) }
    val label = stringResource(if (place != null) SharedR.string.action_resume else SharedR.string.action_play)
    val spoken = position?.let { stringResource(R.string.action_resume_from, spokenPlace(it)) } ?: label
    Column(modifier) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(BUTTONS_GAP),
            verticalArrangement = Arrangement.spacedBy(BUTTONS_GAP),
        ) {
            state.buttons.forEach { button -> ActionButton(state, button, label, spoken) }
        }
        if (place == null) return@Column
        val from = position?.let { stringResource(R.string.format_from_place, placeTime(it)) }
        val words = listOfNotNull(from, timeLeft(place.minutesLeft)).joinToString(", ")
        PlaceUnder(words, place.watched)
    }
}

@Composable
private fun ActionButton(state: FilmPageState, button: FilmButton, label: String, spoken: String) {
    val requester = state.buttonRequesters.getValue(button)
    val onFocused = { state.focused(FilmSpot.Button(button)) }
    when (button) {
        FilmButton.Primary -> PageButton(
            label,
            requester,
            Modifier.widthIn(min = scaled(PRIMARY_LEAST)),
            primary = true,
            spoken = spoken,
            leadingIcon = SharedR.drawable.ic_play,
            onFocused = onFocused,
            onClick = state::playPrimary,
        )
        FilmButton.Watched -> WatchedButton(state, onFocused)
        FilmButton.More -> MoreButton(
            stringResource(SharedR.string.action_more),
            requester,
            onFocused = onFocused,
            onClick = state::openMore,
        )
    }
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
