package com.quirkyalarm.data.repository

import com.quirkyalarm.data.local.AlarmLocalDataSource
import com.quirkyalarm.data.model.*
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

class AlarmRepositoryImplTest {

    private lateinit var localDataSource: AlarmLocalDataSource
    private lateinit var repository: AlarmRepositoryImpl

    @Before
    fun setUp() {
        localDataSource = mock()
        repository = AlarmRepositoryImpl(localDataSource)
    }

    @Test
    fun `getAlarmConfig should return mapped domain model`() {
        // Given: real test DTO
        val testDto = AlarmGameConfigDto(
            alarmTime = "8:00 AM",
            gameOptions = GameOptionsDto(
                chooseYourBuddy = listOf(ChoiceDto("kitty", "Kitty", "kitty_icon", true)),
                pickAGame = listOf(ChoiceDto("find_buddy", "Find The Buddy", "find_icon", true)),
                setDifficulty = listOf(DifficultyDto("easy", "Easy", 3, true)),
                gamePreview = GamePreviewDto("Game Preview", "Find the buddy", "Oops!", "Adjust Difficulty")
            ),
            gameCharacters = mapOf("kitty" to listOf(CharacterDto("kitty01", "kitty01"))),
            otherOptions = OtherOptionsDto(
                volume = VolumeDto("100%", true),
                repeatDays = listOf(RepeatDayDto("Monday", true)),
                snoozeOptions = listOf(SnoozeOptionDto("5 Min", true)),
                label = "Workout"
            ),
            buttons = ButtonsDto("Save Alarm")
        )

        // When
        whenever(localDataSource.getAlarmConfig()).thenReturn(testDto)

        val result = repository.getAlarmConfig()

        // Then
        assertEquals("8:00 AM", result.alarmTime)
        assertEquals("Kitty", result.gameOptions.chooseYourBuddy.first().name)
        assertEquals("kitty01", result.gameCharacters["kitty"]?.first()?.id)
        assertEquals("Workout", result.otherOptions.label)
        assertEquals("Save Alarm", result.buttons.saveAlarm)

        verify(localDataSource).getAlarmConfig()
    }
}
