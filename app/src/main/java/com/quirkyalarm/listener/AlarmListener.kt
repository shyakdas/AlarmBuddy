package com.quirkyalarm.listener

import com.quirkyalarm.model.AlarmData

/**
 * Alarm click listener
 */
interface AlarmListener {

    /**
     * This method will trigger once alarm toggle changes
     * @param alarmModel passing the data
     * @param alarmStatus passing the alarm status
     */
    fun onAlarmToggle(alarmModel: AlarmData, alarmStatus: Boolean)

    /**
     * This method will help to pass the item click call to pass into activity
     * @param position passing the position of the alarm
     * @param hour alarm hour
     * @param mins alarm mins
     */
    fun onAlarmItemClick(position: Int, hour: Int, mins: Int)
}