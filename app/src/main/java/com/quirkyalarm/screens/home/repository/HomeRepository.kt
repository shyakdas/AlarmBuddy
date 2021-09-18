package com.quirkyalarm.screens.home.repository

import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatEntity

/**
 * This is the Home repository
 * All the home related call should present here
 */
interface HomeRepository {

    /**
     * This method will help to update the database by toggling on or off the alarm
     */
    suspend fun toggleAlarm(alarmId: Int, newAlarmState: Int)

    /**
     * This method will return the alarm id
     * @param hour
     * @param mins
     */
    suspend fun getAlarmId(hour: Int, mins: Int): Int

    /**
     * This method will delete the alarm from database
     */
    suspend fun deleteAlarm(hour: Int, mins: Int)

    /**
     * This method will return all the alarm present in database
     */
    suspend fun getListOfAlarms(): List<AlarmModel>?

    /**
     * This method will update the date of the alarm with alarm id
     */
    suspend fun updateAlarmDate(
        hour: Int,
        mins: Int,
        newDayOfMonth: Int,
        newMonth: Int,
        newYear: Int
    )

    /**
     * Change the has user choosen date
     */
    suspend fun toggleHasUserChosenDate(alarmId: Int, newState: Int)

    /**
     * This method will return list of repeat days
     */
    suspend fun getAlarmRepeatDays(alarmId: Int): List<Int>?

    /**
     * This method will save the alarm
     */
    suspend fun addAlarm(alarmEntity: AlarmModel)

    /**
     * We will store repeat data
     */
    suspend fun insertRepeatData(repeatEntity: RepeatEntity)

    /**
     * To get alarm details we need pass
     * @param hour hour
     * @param mins mins
     */
    suspend fun getAlarmDetails(hour: Int, mins: Int): List<AlarmModel>

    /**
     * This will return back total number of alarm
     */
    suspend fun getAlarmCount(): Int?
}