package com.quirkyalarm.alarmsetting

import android.app.TimePickerDialog
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.dialog.*
import com.quirkyalarm.model.AlarmItemModel
import com.quirkyalarm.theme.ThemeActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import kotlinx.android.synthetic.main.activity_alarm_setting_acitivity.*
import kotlinx.android.synthetic.main.header_layout.*
import java.util.*

class AlarmSettingActivity : BaseActivity(), View.OnClickListener {

    private lateinit var alarmItemModel: AlarmItemModel
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private val fragmentManager = supportFragmentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_setting_acitivity)
        initView()
        initIntentData()
        initViewModel()
    }

    private fun initView() {
        back_button.setOnClickListener(this)
        alarm_time_layout.setOnClickListener(this)
        animation_layout.setOnClickListener(this)
        difficulty_layout.setOnClickListener(this)
        repeat_layout.setOnClickListener(this)
        label_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
        delete.setOnClickListener(this)
    }

    // Get all those Intent Data here
    private fun initIntentData() {
        if (intent.getBooleanExtra(IS_ALARM_ITEM, false))
            viewVisibilityIsVisible(delete)
        else
            viewVisibilityGone(delete)
    }

    // Initialize the ViewModel
    private fun initViewModel() {
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button -> navigateToHome()
            R.id.alarm_time_layout -> navigateToClock()
            R.id.animation_layout -> navigateToAnimation()
            R.id.difficulty_layout -> navigateToAnimationDifficulty()
            R.id.repeat_layout -> navigateToAlarmRepeat()
            R.id.label_layout -> navigateToAlarmLabel()
            R.id.snooze_layout -> navigateToSnooze()
            R.id.delete -> navigateToDelete()
        }
    }

    // Navigate to Delete Dialog Fragment
    private fun navigateToDelete() {
        val deleteDialogFragment = DeleteDialog()
        deleteDialogFragment.newInstance(this, alarmSettingViewModel)
        deleteDialogFragment.show(fragmentManager, getString(R.string.delete_dialog))
    }

    // User can set the snooze time
    private fun navigateToSnooze() {
        val snoozeDialogFragment = SnoozeDialog()
        snoozeDialogFragment.newInstance(this, alarmSettingViewModel)
        snoozeDialogFragment.show(fragmentManager, getString(R.string.snooze_dialog))
    }

    // User can set the alarm label¬
    private fun navigateToAlarmLabel() {
        val alarmLabelDialogFragment = AddLabelDialog()
        alarmLabelDialogFragment.newInstance(this, alarmSettingViewModel)
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }

    // User can select multiple days to repeat alarm
    private fun navigateToAlarmRepeat() {
        val alarmRepeatDialog = RepeatDialog()
        alarmRepeatDialog.newInstance(this, alarmSettingViewModel)
        alarmRepeatDialog.show(fragmentManager, getString(R.string.alarm_repeat_dialog))
    }

    // User can select the difficulty level of theme
    private fun navigateToAnimationDifficulty() {
        val difficultyDialog = DifficultyDialog()
        difficultyDialog.newInstance(this, alarmSettingViewModel)
        difficultyDialog.show(fragmentManager, getString(R.string.difficulty_dialog))
    }

    // Open the Animation Screen
    private fun navigateToAnimation() {
        val intent = Intent(this, ThemeActivity::class.java)
        startActivity(intent)
    }

    // User can select the time
    private fun navigateToClock() {
        // Get Current time
        val calendar: Calendar = Calendar.getInstance()
        val mHour = calendar.get(Calendar.HOUR_OF_DAY)
        val mMinute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { view, hourOfDay, minute ->
                //todo send this time to database
                // todo Database need to create
                Toast.makeText(this, "Time is $hourOfDay and $minute", Toast.LENGTH_SHORT).show()
            },
            mHour,
            mMinute,
            false
        )
        timePickerDialog.show()
    }

    // OnBackPress
    private fun navigateToHome() {
        onBackPressed()
    }
}