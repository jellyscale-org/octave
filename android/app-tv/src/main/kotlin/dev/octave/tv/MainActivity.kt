package dev.octave.tv

import android.content.Context
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import dev.octave.tv.grid.Collection
import dev.octave.tv.grid.GridScreen
import dev.octave.tv.grid.GridSheets
import dev.octave.tv.grid.GridState
import dev.octave.tv.grid.Tonight
import dev.octave.tv.home.HomeScreen
import dev.octave.tv.home.HomeState
import dev.octave.tv.player.PlayRequest
import dev.octave.tv.player.PlayRequestSaver
import dev.octave.tv.player.PlayerControls
import dev.octave.tv.player.PlayerScreen
import dev.octave.tv.title.TitlePage
import dev.octave.tv.title.TitlePageState
import dev.octave.tv.title.titlePage
import dev.octave.tv.title.titlePageSaver
import dev.octave.tv.ui.theme.DeviceOctaveTheme
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp
import java.util.concurrent.atomic.AtomicReference
import dev.octave.design.OctaveTokensTvDark as Tokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val keyGate = KeyGate()
        val content = ComposeView(this).apply {
            setContent {
                CompositionLocalProvider(LocalKeyGate provides keyGate) { DeviceOctaveTheme { AppShell() } }
            }
        }
        setContentView(KeyGateLayout(this).apply {
            gate = keyGate
            addView(content, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        })
    }
}

// The activity's content. Every key press passes the gate on its way in: presses wait while one screen replaces
// another (see KeyGate).
internal class KeyGateLayout @JvmOverloads constructor(context: Context, attributes: AttributeSet? = null) :
    FrameLayout(context, attributes) {
    var gate: KeyGate? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (gate?.holds(event) == true) return true
        return super.dispatchKeyEvent(event)
    }
}

@Composable
private fun AppShell() {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var home by rememberSaveable(stateSaver = HomeState.Saver) { mutableStateOf(HomeState()) }
    // The time to finish by is one choice for Films and Shows.
    val tonight = rememberSaveable(saver = Tonight.Saver) { Tonight() }
    val films = rememberSaveable(saver = GridState.saver(Collection.Films, tonight)) {
        GridState(Collection.Films, tonight)
    }
    val shows = rememberSaveable(saver = GridState.saver(Collection.Shows, tonight)) {
        GridState(Collection.Shows, tonight)
    }
    val topBar = remember { TopBarState() }
    val gate = LocalKeyGate.current
    // A film playing, over everything else. The page it was played from keeps its place underneath.
    var playing by rememberSaveable(stateSaver = PlayRequestSaver) { mutableStateOf<PlayRequest?>(null) }
    val player = remember(playing) { playing?.let { PlayerControls(it.positionMs) } }

    // Presses wait until the player, or the page it closes to, has its opening focus.
    fun play(request: PlayRequest) {
        playing = request
        gate.close()
    }

    fun stopPlaying() {
        playing = null
        gate.close()
    }

    // Back in the player closes a menu or hides the band first; with nothing on screen it leaves the film.
    fun playerBack(): Boolean {
        val shown = player ?: return false
        if (!shown.back()) stopPlaying()
        return true
    }

    // A film's or show's page, over everything else. The screen it was opened from keeps its place underneath.
    var page by rememberSaveable(stateSaver = titlePageSaver(gate, ::play)) { mutableStateOf<TitlePageState?>(null) }

    // Presses wait until the page has its opening focus, or the screen left has its place back.
    fun openPage(title: String) {
        page = titlePage(title, gate, ::play) ?: return
        gate.close()
    }

    fun closePage() {
        page = null
        gate.close()
    }

    // Back on a page steps out a part at a time, then closes it.
    fun pageBack(): Boolean {
        val shown = page ?: return false
        if (!shown.back()) closePage()
        return true
    }

    fun gridOn(shown: Tab): GridState? = when (shown) {
        Tab.Films -> films
        Tab.Shows -> shows
        Tab.Home, Tab.Search -> null
    }

    // What tells one tab's screen from another's, and a Home opened afresh from the one before.
    fun screenOn(shown: Tab): Any {
        if (shown == Tab.Home) return home
        return gridOn(shown) ?: shown
    }

    // The screen last composed. Presses can arrive after a tab is chosen and before its screen replaces this.
    val composed = remember { AtomicReference<Any>() }
    val screen = playing ?: page ?: screenOn(tab)
    SideEffect { composed.set(screen) }

    fun isComposed(shown: Tab) = composed.get() === screenOn(shown)

    // Down from the top bar, to what the screen had focused last. It waits for the chosen screen: moving before
    // then would enter the one before, and change its place.
    fun goDown(): Boolean {
        if (!isComposed(tab)) return false
        if (tab == Tab.Home) home.focusFirstRow()
        gridOn(tab)?.focusLast()
        return true
    }

    // A grid's sheet, controls and letters take Back first. Then Home scrolls back to its top; a grid stays on the
    // card the viewer left.
    BackToTopBar(gate, topBar, stays = { playerBack() || pageBack() || gridOn(tab)?.back() == true }) {
        if (tab == Tab.Home) home.showRow(0)
        topBar.focus(tab)
    }

    val shownGrid = gridOn(tab)
    val shownPage = page
    OpenGateOnReturn(shownPage)
    val shownFilm = playing
    Box(Modifier.fillMaxSize().background(OctaveColors.ground)) {
        if (shownFilm != null && player != null) {
            key(shownFilm) { PlayerScreen(shownFilm, player, ::stopPlaying) }
            return@Box
        }
        if (shownPage != null) {
            key(shownPage) { TitlePage(shownPage) }
            return@Box
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = Tokens.sysSpaceInsetY.tvDp),
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        ) {
            TopBar(
                state = topBar,
                current = tab,
                onSelect = { selected ->
                    tab = selected
                    // Choosing Home opens it afresh, on its opening focus.
                    if (selected == Tab.Home) home = HomeState()
                    // A grid still composed does not open again, so its card is asked for here.
                    if (isComposed(selected)) gridOn(selected)?.focusPlace()
                },
                onDown = ::goDown,
            )
            Screen(tab, home, shownGrid, ::openPage)
        }
        // Nothing drawn for one grid is carried over to the other.
        if (shownGrid != null) key(shownGrid) { GridSheets(shownGrid) }
    }
}

// Once a page has closed, the presses that waited go on to the screen it was opened from, once that has its place
// back: its own effects ask for it as it is drawn again, by the frame after.
@Composable
private fun OpenGateOnReturn(page: TitlePageState?) {
    val openGate = rememberOpenGate()
    LaunchedEffect(page) {
        if (page != null) return@LaunchedEffect
        withFrameNanos {}
        withFrameNanos {}
        openGate()
    }
}

@Composable
private fun Screen(tab: Tab, home: HomeState, grid: GridState?, onOpen: (String) -> Unit) {
    if (tab == Tab.Home) {
        HomeScreen(home, onOpen)
        return
    }
    if (grid == null) {
        PlaceholderScreen(stringResource(tab.label))
        return
    }
    key(grid) { GridScreen(grid, onOpen) }
}

// Back goes to the top bar; with focus already there it is the system's, and leaves Octave. Where focus is gets
// read when Back is pressed: a handler switched on and off by recomposition is a frame late for a quick key pair.
// `stays` answers whether the screen kept Back for itself. Back waits behind presses the gate holds.
@Composable
private fun BackToTopBar(gate: KeyGate, topBar: TopBarState, stays: () -> Boolean, goToTopBar: () -> Unit) {
    val dispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
    val latestStays by rememberUpdatedState(stays)
    val latestGoToTopBar by rememberUpdatedState(goToTopBar)
    DisposableEffect(dispatcher, topBar) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (gate.holdsBack(::handleOnBackPressed)) return
                if (!topBar.hasFocus) {
                    if (!latestStays()) latestGoToTopBar()
                    return
                }
                // Stand aside and let the same Back through.
                isEnabled = false
                dispatcher.onBackPressed()
                isEnabled = true
            }
        }
        dispatcher.addCallback(callback)
        onDispose { callback.remove() }
    }
}

// shortcut: only the tab's name until the screen is built. Nothing to press, so focus stays on the tab.
@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        OctaveText(title, OctaveType.heading)
    }
}
