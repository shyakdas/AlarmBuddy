package com.quirkyalarm.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmManager
import kotlinx.android.synthetic.main.activity_home.*
import kotlinx.android.synthetic.main.alarm_empty_state.*
import kotlinx.android.synthetic.main.alarm_empty_state.view.*

class HomeActivity : BaseActivity(), View.OnClickListener, ItemClickListener, AlarmListener {
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private lateinit var alarmList: ArrayList<AlarmModel>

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
                Glide.with(this).asGif().load(R.drawable.empty_state)
                    .into(empty_image)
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
        if (position >= 0 && position < alarmList.size) {
            val intent = getAlarmSettingIntent()
            intent.putExtra(IS_ALARM_ITEM, true)
            intent.putExtra(ALARM_KEY, alarmList[position])
            startActivity(intent)
        }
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
            homeViewModel.updateAlarmStatus(alarmModel.alarm_id, true)
            QuirkyAlarmManager.setAlarmManager(this, alarmModel)
        } else {
            // Toogle to OFF the alarm
            homeViewModel.updateAlarmStatus(alarmModel.alarm_id, false)
            QuirkyAlarmManager.cancelAlarmManager(this, alarmModel)
        }
    }
}