package com.quirkyalarm.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_SNOOZE
import com.quirkyalarm.utils.WakeLocker

class SnoozeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, p1: Intent?) {
        if (p1?.action.equals(QuirkyAlarmConstant.ALARM_RECEIVER_ACTION)) {
            WakeLocker.acquire(context)
            val alarmModel = p1?.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
            startNotificationService(context, alarmModel)
        }

        if (p1?.getBooleanExtra(NOTIFICATION_SNOOZE, false) as Boolean) {
            Toast.makeText(context, "", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startNotificationService(context: Context?, alarmModel: String?) {
        val intent = Intent(context, AlarmService::class.java)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        AlarmService.enqueueWork(context, intent)
    }
}