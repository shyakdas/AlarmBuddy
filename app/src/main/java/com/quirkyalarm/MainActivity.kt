package com.quirkyalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.quirkyalarm.ui.HomeScreen
import com.quirkyalarm.ui.theme.AlarmBuddyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        setContent {
            AlarmBuddyTheme {
                HomeScreen()
            }
        }
    }
}