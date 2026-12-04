package dev.octave.tv.title

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.PlaceLine
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val GROUP_PADDING = 8.tvDp
private val ROW_PADDING_X = 20.tvDp
private val ROW_PADDING_Y = 8.tvDp
private val ROW_GAP = 16.tvDp
private val SEPARATOR = 2.tvDp
private const val NAME_WIDTH = 150
private const val CHEVRON = 26
private val ENDS_TOP = 10.tvDp

// A row's name: the label's size in the body's weight.
private val NAME_STYLE = OctaveType.label.copy(fontWeight = OctaveType.body.fontWeight)
private val ENDS_BOTTOM = 8.tvDp
private val PLACE_GAP = 16.tvDp
private val PLACE_WIDTH = 120.tvDp

// A row is as tall as a control; one whose value has a line under it is this tall, whichever value it shows.
internal const val CHOICE_ROW_HEIGHT = 72
internal const val TWO_LINE_CHOICE_ROW_HEIGHT = 96

// Resume or Play and the choices that shape it, on one raised panel with large corners.
@Composable
internal fun PlayGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .background(OctaveColors.sheetFill, cornerShape(OctaveCorners.large))
            .padding(GROUP_PADDING),
        content = content,
    )
}

// A row giving its name and the value that will play, with a down chevron: Select opens its menu. At large text the
// value wraps under the name. Lines under the value are in secondary text, such as when the pick ends.
@Composable
internal fun ChoiceRow(
    choice: Choice,
    name: String,
    value: String,
    spoken: String,
    separated: Boolean,
    onFocused: () -> Unit,
    onOpen: () -> Unit,
    under: List<String> = emptyList(),
    leastHeight: Int = CHOICE_ROW_HEIGHT,
) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val line = colors.lineSubtle
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = scaled(leastHeight))
            .drawBehind {
                if (!separated) return@drawBehind
                val inset = ROW_PADDING_X.toPx()
                val thickness = SEPARATOR.toPx()
                drawLine(line, Offset(inset, -thickness / 2), Offset(size.width - inset, -thickness / 2), thickness)
            }
            .onGloballyPositioned { choice.rowBounds = Rect(it.positionInRoot(), it.size.toSize()) }
            .focusRequester(choice.row)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics { contentDescription = spoken }
            .clickable(interactionSource = null, indication = null, role = Role.DropdownList, onClick = onOpen)
            .focusRing(focused, colors.focusRing)
            .padding(horizontal = ROW_PADDING_X, vertical = ROW_PADDING_Y),
        horizontalArrangement = Arrangement.spacedBy(ROW_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLargeText()) {
            Column(Modifier.weight(1f)) {
                OctaveText(name, NAME_STYLE, color = colors.textSecondary)
                ChoiceValue(value, under)
            }
        } else {
            OctaveText(
                name,
                NAME_STYLE,
                Modifier.width(scaled(NAME_WIDTH)),
                colors.textSecondary,
            )
            ChoiceValue(value, under, Modifier.weight(1f))
        }
        Icon(SharedR.drawable.ic_down, scaled(CHEVRON), colors.textSecondary)
    }
}

@Composable
private fun ChoiceValue(value: String, under: List<String>, modifier: Modifier = Modifier) {
    Column(modifier) {
        OctaveText(value, OctaveType.label)
        under.forEach { OctaveText(it, OctaveType.time, color = OctaveColors.textSecondary) }
    }
}

// When it ends: "1 h 12 min left, ends at 10:52 PM", after how far the viewer got where there is a place.
@Composable
internal fun PlayGroupEnds(ends: String, watched: Float?, modifier: Modifier = Modifier) {
    Row(
        modifier.padding(start = ROW_PADDING_X, end = ROW_PADDING_X, top = ENDS_TOP, bottom = ENDS_BOTTOM),
        horizontalArrangement = Arrangement.spacedBy(PLACE_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        watched?.let { PlaceLine(it, PLACE_WIDTH) }
        OctaveText(ends, OctaveType.time, color = OctaveColors.textSecondary)
    }
}

// The primary action, the group's full width.
@Composable
internal fun PrimaryAction(
    label: String,
    spoken: String,
    requester: FocusRequester,
    onFocused: () -> Unit,
) {
    // shortcut: Resume and Play play nothing until the player exists.
    PageButton(label, requester, Modifier.fillMaxWidth(), primary = true, spoken = spoken, onFocused = onFocused) {}
}
