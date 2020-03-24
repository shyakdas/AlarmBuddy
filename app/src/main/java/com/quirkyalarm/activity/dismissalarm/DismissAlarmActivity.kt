package com.quirkyalarm.activity.dismissalarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.ViewModelProviders
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DISMISS_ALARM
import com.quirkyalarm.utils.QuirkyAlarmManager
import com.quirkyalarm.viewmodel.theme.ThemeViewModel


class DismissAlarmActivity : BaseActivity() {
    private lateinit var manager: NotificationManager
    private lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initViewModel()
        setContentView(R.layout.activity_dismiss_alarm)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initData()
        stopBackgroundService()
    }

    override fun initAlarmManager() {

    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initData() {
        val alarmModel = intent.getStringExtra(ALARM_KEY)
        val alarmData = Gson().fromJson<AlarmModel>(alarmModel, AlarmModel::class.java)
        themeViewModel.dismissSnoozeAlarmLogEvent(DISMISS_ALARM, alarmData)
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
                finishActivity()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    finishAndRemoveTask()
                }
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }
}