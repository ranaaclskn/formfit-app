package com.ranaaclskn.formfit.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ranaaclskn.formfit.resources.Res
import com.ranaaclskn.formfit.resources.barlow_bold
import com.ranaaclskn.formfit.resources.barlow_medium
import com.ranaaclskn.formfit.resources.barlow_regular
import com.ranaaclskn.formfit.resources.barlow_semibold
import com.ranaaclskn.formfit.resources.barlowcondensed_bold
import com.ranaaclskn.formfit.resources.barlowcondensed_extrabold
import com.ranaaclskn.formfit.resources.barlowcondensed_semibold
import org.jetbrains.compose.resources.Font

/** Uygulamanın renk paleti. Renk sadece vurgu ve doğru/yanlış tekrarı ayırmak için kullanılır. */
data class FfPalette(
    val name: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val card: Color,
    val border: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val good: Color,
    val bad: Color,
    val warn: Color,
)

object FfPalettes {
    /** İlk sürümdeki siyah tema. */
    val Dark = FfPalette(
        "Koyu", true,
        background = Color(0xFF080808), surface = Color(0xFF131313), surfaceHigh = Color(0xFF1C1C1C),
        card = Color(0xFF181818), border = Color(0xFF2A2A2A),
        text = Color(0xFFF5F5F5), textSecondary = Color(0xFFB0B0B0), textMuted = Color(0xFF7A7A7A),
        accent = Color(0xFFFFFFFF), onAccent = Color(0xFF080808),
        good = Color(0xFF7DDC9A), bad = Color(0xFFFF7A7A), warn = Color(0xFFE6C36A),
    )

    /** Saf beyaz zemin, siyah butonlar. */
    val White = FfPalette(
        "Saf beyaz", false,
        background = Color(0xFFFFFFFF), surface = Color(0xFFF5F5F5), surfaceHigh = Color(0xFFEDEDED),
        card = Color(0xFFF6F6F6), border = Color(0xFFE3E3E3),
        text = Color(0xFF111111), textSecondary = Color(0xFF505050), textMuted = Color(0xFF8A8A8A),
        accent = Color(0xFF111111), onAccent = Color(0xFFFFFFFF),
        good = Color(0xFF23934F), bad = Color(0xFFD93F3F), warn = Color(0xFFB7860F),
    )

    /** Beyaz zemin, ikondaki turuncu vurgu. */
    val WhitePeach = FfPalette(
        "Beyaz + şeftali", false,
        background = Color(0xFFFFFFFF), surface = Color(0xFFFFF4EC), surfaceHigh = Color(0xFFFCE7D9),
        card = Color(0xFFFFF6F0), border = Color(0xFFF3E1D4),
        text = Color(0xFF2B1A21), textSecondary = Color(0xFF5E4A50), textMuted = Color(0xFF9A8789),
        accent = Color(0xFFE8783A), onAccent = Color(0xFFFFFFFF),
        good = Color(0xFF23934F), bad = Color(0xFFD93F3F), warn = Color(0xFFB7860F),
    )

    /** İkonun arka planı gibi yumuşak şeftali zemin, mürdüm yazılar. */
    val Peach = FfPalette(
        "Şeftali", false,
        background = Color(0xFFFCEEE4), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFF7DFCF),
        card = Color(0xFFFFFFFF), border = Color(0xFFEFD5C4),
        text = Color(0xFF3B1F2B), textSecondary = Color(0xFF6A4C56), textMuted = Color(0xFFA0858A),
        accent = Color(0xFFE8783A), onAccent = Color(0xFFFFFFFF),
        good = Color(0xFF23934F), bad = Color(0xFFD93F3F), warn = Color(0xFFB7860F),
    )

    /** Krem zemin, ikondaki telefon çerçevesinin mürdüm rengi. */
    val CreamPlum = FfPalette(
        "Krem + mürdüm", false,
        background = Color(0xFFF7F2EC), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFEDE4DA),
        card = Color(0xFFFFFFFF), border = Color(0xFFE6DCD1),
        text = Color(0xFF3B1F2B), textSecondary = Color(0xFF63505A), textMuted = Color(0xFF9C8C90),
        accent = Color(0xFF3B1F2B), onAccent = Color(0xFFFFF6EE),
        good = Color(0xFF23934F), bad = Color(0xFFD93F3F), warn = Color(0xFFB7860F),
    )

    val all = listOf(Dark, White, WhitePeach, Peach, CreamPlum)
}

/** Ekranların kullandığı renkler; [palette] seçili temayı belirler. */
object FfColors {
    var palette: FfPalette = FfPalettes.WhitePeach
    val Background get() = palette.background
    val Surface get() = palette.surface
    val SurfaceHigh get() = palette.surfaceHigh
    val Card get() = palette.card
    val Border get() = palette.border
    val Text get() = palette.text
    val TextSecondary get() = palette.textSecondary
    val TextMuted get() = palette.textMuted
    val Accent get() = palette.accent
    val OnAccent get() = palette.onAccent
    /** Doğru tekrar. */
    val Good get() = palette.good
    /** Yanlış tekrar. */
    val Bad get() = palette.bad
    val Warn get() = palette.warn
}

/** Başlıklar için dar, güçlü yazı tipi. */
@Composable
fun displayFont() = FontFamily(
    Font(Res.font.barlowcondensed_semibold, FontWeight.SemiBold),
    Font(Res.font.barlowcondensed_bold, FontWeight.Bold),
    Font(Res.font.barlowcondensed_extrabold, FontWeight.ExtraBold),
)

/** Metinler için okunaklı yazı tipi. */
@Composable
fun bodyFont() = FontFamily(
    Font(Res.font.barlow_regular, FontWeight.Normal),
    Font(Res.font.barlow_medium, FontWeight.Medium),
    Font(Res.font.barlow_semibold, FontWeight.SemiBold),
    Font(Res.font.barlow_bold, FontWeight.Bold),
)

private fun colors() = (if (FfColors.palette.isDark) darkColorScheme(
    primary = FfColors.Accent,
) else lightColorScheme(
    primary = FfColors.Accent,
)).copy(
    primary = FfColors.Accent,
    onPrimary = FfColors.OnAccent,
    secondary = FfColors.TextSecondary,
    background = FfColors.Background,
    onBackground = FfColors.Text,
    surface = FfColors.Surface,
    onSurface = FfColors.Text,
    surfaceVariant = FfColors.SurfaceHigh,
    onSurfaceVariant = FfColors.TextSecondary,
    surfaceContainer = FfColors.Surface,
    surfaceContainerHigh = FfColors.SurfaceHigh,
    surfaceContainerHighest = FfColors.SurfaceHigh,
    outline = FfColors.Border,
    outlineVariant = FfColors.Border,
    secondaryContainer = FfColors.SurfaceHigh,
    onSecondaryContainer = FfColors.Text,
    error = FfColors.Bad,
)

@Composable
fun FormFitTheme(content: @Composable () -> Unit) {
    val display = displayFont()
    val body = bodyFont()
    val base = Typography()
    val typography = Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, lineHeight = 44.sp),
        displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 38.sp),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 32.sp),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 26.sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 24.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 25.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 0.6.sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.4.sp),
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = display, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = display, fontWeight = FontWeight.ExtraBold),
    )
    MaterialTheme(colorScheme = colors(), typography = typography, content = content)
}
