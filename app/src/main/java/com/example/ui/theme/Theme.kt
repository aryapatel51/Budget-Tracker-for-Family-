package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BentoLightColorScheme = lightColorScheme(
    primary = BentoGreenPrimary,
    onPrimary = BentoOnPrimary,
    secondary = BentoOliveSecondary,
    onSecondary = BentoOnSecondary,
    tertiary = BentoDeepMoss,
    background = BentoBackground,
    surface = BentoSurface,
    onBackground = BentoOnBackground,
    onSurface = BentoOnSurface,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Bento theme defaults to light warm clay
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BentoLightColorScheme,
        typography = Typography,
        content = content
    )
}
