package com.quirkyalarm.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRIDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MONDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SATURDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SUNDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THURSDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WEDNESDAY
import com.quirkyalarm.utils.WakeLocker
import java.util.*


class AlarmReceiver : BroadcastReceiver() {
    private val converterUtils = ConverterUtils()
    private val selectedRepeatDays = ArrayList<Int>()

    override fun onReceive(context: Context?, p1: Intent?) {
        if (p1?.action.equals(QuirkyAlarmConstant.ALARM_RECEIVER_ACTION)) {
            WakeLocker.acquire(context)
            val alarmModel = p1?.getStringExtra(ALARM_KEY)
            val alarmData: AlarmModel = Gson().fromJson(alarmModel, AlarmModel::class.java)
            val alarmRepeatDaysArrayList =
                converterUtils.jsonToRepeatItemList(alarmData.mAlarmRepeatDays)

            val calendar = Calendar.getInstance()
            calendar.timeInMillis = alarmData.alarm_time_millis
            val hours = calendar.get(Calendar.HOUR_OF_DAY)
            val min = calendar.get(Calendar.MINUTE)

            val systemCalendar: Calendar = Calendar.getInstance()
            val systemHours = systemCalendar.get(Calendar.HOUR_OF_DAY)
            val systemMin = systemCalendar.get(Calendar.MINUTE)
            val systemDay = systemCalendar.get(Calendar.DAY_OF_WEEK)
            val isMinute = isExactMin(min, systemMin)

            alarmRepeatDaysArrayList?.forEach {
                if (it.isSelected) {
                    selectedRepeatDays.add(1)
                    if (weekOfDays(it) == systemDay && hours == systemHours && isMinute) {
                        startNotificationService(context, alarmModel)
                    }
                }
            }

            if (selectedRepeatDays.isEmpty()) {
                if (hours == systemHours && isMinute) {
                    startNotificationService(context, alarmModel)
                }
            }
        }
    }

    private fun isExactMin(min: Int, systemMin: Int): Boolean {
        return when {
            min == systemMin -> true
            min + 1 == systemMin -> true
            min + 2 == systemMin -> true
            min + 3 == systemMin -> true
            min + 4 == systemMin -> true
            min + 5 == systemMin -> true
            else -> false
        }
    }

    private fun startNotificationService(context: Context?, alarmModel: String?) {
        val serviceIntent = Intent(context, AlarmTriggerService::class.java)
        serviceIntent.putExtra("TRIGGER_ALARM", true)
        serviceIntent.putExtra(ALARM_KEY, alarmModel)
        if (selectedRepeatDays.isEmpty()) {
            serviceIntent.putExtra("IS_REPEAT", false)
        } else {
            serviceIntent.putExtra("IS_REPEAT", false)
        }
        context?.startService(serviceIntent)
    }

    private fun weekOfDays(repeatModel: RepeatModel): Int {
        when (repeatModel.days) {
            SUNDAY -> return 1
            MONDAY -> return 2
            TUESDAY -> return 3
            WEDNESDAY -> return 4
            THURSDAY -> return 5
            FRIDAY -> return 6
            SATURDAY -> return 7
        }
        return 1
    }
}