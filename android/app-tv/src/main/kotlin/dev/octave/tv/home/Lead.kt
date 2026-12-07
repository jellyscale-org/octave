package dev.octave.tv.home

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.sample.SampleKind
import dev.octave.tv.title.PlayButton
import dev.octave.tv.title.STAGE_WORDS_UNPLACED
import dev.octave.tv.title.STAGE_WORDS_WIDTH
import dev.octave.tv.title.StageTitle
import dev.octave.tv.title.currentMinute
import dev.octave.tv.title.endingAt
import dev.octave.tv.title.placedOnCanvas
import dev.octave.tv.title.playLine
import dev.octave.tv.title.spokenPlay
import dev.octave.tv.title.spokenPlayLine
import dev.octave.tv.title.twoFacts
import dev.octave.tv.title.stage.OnFill
import dev.octave.tv.title.stage.OnStage
import dev.octave.tv.title.stage.Stage
import dev.octave.tv.title.stage.StageMarks
import dev.octave.tv.title.stage.StageShape
import dev.octave.tv.title.stage.wordsMark
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.capLineBelow
import dev.octave.tv.ui.theme.endsOnBaseline
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tokenColor
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.roundToInt
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// The top bar's band, on the screen's wash, from the screen's top; it grows with the text.
private const val BAND_HEIGHT = 144
private const val BAND_GROWTH = 64

// The lead's stage under the band; from 130% text it is 32 px shorter, so the first row's heading still peeks.
private const val LEAD_HEIGHT = 780
private const val LARGER_TEXT_SHORTER = 32
private const val FADE_IN = 96
private const val POSTER_WIDTH = 520

private const val NOTE_LINES = 2
private const val REST_FILL = 0.5f
private const val FOCUS_FILL = 0.92f
private val HAIRLINE = 2.tvDp
private val CAPSULE = RoundedCornerShape(percent = 50)
private val DETAILS_WORDS = OctaveType.label.copy(fontWeight = FontWeight.SemiBold)

// The band's height in canvas pixels at this text size.
@Composable
internal fun bandHeight(): Int {
    val scale = LocalDensity.current.fontScale
    return BAND_HEIGHT + (BAND_GROWTH * (scale - 1f)).roundToInt()
}

// The gap from the words above the rows to the first row's heading: one step wider than any gap inside them, and
// from 130% text a step wider again.
@Composable
internal fun sectionGap(): Dp = if (isLargeText()) Tokens.sysSpace2xl.tvDp else Tokens.sysSpaceXl.tvDp

// What sits above the rows: the top bar's band, which the top bar lies on and moves with, then the lead, or with
// nothing to continue its message.
@Composable
internal fun HomeHead(home: HomeState, onOpen: (id: String, name: String) -> Unit) {
    val lead = home.lead
    Box(Modifier.fillMaxWidth().onSizeChanged { home.headHeight = it.height }) {
        if (lead != null) LeadStage(home, lead, onOpen)
        Column {
            Box(Modifier.fillMaxWidth().height(bandHeight().tvDp).background(OctaveColors.wash))
            if (home.nothingToContinue) NothingToContinue()
        }
    }
}

// Continue watching's first title, fixed, on the stage under the band: its picture fading in from the band, the
// scrim's corner under the words, which end `l` above the stage's foot. At larger text the words grow upward; past
// the band they start `l` under it and the stage grows to hold them.
@Composable
private fun LeadStage(home: HomeState, lead: SampleCard, onOpen: (id: String, name: String) -> Unit) {
    var words by remember { mutableStateOf(STAGE_WORDS_UNPLACED) }
    var wordsHeight by remember { mutableIntStateOf(0) }
    val marks = remember { StageMarks() }
    val unit = with(LocalDensity.current) { 1.tvDp.toPx() }
    val gap = Tokens.sysSpaceL
    val least = if (isLargeText()) LEAD_HEIGHT - LARGER_TEXT_SHORTER else LEAD_HEIGHT
    val height = maxOf(least, wordsHeight + 2 * gap)
    val shape = StageShape(height, FADE_IN, POSTER_WIDTH, minOf(least, POSTER_WIDTH * 3 / 2), posterTop = 0)
    Box(
        Modifier
            .padding(top = bandHeight().tvDp)
            .fillMaxWidth()
            .height(height.tvDp),
    ) {
        Stage(lead.title, lead.art, words, marks, shape)
        OnStage(marks) {
            LeadWords(
                home,
                lead,
                onOpen,
                Modifier
                    .endingAt(height - gap)
                    .padding(start = Tokens.sysSpaceInsetX.tvDp)
                    .placedOnCanvas { words = it }
                    .onSizeChanged { wordsHeight = (it.height / unit).roundToInt() }
                    .widthIn(max = STAGE_WORDS_WIDTH.tvDp),
            )
        }
    }
}

// From the top, on the rhythm: the title, the facts, a show's episode, the note, then Resume and Details.
@Composable
private fun LeadWords(home: HomeState, lead: SampleCard, onOpen: (id: String, name: String) -> Unit, modifier: Modifier) {
    val small = Tokens.sysSpaceS.tvDp
    Column(modifier) {
        StageTitle(lead.title, Modifier.endsOnBaseline())
        OctaveText(
            leadFacts(lead),
            OctaveType.meta,
            Modifier.capLineBelow(Tokens.sysSpaceL.tvDp, OctaveType.meta),
            OctaveColors.textSecondary,
        )
        val episode = lead.kind as? SampleKind.Episode
        episode?.let { OctaveText(leadLine(lead), OctaveType.body, Modifier.capLineBelow(small, OctaveType.body)) }
        lead.note?.let { LeadNote(it, Modifier.capLineBelow(small, OctaveType.body)) }
        LeadActions(home, lead, onOpen, Modifier.padding(top = Tokens.sysSpaceL.tvDp))
    }
}

// "Film · 2021 · 2 h 28 min", or "Show" for an episode, whose line says what plays.
@Composable
private fun leadFacts(lead: SampleCard): String {
    if (lead.kind is SampleKind.Episode) return stringResource(SharedR.string.kind_show)
    val length = (lead.kind as? SampleKind.Film)?.minutes?.let { runningTime(it) } ?: return leadLine(lead)
    return twoFacts(leadLine(lead), length)
}

@Composable
private fun LeadNote(note: String, modifier: Modifier) {
    val secondary = OctaveColors.textSecondary
    BasicText(
        note,
        modifier
            .widthIn(max = Tokens.sysSizeNoteMeasure.tvDp)
            .wordsMark(secondary),
        style = OctaveType.body.copy(color = secondary),
        maxLines = NOTE_LINES,
        overflow = TextOverflow.Ellipsis,
    )
}

// Resume, carrying the place, and Details. Down leaves for the first row's place, wherever it is drawn.
// shortcut: Select on Resume does nothing yet, as on Continue watching's cards, and holding Select or Menu opens
// nothing, as on a card; wire both when Home's cards play and have their title menu.
@Composable
private fun LeadActions(home: HomeState, lead: SampleCard, onOpen: (id: String, name: String) -> Unit, modifier: Modifier) {
    val progress = lead.progress
    val minutes = (lead.kind as? SampleKind.Film)?.minutes
    val now = currentMinute()
    val action = stringResource(if (progress != null) SharedR.string.action_resume else SharedR.string.action_play)
    Row(
        modifier
            .focusProperties {
                // Up from the rows lands on Resume, whichever button is nearer.
                onEnter = { if (requestedFocusDirection == FocusDirection.Up) home.resume.requestFocus() }
                // Left and Right stop at the buttons' ends.
                onExit = {
                    val sideways = requestedFocusDirection == FocusDirection.Left ||
                        requestedFocusDirection == FocusDirection.Right
                    if (sideways) cancelFocusChange()
                }
            }
            .focusGroup()
            .onPreviewKeyEvent {
                val down = it.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_DPAD_DOWN
                if (!down || home.rows.isEmpty()) return@onPreviewKeyEvent false
                if (it.type == KeyEventType.KeyDown) home.focusFirstRow()
                true
            },
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton(
            action,
            playLine(progress?.minutesLeft, minutes, now),
            spokenPlay(action, spokenPlayLine(progress?.minutesLeft, minutes, now)),
            progress?.watched,
            home.resume,
            onFocused = {
                home.onDetails = false
                home.showRow(ON_LEAD)
            },
            onClick = {},
        )
        DetailsButton(home, onOpen = { onOpen(lead.id, lead.title) })
    }
}

// A see-through capsule at the control's height: the control tone at 50% with a hairline edge, filling to 92% with
// focus.
@Composable
private fun DetailsButton(home: HomeState, onOpen: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val height = if (isLargeText()) Tokens.sysLargeTextControl.tvDp else Tokens.sysSizeControl.tvDp
    // Over a picture, the words are held to their contrast on the fill they have at rest; the neutral control tone
    // stands for every title's, so a color arriving moves nothing.
    val restFill = tokenColor(OctaveTokens.refColorAmbientNeutralControl).copy(alpha = REST_FILL)
    Box(
        Modifier
            .heightIn(min = height)
            .focusRequester(home.details)
            .onFocusChanged {
                focused = it.isFocused
                if (!it.isFocused) return@onFocusChanged
                home.onDetails = true
                home.showRow(ON_LEAD)
            }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onOpen)
            .focusRing(focused, colors.focusRing, Dp.Infinity)
            .background(colors.surfaceControl.copy(alpha = if (focused) FOCUS_FILL else REST_FILL), CAPSULE)
            .border(HAIRLINE, colors.lineHairline, CAPSULE)
            .padding(horizontal = Tokens.sysSpaceL.tvDp),
        contentAlignment = Alignment.Center,
    ) {
        OnFill(restFill) { OctaveText(stringResource(SharedR.string.action_details), DETAILS_WORDS) }
    }
}

// With nothing to continue there is no lead: its message, the heading's cap line `xl` under the band.
@Composable
private fun NothingToContinue() {
    val measure = Tokens.sysSizeNoteMeasure.tvDp
    Column(Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp)) {
        OctaveText(
            stringResource(SharedR.string.empty_continue_title),
            OctaveType.heading,
            Modifier
                .capLineBelow(Tokens.sysSpaceXl.tvDp, OctaveType.heading)
                .widthIn(max = measure)
                .semantics { heading() },
            OctaveColors.textDisplay,
        )
        OctaveText(
            stringResource(SharedR.string.empty_continue_body),
            OctaveType.lead,
            Modifier.capLineBelow(Tokens.sysSpaceS.tvDp, OctaveType.lead).widthIn(max = measure),
            OctaveColors.textSecondary,
        )
    }
}
