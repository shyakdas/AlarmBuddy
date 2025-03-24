package com.quirkyalarm.data.mapper

import com.quirkyalarm.data.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmMapperTest {

    @Test
    fun `toDomain should correctly map AlarmGameConfigDto to AlarmGameConfig`() {
        // Given
        val dto = AlarmGameConfigDto(
            alarmTime = "7:30 AM",
            gameOptions = GameOptionsDto(
                chooseYourBuddy = listOf(ChoiceDto("kitty", "Kitty", "kitty_icon", true)),
                pickAGame = listOf(ChoiceDto("find", "Find", "find_icon", false)),
                setDifficulty = listOf(DifficultyDto("easy", "Easy", 3, true)),
                gamePreview = GamePreviewDto("Preview", "Tap!", "Oops!", "Adjust")
            ),
            gameCharacters = mapOf("kitty" to listOf(CharacterDto("k01", "kitty01"))),
            otherOptions = OtherOptionsDto(
                volume = VolumeDto("100%", true),
                repeatDays = listOf(RepeatDayDto("Monday", true)),
                snoozeOptions = listOf(SnoozeOptionDto("5 Min", false)),
                label = "Gym"
            ),
            buttons = ButtonsDto("Save Alarm")
        )

        // When
        val result = dto.toDomain()

        // Then
        assertEquals("7:30 AM", result.alarmTime)
        assertEquals("Kitty", result.gameOptions.chooseYourBuddy.first().name)
        assertEquals("k01", result.gameCharacters["kitty"]?.first()?.id)
        assertEquals("Gym", result.otherOptions.label)
        assertEquals("Save Alarm", result.buttons.saveAlarm)
    }
}
