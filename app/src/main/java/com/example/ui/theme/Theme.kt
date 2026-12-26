package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NinjaShoDarkColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = VoidBg,
    primaryContainer = SurfaceCardHigh,
    onPrimaryContainer = TextPrimary,
    secondary = NeonCyan,
    onSecondary = VoidBg,
    secondaryContainer = ColorTokens.CyanContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AppleCrimson,
    onTertiary = TextPrimary,
    tertiaryContainer = ColorTokens.CrimsonContainer,
    onTertiaryContainer = TextPrimary,
    background = VoidBg,
    onBackground = TextPrimary,
    surface = DeepPurpleBg,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBg,
    surfaceContainerLow = DeepPurpleBg,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardHigh,
    surfaceContainerHighest = ColorTokens.CardHighest,
    outline = OutlineSubtle,
    outlineVariant = ColorTokens.OutlineDim,
    error = AppleCrimson,
    onError = TextPrimary,
)

private object ColorTokens {
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0C2A45)
    val CrimsonContainer = androidx.compose.ui.graphics.Color(0xFF3E0F24)
    val CardHighest = androidx.compose.ui.graphics.Color(0xFF2D1C5E)
    val OutlineDim = androidx.compose.ui.graphics.Color(0xFF281A52)
}

val NinjaShoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NinjaShoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NinjaShoDarkColorScheme,
        typography = NinjaShoTypography,
        shapes = NinjaShoShapes,
        content = content,
    )
}
