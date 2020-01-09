package com.quirkyalarm.notification

import android.os.Bundle
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY

class NotificationActivity : BaseActivity() {
    private lateinit var alarmModel: AlarmModel

    companion object {
        val TAG = NotificationActivity::class.java.name
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)
        initData()
        initNotificationFragment()
    }

    private fun initData() {
        if (intent != null) {
            val intentData: String? = intent?.getStringExtra(ALARM_KEY)
            alarmModel = Gson().fromJson(intentData, AlarmModel::class.java)
        }
    }

    override fun onPositiveButtonClick() {

    }

    override fun onBackPressed() {
        // Disable the back press
    }

    private fun initNotificationFragment() {
        val notificationFragment = NotificationFragment()
        val bundle = Bundle()
        bundle.putParcelable(ALARM_KEY, alarmModel)
        notificationFragment.arguments = bundle
        addFragment(R.id.notification_fragment, notificationFragment)
    }
}