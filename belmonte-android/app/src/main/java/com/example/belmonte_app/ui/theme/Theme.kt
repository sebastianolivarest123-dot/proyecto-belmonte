package com.example.belmonte_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueAccent,
    onPrimary = Color.White,
    secondary = DarkButtonGray,
    onSecondary = LightText,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = LightText,
    outline = DarkButtonBorder
)

private val LightColorScheme = lightColorScheme(
    primary = DarkBlueHeader,
    onPrimary = Color.White,
    secondary = ButtonGray,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = DarkBlueText,
    surface = LightBackground,
    onSurface = DarkBlueText,
    surfaceVariant = LightGrayInput,
    onSurfaceVariant = DarkBlueText
)

@Composable
fun Belmonte_appTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
