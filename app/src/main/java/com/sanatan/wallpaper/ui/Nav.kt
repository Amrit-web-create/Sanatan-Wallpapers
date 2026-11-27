package com.sanatan.wallpaper.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

const val TAB_HOME = 0
const val TAB_SEARCH = 1
const val TAB_LIKED = 2
const val TAB_SETTINGS = 3

private val PillShape = RoundedCornerShape(22.dp)

/** Floating pill with 4 tabs. Search is a normal tab now (the search box lives on the Search screen). */
@Composable
fun FloatingNav(tab: Int, onTab: (Int) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .shadow(14.dp, PillShape, ambientColor = Color(0x22B8860B), spotColor = Color(0x44B8860B))
                .clip(PillShape)
                .background(Pal.pill)
                .border(1.dp, Pal.accentLine, PillShape)
        ) {
            NavRow(tab, onTab)
        }
    }
}

@Composable
private fun NavRow(tab: Int, onTab: (Int) -> Unit) {
    Row(
        Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        NavItem("Home", "home", tab == TAB_HOME) { onTab(TAB_HOME) }
        NavItem("Search", "search", tab == TAB_SEARCH) { onTab(TAB_SEARCH) }
        NavItem("Saved", "saved", tab == TAB_LIKED) { onTab(TAB_LIKED) }
        NavItem("Settings", "settings", tab == TAB_SETTINGS) { onTab(TAB_SETTINGS) }
    }
}

/** Icon only. Selected = soft golden pill behind a dark icon. Tap = pulse ring + small bounce. */
@Composable
private fun NavItem(label: String, kind: String, selected: Boolean, onClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    val pulse = remember { Animatable(1f) }
    val bounce = remember { Animatable(1f) }
    val ripple = Pal.text
    val wash = Pal.accentSoft
    val ink = Pal.text
    val tabShape = RoundedCornerShape(18.dp)
    val onClickState = androidx.compose.runtime.rememberUpdatedState(onClick)
    Box(
        Modifier
            .size(width = 56.dp, height = 46.dp)
            .clip(tabShape)
            .border(if (selected) 1.5.dp else 0.dp, if (selected) Pal.accent else Color.Transparent, tabShape)
            .drawBehind {
                val v = pulse.value
                if (v < 1f) drawCircle(ripple.copy(alpha = 0.14f * (1f - v)), radius = size.height / 2f * (0.6f + 1.0f * v))
            }
            // reacts on touch-down so even very fast repeated taps are never missed
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    onClickState.value()
                    scope.launch { pulse.snapTo(0f); pulse.animateTo(1f, tween(420)) }
                    scope.launch { bounce.snapTo(0.8f); bounce.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f)) }
                })
            },
        contentAlignment = Alignment.Center
    ) {
        NavIcon(
            kind, selected,
            Modifier.size(26.dp).graphicsLayer { scaleX = bounce.value; scaleY = bounce.value },
            ink = ink,
            hole = Pal.pill
        )
    }
}
