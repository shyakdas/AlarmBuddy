package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quirkyalarm.theme.WhiteColor

@Composable
fun GameOptionsBlock() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Game Options", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            // Choose Your Buddy
            Text(text = "CHOOSE YOUR BUDDY", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            BuddySelectionRow()

            Spacer(modifier = Modifier.height(12.dp))

            // Pick a Game
            Text(text = "PICK A GAME", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            GameSelectionRow()

            Spacer(modifier = Modifier.height(12.dp))

            // Set Difficulty
            Text(text = "SET DIFFICULTY", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            DifficultySelectionRow()
        }
    }
}

@Composable
fun BuddySelectionRow() {
    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
        // Replace with actual buddy images
        Text("Kitty")
        Text("FuFu")
        Text("Frosty")
        Text("KuKu")
    }
}

@Composable
fun GameSelectionRow() {
    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
        // Replace with actual game selection visuals
        Text("Find The Buddy")
        Text("Catch The Buddy")
    }
}

@Composable
fun DifficultySelectionRow() {
    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
        Button(onClick = {}) { Text("Easy") }
        Button(onClick = {}) { Text("Medium") }
        Button(onClick = {}) { Text("Hard") }
    }
}

