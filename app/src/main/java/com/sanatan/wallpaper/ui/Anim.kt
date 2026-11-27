package com.sanatan.wallpaper.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Living download icon: arrow keeps dropping into a tray, badge breathes, ring pulses. */
@Composable
fun DownloadingAnim(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "dl")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing)), label = "arrow")
    val ring by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "ring")
    val breathe by t.animateFloat(
        0.96f, 1.04f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe"
    )
    val ink = Pal.accent
    val onInk = InkDark
    val accent = Pal.accent
    Canvas(modifier.size(88.dp)) {
        val s = size.width / 88f
        val c = center
        drawCircle(accent.copy(alpha = (1f - ring) * 0.35f), radius = (34f + 10f * ring) * s, center = c, style = Stroke(3f * s))
        drawCircle(ink, radius = 32f * s * breathe, center = c)
        val a = (minOf(p, 1f - p) * 4f).coerceIn(0f, 1f)
        val dy = (-9f + 18f * p) * s
        val col = onInk.copy(alpha = a)
        val sw = 4f * s
        drawLine(col, Offset(c.x, c.y + dy - 9f * s), Offset(c.x, c.y + dy + 7f * s), sw, StrokeCap.Round)
        drawLine(col, Offset(c.x - 8f * s, c.y + dy - 1f * s), Offset(c.x, c.y + dy + 8f * s), sw, StrokeCap.Round)
        drawLine(col, Offset(c.x + 8f * s, c.y + dy - 1f * s), Offset(c.x, c.y + dy + 8f * s), sw, StrokeCap.Round)
        drawLine(onInk, Offset(c.x - 11f * s, c.y + 17f * s), Offset(c.x + 11f * s, c.y + 17f * s), sw, StrokeCap.Round)
    }
}

/** Success badge: pops in with a spring, a ring bursts out, then the tick draws itself. */
@Composable
fun DoneBadge(modifier: Modifier = Modifier) {
    val scale = remember { Animatable(0.3f) }
    val draw = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f)) }
        launch { burst.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        delay(140)
        draw.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
    }
    val ink = Pal.accent
    val onInk = InkDark
    val accent = Pal.accent
    Canvas(modifier.size(88.dp)) {
        val s = size.width / 88f
        val c = center
        drawCircle(
            accent.copy(alpha = (1f - burst.value) * 0.5f),
            radius = (32f + 16f * burst.value) * s, center = c, style = Stroke(3f * s)
        )
        drawCircle(ink, radius = 32f * s * scale.value, center = c)
        val full = Path().apply {
            moveTo(c.x - 12f * s, c.y + 1f * s)
            lineTo(c.x - 4f * s, c.y + 9f * s)
            lineTo(c.x + 12f * s, c.y - 8f * s)
        }
        val seg = Path()
        val pm = PathMeasure()
        pm.setPath(full, false)
        pm.getSegment(0f, pm.length * draw.value, seg, true)
        drawPath(seg, onInk, style = Stroke(5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
