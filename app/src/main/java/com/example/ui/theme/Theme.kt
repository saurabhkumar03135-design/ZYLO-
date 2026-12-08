package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ZyloDarkColorScheme = darkColorScheme(
    primary = ZyloElectricViolet,
    onPrimary = Color.White,
    primaryContainer = ZyloElevatedCardHigh,
    onPrimaryContainer = ZyloSoftLavender,
    secondary = ZyloNeonOrchid,
    onSecondary = Color.White,
    secondaryContainer = ZyloElevatedCard,
    onSecondaryContainer = ZyloSoftLavender,
    tertiary = ZyloHotMagenta,
    onTertiary = Color.White,
    background = ZyloDeepObsidian,
    onBackground = Color(0xFFF6EEFF),
    surface = ZyloMidnightSurface,
    onSurface = Color(0xFFF6EEFF),
    surfaceVariant = ZyloElevatedCard,
    onSurfaceVariant = ZyloMutedLilac,
    outline = Color(0xFF473073),
    outlineVariant = Color(0xFF2D1C4D)
)

private val ZyloLightColorScheme = lightColorScheme(
    primary = ZyloRoyalPurple,
    onPrimary = Color.White,
    primaryContainer = ZyloLightSurfaceVariant,
    onPrimaryContainer = ZyloDeepPlum,
    secondary = ZyloNeonOrchid,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = ZyloHotMagenta,
    onTertiary = Color.White,
    background = ZyloLightBackground,
    onBackground = ZyloDeepPlum,
    surface = ZyloLightSurface,
    onSurface = ZyloDeepPlum,
    surfaceVariant = ZyloLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF5B3F8C),
    outline = Color(0xFFD8B4FE),
    outlineVariant = Color(0xFFE9D5FF)
)

val ZyloShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ZyloTheme(
    darkTheme: Boolean = true,
    largeParentText: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZyloDarkColorScheme else ZyloLightColorScheme
    val typography = if (largeParentText) {
        ZyloTypography.copy(
            bodyLarge = ZyloTypography.bodyLarge.copy(fontSize = ZyloTypography.bodyLarge.fontSize * 1.2f),
            bodyMedium = ZyloTypography.bodyMedium.copy(fontSize = ZyloTypography.bodyMedium.fontSize * 1.2f),
            titleMedium = ZyloTypography.titleMedium.copy(fontSize = ZyloTypography.titleMedium.fontSize * 1.15f)
        )
    } else {
        ZyloTypography
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = ZyloShapes,
        content = content
    )
}
