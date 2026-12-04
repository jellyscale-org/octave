package dev.octave.tv.title

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.octave.tv.Message
import dev.octave.tv.MessageButton
import dev.octave.tv.Placeholders
import dev.octave.tv.reasonBody
import dev.octave.tv.reasonHeading
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// The picture's place while a page loads, as wide as a film page's picture.
private const val PICTURE_WIDTH = 1024

private val pageInsets = Modifier
    .fillMaxSize()
    .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp)

// Loading (screen 04, B10): the title from the card at once, then the picture's place in the placeholder tone.
@Composable
internal fun LoadingTitle(state: LoadingPage) {
    Column(pageInsets, verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceL.tvDp)) {
        PageTitle(state.name, width = null)
        Placeholders(rows = 1, width = PICTURE_WIDTH.tvDp, height = (PICTURE_WIDTH * 9 / 16).tvDp)
    }
}

// A refusal as a screen (screen 04, B11): Back where the title has gone, else Try again. A show with no episode yet
// says so (screen 03, B11), with no button.
@Composable
internal fun MessageTitle(state: MessagePage, onRetry: () -> Unit, onBack: () -> Unit) {
    val problem = state.problem
    if (state.message == PageMessage.NoEpisodes || problem == null) {
        Message(
            sharedWords(SharedR.string.empty_season_title),
            sharedWords(SharedR.string.empty_season_body),
            button = null,
            modifier = pageInsets,
        )
        return
    }
    val button = if (state.message == PageMessage.NotFound) {
        MessageButton(SharedR.string.action_back, state.button, onBack)
    } else {
        MessageButton(SharedR.string.action_try_again, state.button, onRetry)
    }
    Message(reasonHeading(problem), reasonBody(problem), button, pageInsets)
}
