package com.quirkyalarm.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.quirkyalarm.ui.theme.NewAlarmButton
import com.quirkyalarm.ui.theme.WhiteColor

@Composable
fun NewAlarmOptionScreen(navController: NavController) {
    Scaffold(
        topBar = { CustomAppBar(title = "Options", navController = navController) },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = WhiteColor,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NewAlarmButton(onClick = {
                    }, text = "Save Alarm", showIcon = false)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("New Alarm Screen", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
