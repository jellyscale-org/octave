package dev.octave.tv.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.rememberOpenGate
import dev.octave.tv.sharedWords
import dev.octave.tv.title.LocalShownArea
import dev.octave.tv.title.MoreBelow
import dev.octave.tv.title.ShownArea
import dev.octave.tv.title.showsItemsIn
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.floor
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// The left pane's width, and the right pane's widest, in canvas pixels.
private const val LEFT_WIDTH = 560
private const val RIGHT_WIDTH = 1040

// Settings under the top bar: two panes, the groups at the left and the focused group's settings at the right (screen
// 08, Layout). Directions and Select move only as SettingsState says. Presses wait until a new level is focused.
@Composable
internal fun SettingsScreen(state: SettingsState, choices: PlaybackChoices) {
    val openGate = rememberOpenGate()
    LaunchedEffect(state.levelsOpened) {
        state.focusHere()
        withFrameNanos {}
        openGate()
    }
    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                // Settings acts as a key goes down; its release goes nowhere else.
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent event.key in KEYS
                state.press(event.key)
            },
    ) {
        Panes(state, choices)
    }
}

@Composable
private fun Panes(state: SettingsState, choices: PlaybackChoices) {
    // The right pane is named by what it shows: the group's settings, or a setting's choices.
    val groupName = stringResource(state.group.heading)
    val paneName = if (state.level == Level.Choices) settingName(state.focusedSetting) else groupName
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp)
            .padding(bottom = Tokens.sysSpaceInsetY.tvDp - RING_ROOM),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceXl.tvDp),
    ) {
        Pane(Modifier.width(LEFT_WIDTH.tvDp)) { LeftPane(state) }
        val right = Modifier.widthIn(max = RIGHT_WIDTH.tvDp).weight(1f, fill = false)
        // The text scrolls itself, outside a scrolling pane.
        if (state.level == Level.Licences || state.level == Level.Text) {
            Column(right.fillMaxHeight().padding(vertical = RING_ROOM)) { LicenceText(state, LICENCES[state.licence]) }
            return@Row
        }
        Pane(right.semantics { contentDescription = paneName }) { RightPane(state, choices) }
    }
}

private val KEYS = setOf(
    Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
    Key.DirectionCenter, Key.Enter, Key.NumPadEnter,
)

// Wide enough that no row's 48 dp touch target, which Android reports a 36 dp row at, reaches its neighbour's.
private val ROW_GAP = Tokens.sysSpaceM.tvDp

// Inside the ring, as a row's words are.
private val TEXT_PADDING_X = 20.tvDp
private val TEXT_PADDING_Y = 14.tvDp

// Room inside a pane's edges for the ring round its first and last rows.
private val RING_ROOM = (Tokens.sysFocusRingOffset + Tokens.sysFocusRingWidth).tvDp

// Scrolls the focused row into view with room past it, so the row next to it always shows a little: a row that lies
// wholly outside the pane as it takes focus is missing from what accessibility services can see until the pane has
// scrolled. The first and last rows stop at the pane's ends.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun rememberNextInView(): BringIntoViewSpec {
    val room = with(LocalDensity.current) { NEXT_ROOM.toPx() }
    return remember(room) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
                val above = offset - room
                val below = offset + size + room - containerSize
                if (above < 0f) return above
                if (below > 0f) return below.coerceAtMost(above)
                return 0f
            }
        }
    }
}

// Past the gap between rows, into the next row.
private val NEXT_ROOM = (Tokens.sysSpaceM + Tokens.sysSpaceL).tvDp

// A pane scrolls to keep the focused row whole, with its ring, and shows only whole rows, with a chevron while more
// follow.
@Composable
private fun Pane(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shown = remember { ShownArea() }
    val scroll = rememberScrollState()
    Column(modifier.fillMaxHeight()) {
        CompositionLocalProvider(LocalBringIntoViewSpec provides rememberNextInView(), LocalShownArea provides shown) {
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .showsItemsIn(shown, inset = with(LocalDensity.current) { RING_ROOM.roundToPx() })
                    .verticalScroll(scroll, enabled = false)
                    .padding(vertical = RING_ROOM),
                verticalArrangement = Arrangement.spacedBy(ROW_GAP),
                content = content,
            )
        }
        if (scroll.maxValue > 0) MoreBelow(scroll.canScrollForward, Modifier.padding(start = TEXT_PADDING_X))
    }
}

@Composable
private fun LeftPane(state: SettingsState) {
    when (state.level) {
        Level.Groups, Level.Settings -> Group.entries.forEach { GroupRow(state, it) }
        // Focus passes through the marked one on its way back to the settings.
        Level.Choices -> state.group.settings.forEachIndexed { index, setting ->
            val name = settingName(setting)
            val marked = index == state.setting
            SettingRow(state, "left-${setting.name}", name, Trailing.None, name, focusable = marked, marked = marked)
        }
        Level.Licences, Level.Text -> LICENCES.forEachIndexed { index, licence ->
            val marked = state.level == Level.Text && index == state.licence
            val spoken = "${licence.name}, ${licence.licence}"
            SettingRow(state, licence.name, licence.name, Trailing.None, spoken, true, marked, under = licence.licence)
        }
    }
}

// A group: its settings show at the right while it has focus; marked while focus is in them.
@Composable
private fun GroupRow(state: SettingsState, group: Group) {
    val name = stringResource(group.heading)
    val marked = state.level == Level.Settings && state.group == group
    SettingRow(state, group.name, name, Trailing.None, name, focusable = true, marked = marked)
}

@Composable
private fun RightPane(state: SettingsState, choices: PlaybackChoices) {
    when (state.level) {
        Level.Groups, Level.Settings -> GroupSettings(state, choices)
        Level.Choices -> SkipChoices(state, choices)
        // Drawn outside a scrolling pane, in Panes.
        Level.Licences, Level.Text -> Unit
    }
}

@Composable
private fun GroupSettings(state: SettingsState, choices: PlaybackChoices) {
    val inside = state.level == Level.Settings
    state.group.settings.forEach { setting ->
        val name = settingName(setting)
        val trailing = trailingOf(setting, choices)
        SettingRow(state, setting.name, name, trailing, spoken(name, trailing, helpOf(setting)), focusable = true)
    }
    if (state.saveFailed) {
        val reason = sharedWords(SharedR.string.reason_octave_octave_failed_title)
        UnderTheList("$reason ${sharedWords(SharedR.string.reason_octave_octave_failed_body)}", alert = true)
    }
    val help = helpOf(state.focusedSetting)
    if (inside && help != null) UnderTheList(help, alert = false)
}

// The step in use is checked and focused; Select keeps a step and goes back, Back changes nothing.
@Composable
private fun SkipChoices(state: SettingsState, choices: PlaybackChoices) {
    SKIP_STEPS.forEach { seconds ->
        val words = sharedWords(SharedR.string.format_wait_seconds, "count" to seconds)
        val chosen = seconds == choices.skipStep
        SettingRow(
            state,
            "step-$seconds",
            words,
            Trailing.Choice(chosen),
            words,
            focusable = true,
            role = Role.RadioButton,
        )
    }
}

@Composable
private fun settingName(setting: Setting): String = stringResource(
    when (setting) {
        Setting.Autoplay -> SharedR.string.settings_autoplay
        Setting.SkipStep -> SharedR.string.settings_skip_step
        Setting.Version -> SharedR.string.settings_version
        Setting.Licences -> SharedR.string.settings_licences
    },
)

@Composable
private fun trailingOf(setting: Setting, choices: PlaybackChoices): Trailing = when (setting) {
    Setting.Autoplay -> Trailing.Switch(choices.autoplay)
    Setting.SkipStep -> Trailing.Value(sharedWords(SharedR.string.format_wait_seconds, "count" to choices.skipStep), true)
    Setting.Version -> Trailing.Value(versionName(), false)
    Setting.Licences -> Trailing.Opens
}

@Composable
private fun helpOf(setting: Setting): String? = when (setting) {
    Setting.Autoplay -> stringResource(SharedR.string.settings_autoplay_help)
    Setting.SkipStep, Setting.Version, Setting.Licences -> null
}

// A switch says On or Off after its name; a value is read after it; the help follows.
@Composable
private fun spoken(name: String, trailing: Trailing, help: String?): String {
    val value = when (trailing) {
        is Trailing.Switch -> sharedWords(if (trailing.on) SharedR.string.state_on else SharedR.string.state_off)
        is Trailing.Value -> trailing.words
        Trailing.None, Trailing.Opens, is Trailing.Choice -> null
    }
    return listOfNotNull(name, value, help).joinToString(", ")
}

@Composable
private fun versionName(): String {
    val context = LocalContext.current
    return remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
}

// A licence's whole text, taking focus as a block with the ring. Up and Down scroll it by whole lines, a screenful
// less one line at a time, with a chevron while more follows.
@Composable
private fun ColumnScope.LicenceText(state: SettingsState, licence: Licence) {
    val context = LocalContext.current
    val text = remember(licence) { licenceText(context.assets, licence) }
    var focused by remember { mutableStateOf(false) }
    val lineHeight = with(LocalDensity.current) { OctaveType.body.fontSize.toPx() * OctaveType.body.lineHeight.value }
    OctaveText(
        text,
        OctaveType.body,
        Modifier
            .weight(1f)
            .widthIn(max = Tokens.sysSizeNoteMeasure.tvDp + TEXT_PADDING_X * 2)
            .fillMaxWidth()
            .focusRequester(state.requester("text"))
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = "${licence.name}, ${licence.licence}. $text" }
            .focusable()
            .focusRing(focused, OctaveColors.focusRing)
            .padding(horizontal = TEXT_PADDING_X, vertical = TEXT_PADDING_Y)
            .onSizeChanged { state.textStep = (floor(it.height / lineHeight) - 1f).coerceAtLeast(1f) * lineHeight }
            .verticalScroll(state.text, enabled = false),
        OctaveColors.textPrimary,
    )
    MoreBelow(state.text.canScrollForward, Modifier.padding(start = TEXT_PADDING_X))
}
