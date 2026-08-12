package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val cardHeader: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val indigoPrimary: Color,
    val indigoLight: Color,
    val cyanGlow: Color,
    val greenSuccess: Color,
    val greenText: Color,
    val redError: Color,
    val amberWarning: Color,
    val tierGreenBg: Color,
    val tierGreenText: Color,
    val tierGreenBorder: Color,
    val tierYellowBg: Color,
    val tierYellowText: Color,
    val tierYellowBorder: Color,
    val tierRedBg: Color,
    val tierRedText: Color,
    val tierRedBorder: Color,
    val isDark: Boolean,
    val heroScanGradientStart: Color,
    val heroScanGradientEnd: Color,
    val heroScanCardBorder: Color,
    val heroCompatGradientStart: Color,
    val heroCompatGradientEnd: Color,
    val heroCompatCardBorder: Color,
    val rigGradientStart: Color,
    val rigGradientEnd: Color,
    val specChipBg: Color,
    val specChipBorder: Color
)

val DarkAppColors = AppColors(
    background = Color(0xFF0A0915),
    surface = Color(0xFF131124),
    surfaceVariant = Color(0xFF221F38),
    cardBg = Color(0xFF161426),
    cardBorder = Color(0x33A5B4FC),
    cardHeader = Color(0xFF221F38),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    indigoPrimary = Color(0xFF818CF8),
    indigoLight = Color(0xFFA5B4FC),
    cyanGlow = Color(0xFF38BDF8),
    greenSuccess = Color(0xFF22C55E),
    greenText = Color(0xFF34D399),
    redError = Color(0xFFF87171),
    amberWarning = Color(0xFFFBBF24),
    tierGreenBg = Color(0xFF052E16),
    tierGreenText = Color(0xFF34D399),
    tierGreenBorder = Color(0xFF166534),
    tierYellowBg = Color(0xFF422006),
    tierYellowText = Color(0xFFFACC15),
    tierYellowBorder = Color(0xFFA16207),
    tierRedBg = Color(0xFF450A0A),
    tierRedText = Color(0xFFF87171),
    tierRedBorder = Color(0xFF991B1B),
    isDark = true,
    heroScanGradientStart = Color(0xFF262145),
    heroScanGradientEnd = Color(0xFF141226),
    heroScanCardBorder = Color(0x66818CF8),
    heroCompatGradientStart = Color(0xFF1B283A),
    heroCompatGradientEnd = Color(0xFF111726),
    heroCompatCardBorder = Color(0x6638BDF8),
    rigGradientStart = Color(0xFF1E1A36),
    rigGradientEnd = Color(0xFF121022),
    specChipBg = Color(0xFF221F38),
    specChipBorder = Color(0x33A5B4FC)
)

val LightAppColors = AppColors(
    background = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE2E8F0),
    cardBg = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFCBD5E1),
    cardHeader = Color(0xFFF8FAFC),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    indigoPrimary = Color(0xFF4F46E5),
    indigoLight = Color(0xFF4338CA),
    cyanGlow = Color(0xFF0284C7),
    greenSuccess = Color(0xFF16A34A),
    greenText = Color(0xFF059669),
    redError = Color(0xFFDC2626),
    amberWarning = Color(0xFFD97706),
    tierGreenBg = Color(0xFFDCFCE7),
    tierGreenText = Color(0xFF15803D),
    tierGreenBorder = Color(0xFF86EFAC),
    tierYellowBg = Color(0xFFFEF9C3),
    tierYellowText = Color(0xFFA16207),
    tierYellowBorder = Color(0xFFFDE047),
    tierRedBg = Color(0xFFFEE2E2),
    tierRedText = Color(0xFFB91C1C),
    tierRedBorder = Color(0xFFFCA5A5),
    isDark = false,
    heroScanGradientStart = Color(0xFFEEF2FF),
    heroScanGradientEnd = Color(0xFFC7D2FE),
    heroScanCardBorder = Color(0xFF818CF8),
    heroCompatGradientStart = Color(0xFFE0F2FE),
    heroCompatGradientEnd = Color(0xFF7DD3FC),
    heroCompatCardBorder = Color(0xFF0284C7),
    rigGradientStart = Color(0xFFF3E8FF),
    rigGradientEnd = Color(0xFFC7D2FE),
    specChipBg = Color(0xFFFFFFFF),
    specChipBorder = Color(0xFFA5B4FC)
)

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current
}

private val ImmersiveDarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFFF1F5F9),
    primaryContainer = Color(0xFF818CF8),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF0A0915),
    tertiary = Color(0xFFA5B4FC),
    background = Color(0xFF0A0915),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131124),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF221F38),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0x33A5B4FC),
    error = Color(0xFFF87171),
    onError = Color(0xFFF1F5F9)
)

private val ImmersiveLightColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFF4338CA),
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun GameSenseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ImmersiveDarkColorScheme else ImmersiveLightColorScheme
    val appColors = if (darkTheme) DarkAppColors else LightAppColors

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}


