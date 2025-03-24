package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.quirkyalarm.presentation.screens.common.CustomAppBar
import com.quirkyalarm.theme.NewAlarmButton
import com.quirkyalarm.theme.WhiteColor

@Composable
fun NewAlarmOptionScreen(
    navController: NavController,
    viewModel: AlarmViewModel = hiltViewModel()
) {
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
                .verticalScroll(rememberScrollState()) // Make the screen scrollable
        ) {
            // Alarm Time Section
            SectionHeader("Alarm Time")
            AlarmTimeBlock()
            Spacer(modifier = Modifier.height(16.dp))

            // Game Options Section
            SectionHeader("Game Options")
            GameOptionsBlock()
            Spacer(modifier = Modifier.height(16.dp))

            // Other Options Section
            SectionHeader("Other Options")
            OtherOptionsBlock()
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        ),
        modifier = modifier
            .padding(bottom = 8.dp)
            .padding(horizontal = 8.dp)
    )
}
