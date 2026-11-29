package dev.octave.tv.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import dev.octave.design.OctaveTokensTvDark as Tokens

// The facts under a title: what it is, the place and time left, and the note.
@Composable
internal fun CardFacts(card: SampleCard, titleLines: Int = Int.MAX_VALUE) {
    OctaveText(leadLine(card), OctaveType.lead, color = OctaveColors.textSecondary, maxLines = titleLines)
    card.progress?.let { progress ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlaceLine(progress.watched, Tokens.sysSizeRowPosterWidth.tvDp)
            OctaveText(timeLeft(progress.minutesLeft), OctaveType.meta, color = OctaveColors.textSecondary)
        }
    }
    OctaveText(card.note, OctaveType.note, color = OctaveColors.textSecondary, maxLines = titleLines)
}

// The focused title, once focus has rested on it. Never focusable; screen readers get the facts from the card.
@Composable
internal fun Plate(focused: SampleCard) {
    var shown by remember { mutableStateOf(focused) }
    // Each move of focus cancels the change waiting for it.
    LaunchedEffect(focused) {
        delay(Tokens.sysMotionDurationDwell.toLong())
        shown = focused
    }
    Crossfade(
        targetState = shown,
        animationSpec = tween(Tokens.sysMotionDurationCrossfade),
        modifier = Modifier.testTag("plate").semantics { hideFromAccessibility() },
        label = "plate",
    ) { card -> PlateContent(card) }
}

@Composable
private fun PlateContent(card: SampleCard) {
    val width = Tokens.sysSizePlateWidth.tvDp
    val height = width * 9 / 16
    // Above the default text size the plate takes the height its words need, and gives them a third line.
    val lines = if (LocalDensity.current.fontScale > 1f) 3 else 2
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        Column(
            Modifier.weight(1f).padding(end = Tokens.sysSpace2xl.tvDp),
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        ) {
            OctaveText(card.title, OctaveType.title, maxLines = lines)
            CardFacts(card, titleLines = lines)
        }
        TypeCard(card.title, width, height, showTitle = { true })
    }
}
