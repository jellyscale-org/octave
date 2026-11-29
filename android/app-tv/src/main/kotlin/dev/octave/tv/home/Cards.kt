package dev.octave.tv.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

internal fun pictureWidth(wide: Boolean): Dp =
    if (wide) Tokens.sysSizeWideCardWidth.tvDp else Tokens.sysSizeRowPosterWidth.tvDp

internal fun pictureHeight(width: Dp, wide: Boolean): Dp = if (wide) width * 9 / 16 else width * 3 / 2

// Card and plate titles take a third line above the default text size.
@Composable
internal fun captionLines(): Int = if (LocalDensity.current.fontScale > 1f) 3 else 2

// How far the ring reaches past a picture. The pink caption block is as wide as the ring.
private val ringReach = (Tokens.sysFocusRingOffset + Tokens.sysFocusRingWidth).tvDp

// A card in a row: the picture, then its caption. `showWords` is false where the words would be cut.
@Composable
internal fun HomeCard(
    card: SampleCard,
    wide: Boolean,
    smallPicture: Boolean,
    showWords: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val width = pictureWidth(wide)
    val pictureWidth = if (smallPicture) width * 3 / 4 else width
    val name = spokenName(card)
    // shortcut: the ring and fill change at once; fade them over duration.focus with the design's motion pass.
    Column(
        modifier
            .width(width)
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = name }
            // shortcut: Select does nothing until playback and a title's page exist.
            .clickable(interactionSource = null, indication = null) {},
    ) {
        TypeCard(
            card.title,
            pictureWidth,
            pictureHeight(pictureWidth, wide),
            Modifier.focusRing(focused),
            // A shrunk picture is too narrow for words: it keeps its initial, with the title in the caption.
            showTitle = { showWords() && !smallPicture },
        )
        card.progress?.let { PlaceLine(it.watched, pictureWidth, Modifier.padding(top = Tokens.sysSpaceS.tvDp)) }
        CardCaption(card.title, metaLine(card), focused, showWords)
    }
}

// A picture's caption: the title and one line of meta, on a pink block while the card has focus.
@Composable
internal fun CardCaption(title: String, meta: String, focused: Boolean, showWords: () -> Boolean) {
    val textColor = if (focused) OctaveColors.captionTextFocus else OctaveColors.textPrimary
    val metaColor = if (focused) OctaveColors.captionTextFocus else OctaveColors.textSecondary
    Column(
        Modifier
            .padding(top = ringReach)
            .graphicsLayer { alpha = if (showWords()) 1f else 0f }
            .drawBehind {
                if (!focused) return@drawBehind
                val reach = ringReach.toPx()
                drawRect(
                    OctaveColors.captionFillFocus,
                    topLeft = Offset(-reach, 0f),
                    size = Size(size.width + 2 * reach, size.height),
                )
            }
            .fillMaxWidth()
            .clearAndSetSemantics { testTag = "card-caption" }
            .padding(vertical = Tokens.sysSpaceXs.tvDp),
    ) {
        OctaveText(title, OctaveType.cardTitle, color = textColor, maxLines = captionLines())
        OctaveText(meta, OctaveType.meta, color = metaColor, maxLines = 1)
    }
}

// Large text: the card is the plate for its title, its words beside its picture and nothing cut.
@Composable
internal fun LargeHomeCard(
    card: SampleCard,
    wide: Boolean,
    showWords: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val width = Tokens.sysLargeTextPlateWidth.tvDp
    val name = spokenName(card)
    // shortcut: the note always shows whole. "Hold Select for the full description." replaces one too long for
    // the screen once the card menu that holds it exists.
    Row(
        modifier
            .onFocusChanged { focused = it.isFocused }
            // The note too, which only this layout puts on the card.
            .semantics { contentDescription = "$name. ${card.note}" }
            .clickable(interactionSource = null, indication = null) {},
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        Column {
            TypeCard(card.title, width, pictureHeight(width, wide), Modifier.focusRing(focused))
            card.progress?.let { PlaceLine(it.watched, width, Modifier.padding(top = Tokens.sysSpaceS.tvDp)) }
        }
        Column(
            Modifier
                .weight(1f)
                .graphicsLayer { alpha = if (showWords()) 1f else 0f },
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        ) {
            val titleColor = if (focused) OctaveColors.captionTextFocus else OctaveColors.textPrimary
            val titleFill = if (focused) Modifier.background(OctaveColors.captionFillFocus) else Modifier
            OctaveText(
                card.title,
                OctaveType.title,
                titleFill
                    .padding(horizontal = Tokens.sysSpaceXs.tvDp)
                    .clearAndSetSemantics { testTag = "card-title" },
                color = titleColor,
            )
            Column(Modifier.clearAndSetSemantics { testTag = "card-facts" }) { CardFacts(card) }
        }
    }
}
