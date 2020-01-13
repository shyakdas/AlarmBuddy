package com.quirkyalarm.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.WakeLocker


class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, p1: Intent?) {
        Log.e("TAG", "onReceive==${p1?.action}")
        if (p1?.action.equals(QuirkyAlarmConstant.ALARM_RECEIVER_ACTION)) {
            context?.let { WakeLocker.acquire(it) }
            val alarmModel = p1?.getStringExtra(ALARM_KEY)
            val intent = Intent(context, AlarmService::class.java)
            intent.putExtra(ALARM_KEY, alarmModel)
            AlarmService.enqueueWork(context, intent)
        }
    }
}