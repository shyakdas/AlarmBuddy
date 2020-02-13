package com.quirkyalarm.utils

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Context.ALARM_SERVICE
import android.content.Intent
import android.os.Build
import com.google.gson.Gson
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.services.SnoozeReceiver
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_RECEIVER_ACTION
import java.util.*
import kotlin.collections.ArrayList

class QuirkyAlarmManager {
    private lateinit var alarmManager: AlarmManager
    private lateinit var pendingIntent: PendingIntent
    private var converterUtils = ConverterUtils()

    companion object {

        fun getInstance(): QuirkyAlarmManager {
            return QuirkyAlarmManager()
        }
    }

    fun setAlarmManager(alarmModel: AlarmModel) {
        val alarmCalendar = Calendar.getInstance()
        val time: Long
        alarmCalendar.timeInMillis = alarmModel.alarm_time_millis
        alarmManager = QuirkyAlarmApplication.applicationContext().getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(QuirkyAlarmApplication.applicationContext(), AlarmReceiver::class.java)
        intent.action = ALARM_RECEIVER_ACTION
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(
                QuirkyAlarmApplication.applicationContext(),
                alarmModel.alarm_time_millis.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )

        val calendar: Calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarmCalendar.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, alarmCalendar.get(Calendar.MINUTE))
        }

        val now = Calendar.getInstance()
        time = if (now.before(calendar)) {
            calendar.timeInMillis
        } else {
            calendar.add(Calendar.DATE, 1)
            calendar.timeInMillis
        }

        val selectedRepeatDays = ArrayList<Int>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) {
                selectedRepeatDays.add(1)
            }
        }

        if (selectedRepeatDays.isNotEmpty()) {
            setRepeatAlarm(time)
        } else {
            setNonRepeatAlarm(time)
        }
    }

    private fun setRepeatAlarm(time: Long) {
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            time,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun setNonRepeatAlarm(time: Long) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT -> {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
            else -> {
                alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
        }
    }

    fun setAlarmManagerForSnooze(context: Context?, alarmModel: AlarmModel?) {
        val alarmCalendar = Calendar.getInstance()
        val time: Long
        val alarmTime = (alarmModel!!.snoozeTime * 60 * 1000) + System.currentTimeMillis()
        alarmCalendar.timeInMillis = alarmTime
        alarmManager = context?.getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SnoozeReceiver::class.java)
        intent.action = ALARM_RECEIVER_ACTION
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(
                context,
                alarmModel.alarm_time_millis.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )

        val calendar: Calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarmCalendar.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, alarmCalendar.get(Calendar.MINUTE))
        }
        time = calendar.timeInMillis

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT -> {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
            else -> {
                alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent)
            }
        }
    }

    fun cancelSnoozeAlarmManager(activity: Activity,alarmModel: AlarmModel){
        alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(activity, SnoozeReceiver::class.java)
        intent.action = ALARM_RECEIVER_ACTION
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(
                activity,
                alarmModel.alarm_time_millis.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        pendingIntent.cancel()
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAlarmManager(activity: Activity, alarmModel: AlarmModel) {
        alarmManager = activity.getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(activity, AlarmReceiver::class.java)
        intent.action = ALARM_RECEIVER_ACTION
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(
                activity,
                alarmModel.alarm_time_millis.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        pendingIntent.cancel()
        alarmManager.cancel(pendingIntent)
    }
}