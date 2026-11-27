package com.sanatan.wallpaper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanatan.wallpaper.data.model.Wallpaper

data class DetailArgs(val list: List<Wallpaper>, val index: Int, val saved: Boolean = false)

@Composable
fun SanatanApp(vm: MainViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(TAB_HOME) }
    var detail by remember { mutableStateOf<DetailArgs?>(null) }
    var lastDetail by remember { mutableStateOf<DetailArgs?>(null) }
    var page by remember { mutableStateOf<String?>(null) }
    var lastPage by remember { mutableStateOf("about") }
    var navVisible by remember { mutableStateOf(true) }
    val homeGrid = rememberLazyGridState()
    val likedGrid = rememberLazyGridState()
    val focus = LocalFocusManager.current

    val tabNow by rememberUpdatedState(tab)
    // scrolling down hides the pill, scrolling back up brings it back
    // accumulates real scroll distance so tiny jitters never make the pill flicker
    val scrollWatcher = remember {
        object : NestedScrollConnection {
            var acc = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                if (acc * dy < 0f) acc = 0f      // direction changed: start counting again
                acc += dy
                if (acc < -48f) { if (navVisible) navVisible = false; acc = -48f }
                else if (acc > 28f) { if (!navVisible) navVisible = true; acc = 28f }
                return Offset.Zero
            }
        }
    }
    val online by vm.online.collectAsStateWithLifecycle()
    val imeOpen = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
    LaunchedEffect(tab) { navVisible = true }
    LaunchedEffect(online) { if (online) navVisible = true }

    fun goTab(t: Int) {
        if (tab == TAB_SEARCH && t != TAB_SEARCH) {
            vm.setQuery("")
            focus.clearFocus()
        }
        tab = t
    }

    val onOpen: (List<Wallpaper>, Int) -> Unit = { list, i ->
        focus.clearFocus()
        val a = DetailArgs(list, i, tabNow == TAB_LIKED || list === vm.saved.value)
        lastDetail = a
        detail = a
    }

    BackHandler(enabled = tab != TAB_HOME) { goTab(TAB_HOME) }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pad = PaddingValues(top = statusTop, bottom = navBottom + 96.dp)

    Box(Modifier.fillMaxSize().background(Pal.bg)) {
        val swipeThreshold = with(androidx.compose.ui.platform.LocalDensity.current) { 72.dp.toPx() }
        Box(
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollWatcher)
                // swipe left / right to change tab (only while online)
                .pointerInput(online, tab) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragCancel = { total = 0f },
                        onDragEnd = {
                            if (online) {
                                if (total < -swipeThreshold && tab < TAB_SETTINGS) goTab(tab + 1)
                                else if (total > swipeThreshold && tab > TAB_HOME) goTab(tab - 1)
                            }
                            total = 0f
                        },
                        onHorizontalDrag = { _, dx -> total += dx }
                    )
                }
        ) {
            androidx.compose.animation.Crossfade(targetState = tab, animationSpec = tween(150), label = "tabs") { t ->
                when (t) {
                    TAB_HOME -> HomeScreen(vm, pad, homeGrid, onOpen) { goTab(TAB_LIKED) }
                    TAB_SEARCH -> SearchScreen(vm, pad, onOpen)
                    TAB_LIKED -> LikedScreen(vm, pad, likedGrid, onOpen)
                    else -> SettingsTab(vm, pad) { lastPage = it; page = it }
                }
            }

            // hidden while offline, while the keyboard is open and while scrolling down
            AnimatedVisibility(
                visible = online && navVisible && !imeOpen,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240)),
                exit = slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180))
            ) {
                FloatingNav(tab = tab, onTab = { goTab(it) })
            }
        }

        AnimatedVisibility(
            visible = detail != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 8 },
            exit = fadeOut(tween(160))
        ) {
            lastDetail?.let { d -> DetailScreen(vm, d) { detail = null } }
        }

        AnimatedVisibility(
            visible = page != null,
            enter = slideInHorizontally(tween(260)) { it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(220)) { it } + fadeOut(tween(160))
        ) {
            SettingsPageOverlay(page ?: lastPage) { page = null }
        }

        SmartSheetHost(vm)
    }
}

// ---------- smart bottom sheet popups ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartSheetHost(vm: MainViewModel) {
    val sheet by vm.sheet.collectAsStateWithLifecycle()
    val s = sheet ?: return
    ModalBottomSheet(
        onDismissRequest = { vm.dismissSheet() },
        containerColor = Pal.bg,
        contentColor = Pal.text,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Pal.card2) }
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (s) {
                is SheetUi.Working -> {
                    DownloadingAnim()
                    SheetText(s.title, s.message)
                }
                is SheetUi.Success -> {
                    DoneBadge()
                    SheetText("Download complete", s.name + (if (s.name.endsWith("wallpapers")) " are" else " is") + " saved to your gallery")
                    SheetButton("Done") { vm.dismissSheet() }
                }
                is SheetUi.WallpaperSet -> {
                    DoneBadge()
                    SheetText("Wallpaper applied", "Set on your " + s.where)
                    SheetButton("Done") { vm.dismissSheet() }
                }
                is SheetUi.Failure -> {
                    SheetBadge(Icons.Default.Warning)
                    SheetText("Couldn't complete", s.message)
                    SheetButton("Okay") { vm.dismissSheet() }
                }
                is SheetUi.Offline -> {
                    SheetBadge(Icons.Default.Warning)
                    SheetText("You're offline", "Connect to the internet to use this wallpaper. Liked and local wallpapers work anytime.")
                    SheetButton("Got it") { vm.dismissSheet() }
                }
            }
        }
    }
}

@Composable
private fun SheetBadge(icon: ImageVector) {
    Box(Modifier.size(64.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Pal.accent), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = InkDark, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun SheetText(title: String, message: String) {
    Spacer(Modifier.height(16.dp))
    Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, color = Pal.text, textAlign = TextAlign.Center)
    Spacer(Modifier.height(6.dp))
    Text(message, fontSize = 16.sp, color = Pal.muted, textAlign = TextAlign.Center, lineHeight = 20.sp)
}

@Composable
private fun SheetButton(text: String, onClick: () -> Unit) {
    Spacer(Modifier.height(22.dp))
    PrimaryButton(text, Modifier.fillMaxWidth(), onClick = onClick)
}
