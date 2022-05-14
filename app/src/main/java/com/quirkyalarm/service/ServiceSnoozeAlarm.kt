package com.quirkyalarm.service

import android.app.*
import android.app.AlarmManager.AlarmClockInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.*
import android.os.PowerManager.WakeLock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

class ServiceSnoozeAlarm : Service() {

    private var alarmDetails: Bundle? = null
    private var numberOfTimesTheAlarmhasBeenSnoozed = 0
    private var notificationManager: NotificationManager? = null
    private var snoozeTimer: CountDownTimer? = null
    private var preMatureDeath = false
    private var repeatDays: ArrayList<Int>? = null
    private var wakeLock: WakeLock? = null

    companion object {
        var alarmID = 0
        var isThisServiceRunning = false
        const val NOTIFICATION_ID = 651
        var themeId = -1
    }

    private val broadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ConstantsAndStatics.ACTION_CANCEL_ALARM) {
                dismissAlarm()
            }
        }
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        alarmDetails = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        assert(notificationManager != null)
        startSelfForeground()
        preMatureDeath = true
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "com.quirkyalarm::AlarmSnoozeServiceWakelockTag"
        )
        ConstantsAndStatics.cancelScheduledPeriodicWork(this)
        alarmID = alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)
        themeId = alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_THEME)
        numberOfTimesTheAlarmhasBeenSnoozed =
            intent.extras!!.getInt(ServiceRingAlarm.EXTRA_NO_OF_TIMES_SNOOZED)
        val intentFilter = IntentFilter()
        intentFilter.addAction(ConstantsAndStatics.ACTION_CANCEL_ALARM)
        registerReceiver(broadcastReceiver, intentFilter)
        val myInstance: ServiceSnoozeAlarm = this
        val snoozeTime = ((numberOfTimesTheAlarmhasBeenSnoozed *
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS)) * 60000).toLong()
        wakeLock?.acquire(snoozeTime + 15000)
        snoozeTimer = object : CountDownTimer(snoozeTime, 60000) {
            override fun onTick(millisUntilFinished: Long) {
                Log.e("TAG", "SnoozeMillisUntilFinished==$millisUntilFinished")
                myInstance.startSelfForeground()
            }

            override fun onFinish() {
                Log.e("TAG", "SnoozeOnFinish")
                val intent1: Intent = Intent(myInstance, ServiceRingAlarm::class.java)
                    .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
                    .putExtra(
                        ServiceRingAlarm.EXTRA_NO_OF_TIMES_SNOOZED,
                        numberOfTimesTheAlarmhasBeenSnoozed
                    )
                preMatureDeath = false
                ContextCompat.startForegroundService(myInstance, intent1)
                myInstance.stopSelf()
            }
        }
        snoozeTimer?.start()
        loadRepeatDays()
        return START_NOT_STICKY
    }

    private fun startSelfForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                buildSnoozeNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildSnoozeNotification())
        }
        isThisServiceRunning = true
    }

    /**
     * Reads the repeat days from alarm database.
     *
     *
     * I have received some crash reports from Google Play stating that `NullPointerException` is being thrown in `dismissAlarm()` at the
     * statement `Collections.sort(repeatDays)`. It seems that even if repeat is ON, the repeat days list is null. That is why we are
     * re-reading
     * the repeat days from the database as a temporary fix. For details, see https://github.com/WrichikBasu/ShakeAlarmClock/issues/39
     *
     */
    private fun loadRepeatDays() {
        if (alarmDetails?.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON)!!) {
            val alarmDatabase: QuirkyAlarmDatabase? = QuirkyAlarmDatabase.getAppDatabase(this)
            val thread = Thread {
                repeatDays = ArrayList<Int>(
                    alarmDatabase?.quirkyDao()
                        ?.getAlarmRepeatDays(alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID))
                )
            }
            thread.start()
        } else {
            repeatDays = null
        }
    }

    /**
     * Creates the notification channel.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                NOTIFICATION_ID.toString(), "com.quirkyalarm Notifications",
                importance
            )
            channel.setSound(null, null)
            notificationManager!!.createNotificationChannel(channel)
        }
    }

    /**
     * Builds and returns the notification that can be used with [Service.startForeground].
     *
     * @return The notification that can be used with [Service.startForeground].
     */
    private fun buildSnoozeNotification(): Notification {
        createNotificationChannel()
        val mainIntent = Intent(this, HomeActivity::class.java)
        mainIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pIntent = PendingIntent.getActivity(this, 0, mainIntent, PendingIntent.FLAG_ONE_SHOT)

        val dismissIntent = Intent().setAction(ConstantsAndStatics.ACTION_CANCEL_ALARM)
        val contentPendingIntent =
            PendingIntent.getBroadcast(this, 5017, dismissIntent, PendingIntent.FLAG_UPDATE_CURRENT)

        val builder = NotificationCompat.Builder(this, NOTIFICATION_ID.toString())
            .setContentTitle(getString(R.string.notifContent_snooze))
            .setContentText(getString(R.string.notifContent_snooze))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSmallIcon(R.mipmap.ic_app_logo)
            .setContentIntent(pIntent)
            .addAction(R.drawable.ic_add, "Dismiss", contentPendingIntent)


        val alarmMessage =
            alarmDetails?.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE, null)

        if (alarmMessage.isNullOrBlank()) {
            builder.setContentTitle(getThemeName())
                .setContentText(getSnoozeNotificationDescription())
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(getSnoozeNotificationDescription())
                )
        } else {
            builder.setContentTitle(alarmMessage)
                .setContentText(getSnoozeNotificationDescription())
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(getSnoozeNotificationDescription())
                )
        }
        return builder.build()
    }

    private fun getSnoozeNotificationDescription(): String {
        val alarmHour = alarmDetails?.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR, 0).toString()
        val snoozeTime= alarmDetails?.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS, 0).toString()
        val alarmMin = alarmDetails?.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE, 0).toString()
        val time = alarmHour.plus(":").plus(alarmMin)
        val localTime: LocalTime = LocalTime.parse(time)
        val df = DateTimeFormatter.ofPattern("HH:mm")
        return getString(R.string.notifContent_snooze).plus(" ").plus(df.format(localTime.plusMinutes(snoozeTime.toLong())))
    }

    private fun getThemeName(): String {
        return when (ServiceRingAlarm.themeId) {
            101 -> "Quirky Party"
            102 -> "Workout Ham"
            103 -> "Happy Pengue"
            else -> "Quirky Party"
        }
    }

    /**
     * Dismisses the current alarm, and sets the next alarm if repeat is enabled.
     */
    private fun dismissAlarm() {
        snoozeTimer?.cancel()
        cancelPendingIntent()
        val alarmDatabase: QuirkyAlarmDatabase? = QuirkyAlarmDatabase.getAppDatabase(this)
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val threadToggleAlarm = Thread {
            alarmDatabase?.quirkyDao()?.toggleAlarm(
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID), 0
            )
        }

        // Dismiss the snoozed alarm
        val intent: Intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
            .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
            .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)
        val pendingIntent = alarmDetails?.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)?.let {
            PendingIntent.getBroadcast(
                applicationContext,
                it,
                intent, PendingIntent.FLAG_NO_CREATE
            )
        }
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }

        // If repeat is on, set another alarm. Otherwise toggle alarm state in database.
        if (alarmDetails!!.getBoolean(
                ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON,
                false
            ) && repeatDays != null && repeatDays!!.size > 0
        ) {
            val alarmTime = LocalTime.of(
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
            )
            repeatDays?.sort()
            var alarmDateTime = LocalDateTime.of(LocalDate.now(), alarmTime)
            val dayOfWeek = alarmDateTime.dayOfWeek.value
            for (i in repeatDays!!.indices) {
                if (repeatDays!![i] == dayOfWeek) {
                    if (alarmTime.isAfter(LocalTime.now())) {
                        // Alarm possible today, nothing more to do, break out of loop.
                        break
                    }
                } else if (repeatDays!![i] > dayOfWeek) {
                    // There is a day available in the same week for the alarm to ring; select that day and
                    // break from loop.
                    alarmDateTime = alarmDateTime.with(
                        TemporalAdjusters.next(
                            DayOfWeek.of(
                                repeatDays!![i]
                            )
                        )
                    )
                    break
                }
                if (i == repeatDays!!.size - 1) {
                    // No day possible in this week. Select the first available date from next week.
                    alarmDateTime = alarmDateTime.with(
                        TemporalAdjusters.next(
                            DayOfWeek.of(
                                repeatDays!![0]
                            )
                        )
                    )
                }
            }
            intent.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
            val pendingIntent2 = PendingIntent.getBroadcast(
                this,
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID),
                intent,
                0
            )
            val zonedDateTime =
                ZonedDateTime.of(alarmDateTime.withSecond(0), ZoneId.systemDefault())
            alarmManager.setAlarmClock(
                AlarmClockInfo(
                    zonedDateTime.toEpochSecond() * 1000,
                    pendingIntent2
                ), pendingIntent2
            )
        } else {
            threadToggleAlarm.start()
            try {
                threadToggleAlarm.join()
            } catch (ignored: InterruptedException) {
            }
        }
        ConstantsAndStatics.schedulePeriodicWork(this)
        preMatureDeath = false
        stopForeground(true)
        stopSelf()
    }

    private fun cancelPendingIntent() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent: Intent = Intent(this, AlarmBroadcastReceiver::class.java)
            .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
            .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
        val pendingIntent =
            PendingIntent.getBroadcast(this, alarmID, intent, PendingIntent.FLAG_NO_CREATE)
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (preMatureDeath) {
            dismissAlarm()
        }
        try {
            snoozeTimer!!.cancel()
        } catch (ignored: Exception) {
        }
        wakeLock!!.release()
        unregisterReceiver(broadcastReceiver)
        isThisServiceRunning = false
        alarmID = -1
        notificationManager!!.cancel(NOTIFICATION_ID)
    }
}