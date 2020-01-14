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
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_RECEIVER_ACTION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRIDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MONDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SATURDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SUNDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THURSDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WEDNESDAY
import java.util.*

class QuirkyAlarmManager {

    companion object {
        private lateinit var alarmManager: AlarmManager
        private lateinit var pendingIntent: PendingIntent
        private var converterUtils = ConverterUtils()

        fun setAlarmManager(context: Context, alarmModel: AlarmModel) {
            val list = converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays)
            list?.forEach { repeatModel ->
                if (repeatModel.isSelected) {
                    initAlarm(context, alarmModel, repeatModel)
                }
            }
        }

        private fun initAlarm(context: Context, alarmModel: AlarmModel, repeatModel: RepeatModel) {

            when (repeatModel.days) {
                MONDAY -> {
                    scheduleAlarm(context, alarmModel, 2)
                }

                TUESDAY -> {
                    scheduleAlarm(context, alarmModel, 3)
                }

                WEDNESDAY -> {
                    scheduleAlarm(context, alarmModel, 4)
                }

                THURSDAY -> {
                    scheduleAlarm(context, alarmModel, 5)
                }

                FRIDAY -> {
                    scheduleAlarm(context, alarmModel, 6)
                }

                SATURDAY -> {
                    scheduleAlarm(context, alarmModel, 7)
                }

                SUNDAY -> {
                    scheduleAlarm(context, alarmModel, 1)
                }
            }
        }

        private fun scheduleAlarm(context: Context, alarmModel: AlarmModel, weekOfDays: Int) {
            val alarmCalendar = Calendar.getInstance()
            val time: Long
            alarmCalendar.timeInMillis = alarmModel.alarm_time_millis
            alarmCalendar.set(Calendar.DAY_OF_WEEK, weekOfDays)

            alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            intent.action = ALARM_RECEIVER_ACTION
            intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
            pendingIntent =
                PendingIntent.getBroadcast(
                    context,
                    103,
                    intent,
                    PendingIntent.FLAG_CANCEL_CURRENT
                )

            val calendar: Calendar = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, alarmCalendar.get(Calendar.DAY_OF_WEEK))
                set(Calendar.HOUR_OF_DAY, alarmCalendar.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, alarmCalendar.get(Calendar.MINUTE))
                set(Calendar.SECOND, alarmCalendar.get(Calendar.SECOND))
            }

            val now = Calendar.getInstance()
            time = if (now.before(calendar)) {
                calendar.timeInMillis
            } else {
                calendar.add(Calendar.DATE, 1)
                calendar.timeInMillis
            }

            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        time,
                        pendingIntent
                    )
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT -> {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
                }
                else -> {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent)
                }
            }
        }

        fun cancelAlarmManager(activity: Activity, alarmModel: AlarmModel) {
            alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
            val intent = Intent(activity, AlarmReceiver::class.java)
            pendingIntent =
                PendingIntent.getBroadcast(
                    activity,
                    alarmModel.alarm_time_millis.hashCode(),
                    intent,
                    0
                )
            pendingIntent.cancel()
            alarmManager.cancel(pendingIntent)
        }
    }
}