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
import dev.octave.tv.grid.Collection
import dev.octave.tv.grid.GridScreen
import dev.octave.tv.grid.GridState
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
    val films = rememberSaveable(saver = GridState.saver(Collection.Films)) { GridState(Collection.Films) }
    val shows = rememberSaveable(saver = GridState.saver(Collection.Shows)) { GridState(Collection.Shows) }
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

    // Down from the top bar, to the screen's own place. It waits for the chosen screen: moving before then
    // would enter the one before, and change its place.
    fun goDown(): Boolean {
        if (!isComposed(tab)) return false
        if (tab == Tab.Home) home.focusFirstRow()
        gridOn(tab)?.focusPlace()
        return true
    }

    // Home scrolls back to its top; a grid stays on the card the viewer left.
    BackToTopBar(topBar) {
        if (tab == Tab.Home) home.showRow(0)
        topBar.focus(tab)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(OctaveColors.ground)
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
        if (tab == Tab.Home) {
            HomeScreen(home)
            return@Column
        }
        val grid = gridOn(tab)
        if (grid == null) {
            PlaceholderScreen(stringResource(tab.label))
            return@Column
        }
        // Nothing drawn for one grid is carried over to the other.
        key(grid) { GridScreen(grid) }
    }
}

// Back goes to the top bar; with focus already there it is the system's, and leaves Octave. Where focus is gets
// read when Back is pressed: a handler switched on and off by recomposition is a frame late for a quick key pair.
@Composable
private fun BackToTopBar(topBar: TopBarState, goToTopBar: () -> Unit) {
    val dispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
    val latestGoToTopBar by rememberUpdatedState(goToTopBar)
    DisposableEffect(dispatcher, topBar) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!topBar.hasFocus) {
                    latestGoToTopBar()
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
