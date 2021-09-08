package com.quirkyalarm.screens.alarmsettings.listener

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
     */
    fun onRequestDifficultyLevel()

    /**
     * On Alarm notes request
     */
    fun onRequestAlarmNotes()
}