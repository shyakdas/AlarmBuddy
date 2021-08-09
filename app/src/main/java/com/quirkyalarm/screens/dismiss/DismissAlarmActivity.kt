package com.quirkyalarm.screens.dismiss

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.ViewModelProvider
import com.quirkyalarm.R
import com.quirkyalarm.screens.base.activity.BaseActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.screens.theme.viewmodel.ThemeViewModel


class DismissAlarmActivity : BaseActivity(R.layout.activity_dismiss_alarm) {
    private lateinit var manager: NotificationManager
    private lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initData()
        stopBackgroundService()
    }

     override fun initViewModel() {
        themeViewModel =
            ViewModelProvider(this, defaultViewModelProviderFactory).get(ThemeViewModel::class.java)
    }

    private fun initData() {
        finishActivity()
    }

    private fun stopBackgroundService() {
       // Todo Need to handle
    }

    private fun finishActivity() {
        Handler().postDelayed({
            run {
                finishAndRemoveTask()
            }
        }, QuirkyAlarmConstant.SNOOZE_CONSTANT)
    }
}