package com.quirkyalarm.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quirkyalarm.data.model.AlarmGameConfigDto
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlarmLocalDataSourceTest {

    private lateinit var dataSource: AlarmLocalDataSource

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        dataSource = AlarmLocalDataSource(context)
    }

    @Test
    fun `getAlarmConfig should parse JSON correctly`() {
        // When
        val result: AlarmGameConfigDto = dataSource.getAlarmConfig()

        // Then
        assertNotNull(result)
        assertEquals("8:20 AM", result.alarmTime)
        assertTrue(result.gameOptions.chooseYourBuddy.isNotEmpty())
        assertTrue(result.otherOptions.repeatDays.any { it.isSelected })
    }
}
