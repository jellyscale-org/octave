package dev.octave.tv.title

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import dev.octave.tv.KeyGate
import dev.octave.tv.player.PlayRequest
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sample.nextEpisode

// Where focus is on a show's page, outside an open menu or sheet.
internal sealed interface ShowSpot {
    // The underlined More after a note cut short.
    data object NoteMore : ShowSpot

    data object Action : ShowSpot

    data class Row(val kind: ChoiceKind) : ShowSpot

    data class Episode(val at: EpisodeAt) : ShowSpot

    data class Season(val season: Int) : ShowSpot

    // The show's own More, after the seasons.
    data object ShowMore : ShowSpot

    // The whole note, in its sheet.
    data object Note : ShowSpot
}

// A show's page: the details at the left, the episodes of the season open in the middle, the seasons at the right
// (the TV supplement, SP1 to SP13). An episode's page opens over it from the episode menu.
internal class ShowPageState(
    val page: SampleShowPage,
    private val gate: KeyGate,
    val play: (PlayRequest) -> Unit,
) : TitlePageState {
    override val id: String get() = page.show.id
    override val name: String get() = page.show.title

    // The episode the action plays.
    val next: EpisodeAt = page.nextEpisode()

    val source = ChoiceSource(page.tracks, qualities = page.qualities)
    val menus = titleChoices(page.tracks, versions = 0, page.qualities)
    private val rows: List<ChoiceKind> = menus.kinds

    // The season whose episodes are listed: the action's, as the page opens.
    var season by mutableIntStateOf(next.season)
        private set
    var noteOpen by mutableStateOf(false)
        private set
    var spot: ShowSpot by mutableStateOf(ShowSpot.Action)
        private set

    // The show's More shows while it would hold something: Remove from Continue watching, for a show on it.
    val hasShowMore: Boolean = page.show.place != null && !page.show.watched

    // Set as the page is laid out.
    var noteCut by mutableStateOf(false)
    var large = false
    var lineHeight = 0f

    val action = FocusRequester()
    val noteMore = FocusRequester()
    val noteWords = FocusRequester()
    val seasons = List(page.seasons.size) { FocusRequester() }
    val showMore = FocusRequester()
    val listScroll = ScrollState(0)
    val columnScroll = ScrollState(0)
    val noteScroll = ScrollState(0)
    private val episodes = mutableMapOf<EpisodeAt, FocusRequester>()

    // Episodes marked on this page, over what the server said.
    // shortcut: marking changes this page only; send it to the server once its place actions exist.
    private val marked = mutableStateMapOf<EpisodeAt, Boolean>()

    val episodeMenu = ActionSheet(gate)
    val showMenu = ActionSheet(gate)
    val toast = PageToast()

    // The episode whose menu is open, and its name as its row gives it.
    var menuFor: EpisodeAt? by mutableStateOf(null)
        private set
    var menuName = ""
        private set

    // An episode's page, open over this one, which episode it is, and the row Back returns to.
    var episodePage: FilmPageState? by mutableStateOf(null)
        private set
    private var pageAt: EpisodeAt? = null
    var returningTo: EpisodeAt? by mutableStateOf(null)
        private set

    // Whether the season listed last changed at once, entered before it was listed, or crossfades.
    var seasonAtOnce by mutableStateOf(false)
        private set

    // The row to focus once a season changed by entering it is drawn.
    private var pendingRow: EpisodeAt? = null

    // The details' control last focused, where Left from the episodes returns.
    private var lastLeft: ShowSpot = ShowSpot.Action

    // A Select going down on an episode, and whether it was held long enough to open the menu.
    private var selectDownOn: EpisodeAt? = null
    private var selectHeld = false

    fun isWatched(at: EpisodeAt): Boolean = marked[at] ?: page.seasons[at.season].episodes[at.episode].watched

    // The episode whose row has focus.
    fun listFocus(): EpisodeAt? = (spot as? ShowSpot.Episode)?.at

    // Whether focus is in the episodes or the seasons, below the details at large text.
    fun inList(): Boolean = spot is ShowSpot.Episode || spot is ShowSpot.Season || spot == ShowSpot.ShowMore

    fun episode(at: EpisodeAt): FocusRequester = episodes.getOrPut(at) { FocusRequester() }

    override fun focusOpening() {
        val shown = episodePage
        if (shown == null) {
            action.requestFocus()
            return
        }
        shown.focusOpening()
    }

    fun focused(at: ShowSpot) {
        spot = at
        if (at == ShowSpot.NoteMore || at == ShowSpot.Action || at is ShowSpot.Row) lastLeft = at
    }

    // Select and Menu on an episode row: Select plays it, held it opens the episode menu, as Menu does. The rest of
    // a held Select goes nowhere, so the menu it opened doesn't act on it.
    override fun key(event: KeyEvent): Boolean {
        episodePage?.let { return it.key(event) }
        val native = event.nativeKeyEvent
        if (!isSelect(native.keyCode) && native.keyCode != AndroidKeyEvent.KEYCODE_MENU) return false
        if (selectHeld && isSelect(native.keyCode)) {
            if (native.action == AndroidKeyEvent.ACTION_UP) selectHeld = false
            return true
        }
        val at = listFocus()?.takeIf { !anythingOpen() } ?: return false
        if (native.keyCode == AndroidKeyEvent.KEYCODE_MENU) {
            if (native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 0) openEpisodeMenu(at, menuName(at))
            return true
        }
        return selectOnRow(at, native)
    }

    private fun selectOnRow(at: EpisodeAt, native: AndroidKeyEvent): Boolean {
        if (native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 0) {
            selectDownOn = at
            return true
        }
        if (native.action == AndroidKeyEvent.ACTION_DOWN) {
            if (selectDownOn != at) return true
            selectDownOn = null
            selectHeld = true
            openEpisodeMenu(at, menuName(at))
            return true
        }
        if (selectDownOn == at) playEpisode(at, fromPlace = true)
        selectDownOn = null
        return true
    }

    // Each row says its name as it is focused, for the menu it may open.
    private val rowNames = mutableMapOf<EpisodeAt, String>()

    fun named(at: EpisodeAt, name: String) {
        rowNames[at] = name
    }

    private fun menuName(at: EpisodeAt): String = rowNames[at].orEmpty()

    private fun anythingOpen(): Boolean = menus.open != null || episodeMenu.open || showMenu.open || noteOpen

    override fun press(key: Key): Boolean {
        episodePage?.let { return it.press(key) }
        when {
            menus.open != null -> menus.press(key)
            episodeMenu.open -> episodeMenu.press(key)
            showMenu.open -> showMenu.press(key)
            noteOpen -> scrollNote(key)
            else -> pressOn(spot, key)
        }
        return true
    }

    private fun pressOn(at: ShowSpot, key: Key) {
        when (at) {
            ShowSpot.NoteMore -> pressOnNoteMore(key)
            ShowSpot.Action -> pressOnAction(key)
            is ShowSpot.Row -> pressOnRow(at.kind, key)
            is ShowSpot.Episode -> pressOnEpisode(at.at, key)
            is ShowSpot.Season -> pressOnSeason(at.season, key)
            ShowSpot.ShowMore -> pressOnShowMore(key)
            ShowSpot.Note -> Unit
        }
    }

    private fun pressOnNoteMore(key: Key) {
        when (key) {
            Key.DirectionDown -> action.requestFocus()
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun pressOnAction(key: Key) {
        when (key) {
            Key.DirectionUp -> if (noteCut) noteMore.requestFocus()
            Key.DirectionDown -> rows.firstOrNull()?.let(::focusRow) ?: belowDetails()
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun pressOnRow(kind: ChoiceKind, key: Key) {
        val index = rows.indexOf(kind)
        when (key) {
            Key.DirectionUp -> rows.getOrNull(index - 1)?.let(::focusRow) ?: action.requestFocus()
            Key.DirectionDown -> rows.getOrNull(index + 1)?.let(::focusRow) ?: belowDetails()
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun focusRow(kind: ChoiceKind) {
        menus.choice(kind).row.requestFocus()
    }

    // At large text the episodes follow the details; beside them, Down from the last row does nothing.
    private fun belowDetails() {
        if (large) enterSeason(season)
    }

    private fun pressOnEpisode(at: EpisodeAt, key: Key) {
        val last = page.seasons[at.season].episodes.lastIndex
        when (key) {
            Key.DirectionUp -> if (at.episode > 0) focusEpisode(at.copy(episode = at.episode - 1))
            Key.DirectionDown -> if (at.episode < last) focusEpisode(at.copy(episode = at.episode + 1))
            Key.DirectionLeft -> focusDetails()
            Key.DirectionRight -> focusSeason(season)
        }
    }

    // Up and Down along the seasons, the show's More after the last; Left enters the season focused.
    private fun pressOnSeason(index: Int, key: Key) {
        when (key) {
            Key.DirectionUp -> seasons.getOrNull(index - 1)?.requestFocus()
            Key.DirectionDown -> seasons.getOrNull(index + 1)?.requestFocus() ?: focusShowMore()
            Key.DirectionLeft -> enterSeason(index)
        }
    }

    private fun focusShowMore() {
        if (hasShowMore) showMore.requestFocus()
    }

    private fun pressOnShowMore(key: Key) {
        when (key) {
            Key.DirectionUp -> seasons.last().requestFocus()
            Key.DirectionLeft -> enterSeason(season)
        }
    }

    // The details' control last focused.
    private fun focusDetails() {
        when (val left = lastLeft) {
            ShowSpot.NoteMore -> noteMore.requestFocus()
            is ShowSpot.Row -> focusRow(left.kind)
            else -> action.requestFocus()
        }
    }

    private fun focusEpisode(at: EpisodeAt) {
        episode(at).requestFocus()
    }

    fun focusSeason(index: Int) {
        seasons[index].requestFocus()
    }

    private fun scrollNote(key: Key) {
        when (key) {
            Key.DirectionUp -> noteScroll.dispatchRawDelta(-lineHeight)
            Key.DirectionDown -> noteScroll.dispatchRawDelta(lineHeight)
        }
    }

    // The list at the viewer's place in that season, or its first episode. A season not yet listed is listed at
    // once, and the presses after this one wait until its rows are drawn.
    fun enterSeason(entered: Int) {
        if (page.seasons[entered].episodes.isEmpty()) return
        val target = EpisodeAt(entered, if (next.season == entered) next.episode else 0)
        if (entered == season) return focusEpisode(target)
        seasonAtOnce = true
        season = entered
        pendingRow = target
        gate.close()
    }

    // After a season is listed: the row it was entered at, if any. Answers whether it took focus.
    fun focusPendingRow(): Boolean {
        val target = pendingRow ?: return false
        pendingRow = null
        focusEpisode(target)
        return true
    }

    // The list follows the season with focus once it rests there.
    fun showSeason(index: Int) {
        seasonAtOnce = false
        season = index
    }

    fun openNote() {
        noteOpen = true
        noteWords.requestFocus()
    }

    fun playEpisode(at: EpisodeAt, fromPlace: Boolean) = playShowEpisode(this, at, fromPlace)

    fun openEpisodeMenu(at: EpisodeAt, name: String) {
        menuFor = at
        menuName = name
        episodeMenu.show(episodeActions(this, at))
    }

    fun mark(at: EpisodeAt, watched: Boolean) {
        marked[at] = watched
    }

    fun openEpisodePage(at: EpisodeAt, name: String) {
        pageAt = at
        episodePage = episodePageFor(this, at, gate, name)
        gate.close()
    }

    // Back from an episode's page returns to its row, once the show's page is drawn again.
    private fun closeEpisodePage() {
        returningTo = pageAt
        pageAt = null
        episodePage = null
        gate.close()
    }

    fun finishReturn() {
        val to = returningTo ?: return
        returningTo = null
        focusEpisode(to)
    }

    // Back steps out a part at a time: the episode's page, a menu or sheet, then the episodes to the seasons, then
    // the page.
    override fun back(): Boolean {
        episodePage?.let { shown ->
            if (!shown.back()) closeEpisodePage()
            return true
        }
        if (menus.close()) return true
        if (closeSheet()) return true
        if (listFocus() == null) return false
        focusSeason(season)
        return true
    }

    // A sheet closes before focus returns to what opened it: focus can't leave a sheet while it is open.
    private fun closeSheet(): Boolean {
        if (episodeMenu.open) {
            closeEpisodeMenu()
            return true
        }
        if (showMenu.open) {
            closeShowMenu()
            return true
        }
        if (!noteOpen) return false
        noteOpen = false
        noteMore.requestFocus()
        return true
    }

    fun closeEpisodeMenu() {
        episodeMenu.close()
        menuFor?.let(::focusEpisode)
    }

    fun closeShowMenu() {
        showMenu.close()
        showMore.requestFocus()
    }
}

private fun isSelect(code: Int): Boolean =
    code == AndroidKeyEvent.KEYCODE_DPAD_CENTER || code == AndroidKeyEvent.KEYCODE_ENTER ||
        code == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER
