package dev.octave.tv.grid

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.octave.tv.home.clockTime
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A quick filter's height, and how much it grows with the text: canvas pixels.
private const val CHIP_HEIGHT = 64
private const val CHIP_GROWTH = 32

// The room a chosen filter's check takes: the check, the gap after it, and the padding either side.
private const val CHECK_SIZE = 28
private const val CHECK_GAP = 10
private const val CHIP_PADDING = 9
private const val CHIP_PADDING_GROWTH = 14
private const val CHEVRON_SIZE = 26
private const val CHEVRON_GAP = 2
private const val BUTTON_PADDING_X = 28
private val OUTLINE = 2.tvDp

private fun KeyEvent.isDown() = type == KeyEventType.KeyDown

// Canvas pixels, as `tvDp` gives them, for sizes worked out from the text size.
private fun canvas(pixels: Float): Dp = (pixels / 2f).dp

// The page heading and its count, then Sort and Jump to a letter. At large text the buttons take their own line.
@Composable
internal fun GridHeading(grid: GridState, modifier: Modifier = Modifier) {
    if (isLargeText()) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp)) {
            HeadingWords(grid)
            Row(horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp)) { HeadingButtons(grid) }
        }
        return
    }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HeadingWords(grid, Modifier.weight(1f))
        HeadingButtons(grid)
    }
}

@Composable
private fun HeadingWords(grid: GridState, modifier: Modifier = Modifier) {
    val collection = grid.collection
    Column(modifier) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp)) {
            OctaveText(
                stringResource(collection.heading),
                OctaveType.heading,
                Modifier.alignByBaseline().semantics { heading() },
            )
            OctaveText(
                countWords(grid),
                OctaveType.meta,
                Modifier
                    .alignByBaseline()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                OctaveColors.textSecondary,
            )
        }
        grid.switchedFor?.let { letter ->
            OctaveText(
                sharedWords(SharedR.string.letters_switched_to_title, "letter" to letter.toString()),
                OctaveType.meta,
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                OctaveColors.textSecondary,
            )
        }
    }
}

// "39 films", or with a filter in use "8 of 39 films".
@Composable
private fun countWords(grid: GridState): String {
    val collection = grid.collection
    val total = sharedWords(collection.countWords, "count" to collection.titles.size)
    if (!grid.filtering) return total
    return sharedWords(SharedR.string.filter_of_total, "shown" to grid.shown.size, "total" to total)
}

@Composable
private fun HeadingButtons(grid: GridState) {
    val order = sharedWords(SharedR.string.sort_current, "order" to stringResource(grid.sort.words))
    ControlButton(
        order,
        Modifier
            .focusRequester(grid.sortButton)
            .onFocusChanged { if (it.isFocused) grid.focused(Spot.SortButton) }
            .onPreviewKeyEvent { buttonKey(it, grid, toRight = grid.jumpButton) },
    ) { grid.openSheet(Sheet.Sort) }
    if (!isLargeText()) Spacer(Modifier.width(Tokens.sysSpaceS.tvDp))
    ControlButton(
        stringResource(SharedR.string.action_jump_to_letter),
        Modifier
            .focusRequester(grid.jumpButton)
            .onFocusChanged { if (it.isFocused) grid.focused(Spot.JumpButton) }
            .onPreviewKeyEvent { buttonKey(it, grid, toLeft = grid.sortButton) },
    ) { grid.indexEntry()?.requestFocus() }
}

// Left and Right move between the two buttons and stop at their ends; Down reaches the quick filters.
private fun buttonKey(
    event: KeyEvent,
    grid: GridState,
    toLeft: FocusRequester? = null,
    toRight: FocusRequester? = null,
): Boolean {
    if (!event.isDown()) return false
    when (event.key) {
        Key.DirectionLeft -> toLeft?.requestFocus()
        Key.DirectionRight -> toRight?.requestFocus()
        Key.DirectionDown -> grid.focusFilters()
        else -> return false
    }
    return true
}

// A secondary button: words outlined in the strong line colour.
@Composable
private fun ControlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val height = if (isLargeText()) Tokens.sysLargeTextControl else Tokens.sysSizeControl
    val shape = cornerShape(OctaveCorners.small)
    Box(
        modifier
            .heightIn(min = height.tvDp)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .focusRing(focused, OctaveColors.focusRing)
            .border(OUTLINE, OctaveColors.lineStrong, shape)
            .padding(horizontal = BUTTON_PADDING_X.tvDp),
        contentAlignment = Alignment.Center,
    ) {
        OctaveText(label, OctaveType.label)
    }
}

// All, Not watched yet, In progress and Finish by, in one row that wraps at large text.
@Composable
internal fun QuickFilters(grid: GridState, modifier: Modifier = Modifier) {
    // Each filter's line, so that Up and Down leave the row only from its first and last lines.
    val lines = remember(grid) { mutableMapOf<Chip, Float>() }
    val finishLabel = finishByLabel(grid.tonight.finishBy)
    val finishWidth = widestFinishByLabel(grid.tonight)
    FlowRow(
        // One group for screen readers.
        modifier.semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
        verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceS.tvDp),
    ) {
        Chip.entries.forEach { chip ->
            val label = when (chip) {
                Chip.All -> stringResource(SharedR.string.filter_all)
                Chip.NotWatched -> stringResource(SharedR.string.filter_not_watched)
                Chip.InProgress -> stringResource(SharedR.string.filter_in_progress)
                Chip.FinishBy -> finishLabel
            }
            FilterChip(
                label = label,
                on = grid.isOn(chip),
                isMenu = chip == Chip.FinishBy,
                menuOpen = grid.sheet == Sheet.FinishBy,
                closeMenu = grid::closeSheet,
                labelWidth = if (chip == Chip.FinishBy) finishWidth else null,
                modifier = Modifier
                    .focusRequester(grid.chips.getValue(chip))
                    .onPlaced { lines[chip] = it.positionInParent().y }
                    .onFocusChanged { if (it.isFocused) grid.focused(Spot.Filter(chip)) }
                    .onPreviewKeyEvent { chipKey(it, grid, chip, lines) },
            ) { grid.choose(chip) }
        }
    }
}

// Left and Right go through the filters in order, across lines, and stop at the ends. Up from the first line reaches
// Sort; Down from the last, the card last focused.
private fun chipKey(event: KeyEvent, grid: GridState, chip: Chip, lines: Map<Chip, Float>): Boolean {
    if (!event.isDown()) return false
    val order = Chip.entries
    val line = lines[chip]
    when (event.key) {
        Key.DirectionLeft -> order.getOrNull(chip.ordinal - 1)?.let { grid.chips.getValue(it).requestFocus() }
        Key.DirectionRight -> order.getOrNull(chip.ordinal + 1)?.let { grid.chips.getValue(it).requestFocus() }
        Key.DirectionUp -> {
            if (line != lines.values.minOrNull()) return false
            grid.sortButton.requestFocus()
        }
        Key.DirectionDown -> {
            if (line != lines.values.maxOrNull()) return false
            grid.focusCard(grid.place)
        }
        else -> return false
    }
    return true
}

@Composable
private fun finishByLabel(time: Long?): String {
    if (time == null) return stringResource(SharedR.string.filter_finish_by_any)
    return sharedWords(SharedR.string.filter_finish_by, "time" to clockTime(time))
}

// Finish by keeps one width, its longest label's, so choosing a time moves nothing on the row.
@Composable
private fun widestFinishByLabel(tonight: Tonight): Dp {
    val measurer = rememberTextMeasurer()
    val labels = listOf(finishByLabel(null)) + tonight.times.map { finishByLabel(it) }
    val widest = labels.maxOf { measurer.measure(it, OctaveType.label).size.width }
    return with(LocalDensity.current) { widest.toDp() }
}

// A quick filter: outlined, with full corners. Chosen, it has a check and rose words and border on a rose tint, and
// keeps its width: unchosen, the check's room is split either side of the label.
@Composable
private fun FilterChip(
    label: String,
    on: Boolean,
    isMenu: Boolean,
    menuOpen: Boolean,
    closeMenu: () -> Unit,
    labelWidth: Dp?,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale = LocalDensity.current.fontScale
    val height = canvas(CHIP_HEIGHT + CHIP_GROWTH * (scale - 1f))
    val check = canvas(CHECK_SIZE * scale)
    val padding = canvas(CHIP_PADDING + CHIP_PADDING_GROWTH * scale)
    val checkRoom = check + CHECK_GAP.tvDp
    val colors = OctaveColors
    val words = if (on) colors.textAccent else colors.textPrimary
    val action = if (isMenu) {
        // A menu button: it says it opens a menu, and whether that menu is open.
        Modifier
            .semantics {
                if (menuOpen) {
                    collapse { closeMenu(); true }
                } else {
                    expand { onClick(); true }
                }
            }
            .clickable(interactionSource = null, indication = null, role = Role.DropdownList, onClick = onClick)
    } else {
        Modifier.toggleable(on, interactionSource = null, indication = null, role = Role.Checkbox) { onClick() }
    }
    Row(
        modifier
            .heightIn(min = height)
            .onFocusChanged { focused = it.isFocused }
            .then(action)
            .focusRing(focused, colors.focusRing, corner = height / 2)
            .background(if (on) colors.accentTint else Color.Transparent, CircleShape)
            .border(OUTLINE, if (on) colors.accentMark else colors.lineStrong, CircleShape)
            .padding(horizontal = if (on) padding else padding + checkRoom / 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (on) {
            Icon(SharedR.drawable.ic_check, check, words)
            Spacer(Modifier.width(CHECK_GAP.tvDp))
        }
        Box(Modifier.widthIn(min = labelWidth ?: 0.tvDp), contentAlignment = Alignment.Center) {
            OctaveText(label, OctaveType.label, color = words)
        }
        if (isMenu) {
            Spacer(Modifier.width(CHEVRON_GAP.tvDp))
            Icon(SharedR.drawable.ic_down, canvas(CHEVRON_SIZE * scale), words)
        }
    }
}

@Composable
internal fun Icon(drawable: Int, size: Dp, color: Color, modifier: Modifier = Modifier) {
    Image(
        painterResource(drawable),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(color),
    )
}
