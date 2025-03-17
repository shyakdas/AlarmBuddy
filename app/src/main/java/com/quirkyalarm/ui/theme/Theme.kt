package com.quirkyalarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = BrandColor,
    onPrimary = WhiteColor,
    primaryContainer = Grey02Color,
    onPrimaryContainer = BlackColor,
    secondary = Grey03Color,
    onSecondary = WhiteColor,
    secondaryContainer = GreyO1Color,
    onSecondaryContainer = BlackColor,
    background = BackgroundColor,
    onBackground = Grey04Color,
    surface = WhiteColor,
    onSurface = Grey03Color,
    error = ErrorColor,
    onError = WhiteColor
)

/**
 * Custom AppTheme that **only** supports light mode.
 *
 * - Removes dark mode handling.
 * - Uses Figma color palette.
 * - Ensures consistent branding across the app.
 *
 * @param content The Composable UI that will use this theme.
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
