package com.quirkyalarm.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.base.BaseActivity
import kotlinx.android.synthetic.main.activity_main.*

class HomeActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initView()
    }

    private fun initView() {
        add_alarm.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm ->
                navigateToAlarmSetting()

            else -> navigateToAlarmSetting()
        }
    }

    // Navigating to Alarm setting screen
    private fun navigateToAlarmSetting() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        startActivity(intent)
    }
}