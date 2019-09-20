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
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.BottomOffsetDecoration
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM__ITEM_MODEL
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.activity_home.*

class HomeActivity : BaseActivity(), View.OnClickListener, ItemClickListener {
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var alarmList: ArrayList<AlarmModel>
    private lateinit var themeList: ArrayList<ThemeModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        initView()
        initViewModel()
        initData()
    }

    private fun initView() {
        add_alarm.setOnClickListener(this)
        recycler_view.layoutManager = LinearLayoutManager(this)
        val offsetPx = resources.getDimension(R.dimen.dp_60)
        val bottomOffsetDecoration = BottomOffsetDecoration(offsetPx.toInt())
        recycler_view.addItemDecoration(bottomOffsetDecoration)
        //setting toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        alarmList = ArrayList()
        themeList = ArrayList()
    }

    // Initialize the viewModel
    private fun initViewModel() {
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    //Getting the data from viewModel, and setting up to adapter
    private fun initData() {
        homeViewModel.initAlarmData().observe(this, Observer<List<AlarmModel>> { mAlarmList ->
            if (mAlarmList?.isEmpty()!!)
                viewVisibilityIsVisible(alarm_empty_state)
            else {
                alarmList = mAlarmList as ArrayList<AlarmModel>
                viewVisibilityGone(alarm_empty_state)
                recycler_view.adapter = AlarmAdapter(mAlarmList, this, this)
            }
        })
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_alarm -> {
                initThemeData()
                initDifficultyData();
                navigateToAlarmSetting()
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
        val intent = Intent(this, AlarmSettingActivity::class.java)
        intent.putExtra(IS_ALARM_ITEM, false)
        intent.putParcelableArrayListExtra(THEME_KEY, themeList)
        startActivity(intent)
    }

    // After Clicking the item
    override fun onItemClick(position: Int) {
        val intent = Intent(this, AlarmSettingActivity::class.java)
        intent.putExtra(ALARM__ITEM_MODEL, alarmList[position])
        intent.putExtra(IS_ALARM_ITEM, true)
        startActivity(intent)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun onPositiveButtonClick() {
    }
}