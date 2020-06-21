package com.quirkyalarm.activity.dismissalarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmManager
import com.quirkyalarm.viewmodel.theme.ThemeViewModel


class DismissAlarmActivity : BaseActivity(R.layout.activity_dismiss_alarm) {
    private lateinit var manager: NotificationManager
    private lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initData()
        stopBackgroundService()
    }

    override fun initAlarmManager() {

    }

     override fun initViewModel() {
        themeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(ThemeViewModel::class.java)
    }

    private fun initData() {
        val alarmModel = intent.getStringExtra(QuirkyAlarmConstant.ALARM_KEY)
        val alarmData = Gson().fromJson(alarmModel, AlarmModel::class.java)
        themeViewModel.dismissSnoozeAlarmLogEvent(QuirkyAlarmEvent.DISMISS_ALARM_EVENT, alarmData)
        QuirkyAlarmManager.getInstance().cancelSnoozeAlarmManager(this, alarmData)
        finishActivity()
    }

    private fun stopBackgroundService() {
        val intent = Intent(this, NotificationAlarmService::class.java)
        intent.putExtra(QuirkyAlarmConstant.STOP_SNOOZE_SERVICE, true)
        startService(intent)
    }

    private fun finishActivity() {
        Handler().postDelayed({
            run {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    finishAndRemoveTask()
                }
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }
}