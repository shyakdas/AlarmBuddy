package com.quirkyalarm.screens.alarmsettings.repository

import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import com.quirkyalarm.model.ThemeModel

/**
 * This is the alarm setting repository
 * All the alarm setting related call should present here
 */
interface AlarmSettingRepository {

    /**
     * This method will delete the alarm
     * @param hour
     * @param mins
     * Alarm will delete based on the params
     */
    suspend fun deleteAlarm(hour: Int, mins: Int)

    /**
     * This method will return the list of snooze data
     * Currently we have 3 snooze data
     * 5 min, 10 min, 15 min
     */
    suspend fun getSnoozeData(): List<SnoozeModel>

    /**
     * This method will return list of repeat data
     * Example like, Monday to Sunday
     */
    suspend fun getRepeatData(): List<RepeatModel>

    /**
     * This method will return a particular theme based on the id
     */
    suspend fun getThemeById(themeId: Int): ThemeModel

    /**
     * This method will return a particular difficulty model based on the difficulty id
     */
    suspend fun getDifficultyById(difficultyId: Int): DifficultyModel
}