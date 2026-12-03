package dev.octave.tv.title

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.octave.tv.R
import dev.octave.tv.home.Artwork
import dev.octave.tv.home.PlaceLine
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// Screen 04's sizes: the words column, and the picture beside it, two-thirds of the width. What is left between them
// is the gap, which the note and the facts under the picture keep too.
private val COLUMN_WIDTH = 464.tvDp
private val PICTURE_WIDTH = 1216.tvDp
private val GAP = 48.tvDp

// The picture narrows by this much at a time when the words under it need the room, and never below this.
private val NARROWING_STEP = 16.tvDp
private val NARROWEST_PICTURE = 576.tvDp

private val PLACE_GAP = 10.tvDp

// The place line beside its words at large text.
private val LARGE_PLACE_WIDTH = 520.tvDp

private enum class Part { Column, Picture, Words }

@Composable
internal fun FilmPage(state: FilmPageState) {
    if (isLargeText()) {
        LargeFilmPage(state)
    } else {
        FilmPageWithPicture(state)
    }
    NoteSheet(state)
}

// The words make room for the picture: the column at the left, the picture at the top right, whole, with the note
// and the facts under it. Where they need more height than is left, the picture narrows, staying 16:9, until they
// fit, and the column takes the width it gives up: pictures give way before words.
@Composable
private fun FilmPageWithPicture(state: FilmPageState) {
    SubcomposeLayout(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
    ) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val gap = GAP.roundToPx()
        val wordsGap = Tokens.sysSpaceGutter.tvDp.roundToPx()
        val words = subcompose(Part.Words) { NoteAndFacts(state) }.single()
        val narrowest = NARROWEST_PICTURE.roundToPx()
        val step = NARROWING_STEP.roundToPx()
        var pictureWidth = PICTURE_WIDTH.roundToPx().coerceAtMost(width - COLUMN_WIDTH.roundToPx() - gap)
        fun fits(width: Int) = width * 9 / 16 + wordsGap + words.minIntrinsicHeight(width) <= height
        while (pictureWidth > narrowest && !fits(pictureWidth)) {
            pictureWidth -= step
        }
        val pictureHeight = pictureWidth * 9 / 16
        val wordsTop = pictureHeight + wordsGap
        val wordsHeight = (height - wordsTop).coerceAtLeast(0)
        val placedWords = words.measure(Constraints(pictureWidth, pictureWidth, 0, wordsHeight))
        val columnWidth = width - pictureWidth - gap
        val column = subcompose(Part.Column) { FilmColumn(state, columnWidth.toDp()) }.single()
            .measure(Constraints(maxWidth = columnWidth, maxHeight = height))
        val (pictureDp, pictureHeightDp) = pictureWidth.toDp() to pictureHeight.toDp()
        val picture = subcompose(Part.Picture) { FilmPicture(state, pictureDp, pictureHeightDp) }.single()
            .measure(Constraints.fixed(pictureWidth, pictureHeight))
        layout(width, height) {
            column.place(0, 0)
            picture.place(width - pictureWidth, 0)
            placedWords.place(width - pictureWidth, wordsTop)
        }
    }
}

// The picture is decorative to a screen reader: the page's heading names the film.
@Composable
private fun FilmPicture(state: FilmPageState, width: Dp, height: Dp) {
    val page = state.page
    Artwork(page.film.title, page.art, wide = true, width, height, corner = OctaveCorners.large)
}

// The title, what it is, the viewer's place, then the actions, one column.
@Composable
private fun FilmColumn(state: FilmPageState, width: Dp) {
    Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp)) {
        PageTitle(state.page.film.title, width)
        FilmMeta(state)
        FilmPlace(state, Modifier.padding(top = Tokens.sysSpaceXs.tvDp), width)
        FilmActions(state, Modifier.padding(top = Tokens.sysSpaceM.tvDp))
    }
}

@Composable
private fun FilmMeta(state: FilmPageState) {
    val film = state.page.film
    val meta = sharedWords(
        SharedR.string.format_title_meta,
        "year" to film.year.toString(),
        "detail" to runningTime(film.minutes),
    )
    OctaveText(meta, OctaveType.meta, color = OctaveColors.textSecondary)
}

// The rose line of how far the viewer got, and the time left: under it in the column, beside it at large text.
@Composable
private fun FilmPlace(state: FilmPageState, modifier: Modifier, lineWidth: Dp) {
    val film = state.page.film
    val place = film.place?.takeIf { !film.watched } ?: return
    val left = timeLeft(place.minutesLeft)
    val spoken = sharedWords(SharedR.string.a11y_progress, "title" to film.title, "timeLeft" to left)
    val line = @Composable { PlaceLine(place.watched, lineWidth, Modifier.semantics { contentDescription = spoken }) }
    val words = @Composable { OctaveText(left, OctaveType.time, color = OctaveColors.textSecondary) }
    if (isLargeText()) {
        Row(
            modifier,
            horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            line()
            words()
        }
        return
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PLACE_GAP)) {
        line()
        words()
    }
}

// Resume from the place (or Play), Start over where there is a place, Subtitles and audio.
// shortcut: none of them plays or opens anything until the player exists.
// shortcut: no More after them, which opens the title menu; add it once the server can mark watched, take a title
// off Continue watching and clear a place.
@Composable
private fun FilmActions(state: FilmPageState, modifier: Modifier = Modifier) {
    val film = state.page.film
    val place = film.place?.takeIf { !film.watched }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp)) {
        state.actions.forEach { action ->
            val requester = state.actionRequesters.getValue(action)
            val onFocused = { state.focused(FilmSpot.Action(action)) }
            when (action) {
                FilmAction.Primary -> {
                    val position = place?.let { film.minutes - it.minutesLeft }
                    val label = primaryLabel(position)
                    val spoken = position?.let { stringResource(R.string.action_resume_from, spokenPlace(it)) } ?: label
                    PageButton(label, requester, primary = true, spoken = spoken, onFocused = onFocused) {}
                }
                FilmAction.StartOver ->
                    PageButton(stringResource(SharedR.string.action_start_over), requester, onFocused = onFocused) {}
                FilmAction.SubtitlesAndAudio ->
                    PageButton(
                        stringResource(SharedR.string.action_subtitles_and_audio),
                        requester,
                        onFocused = onFocused,
                    ) {}
            }
        }
    }
}

@Composable
private fun primaryLabel(position: Int?): String {
    if (position == null) return stringResource(SharedR.string.action_play)
    return stringResource(R.string.action_resume_from, placeTime(position))
}

// At large text the picture gives way: the title takes the width, the actions keep their column at the left, and
// the note and facts take the picture's place, scrolled as a block where they don't fit.
@Composable
private fun LargeFilmPage(state: FilmPageState) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
        verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
    ) {
        PageTitle(state.page.film.title, width = null)
        FilmMeta(state)
        FilmPlace(state, Modifier, LARGE_PLACE_WIDTH)
        Row(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = Tokens.sysSpaceS.tvDp),
            horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceXl.tvDp),
        ) {
            FilmActions(state)
            ScrollingWords(state, Modifier.weight(1f))
        }
    }
}
