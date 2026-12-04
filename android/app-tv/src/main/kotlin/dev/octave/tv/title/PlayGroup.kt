package dev.octave.tv.title

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.toSize
import dev.octave.tv.grid.Icon
import dev.octave.tv.home.PlaceLine
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val ROW_GAP = 16.tvDp
private val ROWS_GAP = 8.tvDp
private const val NAME_WIDTH = 154
private const val CHEVRON = 26
private val PLACE_GAP = 16.tvDp
private val PLACE_WIDTH = 120.tvDp
private val PLACE_TOP = 10.tvDp

// A row is as tall as a small control.
private const val CHOICE_ROW_HEIGHT = 56

// A row's name: the label's size in the body's weight.
private val NAME_STYLE = OctaveType.label.copy(fontWeight = OctaveType.body.fontWeight)

// The choice rows on the ground, with no box: each gives its name and the value that will play, with a down chevron.
// Select opens its menu. At large text the value wraps under the name.
@Composable
internal fun ChoiceRows(
    menus: ChoiceMenus,
    source: ChoiceSource,
    modifier: Modifier = Modifier,
    onFocused: (ChoiceKind) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ROWS_GAP)) {
        menus.choices.forEach { choice ->
            val name = choiceName(choice.kind)
            val value = choiceValue(source, choice)
            ChoiceRow(choice, name, value, onFocused = { onFocused(choice.kind) }, onOpen = { menus.open(choice) })
        }
    }
}

@Composable
private fun ChoiceRow(choice: Choice, name: String, value: String, onFocused: () -> Unit, onOpen: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val spoken = twoFacts(name, value)
    Row(
        Modifier
            .fillMaxWidth()
            .drawnOnlyWhole()
            .heightIn(min = scaled(CHOICE_ROW_HEIGHT))
            .onGloballyPositioned { choice.rowBounds = Rect(it.positionInRoot(), it.size.toSize()) }
            .focusRequester(choice.row)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics { contentDescription = spoken }
            .clickable(interactionSource = null, indication = null, role = Role.DropdownList, onClick = onOpen)
            .focusRing(focused, colors.focusRing),
        horizontalArrangement = Arrangement.spacedBy(ROW_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLargeText()) {
            Column(Modifier.weight(1f)) {
                OctaveText(name, NAME_STYLE, color = colors.textSecondary)
                OctaveText(value, OctaveType.label)
            }
        } else {
            OctaveText(name, NAME_STYLE, Modifier.width(scaled(NAME_WIDTH)), colors.textSecondary)
            OctaveText(value, OctaveType.label, Modifier.weight(1f))
        }
        Icon(SharedR.drawable.ic_down, scaled(CHEVRON), colors.textSecondary)
    }
}

// The line under the action: how far the viewer got, then its words, such as "From 1:16:00, 1 h 12 min left".
@Composable
internal fun PlaceUnder(words: String, watched: Float?, modifier: Modifier = Modifier) {
    Row(
        modifier
            .drawnOnlyWhole()
            .padding(top = PLACE_TOP),
        horizontalArrangement = Arrangement.spacedBy(PLACE_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        watched?.let { PlaceLine(it, PLACE_WIDTH) }
        OctaveText(words, OctaveType.time, color = OctaveColors.textSecondary)
    }
}
