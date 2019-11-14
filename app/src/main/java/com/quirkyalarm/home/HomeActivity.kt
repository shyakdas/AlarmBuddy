package com.quirkyalarm.home

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.services.AlarmReceiver
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import kotlinx.android.synthetic.main.activity_home.*
import java.util.*
import kotlin.collections.ArrayList

class HomeActivity : BaseActivity(), View.OnClickListener, ItemClickListener, AlarmListener {
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var alarmList: ArrayList<AlarmModel>
    private lateinit var alarmManager: AlarmManager
    private lateinit var pendingIntent: PendingIntent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        initView()
        initViewModel()
        initThemeData()
        initDifficultyData()
    }

    private fun initView() {
        add_alarm.setOnClickListener(this)
        menu_action_button.setOnClickListener(this)
        recycler_view.layoutManager = LinearLayoutManager(this)
        val offsetPx = resources.getDimension(R.dimen.dp_60)
        val bottomOffsetDecoration = BottomOffsetDecoration(offsetPx.toInt())
        recycler_view.addItemDecoration(bottomOffsetDecoration)
        //setting toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
        alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
    }

    // Initialize the viewModel
    private fun initViewModel() {
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
    }

    //Getting the data from viewModel, and setting up to adapter
    private fun initData() {
        homeViewModel.initAlarmData().observe(this, Observer<List<AlarmModel>> { mAlarmList ->
            if (mAlarmList?.isEmpty()!!) {
                viewVisibilityIsVisible(alarm_empty_state)
            } else {
                alarmList = mAlarmList as ArrayList<AlarmModel>
                viewVisibilityGone(alarm_empty_state)
                recycler_view.adapter = AlarmAdapter(mAlarmList, this, this, this)
            }
        })
    }

    override fun onResume() {
        super.onResume()
        initData()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                navigateToAlarmSetting()
            }

            R.id.menu_action_button -> {
                //notificationScreenTest()
            }
        }
    }

    private fun initThemeData() {
        homeViewModel.initThemeData()
    }

    private fun initDifficultyData() {
        homeViewModel.initDifficultyData()
    }

    // Navigating to Alarm setting screen
    private fun navigateToAlarmSetting() {
        val intent = getAlarmSettingIntent()
        startActivity(intent)
    }

    // Navigate for update the Alarm
    override fun onItemClick(position: Int) {
        val intent = getAlarmSettingIntent()
        intent.putExtra(IS_ALARM_ITEM, true)
        intent.putExtra(ALARM_KEY, alarmList[position])
        startActivity(intent)
    }

    private fun getAlarmSettingIntent(): Intent {
        return Intent(this, AlarmSettingActivity::class.java)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun onPositiveButtonClick() {
    }

    override fun onAlarmToogle(alarmModel: AlarmModel) {
        if (alarmModel.mAlarmStatus) {
            // Toogle to ON the alarm
            setAlarmManager(alarmModel)
            homeViewModel.updateAlarmStatus(alarmModel.alarm_id, true)
        } else {
            // Toogle to OFF the alarm
            homeViewModel.updateAlarmStatus(alarmModel.alarm_id, false)
            val intent = Intent(this, AlarmReceiver::class.java)
            pendingIntent =
                PendingIntent.getBroadcast(this, alarmModel.alarm_id.hashCode(), intent, 0)
            pendingIntent.cancel()
            alarmManager.cancel(pendingIntent)
        }
    }

    private fun setAlarmManager(alarmModel: AlarmModel) {
        val alarmCalendar = Calendar.getInstance()
        alarmCalendar.timeInMillis = alarmModel.alarm_id
        var time: Long
        time = (alarmCalendar.timeInMillis - (alarmCalendar.timeInMillis % 60000))
        if (System.currentTimeMillis() > time) {

            if (alarmCalendar.get(Calendar.AM_PM) == 0) {
                time += (1000 * 60 * 60 * 12)
            } else {
                time + (1000 * 60 * 60 * 24)
            }
        }
        val intent = Intent(this, AlarmReceiver::class.java)
        intent.action = "com.quirkyalarm.alarm.ACTION_INTENT_ALARM_NOTIFICATION"
        intent.putExtra(ALARM_KEY, Gson().toJson(alarmModel))
        pendingIntent =
            PendingIntent.getBroadcast(this, alarmModel.alarm_id.hashCode(), intent, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent)
        }
    }
}