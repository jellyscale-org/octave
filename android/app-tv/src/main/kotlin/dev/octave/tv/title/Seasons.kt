package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.R
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleSeason
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import dev.octave.design.R as SharedR

private val SEASON_PADDING_X = 18.tvDp

// Never shorter than a touch target, so what Android reports is what is drawn.
private val SEASON_LEAST = 96.tvDp
private val SEASON_PADDING_Y = 14.tvDp
private val SEASONS_GAP = 8.tvDp
private val MORE_TOP = 16.tvDp
private val RING_ROOM = 8.tvDp

// The seasons, top to bottom, Specials last, each with its state under it; the open one on the raised tone with its
// name in rose. Then the show's More where it shows. Moving along them moves focus at once; the episodes follow once
// focus rests. Where they don't all fit, they scroll to keep the focused one whole.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Seasons(state: ShowPageState, modifier: Modifier) {
    val focusedSeason = (state.spot as? ShowSpot.Season)?.season
    val dwell = OctaveTokens.sysMotionDurationDwell.toLong()
    LaunchedEffect(state, focusedSeason) {
        val season = focusedSeason ?: return@LaunchedEffect
        delay(dwell)
        state.showSeason(season)
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides rememberRingInView()) {
        Column(
            modifier
                .semantics { isTraversalGroup = true }
                .verticalScroll(rememberScrollState(), enabled = false)
                .padding(vertical = RING_ROOM),
            verticalArrangement = Arrangement.spacedBy(SEASONS_GAP),
        ) {
            state.page.seasons.forEachIndexed { index, season -> SeasonItem(state, index, season) }
            if (!state.hasShowMore) return@Column
            MoreButton(
                stringResource(SharedR.string.action_more),
                state.showMore,
                Modifier.padding(top = MORE_TOP, start = SEASON_PADDING_X),
                onFocused = { state.focused(ShowSpot.ShowMore) },
                onClick = { state.showMenu.show(listOf(SheetAction.RemoveFromContinue)) },
            )
        }
    }
}

// A season: its name, then its state. Select enters it, as Left does.
@Composable
private fun SeasonItem(state: ShowPageState, index: Int, season: SampleSeason) {
    var focused by remember { mutableStateOf(false) }
    val open = state.season == index
    val colors = OctaveColors
    val name = seasonName(season.number)
    val condition = seasonState(state, index, season)
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = SEASON_LEAST)
            .focusRequester(state.seasons[index])
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Season(index))
            }
            .semantics(mergeDescendants = true) {
                contentDescription = "$name, $condition"
                selected = open
            }
            .clickable(interactionSource = null, indication = null) { state.enterSeason(index) }
            .focusRing(focused, colors.focusRing)
            .background(if (open) colors.rowFillCurrent else Color.Transparent, cornerShape(OctaveCorners.small))
            .padding(horizontal = SEASON_PADDING_X, vertical = SEASON_PADDING_Y),
        verticalArrangement = Arrangement.Center,
    ) {
        OctaveText(name, OctaveType.label, color = if (open) colors.textAccent else colors.textPrimary)
        OctaveText(condition, OctaveType.meta, color = colors.textSecondary)
    }
}

// "Watched"; "3 new"; or its number of episodes.
@Composable
private fun seasonState(state: ShowPageState, index: Int, season: SampleSeason): String {
    val episodes = season.episodes
    val watched = episodes.indices.all { state.isWatched(EpisodeAt(index, it)) }
    if (episodes.isNotEmpty() && watched) return stringResource(SharedR.string.state_watched)
    val new = episodes.count { it.isNew }
    if (new > 0) return pluralStringResource(R.plurals.format_new_count, new, new)
    return sharedWords(SharedR.string.format_episode_count, "count" to episodes.size)
}
