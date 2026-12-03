package dev.octave.tv.title

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.home.Artwork
import dev.octave.tv.home.drawnPicture
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.sample.SamplePictures
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private val HEADER_GAP = 20.tvDp
private val ACTION_GAP = 20.tvDp
private val HELP_GAP = 4.tvDp
private val SEASONS_TOP = 36.tvDp
private val LIST_TOP = 20.tvDp

private val previewWidth = Tokens.sysSizePlateWidth.tvDp
private val previewHeight = previewWidth * 9 / 16

// Two columns: the show and its episodes at the left, so focus moves down one column only, and the preview of what
// has focus at the right, never focusable. At large text the preview gives way, and once focus is in the list the
// title and action scroll away, the seasons staying above it.
@Composable
internal fun ShowPage(state: ShowPageState) {
    val large = isLargeText()
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            // Above the list, which reaches past its top as it scrolls: what the list scrolls under keeps its place
            // for a screen reader, and reports its bounds whole.
            ShowHeader(state, Modifier.zIndex(1f).scrolledAway { large && state.spot is ShowSpot.Row })
            Seasons(state, Modifier.zIndex(1f).padding(top = SEASONS_TOP))
            if (large) ShowNoteBySeasons(state)
            EpisodeList(state, Modifier.weight(1f).padding(top = LIST_TOP))
        }
        if (!large) EpisodePreview(state, Modifier.width(previewWidth))
    }
    SeasonSheet(state)
}

// Laid out above the column and not drawn while `away` holds, yet still there to take focus.
private fun Modifier.scrolledAway(away: () -> Boolean): Modifier = drawWithContent { if (!away()) drawContent() }
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        if (!away()) return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        layout(placeable.width, 0) { placeable.place(0, -placeable.height) }
    }

@Composable
private fun ShowHeader(state: ShowPageState, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(HEADER_GAP)) {
        PageTitle(state.page.show.title, width = null)
        OctaveText(showMeta(state.page), OctaveType.lead, color = OctaveColors.textSecondary)
        ShowAction(state, Modifier.padding(top = Tokens.sysSpaceXs.tvDp))
        if (state.tonight.isNotEmpty()) {
            TonightLine(state)
            Column(verticalArrangement = Arrangement.spacedBy(HELP_GAP)) {
                TonightSentence(state)
                OctaveText(
                    stringResource(SharedR.string.tonight_stop_after_help),
                    OctaveType.meta,
                    color = OctaveColors.textSecondary,
                )
            }
        }
    }
}

// The action names the episode it plays, with the time left beside it; a show watched to the end says so.
// shortcut: it plays nothing until the player exists.
// shortcut: no More beside it, which opens the show's menu; add it once the server can take a show off Continue
// watching and mark it watched.
@Composable
private fun ShowAction(state: ShowPageState, modifier: Modifier) {
    val page = state.page
    val next = page.episode(state.next)
    val season = "season" to page.seasons[state.next.season].number.toString()
    val episode = "episode" to next.number.toString()
    val place = next.place?.takeIf { !next.watched }
    val label = if (place != null) {
        sharedWords(SharedR.string.action_resume_episode, season, episode)
    } else {
        sharedWords(SharedR.string.action_play_episode, season, episode)
    }
    val beside = when {
        place != null -> timeLeft(place.minutesLeft)
        page.show.watched -> stringResource(SharedR.string.state_watched)
        else -> null
    }
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(ACTION_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageButton(label, state.action, primary = true, onFocused = { state.focused(ShowSpot.Action) }) {}
        beside?.let { OctaveText(it, OctaveType.time, color = OctaveColors.textSecondary) }
    }
}

// At large text, where the preview has given way, the show's note follows focus on the seasons.
@Composable
private fun ShowNoteBySeasons(state: ShowPageState) {
    val note = state.page.note ?: return
    val onSeasons = state.spot is ShowSpot.Tab || state.spot == ShowSpot.SeasonButton
    if (!onSeasons) return
    OctaveText(note, OctaveType.body, Modifier.padding(top = Tokens.sysSpaceS.tvDp), OctaveColors.textSecondary)
}

// What the preview shows: the episode of a row, or the action's, or the show itself.
private fun ShowPageState.previewed(): EpisodeAt? = when (val at = spot) {
    is ShowSpot.Row -> at.at
    ShowSpot.Action, is ShowSpot.Count, ShowSpot.StopAfter -> next
    else -> null
}

// The preview: a 16:9 picture, then the words for what has focus. It changes once focus rests there, the picture
// decoded first, so holding a key never makes it flicker.
@Composable
private fun EpisodePreview(state: ShowPageState, modifier: Modifier) {
    val subject = state.previewed()
    var shown by remember { mutableStateOf(subject) }
    val tokens = OctaveTokens
    val assets = LocalContext.current.assets
    val art = previewArt(state, subject)
    val picture = drawnPicture(art, wide = true, previewWidth, previewHeight)
    LaunchedEffect(subject) {
        if (subject == shown) return@LaunchedEffect
        delay(tokens.sysMotionDurationDwell.toLong())
        picture?.let { SamplePictures.load(assets, it) }
        shown = subject
    }
    Crossfade(
        targetState = shown,
        animationSpec = tween(tokens.sysMotionDurationCrossfade),
        modifier = modifier.semantics { hideFromAccessibility() },
        label = "preview",
    ) { at -> PreviewContent(state, at) }
}

// An episode's still, or where it has none, the show's picture.
private fun previewArt(state: ShowPageState, at: EpisodeAt?): SampleArt {
    val still = at?.let { state.page.episode(it).still } ?: return state.page.art
    return SampleArt(wide = still)
}

@Composable
private fun PreviewContent(state: ShowPageState, at: EpisodeAt?) {
    val page = state.page
    Column {
        val art = previewArt(state, at)
        Artwork(page.show.title, art, wide = true, previewWidth, previewHeight, corner = OctaveCorners.large)
        if (at == null) {
            page.note?.let { PreviewNote(it, Modifier.padding(top = Tokens.sysSpaceM.tvDp)) }
            return@Column
        }
        val facts = page.episode(at)
        OctaveText(longEpisode(page, at), OctaveType.label, Modifier.padding(top = Tokens.sysSpaceM.tvDp))
        OctaveText(
            previewMeta(state, at),
            OctaveType.time,
            Modifier.padding(top = Tokens.sysSpaceXs.tvDp),
            OctaveColors.textSecondary,
        )
        facts.note?.let { PreviewNote(it, Modifier.padding(top = Tokens.sysSpaceS.tvDp)) }
    }
}

@Composable
private fun PreviewNote(note: String, modifier: Modifier) {
    OctaveText(note, OctaveType.body, modifier, OctaveColors.textSecondary)
}

// Its running time, then its place or mark: "54 min, 22 min left, ends at 21:52"; "New, 54 min".
@Composable
private fun previewMeta(state: ShowPageState, at: EpisodeAt): String {
    val facts = state.page.episode(at)
    val meta = episodeMeta(facts, currentMinute())
    if (facts.isNew && !facts.watched) return meta
    val length = runningTime(facts.minutes)
    if (meta == length) return length
    return twoFacts(length, meta)
}
