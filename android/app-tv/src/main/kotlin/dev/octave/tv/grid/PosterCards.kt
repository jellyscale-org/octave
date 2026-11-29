package dev.octave.tv.grid

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import dev.octave.tv.home.CardCaption
import dev.octave.tv.home.TypeCard
import dev.octave.tv.home.pictureHeight
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// The one line under a title: a film's year; a show's new episode, or else how many seasons it has.
@Composable
private fun metaLine(title: SampleTitle): String = when (title) {
    is SampleTitle.Film -> title.year.toString()
    is SampleTitle.Show -> showLine(title)
}

@Composable
private fun showLine(show: SampleTitle.Show): String {
    if (show.newEpisode) return stringResource(SharedR.string.state_new_episode)
    return sharedWords(SharedR.string.format_season_count, "count" to show.seasons)
}

// What a screen reader says for a card, with the whole title however the caption is cut.
@Composable
private fun spokenName(title: SampleTitle): String {
    // Sample data has no pictures.
    return sharedWords(SharedR.string.a11y_type_card, "title" to title.title) + ", " + metaLine(title)
}

// A card in the grid: the poster, then its caption. `showWords` is false where the words would be cut.
@Composable
internal fun PosterCard(title: SampleTitle, showWords: () -> Boolean, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val width = Tokens.sysSizePosterWidth.tvDp
    val name = spokenName(title)
    Column(
        modifier
            .width(width)
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = name }
            // shortcut: Select does nothing until a title's page exists.
            .clickable(interactionSource = null, indication = null) {},
    ) {
        TypeCard(
            title.title,
            width,
            pictureHeight(width, wide = false),
            Modifier.focusRing(focused),
            showTitle = showWords,
        )
        CardCaption(title.title, metaLine(title), focused, showWords)
    }
}

// Large text: the words sit beside the poster, nothing cut. The picture keeps only its initial.
@Composable
internal fun LargePosterCard(title: SampleTitle, showWords: () -> Boolean, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val width = Tokens.sysLargeTextCardPosterWidth.tvDp
    val name = spokenName(title)
    Row(
        modifier
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = name }
            .clickable(interactionSource = null, indication = null) {},
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        TypeCard(title.title, width, pictureHeight(width, wide = false), Modifier.focusRing(focused))
        Column(
            Modifier
                .weight(1f)
                .graphicsLayer { alpha = if (showWords()) 1f else 0f },
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        ) {
            val titleColor = if (focused) OctaveColors.captionTextFocus else OctaveColors.textPrimary
            val titleFill = if (focused) Modifier.background(OctaveColors.captionFillFocus) else Modifier
            OctaveText(
                title.title,
                OctaveType.cardTitle,
                titleFill
                    .padding(horizontal = Tokens.sysSpaceXs.tvDp)
                    .clearAndSetSemantics { testTag = "card-title" },
                color = titleColor,
            )
            OctaveText(
                metaLine(title),
                OctaveType.meta,
                Modifier
                    .padding(horizontal = Tokens.sysSpaceXs.tvDp)
                    .clearAndSetSemantics { testTag = "card-facts" },
                color = OctaveColors.textSecondary,
            )
        }
    }
}
