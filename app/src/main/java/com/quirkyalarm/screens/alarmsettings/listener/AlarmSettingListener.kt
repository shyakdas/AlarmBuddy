package com.quirkyalarm.screens.alarmsettings.listener

import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel

/**
 * This is the AlarmSettingFragment listener class
 */
interface AlarmSettingListener {

    /**
     * On save button click
     */
    fun onSaveButtonClick()

    /**
     * On alarm theme navigation
     */
    fun onRequestAlarmTheme()

    /**
     * On difficulty level navigation
     * @param themeModel
     * @param difficultyModel
     * This two params we need for populate the difficulty data based on theme selection
     */
    fun onRequestDifficultyLevel(themeModel: ThemeModel, difficultyModel: DifficultyModel)

    /**
     * On Alarm notes request
     * @param alarmNote
     * We are passing this string to persist the string
     */
    fun onRequestAlarmNotes(alarmNote: String)

    /**
     * On alarm time dialog open method
     */
    fun onRequestAlarmTime()
}