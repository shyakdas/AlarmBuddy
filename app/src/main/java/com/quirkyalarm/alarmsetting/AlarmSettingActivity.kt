package com.quirkyalarm.alarmsetting

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.View
import android.widget.Toast
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.AlarmItemModel
import com.quirkyalarm.theme.ThemeActivity
import kotlinx.android.synthetic.main.activity_alarm_setting_acitivity.*
import kotlinx.android.synthetic.main.header_layout.*
import java.util.*

class AlarmSettingActivity : BaseActivity(), View.OnClickListener {

    private lateinit var alarmItemModel: AlarmItemModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_setting_acitivity)
        back_button.setOnClickListener(this)
        alarm_time_layout.setOnClickListener(this)
        animation_layout.setOnClickListener(this)
        difficulty_layout.setOnClickListener(this)
        repeat_layout.setOnClickListener(this)
        label_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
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
        }
    }

    // User can set the snooze time
    private fun navigateToSnooze() {
        val snoozeDialog: AlertDialog =
            showSnoozeAlertDialog {

                cancelable = true
            }
        //  and showing
        snoozeDialog.show()
    }

    // User can set the alarm label¬
    private fun navigateToAlarmLabel() {

        val labelDialog: AlertDialog = showLabelAlertDialog {

            cancelable = false

            closeIconClickListener {
                //  showVLog("Notes Dialog close icon clicked")
            }

            doneIconClickListener {
                //  showVLog("Notes Dialog done icon clicked")
            }
        }
        //  and showing
        labelDialog.show()
    }

    // User can select multiple days to repeat alarm
    private fun navigateToAlarmRepeat() {

        val repeatDialog: AlertDialog = showRepeatAlertDialog {callingActivity

            cancelable = true
        }
        //  and showing
        repeatDialog.show()

    }

    // User can select the difficulty level of theme
    private fun navigateToAnimationDifficulty() {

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