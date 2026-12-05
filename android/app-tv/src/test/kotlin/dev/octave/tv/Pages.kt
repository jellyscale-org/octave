package dev.octave.tv

import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

// Opening the sample's film and show pages with the remote, as a viewer would from Films and Shows.

// The canvas less the safe area: 96 px at the sides and 54 px at the top and foot.
internal const val PAGE_SAFE_LEFT = 96
internal const val PAGE_SAFE_RIGHT = 1920 - 96
internal const val PAGE_SAFE_TOP = 54

// Nine Winters North is the third row's last card in six columns, the ninth row's second in two.
internal fun AndroidComposeTestRule<*, MainActivity>.openNineWintersNorth(large: Boolean = false) {
    openFilms()
    if (large) {
        repeat(8) { press(KEYCODE_DPAD_DOWN) }
        press(KEYCODE_DPAD_RIGHT)
    } else {
        repeat(2) { press(KEYCODE_DPAD_DOWN) }
        repeat(5) { press(KEYCODE_DPAD_RIGHT) }
    }
    assertFocused("Nine Winters North")
    press(KEYCODE_DPAD_CENTER)
}

// Saltmarsh Radio is the third row's fifth card in six columns, the ninth row's first in two.
internal fun AndroidComposeTestRule<*, MainActivity>.openSaltmarshRadio(large: Boolean = false) {
    openShows()
    if (large) {
        repeat(8) { press(KEYCODE_DPAD_DOWN) }
    } else {
        repeat(2) { press(KEYCODE_DPAD_DOWN) }
        repeat(4) { press(KEYCODE_DPAD_RIGHT) }
    }
    assertFocused("Saltmarsh Radio")
    press(KEYCODE_DPAD_CENTER)
}

// What a screen reader says for what has focus.
internal fun AndroidComposeTestRule<*, *>.focusedName(): String {
    val node = onNode(isFocused()).fetchSemanticsNode()
    // A field is named by its hint, its label, whatever is typed in it.
    val hint = node.config.getOrNull(SemanticsProperties.HintText)
    if (hint != null && SemanticsProperties.EditableText in node.config) return hint
    val described = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().firstOrNull()
    return described ?: node.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString()
}

private const val RING_MIDDLE = 6

// The ring round a control on all four sides, outside what is drawn: 6 px out is the middle of the ring.
internal fun AndroidComposeTestRule<*, *>.assertRingAroundControl() {
    val bounds = focusedBounds()
    val screen = screen()
    val middleX = bounds.center.x
    val middleY = bounds.center.y
    val edges = listOf(
        middleX to bounds.top - RING_MIDDLE,
        middleX to bounds.bottom + RING_MIDDLE,
        bounds.left - RING_MIDDLE to middleY,
        bounds.right + RING_MIDDLE to middleY,
    )
    edges.forEach { (x, y) ->
        assertEquals("ring at $x, $y", StandardColors.focusRing.toArgb(), screen.getPixel(x.toInt(), y.toInt()))
    }
}

// What has focus lies wholly inside the safe area.
internal fun AndroidComposeTestRule<*, *>.assertFocusedInsideTheSafeArea(where: String) {
    val bounds = focusedBounds()
    assertTrue("$where: $bounds", bounds.left >= PAGE_SAFE_LEFT && bounds.right <= PAGE_SAFE_RIGHT)
    assertTrue("$where: $bounds", bounds.top >= PAGE_SAFE_TOP && bounds.bottom <= SAFE_FOOT)
}
