package com.sanatan.wallpaper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanatan.wallpaper.data.model.Wallpaper
import kotlinx.coroutines.launch

/**
 * Pin page (Pinterest style): big rounded wallpaper, a clean action row, then a 2-column
 * grid of more wallpapers that simply keeps scrolling. Tapping one opens it as the pin.
 */
@Composable
fun DetailScreen(vm: MainViewModel, args: DetailArgs, onClose: () -> Unit) {
    val liked by vm.liked.collectAsStateWithLifecycle()
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val savedMode = args.saved
    val cols by vm.gridCols.collectAsStateWithLifecycle()
    val list = args.list
    val n = list.size
    if (n == 0) { onClose(); return }

    var cur by remember { mutableIntStateOf(args.index.coerceIn(0, n - 1)) }
    val history = remember { mutableStateListOf<Int>() }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    var fullIndex by remember { mutableStateOf<Int?>(null) }
    var moreOpen by remember { mutableStateOf(false) }
    var moreW by remember { mutableStateOf<Wallpaper?>(null) }
    var shareOpen by remember { mutableStateOf(false) }

    fun goTo(i: Int) {
        if (i == cur) return
        history.add(cur)
        cur = i
        scope.launch { gridState.scrollToItem(0) }
    }

    BackHandler {
        if (history.isNotEmpty()) {
            cur = history.removeAt(history.lastIndex)
            scope.launch { gridState.scrollToItem(0) }
        } else onClose()
    }
    LaunchedEffect(cur) { list.getOrNull(cur)?.let { vm.onOpened(it) } }

    val more = remember(list, cur) { (1 until n).map { (cur + it) % n } }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val w = list[cur]

    BoxWithConstraints(Modifier.fillMaxSize().background(Pal.bg).pointerInput(Unit) { detectTapGestures { } }) {
        // image + action row fill the screen; only a hint of "More to explore" peeks below
        val topGap = if (savedMode) 52.dp else 6.dp
        val cardH = (maxHeight - statusTop - navBottom - topGap - 64.dp - 46.dp).coerceAtLeast(320.dp)

        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            state = gridState,
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = statusTop + topGap, bottom = navBottom + 24.dp),
            horizontalArrangement = Arrangement.spacedBy(if (cols >= 4) 6.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (cols >= 4) 6.dp else 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "pin_${w.id}", span = { GridItemSpan(maxLineSpan) }) {
                val model = remember(w.id, ver) { vm.modelFor(w) }
                MainPin(
                    modifier = Modifier.padding(horizontal = if (savedMode) 28.dp else 0.dp),
                    vm = vm, w = w, model = model, liked = liked.contains(w.id), cardH = cardH,
                    savedMode = savedMode,
                    onFull = { fullIndex = cur }, onShare = { shareOpen = true }, onMore = { moreW = null; moreOpen = true }
                )
            }
            item(key = "more_title", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (savedMode) "More in saved" else "More to explore", fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif,
                    color = Pal.text, modifier = Modifier.padding(start = 6.dp, top = 10.dp, bottom = 4.dp)
                )
            }
            items(more, key = { list[it].id }) { idx ->
                val x = list[idx]
                val model = remember(x.id, ver) { vm.modelFor(x) }
                WallpaperCell(x.id, model, liked.contains(x.id), cols, { goTo(idx) }, { vm.toggleLike(x) })
            }
        }

        // keeps the status bar readable while content scrolls underneath
        Box(
            Modifier.fillMaxWidth().height(statusTop + 6.dp).align(Alignment.TopStart)
                .background(Brush.verticalGradient(listOf(Pal.bg, Color.Transparent)))
        )
        Box(
            Modifier.statusBarsPadding().padding(start = if (savedMode) 6.dp else 18.dp, top = if (savedMode) 6.dp else 16.dp).size(42.dp)
                .clip(CircleShape).background(if (savedMode) Color.Transparent else Color(0x66000000)).clickable { onClose() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = if (savedMode) Pal.text else Color.White) }

        AnimatedVisibility(visible = fullIndex != null, enter = fadeIn(tween(180)), exit = fadeOut(tween(150))) {
            FullScreenViewer(
                vm, list, fullIndex ?: 0,
                onMore = if (savedMode) ({ x: Wallpaper -> moreW = x; moreOpen = true }) else null
            ) { idx ->
                fullIndex = null
                goTo(idx)
            }
        }
    }

    if (shareOpen) ShareSheet(vm, list, cur) { shareOpen = false }
    if (moreOpen) {
        val target = moreW ?: w
        MoreSheet(
            showShare = !savedMode,
            onDismiss = { moreOpen = false },
            onSet = { which -> moreOpen = false; vm.setAsWallpaper(target, which) },
            onShare = { moreOpen = false; shareOpen = true }
        )
    }
}

@Composable
private fun MainPin(
    modifier: Modifier = Modifier,
    vm: MainViewModel,
    w: Wallpaper,
    model: Any,
    liked: Boolean,
    cardH: Dp,
    savedMode: Boolean,
    onFull: () -> Unit,
    onShare: () -> Unit,
    onMore: () -> Unit
) {
    val pop = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(liked) {
        if (first) { first = false; return@LaunchedEffect }
        pop.snapTo(0.6f)
        pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 380f))
    }
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().height(cardH).clip(RoundedCornerShape(28.dp)).background(Pal.card).clickable(onClick = onFull)
        ) {
            WallImage(model, "d_${w.id}", "g_${w.id}", 720, 1280, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.TopEnd).padding(12.dp).size(44.dp).clip(CircleShape)
                    .background(Color(0x66000000)).clickable { vm.toggleLike(w) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Save",
                    tint = if (liked) Pal.accent else Color.White, modifier = Modifier.size(24.dp).scale(pop.value)
                )
            }
        }
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!savedMode) {
            // share: golden yellow
            ActionBtn(onShare, fill = Pal.accent, stroke = Pal.accent) { Glyph("shareUp", Modifier.size(23.dp), InkDark) }
            Spacer(Modifier.width(10.dp))
            }
            // three dots: light yellow wash
            ActionBtn(onMore, fill = Pal.accentSoft, stroke = Pal.accentLine) { Glyph("dots", Modifier.size(24.dp), Pal.text) }
            Spacer(Modifier.weight(1f))
            if (!savedMode) {
            // download: dark pill with a golden icon badge and a soft golden outline
            Row(
                Modifier.height(50.dp).clip(CircleShape).background(Pal.btn)
                    .border(1.2.dp, Pal.accentLine, CircleShape)
                    .clickable { vm.download(w) }.padding(start = 6.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(if (Pal.btn == InkDark) Pal.accent else InkDark), contentAlignment = Alignment.Center) {
                    Glyph("download", Modifier.size(19.dp), if (Pal.btn == InkDark) InkDark else Pal.accent)
                }
                Spacer(Modifier.width(10.dp))
                Text("Download", color = Pal.onBtn, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
            }
            }
        }
    }
}

@Composable
private fun ActionBtn(onClick: () -> Unit, fill: Color, stroke: Color, content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(fill).border(1.2.dp, stroke, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center, content = content
    )
}

/** Three-dot menu: opens from the bottom, icons + labels, nothing else. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreSheet(showShare: Boolean, onDismiss: () -> Unit, onSet: (Int) -> Unit, onShare: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Pal.bg,
        contentColor = Pal.text,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Pal.card2) }
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp).padding(bottom = 16.dp)) {
            SheetRow("Set as home screen", { Icon(Icons.Outlined.Home, null, tint = Pal.text, modifier = Modifier.size(24.dp)) }) { onSet(1) }
            SheetRow("Set as lock screen", { Icon(Icons.Outlined.Lock, null, tint = Pal.text, modifier = Modifier.size(24.dp)) }) { onSet(2) }
            SheetRow("Set as both", { Glyph("both", Modifier.size(24.dp), Pal.text) }) { onSet(3) }
            if (showShare) SheetRow("Share", { Glyph("shareUp", Modifier.size(23.dp), Pal.text) }, onShare)
        }
    }
}

@Composable
private fun SheetRow(label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(Pal.accentSoft), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(16.dp))
        Text(label, fontSize = 19.sp, fontWeight = FontWeight.Medium, color = Pal.text)
    }
}

@Composable
fun FullScreenViewer(vm: MainViewModel, list: List<Wallpaper>, start: Int, onMore: ((Wallpaper) -> Unit)? = null, onClose: (Int) -> Unit) {
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val st = rememberPagerState(initialPage = start.coerceIn(0, (list.size - 1).coerceAtLeast(0))) { list.size }
    BackHandler { onClose(st.currentPage) }
    Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) { detectTapGestures { } }) {
        HorizontalPager(state = st, modifier = Modifier.fillMaxSize(), key = { list[it].id }) { p ->
            val w = list[p]
            val model = remember(w.id, ver) { vm.modelFor(w) }
            WallImage(model, "b_${w.id}", "d_${w.id}", 1080, 1920, Modifier.fillMaxSize())
        }
        Box(
            Modifier.statusBarsPadding().padding(16.dp).size(44.dp).clip(CircleShape)
                .background(Color(0x66000000)).clickable { onClose(st.currentPage) },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
        if (onMore != null) {
            Box(
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp).size(44.dp).clip(CircleShape)
                    .background(Color(0x66000000)).clickable { onMore(list[st.currentPage]) },
                contentAlignment = Alignment.Center
            ) { Glyph("dots", Modifier.size(24.dp), Color.White) }
        }
    }
}
