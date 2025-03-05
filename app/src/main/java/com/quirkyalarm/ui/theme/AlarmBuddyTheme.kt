package com.quirkyalarm.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = BrandColor,
    background = WhiteColor,
    surface = WhiteColor,
    onPrimary = WhiteColor,
    onBackground = BlackColor,
    onSurface = Grey04Color,
    error = ErrorColor,
    secondary = Grey03Color,
    tertiary = Purple01Color
)

// Dark Theme Colors
private val DarkColorScheme = darkColorScheme(
    primary = BrandColor,
    background = BlackColor,
    surface = Grey04Color,
    onPrimary = BlackColor,
    onBackground = WhiteColor,
    onSurface = Grey02Color,
    error = ErrorColor,
    secondary = Grey03Color,
    tertiary = Purple01Color
)

@Composable
fun AlarmBuddyTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}