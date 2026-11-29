package dev.octave.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.home.HomeScreen
import dev.octave.tv.home.HomeState
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppShell() }
    }
}

@Composable
private fun AppShell() {
    var tab by remember { mutableStateOf(Tab.Home) }
    var home by remember { mutableStateOf(HomeState()) }
    val topBar = remember { TopBarState() }

    // Back goes to the top bar; with focus already there it is the system's, and leaves Octave.
    BackHandler(enabled = !topBar.hasFocus) {
        home.topRow = 0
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
            },
            onDown = { if (tab == Tab.Home) home.focusLast() },
        )
        if (tab != Tab.Home) {
            PlaceholderScreen(stringResource(tab.label))
            return@Column
        }
        HomeScreen(home)
    }
}

// shortcut: only the tab's name until the screen is built. Nothing to press, so focus stays on the tab.
@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        OctaveText(title, OctaveType.title)
    }
}
