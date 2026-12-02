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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR
import dev.octave.tv.sample.SampleHomeData
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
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

    fun focus(tab: Tab) {
        tabs.getValue(tab).requestFocus()
    }
}

// `onDown` answers whether focus may leave downwards.
@Composable
fun TopBar(state: TopBarState, current: Tab, onSelect: (Tab) -> Unit, onDown: () -> Boolean) {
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
                // Coming up lands on the current tab, not on whatever is nearest.
                onEnter = { state.focus(current) }
                onExit = {
                    if (requestedFocusDirection == FocusDirection.Down && !onDown()) cancelFocusChange()
                }
            }
            .focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceXs.tvDp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.wordmark),
            contentDescription = stringResource(R.string.app_name),
            colorFilter = ColorFilter.tint(OctaveColors.textPrimary),
        )
        Spacer(Modifier.width(Tokens.sysSpaceXl.tvDp))
        Tab.entries.forEach { tab ->
            TopBarTab(
                label = stringResource(tab.label),
                current = tab == current,
                height = height,
                modifier = Modifier.focusRequester(state.tabs.getValue(tab)),
                onClick = { onSelect(tab) },
            )
        }
        Spacer(Modifier.weight(1f))
        AccountButton(avatar)
    }
}

@Composable
private fun TopBarTab(label: String, current: Boolean, height: Int, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val colors = OctaveColors
    val color = when {
        focused -> colors.textOnFocus
        current -> colors.tabTextSelected
        else -> colors.tabTextRest
    }
    Box(
        modifier
            .heightIn(min = height.tvDp)
            .onFocusChanged { focused = it.isFocused }
            .semantics { selected = current }
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .drawBehind {
                if (focused) drawRect(colors.focusFill)
                if (!current || focused) return@drawBehind
                val bar = Tokens.sysFocusRingWidth.tvDp.toPx()
                drawRect(colors.tabIndicator, Offset(0f, size.height - bar), Size(size.width, bar))
            }
            .padding(horizontal = Tokens.sysSpaceM.tvDp, vertical = Tokens.sysSpaceXs.tvDp),
        contentAlignment = Alignment.Center,
    ) {
        OctaveText(label, OctaveType.label, color = color)
    }
}

// The avatar is drawn at its own size inside a larger target, which reaches into the margin.
// shortcut: Select does nothing until Settings exists.
@Composable
private fun AccountButton(avatar: Dp) {
    var focused by remember { mutableStateOf(false) }
    val target = max(avatar, Tokens.sysSizeTargetMin.tvDp)
    val label = stringResource(SharedR.string.nav_account)
    Box(
        Modifier
            .width(avatar)
            .height(avatar)
            .requiredSize(target)
            .onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = label }
            .clickable(interactionSource = null, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(avatar)
                .background(if (focused) OctaveColors.focusFill else OctaveColors.surfaceControl),
            contentAlignment = Alignment.Center,
        ) {
            OctaveText(
                SampleHomeData.ACCOUNT_INITIAL,
                OctaveType.label,
                color = if (focused) OctaveColors.textOnFocus else OctaveColors.textPrimary,
            )
        }
    }
}
