package com.quirkyalarm.alarmsetting

import android.app.AlertDialog
import android.content.DialogInterface
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.quirkyalarm.R
import com.quirkyalarm.dialog.adapter.RepeatAdapter
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmManager
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.include_repeat.*

class UpdateAlarmSettingActivity : AlarmSettingActivity() {
    private lateinit var alarmModel: AlarmModel
    private val converterUtils = ConverterUtils()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initData()
        delete.setOnClickListener(this)
    }

    private fun initData() {
        if (intent.getBooleanExtra(QuirkyAlarmConstant.IS_ALARM_ITEM, false)) {
            viewVisibilityIsVisible(delete)
            alarmModel = intent.getParcelableExtra(QuirkyAlarmConstant.ALARM_KEY)!!
        } else {
            viewVisibilityGone(delete)
        }
    }

    override fun initTheme() {

    }

    override fun initDifficultyTheme() {

    }

    override fun initRepeatList() {
        mRepeatList =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>
        repeat_recycler_view.adapter = RepeatAdapter(mRepeatList, this)
    }

    override fun initSnoozeList() {

    }

    private fun deleteAlarm() {
        alarmSettingViewModel.confirmDelete(true, alarmModel)
    }

    private fun navigateToDelete() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.are_you_sure))
        builder.setPositiveButton(getString(R.string.delete)) { _, _ ->
            deleteAlarm()
            navigateBackToHomeActivity()
        }
        builder.setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
            dialog.dismiss()
        }
        val alert = builder.create()
        alert.show()
        val messageView = alert.findViewById<TextView>(android.R.id.message)

        val mNegativeButton: Button = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
        mNegativeButton.setTextColor(ContextCompat.getColor(this, R.color.grey))
        val mPositiveButton: Button = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            mNegativeButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            messageView.typeface = resources.getFont(R.font.open_sans_semi_bold)
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.delete -> navigateToDelete()
        }
    }

    override fun onPositiveButtonClick() {
        QuirkyAlarmManager.setAlarmManager(this, alarmModel)
        navigateBackToHomeActivity()
    }
}