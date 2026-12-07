package dev.octave.tv.title

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import dev.octave.design.TvDarkTokens
import dev.octave.tv.pictures.FIRST_RETRY_WAIT_MS
import dev.octave.tv.pictures.Fetched
import dev.octave.tv.pictures.KeptColours
import dev.octave.tv.pictures.LONGEST_RETRY_WAIT_MS
import dev.octave.tv.pictures.LocalPictureSource
import dev.octave.tv.pictures.PictureSource
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.ui.theme.AmbientRow
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.TitleColour
import dev.octave.tv.ui.theme.TitleRowTheme
import dev.octave.tv.ui.theme.ambientRow
import dev.octave.tv.ui.theme.isHigherContrast
import dev.octave.tv.ui.theme.nameColour
import kotlinx.coroutines.delay

// The color a title's page shows, and how far it has come in from neutral, for a test to read.
internal data class ShownColor(val color: TitleColour, val share: Float)

internal val PageColor = SemanticsPropertyKey<ShownColor>("PageColor")
private var SemanticsPropertyReceiver.pageColor by PageColor

// A title's page on its title's ambient row (foundations.md, Ambient): the wash from the screen's top to its ground at
// the screen's foot, and the row's ground, raised and control tones in place of the neutral ones. The color comes from
// the poster, else the wide picture, else the name. It is taken once: as the page opens where it is known, else when
// the picture has loaded, in one crossfade in linear light (at once with reduced motion), never again while the page
// is open. With more contrast the page keeps the neutral row.
@Composable
internal fun TitleColored(name: String, art: SampleArt, content: @Composable () -> Unit) {
    val source = LocalPictureSource.current
    val picture = art.poster ?: art.wide
    val opened = remember { openingColor(source, name, picture) }
    var arrived by remember { mutableStateOf<TitleColour?>(null) }
    LaunchedEffect(Unit) {
        if (opened != null || picture == null) return@LaunchedEffect
        arrived = loadColor(source, picture)
    }
    val color = opened ?: arrived ?: TitleColour.Neutral
    val tokens = OctaveTokens
    val share = remember { Animatable(if (opened != null) 1f else 0f) }
    LaunchedEffect(color) {
        if (color == TitleColour.Neutral) return@LaunchedEffect
        val curve = tokens.sysMotionEasingStandard
        val easing = CubicBezierEasing(curve[0], curve[1], curve[2], curve[3])
        share.animateTo(1f, tween(tokens.sysMotionDurationCrossfade, easing = easing))
    }
    val shown = if (isHigherContrast()) ShownColor(TitleColour.Neutral, 1f) else ShownColor(color, share.value)
    TitleRowTheme(rowBetween(tokens, shown)) {
        val colors = OctaveColors
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(colors.wash, colors.ground)))
                .semantics { pageColor = shown },
        ) { content() }
    }
}

// Known as the page opens: the name's at once where there is no picture, else the picture's if it is kept.
private fun openingColor(source: PictureSource, name: String, picture: String?): TitleColour? {
    if (picture == null) return nameColour(name)
    return KeptColours.kept(source.server, picture)
}

// The picture's color, read as every client reads it (a straight 24 by 36 decode), and kept. Null where there is no
// picture to read.
private suspend fun loadColor(source: PictureSource, picture: String): TitleColour? =
    KeptColours.load(source.server, picture) { fetchPatiently(source, it) }

// A server that says to try again is asked again, each time after twice as long, for as long as the page is open.
private suspend fun fetchPatiently(source: PictureSource, name: String): Fetched {
    var wait = FIRST_RETRY_WAIT_MS
    while (true) {
        val fetched = source.fetch(name)
        if (fetched != Fetched.Later) return fetched
        delay(wait)
        wait = (wait * 2).coerceAtMost(LONGEST_RETRY_WAIT_MS)
    }
}

// The neutral row's tones moved `share` of the way to the shown color's, in linear light.
private fun rowBetween(tokens: TvDarkTokens, shown: ShownColor): AmbientRow {
    val neutral = ambientRow(tokens, TitleColour.Neutral)
    val titled = ambientRow(tokens, shown.color)
    fun mixed(role: (AmbientRow) -> Color) = mixLinear(role(neutral), role(titled), shown.share)
    return AmbientRow(
        ground = mixed { it.ground },
        wash = mixed { it.wash },
        control = mixed { it.control },
        raised = mixed { it.raised },
        scrim = mixed { it.scrim },
        stage = mixed { it.stage },
    )
}

private fun mixLinear(from: Color, to: Color, share: Float): Color {
    if (share >= 1f) return to
    if (share <= 0f) return from
    val start = from.convert(ColorSpaces.LinearSrgb)
    val end = to.convert(ColorSpaces.LinearSrgb)
    fun between(first: Float, second: Float) = first + (second - first) * share
    return Color(
        between(start.red, end.red),
        between(start.green, end.green),
        between(start.blue, end.blue),
        between(start.alpha, end.alpha),
        ColorSpaces.LinearSrgb,
    ).convert(ColorSpaces.Srgb)
}
