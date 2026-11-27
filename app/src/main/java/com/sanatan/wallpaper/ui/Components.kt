package com.sanatan.wallpaper.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed as rowItemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import kotlinx.coroutines.delay
import coil.request.ImageRequest
import com.sanatan.wallpaper.data.model.Wallpaper

@Composable
fun shimmerBrush(): Brush {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "x"
    )
    return Brush.linearGradient(
        listOf(Pal.card, Pal.card2, Pal.card),
        start = Offset(x - 400f, 0f),
        end = Offset(x, 400f)
    )
}

/** Small monochrome icons drawn with Canvas. */
@Composable
fun Glyph(kind: String, modifier: Modifier = Modifier.size(22.dp), color: Color = Pal.text) {
    Canvas(modifier) {
        val s = size.width / 24f
        val sw = 2f * s
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        fun line(a: Offset, b: Offset) = drawLine(color, a, b, strokeWidth = sw, cap = StrokeCap.Round)
        when (kind) {
            "download" -> {
                line(p(12f, 4f), p(12f, 15f))
                line(p(7f, 10.5f), p(12f, 15.5f))
                line(p(17f, 10.5f), p(12f, 15.5f))
                line(p(5f, 20f), p(19f, 20f))
            }
            "wa" -> {
                drawCircle(color, radius = 9f * s, center = p(12f, 12f), style = Stroke(sw))
                line(p(4.5f, 20f), p(6.5f, 15.5f))
                line(p(4.5f, 20f), p(9f, 18.5f))
                for (x in listOf(8.5f, 12f, 15.5f)) drawCircle(color, radius = 1.2f * s, center = p(x, 12f))
            }
            "tg" -> {
                line(p(3f, 11f), p(21f, 3f))
                line(p(21f, 3f), p(16f, 21f))
                line(p(16f, 21f), p(11f, 14f))
                line(p(11f, 14f), p(3f, 11f))
                line(p(21f, 3f), p(11f, 14f))
            }
            "copy" -> {
                drawRoundRect(color, topLeft = p(9f, 9f), size = Size(11f * s, 11f * s), cornerRadius = CornerRadius(2.5f * s), style = Stroke(sw))
                drawRoundRect(color, topLeft = p(4f, 4f), size = Size(11f * s, 11f * s), cornerRadius = CornerRadius(2.5f * s), style = Stroke(sw))
            }
            "both" -> {
                drawRoundRect(color, topLeft = p(2.5f, 6f), size = Size(10f * s, 14f * s), cornerRadius = CornerRadius(2.5f * s), style = Stroke(sw))
                drawRoundRect(color, topLeft = p(11.5f, 4f), size = Size(10f * s, 14f * s), cornerRadius = CornerRadius(2.5f * s), style = Stroke(sw))
            }
            "shareUp" -> {
                line(p(12f, 3.6f), p(12f, 14.6f))
                line(p(8f, 7.6f), p(12f, 3.6f))
                line(p(16f, 7.6f), p(12f, 3.6f))
                line(p(8.2f, 10.2f), p(6.4f, 10.2f))
                line(p(6.4f, 10.2f), p(6.4f, 19.4f))
                line(p(6.4f, 19.4f), p(17.6f, 19.4f))
                line(p(17.6f, 19.4f), p(17.6f, 10.2f))
                line(p(17.6f, 10.2f), p(15.8f, 10.2f))
            }
            "dots" -> {
                for (x in listOf(5f, 12f, 19f)) drawCircle(color, radius = 2.1f * s, center = p(x, 12f))
            }
            "ig" -> {
                drawRoundRect(color, topLeft = p(3.5f, 3.5f), size = Size(17f * s, 17f * s), cornerRadius = CornerRadius(5.5f * s), style = Stroke(sw))
                drawCircle(color, radius = 4.2f * s, center = p(12f, 12f), style = Stroke(sw))
                drawCircle(color, radius = 1.1f * s, center = p(17f, 7f))
            }
            "sms" -> {
                drawRoundRect(color, topLeft = p(3f, 4f), size = Size(18f * s, 13f * s), cornerRadius = CornerRadius(4f * s), style = Stroke(sw))
                line(p(8f, 17f), p(6f, 21f))
                line(p(6f, 21f), p(12f, 17f))
            }
            "link" -> {
                rotate(-45f, pivot = p(12f, 12f)) {
                    drawRoundRect(color, topLeft = p(1.5f, 8.5f), size = Size(12f * s, 7f * s), cornerRadius = CornerRadius(3.5f * s), style = Stroke(sw))
                    drawRoundRect(color, topLeft = p(10.5f, 8.5f), size = Size(12f * s, 7f * s), cornerRadius = CornerRadius(3.5f * s), style = Stroke(sw))
                }
            }
            "arrow" -> {
                line(p(4f, 12f), p(19.5f, 12f))
                line(p(13.5f, 6f), p(19.5f, 12f))
                line(p(13.5f, 18f), p(19.5f, 12f))
            }
            "grid2", "grid3", "grid4" -> {
                val cols = when (kind) { "grid2" -> 2; "grid3" -> 3; else -> 4 }
                val rows = if (kind == "grid2") 2 else 3
                val pad = 3f
                val gap = if (cols == 2) 3f else 2f
                val cw = (24f - 2 * pad - gap * (cols - 1)) / cols
                val ch = (24f - 2 * pad - gap * (rows - 1)) / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        drawRoundRect(
                            color,
                            topLeft = p(pad + c * (cw + gap), pad + r * (ch + gap)),
                            size = Size(cw * s, ch * s),
                            cornerRadius = CornerRadius(1.5f * s)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Image with a fixed decode size + stable memory-cache key so scrolling never reloads or blinks.
 * placeholderKey lets a bigger view show the already-cached smaller bitmap while loading.
 */
@Composable
fun WallImage(model: Any, memKey: String, placeholderKey: String?, w: Int, h: Int, modifier: Modifier) {
    val ctx = LocalContext.current
    val req = remember(model, memKey) {
        ImageRequest.Builder(ctx)
            .data(model)
            .memoryCacheKey(memKey)
            .placeholderMemoryCacheKey(placeholderKey)
            .size(w, h)
            .crossfade(false)
            .build()
    }
    var loading by remember(req) { mutableStateOf(true) }
    var skeleton by remember(req) { mutableStateOf(false) }
    // short delay so already-cached images never flash a skeleton
    LaunchedEffect(loading) {
        if (loading) {
            delay(90)
            skeleton = true
        } else skeleton = false
    }
    Box(modifier) {
        AsyncImage(
            model = req,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onState = { st ->
                loading = (st is AsyncImagePainter.State.Loading && st.painter == null) ||
                    st is AsyncImagePainter.State.Empty
            }
        )
        if (skeleton) Box(Modifier.fillMaxSize().background(shimmerBrush()))
    }
}

@Composable
fun WallpaperCell(id: String, model: Any, liked: Boolean, cols: Int, onClick: () -> Unit, onLike: () -> Unit) {
    val compact = cols >= 4
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.58f)
            .clip(RoundedCornerShape(if (compact) 10.dp else if (cols == 3) 14.dp else 18.dp))
            .background(Pal.card)
            .clickable(onClick = onClick)
    ) {
        if (compact) WallImage(model, "s_$id", "s_$id", 270, 465, Modifier.fillMaxSize())
        else WallImage(model, "g_$id", "g_$id", 540, 930, Modifier.fillMaxSize())
        if (!compact) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0x66000000))
                    .clickable(onClick = onLike),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (liked) Pal.accent else Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
fun WallpaperGrid(
    items: List<Wallpaper>,
    vm: MainViewModel,
    liked: Set<String>,
    version: Int,
    cols: Int,
    state: LazyGridState = rememberLazyGridState(),
    top: androidx.compose.ui.unit.Dp = 6.dp,
    bottom: androidx.compose.ui.unit.Dp = 16.dp,
    header: (androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit)? = null,
    onOpen: (Int) -> Unit
) {
    val gap = when { cols >= 4 -> 6.dp; cols == 3 -> 9.dp; else -> 12.dp }
    val side = when { cols >= 4 -> 8.dp; cols == 3 -> 12.dp; else -> 14.dp }
    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        state = state,
        contentPadding = PaddingValues(start = side, end = side, top = top, bottom = bottom),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
        modifier = Modifier.fillMaxSize()
    ) {
        header?.invoke(this)
        itemsIndexed(items, key = { _, w -> w.id }) { i, w ->
            val model = remember(w.id, version) { vm.modelFor(w) }
            WallpaperCell(w.id, model, liked.contains(w.id), cols, { onOpen(i) }, { vm.toggleLike(w) })
        }
    }
}

@Composable
fun ShimmerGrid(cols: Int, top: androidx.compose.ui.unit.Dp = 6.dp) {
    val b = shimmerBrush()
    val gap = when { cols >= 4 -> 6.dp; cols == 3 -> 9.dp; else -> 12.dp }
    val side = when { cols >= 4 -> 8.dp; cols == 3 -> 12.dp; else -> 14.dp }
    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        contentPadding = PaddingValues(start = side, end = side, top = top, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
        userScrollEnabled = false,
        modifier = Modifier.fillMaxSize()
    ) {
        items(cols * 5) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.58f)
                    .clip(RoundedCornerShape(if (cols >= 4) 10.dp else if (cols == 3) 14.dp else 18.dp))
                    .background(b)
            )
        }
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, glyph: String? = null, onClick: () -> Unit) {
    Row(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Pal.btn)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (glyph != null) {
            Glyph(glyph, Modifier.size(20.dp), Pal.onBtn)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, color = Pal.onBtn, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .height(54.dp)
            .clip(shape)
            .border(1.dp, Pal.accentLine, shape)
            .background(Pal.accentSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text, color = Pal.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
    }
}

@Composable
fun InfoBanner(text: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Pal.accentSoft)
            .border(1.dp, Pal.accentLine, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(Pal.accent))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Pal.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                action,
                color = Pal.text,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.clickable(onClick = onAction).padding(start = 10.dp)
            )
        }
    }
}

@Composable
fun EmptyNote(title: String, message: String) {
    Column(
        Modifier.fillMaxSize().padding(40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Pal.accentSoft).border(1.dp, Pal.accentLine, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FavoriteBorder, null, tint = Pal.text, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(message, fontSize = 16.sp, lineHeight = 23.sp, color = Pal.muted, textAlign = TextAlign.Center)
    }
}

/** Soft golden illustration for the error page: Wi-Fi with a slash (offline) or a cloud with "!" (server). */
@Composable
fun ErrorIllustration(offline: Boolean, modifier: Modifier = Modifier) {
    val ink = Pal.text
    val gold = Pal.accent
    val soft = Pal.accentSoft
    val edge = Pal.accentLine
    val inkOn = InkDark
    Canvas(modifier.size(240.dp, 184.dp)) {
        val s = size.width / 240f
        fun o(x: Float, y: Float) = Offset(x * s, y * s)
        val c = o(120f, 92f)
        drawCircle(color = edge.copy(alpha = 0.55f), radius = 90f * s, center = c, style = Stroke(1.2f * s))
        drawCircle(color = soft, radius = 80f * s, center = c)
        drawCircle(color = edge, radius = 80f * s, center = c, style = Stroke(1.5f * s))
        val sparkles = listOf(
            Triple(26f, 44f, 3.5f), Triple(216f, 54f, 4.5f), Triple(204f, 150f, 3f),
            Triple(38f, 140f, 4.5f), Triple(150f, 8f, 3f)
        )
        for ((x, y, r) in sparkles) drawCircle(color = gold, radius = r * s, center = o(x, y))

        if (offline) {
            val wc = o(120f, 118f)
            val radii = listOf(20f, 42f, 64f)
            for ((i, r) in radii.withIndex()) {
                val rr = r * s
                drawArc(
                    color = ink.copy(alpha = 1f - 0.22f * i),
                    startAngle = 225f, sweepAngle = 90f, useCenter = false,
                    topLeft = Offset(wc.x - rr, wc.y - rr), size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width = 9f * s, cap = StrokeCap.Round)
                )
            }
            drawCircle(color = ink, radius = 7.5f * s, center = wc)
            // slash: soft halo first so it cuts the arcs cleanly, then a golden stroke with a dark core
            drawLine(color = soft, start = o(74f, 52f), end = o(166f, 144f), strokeWidth = 22f * s, cap = StrokeCap.Round)
            drawLine(color = gold, start = o(74f, 52f), end = o(166f, 144f), strokeWidth = 14f * s, cap = StrokeCap.Round)
            drawLine(color = inkOn, start = o(74f, 52f), end = o(166f, 144f), strokeWidth = 5f * s, cap = StrokeCap.Round)
        } else {
            val cloud = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(o(84f, 74f), Size(46f * s, 46f * s)))
                addOval(androidx.compose.ui.geometry.Rect(o(104f, 52f), Size(64f * s, 64f * s)))
                addOval(androidx.compose.ui.geometry.Rect(o(140f, 76f), Size(40f * s, 40f * s)))
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        androidx.compose.ui.geometry.Rect(o(104f, 88f), Size(56f * s, 32f * s)),
                        CornerRadius(14f * s)
                    )
                )
                addRect(androidx.compose.ui.geometry.Rect(o(106f, 96f), Size(52f * s, 24f * s)))
            }
            drawPath(cloud, ink)
            drawLine(color = gold, start = o(132f, 76f), end = o(132f, 98f), strokeWidth = 8f * s, cap = StrokeCap.Round)
            drawCircle(color = gold, radius = 5f * s, center = o(132f, 111f))
        }
    }
}

@Composable
fun ErrorState(
    offline: Boolean,
    saved: List<Wallpaper>,
    vm: MainViewModel,
    bottom: androidx.compose.ui.unit.Dp,
    onRetry: () -> Unit,
    onOpenSaved: (Int) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottom),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(44.dp))
        ErrorIllustration(offline)
        Spacer(Modifier.height(22.dp))
        Text(
            if (offline) "No internet connection" else "Something went wrong",
            fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
            color = Pal.text, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (offline) "Please check your connection and try again." else "We couldn't load wallpapers right now.\nPlease try again in a moment.",
            fontSize = 16.sp, lineHeight = 23.sp, color = Pal.muted,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier
                .clip(CircleShape)
                .background(Pal.accent)
                .clickable(onClick = onRetry)
                .padding(horizontal = 38.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Try Again", color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }

        Spacer(Modifier.height(36.dp))
        if (saved.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Your saved wallpapers", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
                    Text("Available offline", fontSize = 14.sp, color = Pal.muted)
                }
                Text(
                    "See all", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Pal.text,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Pal.accentSoft)
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            val shown = remember(saved) { saved.take(16) }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItemsIndexed(shown, key = { _, w -> w.id }) { i, w ->
                    val model = remember(w.id) { vm.modelFor(w) }
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        Modifier
                            .width(118.dp)
                            .aspectRatio(0.58f)
                            .clip(shape)
                            .border(1.dp, Pal.accentLine, shape)
                            .background(Pal.card)
                            .clickable { onOpenSaved(i) }
                    ) {
                        WallImage(model, "e_${w.id}", null, 270, 465, Modifier.fillMaxSize())
                    }
                }
            }
        } else {
            Text(
                "Tap the heart on any wallpaper and it will show up here, even without internet.",
                fontSize = 15.sp, lineHeight = 22.sp, color = Pal.muted, textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Pal.accentSoft)
                    .padding(16.dp)
            )
        }
    }
}
