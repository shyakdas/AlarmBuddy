package com.quirkyalarm.utils

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.quirkyalarm.service.ServiceRingAlarm
import com.quirkyalarm.service.ServiceSnoozeAlarm
import com.quirkyalarm.worker.WorkerActivateAlarms
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * A class containing all the constants required by this app.
 */
internal object ConstantsAndStatics {
    /**
     * Bundle key for the Bundle that is passed with intent from [Activity_AlarmDetails] to [Activity_AlarmsList] containing the data set by the
     * user.
     */
    const val BUNDLE_KEY_ALARM_DETAILS = "in.basulabs.shakealarmclock.ALARM_DETAILS_BUNDLE"

    /**
     * Bundle key for the alarm hour. The value is an integer.
     */
    const val BUNDLE_KEY_ALARM_HOUR = "in.basulabs.shakealarmclock.ALARM_HOUR"

    /**
     * Bundle key for the alarm minute. The value is an integer.
     */
    const val BUNDLE_KEY_ALARM_MINUTE = "in.basulabs.shakealarmclock.ALARM_MINUTES"

    /**
     * Bundle key for the alarm type. The value is one of [.ALARM_TYPE_SOUND_ONLY], [.ALARM_TYPE_VIBRATE_ONLY] or [ ][.ALARM_TYPE_SOUND_AND_VIBRATE].
     */
    const val BUNDLE_KEY_ALARM_TYPE = "in.basulabs.shakealarmclock.ALARM_TYPE"

    /**
     * Bundle key for the alarm volume. The value is an integer.
     */
    const val BUNDLE_KEY_ALARM_VOLUME = "in.basulabs.shakealarmclock.ALARM_VOLUME"

    /**
     * Bundle key for the alarm snooze interval. The value is an integer.
     */
    const val BUNDLE_KEY_SNOOZE_TIME_IN_MINS = "in.basulabs.shakealarmclock.SNOOZE_TIME_IN_MINS"

    /**
     * Bundle key for the number of times the alarm should snooze itself. The value is an integer.
     */
    const val BUNDLE_KEY_SNOOZE_FREQUENCY = "in.basulabs.shakealarmclock.SNOOZE_FREQUENCY"

    /**
     * Bundle key denoting whether repeat is on or off. Value is boolean.
     */
    const val BUNDLE_KEY_IS_REPEAT_ON = "in.basulabs.shakealarmclock.IS_REPEAT_ON"

    /**
     * Bundle key denoting whether snooze is on or off. Value is boolean.
     */
    const val BUNDLE_KEY_IS_SNOOZE_ON = "in.basulabs.shakealarmclock.IS_SNOOZE_ON"

    /**
     * Bundle key denoting whether alarm is on or off. Value is boolean.
     */
    const val BUNDLE_KEY_IS_ALARM_ON = "in.basulabs.shakealarmclock.IS_ALARM_ON"

    /**
     * Bundle key for the alarm repeat days. The value is an ArrayList of Integer type. Monday is 1 and Sunday is 7.
     */
    const val BUNDLE_KEY_REPEAT_DAYS = "in.basulabs.shakealarmclock.REPEAT_DAYS"

    /**
     * Denotes that the alarm type will be "Sound".
     */
    const val ALARM_TYPE_SOUND_ONLY = 0

    /**
     * Denotes that the alarm type will be "Vibrate".
     */
    const val ALARM_TYPE_VIBRATE_ONLY = 1

    /**
     * Denotes that the alarm type will be "Sound and vibrate".
     */
    const val ALARM_TYPE_SOUND_AND_VIBRATE = 2

    /**
     * Intent action to be sent to broadcast receiver for sounding alarm.
     */
    const val ACTION_DELIVER_ALARM = "in.basulabs.shakealarmclock.DELIVER_ALARM"

    /**
     * The day on which the alarm is supposed to ring.
     */
    const val BUNDLE_KEY_ALARM_DAY = "in.basulabs.shakealarmclock.ALARM_DAY"

    /**
     * The month in which the alarm will ring.
     */
    const val BUNDLE_KEY_ALARM_MONTH = "in.basulabs.shakealarmclock.ALARM_MONTH"

    /**
     * The year in which the alarm will ring.
     */
    const val BUNDLE_KEY_ALARM_YEAR = "in.basulabs.shakealarmclock.ALARM_YEAR"

    /**
     * Bundle key for the personalised alarm message.
     */
    const val BUNDLE_KEY_ALARM_MESSAGE = "in.basulabs.shakealarmclock.ALARM_MESSAGE"

    /**
     * Bundle key for Uri of the alarm tone.
     */
    const val BUNDLE_KEY_ALARM_TONE_URI = "in.basulabs.shakealarmclock.ALARM_TONE_URI"

    /**
     * Bundle key: Indicates whether the user has explicitly chosen a date for that alarm.
     */
    const val BUNDLE_KEY_HAS_USER_CHOSEN_DATE = "in.basulabs.shakealarmclock.HAS_USER_CHOSEN_DATE"

    /**
     * Intent action delivered to [android.content.BroadcastReceiver] in [Service_RingAlarm] instructing it to snooze the alarm.
     */
    const val ACTION_SNOOZE_ALARM = "in.basulabs.shakealarmclock.SNOOZE_ALARM"

    /**
     * Intent action delivered to [android.content.BroadcastReceiver] in [Service_RingAlarm] instructing it to cancel the alarm.
     */
    const val ACTION_CANCEL_ALARM = "in.basulabs.shakealarmclock.CANCEL_ALARM"

    /**
     * The name of the [android.content.SharedPreferences] file for this app.
     */
    const val SHARED_PREF_FILE_NAME = "in.basulabs.shakealarmclock.SHARED_PREF_FILE"

    /**
     * Intent action indicating that [Activity_AlarmDetails] should prepare for a new alarm.
     */
    const val ACTION_NEW_ALARM = "in.basulabs.shakealarmclock.ACTION_NEW_ALARM"

    /**
     * Intent action indicating that [Activity_AlarmDetails] should show the details of an old alarm.
     */
    const val ACTION_EXISTING_ALARM = "in.basulabs.shakealarmclock.ACTION_EXISTING_ALARM"

    /**
     * Intent action indicating that a new alarm is being requested to be created from a direct intent to the app rather than the user clicking on the "Add"
     * button.
     */
    const val ACTION_NEW_ALARM_FROM_INTENT =
        "in.basulabs.shakealarmclock.ACTION_NEW_ALARM_FROM_INTENT"

    /**
     * Indicates whether [Activity_RingtonePicker] should play the ringtone when the user clicks on a [android.widget.RadioButton]. Default: `true`.
     */
    const val EXTRA_PLAY_RINGTONE = "in.basulabs.shakealarmclock.EXTRA_PLAY_RINGTONE"

    /**
     * Bundle key for the old alarm hour.
     *
     * This is passed from [Activity_AlarmDetails] to
     * [Activity_AlarmsList] if the user saves the edits made to an existing alarm. Using this and [.BUNDLE_KEY_OLD_ALARM_MINUTE], [ ] deletes the old alarm and adds/activates the new alarm.
     *
     *
     * @see .BUNDLE_KEY_OLD_ALARM_MINUTE
     */
    const val BUNDLE_KEY_OLD_ALARM_HOUR = "in.basulabs.shakealarmclock.OLD_ALARM_HOUR"

    /**
     * Bundle key for the old alarm minute.
     *
     * This is passed from [Activity_AlarmDetails] to
     * [Activity_AlarmsList] if the user saves the edits made to an existing alarm. Using this and [.BUNDLE_KEY_OLD_ALARM_HOUR], [ ] deletes the old alarm and adds/activates the new alarm.
     *
     *
     * @see .BUNDLE_KEY_OLD_ALARM_HOUR
     */
    const val BUNDLE_KEY_OLD_ALARM_MINUTE = "in.basulabs.shakealarmclock.OLD_ALARM_MINUTE"

    /**
     * Bundle key for the alarm ID.
     */
    const val BUNDLE_KEY_ALARM_ID = "in.basulabs.shakealarmclock.OLD_ALARM_ID"

    /**
     * Broadcast action: [Activity_RingAlarm] should now be destroyed.
     */
    const val ACTION_DESTROY_RING_ALARM_ACTIVITY =
        "in.basulabs.shakealarmclock.DESTROY_RING_ALARM_ACTIVITY"

    /**
     * [android.content.SharedPreferences] key indicating whether the read storage permission was asked before. This is used to determine if the user had
     * chosen "Don't ask again" before denying the permission. The value is `boolean`.
     */
    const val SHARED_PREF_KEY_PERMISSION_WAS_ASKED_BEFORE =
        "in.basulabs.shakealarmclock.PERMISSION_WAS_ASKED_BEFORE"

    /**
     * [android.content.SharedPreferences] key to store the default shake operation. Can be either [.DISMISS] or [.SNOOZE].
     */
    const val SHARED_PREF_KEY_DEFAULT_SHAKE_OPERATION =
        "in.basulabs.shakealarmclock.DEFAULT_SHAKE_OPERATION"

    /**
     * [android.content.SharedPreferences] key to store the default power button operation. Can be either [.DISMISS] or [.SNOOZE].
     */
    const val SHARED_PREF_KEY_DEFAULT_POWER_BTN_OPERATION =
        "in.basulabs.shakealarmclock.DEFAULT_POWER_BTN_OPERATION"

    /**
     * [android.content.SharedPreferences] key to store the sensitivity of the shake detector. The data type is `float`.
     */
    const val SHARED_PREF_KEY_SHAKE_SENSITIVITY = "in.basulabs.shakealarmclock.SHAKE_SENSITIVITY"

    /**
     * [android.content.SharedPreferences] key indicating whether [AlertDialog_BatteryOptimizations] should be shown in
     * [Activity_AlarmsList]. Data type is `boolean`.
     */
    const val SHARED_PREF_KEY_SHOW_BATTERY_OPTIM_DIALOG =
        "in.basulabs.shakealarmclock.SHOW_BATTERY_OPTIM_DIALOG"

    /**
     * The default sensitivity of the shake detector.
     */
    const val DEFAULT_SHAKE_SENSITIVITY = 3.2f

    /**
     * Indicates that the ringing alarm should be snoozed.
     */
    const val SNOOZE = 0

    /**
     * Indicates that the ringing alarm should be dismissed completely.
     */
    const val DISMISS = 1
    const val DO_NOTHING = 2

    /**
     * [android.content.SharedPreferences] key to store the default snooze state. The value is `boolean`.
     */
    const val SHARED_PREF_KEY_DEFAULT_SNOOZE_IS_ON =
        "in.basulabs.shakealarmclock.DEFAULT_SNOOZE_STATE"

    /**
     * [android.content.SharedPreferences] key to store the default snooze interval in minutes.
     */
    const val SHARED_PREF_KEY_DEFAULT_SNOOZE_INTERVAL =
        "in.basulabs.shakealarmclock.DEFAULT_SNOOZE_INTERVAL"

    /**
     * [android.content.SharedPreferences] key to store the default snooze frequency, i.e. the number of times the alarm will ring before being cancelled
     * automatically.
     */
    const val SHARED_PREF_KEY_DEFAULT_SNOOZE_FREQ =
        "in.basulabs.shakealarmclock.DEFAULT_SNOOZE_FREQUENCY"

    /**
     * [android.content.SharedPreferences] key to store the default alarm tone Uri. If the file is unavailable, it will be replaced by the default alarm
     * tone during runtime. The value is `String`; should be converted to Uri using [android.net.Uri.parse].
     */
    const val SHARED_PREF_KEY_DEFAULT_ALARM_TONE_URI =
        "in.basulabs.shakealarmclock.DEFAULT_ALARM_TONE_URI"

    /**
     * [android.content.SharedPreferences] key to store the default alarm volume.
     */
    const val SHARED_PREF_KEY_DEFAULT_ALARM_VOLUME =
        "in.basulabs.shakealarmclock.DEFAULT_ALARM_VOLUME"

    /**
     * The app will set its theme according to time. From 10:00 PM to 6:00 AM, the theme will be dark, and light otherwise.
     */
    const val THEME_AUTO_TIME = 0

    /**
     * Indicates that the theme of the app should be light. Corresponds to [androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO].
     */
    const val THEME_LIGHT = 1

    /**
     * Indicates that the theme of the app should be light. Corresponds to [androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES].
     */
    const val THEME_DARK = 2

    /**
     * Indicates that the theme of the app should be light. Corresponds to [androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM]. Available
     * only on Android Q+.
     */
    const val THEME_SYSTEM = 3

    /**
     * [android.content.SharedPreferences] key to store the current theme. Can only have the values [.THEME_AUTO_TIME], [.THEME_LIGHT], [ ][.THEME_DARK] or [.THEME_SYSTEM].
     */
    const val SHARED_PREF_KEY_THEME = "in.basulabs.shakealarmclock.THEME"

    /**
     * [android.content.SharedPreferences] key indicating whether a new alarm tone chosen by the user should be set as the default tone for future
     * alarms. Data type: `boolean`.
     */
    const val SHARED_PREF_KEY_AUTO_SET_TONE = "in.basulabs.shakealarmclock.AUTO_SET_TONE"

    /**
     * Unique name for work.
     */
    const val WORK_NAME_ACTIVATE_ALARMS = "in.basulabs.WORK_ACTIVATE_ALARMS"
    //---------------------------------------------------------------------------------------------------------
    /**
     * Creates a [PeriodicWorkRequest] and enqueues a unique work using [WorkManager.enqueueUniquePeriodicWork].
     *
     * @param context The [Context] that is scheduling the work.
     */
    fun schedulePeriodicWork(context: Context?) {
        try {
            WorkManager.initialize(
                context!!,
                Configuration.Builder().setMinimumLoggingLevel(Log.DEBUG).build()
            )
        } catch (ignored: Exception) {
        }
        val periodicWorkRequest = PeriodicWorkRequest.Builder(
            WorkerActivateAlarms::class.java, 15, TimeUnit.MINUTES
        ).build()
        WorkManager.getInstance(context!!).enqueueUniquePeriodicWork(
            WORK_NAME_ACTIVATE_ALARMS,
            ExistingPeriodicWorkPolicy.REPLACE,
            periodicWorkRequest
        )
    }
    //---------------------------------------------------------------------------------------------------------
    /**
     * Cancels a scheduled work using [WorkManager.cancelUniqueWork].
     *
     * @param context The [Context] that is requesting the work to be cancelled.
     */
    fun cancelScheduledPeriodicWork(context: Context?) {
        try {
            WorkManager.initialize(
                context!!,
                Configuration.Builder().setMinimumLoggingLevel(Log.DEBUG).build()
            )
        } catch (ignored: Exception) {
        }
        WorkManager.getInstance(context!!).cancelUniqueWork(WORK_NAME_ACTIVATE_ALARMS)
    }
    //---------------------------------------------------------------------------------------------------------
    /**
     * Get the theme that can be applied using [AppCompatDelegate.setDefaultNightMode].
     *
     * @param theme The theme value as stored in [android.content.SharedPreferences]. Can only have the values [.THEME_AUTO_TIME], [        ][.THEME_LIGHT], [.THEME_DARK] or [.THEME_SYSTEM].
     *
     * @return Can have the values [AppCompatDelegate.MODE_NIGHT_YES], [AppCompatDelegate.MODE_NIGHT_NO] or [        ][AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM].
     */
    fun getTheme(theme: Int): Int {
        return when (theme) {
            THEME_SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> if (LocalTime.now().isAfter(LocalTime.of(21, 59)) || LocalTime.now().isBefore(
                    LocalTime.of(6, 0)
                )
            ) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        }
    }

    //---------------------------------------------------------------------------------------------------------
    fun killServices(context: Context, alarmID: Int) {
        if (ServiceRingAlarm.isThisServiceRunning && ServiceRingAlarm.alarmID === alarmID) {
            val intent1 = Intent(context, ServiceRingAlarm::class.java)
            context.stopService(intent1)
        } else if (ServiceSnoozeAlarm.isThisServiceRunning && ServiceSnoozeAlarm.alarmID === alarmID) {
            val intent1 = Intent(context, ServiceSnoozeAlarm::class.java)
            context.stopService(intent1)
        }
    }

    /**
     * Get the date and time when the alarm should ring.
     *
     * @param alarmDate The alarm date as chosen by the user.
     * @param alarmTime The alarm time as chosen by the user.
     * @param isRepeatOn Whether repeat is on or off.
     * @param repeatDays The days when the alarm should be repeated. Should follow [DayOfWeek] enum.
     *
     * @return A [LocalDateTime] object representing when the alarm should ring. This should be transformed into a [java.time.ZonedDateTime] object
     * and then passed to [android.app.AlarmManager].
     */
    fun getAlarmDateTime(
        alarmDate: LocalDate?,
        alarmTime: LocalTime,
        isRepeatOn: Boolean,
        repeatDays: ArrayList<Int>?
    ): LocalDateTime {
        var alarmDateTime: LocalDateTime
        if (isRepeatOn && repeatDays != null && repeatDays.size > 0) {
            Collections.sort(repeatDays)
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
                    alarmDateTime = alarmDateTime.with(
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
                    alarmDateTime = alarmDateTime.with(
                        TemporalAdjusters.next(
                            DayOfWeek.of(
                                repeatDays[0]
                            )
                        )
                    )
                }
            }
        } else {
            alarmDateTime = LocalDateTime.of(alarmDate, alarmTime)
            if (!alarmDateTime.isAfter(LocalDateTime.now())) {
                alarmDateTime = alarmDateTime.plusDays(1)
            }
        }
        return alarmDateTime.withSecond(0).withNano(0)
    }
}