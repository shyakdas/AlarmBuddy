package com.quirkyalarm.service

import `in`.basulabs.audiofocuscontroller.AudioFocusController
import android.app.*
import android.app.AlarmManager.AlarmClockInfo
import android.content.*
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.receiver.AlarmBroadcastReceiver
import com.quirkyalarm.screens.notification.activity.NotificationActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import java.io.IOException
import java.time.*
import java.time.temporal.TemporalAdjusters
import java.util.*
import kotlin.math.abs
import kotlin.math.sqrt

class ServiceRingAlarm : Service(), SensorEventListener,
    AudioFocusController.OnAudioFocusChangeListener {

    private var alarmDetails: Bundle? = null
    private var mediaPlayer: MediaPlayer? = null
    private var alarmDatabase: QuirkyAlarmDatabase? = null
    private var ringTimer: CountDownTimer? = null
    private var snsMgr: SensorManager? = null
    private var vibrator: Vibrator? = null

    //    private var audioManager: AudioManager? = null
    private var notificationManager: NotificationManager? = null
    private var lastShakeTime: Long = 0

    //    private var initialAlarmStreamVolume = 0
    private var numberOfTimesTheAlarmHasBeenSnoozed = 0
    private var alarmToneUri: Uri? = null
    private var sharedPreferences: SharedPreferences? = null
    private var isShakeActive = false
    private var preMatureDeath = false
    private var repeatDays: ArrayList<Int>? = null
    private var audioFocusController: AudioFocusController? = null

    /**
     * Indicates whether alarm ringing has already started, and prevents `ringAlarm()` to be called more than once by [ ][AudioFocusController.OnAudioFocusChangeListener.resume].
     */
    private var alarmRingingStarted = false

    private val broadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ConstantsAndStatics.ACTION_SNOOZE_ALARM) {
                snoozeAlarm()
            } else if (intent.action == ConstantsAndStatics.ACTION_CANCEL_ALARM) {
                dismissAlarm()
            }
        }
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        alarmDetails = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)
        alarmID = alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)
        if (alarmID > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    buildRingNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE
                )
            } else {
                startForeground(NOTIFICATION_ID, buildRingNotification())
            }
            isThisServiceRunning = true
            preMatureDeath = true
            alarmRingingStarted = false
            ConstantsAndStatics.cancelScheduledPeriodicWork(this)
            sharedPreferences =
                getSharedPreferences(ConstantsAndStatics.SHARED_PREF_FILE_NAME, MODE_PRIVATE)
            audioFocusController = AudioFocusController.Builder(this)
                .setAcceptsDelayedFocus(true)
                .setAudioFocusChangeListener(this)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setPauseWhenAudioIsNoisy(false)
                .setStream(AudioManager.STREAM_ALARM)
                .setDurationHint(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .build()
            isShakeActive = sharedPreferences?.getInt(
                ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_SHAKE_OPERATION,
                ConstantsAndStatics.SNOOZE
            ) != ConstantsAndStatics.DO_NOTHING
            themeId = alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_THEME)
            Log.d(TAG, "Alarm Id $alarmID")
            Log.d(TAG, "Theme Id $themeId")
            // Kill Service_SnoozeAlarm if it is running for a different alarm.
            if (ServiceSnoozeAlarm.isThisServiceRunning && ServiceSnoozeAlarm.alarmID != alarmID) {
                stopService(Intent(this, ServiceSnoozeAlarm::class.java))
            }
            alarmToneUri = when (themeId) {
                101 -> {
                    Uri.parse("android.resource://com.quirkyalarm/raw/kittyparty")
                }
                102 -> {
                    Uri.parse("android.resource://com.quirkyalarm/raw/hamster")
                }
                103 -> {
                    Uri.parse("android.resource://com.quirkyalarm/raw/penguine")
                }
                else -> {
                    Uri.parse("android.resource://com.quirkyalarm/raw/kittyparty")
                }
            }
            Log.d(TAG, "Alarm Tone Id $alarmToneUri")
            numberOfTimesTheAlarmHasBeenSnoozed = intent.extras!!
                .getInt(EXTRA_NO_OF_TIMES_SNOOZED, 0)
            ringTimer = object : CountDownTimer(60000, 1000) {
                override fun onTick(millisUntilFinished: Long) {}
                override fun onFinish() {
                    snoozeAlarm()
                }
            }
            snsMgr = getSystemService(SENSOR_SERVICE) as SensorManager
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
//        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            assert(snsMgr != null)
            assert(vibrator != null)
//        assert(audioManager != null)
            assert(notificationManager != null)
            alarmDatabase = QuirkyAlarmDatabase.getAppDatabase(this)
//        initialAlarmStreamVolume = audioManager!!.getStreamVolume(AudioManager.STREAM_ALARM)
            val intentFilter = IntentFilter()
            intentFilter.addAction(ConstantsAndStatics.ACTION_SNOOZE_ALARM)
            intentFilter.addAction(ConstantsAndStatics.ACTION_CANCEL_ALARM)
            registerReceiver(broadcastReceiver, intentFilter)
            audioFocusController?.requestFocus()
            loadRepeatDays()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        if (preMatureDeath) {
            dismissAlarm()
        }
        try {
            ringTimer!!.cancel()
            vibrator!!.cancel()
            if (mediaPlayer != null) {
                mediaPlayer!!.stop()
                mediaPlayer!!.release()
            }
        } catch (ignored: Exception) {
        }
        if (isShakeActive) {
            snsMgr!!.unregisterListener(this)
        }
//        audioManager!!.setStreamVolume(AudioManager.STREAM_ALARM, initialAlarmStreamVolume, 0)
        unregisterReceiver(broadcastReceiver)
        isThisServiceRunning = false
        alarmID = -1
    }

    /**
     * Reads the repeat days from alarm database.
     *
     *
     * I have received some crash reports from Google Play stating that `NullPointerException` is being thrown in `dismissAlarm()` at the
     * statement `Collections.sort(repeatDays)`. It seems that even if repeat is ON, the repeat days list is null. That is why we are
     * re-reading
     * the repeat days from the database as a temporary fix.
     *
     */
    private fun loadRepeatDays() {
        if (alarmDetails!!.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON)) {
            val alarmDatabase: QuirkyAlarmDatabase? = QuirkyAlarmDatabase.getAppDatabase(this)
            val thread = Thread {
                repeatDays = ArrayList<Int>(
                    alarmDatabase?.quirkyDao()
                        ?.getAlarmRepeatDays(alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID))
                )
                val alarmEntity: AlarmModel? = alarmDatabase?.quirkyDao()?.getAlarmModel(alarmID)
                alarmEntity?.let {
                    alarmDatabase.quirkyDao().updateCountAlarm(
                        alarmID,
                        it.alarmCount + 1
                    )
                }
            }
            thread.start()
        } else {
            println("Hello World Else")
            // This is for checking
            val thread = Thread {
                val alarmEntity: AlarmModel? = alarmDatabase?.quirkyDao()?.getAlarmModel(alarmID)
                alarmEntity?.let {
                    alarmDatabase?.quirkyDao()?.updateCountAlarm(alarmID, it.alarmCount + 1)
                }
            }
            thread.start()
            repeatDays = null
        }
    }

    /**
     * Initialises the shake sensor.
     */
    private fun initialiseShakeSensor() {
        if (isShakeActive) {
            val accelerometer = snsMgr!!.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            snsMgr!!.registerListener(
                this, accelerometer, SensorManager.SENSOR_DELAY_UI, Handler(
                    Looper.getMainLooper()
                )
            )
            lastShakeTime = System.currentTimeMillis()
        }
    }

    /**
     * Creates the notification channel.
     */
    private fun createNotificationChannel() {
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(
            NOTIFICATION_ID.toString(), "com.quirkyalarm Notifications",
            importance
        )
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        channel.setSound(null, null)
        assert(true)
        notificationManager.createNotificationChannel(channel)
    }

    /**
     * Creates a notification that can be shown when the alarm is ringing.
     * Has a full screen intent. The content intent points.
     * @return A [Notification] instance that can be displayed to the user.
     */

    private fun buildRingNotification(): Notification {
        createNotificationChannel()
        val fullScreenIntent = Intent(this, NotificationActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY).putExtras(alarmDetails!!)
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            3054,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT
        )
        val alarmMessage =
            alarmDetails!!.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE, null)
        Log.d("TAG", "QUIRKYALARM=MESSAGE$alarmMessage")
        val builder = NotificationCompat.Builder(this, NOTIFICATION_ID.toString())
            .setContentTitle(resources.getString(R.string.app_name))
            .setContentText("Initialising alarm...")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSmallIcon(R.mipmap.ic_app_logo)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
        if (alarmMessage != null) {
            builder.setContentTitle(getString(R.string.app_name))
                .setContentText(alarmMessage)
                .setStyle(NotificationCompat.BigTextStyle().bigText(alarmMessage))
        } else {
            builder.setContentText(getString(R.string.notifContent_ring))
        }
        return builder.build()
    }

    /**
     * Initialises the [MediaPlayer], and starts ringing the alarm.
     */
    private fun ringAlarm() {
        notificationManager!!.notify(NOTIFICATION_ID, buildRingNotification())
        initialiseShakeSensor()
        if (alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE) != ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY) {
            mediaPlayer = MediaPlayer()
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
//            audioManager?.setStreamVolume(
//                AudioManager.STREAM_ALARM,
//                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
//                0
//            )
            Log.d(
                TAG,
                "Volume level ${alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME)}"
            )
            try {
                mediaPlayer?.setDataSource(this, alarmToneUri!!)
                mediaPlayer?.setAudioAttributes(attributes)
                mediaPlayer?.isLooping = true
                mediaPlayer?.prepare()
            } catch (ignored: IOException) {
                Log.d(TAG, "Alarm Service exception caught" + ignored.localizedMessage)
            }
            alarmVibration()
            mediaPlayer!!.start()
        } else {
            alarmVibration()
        }
        ringTimer!!.start()
    }

    /**
     * Vibrate the phone for the alarm.
     */
    private fun alarmVibration() {
        val vibrationPattern = longArrayOf(0, 600, 200, 600, 200, 800, 200, 1000)
        val vibrationAmplitudes = intArrayOf(0, 255, 0, 255, 0, 255, 0, 255)
        // -1 : Play exactly once
        if (vibrator!!.hasVibrator()) {
            if (vibrator!!.hasAmplitudeControl()) {
                vibrator!!.vibrate(
                    VibrationEffect.createWaveform(
                        vibrationPattern,
                        vibrationAmplitudes,
                        0
                    )
                )
            }
        }
    }

    /**
     * Snoozes the alarm. If snooze is off, or the snooze frequency has been reached, the alarm will be cancelled by calling [.dismissAlarm].
     */
    private fun snoozeAlarm() {
        stopRinging()
        if (alarmDetails!!.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON)) {
            if (numberOfTimesTheAlarmHasBeenSnoozed < alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY)) {
                numberOfTimesTheAlarmHasBeenSnoozed++
                val intent = Intent(this, ServiceSnoozeAlarm::class.java)
                    .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
                    .putExtra(EXTRA_NO_OF_TIMES_SNOOZED, numberOfTimesTheAlarmHasBeenSnoozed)
                ContextCompat.startForegroundService(this, intent)
                preMatureDeath = false
                stopForeground(true)
                stopSelf()
            } else {
                dismissAlarm()
            }
        } else {
            dismissAlarm()
        }
    }

    /**
     * Dismisses the current alarm, and sets the next alarm if repeat is enabled.
     */
    private fun dismissAlarm() {
        Log.d(TAG, "AlarmId ${alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID)}")
        stopRinging()
        cancelPendingIntent()
        val threadToggleAlarm = Thread {
            alarmDatabase?.quirkyDao()?.toggleAlarm(
                alarmDetails!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_ID), 0
            )
        }

        // If repeat is on, set another alarm. Otherwise
        // toggle alarm state in database.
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
            setAlarm(alarmDateTime)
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

    /**
     * Stops the ringing alarm. Also sends a broadcast to to finish itsef.
     */
    private fun stopRinging() {
        try {
            ringTimer!!.cancel()
            if (alarmDetails?.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE) == ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY || alarmDetails
                    ?.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE) == ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE
            ) {
                vibrator!!.cancel()
            }
            if (mediaPlayer != null) {
                mediaPlayer!!.stop()
            }
        } catch (ignored: Exception) {
        } finally {
            if (isShakeActive) {
                snsMgr!!.unregisterListener(this)
            }
            val intent = Intent(ConstantsAndStatics.ACTION_DESTROY_RING_ALARM_ACTIVITY)
            sendBroadcast(intent)
        }
        audioFocusController?.abandonFocus()
    }

    /**
     * Sets the next alarn in case of a repeat alarm.
     *
     * @param alarmDateTime The date and time when the alarm is to be set.
     */
    private fun setAlarm(alarmDateTime: LocalDateTime) {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
            .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
            .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
        val pendingIntent = PendingIntent.getBroadcast(applicationContext, alarmID, intent, 0)
        val zonedDateTime = ZonedDateTime.of(alarmDateTime.withSecond(0), ZoneId.systemDefault())
        alarmManager.setAlarmClock(
            AlarmClockInfo(
                zonedDateTime.toEpochSecond() * 1000,
                pendingIntent
            ), pendingIntent
        )
    }

    /**
     * While testing, we found that sometimes, the alarm was being reset at a later date unintentionally. This function cancels such an unintentional
     * alarm.
     */
    private fun cancelPendingIntent() {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(applicationContext, AlarmBroadcastReceiver::class.java)
            .setAction(ConstantsAndStatics.ACTION_DELIVER_ALARM)
            .setFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, alarmDetails)
        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            alarmID,
            intent,
            PendingIntent.FLAG_NO_CREATE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val gX = x / SensorManager.GRAVITY_EARTH
            val gY = y / SensorManager.GRAVITY_EARTH
            val gZ = z / SensorManager.GRAVITY_EARTH
            val gForce =
                sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()
            // gForce will be close to 1 when there is no movement.
            if (gForce >= sharedPreferences!!.getFloat(
                    ConstantsAndStatics.SHARED_PREF_KEY_SHAKE_SENSITIVITY,
                    ConstantsAndStatics.DEFAULT_SHAKE_SENSITIVITY
                )
            ) {
                val currTime = System.currentTimeMillis()
                if (abs(currTime - lastShakeTime) > MINIMUM_MILLIS_BETWEEN_SHAKES) {
                    lastShakeTime = currTime
                    shakeVibration()
                    if (sharedPreferences!!.getInt(
                            ConstantsAndStatics.SHARED_PREF_KEY_DEFAULT_SHAKE_OPERATION,
                            ConstantsAndStatics.SNOOZE
                        )
                        == ConstantsAndStatics.SNOOZE && alarmDetails!!.getBoolean(
                            ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON
                        )
                    ) {
                        snoozeAlarm()
                    } else {
                        dismissAlarm()
                    }
                }
            }
        }
    }

    /**
     * Creates a vibration for a small period of time, indicating that the app has registered a shake event.
     */
    private fun shakeVibration() {
        if (vibrator!!.hasVibrator()) {
            vibrator!!.cancel()
            SystemClock.sleep(100)
            vibrator!!.vibrate(
                VibrationEffect.createOneShot(
                    200,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
            SystemClock.sleep(200)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, i: Int) {}

    override fun decreaseVolume() {
        // No ducking.
    }

    override fun increaseVolume() {
        // No ducking.
    }

    override fun pause() {
        // No pause.
    }

    override fun resume() {
        if (!alarmRingingStarted) {
            alarmRingingStarted = true
            ringAlarm()
        }
    }

    companion object {
        private val TAG = ServiceRingAlarm::class.simpleName
        private const val NOTIFICATION_ID = 20153
        private const val MINIMUM_MILLIS_BETWEEN_SHAKES = 600

        /**
         * The unique ID of the currently ringing alarm.
         */
        var alarmID = -1

        /**
         * Indicates whether this service is running or not.
         */
        var isThisServiceRunning = false

        /**
         * Intent extra: Number of times this alarm has been snoozed.
         */
        const val EXTRA_NO_OF_TIMES_SNOOZED = "com.quirkyalarm.NO_OF_TIMES_SNOOZED"

        /**
         * This the theme id, based on this theme id the sound will play
         */
        var themeId = -1
    }
}
