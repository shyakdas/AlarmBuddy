package com.quirkyalarm.navigation

import HomeScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.quirkyalarm.presentation.screens.alarm.AlarmViewModel
import com.quirkyalarm.presentation.screens.alarm.NewAlarmOptionScreen
import com.quirkyalarm.presentation.screens.home.HomeViewModel
import com.quirkyalarm.theme.AppTheme

/**
 * Manages the overall app navigation using Jetpack Compose's Navigation component.
 * This function initializes a NavController and sets up the app's navigation graph.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    AppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NavGraph(navController)
        }
    }
}

/**
 * Defines the navigation graph for the app, mapping composable destinations to their respective screens.
 * The `HomeViewModel` is initialized at the graph level to ensure it is shared across screens.
 *
 * @param navController The NavController responsible for navigating between screens.
 */
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = hiltViewModel()
            HomeScreen(navController, homeViewModel)
        }
        composable(Screen.NewAlarm.route) {
            val alarmViewModel: AlarmViewModel = hiltViewModel()
            NewAlarmOptionScreen(navController, alarmViewModel)
        }
    }
}