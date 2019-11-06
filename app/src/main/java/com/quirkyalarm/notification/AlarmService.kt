package com.quirkyalarm.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.support.v4.app.JobIntentService
import android.support.v4.app.NotificationCompat
import com.quirkyalarm.R


class AlarmService : JobIntentService() {

    companion object {
        fun enqueueWork(context: Context?, intent: Intent) {
            if (context != null) {
                enqueueWork(context, AlarmService::class.java, 101, intent)
            }
        }
    }

    override fun onHandleWork(p0: Intent) {
        sendNotification()
    }

    private fun sendNotification() {
        val builder = NotificationCompat.Builder(this)
        builder.setSmallIcon(android.R.drawable.btn_star)
        builder.setContentTitle("This is title of notification")
        builder.setContentText("This is a notification Text")
        builder.setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))

        val intent = Intent(this, NotificationActivity::class.java)
        val pendingIntent =
            PendingIntent.getActivity(this, 113, intent, PendingIntent.FLAG_UPDATE_CURRENT)

        builder.setContentIntent(pendingIntent)
        builder.setAutoCancel(true)

        builder.setFullScreenIntent(pendingIntent, true)


        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(115, builder.build())
    }
}