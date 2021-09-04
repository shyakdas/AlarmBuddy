package com.quirkyalarm.screens.common

import android.app.AlarmManager
import android.app.AlarmManager.AlarmClockInfo
import android.app.PendingIntent
import android.app.VoiceInteractor
import android.app.VoiceInteractor.Prompt
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import androidx.appcompat.app.AppCompatActivity
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.service.ServiceRingAlarm
import com.quirkyalarm.service.ServiceSnoozeAlarm
import com.quirkyalarm.utils.ConstantsAndStatics
import java.time.*
import java.util.*
import java.util.concurrent.atomic.AtomicInteger

/**
 * An activity to manage activity actions for this app.
 * This activity has no display and is transparent. It handles incoming intents and finishes itself in [.onCreate].
 * The following activity actions are handled:
 *  * [android.provider.AlarmClock.ACTION_SET_ALARM]
 *  * [android.provider.AlarmClock.ACTION_DISMISS_ALARM]
 *  * [android.provider.AlarmClock.ACTION_SNOOZE_ALARM]
 */

class ActivityIntentManager : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = intent
        when (Objects.requireNonNull(intent.action)) {

            AlarmClock.ACTION_SET_ALARM -> if (!intent.hasExtra(AlarmClock.EXTRA_HOUR) || !intent.hasExtra(
                    AlarmClock.EXTRA_MINUTES
                )
            ) {
                ///////////////////////////////////////////////////////////////////////
                // These two extras are necessary for an alarm to be set. Without
                // these, the user will be redirected to Activity_AlarmsList.
                ///////////////////////////////////////////////////////////////////////
                val intent1 = Intent(this, HomeActivity::class.java)
                intent1.setAction(ConstantsAndStatics.ACTION_NEW_ALARM_FROM_INTENT)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent1)
                if (isVoiceInteraction) {
                    val status = Bundle()
                    val prompt = Prompt(
                        arrayOf("You can do that in the app."),
                        "You can do that in the app."
                    )
                    val request: VoiceInteractor.Request =
                        VoiceInteractor.CompleteVoiceRequest(prompt, status)
                    voiceInteractor.submitRequest(request)
                }
            } else {
                setAlarm()
                if (isVoiceInteraction) {
                    val status = Bundle()
                    val prompt = Prompt(
                        arrayOf("Your alarm has been set by Shake Alarm Clock."),
                        "Your alarm has been set by Shake Alarm Clock."
                    )
                    val request: VoiceInteractor.Request =
                        VoiceInteractor.CompleteVoiceRequest(prompt, status)
                    voiceInteractor.submitRequest(request)
                }
            }


            AlarmClock.ACTION_DISMISS_ALARM -> if (ServiceRingAlarm.isThisServiceRunning || ServiceSnoozeAlarm.isThisServiceRunning) {
                sendBroadcast(Intent(ConstantsAndStatics.ACTION_CANCEL_ALARM))
            } else {
                val intent2 = Intent(this, HomeActivity::class.java)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent2)
            }
            AlarmClock.ACTION_SNOOZE_ALARM -> {
                val intent1 = Intent()
                intent1.action = ConstantsAndStatics.ACTION_SNOOZE_ALARM
                sendBroadcast(intent1)
            }
        }
        finish()
    }

    //-------------------------------------------------------------------------------------------------------------
    private fun setAlarm() {
        val sharedPreferences =
            getSharedPreferences(ConstantsAndStatics.SHARED_PREF_FILE_NAME, MODE_PRIVATE)

        ///////////////////////////////////////////////
        // Retrieve all data passed with intent:
        //////////////////////////////////////////////
        val intent = intent
        val alarmTime = LocalTime.of(
            Objects.requireNonNull(intent.extras)!!.getInt(AlarmClock.EXTRA_HOUR),
            intent.extras!!.getInt(AlarmClock.EXTRA_MINUTES)
        )
        var repeatDays: ArrayList<Int>?
        if (intent.hasExtra(AlarmClock.EXTRA_DAYS)) {
            repeatDays = intent.getIntegerArrayListExtra(AlarmClock.EXTRA_DAYS)
            assert(repeatDays != null)

            // The EXTRA_DAYS follow java.util.Calendar (Sunday is 1 and Saturday is 7). In this app, we follow
            // java.time.DayOfWeek enum (Monday is 1 and Sunday is 7). We change repeatDays accordingly.
            val temp = ArrayList<Int>()
            for (i in repeatDays!!) {
                if (i == 1) {
                    temp.add(7)
                } else {
                    temp.add(i - 1)
                }
            }
            repeatDays = temp
            repeatDays.sort()
        } else {
            repeatDays = null
        }
        val isRepeatOn = repeatDays != null
        var alarmToneUri: Uri?
        if (intent.hasExtra(AlarmClock.EXTRA_RINGTONE)) {
            if (intent.extras!!.getString(AlarmClock.EXTRA_RINGTONE) == AlarmClock.VALUE_RINGTONE_SILENT) {
                alarmToneUri = null
            } else {
                alarmToneUri = Uri.parse(intent.extras!!.getString(AlarmClock.EXTRA_RINGTONE))
                if (!doesFileExist(alarmToneUri)) {
                    // Uri invalid or file doesn't exist; fall back to default tone
                    alarmToneUri = Uri.parse(
                        sharedPreferences.getString(
                            ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_ALARM_TONE_URI,
                            "content://settings/system" +
                                    "/alarm_alert"
                        )
                    )
                }
            }
        } else {
            alarmToneUri = Uri.parse(
                sharedPreferences.getString(
                    ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_ALARM_TONE_URI,
                    "content://settings/system/alarm_alert"
                )
            )
        }
        val volume: Int = if (alarmToneUri != null) {
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            sharedPreferences.getInt(
                ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_ALARM_VOLUME,
                audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM) - 1
            )
        } else {
            0
        }
        val alarmType: Int = if (intent.hasExtra(AlarmClock.EXTRA_VIBRATE)) {
            if (intent.extras!!.getBoolean(AlarmClock.EXTRA_VIBRATE)) {
                if (volume > 0) ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE else ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY
            } else {
                ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY
            }
        } else {
            if (volume > 0) ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE else ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY
        }
        val alarmMessage = intent.extras!!
            .getString(AlarmClock.EXTRA_MESSAGE, null)

        ////////////////////////////////
        // Now set the alarm:
        ////////////////////////////////
        val alarmDatabase: QuirkyAlarmDatabase? = QuirkyAlarmDatabase.getAppDatabase(this)
        val alarmDateTime: LocalDateTime =
            ConstantsAndStatics.getAlarmDateTime(LocalDate.now(), alarmTime, isRepeatOn, repeatDays)
        if (intent.extras!!.getBoolean(AlarmClock.EXTRA_SKIP_UI, false)) {
            // We have been asked to skip the UI. Alarm will be set by this activity itself.

            // We have been asked to skip the UI. Alarm will be set by this activity itself.
            val alarmEntity = AlarmModel(
                alarmTime.hour, alarmTime.minute, true,
                sharedPreferences.getBoolean(
                    ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_SNOOZE_IS_ON,
                    true
                ),
                sharedPreferences.getInt(
                    ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_SNOOZE_INTERVAL,
                    5
                ),
                sharedPreferences.getInt(
                    ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_SNOOZE_FREQ,
                    3
                ),
                volume, isRepeatOn, alarmType, alarmDateTime.dayOfMonth, alarmDateTime.monthValue,
                alarmDateTime.year, alarmMessage, false, 0
            )

            val alarmID = AtomicInteger()
            val thread = Thread {
                alarmDatabase?.quirkyDao()?.addAlarm(alarmEntity)
                alarmID.set(
                    alarmDatabase?.quirkyDao()!!
                        .getAlarmId(alarmEntity.alarmHour, alarmEntity.alarmMinutes)
                )
            }
            thread.start()
            try {
                thread.join()
            } catch (ignored: InterruptedException) {
            }
            val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
            val intent1 = Intent(this, AlarmBroadcastReceiver::class.java)
                .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
                .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            alarmEntity.alarmID = alarmID.get()
            val data: Bundle = alarmEntity.alarmDetailsInABundle
            data.putIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS, repeatDays)
            data.remove(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)
            data.putInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID, alarmID.get())
            intent1.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, data)
            val pendingIntent =
                PendingIntent.getBroadcast(applicationContext, alarmID.get(), intent1, 0)
            val zonedDateTime =
                ZonedDateTime.of(alarmDateTime.withSecond(0).withNano(0), ZoneId.systemDefault())
            alarmManager.setAlarmClock(
                AlarmClockInfo(
                    zonedDateTime.toEpochSecond() * 1000,
                    pendingIntent
                ), pendingIntent
            )
            ConstantsAndStatics.schedulePeriodicWork(this)
        } else {
            // We have been asked not to skip the UI. We have some data, and with that data we will start
            // Activity_AlarmsList, which will, in turn, start Activity_AlarmDetails, and thereafter the UI will
            // be shown. Any missing data will be filled in by Activity_AlarmDetails.
            val intent1 = Intent(this, HomeActivity::class.java)
            intent1.setAction(ConstantsAndStatics.ACTION_NEW_ALARM_FROM_INTENT)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR, alarmDateTime.hour)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE, alarmDateTime.minute)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY, alarmDateTime.dayOfMonth)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH, alarmDateTime.monthValue)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR, alarmDateTime.year)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME, volume)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_TONE_URI, alarmToneUri)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE, alarmType)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON, isRepeatOn)
                .putExtra(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS, repeatDays)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent1)
        }
    }

    /**
     * Finds whether a file exists or not.
     *
     * @param uri The Uri of the file.
     * @return `true` if the file exists, otherwise `false`.
     */
    private fun doesFileExist(uri: Uri?): Boolean {
        contentResolver.query(uri!!, null, null, null, null).use { cursor -> return cursor != null }
    }
}
