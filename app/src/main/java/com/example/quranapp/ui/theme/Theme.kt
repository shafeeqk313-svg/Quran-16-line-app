package com.example.quranapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val EmeraldPrimary = Color(0xFF0C5037)
val EmeraldDeep = Color(0xFF073625)
val EmeraldLight = Color(0xFF3E8E6E)
val GoldAccent = Color(0xFFC89632)
val GoldSoft = Color(0xFFF3E2B8)
val ParchmentBg = Color(0xFFFAF6EE)
val ParchmentCard = Color(0xFFFFFFFF)
val ParchmentVariant = Color(0xFFF1EADA)
val InkDark = Color(0xFF1A201D)
val InkMuted = Color(0xFF56605A)
val OutlineWarm = Color(0xFFDCD3BF)

val DarkObsidian = Color(0xFF0E1412)
val DarkSurface = Color(0xFF161F1B)
val DarkSurfaceVariant = Color(0xFF212D27)
val GoldBright = Color(0xFFE5BA5C)
val IvoryText = Color(0xFFF0EBE0)
val MutedSageText = Color(0xFFB3BEB7)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EDE2),
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = Color(0xFF261A00),
    secondaryContainer = GoldSoft,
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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6CD1A5),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0E4934),
    onPrimaryContainer = Color(0xFFD6EDE2),
    secondary = GoldBright,
    onSecondary = Color(0xFF332200),
    secondaryContainer = Color(0xFF4F3809),
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF83C5EB),
    onTertiary = Color(0xFF00344E),
    background = DarkObsidian,
    onBackground = IvoryText,
    surface = DarkSurface,
    onSurface = IvoryText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedSageText,
    outline = Color(0xFF38453E),
    outlineVariant = Color(0xFF27322D),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val JameelNooriFontFamily = FontFamily(
    Font(R.font.jameel_noori_nastaleeq, FontWeight.Normal)
)

val AmiriArabicFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal)
)

val QuranUrduTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 52.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 42.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 21.sp,
        lineHeight = 36.sp
    ),
    titleLarge = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 34.sp
    ),
    titleMedium = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 30.sp
    ),
    titleSmall = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 30.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp
    ),
    bodySmall = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 22.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JameelNooriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 20.sp
    )
)

val QuranShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun QuranMajeedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuranUrduTypography,
            shapes = QuranShapes,
            content = content
        )
    }
}
