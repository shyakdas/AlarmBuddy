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
}