package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP

// The focus gate's steps, and its walks through the film and show pages it opens.

internal sealed interface Step {
    val keys: List<Int>

    data class Tap(val key: Int) : Step {
        override val keys = listOf(key)
    }

    data class Hold(val key: Int, val presses: Int) : Step {
        override val keys = List(presses) { key }
    }

    // Separate presses with no pause between them.
    data class Burst(override val keys: List<Int>) : Step
}

internal fun taps(vararg keys: Int): List<Step> = keys.map { Step.Tap(it) }

internal fun times(count: Int, key: Int): List<Step> = List(count) { Step.Tap(key) }

// From Continue watching's first card: Recently added's first film opens its page, quickly too, and Back returns
// to the card; then a show of numbered episodes. It ends where it began.
internal fun homePages(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
    addAll(filmWalk(rows = 2, tiles = 2, descriptionCut = false))
    add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN)))
    add(Step.Burst(listOf(KEYCODE_BACK, KEYCODE_DPAD_RIGHT)))
    add(Step.Tap(KEYCODE_DPAD_LEFT))
    add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_BACK)))
    add(Step.Hold(KEYCODE_DPAD_RIGHT, 8))
    add(Step.Tap(KEYCODE_DPAD_CENTER))
    addAll(numberedShowWalk())
    add(Step.Hold(KEYCODE_DPAD_LEFT, 8))
    add(Step.Tap(KEYCODE_DPAD_UP))
}

// From a film's page on Resume: the description's More and About from it where the description is cut; down the
// choice rows to About and back up; along the tiles, About from them and back; a row's menu moved in, chosen
// from, opened again and closed with Back; quick pairs; and Back to the card.
private fun filmWalk(rows: Int, tiles: Int, descriptionCut: Boolean): List<Step> = buildList {
    addAll(playerWalk())
    if (descriptionCut) addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER, KEYCODE_BACK, KEYCODE_DPAD_DOWN))
    addAll(times(rows + 2, KEYCODE_DPAD_DOWN))
    addAll(times(rows + 1, KEYCODE_DPAD_UP))
    addAll(times(tiles + 1, KEYCODE_DPAD_RIGHT))
    addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_BACK))
    addAll(times(tiles, KEYCODE_DPAD_LEFT))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER, KEYCODE_BACK))
    add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)))
    add(Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)))
    add(Step.Burst(listOf(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP)))
    add(Step.Tap(KEYCODE_BACK))
}

// From Resume or Play: the film plays, Select pauses it on the band's Play, along the buttons to both ends, the
// timeline and back down, Subtitles and audio through both lists, a subtitle chosen, opened again on it and closed
// with Back, then Back hides the band and Back again returns to Resume or Play. Paused, the band never hides by
// itself, so nothing but the keys moves focus.
private fun playerWalk(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER))
    addAll(times(2, KEYCODE_DPAD_LEFT))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
    addAll(times(2, KEYCODE_DPAD_RIGHT))
    addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
    addAll(times(4, KEYCODE_DPAD_UP))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER, KEYCODE_BACK, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_BACK, KEYCODE_BACK))
}

// From a show's page whose episodes are known by number, two seasons of six: Audio's menu chosen from, Subtitles'
// menu closed with Back, nothing below Subtitles, the list to its end and a row's More, the other season, Down
// straight after Left, and Back a part at a time.
private fun numberedShowWalk(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP))
    addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_DOWN))
    add(Step.Tap(KEYCODE_DPAD_RIGHT))
    add(Step.Hold(KEYCODE_DPAD_DOWN, 8))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_UP, KEYCODE_BACK))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT))
    add(Step.Burst(listOf(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN)))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_BACK, KEYCODE_BACK))
}

// From Films' first card: Nine Winters North, the third row's last card, its page, and back to the first card.
internal fun filmFromFilms(): List<Step> = buildList {
    addAll(times(2, KEYCODE_DPAD_DOWN))
    addAll(times(5, KEYCODE_DPAD_RIGHT))
    add(Step.Tap(KEYCODE_DPAD_CENTER))
    addAll(filmWalk(rows = 3, tiles = 3, descriptionCut = true))
    addAll(times(5, KEYCODE_DPAD_LEFT))
    addAll(times(2, KEYCODE_DPAD_UP))
}

// From Shows' first card: Saltmarsh Radio, under way in its second season, then Orrery Lane, whose seven
// seasons are a list, each page and back to the first card.
internal fun showsFromShows(): List<Step> = buildList {
    addAll(times(2, KEYCODE_DPAD_DOWN))
    addAll(times(4, KEYCODE_DPAD_RIGHT))
    add(Step.Tap(KEYCODE_DPAD_CENTER))
    addAll(showUnderWayWalk())
    addAll(times(4, KEYCODE_DPAD_LEFT))
    addAll(times(2, KEYCODE_DPAD_UP))
    add(Step.Tap(KEYCODE_DPAD_DOWN))
    addAll(times(5, KEYCODE_DPAD_RIGHT))
    add(Step.Tap(KEYCODE_DPAD_CENTER))
    addAll(manySeasonsWalk())
    addAll(times(5, KEYCODE_DPAD_LEFT))
    add(Step.Tap(KEYCODE_DPAD_UP))
}

// Audio's menu chosen from; the note's More, its sheet and Back; the list from the place to its end, a
// row's More, Left to the column and back; the seasons to the show's More and Down into the season listed; back
// along the tabs, Right and Down together into another season, and Back out.
private fun showUnderWayWalk(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
    addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_BACK))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT))
    add(Step.Hold(KEYCODE_DPAD_DOWN, 5))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_BACK))
    addAll(times(3, KEYCODE_DPAD_RIGHT))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT))
    add(Step.Burst(listOf(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN)))
    addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT, KEYCODE_BACK))
}

// The Season button's list to its end, a season chosen and its rows, the list opened again and closed with Back,
// Left to the column, and Back out.
private fun manySeasonsWalk(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER))
    add(Step.Hold(KEYCODE_DPAD_DOWN, 8))
    addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER))
    add(Step.Burst(listOf(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP)))
    addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_LEFT, KEYCODE_BACK))
}
