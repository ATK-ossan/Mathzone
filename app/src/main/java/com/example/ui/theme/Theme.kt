package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArenaLightColorScheme = lightColorScheme(
    primary = AzurePrimary,
    onPrimary = OnVividAccent,
    primaryContainer = AzureContainer,
    onPrimaryContainer = AzureDeep,
    secondary = SunnyGold,
    onSecondary = InkPrimary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = SunnyGoldDark,
    tertiary = GrapeAccent,
    onTertiary = OnVividAccent,
    tertiaryContainer = GrapeContainer,
    onTertiaryContainer = GrapeAccent,
    background = SkyCanvas,
    onBackground = InkPrimary,
    surface = CrispWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftTintSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = CardMutedSurface,
    surfaceContainer = CrispWhite,
    surfaceContainerHigh = SoftTintSurface,
    surfaceContainerHighest = HairlineLight,
    outline = HairlineLight,
    outlineVariant = SubtleLightBorder,
    error = CoralError,
    onError = OnVividAccent,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError,
)

private val ArenaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ToanRankTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArenaLightColorScheme,
        typography = AppTypography,
        shapes = ArenaShapes,
        content = content,
    )
}
