package com.example.movieapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary       = LightPrimary,
    onPrimary     = LightOnPrimary,
    background    = LightBackground,
    onBackground  = LightOnBackground,
    surface       = LightSurface,
    onSurface     = LightOnSurface,
    secondary     = LightSecondary,
    onSecondary   = LightOnSecondary,
)

private val DarkColorScheme = darkColorScheme(
    primary       = DarkPrimary,
    onPrimary     = DarkOnPrimary,
    background    = DarkBackground,
    onBackground  = DarkOnBackground,
    surface       = DarkSurface,
    onSurface     = DarkOnSurface,
    secondary     = DarkSecondary,
    onSecondary   = DarkOnSecondary,
)

@Composable
fun MovieAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}