package com.quirkyalarm.screens.alarmsettings.activity

import android.view.View
import com.quirkyalarm.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.header_layout.*

@AndroidEntryPoint
class AlarmSettingActivity : BaseAlarmSettingActivity(R.layout.activity_alarm_setting) {

    override fun initDeleteAlarm() {
        delete.visibility = View.GONE
    }
}