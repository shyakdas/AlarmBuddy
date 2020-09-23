package com.quirkyalarm.activity.alarmsetting

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.quirkyalarm.R
import com.quirkyalarm.activity.theme.ThemeActivity
import com.quirkyalarm.adapter.repeat.RepeatAdapter
import com.quirkyalarm.adapter.snooze.SnoozeAdapter
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import kotlinx.android.synthetic.main.activity_alarm_setting.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.include_repeat.*
import kotlinx.android.synthetic.main.include_snooze.*
import kotlinx.android.synthetic.main.include_volume.*
import java.util.*

class UpdateAlarmSettingActivity : AlarmSettingActivity() {
    private val converterUtils = ConverterUtils()
    private lateinit var alarmModel: AlarmModel
    private lateinit var updateAlarmModel: AlarmModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initData()
        save_alarm.text = getString(R.string.update_alarm)
        delete.setOnClickListener(this)
    }

    override fun initDataList() {
        // No Need
    }

    override fun initView() {
        super.initView()
        delete.visibility = View.VISIBLE
    }

    override fun initCurrentTime() {
        // No Need
    }

    private fun setTime() {
        val currentTime: String = alarmModel.mAlarmTime
        initSetAlarmTimeText(currentTime)
    }

    private fun initData() {
        viewVisibilityIsVisible(delete)
        alarmModel = intent.getParcelableExtra(QuirkyAlarmConstant.ALARM_KEY)!!
        activateThemeId = alarmModel.themeId
        setActivatedThemeImage()
        currentTimeInMillis = alarmModel.alarm_time_millis
        alarmSettingViewModel.getThemeForUpdate(alarmModel.themeId)
        alarmSettingViewModel.getDifficultyForUpdate(alarmModel.difficultyId)
        alarmSettingViewModel.addNoteInAlarm(alarmModel.mAlarmLabel)
        setTime()
        initRepeatList()
        initSnoozeList()
        volumePercentage = alarmModel.volume.toString().plus(" %")
        volumeValue = alarmModel.volume
        initVolumeData()
        isVibrationOn = alarmModel.vibrationStatus
        setVibrationStatus()
        setAudioManagerVolume(volumeValue)
    }

    private fun setVibrationStatus() {
        if (isVibrationOn) {
            vibrationImage.setImageResource(R.drawable.ic_vibration_white)
            vibrationImage.setBackgroundResource(R.drawable.background_circle_blue)
        } else {
            vibrationImage.setImageResource(R.drawable.ic_vibration_black)
            vibrationImage.setBackgroundResource(R.drawable.background_circle_white)
        }
    }

    override fun initRepeatList() {
        mRepeatList =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>
        repeat_recycler_view.adapter =
            RepeatAdapter(getWidthAndHeight(), mRepeatList, this)
    }

    override fun initSnoozeList() {
        alarmSettingViewModel.snoozeList().observe(this, Observer { snoozeData ->
            mSnoozeList = snoozeData
            snoozeModel = mSnoozeList[0]
            run {
                mSnoozeList.forEach {
                    if (it.snoozeTime == alarmModel.snoozeTime) {
                        it.isSelected = true
                        snoozeModel = it
                    } else {
                        it.isSelected = false
                    }
                }
                snooze_recycler_view.adapter =
                    SnoozeAdapter(
                        mSnoozeList,
                        this
                    )
            }
        })
    }

    private fun deleteAlarm() {
        alarmSettingViewModel.deleteAlarmEventLog(alarmModel)
        alarmSettingViewModel.confirmDelete(true, alarmModel)
    }

    private fun navigateToDelete() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.are_you_sure))
        builder.setPositiveButton(getString(R.string.delete)) { _, _ ->
            deleteAlarm()
            finish()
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
        super.onClick(v)
        when (v?.id) {
            R.id.delete -> navigateToDelete()
        }
    }

    override fun initAlarmManager() {
        homeViewModel.initActivatedAlarm()
        //    QuirkyAlarmManager.getInstance().setAlarmManager(this, updateAlarmModel)
        setResult(QuirkyAlarmConstant.ALARM_SAVED, intent)
        navigateBackToHomeActivity()
    }

    override fun navigateToClock() {
        val calendar: Calendar = Calendar.getInstance()
        calendar.timeInMillis = currentTimeInMillis
        val mHour = calendar.get(Calendar.HOUR_OF_DAY)
        val mMinute = calendar.get(Calendar.MINUTE)
        val timePickerDialog = TimePickerDialog(
            this, R.style.TimePickerStyle,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                isDataChange = true
                calculateTime(hourOfDay, minute)
            },
            mHour,
            mMinute,
            false
        )
        timePickerDialog.setOnDismissListener {
            alarmSettingViewModel.onClockCancelEventLog()
        }
        timePickerDialog.show()
        setClockView(timePickerDialog)
    }

    override fun createORUpdateAlarm() {
        updateAlarmModel = AlarmModel(
            alarmId = alarmModel.alarmId,
            alarm_time_millis = currentTimeInMillis,
            mAlarmTime = setAlarmTime,
            mAlarmRepeatDays = converterUtils.repeatItemListToJson(mRepeatList),
            mAlarmLabel = alarmNote,
            mAlarmStatus = true,
            snoozeTime = snoozeModel.snoozeTime,
            themeId = themeModel.themeId,
            difficultyId = difficultyModel.difficultyId,
            volume = volumeValue,
            vibrationStatus = isVibrationOn
        )
        alarmSettingViewModel.alarmUpdateClickEvent(updateAlarmModel)
        alarmSettingViewModel.saveAlarmIntoDB(updateAlarmModel)
    }

    override fun navigateToAnimation() {
        val intent = Intent(this, ThemeActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.ACTIVATE_THEME, alarmModel.themeId)
        startActivityForResult(intent, QuirkyAlarmConstant.REQUEST_CODE_FOR_THEME)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (data != null) {
            if (requestCode == QuirkyAlarmConstant.REQUEST_CODE_FOR_THEME) {
                if (activateThemeId != data.getIntExtra(
                        QuirkyAlarmConstant.ACTIVATE_THEME,
                        QuirkyAlarmConstant.CAT_THEME_KEY
                    )
                )
                    isDataChange = true
                activateThemeId = data.getIntExtra(
                    QuirkyAlarmConstant.ACTIVATE_THEME,
                    QuirkyAlarmConstant.CAT_THEME_KEY

                )
                alarmModel.themeId = activateThemeId
                activateThemeId.let { alarmSettingViewModel.getThemeForUpdate(it) }
                setActivatedThemeImage()
            } else if (requestCode == QuirkyAlarmConstant.REQUEST_CODE_FOR_DIFFICULTY_LEVEL) {
                if (activateDifficultyId != data.getIntExtra(
                        QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                        QuirkyAlarmConstant.LABEL_LOW
                    )
                )
                    isDataChange = true
                activateDifficultyId = data.getIntExtra(
                    QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                    QuirkyAlarmConstant.LABEL_LOW
                )
                alarmModel.difficultyId = activateDifficultyId
                activateDifficultyId.let { alarmSettingViewModel.getDifficultyForUpdate(it) }
            }
        }
    }
}