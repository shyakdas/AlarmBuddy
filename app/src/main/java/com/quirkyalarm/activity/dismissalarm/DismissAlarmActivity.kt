package com.quirkyalarm.activity.dismissalarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOTIFICATION_REQUEST_CODE
import com.quirkyalarm.utils.QuirkyAlarmManager


class DismissAlarmActivity : BaseActivity() {
    private lateinit var manager: NotificationManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dismiss_alarm)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initData()
    }

    override fun initAlarmManager() {

    }

    private fun initData() {
        val alarmModel = intent.getStringExtra(ALARM_KEY)
        val alarmData = Gson().fromJson<AlarmModel>(alarmModel, AlarmModel::class.java)
        QuirkyAlarmManager.getInstance().cancelSnoozeAlarmManager(this, alarmData)
        finishActivity()
    }

    override fun onPause() {
        super.onPause()
        manager.cancelAll()
        manager.cancel(1002)
        manager.cancel(NOTIFICATION_REQUEST_CODE)
    }

    private fun finishActivity() {
        Handler().postDelayed({
            run {
                val intent = Intent()
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                finish()
                finishAffinity()
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }
}