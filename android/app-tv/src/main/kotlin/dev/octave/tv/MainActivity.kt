package dev.octave.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.octave.tv.grid.Collection
import dev.octave.tv.grid.GridScreen
import dev.octave.tv.grid.GridSheets
import dev.octave.tv.grid.GridState
import dev.octave.tv.grid.Tonight
import dev.octave.tv.home.HomeScreen
import dev.octave.tv.home.HomeState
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
        setContent { DeviceOctaveTheme { AppShell() } }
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
    val screen = screenOn(tab)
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
    BackToTopBar(topBar, stays = { gridOn(tab)?.back() == true }) {
        if (tab == Tab.Home) home.showRow(0)
        topBar.focus(tab)
    }

    val shownGrid = gridOn(tab)
    // Behind an open sheet, nothing is read out.
    val behindSheet = if (shownGrid?.sheet != null) Modifier.clearAndSetSemantics {} else Modifier
    Box(Modifier.fillMaxSize().background(OctaveColors.ground)) {
        Column(
            Modifier
                .fillMaxSize()
                .then(behindSheet)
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
            Screen(tab, home, shownGrid)
        }
        // Nothing drawn for one grid is carried over to the other.
        if (shownGrid != null) key(shownGrid) { GridSheets(shownGrid) }
    }
}

@Composable
private fun Screen(tab: Tab, home: HomeState, grid: GridState?) {
    if (tab == Tab.Home) {
        HomeScreen(home)
        return
    }
    if (grid == null) {
        PlaceholderScreen(stringResource(tab.label))
        return
    }
    key(grid) { GridScreen(grid) }
}

// Back goes to the top bar; with focus already there it is the system's, and leaves Octave. Where focus is gets
// read when Back is pressed: a handler switched on and off by recomposition is a frame late for a quick key pair.
// `stays` answers whether the screen kept Back for itself.
@Composable
private fun BackToTopBar(topBar: TopBarState, stays: () -> Boolean, goToTopBar: () -> Unit) {
    val dispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
    val latestStays by rememberUpdatedState(stays)
    val latestGoToTopBar by rememberUpdatedState(goToTopBar)
    DisposableEffect(dispatcher, topBar) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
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
