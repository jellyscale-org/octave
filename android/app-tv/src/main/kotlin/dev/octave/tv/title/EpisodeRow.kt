package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.Artwork
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.sample.SampleEpisodeFacts
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val ROW_PADDING_X = 20.tvDp
private val ROW_PADDING_Y = 16.tvDp
private val ROW_INNER_GAP = 28.tvDp
private val WORDS_GAP = 4.tvDp
private const val NUMERAL_WIDTH = 64
private val TAG_GAP = 8.tvDp
private const val TICK = 24

// shortcut: the still's width, which `sys.size.thumb-width` takes with the Home task's size changes; use the token
// then.
private const val STILL_WIDTH = 240

// A description runs two lines, three above the default text size, and whole at large text.
private const val DESCRIPTION_LINES = 2
private const val LARGER_DESCRIPTION_LINES = 3

// One episode: its number, its still, its title, one meta line and its description. The viewer's place has the
// raised tone and a rose number. No button and no hint: Select plays it; holding Select, the Menu key or an
// accessibility action opens its menu (ShowPageState.key). The list shows whole rows only, and the focused one always.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun EpisodeRow(
    state: ShowPageState,
    at: EpisodeAt,
    facts: SampleEpisodeFacts,
    isWhole: () -> Boolean,
    modifier: Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val large = isLargeText()
    val shown = facts.copy(watched = state.isWatched(at))
    // The viewer's place is the server's: marking on this page keeps it.
    val here = facts.place != null && !facts.watched
    val colors = OctaveColors
    val now = currentMinute()
    val listed = { state.season == at.season }
    val title = episodeTitle(facts)
    SideEffect { state.named(at, title) }
    val name = listOfNotNull(spokenEpisode(shown, now), facts.note).joinToString(", ")
    val actions = rowActions(state, at, title)
    val openMenu = stringResource(SharedR.string.a11y_open_episode_menu)
    Row(
        modifier
            .fillMaxWidth()
            .drawWithContent { if (focused || isWhole()) drawContent() }
            .focusRequester(state.episode(at))
            // Only the listed season's rows, not one fading out.
            .focusProperties { canFocus = listed() }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Episode(at))
            }
            .semantics {
                contentDescription = name
                customActions = actions
            }
            // For accessibility services: the remote's Select and Menu come through the page (ShowPageState.key).
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onLongClickLabel = openMenu,
                onLongClick = { state.openEpisodeMenu(at, title) },
            ) { state.playEpisode(at, fromPlace = true) }
            .focusRing(focused, colors.focusRing)
            .background(if (here) colors.rowFillCurrent else Color.Transparent, cornerShape(OctaveCorners.small))
            .padding(horizontal = ROW_PADDING_X, vertical = ROW_PADDING_Y),
        horizontalArrangement = Arrangement.spacedBy(ROW_INNER_GAP),
    ) {
        OctaveText(
            facts.number.toString(),
            OctaveType.numeral,
            Modifier.widthIn(min = scaled(NUMERAL_WIDTH)),
            if (here) colors.textAccent else colors.textSecondary,
        )
        // Pictures give way to words at large text.
        if (!large) Still(facts.still, STILL_WIDTH.tvDp)
        EpisodeWords(shown, title, now, Modifier.weight(1f))
    }
}

// The episode menu's actions, each its own accessibility action on the row or card.
@Composable
internal fun rowActions(state: ShowPageState, at: EpisodeAt, title: String): List<CustomAccessibilityAction> {
    return episodeActions(state, at).map { action ->
        CustomAccessibilityAction(stringResource(action.words)) {
            actFromRow(state, at, title, action)
            true
        }
    }
}

@Composable
private fun EpisodeWords(facts: SampleEpisodeFacts, title: String, now: Long, modifier: Modifier) {
    val large = isLargeText()
    val lines = when {
        large -> Int.MAX_VALUE
        LocalDensity.current.fontScale > 1f -> LARGER_DESCRIPTION_LINES
        else -> DESCRIPTION_LINES
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(WORDS_GAP)) {
        OctaveText(title, OctaveType.label, maxLines = if (large) Int.MAX_VALUE else 2)
        MetaLine(facts, now)
        facts.note?.let { OctaveText(it, OctaveType.note, color = OctaveColors.textSecondary, maxLines = lines) }
    }
}

// "Watched" after a tick; or the time left or running time.
@Composable
private fun MetaLine(facts: SampleEpisodeFacts, now: Long) {
    val colors = OctaveColors
    Row(horizontalArrangement = Arrangement.spacedBy(TAG_GAP), verticalAlignment = Alignment.CenterVertically) {
        if (facts.watched) Icon(SharedR.drawable.ic_check, scaled(TICK), colors.textSecondary)
        OctaveText(episodeMeta(facts, now), OctaveType.time, color = colors.textSecondary)
    }
}

// An episode's 16:9 still; without one, the plain placeholder tone, with no icon and no words.
@Composable
private fun Still(still: String?, width: Dp) {
    val height = width * 9 / 16
    if (still == null) {
        Box(Modifier.size(width, height).background(OctaveColors.placeholder, cornerShape(OctaveCorners.small)))
        return
    }
    Box(Modifier.width(width)) { Artwork("", SampleArt(wide = still), wide = true, width, height) }
}
