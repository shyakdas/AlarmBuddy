package com.quirkyalarm.listener

import com.quirkyalarm.model.AlarmModel

interface AlarmListener {

    fun onAlarmToogle(alarmModel: AlarmModel, alarmStatus: Boolean)
}