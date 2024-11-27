package com.quirkyalarm.screens.dismiss

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DismissAlarmActivity : BaseActivity(R.layout.activity_dismiss_alarm) {
    private lateinit var manager: NotificationManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initData()
    }

    private fun initData() {
        finishActivity()
    }

    private fun finishActivity() {
        CoroutineScope(Dispatchers.Main).launch {
            delay(QuirkyAlarmConstant.SNOOZE_CONSTANT)
            finishAndRemoveTask()
        }
    }
}