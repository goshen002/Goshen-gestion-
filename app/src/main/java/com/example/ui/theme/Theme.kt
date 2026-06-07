package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MiniPrimaryDark,
    primaryContainer = MiniPrimaryContainerDark,
    onPrimaryContainer = MiniOnPrimaryContainerDark,
    secondary = MiniPrimaryDark,
    secondaryContainer = MiniCardDark,
    onSecondaryContainer = MiniOnSurfaceDark,
    background = MiniBackgroundDark,
    surface = MiniSurfaceDark,
    surfaceVariant = MiniCardDark,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = MiniOnBackgroundDark,
    onSurface = MiniOnSurfaceDark,
    onSurfaceVariant = MiniOnSurfaceVariantDark,
    outline = MiniOutlineDark,
    outlineVariant = MiniOutlineVariantDark,
    error = StatusUnpaid
)

private val LightColorScheme = lightColorScheme(
    primary = MiniPrimary,
    primaryContainer = MiniPrimaryContainer,
    onPrimaryContainer = MiniOnPrimaryContainer,
    secondary = MiniSecondary,
    secondaryContainer = MiniSecondaryContainer,
    onSecondaryContainer = MiniOnSecondaryContainer,
    background = MiniBackgroundLight,
    onBackground = MiniOnBackgroundLight,
    surface = MiniSurfaceLight,
    onSurface = MiniOnSurfaceLight,
    surfaceVariant = MiniSurfaceVariant,
    onSurfaceVariant = MiniOnSurfaceVariant,
    outline = MiniOutline,
    outlineVariant = MiniBorder,
    error = StatusUnpaid
)

@Composable
fun GoshenTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
