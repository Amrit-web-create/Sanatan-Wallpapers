package com.sanatan.wallpaper.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanatan.wallpaper.data.model.Wallpaper
import com.sanatan.wallpaper.util.ShareUtil

private class Brand(
    val id: String,
    val label: String,
    val pkgs: List<String>,
    val color: Color,
    val brush: Brush?,
    val glyph: String
)

private val igBrush = Brush.linearGradient(
    listOf(Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF), Color(0xFF4F5BD5))
)

private val brands = listOf(
    Brand("wa", "WhatsApp", listOf("com.whatsapp", "com.whatsapp.w4b"), Color(0xFF25D366), null, "wa"),
    Brand("ig", "Instagram", listOf("com.instagram.android"), Color(0xFFD62976), igBrush, "ig"),
    Brand("fb", "Facebook", listOf("com.facebook.katana", "com.facebook.lite"), Color(0xFF1877F2), null, "fb"),
    Brand("tg", "Telegram", listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram"), Color(0xFF27A7E7), null, "tg"),
    Brand("sms", "Message", listOf("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms"), Color(0xFF1A73E8), null, "sms")
)

@Composable
private fun rememberAppIcon(pkgs: List<String>): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(pkgs) {
        pkgs.firstNotNullOfOrNull { pkg ->
            runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(160, 160).asImageBitmap() }.getOrNull()
        }
    }
}

@Composable
private fun TileFrame(label: String, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center, content = content)
        Spacer(Modifier.height(7.dp))
        Text(label, fontSize = 13.sp, color = Pal.text, maxLines = 1, textAlign = TextAlign.Center)
    }
}

/** Real installed app icon when available, otherwise a drawn brand tile. */
@Composable
private fun BrandTile(b: Brand, onClick: () -> Unit) {
    val icon = rememberAppIcon(b.pkgs)
    TileFrame(b.label, onClick) {
        if (icon != null) {
            Image(icon, b.label, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            Box(
                Modifier.fillMaxSize().then(
                    if (b.brush != null) Modifier.background(b.brush) else Modifier.background(b.color)
                ),
                contentAlignment = Alignment.Center
            ) {
                if (b.glyph == "fb") Text("f", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                else Glyph(b.glyph, Modifier.size(28.dp), Color.White)
            }
        }
    }
}

@Composable
private fun ActionTile(label: String, glyph: String, onClick: () -> Unit) {
    TileFrame(label, onClick) {
        Box(Modifier.fillMaxSize().background(Pal.card), contentAlignment = Alignment.Center) {
            Glyph(glyph, Modifier.size(26.dp), Pal.text)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(vm: MainViewModel, list: List<Wallpaper>, start: Int, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val ver by vm.savedVersion.collectAsStateWithLifecycle()
    val first = start.coerceIn(0, (list.size - 1).coerceAtLeast(0))
    val chosen = remember { mutableStateListOf(first) }
    val rowState = rememberLazyListState(initialFirstVisibleItemIndex = first)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun send(id: String) {
        val ws = chosen.sorted().mapNotNull { list.getOrNull(it) }
        if (ws.isEmpty()) return
        val link = ShareUtil.shareLinkFor(ws)
        when (id) {
            "copy" -> ShareUtil.copyText(ctx, link)
            "more" -> ShareUtil.chooser(ctx, link)
            "sms" -> ShareUtil.shareSms(ctx, link)
            "dl" -> vm.downloadMany(ws)
            else -> ShareUtil.shareText(ctx, link, brands.first { it.id == id }.pkgs)
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Pal.bg,
        contentColor = Pal.text,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Pal.card2) }
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 18.dp)) {
            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(list, key = { _, w -> w.id }) { i, w ->
                    val model = remember(w.id, ver) { vm.modelFor(w) }
                    val picked = chosen.contains(i)
                    val shape = RoundedCornerShape(20.dp)
                    Box(
                        Modifier
                            .width(138.dp)
                            .height(245.dp)
                            .clip(shape)
                            .then(if (picked) Modifier.border(2.dp, Pal.accent, shape) else Modifier)
                            .clickable { if (picked) { if (chosen.size > 1) chosen.remove(i) } else chosen.add(i) }
                    ) {
                        WallImage(model, "g_${w.id}", "g_${w.id}", 540, 930, Modifier.fillMaxSize())
                        if (picked) {
                            Box(
                                Modifier.align(Alignment.BottomEnd).padding(8.dp).size(26.dp)
                                    .clip(RoundedCornerShape(8.dp)).background(Pal.accent),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.Check, null, tint = InkDark, modifier = Modifier.size(16.dp)) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Share download link", fontSize = 21.sp, fontWeight = FontWeight.SemiBold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, color = Pal.text,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                if (chosen.size > 1) "${chosen.size} selected" else "Tap more wallpapers to select several",
                fontSize = 15.sp, color = Pal.muted, modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                for (id in listOf("wa", "ig", "fb", "tg")) {
                    val b = brands.first { it.id == id }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { BrandTile(b) { send(id) } }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    BrandTile(brands.first { it.id == "sms" }) { send("sms") }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { ActionTile("Copy link", "link") { send("copy") } }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { ActionTile("Download", "download") { send("dl") } }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { ActionTile("More", "dots") { send("more") } }
            }
        }
    }
}
