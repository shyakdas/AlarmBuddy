package com.quirkyalarm.screens.home.repository

import com.quirkyalarm.model.AlarmModel

/**
 * This is the Home repository
 * All the home related call should present here
 */
interface HomeRepository {

    /**
     * This method will return list of alarms
     */
    suspend fun getAlarmList(): List<AlarmModel>

    /**
     * This method will help to update the database by toggling on or off the alarm
     */
    suspend fun toggleOnOffAlarm(alarmId: Long, alarmStatus: Boolean)
}