package dev.octave.tv.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import dev.octave.tv.pictures.LocalPictureSource
import dev.octave.tv.pictures.Pictures
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.TightText
import dev.octave.tv.ui.theme.TitleText
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import dev.octave.design.OctaveTokensTvDark as Tokens

// Reading text never runs past about 70 characters a line.
private val MEASURE = 960.tvDp

private val plateWidth = Tokens.sysSizePlateWidth.tvDp
private val plateHeight = plateWidth * 9 / 16

// The focused title, once focus has rested on it. Never focusable; screen readers get the facts from the card.
@Composable
internal fun Plate(focused: SampleCard) {
    var shown by remember { mutableStateOf(focused) }
    val tokens = OctaveTokens
    val source = LocalPictureSource.current
    val picture = drawnPicture(focused.art, wide = true, plateWidth, plateHeight)
    // Each move of focus cancels the change waiting for it. The picture is decoded first, so that the title, words
    // and picture change together; one still loading after a moment's patience shows the placeholder tone till it
    // comes.
    LaunchedEffect(focused) {
        if (focused != shown) delay(tokens.sysMotionDurationDwell.toLong())
        withTimeoutOrNull(tokens.sysMotionDurationPatience.toLong()) { picture?.let { Pictures.load(source, it) } }
        shown = focused
    }
    Crossfade(
        targetState = shown,
        animationSpec = tween(tokens.sysMotionDurationCrossfade),
        modifier = Modifier.testTag("plate").semantics { hideFromAccessibility() },
        label = "plate",
    ) { card -> PlateContent(card) }
}

@Composable
private fun PlateContent(card: SampleCard) {
    // At the default text size the plate keeps its picture's height, so the rows never move as it changes; the note
    // takes the lines left. Above it the plate takes the height its words need.
    val larger = LocalDensity.current.fontScale > 1f
    val height = if (larger) Modifier.heightIn(min = plateHeight) else Modifier.height(plateHeight)
    val lines = captionLines()
    Row(
        Modifier
            .fillMaxWidth()
            .then(height)
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceXl.tvDp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp)) {
            TitleText(card.title, maxLines = lines)
            TightText(leadLine(card), OctaveType.lead, maxLines = lines)
            PlacePlate(card)
            OctaveText(
                card.note.orEmpty(),
                OctaveType.body,
                Modifier.widthIn(max = MEASURE).weight(1f, fill = false),
                color = OctaveColors.textSecondary,
                maxLines = 3,
            )
        }
        Artwork(card.title, card.art, wide = true, plateWidth, plateHeight, corner = OctaveCorners.large) { true }
    }
}

// The place line with the time left and when it ends, or for a title not started its running time and when it ends.
@Composable
private fun PlacePlate(card: SampleCard) {
    val ends = endsAtLine(card) ?: return
    val words = @Composable { OctaveText(ends, OctaveType.time, color = OctaveColors.textSecondary) }
    val progress = card.progress
    if (progress == null) {
        words()
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlaceLine(progress.watched, Tokens.sysSizeWideCardWidth.tvDp)
        words()
    }
}
