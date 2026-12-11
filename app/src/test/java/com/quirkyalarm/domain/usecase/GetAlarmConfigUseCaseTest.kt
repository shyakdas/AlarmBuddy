package com.quirkyalarm.domain.usecase

import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.repository.AlarmRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

class GetAlarmConfigUseCaseTest {

    private lateinit var repository: AlarmRepository
    private lateinit var useCase: GetAlarmConfigUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = GetAlarmConfigUseCase(repository)
    }

    @Test
    fun `invoke should return alarm config from repository`() {
        // Given
        val expected = AlarmGameConfig(
            alarmTime = "8:00 AM",
            gameOptions = mock(),
            gameCharacters = emptyMap(),
            otherOptions = mock(),
            buttons = mock()
        )

        whenever(repository.getAlarmConfig()).thenReturn(expected)

        // When
        val result = useCase()

        // Then
        assertEquals(expected, result)
        verify(repository).getAlarmConfig()
    }
}
