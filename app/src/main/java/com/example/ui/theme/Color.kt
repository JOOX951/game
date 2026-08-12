package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Dynamic Theme Palette mapped to current AppTheme
val ImmersiveBackground: Color
    @Composable get() = AppTheme.colors.background

val ImmersiveSurface: Color
    @Composable get() = AppTheme.colors.surface

val ImmersiveSurfaceVariant: Color
    @Composable get() = AppTheme.colors.surfaceVariant

val ImmersiveCardBg: Color
    @Composable get() = AppTheme.colors.cardBg

val ImmersiveCardBorder: Color
    @Composable get() = AppTheme.colors.cardBorder

val ImmersiveGlassBorder: Color
    @Composable get() = AppTheme.colors.cardBorder

// Dynamic Gradient Brushes
val HeroScanGradient: Brush
    @Composable get() = Brush.verticalGradient(
        listOf(AppTheme.colors.heroScanGradientStart, AppTheme.colors.heroScanGradientEnd)
    )

val HeroScanCardBorder: Color
    @Composable get() = AppTheme.colors.heroScanCardBorder

val HeroCompatGradient: Brush
    @Composable get() = Brush.verticalGradient(
        listOf(AppTheme.colors.heroCompatGradientStart, AppTheme.colors.heroCompatGradientEnd)
    )

val HeroCompatCardBorder: Color
    @Composable get() = AppTheme.colors.heroCompatCardBorder

val RigCardGradient: Brush
    @Composable get() = Brush.verticalGradient(
        listOf(AppTheme.colors.rigGradientStart, AppTheme.colors.rigGradientEnd)
    )

val SpecChipBgColor: Color
    @Composable get() = AppTheme.colors.specChipBg

val SpecChipBorderColor: Color
    @Composable get() = AppTheme.colors.specChipBorder

// Accent & Glow Colors
val ImmersiveIndigoPrimary: Color
    @Composable get() = AppTheme.colors.indigoPrimary

val ImmersiveIndigoLight: Color
    @Composable get() = AppTheme.colors.indigoLight

val ImmersiveCyanGlow: Color
    @Composable get() = AppTheme.colors.cyanGlow

val ImmersiveGreenSuccess: Color
    @Composable get() = AppTheme.colors.greenSuccess

val ImmersiveGreenText: Color
    @Composable get() = AppTheme.colors.greenText

val ImmersiveRedError: Color
    @Composable get() = AppTheme.colors.redError

val ImmersiveAmberWarning: Color
    @Composable get() = AppTheme.colors.amberWarning

// Legacy alias mapping for existing components
val SlateDarkBackground: Color
    @Composable get() = AppTheme.colors.background

val SlateCardBackground: Color
    @Composable get() = AppTheme.colors.cardBg

val SlateCardBorder: Color
    @Composable get() = AppTheme.colors.cardBorder

val SlateCardHeader: Color
    @Composable get() = AppTheme.colors.surfaceVariant

val NeonEmerald: Color
    @Composable get() = AppTheme.colors.greenText

val NeonEmeraldDark: Color
    @Composable get() = AppTheme.colors.tierGreenBorder

val CyberCyan: Color
    @Composable get() = AppTheme.colors.cyanGlow

val CyberPurple: Color
    @Composable get() = AppTheme.colors.indigoPrimary

val CyberAmber: Color
    @Composable get() = AppTheme.colors.amberWarning

val CoralRed: Color
    @Composable get() = AppTheme.colors.redError

// Text Colors
val TextWhitePrimary: Color
    @Composable get() = AppTheme.colors.textPrimary

val TextMutedSecondary: Color
    @Composable get() = AppTheme.colors.textSecondary

val TextDarkOnPrimary: Color
    @Composable get() = if (AppTheme.colors.isDark) Color(0xFF0A0915) else Color.White

// Compatibility Status Colors
val TierGreenBg: Color
    @Composable get() = AppTheme.colors.tierGreenBg

val TierGreenText: Color
    @Composable get() = AppTheme.colors.tierGreenText

val TierGreenBorder: Color
    @Composable get() = AppTheme.colors.tierGreenBorder

val TierYellowBg: Color
    @Composable get() = AppTheme.colors.tierYellowBg

val TierYellowText: Color
    @Composable get() = AppTheme.colors.tierYellowText

val TierYellowBorder: Color
    @Composable get() = AppTheme.colors.tierYellowBorder

val TierRedBg: Color
    @Composable get() = AppTheme.colors.tierRedBg

val TierRedText: Color
    @Composable get() = AppTheme.colors.tierRedText

val TierRedBorder: Color
    @Composable get() = AppTheme.colors.tierRedBorder


