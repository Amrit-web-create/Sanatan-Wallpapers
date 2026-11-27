package com.sanatan.wallpaper.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density

/** Warm, soft "haldi / saffron" palette. Yellow is used only as a gentle accent. */
class Palette(
    val bg: Color,
    val card: Color,
    val card2: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val pill: Color,
    val accent: Color,      // golden yellow
    val accentSoft: Color,  // very light yellow wash
    val accentLine: Color,  // light golden outline
    val btn: Color,         // primary button fill
    val onBtn: Color        // text / icon on primary button
)

/** Always-dark brown black, used on top of golden yellow surfaces. */
val InkDark = Color(0xFF1A1409)

/** Default: bright pure white surface, yellow only on buttons and highlights. */
val WhitePalette = Palette(
    bg = Color(0xFFFFFFFF),
    card = Color(0xFFF5F5F3),
    card2 = Color(0xFFE9E9E5),
    text = Color(0xFF1A1409),
    muted = Color(0xFF6F6B5E),
    line = Color(0xFFE7E7E2),
    pill = Color(0xFFFFFFFF),
    accent = Color(0xFFFCD22A),
    accentSoft = Color(0xFFFFF3C2),
    accentLine = Color(0xFFF2D56B),
    btn = Color(0xFF1A1409),
    onBtn = Color(0xFFFFF3C4)
)

/** Optional soft yellow background. */
val LightPalette = Palette(
    bg = Color(0xFFFFFDF4),
    card = Color(0xFFFAF4DE),
    card2 = Color(0xFFF1E7C2),
    text = Color(0xFF1A1409),
    muted = Color(0xFF7A6E52),
    line = Color(0xFFF0E6C4),
    pill = Color(0xFFFFFBEB),
    accent = Color(0xFFFCD22A),
    accentSoft = Color(0xFFFFF3C2),
    accentLine = Color(0xFFF2D56B),
    btn = Color(0xFF1A1409),
    onBtn = Color(0xFFFFF3C4)
)

val DarkPalette = Palette(
    bg = Color(0xFF110E07),
    card = Color(0xFF1E1910),
    card2 = Color(0xFF2E2615),
    text = Color(0xFFFFF6DD),
    muted = Color(0xFFB3A580),
    line = Color(0xFF2E2615),
    pill = Color(0xFF241E10),
    accent = Color(0xFFFCD22A),
    accentSoft = Color(0xFF332A10),
    accentLine = Color(0xFF6B5714),
    btn = Color(0xFFFCD22A),
    onBtn = Color(0xFF1A1409)
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

object Pal {
    val bg: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.bg
    val card: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.card
    val card2: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.card2
    val text: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.text
    val muted: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.muted
    val line: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.line
    val pill: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.pill
    val accent: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.accent
    val accentSoft: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.accentSoft
    val accentLine: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.accentLine
    val btn: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.btn
    val onBtn: Color
        @Composable @ReadOnlyComposable get() = LocalPalette.current.onBtn
}

/** Text is a little bigger everywhere (all sp values are scaled by this). */
private const val TEXT_BOOST = 1.1f

@Composable
fun SanatanTheme(dark: Boolean, yellow: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else if (yellow) LightPalette else WhitePalette
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.text, onPrimary = p.bg, background = p.bg, onBackground = p.text,
            surface = p.bg, onSurface = p.text, surfaceVariant = p.card, onSurfaceVariant = p.muted,
            surfaceTint = Color.Transparent
        )
    } else {
        lightColorScheme(
            primary = p.text, onPrimary = p.bg, background = p.bg, onBackground = p.text,
            surface = p.bg, onSurface = p.text, surfaceVariant = p.card, onSurfaceVariant = p.muted,
            surfaceTint = Color.Transparent
        )
    }
    val d = LocalDensity.current
    CompositionLocalProvider(
        LocalPalette provides p,
        LocalDensity provides Density(d.density, d.fontScale * TEXT_BOOST)
    ) {
        MaterialTheme(colorScheme = scheme) {
            // serif font for the whole app (explicit fontFamily on a Text still wins)
            ProvideTextStyle(TextStyle(fontFamily = FontFamily.Serif), content)
        }
    }
}
