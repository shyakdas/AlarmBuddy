package com.quirkyalarm.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.quirkyalarm.ui.theme.BlackColor
import com.quirkyalarm.ui.theme.WhiteColor

@Composable
fun HomeScreen() {
    val systemUiController = rememberSystemUiController()
    val isDarkTheme = isSystemInDarkTheme()

    LaunchedEffect(isDarkTheme) {
        systemUiController.setSystemBarsColor(
            color = if (isDarkTheme) BlackColor else WhiteColor,
            darkIcons = !isDarkTheme
        )
    }
}
