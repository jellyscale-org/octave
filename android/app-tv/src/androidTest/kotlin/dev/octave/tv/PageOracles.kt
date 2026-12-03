package dev.octave.tv

import android.view.KeyEvent

// What a viewer expects to have focus on a film's or a show's page. Written from the intended behaviour (screens 03
// and 04 and the TV supplement's Tonight) with its own copy of the pages the gate opens: it shares nothing with the
// app. Sizes are in dp.
private const val BUTTON_HEIGHT = 36
private const val CHOICE_HEIGHT = 32
private const val TAB_HEIGHT = 28
private const val ROW_HEIGHT = 59
private const val SHEET_ROW_HEIGHT = 36

// Tonight offers 1, 2 or 3 episodes; up to five seasons are tabs.
private const val MOST_TONIGHT = 3
private const val MOST_TABS = 5

internal sealed interface PageOracle {
    val expected: Expected

    // Every key does something or nothing harmless on a page: Select plays nothing yet.
    val movingKeys: List<Int>
        get() = listOf(
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_BACK,
        )

    // Answers whether the press closed the page.
    fun press(key: Int): Boolean

    // Focus has rested: a season tab with focus has its season listed.
    fun settle() = Unit
}

// A film's actions, one column; Back closes the page.
internal class FilmOracle(private val actions: List<String>) : PageOracle {
    private var at = 0

    override val expected: Expected get() = Expected.Control(actions[at], height = BUTTON_HEIGHT)

    override fun press(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> at = (at - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_DOWN -> at = (at + 1).coerceAtMost(actions.lastIndex)
            KeyEvent.KEYCODE_BACK -> return true
        }
        return false
    }
}

// A show's seasons, each a list of its episodes' names as a row starts its name: "4, The Night Ferry".
internal class ShowModel(
    val action: String,
    val seasons: List<List<String>>,
    // The episode the action plays: its season and its place in the season.
    val nextSeason: Int,
    val nextEpisode: Int,
) {
    // Tonight's episodes as a sentence names them, from the action's, at most three.
    val tonight: List<String> = seasons
        .flatMapIndexed { season, episodes -> episodes.indices.map { season to it } }
        .dropWhile { it != nextSeason to nextEpisode }
        .take(MOST_TONIGHT)
        .map { (season, episode) -> sentenceName(season, episode) }

    // "E4", or for an episode of a later season "S3 E1".
    private fun sentenceName(season: Int, episode: Int): String {
        if (season == nextSeason) return "E${episode + 1}"
        return "S${season + 1} E${episode + 1}"
    }
}

private sealed interface ShowSpot {
    data object Action : ShowSpot

    data class Count(val count: Int) : ShowSpot

    data object StopAfter : ShowSpot

    data class Tab(val season: Int) : ShowSpot

    data object SeasonButton : ShowSpot

    data class Row(val season: Int, val episode: Int) : ShowSpot

    data class SheetRow(val season: Int) : ShowSpot
}

internal class ShowOracle(private val show: ShowModel) : PageOracle {
    private var spot: ShowSpot = ShowSpot.Action
    private var listed = show.nextSeason
    private var count = 1
    private var sheetOpen = false
    private val usesButton = show.seasons.size > MOST_TABS

    override val expected: Expected
        get() = when (val at = spot) {
            ShowSpot.Action -> Expected.Control(show.action, height = BUTTON_HEIGHT)
            is ShowSpot.Count -> Expected.Control(countName(at.count), height = CHOICE_HEIGHT)
            ShowSpot.StopAfter -> Expected.Control("Stop after ${show.tonight[count - 1]}", height = BUTTON_HEIGHT)
            is ShowSpot.Tab -> Expected.Control("Season ${at.season + 1}", height = TAB_HEIGHT)
            ShowSpot.SeasonButton ->
                Expected.Control("Season ${listed + 1}, ${show.seasons.size} seasons", height = BUTTON_HEIGHT)
            is ShowSpot.Row -> Expected.Row(show.seasons[at.season][at.episode], ROW_HEIGHT)
            is ShowSpot.SheetRow -> sheetRow(at.season)
        }

    private fun sheetRow(season: Int): Expected =
        Expected.Control("Season ${season + 1}, ${show.seasons[season].size} episodes", height = SHEET_ROW_HEIGHT)

    private fun countName(choice: Int) = if (choice == 1) "1 episode" else "$choice episodes"

    override fun settle() {
        val at = spot
        if (at is ShowSpot.Tab) listed = at.season
    }

    override fun press(key: Int): Boolean {
        if (key == KeyEvent.KEYCODE_BACK) return back()
        when (val at = spot) {
            ShowSpot.Action -> if (key == KeyEvent.KEYCODE_DPAD_DOWN) spot = ShowSpot.Count(count)
            is ShowSpot.Count -> pressOnCount(at.count, key)
            ShowSpot.StopAfter -> pressOnStopAfter(key)
            is ShowSpot.Tab -> pressOnTab(at.season, key)
            ShowSpot.SeasonButton -> pressOnSeasonButton(key)
            is ShowSpot.Row -> pressOnRow(at, key)
            is ShowSpot.SheetRow -> pressInSheet(at.season, key)
        }
        return false
    }

    private fun pressOnCount(choice: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> if (choice > 1) spot = ShowSpot.Count(choice - 1)
            KeyEvent.KEYCODE_DPAD_RIGHT ->
                spot = if (choice < show.tonight.size) ShowSpot.Count(choice + 1) else ShowSpot.StopAfter
            KeyEvent.KEYCODE_DPAD_UP -> spot = ShowSpot.Action
            KeyEvent.KEYCODE_DPAD_DOWN -> spot = seasons()
            // Choosing never moves focus.
            KeyEvent.KEYCODE_DPAD_CENTER -> count = choice
        }
    }

    private fun pressOnStopAfter(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> spot = ShowSpot.Count(show.tonight.size)
            KeyEvent.KEYCODE_DPAD_UP -> spot = ShowSpot.Action
            KeyEvent.KEYCODE_DPAD_DOWN -> spot = seasons()
        }
    }

    private fun pressOnTab(tab: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> if (tab > 0) spot = ShowSpot.Tab(tab - 1)
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (tab < show.seasons.lastIndex) spot = ShowSpot.Tab(tab + 1)
            KeyEvent.KEYCODE_DPAD_UP -> spot = ShowSpot.Count(count)
            KeyEvent.KEYCODE_DPAD_DOWN -> enter(tab)
            KeyEvent.KEYCODE_DPAD_CENTER -> listed = tab
        }
    }

    private fun pressOnSeasonButton(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = ShowSpot.Count(count)
            KeyEvent.KEYCODE_DPAD_DOWN -> enter(listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                sheetOpen = true
                spot = ShowSpot.SheetRow(listed)
            }
        }
    }

    // Down from the seasons enters a season at the action's episode, if it is that season's, or its first.
    private fun enter(season: Int) {
        listed = season
        val episode = if (season == show.nextSeason) show.nextEpisode else 0
        spot = ShowSpot.Row(season, episode)
    }

    private fun pressOnRow(at: ShowSpot.Row, key: Int) {
        val last = show.seasons[at.season].lastIndex
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = if (at.episode == 0) seasons() else at.copy(episode = at.episode - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (at.episode < last) spot = at.copy(episode = at.episode + 1)
        }
    }

    private fun pressInSheet(season: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (season > 0) spot = ShowSpot.SheetRow(season - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (season < show.seasons.lastIndex) spot = ShowSpot.SheetRow(season + 1)
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                listed = season
                closeSheet()
            }
        }
    }

    private fun closeSheet() {
        sheetOpen = false
        spot = ShowSpot.SeasonButton
    }

    // The listed season's tab, or the Season button.
    private fun seasons(): ShowSpot = if (usesButton) ShowSpot.SeasonButton else ShowSpot.Tab(listed)

    // The sheet, then the list to the seasons, then the page.
    private fun back(): Boolean {
        if (sheetOpen) {
            closeSheet()
            return false
        }
        if (spot !is ShowSpot.Row) return true
        spot = seasons()
        return false
    }
}

private fun numbered(vararg titles: String) = titles.mapIndexed { index, title -> "${index + 1}, $title" }

private fun numbersOnly(episodes: Int) = (1..episodes).map { "$it, Episode $it" }

// The pages the gate opens, by the title on their card.
internal val PAGES: Map<String, () -> PageOracle> = mapOf(
    "Nine Winters North" to {
        FilmOracle(listOf("Resume from 1 hour 16 minutes", "Start over", "Subtitles and audio"))
    },
    "The Long Quiet" to { FilmOracle(listOf("Play", "Subtitles and audio")) },
    "Saltmarsh Radio" to {
        ShowOracle(
            ShowModel(
                action = "Resume S2 E4",
                seasons = listOf(
                    numbered(
                        "Dead Air", "The Shipping Forecast", "Long Wave", "Static on the Line", "High Water",
                        "Sign-off",
                    ),
                    numbered(
                        "Back on Air", "Spring Tide", "The Lighthouse Keeper", "The Night Ferry", "Interference",
                        "Last Request", "Low Pressure",
                    ),
                    numbered("New Frequency", "The Second Caller"),
                ),
                nextSeason = 1,
                nextEpisode = 3,
            ),
        )
    },
    "The Understudies" to { ShowOracle(ShowModel("Play S1 E1", List(2) { numbersOnly(6) }, 0, 0)) },
    "Orrery Lane" to { ShowOracle(ShowModel("Play S1 E1", List(7) { numbersOnly(6) }, 0, 0)) },
)
