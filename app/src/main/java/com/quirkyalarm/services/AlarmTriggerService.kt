package com.quirkyalarm.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.Nullable
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.activity.notification.NotificationActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import java.util.*
import kotlin.collections.ArrayList


class AlarmTriggerService : Service() {

    companion object {
        const val CHANNEL_ID = "FOREGROUND_NOTIFICATION_SERVICE"
        const val NOTIFICATION_ID=1005
        const val INTERVAL = 1000L
    }
    private var stopTask = false
    private val converterUtils = ConverterUtils()
    private lateinit var manager: NotificationManager
    val builder = NotificationCompat.Builder(this, CHANNEL_ID)

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        when {
            intent.getBooleanExtra(QuirkyAlarmConstant.TRIGGER_ALARM, false) -> {
                val alarmModel = intent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
                val alarmData: AlarmModel = Gson().fromJson(alarmModel, AlarmModel::class.java)
                val alarmRepeatDaysArrayList =
                    converterUtils.jsonToRepeatItemList(alarmData.mAlarmRepeatDays)
                val selectedDayList = ArrayList<RepeatModel>()
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = alarmData.alarm_time_millis
                val hours = calendar.get(Calendar.HOUR_OF_DAY)
                val min = calendar.get(Calendar.MINUTE)
                stopTask = false
                val task: TimerTask = object : TimerTask() {
                    override fun run() {

                        // If you wish to stop the task/polling
                        if (stopTask) {
                            cancel()
                        }
                        var systemMillis = Calendar.getInstance().timeInMillis
                        val systemCalendar: Calendar = Calendar.getInstance()
                        systemCalendar.timeInMillis = systemMillis
                        val systemHours = systemCalendar.get(Calendar.HOUR_OF_DAY)
                        val systemMin = systemCalendar.get(Calendar.MINUTE)
                        val systemDay = systemCalendar.get(Calendar.DAY_OF_WEEK)

                        alarmRepeatDaysArrayList?.forEach {
                            if (it.isSelected) {
                                selectedDayList.add(it)
                            }
                        }

                        selectedDayList.forEach {
                            if (weekOfDays(it) == systemDay && hours == systemHours && min == systemMin) {
                                cancel()
                                sendNotification(intent)
                            }
                        }

                        if (selectedDayList.isEmpty()) {
                            if (hours == systemHours && min == systemMin) {
                                cancel()
                                sendNotification(intent)
                            }
                        }
                        systemMillis += 1000000
                    }
                }
                val timer = Timer()
                timer.scheduleAtFixedRate(task, 0, INTERVAL)
                createNotificationChannel()
                val notificationIntent = Intent(this, HomeActivity::class.java)
                val pendingIntent =
                    PendingIntent.getActivity(
                        this,
                        QuirkyAlarmConstant.NOTIFICATION_REQUEST_CODE_FOR_BACKGROUND_SERVICE,
                        notificationIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                    )
                builder.setContentIntent(pendingIntent)
                builder.setContentTitle("Alarm set at ${alarmData.mAlarmTime}")
                builder.setSmallIcon(R.drawable.ic_home_app)
                builder.setAutoCancel(false)
                builder.setShowWhen(true)
                builder.setWhen(System.currentTimeMillis())
                startForeground(NOTIFICATION_ID, builder.build())
            }
            intent.getBooleanExtra(QuirkyAlarmConstant.DELETE_NOTIFICATION, false) -> {
                stopTask = true
                stopSelf()
                stopForeground(true)
            }
        }
        return START_STICKY
    }

    private fun weekOfDays(repeatModel: RepeatModel): Int {
        when (repeatModel.days) {
            QuirkyAlarmConstant.SUNDAY -> return 1
            QuirkyAlarmConstant.MONDAY -> return 2
            QuirkyAlarmConstant.TUESDAY -> return 3
            QuirkyAlarmConstant.WEDNESDAY -> return 4
            QuirkyAlarmConstant.THURSDAY -> return 5
            QuirkyAlarmConstant.FRIDAY -> return 6
            QuirkyAlarmConstant.SATURDAY -> return 7
        }
        return 1
    }

    private fun sendNotification(dataIntent: Intent) {
        val alarmModel = dataIntent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val intent = Intent(this, NotificationActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmModel)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }

    @Nullable
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Quirky Alarm Service",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            serviceChannel.setSound(null,null)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
}