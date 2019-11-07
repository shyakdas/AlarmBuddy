package com.quirkyalarm.notification

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.support.v7.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.difficulty.DifficultyItemAdapter
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.services.NotificationAlarmService
import com.quirkyalarm.theme.ThemeViewModel
import kotlinx.android.synthetic.main.activity_notification.*

class NotificationActivity : BaseActivity(), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private val position = 0
    private lateinit var mEasyItemList: ArrayList<ThemeItemModel>
    private lateinit var mMediumItemList: ArrayList<ThemeItemModel>
    private lateinit var mHardItemList: ArrayList<ThemeItemModel>
    var isAlarmOff: Boolean = false
    var isSnoozeOff: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)
        initView()
        initAdapter()
        initViewModel()
        initThemeData()
        initAlarmOffViewModel()
        initSnoozeViewModel()
    }

    private fun initView() {
        mEasyItemList = ArrayList()
        mMediumItemList = ArrayList()
        mHardItemList = ArrayList()
    }

    private fun initAdapter() {
        when (101) {
            101 -> theme_recycler_view.layoutManager = GridLayoutManager(this, 3)
            102 -> theme_recycler_view.layoutManager = GridLayoutManager(this, 4)
            103 -> theme_recycler_view.layoutManager = GridLayoutManager(this, 5)
        }
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initThemeData() {
        themeViewModel.getDifficultyData(101).observe(this, Observer { theme ->
            if (theme != null) {
                when (position) {
                    0 -> {
                        mEasyItemList.addAll(theme.subList(0, 15))
                        theme_recycler_view.adapter =
                            DifficultyItemAdapter(mEasyItemList, this)
                    }
                    1 -> {
                        mMediumItemList.addAll(theme.subList(0, 20))
                        theme_recycler_view.adapter =
                            DifficultyItemAdapter(mMediumItemList, this)
                    }
                    else -> {
                        mHardItemList.addAll(theme)
                        theme_recycler_view.adapter =
                            DifficultyItemAdapter(mHardItemList, this)
                    }
                }
            }
        })
    }

    override fun onPositiveButtonClick() {
        // don't do any thing, Need to remove
    }

    override fun onItemClick(position: Int) {
        if (position >= 0) {
            val notificationOptionFragment = NotificationOptionFragment()
            addFragment(R.id.notification, notificationOptionFragment)
        }
    }

    override fun onBackPressed() {
        // Disable the back press
    }

    override fun onPause() {
        super.onPause()
        if (isSnoozeOff){
            val intent = Intent(this, NotificationAlarmService::class.java)
            NotificationAlarmService.enqueueWork(this, intent)
        }else if (!isAlarmOff){
            val intent = Intent(this, NotificationAlarmService::class.java)
            NotificationAlarmService.enqueueWork(this, intent)
        }
    }

    private fun initAlarmOffViewModel() {
        themeViewModel.mutableIsAlarmOff.observe(this, Observer { alarmOff ->
            run {
                if (!alarmOff!!) {
                    isAlarmOff = false
                    val intent = Intent(this, NotificationAlarmService::class.java)
                    NotificationAlarmService.enqueueWork(this, intent)
                } else if (alarmOff) {
                    isAlarmOff = true
                    // close the notification
                    // close the service
                    //close the application
                }
            }
        })
    }

    private fun initSnoozeViewModel() {
        themeViewModel.mutableSnoozeAlarm.observe(this, Observer { snoozeOff ->
            run {
                if (!snoozeOff!!) {
                    isSnoozeOff = false
                    val intent = Intent(this, NotificationAlarmService::class.java)
                    NotificationAlarmService.enqueueWork(this, intent)
                } else if (snoozeOff) {
                    isSnoozeOff = true
                    // close the notification
                    //Start timer
                    //after timer start the service
                }
            }
        })
    }
}