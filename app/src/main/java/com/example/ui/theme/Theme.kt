package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VeesLightColorScheme = lightColorScheme(
    primary = Navy600,
    onPrimary = Color.White,
    primaryContainer = Navy50,
    onPrimaryContainer = Navy900,
    secondary = Gold400,
    onSecondary = Navy900,
    secondaryContainer = Gold100,
    onSecondaryContainer = Navy900,
    tertiary = Gold500,
    onTertiary = Navy900,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    error = Rose600,
    onError = Color.White
)

@Composable
fun VeesShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VeesLightColorScheme,
        typography = VeesTypography,
        content = content
    )
}
