package dev.octave.tv.title

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.grid.Icon
import dev.octave.tv.sample.SampleSeason
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A tab's padding, and its height as drawn: as the top bar's.
private val TAB_PADDING_X = 14.tvDp
private val TAB_PADDING_Y = 10.tvDp
private val TAB_HEIGHT = 56.tvDp
private val TABS_GAP = 28.tvDp
private val SHEET_ROW_PADDING_X = 20.tvDp
private val CHECK_SIZE = 30.tvDp

// The seasons as tabs, a rose bar under the listed one, and its number of episodes beside them; with more than five,
// a Season button that opens their list. Moving along the tabs moves focus at once; the list follows once focus
// rests.
@Composable
internal fun Seasons(state: ShowPageState, modifier: Modifier) {
    val page = state.page
    val focusedTab = (state.spot as? ShowSpot.Tab)?.season
    val dwell = OctaveTokens.sysMotionDurationDwell.toLong()
    LaunchedEffect(state, focusedTab) {
        val tab = focusedTab ?: return@LaunchedEffect
        delay(dwell)
        state.showSeason(tab)
    }
    Row(
        modifier
            .fillMaxWidth()
            .semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(TABS_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.usesSeasonButton) {
            SeasonButton(state)
        } else {
            page.seasons.forEachIndexed { index, season -> SeasonTab(state, index, season) }
        }
        val count = page.seasons[state.season].episodes.size
        OctaveText(
            sharedWords(SharedR.string.format_episode_count, "count" to count),
            OctaveType.meta,
            Modifier.weight(1f),
            color = OctaveColors.textSecondary,
        )
        // shortcut: the show's More opens nothing yet; its menu needs the server's place actions.
        if (state.hasShowMore) {
            MoreButton(
                stringResource(SharedR.string.action_more),
                state.showMore,
                Modifier.padding(end = MORE_END),
                onFocused = { state.focused(ShowSpot.ShowMore) },
            )
        }
    }
}

// The show's More lines up with the episode rows' More buttons.
private val MORE_END = 20.tvDp

// A tab: secondary words at rest, primary with the rose bar along its foot when listed, and the ring when focused.
@Composable
private fun SeasonTab(state: ShowPageState, index: Int, season: SampleSeason) {
    var focused by remember { mutableStateOf(false) }
    val listed = state.season == index
    val colors = OctaveColors
    val bar = Tokens.sysFocusRingWidth.tvDp
    Box(
        Modifier
            .heightIn(min = TAB_HEIGHT)
            .focusRequester(state.tabs[index])
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Tab(index))
            }
            .semantics {
                role = Role.Tab
                selected = listed
            }
            .clickable(interactionSource = null, indication = null) { state.showSeason(index) }
            .focusRing(focused, colors.focusRing)
            .drawBehind {
                if (!listed) return@drawBehind
                val inset = TAB_PADDING_X.toPx()
                val thickness = bar.toPx()
                drawRoundRect(
                    colors.tabIndicator,
                    Offset(inset, size.height - thickness),
                    Size(size.width - 2 * inset, thickness),
                    CornerRadius(thickness / 2),
                )
            }
            .padding(horizontal = TAB_PADDING_X, vertical = TAB_PADDING_Y),
        contentAlignment = Alignment.Center,
    ) {
        OctaveText(
            seasonName(season.number),
            OctaveType.label,
            color = if (listed) colors.tabTextSelected else colors.tabTextRest,
        )
    }
}

// "Season 3", with the chevron of a button that opens a list.
@Composable
private fun SeasonButton(state: ShowPageState) {
    val page = state.page
    val name = seasonName(page.seasons[state.season].number)
    val spoken = twoFacts(name, sharedWords(SharedR.string.format_season_count, "count" to page.seasons.size))
    PageButton(
        name,
        state.seasonButton,
        spoken = spoken,
        trailingIcon = SharedR.drawable.ic_down,
        onFocused = { state.focused(ShowSpot.SeasonButton) },
    ) { state.openSheet() }
}

// The seasons in a side sheet, each with its state, opened on the listed one. Select lists the season and closes it;
// Back closes it unchanged.
@Composable
internal fun SeasonSheet(state: ShowPageState) {
    if (!state.usesSeasonButton) return
    PageSheet(
        open = state.sheetOpen,
        heading = stringResource(SharedR.string.heading_seasons),
        isOpen = { state.sheetOpen },
    ) {
        state.page.seasons.forEachIndexed { index, season -> SeasonSheetRow(state, index, season) }
    }
}

@Composable
private fun SeasonSheetRow(state: ShowPageState, index: Int, season: SampleSeason) {
    var focused by remember { mutableStateOf(false) }
    val chosen = index == state.season
    val height = if (isLargeText()) Tokens.sysLargeTextControl else Tokens.sysSizeTargetMin
    val name = seasonName(season.number)
    val condition = seasonState(season)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = height.tvDp)
            .focusRequester(state.sheetRows[index])
            .focusProperties { canFocus = state.sheetOpen }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.SheetRow(index))
            }
            .semantics {
                contentDescription = "$name, $condition"
                selected = chosen
            }
            .clickable(interactionSource = null, indication = null) { state.chooseSeason(index) }
            .focusRing(focused, OctaveColors.focusRing)
            .padding(horizontal = SHEET_ROW_PADDING_X),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(name, OctaveType.label, Modifier.weight(1f))
        OctaveText(condition, OctaveType.meta, color = OctaveColors.textSecondary)
        // The check grows with the words beside it.
        val check = CHECK_SIZE * LocalDensity.current.fontScale
        if (chosen) Icon(SharedR.drawable.ic_check, check, OctaveColors.textAccent)
    }
}

// Watched, In progress, or its number of episodes.
@Composable
private fun seasonState(season: SampleSeason): String {
    val episodes = season.episodes
    if (episodes.isNotEmpty() && episodes.all { it.watched }) return stringResource(SharedR.string.state_watched)
    if (episodes.any { it.watched || it.place != null }) return stringResource(SharedR.string.state_in_progress)
    return sharedWords(SharedR.string.format_episode_count, "count" to episodes.size)
}
