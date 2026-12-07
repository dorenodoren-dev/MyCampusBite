package kz.campusbite.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** CampusBite design tokens — same names and values as the Figma paint styles. */
@Immutable
data class CbColors(
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val accentSoft: Color,
    val bg: Color,
    val surface: Color,
    val border: Color,
    val text: Color,
    val textSecondary: Color,
    val success: Color,
    val successSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val link: Color,
    val dark: Boolean,
)

val LightCb = CbColors(
    primary = Color(0xFF1F2A44), onPrimary = Color.White,
    accent = Color(0xFFF2A516), accentSoft = Color(0xFFFFF2D4),
    bg = Color(0xFFF4F5F8), surface = Color.White, border = Color(0xFFE6E8EE),
    text = Color(0xFF1C2740), textSecondary = Color(0xFF687083),
    success = Color(0xFF157A4A), successSoft = Color(0xFFE1F4EA),
    error = Color(0xFFCF3F36), errorSoft = Color(0xFFFDECEB),
    link = Color(0xFF2563C9), dark = false,
)

val DarkCb = CbColors(
    primary = Color(0xFF3A4C7A), onPrimary = Color.White,
    accent = Color(0xFFF2A516), accentSoft = Color(0xFF3A2E14),
    bg = Color(0xFF0F1420), surface = Color(0xFF1A2133), border = Color(0xFF2A3247),
    text = Color(0xFFECEFF5), textSecondary = Color(0xFF9AA3B5),
    success = Color(0xFF4CC38A), successSoft = Color(0xFF16322A),
    error = Color(0xFFFF6B61), errorSoft = Color(0xFF3A1D1C),
    link = Color(0xFF7AA7FF), dark = true,
)

val LocalCb = staticCompositionLocalOf { LightCb }

object CbType {
    val DisplayL = TextStyle(fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    val DisplayS = TextStyle(fontSize = 21.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold)
    val Title = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
    val Body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)
    val BodyS = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    val Caption = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
    val Button = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun CampusBiteTheme(dark: Boolean, content: @Composable () -> Unit) {
    val cb = if (dark) DarkCb else LightCb
    val scheme = if (dark) darkColorScheme(
        primary = cb.accent, onPrimary = Color(0xFF1C2740), background = cb.bg, surface = cb.surface,
        onBackground = cb.text, onSurface = cb.text, error = cb.error,
    ) else lightColorScheme(
        primary = cb.primary, onPrimary = Color.White, secondary = cb.accent, background = cb.bg,
        surface = cb.surface, onBackground = cb.text, onSurface = cb.text, error = cb.error,
    )
    CompositionLocalProvider(LocalCb provides cb) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}
