package com.quirkyalarm.screens.home.activity

import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import com.quirkyalarm.R
import com.quirkyalarm.listener.AlarmListener
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.privacy.PrivacyActivity
import com.quirkyalarm.utils.QuirkyAlarmUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseHomeActivity(), ItemClickListener,
    AlarmListener {

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_option_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.rate_us -> {
                QuirkyAlarmUtils.navigateToPlayStore(this)
                return true
            }
            R.id.privacy_policy -> {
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

    override fun onItemClick(position: Int) {
        if (position >= 0 && position < alarmList.size) {
            // TODO Need to handle
//            val intent = Intent(this, ::class.java)
//            intent.putExtra(QuirkyAlarmConstant.IS_ALARM_ITEM, true)
//            intent.putExtra(QuirkyAlarmConstant.ALARM_KEY, alarmList[position])
//            startActivityForResult(intent, QuirkyAlarmConstant.ALARM_SAVED)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun onAlarmToogle(alarmModel: AlarmModel, alarmStatus: Boolean) {

    }

    // TODO Need to check this code
    private fun initToRateUs() {
//        val alarmLabelDialogFragment = RateUsPopUp()
//        alarmLabelDialogFragment.newInstance(alarmSettingViewModel, "")
//        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }
}