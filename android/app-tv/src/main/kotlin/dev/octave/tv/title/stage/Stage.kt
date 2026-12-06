package dev.octave.tv.title.stage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.octave.tv.home.Artwork
import dev.octave.tv.home.TypeCard
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.TitleColour
import dev.octave.tv.ui.theme.ambientRow
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.max
import dev.octave.design.OctaveTokensTvDark as Tokens

// The stage on the 1920 by 1080 canvas, from the screen's top.
internal const val STAGE_WIDTH = 1920
internal const val STAGE_HEIGHT = 908

// The picture's own fade at its foot: whole to y 745, 40% at y 844, clear at the stage's foot.
private const val FADE_WHOLE = 745f / STAGE_HEIGHT
private const val FADE_LIGHT = 844f / STAGE_HEIGHT
private const val FADE_LIGHT_ALPHA = 0.4f

// With only a poster: a 2:3 place against the trailing safe edge, from the top safe edge to the stage's foot.
private const val POSTER_WIDTH = 569
private const val POSTER_HEIGHT = 854

// The scrim's corner: full strength to 24 px past the words across and up, then easing to clear over the larger of
// 320 px and 45% of its reach across, and of 240 px and half its height upward, two eased ramps multiplied so the
// corner rounds itself; it eases out over `l` at the stage's foot. As the web's stage draws it.
private const val PAST_WORDS = 24
private const val LEAST_FADE_ACROSS = 320
private const val LEAST_FADE_UP = 240
private const val FADE_ACROSS_SHARE = 0.45f
private const val FADE_UP_SHARE = 0.5f
private val RAMP = listOf(0f to 1f, 0.15f to 0.93f, 0.35f to 0.72f, 0.55f to 0.45f, 0.75f to 0.2f, 0.9f to 0.06f, 1f to 0f)

// What a title's stage shows: its wide picture under the scrim; only a poster, the poster whole beside the words with
// no scrim; neither, its type card under the scrim.
internal enum class StageForm { Wide, Poster, TypeCard }

internal fun stageForm(art: SampleArt): StageForm = when {
    art.wide != null -> StageForm.Wide
    art.poster != null -> StageForm.Poster
    else -> StageForm.TypeCard
}

// The stage behind a title's words. `words` is where the words are, in canvas pixels from the stage's top left; the
// scrim reaches past them. `marks` are the words, icons, edges and rings laid over it, whose contrast sets the scrim's
// strength over a wide picture. Decorative to a screen reader: the page's heading names the title.
// shortcut: the scrim is in the neutral colors; it takes the title's ground tone once the title's color is used.
@Composable
internal fun Stage(title: String, art: SampleArt, words: Rect, marks: StageMarks) {
    val form = stageForm(art)
    val picture = if (form == StageForm.Wide) art.wide?.let { rememberWidePicture(it) } else null
    val stageHeight = with(LocalDensity.current) { STAGE_HEIGHT.tvDp.toPx() }
    val strength = when (form) {
        StageForm.Wide -> scrimStrength(picture?.source, marks, stageHeight)
        StageForm.TypeCard -> SAFE_STRENGTH
        StageForm.Poster -> null
    }
    Box(
        Modifier
            .size(STAGE_WIDTH.tvDp, STAGE_HEIGHT.tvDp)
            .onGloballyPositioned { marks.stageAt(it.positionInRoot()) }
            .clearAndSetSemantics { strength?.let { scrimStrength = it } },
    ) {
        when (form) {
            StageForm.Wide -> picture?.let { WidePicture(it) }
            StageForm.Poster -> PosterPlace(title, art)
            StageForm.TypeCard -> Box(Modifier.fadesAtFoot()) {
                TypeCard(title, wide = true, STAGE_WIDTH.tvDp, STAGE_HEIGHT.tvDp, corner = 0.dp)
            }
        }
        strength?.let { Scrim(words, it) }
    }
}

// The scrim's strength on a stage, for a test to read; the stage itself is silent to a screen reader.
internal val ScrimStrength = SemanticsPropertyKey<Float>("ScrimStrength")
private var SemanticsPropertyReceiver.scrimStrength by ScrimStrength

@Composable
private fun rememberWidePicture(name: String): StagePicture? {
    val pixels = with(LocalDensity.current) { STAGE_WIDTH.tvDp.roundToPx() to STAGE_HEIGHT.tvDp.roundToPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return rememberStagePicture(name, pixels.first, pixels.second, rtl)
}

// The wide picture covering the stage.
@Composable
private fun WidePicture(picture: StagePicture) {
    Image(
        remember(picture) { picture.bitmap.asImageBitmap() },
        contentDescription = null,
        Modifier
            .fillMaxSize()
            .fadesAtFoot(),
        contentScale = ContentScale.FillBounds,
    )
}

// How much of the picture shows at `top` pixels from the stage's top, through its foot fade, as FOOT_FADE draws it.
internal fun pictureShare(top: Float, height: Float): Float {
    val at = top / height
    if (at <= FADE_WHOLE) return 1f
    if (at >= 1f) return 0f
    if (at <= FADE_LIGHT) return 1f - (at - FADE_WHOLE) / (FADE_LIGHT - FADE_WHOLE) * (1f - FADE_LIGHT_ALPHA)
    return FADE_LIGHT_ALPHA * (1f - (at - FADE_LIGHT) / (1f - FADE_LIGHT))
}

// The stage's picture fades out at its foot onto the page's ground.
private fun Modifier.fadesAtFoot(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(FOOT_FADE, blendMode = BlendMode.DstIn)
    }

private val FOOT_FADE = Brush.verticalGradient(
    0f to Color.Black,
    FADE_WHOLE to Color.Black,
    FADE_LIGHT to Color.Black.copy(alpha = FADE_LIGHT_ALPHA),
    1f to Color.Transparent,
)

@Composable
private fun PosterPlace(title: String, art: SampleArt) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = Tokens.sysSpaceInsetY.tvDp, end = Tokens.sysSpaceInsetX.tvDp),
        contentAlignment = Alignment.TopEnd,
    ) {
        Artwork(title, art, wide = false, POSTER_WIDTH.tvDp, POSTER_HEIGHT.tvDp, corner = OctaveCorners.small)
    }
}

// One soft corner of the stage tone from the bottom leading corner, under every word, ring and edge, at `strength`.
@Composable
private fun Scrim(words: Rect, strength: Float) {
    val tone = ambientRow(OctaveTokens, TitleColour.Neutral).stage.copy(alpha = strength)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(
        Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val unit = 1.tvDp.toPx()
        val across = (words.right + PAST_WORDS) * unit
        val up = (STAGE_HEIGHT - words.top + PAST_WORDS) * unit
        val mirror = if (rtl) -1f else 1f
        scale(scaleX = mirror, scaleY = 1f) { drawCorner(tone, across, up, unit) }
    }
}

private fun DrawScope.drawCorner(tone: Color, across: Float, up: Float, unit: Float) {
    val fadeAcross = max(LEAST_FADE_ACROSS * unit, across * FADE_ACROSS_SHARE)
    val fadeUp = max(LEAST_FADE_UP * unit, up * FADE_UP_SHARE)
    val toneStops = RAMP.map { (at, strength) -> at to tone.copy(alpha = tone.alpha * strength) }.toTypedArray()
    drawRect(Brush.horizontalGradient(*toneStops, startX = across, endX = across + fadeAcross))
    val upStops = RAMP.map { (at, strength) -> at to Color.Black.copy(alpha = strength) }.toTypedArray()
    val top = size.height - up
    drawRect(Brush.verticalGradient(*upStops, startY = top, endY = top - fadeUp), blendMode = BlendMode.DstIn)
    val foot = Tokens.sysSpaceL * unit
    drawRect(
        Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - foot, endY = size.height),
        blendMode = BlendMode.DstIn,
    )
}
