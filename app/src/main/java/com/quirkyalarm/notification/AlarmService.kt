package com.quirkyalarm.notification

import android.app.IntentService
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.support.v4.app.NotificationCompat
import com.quirkyalarm.R
import com.quirkyalarm.home.HomeActivity


class AlarmService(name: String) : IntentService(name) {

    private lateinit var alarmNotificationManager: NotificationManager

    override fun onHandleIntent(p0: Intent?) {
        sendNotification("Wake Up! Wake Up!");
    }

    private fun sendNotification(msg: String) {
        alarmNotificationManager = this
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, HomeActivity::class.java), 0
        )

        val alamNotificationBuilder = NotificationCompat.Builder(
            this
        ).setContentTitle("Alarm").setSmallIcon(R.drawable.ic_delete)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
            .setContentText(msg)


        alamNotificationBuilder.setContentIntent(contentIntent)
        alarmNotificationManager.notify(1, alamNotificationBuilder.build())
    }

}