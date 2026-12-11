package com.quirkyalarm.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.quirkyalarm.navigation.AppNavigation
import com.quirkyalarm.theme.AlarmBuddyTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * MainActivity is the entry point of the application.
 * It is annotated with @AndroidEntryPoint to support dependency injection with Hilt.
 * It extends ComponentActivity to provide compatibility with Jetpack Compose.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * This function is called when the activity is created.
     * It sets up the splash screen, the main content view, the theme, and the navigation of the app.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This is the splash screen configuration
        installSplashScreen()
        // This is the main content of the app
        setContent {
            // This is the main theme of the app
            AlarmBuddyTheme {
                // This is the main navigation of the app
                AppNavigation()
            }
        }
    }
}