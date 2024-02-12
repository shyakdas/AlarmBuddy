package com.quirkyalarm.worker

import android.app.AlarmManager
import android.app.AlarmManager.AlarmClockInfo
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.service.ServiceRingAlarm
import com.quirkyalarm.service.ServiceSnoozeAlarm
import com.quirkyalarm.utils.ConstantsAndStatics
import java.time.*
import java.util.*
import java.util.concurrent.atomic.AtomicReference

class WorkerActivateAlarms(var context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    private var stopExecuting = false

    override fun doWork(): Result {
        stopExecuting = false
        return if (ServiceRingAlarm.isThisServiceRunning || ServiceSnoozeAlarm.isThisServiceRunning) {
            // This will called to stop the thread and not execute further
            Result.failure()
        } else {
            activateAlarmsIfInactive()
        }
    }

    /**
     * Activates the alarms that are ON, but inactive because [AlarmManager] has cancelled them for no reason.
     */
    private fun activateAlarmsIfInactive(): Result {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarmDatabase: QuirkyAlarmDatabase? = QuirkyAlarmDatabase.getAppDatabase(context)
        val list: List<AlarmModel> = alarmDatabase?.quirkyDao()?.getActiveAlarms()!!
        if (list.isNotEmpty()) {
            for (alarmEntity in list) {
                val repeatDaysAtomic = AtomicReference<ArrayList<Int>>()
                alarmDatabase.quirkyDao().getAlarmRepeatDays(alarmEntity.alarmID)
                val repeatDays = repeatDaysAtomic.get()
                val intent = Intent(
                    context.applicationContext,
                    AlarmBroadcastReceiver::class.java
                )
                intent.action = ConstantsAndStatics.ACTION_DELIVER_ALARM
                intent.flags = Intent.FLAG_RECEIVER_FOREGROUND
                val data: Bundle = alarmEntity.alarmDetailsInABundle
                data.putIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS, repeatDays)
                intent.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, data)
                val pendingIntent = PendingIntent.getBroadcast(
                    context.applicationContext,
                    alarmEntity.alarmID,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent == null) {
                    val alarmDateTime: LocalDateTime = ConstantsAndStatics.getAlarmDateTime(
                        LocalDate.of(
                            alarmEntity.alarmYear, alarmEntity.alarmMonth,
                            alarmEntity.alarmDay
                        ),
                        LocalTime.of(alarmEntity.alarmHour, alarmEntity.alarmMinutes),
                        alarmEntity.isRepeatOn,
                        repeatDays
                    )
                    val zonedDateTime = ZonedDateTime.of(alarmDateTime, ZoneId.systemDefault())
                    val pendingIntent1 = PendingIntent.getBroadcast(
                        context.applicationContext,
                        alarmEntity.alarmID,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setAlarmClock(
                        AlarmClockInfo(
                            zonedDateTime.toEpochSecond() * 1000,
                            pendingIntent1
                        ), pendingIntent1
                    )
                }
                if (stopExecuting && !isStopped || ServiceRingAlarm.isThisServiceRunning || ServiceSnoozeAlarm.isThisServiceRunning) {
                    return Result.failure()
                }
            }
        }
        return Result.success()
    }

    override fun onStopped() {
        super.onStopped()
        stopExecuting = true
    }
}
