package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quirkyalarm.R
import com.quirkyalarm.domain.model.RepeatDay
import com.quirkyalarm.domain.model.SnoozeOption
import com.quirkyalarm.presentation.screens.common.SectionDivider
import com.quirkyalarm.presentation.screens.common.SectionWithTitle
import com.quirkyalarm.presentation.screens.common.TimeWithDottedLine
import com.quirkyalarm.theme.BodyMedium12Grey
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.Grey02Color
import com.quirkyalarm.theme.Grey03Color
import com.quirkyalarm.theme.Heading24BlackColor
import com.quirkyalarm.theme.WhiteColor

@Composable
fun OtherOptionsBlock(alarmViewModel: AlarmViewModel) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            SectionWithTitle(
                title = "VOLUME",
                content = { VolumeControl() }
            )

            SectionDivider()

            SectionWithTitle(
                title = "REPEAT",
                content = {
                    RepeatDaysRow(
                        repeatDays = alarmViewModel.repeatDays,
                        selectedDays = alarmViewModel.selectedRepeatDays
                    ) { clickedDay ->
                        alarmViewModel.selectedRepeatDays[clickedDay] =
                            !(alarmViewModel.selectedRepeatDays[clickedDay] ?: false)
                    }
                }
            )

            SectionDivider()

            SectionWithTitle(
                title = "SNOOZE",
                content = {
                    SnoozeSelectionRow(
                        snoozeOptions = alarmViewModel.snoozeOptions,
                        selectedOption = alarmViewModel.selectedSnoozeOption.value,
                        onSelect = { alarmViewModel.selectedSnoozeOption.value = it }
                    )
                }
            )

            SectionDivider()

            SectionWithTitle(
                title = "LABEL",
                content = {
                    LabelInput()
                }
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}


@Composable
fun VolumeControl() {
    var volume by remember { mutableFloatStateOf(100f) }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Heading24BlackColor("${volume.toInt()}%")

        VolumeControlSlider(
            volume = volume,
            onVolumeChange = { volume = it },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BrandColor),

            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ng_vibration),
                contentDescription = "Volume",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeControlSlider(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Slider(
        value = volume,
        onValueChange = onVolumeChange,
        valueRange = 0f..100f,
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50)),
        colors = SliderDefaults.colors(
            thumbColor = Color.Transparent,
            activeTrackColor = BrandColor,
            inactiveTrackColor = Grey02Color
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(40))
                    .background(BrandColor)
            )
        }
    )
}


@Composable
fun RepeatDaysRow(
    repeatDays: List<RepeatDay>,
    selectedDays: Map<String, Boolean>,
    onDaySelected: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(repeatDays) { day ->
            val isSelected = selectedDays[day.day] == true
            RepeatDayOption(
                text = day.day,
                isSelected = isSelected,
                onClick = { onDaySelected(day.day) }
            )
        }
    }
}

@Composable
fun RepeatDayOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) BrandColor else Color.Transparent
    val borderColor = if (isSelected) Color.Transparent else Grey03Color
    val textColor = if (isSelected) Color.White else Grey03Color
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        BodyMedium12Grey(text = text, color = textColor, fontWeight = fontWeight)
    }
}

@Composable
fun SnoozeSelectionRow(
    snoozeOptions: List<SnoozeOption>,
    selectedOption: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(snoozeOptions) { option ->
            SnoozeOptionPill(
                text = option.time,
                isSelected = selectedOption == option.time,
                onClick = { onSelect(option.time) }
            )
        }
    }
}

@Composable
fun SnoozeOptionPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) BrandColor else Color.Transparent
    val borderColor = if (isSelected) Color.Transparent else Grey03Color
    val textColor = if (isSelected) Color.White else Grey03Color
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        BodyMedium12Grey(text = text, color = textColor, fontWeight = fontWeight)
    }
}


@Composable
fun LabelInput() {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        TimeWithDottedLine("Workout")
    }
}