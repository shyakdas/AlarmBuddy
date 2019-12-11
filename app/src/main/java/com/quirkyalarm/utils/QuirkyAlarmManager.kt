package com.quirkyalarm.utils

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Context.ALARM_SERVICE
import android.content.Intent
import android.os.Build
import com.google.gson.Gson
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import java.util.*

class QuirkyAlarmManager {

    companion object {
        private lateinit var alarmManager: AlarmManager
        private lateinit var pendingIntent: PendingIntent

        fun setAlarmManager(context: Context, alarmModel: AlarmModel) {
            val alarmCalendar = Calendar.getInstance()
            var time: Long
            alarmCalendar.timeInMillis = alarmModel.alarm_time_millis

            alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            intent.action = "com.quirkyalarm.alarm.ACTION_INTENT_ALARM_NOTIFICATION"
            intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
            pendingIntent =
                PendingIntent.getBroadcast(
                    context,
                    101,
                    intent,
                    PendingIntent.FLAG_CANCEL_CURRENT
                )

            val calendar: Calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, alarmCalendar.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, alarmCalendar.get(Calendar.MINUTE))
                set(Calendar.SECOND, alarmCalendar.get(Calendar.SECOND))
            }

            val now = Calendar.getInstance()
            time = if (now.before(calendar)) {
                // it's not 14:00 yet, start today
                calendar.timeInMillis
            } else {
                // start 14:00 tomorrow
                calendar.add(Calendar.DATE, 1)
                calendar.timeInMillis
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    time,
                    pendingIntent
                )
            }
        }

        fun cancelAlarmManager(activity: Activity) {
            alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(activity, AlarmReceiver::class.java)
            pendingIntent =
                PendingIntent.getBroadcast(
                    activity,
                    101,
                    intent,
                    0
                )
            pendingIntent.cancel()
            alarmManager.cancel(pendingIntent)
        }
    }
}