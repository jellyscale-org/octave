package dev.octave.tv

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR
import dev.octave.tv.sample.SampleHomeData
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp

enum class Tab(@StringRes val label: Int) {
    Home(SharedR.string.nav_home),
    Films(SharedR.string.nav_films),
    Shows(SharedR.string.nav_shows),
    Search(SharedR.string.nav_search),
}

class TopBarState {
    var hasFocus by mutableStateOf(false)
    val tabs = Tab.entries.associateWith { FocusRequester() }
    val account = FocusRequester()

    // Whether focus is being put on a chosen stop, which entering the bar must not move to the current tab.
    var aiming = false
        private set

    // A tab, or with none the account button, which Settings is opened from.
    fun focus(tab: Tab?) {
        val requester = if (tab == null) account else tabs.getValue(tab)
        aiming = true
        requester.requestFocus()
        aiming = false
    }
}

// Android's touch target, which the system reports a smaller control as.
private val MIN_TARGET = 48.dp

// A tab's height as drawn: its label between padding, inside the bar's height.
private val TAB_PADDING_X = 14.tvDp
private val TAB_PADDING_Y = 10.tvDp
private val TAB_HEIGHT = 56.tvDp

// The wordmark keeps its size at every text size: it is a logo, not text.
private val WORDMARK_HEIGHT = 34.tvDp

// `current` is the tab shown, none in Settings. `onDown` answers whether focus may leave downwards.
@Composable
fun TopBar(
    state: TopBarState,
    current: Tab?,
    onSelect: (Tab) -> Unit,
    onAccount: () -> Unit,
    onDown: () -> Boolean,
) {
    val large = isLargeText()
    val height = if (large) Tokens.sysLargeTextNavHeight else Tokens.sysSizeNavHeight
    val avatar = (if (large) Tokens.sysLargeTextAvatar else Tokens.sysSizeAvatar).tvDp
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp)
            .heightIn(min = height.tvDp)
            .onFocusChanged { state.hasFocus = it.hasFocus }
            .focusProperties {
                // Coming up lands on the current tab (in Settings, the account button), not on whatever is nearest.
                onEnter = { if (!state.aiming) state.focus(current) }
                onExit = {
                    if (requestedFocusDirection == FocusDirection.Down && !onDown()) cancelFocusChange()
                }
            }
            .focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(SharedR.drawable.wordmark),
            contentDescription = stringResource(R.string.app_name),
            // The tabs start further from the wordmark than from each other.
            modifier = Modifier
                .padding(end = Tokens.sysSpaceL.tvDp - Tokens.sysSpaceM.tvDp)
                .height(WORDMARK_HEIGHT),
            contentScale = ContentScale.FillHeight,
            colorFilter = ColorFilter.tint(OctaveColors.textPrimary),
        )
        Tab.entries.forEach { tab ->
            TopBarTab(
                label = stringResource(tab.label),
                current = tab == current,
                modifier = Modifier.focusRequester(state.tabs.getValue(tab)),
                onClick = { onSelect(tab) },
            )
        }
        Spacer(Modifier.weight(1f))
        AccountButton(avatar, Modifier.focusRequester(state.account), onAccount)
    }
}

// A tab: secondary words at rest, primary with a rose bar along its foot when current, and the ring when focused.
@Composable
private fun TopBarTab(label: String, current: Boolean, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val color = if (current) colors.tabTextSelected else colors.tabTextRest
    Box(
        modifier
            .heightIn(min = TAB_HEIGHT)
            // Never narrower than a touch target, so its ring is where its reported bounds say.
            .widthIn(min = MIN_TARGET)
            .onFocusChanged { focused = it.isFocused }
            .semantics { selected = current }
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .focusRing(focused, colors.focusRing)
            .drawBehind {
                if (!current) return@drawBehind
                // Inside the tab's foot, clear of the ring's gap.
                val bar = Tokens.sysFocusRingWidth.tvDp.toPx()
                val inset = TAB_PADDING_X.toPx()
                drawRoundRect(
                    colors.tabIndicator,
                    Offset(inset, size.height - bar),
                    Size(size.width - 2 * inset, bar),
                    CornerRadius(bar / 2),
                )
            }
            .padding(horizontal = TAB_PADDING_X, vertical = TAB_PADDING_Y),
        contentAlignment = Alignment.Center,
    ) {
        OctaveText(label, OctaveType.label, color = color)
    }
}

// The avatar is drawn at its own size inside a larger target, which reaches into the margin.
// shortcut: Select opens Settings, the account menu's one entry the TV can offer yet; the menu (profile-menu.md) comes
// with Who's watching?, which needs signing in.
@Composable
private fun AccountButton(avatar: Dp, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val target = max(avatar, Tokens.sysSizeTargetMin.tvDp)
    val label = stringResource(SharedR.string.nav_account)
    Box(
        modifier
            .width(avatar)
            .height(avatar)
            .requiredSize(target)
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = label }
            .clickable(interactionSource = null, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(avatar)
                .focusRing(focused, OctaveColors.focusRing, corner = avatar / 2)
                .background(OctaveColors.surfaceControl, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            OctaveText(SampleHomeData.ACCOUNT_INITIAL, OctaveType.cardTitle)
        }
    }
}
