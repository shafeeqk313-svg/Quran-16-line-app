package com.example.quranapp.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.quranapp.AppThemeOption

val EmeraldPrimary = Color(0xFF0C5037)
val EmeraldDeep = Color(0xFF073625)
val GoldAccent = Color(0xFFC89632)
val GoldSoft = Color(0xFFF3E2B8)
val GoldBright = Color(0xFFE5BA5C)
val ParchmentBg = Color(0xFFFAF6EE)
val ParchmentCard = Color(0xFFFFFFFF)
val ParchmentVariant = Color(0xFFF1EADA)
val InkDark = Color(0xFF1A201D)
val InkMuted = Color(0xFF56605A)
val OutlineWarm = Color(0xFFDCD3BF)

// Extra theme-specific surfaces for the unified soft-gold resume card & hero scrim
@Immutable
data class QuranExtendedColors(
    val resumeCardBg: Color,
    val resumeCardBorder: Color,
    val resumeCardInk: Color,
    val resumeBadgeBg: Color,
    val heroScrimBase: Color,
    val monogramBg: Color,
    val monogramBorder: Color,
    val dailyAyahArabicColor: Color
)

private val ClassicLightScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EDE2),
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = Color(0xFF261A00),
    secondaryContainer = Color(0xFFF7EBD0),
    onSecondaryContainer = Color(0xFF3B2800),
    tertiary = Color(0xFF1B5E86),
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentCard,
    onSurface = InkDark,
    surfaceVariant = ParchmentVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE8E1D1),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DeepNavyScheme = darkColorScheme(
    primary = Color(0xFF7CB7F0),
    onPrimary = Color(0xFF072542),
    primaryContainer = Color(0xFF173654),
    onPrimaryContainer = Color(0xFFD9EBFC),
    secondary = Color(0xFFE8C56E),
    onSecondary = Color(0xFF2D2000),
    secondaryContainer = Color(0xFF203852),
    onSecondaryContainer = Color(0xFFF7E7B8),
    tertiary = Color(0xFF7AD6D2),
    onTertiary = Color(0xFF003736),
    background = Color(0xFF0A1624),
    onBackground = Color(0xFFECF2F9),
    surface = Color(0xFF112236),
    onSurface = Color(0xFFECF2F9),
    surfaceVariant = Color(0xFF1A3049),
    onSurfaceVariant = Color(0xFFB0C3D8),
    outline = Color(0xFF314C6B),
    outlineVariant = Color(0xFF203650),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val DarkEmeraldScheme = darkColorScheme(
    primary = Color(0xFF6CD1A5),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0E4934),
    onPrimaryContainer = Color(0xFFD6EDE2),
    secondary = GoldBright,
    onSecondary = Color(0xFF332200),
    secondaryContainer = Color(0xFF224234),
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF83C5EB),
    onTertiary = Color(0xFF00344E),
    background = Color(0xFF081712),
    onBackground = Color(0xFFF0EBE0),
    surface = Color(0xFF10241D),
    onSurface = Color(0xFFF0EBE0),
    surfaceVariant = Color(0xFF1A342B),
    onSurfaceVariant = Color(0xFFB3C7BE),
    outline = Color(0xFF2E5245),
    outlineVariant = Color(0xFF1F3B31),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val CharcoalDarkScheme = darkColorScheme(
    primary = Color(0xFFE7C46E),
    onPrimary = Color(0xFF2B1F00),
    primaryContainer = Color(0xFF383020),
    onPrimaryContainer = Color(0xFFFBE9BC),
    secondary = Color(0xFFC9B48B),
    onSecondary = Color(0xFF241D0F),
    secondaryContainer = Color(0xFF2C2F36),
    onSecondaryContainer = Color(0xFFEAE3D2),
    tertiary = Color(0xFF8DBFD9),
    onTertiary = Color(0xFF072E42),
    background = Color(0xFF101216),
    onBackground = Color(0xFFEEECE6),
    surface = Color(0xFF191C22),
    onSurface = Color(0xFFEEECE6),
    surfaceVariant = Color(0xFF242830),
    onSurfaceVariant = Color(0xFFB8B8BE),
    outline = Color(0xFF3E434E),
    outlineVariant = Color(0xFF2B2F38),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val RoyalPlumScheme = darkColorScheme(
    primary = Color(0xFFE8B4C8),
    onPrimary = Color(0xFF3D1325),
    primaryContainer = Color(0xFF4F2136),
    onPrimaryContainer = Color(0xFFFFDCE8),
    secondary = Color(0xFFEAC88A),
    onSecondary = Color(0xFF332100),
    secondaryContainer = Color(0xFF3C2232),
    onSecondaryContainer = Color(0xFFFAEBCC),
    tertiary = Color(0xFFAEC7F0),
    onTertiary = Color(0xFF132C4E),
    background = Color(0xFF180D14),
    onBackground = Color(0xFFF6ECF0),
    surface = Color(0xFF251520),
    onSurface = Color(0xFFF6ECF0),
    surfaceVariant = Color(0xFF341F2D),
    onSurfaceVariant = Color(0xFFCBB4BF),
    outline = Color(0xFF56374B),
    outlineVariant = Color(0xFF3B2433),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private fun extendedColorsFor(option: AppThemeOption): QuranExtendedColors {
    return when (option) {
        AppThemeOption.CLASSIC_LIGHT -> QuranExtendedColors(
            resumeCardBg = Color(0xFFFBF1D3),
            resumeCardBorder = Color(0xFFE5CC82),
            resumeCardInk = Color(0xFF3B2C08),
            resumeBadgeBg = Color(0x220C5037),
            heroScrimBase = EmeraldDeep,
            monogramBg = Color(0xFF131C25),
            monogramBorder = GoldBright,
            dailyAyahArabicColor = Color(0xFF0D2B52)
        )
        AppThemeOption.DEEP_NAVY -> QuranExtendedColors(
            resumeCardBg = Color(0xFFF4E8C4),
            resumeCardBorder = Color(0xFFE2C370),
            resumeCardInk = Color(0xFF2B2005),
            resumeBadgeBg = Color(0x1F0A1624),
            heroScrimBase = Color(0xFF0A1624),
            monogramBg = Color(0xFF131C25),
            monogramBorder = Color(0xFFE8C56E),
            dailyAyahArabicColor = Color(0xFF9AC8FA)
        )
        AppThemeOption.DARK_EMERALD -> QuranExtendedColors(
            resumeCardBg = Color(0xFFF4E8C4),
            resumeCardBorder = Color(0xFFE0C06C),
            resumeCardInk = Color(0xFF2B2005),
            resumeBadgeBg = Color(0x22081712),
            heroScrimBase = EmeraldDeep,
            monogramBg = Color(0xFF131C25),
            monogramBorder = GoldBright,
            dailyAyahArabicColor = Color(0xFF92C5F5)
        )
        AppThemeOption.CHARCOAL_DARK -> QuranExtendedColors(
            resumeCardBg = Color(0xFFF3E6C3),
            resumeCardBorder = Color(0xFFDDC072),
            resumeCardInk = Color(0xFF291F06),
            resumeBadgeBg = Color(0x22101216),
            heroScrimBase = Color(0xFF101216),
            monogramBg = Color(0xFF131C25),
            monogramBorder = Color(0xFFE7C46E),
            dailyAyahArabicColor = Color(0xFF9CC8F7)
        )
        AppThemeOption.ROYAL_PLUM -> QuranExtendedColors(
            resumeCardBg = Color(0xFFF6EAD0),
            resumeCardBorder = Color(0xFFE2C488),
            resumeCardInk = Color(0xFF331D14),
            resumeBadgeBg = Color(0x22180D14),
            heroScrimBase = Color(0xFF240F1C),
            monogramBg = Color(0xFF131C25),
            monogramBorder = Color(0xFFEAC88A),
            dailyAyahArabicColor = Color(0xFFA2CBFA)
        )
    }
}

fun colorSchemeFor(option: AppThemeOption): ColorScheme = when (option) {
    AppThemeOption.CLASSIC_LIGHT -> ClassicLightScheme
    AppThemeOption.DEEP_NAVY -> DeepNavyScheme
    AppThemeOption.DARK_EMERALD -> DarkEmeraldScheme
    AppThemeOption.CHARCOAL_DARK -> CharcoalDarkScheme
    AppThemeOption.ROYAL_PLUM -> RoyalPlumScheme
}

val LocalQuranExtendedColors = staticCompositionLocalOf {
    extendedColorsFor(AppThemeOption.CLASSIC_LIGHT)
}

val JameelNooriFontFamily = FontFamily(
    Font(R.font.jameel_noori_nastaleeq, FontWeight.Normal),
    Font(R.font.jameel_noori_nastaleeq, FontWeight.Medium),
    Font(R.font.jameel_noori_nastaleeq_bold, FontWeight.SemiBold),
    Font(R.font.jameel_noori_nastaleeq_bold, FontWeight.Bold)
)

val AmiriArabicFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

val AmiriQuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

private val NastaleeqPlatformStyle = PlatformTextStyle(includeFontPadding = true)

private fun urduStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal
) = TextStyle(
    fontFamily = JameelNooriFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
    platformStyle = NastaleeqPlatformStyle
)

val QuranUrduTypography = Typography(
    displayLarge = urduStyle(size = 38, lineHeight = 72, weight = FontWeight.Bold),
    displayMedium = urduStyle(size = 34, lineHeight = 64, weight = FontWeight.Bold),
    displaySmall = urduStyle(size = 28, lineHeight = 54, weight = FontWeight.Bold),
    headlineLarge = urduStyle(size = 26, lineHeight = 50, weight = FontWeight.Bold),
    headlineMedium = urduStyle(size = 23, lineHeight = 44, weight = FontWeight.SemiBold),
    headlineSmall = urduStyle(size = 20, lineHeight = 38, weight = FontWeight.SemiBold),
    titleLarge = urduStyle(size = 19, lineHeight = 36, weight = FontWeight.SemiBold),
    titleMedium = urduStyle(size = 17, lineHeight = 32, weight = FontWeight.Medium),
    titleSmall = urduStyle(size = 15, lineHeight = 28, weight = FontWeight.Medium),
    bodyLarge = urduStyle(size = 16, lineHeight = 32),
    bodyMedium = urduStyle(size = 14, lineHeight = 28),
    bodySmall = urduStyle(size = 13, lineHeight = 25),
    labelLarge = urduStyle(size = 14, lineHeight = 28, weight = FontWeight.Medium),
    labelMedium = urduStyle(size = 12, lineHeight = 24, weight = FontWeight.Medium),
    labelSmall = urduStyle(size = 11, lineHeight = 22)
)

val QuranShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun QuranMajeedTheme(
    appTheme: AppThemeOption = AppThemeOption.CLASSIC_LIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeFor(appTheme)
    val extendedColors = extendedColorsFor(appTheme)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !appTheme.isDark
            controller.isAppearanceLightNavigationBars = !appTheme.isDark
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalQuranExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuranUrduTypography,
            shapes = QuranShapes,
            content = content
        )
    }
}
