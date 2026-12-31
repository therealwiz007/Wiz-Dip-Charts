package com.wizlabs.wizdipcharts.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.engine.ProductKind

/** "Tank Steel & Signal Orange" tokens (handoff section 10). */
class Pal(
    val bg: Color, val surface: Color, val surfaceHi: Color, val line: Color,
    val primary: Color, val onPrimary: Color,
    /** Orange that keeps 4.5:1 for small text on this theme's surface. */
    val primaryInk: Color,
    val steel: Color, val text: Color, val muted: Color,
    val good: Color, val warn: Color, val bad: Color,
    val petrol: Color, val diesel: Color, val custom: Color,
    val dark: Boolean,
) {
    fun product(kind: ProductKind): Color = when (kind) {
        ProductKind.PETROL -> petrol
        ProductKind.DIESEL -> diesel
        ProductKind.CUSTOM -> custom
    }
    fun product(name: String): Color = product(ProductKind.of(name))
}

val LightPal = Pal(
    bg = Color(0xFFF4F5F7), surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFE9ECF1), line = Color(0xFFD9DEE6),
    primary = Color(0xFFE86A00), onPrimary = Color(0xFF0F141B), primaryInk = Color(0xFFC25700),
    steel = Color(0xFF5B6B7F), text = Color(0xFF0F141B), muted = Color(0xFF566173),
    good = Color(0xFF15803D), warn = Color(0xFFB45309), bad = Color(0xFFC2410C),
    petrol = Color(0xFFE8780C), diesel = Color(0xFF1D4ED8), custom = Color(0xFF2563EB), dark = false,
)
val DarkPal = Pal(
    bg = Color(0xFF0E1116), surface = Color(0xFF171B22), surfaceHi = Color(0xFF212733), line = Color(0xFF2B3340),
    primary = Color(0xFFFF8A00), onPrimary = Color(0xFF1A0D00), primaryInk = Color(0xFFFF8A00),
    steel = Color(0xFF8FA3B8), text = Color(0xFFEEF2F7), muted = Color(0xFF8E9AAD),
    good = Color(0xFF34D399), warn = Color(0xFFFBBF24), bad = Color(0xFFF87171),
    petrol = Color(0xFFFFA94D), diesel = Color(0xFF60A5FA), custom = Color(0xFF60A5FA), dark = true,
)

val LocalPal = staticCompositionLocalOf { LightPal }

/** Barlow (OFL): one family, two weights. Body text stays on the system sans for Devanagari. */
val Barlow = FontFamily(Font(R.font.barlow_semibold, FontWeight.SemiBold), Font(R.font.barlow_bold, FontWeight.Bold))
const val TNUM = "tnum"

/** textDirection = Content: in Urdu a line like "20 KL - 210×600" must not be reordered by the right-to-left layout. */
object DipType {
    val result = TextStyle(textDirection = TextDirection.Content, fontFamily = Barlow, fontWeight = FontWeight.Bold, fontSize = 56.sp, lineHeight = 60.sp, fontFeatureSettings = TNUM)
    val dipInput = TextStyle(textDirection = TextDirection.Content, fontFamily = Barlow, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, fontFeatureSettings = TNUM)
    val h1 = TextStyle(textDirection = TextDirection.Content, fontFamily = Barlow, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp)
    val h2 = TextStyle(textDirection = TextDirection.Content, fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp)
    val body = TextStyle(textDirection = TextDirection.Content, fontSize = 15.sp, lineHeight = 22.sp)
    val label = TextStyle(textDirection = TextDirection.Content, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
    val mono = TextStyle(textDirection = TextDirection.Content, fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFeatureSettings = TNUM)
}

/** 0 = follow system, 1 = light, 2 = dark. */
@Composable
fun isDipDark(themeMode: Int): Boolean = when (themeMode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }

@Composable
fun DipTheme(themeMode: Int, content: @Composable () -> Unit) {
    val p = if (isDipDark(themeMode)) DarkPal else LightPal
    val scheme = if (p.dark) {
        darkColorScheme(primary = p.primary, onPrimary = p.onPrimary, surface = p.surface, onSurface = p.text, background = p.bg,
            surfaceTint = Color.Transparent, surfaceContainer = p.surface, surfaceContainerHigh = p.surface, onSurfaceVariant = p.muted)
    } else {
        lightColorScheme(primary = p.primary, onPrimary = p.onPrimary, surface = p.surface, onSurface = p.text, background = p.bg,
            surfaceTint = Color.Transparent, surfaceContainer = p.surface, surfaceContainerHigh = p.surface, onSurfaceVariant = p.muted)
    }
    CompositionLocalProvider(LocalPal provides p) { MaterialTheme(colorScheme = scheme, typography = contentTypography, content = content) }
}

private val contentTypography = Typography().run {
    fun TextStyle.c() = copy(textDirection = TextDirection.Content)
    copy(bodyLarge = bodyLarge.c(), bodyMedium = bodyMedium.c(), bodySmall = bodySmall.c(), titleLarge = titleLarge.c(), titleMedium = titleMedium.c(), titleSmall = titleSmall.c(), labelLarge = labelLarge.c(), labelMedium = labelMedium.c(), labelSmall = labelSmall.c(), headlineSmall = headlineSmall.c())
}
