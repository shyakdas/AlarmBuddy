package com.quirkyalarm.service

import android.app.*
import android.app.AlarmManager.AlarmClockInfo
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.text.format.DateFormat
import androidx.core.app.NotificationCompat
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.*
import java.util.concurrent.atomic.AtomicReference
import com.quirkyalarm.R

class ServiceUpdateAlarm : Service() {
    private var alarmDatabase: QuirkyAlarmDatabase? = null

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification())
        }
        isThisServiceRunning = true
        ConstantsAndStatics.cancelScheduledPeriodicWork(this)
        alarmDatabase = QuirkyAlarmDatabase.getAppDatabase(this)
        val alarmEntityArrayList: ArrayList<AlarmModel> = activeAlarms
        if (alarmEntityArrayList.size > 0) {
            cancelActiveAlarms(alarmEntityArrayList)
            activateAlarms(alarmEntityArrayList)
        }
        stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isThisServiceRunning = false
        ConstantsAndStatics.schedulePeriodicWork(this)
    }

    /**
     * Creates a notification channel.
     *
     * @param NOTIFICATION_ID The ID of the notification channel.
     */
    private fun createNotificationChannel(NOTIFICATION_ID: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                NOTIFICATION_ID.toString(),
                "in.basulabs.shakealarmclock Notification", importance
            )
            val notificationManager =
                (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Creates a notification that can be shown when the alarm is ringing. Has a full screen intent to [NotificationActivity::]. The content intent points to
     * [HomeActivity].
     *
     * @return A [Notification] that can be used with [.startForeground] or displayed with [NotificationManager.notify].
     */
    private fun buildNotification(): Notification {
        createNotificationChannel(NOTIFICATION_ID)
        val contentIntent = Intent(this, HomeActivity::class.java)
        contentIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        contentIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val contentPendingIntent =
            PendingIntent.getActivity(this, 5701, contentIntent, PendingIntent.FLAG_UPDATE_CURRENT)
        val builder = NotificationCompat.Builder(this, NOTIFICATION_ID.toString())
            .setContentTitle(resources.getString(R.string.app_name))
            .setContentText(resources.getString(R.string.updateAlarm_notifMessage))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setSmallIcon(R.mipmap.ic_app_logo)
            .setContentIntent(contentPendingIntent)
        return builder.build()
    }

    /**
     * Get a list of all the active alarms.
     *
     * @return An [ArrayList] of [AlarmModel] type containing the data of the active alarms.
     */
    private val activeAlarms: ArrayList<AlarmModel>
        get() {
            val alarmEntityArrayList: AtomicReference<ArrayList<AlarmModel>> =
                AtomicReference<ArrayList<AlarmModel>>(
                    ArrayList<AlarmModel>()
                )
            val thread = Thread {
                alarmEntityArrayList.set(
                    ArrayList<AlarmModel>(alarmDatabase?.quirkyDao()?.getActiveAlarms())
                )
            }
            thread.start()
            try {
                thread.join()
            } catch (ignored: InterruptedException) {
            }
            return alarmEntityArrayList.get()
        }

    /**
     * Dismiss all the active alarms.
     *
     * @param alarmEntityArrayList The list of active alarms. Not null.
     */
    private fun cancelActiveAlarms(alarmEntityArrayList: ArrayList<AlarmModel>) {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        for (alarmEntity in alarmEntityArrayList) {
            ConstantsAndStatics.killServices(this, alarmEntity.alarmID)
            val intent = Intent(this, AlarmBroadcastReceiver::class.java)
            intent.action = ConstantsAndStatics.ACTION_DELIVER_ALARM
            intent.flags = Intent.FLAG_RECEIVER_FOREGROUND
            val pendingIntent = PendingIntent.getBroadcast(
                this,
                alarmEntity.alarmID,
                intent,
                PendingIntent.FLAG_NO_CREATE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }

    /**
     * Get the list of repeat days for a particular alarm.
     *
     * @param alarmID The unique alarm ID.
     *
     * @return An [ArrayList] of integers for the days in which the alarm is repeated. The day numbers follow the [DayOfWeek] enum.
     */
    private fun getRepeatDays(alarmID: Int): ArrayList<Int>? {
        val repeatDays = AtomicReference<ArrayList<Int>>()
        val thread = Thread {
            repeatDays.set(
                ArrayList<Int>(
                    alarmDatabase?.quirkyDao()?.getAlarmRepeatDays(alarmID)
                )
            )
        }
        thread.start()
        try {
            thread.join()
        } catch (ignored: InterruptedException) {
        }
        return repeatDays.get()
    }

    /**
     * Activates the alarms that are switched on, if possibe.
     *
     *
     * If repeat is ON for an alarm, then the alarm is set as usual. If, however, repeat is OFF, then it is first checked whether the time is reachable or not.
     * If reachable, the alarm is set, otherwise the alarm is switched off in the database and a notification is posted using [ ][.postAlarmMissedNotification].
     *
     *
     * @param alarmEntityArrayList The list of active alarms.
     */
    private fun activateAlarms(alarmEntityArrayList: ArrayList<AlarmModel>) {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        for (alarmEntity in alarmEntityArrayList) {
            val repeatDays = getRepeatDays(alarmEntity.alarmID)
            var alarmDateTime: LocalDateTime?
            val alarmDate: LocalDate =
                LocalDate.of(alarmEntity.alarmYear, alarmEntity.alarmMonth, alarmEntity.alarmDay)
            val alarmTime = LocalTime.of(alarmEntity.alarmHour, alarmEntity.alarmMinutes)
            if (alarmEntity.isRepeatOn && repeatDays != null && repeatDays.size > 0) {

                // If repeat is ON, set the alarm as we normally would.
                repeatDays.sort()
                alarmDateTime = LocalDateTime.of(LocalDate.now(), alarmTime)
                val dayOfWeek = alarmDateTime.dayOfWeek.value
                for (i in repeatDays.indices) {
                    if (repeatDays[i] == dayOfWeek) {
                        if (alarmTime.isAfter(LocalTime.now())) {
                            // Alarm possible today, nothing more to do, break out of loop.
                            break
                        }
                    } else if (repeatDays[i] > dayOfWeek) {
                        /////////////////////////////////////////////////////////////////////////
                        // There is a day available in the same week for the alarm to ring;
                        // select that day and break from loop.
                        ////////////////////////////////////////////////////////////////////////
                        alarmDateTime = alarmDateTime!!.with(
                            TemporalAdjusters.next(
                                DayOfWeek.of(
                                    repeatDays[i]
                                )
                            )
                        )
                        break
                    }
                    if (i == repeatDays.size - 1) {
                        // No day possible in this week. Select the first available date from next week.
                        alarmDateTime = alarmDateTime!!.with(
                            TemporalAdjusters.next(
                                DayOfWeek.of(
                                    repeatDays[0]
                                )
                            )
                        )
                    }
                }
            } else {

                // If repeat is OFF, first check whether the alarm time is reachable. If yes, then set the alarm, otherwise ignore this alarm and
                // switch it off in the database.
                alarmDateTime = LocalDateTime.of(alarmDate, alarmTime)
                if (!alarmDateTime.isAfter(LocalDateTime.now())) {
                    alarmDateTime = null
                }
            }
            if (alarmDateTime != null) {
                val intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
                intent.action = ConstantsAndStatics.ACTION_DELIVER_ALARM
                intent.flags = Intent.FLAG_RECEIVER_FOREGROUND
                val data: Bundle = alarmEntity.alarmDetailsInABundle
                data.putIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS, repeatDays)
                intent.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, data)
                val pendingIntent =
                    PendingIntent.getBroadcast(applicationContext, alarmEntity.alarmID, intent, 0)
                val zonedDateTime = ZonedDateTime.of(alarmDateTime, ZoneId.systemDefault())
                alarmManager.setAlarmClock(
                    AlarmClockInfo(
                        zonedDateTime.toEpochSecond() * 1000,
                        pendingIntent
                    ), pendingIntent
                )
            } else {
                val thread = Thread {
                    alarmDatabase?.quirkyDao()?.toggleAlarm(alarmEntity.alarmID, 0)
                }
                thread.start()
                try {
                    thread.join()
                } catch (ignored: InterruptedException) {
                }
                postAlarmMissedNotification(alarmEntity.alarmID, alarmTime)
            }
        }
    }

    /**
     * Posts a notification informing the user that an alarm has been missed.
     *
     * @param alarmID The unique alarm ID — will be used as notification ID.
     * @param alarmTime The alarm time.
     */
    private fun postAlarmMissedNotification(alarmID: Int, alarmTime: LocalTime) {
        createNotificationChannel(alarmID)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val formatter: DateTimeFormatter = if (!DateFormat.is24HourFormat(this)) {
            DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())
        } else {
            DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        }
        val builder = NotificationCompat.Builder(this, alarmID.toString())
            .setContentTitle(resources.getString(R.string.updateAlarm_alarmMissedTitle))
            .setContentText(
                getString(
                    R.string.updateAlarm_alarmMissedText,
                    alarmTime.format(formatter)
                )
            )
            .setSmallIcon(R.mipmap.ic_app_logo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setDefaults(Notification.DEFAULT_SOUND)
            .setAutoCancel(true)
            .setOngoing(false)
        notificationManager.notify(alarmID, builder.build())
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    companion object {
        private const val NOTIFICATION_ID = 903
        var isThisServiceRunning = false
    }
}
