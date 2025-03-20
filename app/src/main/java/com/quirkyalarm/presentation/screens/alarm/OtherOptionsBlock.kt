package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quirkyalarm.R
import com.quirkyalarm.theme.WhiteColor
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun OtherOptionsBlock() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Volume
            SectionHeader("VOLUME")
            VolumeControl()
            Spacer(modifier = Modifier.height(16.dp))

            // Repeat Days
            SectionHeader("REPEAT")
            RepeatDaysRow()
            Spacer(modifier = Modifier.height(16.dp))

            // Snooze Time
            SectionHeader("SNOOZE")
            SnoozeSelectionRow()
            Spacer(modifier = Modifier.height(16.dp))

            // Label
            SectionHeader("LABEL")
            LabelInput()
        }
    }
}


@Composable
fun VolumeControl() {
    var volume by remember { mutableStateOf(100f) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${volume.toInt()}%",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Slider(
            value = volume,
            onValueChange = { volume = it },
            valueRange = 0f..100f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF6750A4), // Customize slider color
                activeTrackColor = Color(0xFF6750A4)
            )
        )
        Icon(
            painter = painterResource(id = R.drawable.ic_ng_volume), // Replace with volume icon
            contentDescription = "Volume Icon",
            tint = Color(0xFF6750A4)
        )
    }
}


@Composable
fun RepeatDaysRow() {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val selectedDays = remember { mutableStateMapOf(*days.map { it to false }.toTypedArray()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        days.forEach { day ->
            Surface(
                color = if (selectedDays[day] == true) Color(0xFF6750A4) else Color.White,
                shape = RoundedCornerShape(8.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .padding(4.dp)
                    .clickable { selectedDays[day] = !selectedDays[day]!! }
            ) {
                Text(
                    text = day,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = if (selectedDays[day] == true) Color.White else Color(0xFF6750A4)
                )
            }
        }
    }
}

@Composable
fun SnoozeSelectionRow() {
    val snoozeOptions = listOf("5 Min", "10 Min", "15 Min")
    var selectedOption by remember { mutableStateOf(snoozeOptions[0]) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        snoozeOptions.forEach { option ->
            Button(
                onClick = { selectedOption = option },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedOption == option) Color(0xFF6750A4) else Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = option,
                    color = if (selectedOption == option) Color.White else Color(0xFF6750A4)
                )
            }
        }
    }
}


@Composable
fun LabelInput() {
    var labelText by remember { mutableStateOf("Workout") }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        BasicTextField(
            value = labelText,
            onValueChange = { labelText = it },
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                textDecoration = TextDecoration.Underline,
                color = Color(0xFF6750A4)
            )
        )
    }
}