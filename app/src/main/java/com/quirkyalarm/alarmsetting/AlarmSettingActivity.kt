package com.quirkyalarm.alarmsetting

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.dialog.AddLabelDialog
import com.quirkyalarm.dialog.adapter.RepeatAdapter
import com.quirkyalarm.dialog.adapter.SnoozeAdapter
import com.quirkyalarm.difficulty.DifficultyActivity
import com.quirkyalarm.home.HomeActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.listener.OnSnoozeListener
import com.quirkyalarm.model.*
import com.quirkyalarm.theme.ThemeActivity
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.AM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmManager
import kotlinx.android.synthetic.main.activity_alarm_setting.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.include_repeat.*
import kotlinx.android.synthetic.main.include_snooze.*
import net.cachapa.expandablelayout.ExpandableLayout
import java.util.*
import kotlin.collections.ArrayList


class AlarmSettingActivity : BaseActivity(), View.OnClickListener, ItemClickListener,
    OnSnoozeListener {
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private val fragmentManager = supportFragmentManager
    private lateinit var expandableRepeatLayout: ExpandableLayout
    private lateinit var expandableSnoozeLayout: ExpandableLayout
    private lateinit var mRepeatList: ArrayList<RepeatModel>
    private lateinit var mSnoozeList: ArrayList<SnoozeModel>
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var themeModel: ThemeModel
    private lateinit var alarmModel: AlarmModel
    private lateinit var difficultyModel: DifficultyModel
    private var currentTimeInMillis: Long = System.currentTimeMillis()
    private lateinit var snoozeModel: SnoozeModel
    private var alarmNote: String = ""
    private lateinit var setAlarmTime: String
    private var selectedRepeatList: ArrayList<String> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_setting)
        initView()
        initIntentData()
        initViewModel()
        initCurrentTime()
    }

    override fun onResume() {
        super.onResume()
        initTheme()
        initDifficultyTheme()
        initRepeatList()
        initSnoozeList()
        initAlarmNote()
        initSetAlarmRepeatDaysText()
        initSnoozeTimeText()
        initOnSuccessDeleteAlarm()
    }

    private fun initSetAlarmRepeatDaysText() {
        mRepeatList.forEach {
            if (it.isSelected) {
                selectedRepeatList.add(it.days)
            }
        }
        if (selectedRepeatList.size == 7) {
            repeat_name.text = getString(R.string.every_day)
        } else {
            repeat_name.text = android.text.TextUtils.join(" , ", selectedRepeatList)
        }
        selectedRepeatList.clear()
    }

    private fun initSnoozeTimeText() {
        snooze_name.text = snoozeModel.snoozeTime
    }

    private fun initAlarmNote() {
        alarmSettingViewModel.mutableNote.observe(this, androidx.lifecycle.Observer { note ->
            alarmNote = note!!
            if (alarmNote.isEmpty()) label_name.text = getText(R.string.no_label)
            else label_name.text = alarmNote
        })
    }

    private fun initCurrentTime() {
        val currentTime: String = alarmSettingViewModel.getCurrentTime()
        val formattedTime = currentTime.substring(0, 5).plus(currentTime.substring(8, 11))
        initSetAlarmTime(formattedTime)
    }

    private fun initSetAlarmTime(alarmTime: String) {
        setAlarmTime = alarmTime.toUpperCase()
        alarm_time.text = setAlarmTime
    }

    private fun initTheme() {
        homeViewModel.initThemeData().observe(this, androidx.lifecycle.Observer { themeList ->
            themeList?.forEach {
                if (it.isActiveTheme) {
                    themeModel = it
                    animation_name.text = themeModel.themeName
                }
            }
        })
    }

    private fun initDifficultyTheme() {
        homeViewModel.initDifficultyData()
            .observe(this, androidx.lifecycle.Observer { difficultyList ->
                difficultyList?.forEach {
                    if (it.isActive) {
                        difficultyModel = it
                        difficulty_name.text = difficultyModel.label
                    }
                }
            })
    }

    private fun initView() {
        expandableRepeatLayout = findViewById(R.id.expandable_repeat_layout)
        expandableSnoozeLayout = findViewById(R.id.expandable_snooze_layout)
        repeat_recycler_view.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        snooze_recycler_view.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        expandableRepeatLayout.setOnClickListener(this)
        back_button.setOnClickListener(this)
        alarm_time_layout.setOnClickListener(this)
        animation_layout.setOnClickListener(this)
        difficulty_layout.setOnClickListener(this)
        repeat_layout.setOnClickListener(this)
        label_layout.setOnClickListener(this)
        snooze_layout.setOnClickListener(this)
        save_alarm.setOnClickListener(this)
        delete.setOnClickListener(this)
    }

    private fun initRepeatList() {
        alarmSettingViewModel.repeatList()
            .observe(this, androidx.lifecycle.Observer { mRepeatData ->
                mRepeatList = mRepeatData!!
                repeat_recycler_view.adapter = RepeatAdapter(mRepeatData, this)
            })
    }

    private fun initSnoozeList() {
        alarmSettingViewModel.snoozeList()
            .observe(this, androidx.lifecycle.Observer { mSnoozeData ->
                mSnoozeList = mSnoozeData!!
                snoozeModel = mSnoozeList[0]
                snooze_recycler_view.adapter = SnoozeAdapter(mSnoozeData, this)
            })
    }

    private fun initIntentData() {
        if (intent.getBooleanExtra(IS_ALARM_ITEM, false)) {
            viewVisibilityIsVisible(delete)
            alarmModel = intent.getParcelableExtra(ALARM_KEY)!!
        } else {
            viewVisibilityGone(delete)
        }
    }

    private fun initViewModel() {
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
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
            R.id.save_alarm -> onSaveClick()
            R.id.expandable_repeat_layout -> navigateToAlarmRepeat()
            R.id.expandable_snooze_layout -> navigateToSnooze()
        }
    }

    private fun onSaveClick() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.save_this_alarm))
        builder.setPositiveButton(getString(R.string.save)) { _, _ ->
            onSaveAlarm()
            onPositiveButtonClick()
        }
        builder.setNegativeButton(getString(R.string.discard)) { dialog, _ ->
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

    private fun onSaveAlarm() {
        val converterUtils = ConverterUtils()
        alarmModel = AlarmModel(
            alarm_id = currentTimeInMillis,
            mAlarmTime = setAlarmTime,
            mAlarmRepeatDays = converterUtils.repeatItemListToJson(mRepeatList),
            mAlarmLabel = alarmNote,
            mAlarmStatus = true,
            snoozeModel = snoozeModel.snoozeTime,
            themeId = themeModel.themeId,
            difficultyId = difficultyModel.themeId
        )
        alarmSettingViewModel.saveAlarmIntoDB(alarmModel)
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

    private fun deleteAlarm() {
        alarmSettingViewModel.confirmDelete(true, alarmModel)
    }

    private fun navigateToSnooze() {
        if (expandableSnoozeLayout.isExpanded) {
            expandableSnoozeLayout.collapse()
            viewVisibilityGone(expandableSnoozeLayout)
        } else {
            viewVisibilityIsVisible(expandableSnoozeLayout)
            expandableSnoozeLayout.expand()
        }
    }

    private fun navigateToAlarmLabel() {
        confirmDialog(getString(R.string.alarm_label_dialog))
        val alarmLabelDialogFragment = AddLabelDialog()
        alarmLabelDialogFragment.newInstance(alarmSettingViewModel)
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }

    private fun navigateToAlarmRepeat() {
        if (expandableRepeatLayout.isExpanded) {
            expandableRepeatLayout.collapse()
            viewVisibilityGone(expandableRepeatLayout)
        } else {
            viewVisibilityIsVisible(expandableRepeatLayout)
            expandableRepeatLayout.expand()
        }
    }

    private fun navigateToAnimationDifficulty() {
        val intent = Intent(this, DifficultyActivity::class.java)
        intent.putExtra(THEME_KEY, themeModel)
        startActivity(intent)
    }

    private fun navigateToAnimation() {
        val intent = Intent(this, ThemeActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToClock() {
        // Get Current time
        val calendar: Calendar = Calendar.getInstance()
        val mHour = calendar.get(Calendar.HOUR_OF_DAY)
        val mMinute = calendar.get(Calendar.MINUTE)
        val timePickerDialog = TimePickerDialog(
            this, R.style.TimePickerStyle,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                calculateTime(hourOfDay, minute)
            },
            mHour,
            mMinute,
            false
        )
        timePickerDialog.show()
        val mNegativeButton: Button = timePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE)
        mNegativeButton.setTextColor(ContextCompat.getColor(this, R.color.grey))
        val mPositiveButton: Button = timePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE)
        mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            mNegativeButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
        }
    }

    private fun calculateTime(hourOfDay: Int, minute: Int) {
        val calendar: Calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, minute)
        val setHour = calendar.get(Calendar.HOUR)
        val hour: String
        hour = if (setHour < 9) {
            "0$setHour"
        } else {
            setHour.toString()
        }
        val setMin = calendar.get(Calendar.MINUTE)
        val min: String
        min = if (setMin < 9) {
            "0$setMin"
        } else {
            setMin.toString()
        }

        val timeSet = calendar.get(Calendar.AM_PM)
        val amOrPM: String
        amOrPM = if (timeSet == 0) {
            AM
        } else {
            PM
        }
        val selectedTime: String =
            StringBuilder().append(hour).append(':').append(min).append(" ").append(amOrPM)
                .toString()
        initSetAlarmTime(selectedTime)
        currentTimeInMillis = calendar.timeInMillis
    }

    private fun navigateToHome() {
        onBackPressed()
    }

    override fun onPositiveButtonClick() {
        QuirkyAlarmManager.setAlarmManager(this, alarmModel)
        navigateBackToHomeActivity()
    }

    private fun navigateBackToHomeActivity() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position <= mRepeatList.size) {
            mRepeatList[position].isSelected = !mRepeatList[position].isSelected
        }
        initSetAlarmRepeatDaysText()
    }

    override fun onSnoozeClick(position: Int) {
        if (position > 0 && position <= mSnoozeList.size) {
            snoozeModel = mSnoozeList[position]
        }
        initSnoozeTimeText()
    }

    private fun initOnSuccessDeleteAlarm() {
        alarmSettingViewModel.mutableOnAlarmDeleteSuccess.observe(
            this,
            androidx.lifecycle.Observer { isSuccess ->
                run {
                    if (isSuccess!!) {
                        val intent = Intent(this, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            getString(R.string.some_thing_went_wrong),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
    }
}