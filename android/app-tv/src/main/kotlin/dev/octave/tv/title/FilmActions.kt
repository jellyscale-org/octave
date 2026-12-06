package dev.octave.tv.title

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.home.runningTime
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private val BUTTONS_GAP = 16.tvDp

// Resume (or Play), the play button carrying the place, then the watched button and More, on one row on the stage.
@Composable
internal fun StageActions(state: FilmPageState, modifier: Modifier = Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilmPlayButton(state, Modifier)
        state.underPlay.forEach { button -> UnderPlayButton(state, button) }
    }
}

// From 130%: Resume (or Play) on its own line; under it the watched button and More, wrapping as buttons do.
@Composable
internal fun FilmActions(state: FilmPageState, modifier: Modifier = Modifier) {
    Column(modifier) {
        FilmPlayButton(state, Modifier)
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

// The watched button reads "Mark watched", then "Watched" with its check in rose on the rose tint; for a screen
// reader it is a toggle named "Watched", read as on or off. More opens its sheet.
@Composable
private fun UnderPlayButton(state: FilmPageState, button: FilmButton) {
    val onFocused = { state.focused(FilmSpot.Button(button)) }
    val requester = state.buttonRequesters.getValue(button)
    when (button) {
        FilmButton.Primary -> Unit
        FilmButton.Watched -> RoundButton(
            SharedR.drawable.ic_check,
            stringResource(if (state.watched) SharedR.string.state_watched else SharedR.string.action_mark_watched_short),
            stringResource(SharedR.string.state_watched),
            requester,
            onFocused,
            onClick = state::toggleWatched,
            on = state.watched,
        )
        FilmButton.More -> {
            val more = stringResource(SharedR.string.action_more)
            RoundButton(SharedR.drawable.ic_more, more, more, requester, onFocused, onClick = state::openMore)
        }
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

