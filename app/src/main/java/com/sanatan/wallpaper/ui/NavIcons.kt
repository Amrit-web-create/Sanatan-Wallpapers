package com.sanatan.wallpaper.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pinterest-style nav icons drawn by hand so idle and selected states differ exactly like Pinterest:
 *  home   : outline house with arched door  ->  solid house with a smile
 *  search : thin magnifier                  ->  bold magnifier
 *  saved  : outline heart                   ->  solid heart
 *  settings: outline gear                   ->  solid gear
 */
@Composable
fun NavIcon(
    kind: String,
    selected: Boolean,
    modifier: Modifier = Modifier.size(26.dp),
    ink: Color = Pal.text,
    hole: Color = Pal.pill
) {
    Canvas(modifier) {
        val s = size.width / 24f
        val sw = 2.1f * s
        val line = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            "home" -> {
                if (!selected) {
                    // Pinterest outline house: rounded peak and corners, door is a small closed arch on the floor line
                    val p = Path().apply {
                        moveTo(12f * s, 3.9f * s)
                        lineTo(19.1f * s, 10.1f * s)
                        quadraticBezierTo(20.2f * s, 11.1f * s, 20.2f * s, 12.6f * s)
                        lineTo(20.2f * s, 18f * s)
                        quadraticBezierTo(20.2f * s, 20.2f * s, 18f * s, 20.2f * s)
                        lineTo(14.5f * s, 20.2f * s)
                        lineTo(14.5f * s, 15.7f * s)
                        arcTo(Rect(9.5f * s, 13.2f * s, 14.5f * s, 18.2f * s), 0f, -180f, false)
                        lineTo(9.5f * s, 20.2f * s)
                        lineTo(6f * s, 20.2f * s)
                        quadraticBezierTo(3.8f * s, 20.2f * s, 3.8f * s, 18f * s)
                        lineTo(3.8f * s, 12.6f * s)
                        quadraticBezierTo(3.8f * s, 11.1f * s, 4.9f * s, 10.1f * s)
                        close()
                    }
                    drawPath(p, ink, style = line)
                } else {
                    val p = Path().apply {
                        moveTo(4.2f * s, 10.4f * s)
                        lineTo(12f * s, 3.9f * s)
                        lineTo(19.8f * s, 10.4f * s)
                        lineTo(19.8f * s, 20f * s)
                        lineTo(4.2f * s, 20f * s)
                        close()
                    }
                    drawPath(p, ink, style = Fill)
                    drawPath(p, ink, style = Stroke(width = 2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    val smile = Path().apply {
                        arcTo(Rect(9.2f * s, 12.9f * s, 14.8f * s, 18.5f * s), 0f, 180f, true)
                    }
                    drawPath(smile, hole, style = Stroke(width = 1.9f * s, cap = StrokeCap.Round))
                }
            }
            "search" -> {
                val w = if (selected) 3.4f * s else sw
                val st = Stroke(width = w, cap = StrokeCap.Round)
                drawCircle(ink, radius = 6.4f * s, center = Offset(10.4f * s, 10.4f * s), style = st)
                drawLine(ink, Offset(15.2f * s, 15.2f * s), Offset(20.4f * s, 20.4f * s), strokeWidth = w, cap = StrokeCap.Round)
            }
            "saved" -> {
                val heart = Path().apply {
                    moveTo(12f * s, 20.4f * s)
                    cubicTo(5f * s, 15.4f * s, 3f * s, 12f * s, 3f * s, 8.8f * s)
                    cubicTo(3f * s, 6f * s, 5.1f * s, 4f * s, 7.6f * s, 4f * s)
                    cubicTo(9.3f * s, 4f * s, 10.9f * s, 4.9f * s, 12f * s, 6.4f * s)
                    cubicTo(13.1f * s, 4.9f * s, 14.7f * s, 4f * s, 16.4f * s, 4f * s)
                    cubicTo(18.9f * s, 4f * s, 21f * s, 6f * s, 21f * s, 8.8f * s)
                    cubicTo(21f * s, 12f * s, 19f * s, 15.4f * s, 12f * s, 20.4f * s)
                    close()
                }
                if (selected) drawPath(heart, ink, style = Fill)
                drawPath(heart, ink, style = line)
            }
            "settings" -> {
                val c = Offset(12f * s, 12f * s)
                val ro = 9.6f * s
                val ri = 7.3f * s
                val gear = Path()
                for (i in 0 until 8) {
                    val a = Math.toRadians((i * 45).toDouble())
                    fun pt(off: Double, r: Float) = Offset(
                        c.x + r * cos(a + Math.toRadians(off)).toFloat(),
                        c.y + r * sin(a + Math.toRadians(off)).toFloat()
                    )
                    val p1 = pt(-13.0, ri); val p2 = pt(-8.0, ro); val p3 = pt(8.0, ro); val p4 = pt(13.0, ri)
                    if (i == 0) gear.moveTo(p1.x, p1.y) else gear.lineTo(p1.x, p1.y)
                    gear.lineTo(p2.x, p2.y); gear.lineTo(p3.x, p3.y); gear.lineTo(p4.x, p4.y)
                }
                gear.close()
                if (selected) {
                    drawPath(gear, ink, style = Fill)
                    drawPath(gear, ink, style = line)
                    drawCircle(hole, radius = 3.2f * s, center = c)
                } else {
                    drawPath(gear, ink, style = line)
                    drawCircle(ink, radius = 3.2f * s, center = c, style = line)
                }
            }
        }
    }
}
