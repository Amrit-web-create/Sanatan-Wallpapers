package com.sanatan.wallpaper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanatan.wallpaper.data.model.Wallpaper
import com.sanatan.wallpaper.data.model.prettyCategory
import kotlinx.coroutines.launch

/** 2 per row / 4 per row switch */
@Composable
fun ViewToggle(cols: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp)).background(Pal.accentSoft).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (c in listOf(2, 4)) {
            val sel = cols == c
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (sel) Pal.btn else Color.Transparent)
                    .clickable { onChange(c) },
                contentAlignment = Alignment.Center
            ) {
                Glyph(if (c == 2) "grid2" else "grid4", Modifier.size(20.dp), if (sel) Pal.accent else Pal.muted)
            }
        }
    }
}

@Composable
private fun BigChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Pal.accent else Pal.accentSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 13.dp)
    ) {
        Text(text, color = if (selected) InkDark else Pal.text, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1)
    }
}

@Composable
fun HomeScreen(
    vm: MainViewModel,
    pad: PaddingValues,
    gridState: LazyGridState,
    onOpen: (List<Wallpaper>, Int) -> Unit,
    onGoLiked: () -> Unit
) {
    val feed by vm.feed.collectAsStateWithLifecycle()
    val load by vm.loadState.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val failed by vm.syncFailed.collectAsStateWithLifecycle()
    val liked by vm.liked.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val cols by vm.gridCols.collectAsStateWithLifecycle()
    val top = pad.calculateTopPadding() + 8.dp
    val bottom = pad.calculateBottomPadding()

    // nothing above the wallpapers: the grid starts right at the top
    Box(Modifier.fillMaxSize()) {
        when {
            !online -> ErrorState(true, saved, vm, bottom, { vm.refresh() }, { i -> onOpen(saved, i) }, onGoLiked)
            feed.isNotEmpty() -> WallpaperGrid(feed, vm, liked, ver, cols, gridState, top, bottom) { i -> onOpen(feed, i) }
            load is LoadState.Error -> ErrorState(false, saved, vm, bottom, { vm.refresh() }, { i -> onOpen(saved, i) }, onGoLiked)
            load is LoadState.Loading -> ShimmerGrid(cols, top)
            else -> EmptyNote("No wallpapers yet", "New wallpapers are on the way")
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = bottom - 14.dp)) {
            AnimatedVisibility(visible = online && failed && feed.isNotEmpty()) { InfoBanner("Couldn't reach server", "Retry") { vm.refresh() } }
        }
    }
}

@Composable
fun SearchScreen(vm: MainViewModel, pad: PaddingValues, onOpen: (List<Wallpaper>, Int) -> Unit) {
    val cats by vm.categories.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val searching by vm.searching.collectAsStateWithLifecycle()
    val feed by vm.feed.collectAsStateWithLifecycle()
    val liked by vm.liked.collectAsStateWithLifecycle()
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val cols by vm.gridCols.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    val bottom = pad.calculateBottomPadding()

    // category -> wallpaper count, in a stable order
    val catList = remember(cats) { cats.filter { !it.equals("Local", true) }.distinctBy { it.lowercase() } }
    val samples = remember(feed) { feed.groupBy { it.category.trim().lowercase() } }

    Column(Modifier.fillMaxSize().padding(top = pad.calculateTopPadding())) {
        Spacer(Modifier.height(10.dp))
        SearchBox(
            query = query,
            onFocus = { focused = it },
            onQuery = { vm.setQuery(it) },
            onSubmit = { vm.commitSearch(query); focus.clearFocus() }
        )
        Spacer(Modifier.height(6.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                query.isBlank() && focused && history.isNotEmpty() -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = bottom),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Recent searches", fontSize = 21.sp, fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif, color = Pal.text, modifier = Modifier.weight(1f)
                            )
                            Text(
                                "Clear all", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Pal.text,
                                modifier = Modifier.clip(CircleShape).background(Pal.accentSoft)
                                    .clickable { vm.clearHistory() }.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                    items(history, key = { "h_$it" }) { h ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .clickable { focus.clearFocus(); vm.setQuery(h); vm.commitSearch(h) }
                                .padding(start = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, null, tint = Pal.muted, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(14.dp))
                            Text(h, color = Pal.text, fontSize = 20.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(
                                Icons.Default.Close, "Remove", tint = Pal.muted,
                                modifier = Modifier.size(36.dp).clip(CircleShape).clickable { vm.removeHistory(h) }.padding(7.dp)
                            )
                        }
                    }
                }
                query.isBlank() -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(26.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(catList.chunked(2)) { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (c in pair) {
                                CategoryCard(
                                    name = prettyCategory(c),
                                    items = samples[c.lowercase()].orEmpty().take(4),
                                    vm = vm,
                                    modifier = Modifier.weight(1f)
                                ) { focus.clearFocus(); vm.setQuery(c); vm.commitSearch(c) }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                searching -> ShimmerGrid(cols, 4.dp)
                results.isEmpty() -> EmptyNote("No results", "Try another name, like Hanuman, Shiva or Krishna")
                else -> WallpaperGrid(
                    results, vm, liked, ver, cols,
                    top = 4.dp, bottom = bottom
                ) { i -> vm.commitSearch(query); onOpen(results, i) }
            }
        }
    }
}

@Composable
private fun SearchBox(query: String, onFocus: (Boolean) -> Unit, onQuery: (String) -> Unit, onSubmit: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(56.dp)
            .clip(shape)
            .background(Pal.bg)
            .border(1.5.dp, Pal.muted.copy(alpha = 0.55f), shape)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = Pal.text, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) Text("Search wallpapers", color = Pal.muted, fontSize = 18.sp, maxLines = 1)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = Pal.text, fontSize = 18.sp, fontFamily = FontFamily.Serif),
                cursorBrush = SolidColor(Pal.text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                modifier = Modifier.fillMaxWidth().onFocusChanged { onFocus(it.isFocused) }
            )
        }
        if (query.isNotEmpty()) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Pal.accent).clickable { onQuery("") },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Close, "Clear", tint = InkDark, modifier = Modifier.size(20.dp)) }
        }
    }
}

/** Category block: name + arrow on top, a strip of 4 preview wallpapers underneath. */
@Composable
private fun CategoryCard(name: String, items: List<Wallpaper>, vm: MainViewModel, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Explore", fontSize = 13.sp, color = Pal.muted, maxLines = 1)
                Text(name, fontSize = 21.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Pal.card2.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                Glyph("arrow", Modifier.size(20.dp), Pal.text)
            }
        }
        Row(
            Modifier.fillMaxWidth().height(128.dp).clip(shape).background(Pal.card),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            for (w in items) {
                val model = remember(w.id) { vm.modelFor(w) }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    WallImage(model, "c_${w.id}", null, 160, 400, Modifier.fillMaxSize())
                }
            }
            if (items.isEmpty()) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun LikedScreen(vm: MainViewModel, pad: PaddingValues, gridState: LazyGridState, onOpen: (List<Wallpaper>, Int) -> Unit) {
    val saved by vm.saved.collectAsStateWithLifecycle()
    val liked by vm.liked.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val cols by vm.gridCols.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(top = pad.calculateTopPadding())) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp)) {
            Text("Saved", fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
            Text("Available offline", fontSize = 15.sp, color = Pal.muted)
        }
        AnimatedVisibility(visible = !online) { InfoBanner("Offline mode - your liked wallpapers are ready") }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (saved.isEmpty()) {
                EmptyNote("Nothing saved yet", "Tap the heart on any wallpaper and it will be kept here for offline use")
            } else {
                WallpaperGrid(saved, vm, liked, ver, cols, gridState, 6.dp, pad.calculateBottomPadding()) { i -> onOpen(saved, i) }
            }
        }
    }
}
