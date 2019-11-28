package com.quirkyalarm.utils

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context.ALARM_SERVICE
import android.content.Intent
import android.os.Build
import com.google.gson.Gson
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.AlarmReceiver
import java.util.*

class QuirkyAlarmManager {

    companion object {
        private lateinit var alarmManager: AlarmManager
        private lateinit var pendingIntent: PendingIntent

        fun setAlarmManager(activity: Activity, alarmModel: AlarmModel) {
            val alarmCalendar = Calendar.getInstance()
            alarmCalendar.timeInMillis = alarmModel.alarm_time_millis
            var time: Long
            time = (alarmCalendar.timeInMillis - (alarmCalendar.timeInMillis % 60000))
            if (System.currentTimeMillis() > time) {

                if (alarmCalendar.get(Calendar.AM_PM) == 0) {
                    time += (1000 * 60 * 60 * 12)
                } else {
                    time + (1000 * 60 * 60 * 24)
                }
            }

            alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(activity, AlarmReceiver::class.java)
            intent.action = "com.quirkyalarm.alarm.ACTION_INTENT_ALARM_NOTIFICATION"
            intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, Gson().toJson(alarmModel))
            pendingIntent =
                PendingIntent.getBroadcast(activity, alarmModel.alarm_time_millis.hashCode(), intent, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
        }

        fun cancelAlarmManager(activity: Activity, alarmModel: AlarmModel) {
            alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(activity, AlarmReceiver::class.java)
            pendingIntent =
                PendingIntent.getBroadcast(activity, alarmModel.alarm_time_millis.hashCode(), intent, 0)
            pendingIntent.cancel()
            alarmManager.cancel(pendingIntent)
        }
    }
}