package com.example.telegramclone.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = TgPrimary,
    secondary = TgBlueAccent,
    background = TgDarkBackground,
    surface = TgDarkSurface,
    onBackground = TgDarkOnSurface,
    onSurface = TgDarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = TgPrimaryDark,
    secondary = TgBlueAccent,
    background = TgBackground,
    surface = TgSurface,
    onBackground = TgOnSurface,
    onSurface = TgOnSurface
)

@Composable
fun TelegramCloneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
