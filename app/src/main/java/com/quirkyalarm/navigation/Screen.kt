package com.quirkyalarm.navigation

/**
 * Sealed class representing the navigation routes in the app.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object NewAlarm : Screen("new_alarm")
}