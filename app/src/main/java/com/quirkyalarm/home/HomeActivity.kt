package com.quirkyalarm.home

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmItemModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM__ITEM_MODEL
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import kotlinx.android.synthetic.main.activity_main.*

class HomeActivity : BaseActivity(), View.OnClickListener, ItemClickListener {

    private lateinit var homeViewModel: HomeViewModel
    private lateinit var alarmList: ArrayList<AlarmItemModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initView()
        initViewModel()
        initData()
    }

    private fun initView() {
        add_alarm.setOnClickListener(this)
        recycler_view.layoutManager = LinearLayoutManager(this)
        //setting toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
    }

    // Initialize the viewModel
    private fun initViewModel() {
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    //Getting the data from viewModel, and setting up to adapter
    private fun initData() {
        homeViewModel.alarmList().observe(this, Observer<ArrayList<AlarmItemModel>> { mAlarmList ->
            if (mAlarmList?.isEmpty()!!)
                viewVisibilityIsVisible(alarm_empty_state)
            else {
                alarmList = mAlarmList
                viewVisibilityGone(alarm_empty_state)
                recycler_view.adapter = AlarmAdapter(mAlarmList, this, this)
            }
        })
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm ->
                navigateToAlarmSetting()
        }
    }

    // Navigating to Alarm setting screen
    private fun navigateToAlarmSetting() {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        intent.putExtra(IS_ALARM_ITEM, false)
        startActivity(intent)
    }

    // After Clicking the item
    override fun onItemClick(position: Int) {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        intent.putExtra(ALARM__ITEM_MODEL, alarmList[position])
        intent.putExtra(IS_ALARM_ITEM, true)
        startActivity(intent)
    }
}