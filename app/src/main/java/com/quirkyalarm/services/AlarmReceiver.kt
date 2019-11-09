package com.quirkyalarm.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY


class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, p1: Intent?) {
        val alarmModel = p1?.getStringExtra(ALARM_KEY)
        val intent = Intent(context, AlarmService::class.java)
        intent.putExtra(ALARM_KEY, alarmModel)
        AlarmService.enqueueWork(context, intent)
    }
}