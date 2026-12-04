package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import dev.octave.tv.R
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.Artwork
import dev.octave.tv.home.PlaceLine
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
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private val ROW_PADDING_X = 20.tvDp
private val ROW_PADDING_Y = 16.tvDp
private val ROW_INNER_GAP = 28.tvDp
private val WORDS_GAP = 4.tvDp
private const val NUMERAL_WIDTH = 64
private val PLACE_TOP = 6.tvDp
private val PLACE_WIDTH = 360.tvDp
private val TAG_PADDING_X = 10.tvDp
private val TAG_GAP = 8.tvDp
private val OUTLINE = 2.tvDp
private const val TICK = 24

// shortcut: the still's width, which the title pages' design proposes for `sys.size.thumb-width`; use the token
// once the web session changes it.
private const val STILL_WIDTH = 240

// A description runs two lines, three above the default text size, and whole at large text.
private const val DESCRIPTION_LINES = 2
private const val LARGER_DESCRIPTION_LINES = 3

// One episode: its number, its still, its title, one meta line and its description, then its More. The viewer's
// place has the raised tone, a rose number and the place line. The list shows whole rows only, and the focused one
// always.
// shortcut: Select plays nothing until the player exists, and More opens nothing until the server's place actions
// exist.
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
    val here = facts.place != null && !facts.watched
    val colors = OctaveColors
    val now = currentMinute()
    val stopsHere = state.stopsAfter == at
    val listed = { state.season == at.season }
    val name = listOfNotNull(
        spokenEpisode(facts, now),
        stringResource(R.string.stop_after_this_one).takeIf { stopsHere },
        facts.note,
    ).joinToString(", ")
    // The More sits over the row's end rather than inside it, so Back from it is the page's, not a step out to the
    // row.
    Box(
        modifier
            .fillMaxWidth()
            .drawWithContent { if (focused || isWhole()) drawContent() },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .focusRequester(state.episode(at))
                // Only the listed season's rows, not one fading out.
                .focusProperties { canFocus = listed() }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) state.focused(ShowSpot.Episode(at))
                }
                .semantics { contentDescription = name }
                .clickable(interactionSource = null, indication = null) {}
                .focusRing(focused, colors.focusRing)
                .background(if (here) colors.rowFillCurrent else Color.Transparent, cornerShape(OctaveCorners.small))
                .padding(start = ROW_PADDING_X, end = ROW_PADDING_X + ROW_INNER_GAP + scaled(Tokens.sysSizeControl))
                .padding(vertical = ROW_PADDING_Y),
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
            EpisodeWords(facts, here, stopsHere, now, Modifier.weight(1f))
        }
        MoreButton(
            twoFacts(stringResource(SharedR.string.action_more), episodeTitle(facts)),
            state.episodeMore(at),
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = ROW_PADDING_X),
            canFocus = listed,
            onFocused = { state.focused(ShowSpot.EpisodeMore(at)) },
        )
    }
}

@Composable
private fun EpisodeWords(facts: SampleEpisodeFacts, here: Boolean, stopsHere: Boolean, now: Long, modifier: Modifier) {
    val large = isLargeText()
    val lines = when {
        large -> Int.MAX_VALUE
        LocalDensity.current.fontScale > 1f -> LARGER_DESCRIPTION_LINES
        else -> DESCRIPTION_LINES
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(WORDS_GAP)) {
        OctaveText(episodeTitle(facts), OctaveType.label, maxLines = if (large) Int.MAX_VALUE else 2)
        facts.place?.takeIf { here }?.let {
            PlaceLine(it.watched, PLACE_WIDTH, Modifier.padding(top = PLACE_TOP, bottom = PLACE_TOP))
        }
        MetaLine(facts, stopsHere, now)
        facts.note?.let { OctaveText(it, OctaveType.note, color = OctaveColors.textSecondary, maxLines = lines) }
    }
}

// "Watched" after a tick; the time left or running time; and the outlined "Stops after this one" where Stop after
// ends.
@Composable
private fun MetaLine(facts: SampleEpisodeFacts, stopsHere: Boolean, now: Long) {
    val colors = OctaveColors
    Row(horizontalArrangement = Arrangement.spacedBy(TAG_GAP), verticalAlignment = Alignment.CenterVertically) {
        if (facts.watched) Icon(SharedR.drawable.ic_check, scaled(TICK), colors.textSecondary)
        OctaveText(episodeMeta(facts, now), OctaveType.time, color = colors.textSecondary)
        if (stopsHere) {
            OctaveText(
                stringResource(R.string.stop_after_this_one),
                OctaveType.time.copy(fontWeight = FontWeight.SemiBold),
                Modifier
                    .border(OUTLINE, colors.lineStrong, cornerShape(OctaveCorners.small))
                    .padding(horizontal = TAG_PADDING_X),
            )
        }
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
