package com.quirkyalarm.ui.theme

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext


private val LightColorScheme = lightColorScheme(
    primary = BrandColor,
    onPrimary = WhiteColor,
    primaryContainer = Grey02Color,
    onPrimaryContainer = BlackColor,
    secondary = Grey03Color,
    onSecondary = WhiteColor,
    secondaryContainer = GreyO1Color,
    onSecondaryContainer = BlackColor,
    background = GreyO1Color,
    onBackground = Grey04Color,
    surface = WhiteColor,
    onSurface = Grey03Color,
    error = ErrorColor,
    onError = WhiteColor
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandColor,
    onPrimary = BlackColor,
    primaryContainer = Grey04Color,
    onPrimaryContainer = WhiteColor,
    secondary = Grey02Color,
    onSecondary = GreyO1Color,
    secondaryContainer = BlackColor,
    onSecondaryContainer = WhiteColor,
    background = Grey04Color,
    onBackground = Grey05Color,
    surface = BlackColor,
    onSurface = GreyO1Color,
    error = ErrorColor,
    onError = Grey03Color
)
val Typography = Typography()

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun AppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(context)
        dynamicColor && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}