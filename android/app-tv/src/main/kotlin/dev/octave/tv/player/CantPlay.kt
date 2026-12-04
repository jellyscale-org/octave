package dev.octave.tv.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.sharedWords
import dev.octave.tv.title.PageButton
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// The words take no more than the note's measure.
private val MEASURE = Tokens.sysSizeNoteMeasure.tvDp

// When the film can't play: the reason's words in place of the picture, on the dark ground, with Try again focused
// and Back to details beside it (screen 07, B18). Every failure on the device gets the player's own reason.
// shortcut: no server reason reaches the player yet; map them here once it plays from the server.
@Composable
internal fun CantPlay(onTryAgain: () -> Unit, onBack: () -> Unit) {
    val tryAgain = remember { FocusRequester() }
    val back = remember { FocusRequester() }
    LaunchedEffect(Unit) { tryAgain.requestFocus() }
    Column(
        Modifier
            .fillMaxSize()
            .background(OctaveColors.ground)
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpace2xl.tvDp),
        verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
    ) {
        OctaveText(
            sharedWords(SharedR.string.reason_octave_player_failed_title, "kind" to "film"),
            OctaveType.heading,
            Modifier.widthIn(max = MEASURE).semantics { heading() },
            color = OctaveColors.textDisplay,
        )
        OctaveText(
            sharedWords(SharedR.string.reason_octave_player_failed_body),
            OctaveType.lead,
            Modifier.widthIn(max = MEASURE),
            color = OctaveColors.textSecondary,
        )
        Row(
            Modifier.padding(top = Tokens.sysSpaceL.tvDp),
            horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        ) {
            PageButton(
                sharedWords(SharedR.string.action_try_again),
                tryAgain,
                primary = true,
                onFocused = {},
                onClick = onTryAgain,
            )
            PageButton(sharedWords(SharedR.string.action_back_to_details), back, onFocused = {}, onClick = onBack)
        }
    }
}
