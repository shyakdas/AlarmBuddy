package com.quirkyalarm.activity.home

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.activity.alarmsetting.UpdateAlarmSettingActivity
import com.quirkyalarm.activity.privacy.PrivacyActivity
import com.quirkyalarm.adapter.home.AlarmAdapter
import com.quirkyalarm.dialog.rateus.RateUsPopUp
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_SAVED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SHOW_POP_UP_COUNT
import com.quirkyalarm.utils.QuirkyAlarmManager
import com.quirkyalarm.utils.QuirkyAlarmUtilsUtils
import kotlinx.android.synthetic.main.activity_home.*
import kotlinx.android.synthetic.main.alarm_empty_state.*


class HomeActivity : BaseHomeActivity(), ItemClickListener,
    AlarmListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initThemeData()
        initDifficultyData()
        initData()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_option_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.rate_us -> {
                homeViewModel.rateUsClickLogEvent()
                QuirkyAlarmUtilsUtils.getInstance().navigateToPlayStore(this)
                return true
            }
            R.id.privacy_policy -> {
                homeViewModel.privacyClickLogEvent()
                navigateToPrivacy()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun navigateToPrivacy() {
        val intent = Intent(this, PrivacyActivity::class.java)
        startActivity(intent)
    }


    private fun initData() {
        homeViewModel.initAlarmData().observe(this, Observer<List<AlarmModel>> { mAlarmList ->
            if (mAlarmList.isEmpty()) {
                viewVisibilityIsVisible(alarm_empty_state)
                Glide.with(this).asGif().load(R.drawable.empty_state)
                    .into(empty_image)
            } else {
                alarmList = mAlarmList as ArrayList<AlarmModel>
                viewVisibilityGone(alarm_empty_state)
                recycler_view.adapter =
                    AlarmAdapter(
                        mAlarmList,
                        this,
                        this,
                        this
                    )
                showRateUsPopUp()
            }
        })
    }

    private fun showRateUsPopUp() {
        if (alarmList.size == SHOW_POP_UP_COUNT) {
            if (!QuirkyAlarmUtilsUtils.getInstance().isUserRated(this) && !isPopUpVisible) {
                isPopUpVisible = true
                initToRateUs()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        showRateUsPopUp()
    }

    private fun initThemeData() {
        homeViewModel.initThemeData()
    }

    private fun initDifficultyData() {
        homeViewModel.initDifficultyData()
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position < alarmList.size) {
            homeViewModel.alarmClickLogEvent(alarmList[position])
            val intent = Intent(this, UpdateAlarmSettingActivity::class.java)
            intent.putExtra(IS_ALARM_ITEM, true)
            intent.putExtra(ALARM_KEY, alarmList[position])
            startActivityForResult(intent, ALARM_SAVED)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun initAlarmManager() {

    }

    override fun onAlarmToogle(alarmModel: AlarmModel, alarmStatus: Boolean) {
        if (alarmModel.mAlarmStatus) {
            homeViewModel.updateAlarmStatus(alarmModel.alarm_time_millis, true)
            QuirkyAlarmManager.getInstance().setAlarmManager(this, alarmModel)
        } else {
            homeViewModel.updateAlarmStatus(alarmModel.alarm_time_millis, false)
            QuirkyAlarmManager.getInstance().cancelAlarmManager(this, alarmModel)
        }
        homeViewModel.alarmToogleOffORONEventLog(alarmStatus, alarmModel)
    }

    private fun initToRateUs() {
        val alarmLabelDialogFragment = RateUsPopUp()
        alarmLabelDialogFragment.newInstance(alarmSettingViewModel, "")
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }
}