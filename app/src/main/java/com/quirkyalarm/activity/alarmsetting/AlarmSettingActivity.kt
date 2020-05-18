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
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.activity.difficulty.DifficultyActivity
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.activity.theme.ThemeActivity
import com.quirkyalarm.adapter.repeat.RepeatAdapter
import com.quirkyalarm.adapter.snooze.SnoozeAdapter
import com.quirkyalarm.dialog.addlabel.AddLabelDialog
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.listener.OnSnoozeListener
import com.quirkyalarm.model.*
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_DIFFICULTY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ALARM_SAVED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.AM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.REQUEST_CODE_FOR_DIFFICULTY_LEVEL
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.REQUEST_CODE_FOR_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmManager
import com.quirkyalarm.viewmodel.alarmsetting.AlarmSettingViewModel
import com.quirkyalarm.viewmodel.home.HomeViewModel
import kotlinx.android.synthetic.main.activity_alarm_setting.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.include_repeat.*
import kotlinx.android.synthetic.main.include_snooze.*
import net.cachapa.expandablelayout.ExpandableLayout
import java.util.*
import kotlin.collections.ArrayList


open class AlarmSettingActivity : BaseActivity(), View.OnClickListener, ItemClickListener,
    OnSnoozeListener {
    open lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private val fragmentManager = supportFragmentManager
    private lateinit var expandableRepeatLayout: ExpandableLayout
    private lateinit var expandableSnoozeLayout: ExpandableLayout
    open lateinit var mRepeatList: ArrayList<RepeatModel>
    open lateinit var mSnoozeList: ArrayList<SnoozeModel>
    private lateinit var homeViewModel: HomeViewModel
    open lateinit var themeModel: ThemeModel
    private lateinit var alarmModel: AlarmModel
    open lateinit var difficultyModel: DifficultyModel
    open var currentTimeInMillis: Long = System.currentTimeMillis()
    open lateinit var snoozeModel: SnoozeModel
    open var alarmNote: String = ""
    open lateinit var setAlarmTime: String
    open var activateThemeId = 101
    open var activateDifficultyId = 101
    open var isDataChange = false
    var isExpandable: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_setting)
        initView()
        initViewModel()
        alarmSettingViewModel.getThemeForUpdate(CAT_THEME_KEY)
        alarmSettingViewModel.getDifficultyForUpdate(LABEL_LOW)
        initDataList()
        initCurrentTime()

    }

    open fun initView() {
        delete.visibility = View.GONE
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
    }

    open fun initDataList() {
        initRepeatList()
        initSnoozeList()
    }

    override fun onResume() {
        super.onResume()
        initTheme()
        initDifficultyTheme()
        initAlarmNote()
        initSetAlarmRepeatDaysText()
        initSnoozeTimeText()
        initOnSuccessDeleteAlarm()
    }

    private fun initSetAlarmRepeatDaysText() {
        val selectedRepeatList = ArrayList<String>()
        mRepeatList.forEach {
            if (it.isSelected) {
                selectedRepeatList.add(it.days.substring(0, 1))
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
        snooze_name.text = snoozeModel.snoozeTime.toString().plus(" min")
    }

    open fun initAlarmNote() {
        alarmSettingViewModel.mutableNote.observe(this, androidx.lifecycle.Observer { note ->
            if (alarmNote != note) {
                isDataChange = true
            }
            alarmNote = note
            if (alarmNote.isEmpty()) label_name.text = getText(R.string.no_label)
            else label_name.text = alarmNote
        })
    }

    open fun initCurrentTime() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = currentTimeInMillis
        calculateTime(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
    }

    open fun initSetAlarmTimeText(alarmTime: String) {
        setAlarmTime = alarmTime.toUpperCase()
        alarm_time.text = setAlarmTime
    }

    open fun initTheme() {
        alarmSettingViewModel.updateThemeModel.observe(
            this,
            androidx.lifecycle.Observer { themeData ->
                run {
                    themeModel = themeData
                    animation_name.text = themeModel.themeName
                }
            })
    }

    open fun initDifficultyTheme() {
        alarmSettingViewModel.updateDifficultyModel
            .observe(this, androidx.lifecycle.Observer { difficultyData ->
                run {
                    difficultyModel = difficultyData
                    difficulty_name.text = difficultyModel.label
                }
            })
    }

    open fun initRepeatList() {
        alarmSettingViewModel.repeatList()
            .observe(this, androidx.lifecycle.Observer { mRepeatData ->
                mRepeatList = mRepeatData
                repeat_recycler_view.adapter =
                    RepeatAdapter(
                        mRepeatData,
                        this
                    )
            })
    }

    open fun initSnoozeList() {
        alarmSettingViewModel.snoozeList()
            .observe(this, androidx.lifecycle.Observer { mSnoozeData ->
                mSnoozeList = mSnoozeData
                snoozeModel = mSnoozeList[0]
                snooze_recycler_view.adapter =
                    SnoozeAdapter(
                        mSnoozeList,
                        this
                    )
            })
    }

    private fun initViewModel() {
        alarmSettingViewModel = ViewModelProviders.of(this).get(AlarmSettingViewModel::class.java)
        homeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
    }

    override fun onClick(v: View?) {
        if (!isExpandable) {
            when (v?.id) {
                R.id.back_button -> navigateToHome()
                R.id.alarm_time_layout -> {
                    alarmSettingViewModel.alarmClockClickEvent()
                    navigateToClock()
                }
                R.id.animation_layout -> {
                    alarmSettingViewModel.alarmAnimationClickEvent()
                    navigateToAnimation()
                }
                R.id.difficulty_layout -> {
                    alarmSettingViewModel.alarmDifficultyClickEvent()
                    navigateToAnimationDifficulty()
                }
                R.id.repeat_layout -> {
                    alarmSettingViewModel.alarmRepeatClickEvent()
                    navigateToAlarmRepeat()
                }
                R.id.label_layout -> {
                    alarmSettingViewModel.alarmLabelClickEvent()
                    navigateToAlarmLabel()
                }
                R.id.snooze_layout -> {
                    alarmSettingViewModel.alarmSnoozeClickEvent()
                    navigateToSnooze()
                }
                R.id.save_alarm -> {
                    onSaveClick()
                }
                R.id.expandable_repeat_layout -> {
                    navigateToAlarmRepeat()
                }
                R.id.expandable_snooze_layout -> {
                    navigateToSnooze()
                }
            }
        } else {
            collapseExpandableView()
        }
    }

    private fun collapseExpandableView() {
        if (expandableRepeatLayout.isExpanded) expandableRepeatLayout.collapse()
        else if (expandableSnoozeLayout.isExpanded) expandableSnoozeLayout.collapse()
        isExpandable = false
        setAlphaValueForRepeat()
        setAlphaValueForSnooze()
        setButtonVisibility()
    }

    private fun onSaveClick() {
        onSaveAlarm()
        initAlarmManager()
    }

    private fun showBackPopup() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.save_this_alarm))
        builder.setPositiveButton(getString(R.string.save)) { _, _ ->
            onSaveClick()
        }
        builder.setNegativeButton(getString(R.string.discard)) { dialog, _ ->
            finish()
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
            alarmId = currentTimeInMillis,
            alarm_time_millis = currentTimeInMillis,
            mAlarmTime = setAlarmTime,
            mAlarmRepeatDays = converterUtils.repeatItemListToJson(mRepeatList),
            mAlarmLabel = alarmNote,
            mAlarmStatus = true,
            snoozeTime = snoozeModel.snoozeTime,
            themeId = themeModel.themeId,
            difficultyId = difficultyModel.difficultyId
        )
        alarmSettingViewModel.alarmSaveClickEvent(alarmModel)
        createORUpdateAlarm()
    }

    open fun createORUpdateAlarm() {
        alarmSettingViewModel.saveAlarmIntoDB(alarmModel)
    }

    private fun navigateToSnooze() {
        if (expandableSnoozeLayout.isExpanded) {
            view_six.visibility = View.VISIBLE
            expandableSnoozeLayout.collapse()
            isExpandable = false
            setAlphaValueForSnooze()
            viewVisibilityIsVisible(save_alarm)
            viewVisibilityIsVisible(bottom_view)
        } else {
            viewVisibilityGone(save_alarm)
            viewVisibilityGone(bottom_view)
            isExpandable = true
            setAlphaValueForSnooze()
            viewVisibilityIsVisible(expandableSnoozeLayout)
            view_six.visibility = View.GONE
            expandableSnoozeLayout.expand()
        }
        setButtonVisibility()
    }

    open fun navigateToAlarmLabel() {
        confirmDialog(getString(R.string.alarm_label_dialog))
        val alarmLabelDialogFragment =
            AddLabelDialog()
        alarmLabelDialogFragment.newInstance(alarmSettingViewModel, alarmNote)
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }

    private fun navigateToAlarmRepeat() {
        if (expandableRepeatLayout.isExpanded) {
            view_four.visibility = View.VISIBLE
            expandableRepeatLayout.collapse()
            viewVisibilityGone(expandableRepeatLayout)
            isExpandable = false
            setAlphaValueForRepeat()
            viewVisibilityIsVisible(save_alarm)
            viewVisibilityGone(bottom_view)
        } else {
            viewVisibilityIsVisible(bottom_view)
            isExpandable = true
            setAlphaValueForRepeat()
            viewVisibilityGone(save_alarm)
            view_four.visibility = View.GONE
            viewVisibilityIsVisible(expandableRepeatLayout)
            expandableRepeatLayout.expand()
        }
        setButtonVisibility()
    }

    private fun setButtonVisibility() {
        if (isExpandable)
            viewVisibilityGone(save_alarm)
        else
            viewVisibilityIsVisible(save_alarm)
    }

    private fun setAlphaValueForRepeat() {
        if (isExpandable) {
            alarm_time_layout.alpha = 0.3f
            animation_layout.alpha = 0.3f
            difficulty_layout.alpha = 0.3f
            label_layout.alpha = 0.3f
            snooze_layout.alpha = 0.3f
        } else {
            alarm_time_layout.alpha = 0.99f
            animation_layout.alpha = 0.99f
            difficulty_layout.alpha = 0.99f
            label_layout.alpha = 0.99f
            snooze_layout.alpha = 0.99f
        }
    }

    private fun setAlphaValueForSnooze() {
        if (isExpandable) {
            alarm_time_layout.alpha = 0.3f
            animation_layout.alpha = 0.3f
            difficulty_layout.alpha = 0.3f
            label_layout.alpha = 0.3f
            repeat_layout.alpha = 0.3f
        } else {
            alarm_time_layout.alpha = 0.99f
            animation_layout.alpha = 0.99f
            difficulty_layout.alpha = 0.99f
            label_layout.alpha = 0.99f
            repeat_layout.alpha = 0.99f
        }
    }

    private fun navigateToAnimationDifficulty() {
        val intent = Intent(this, DifficultyActivity::class.java)
        intent.putExtra(THEME_KEY, themeModel)
        intent.putExtra(ACTIVATE_DIFFICULTY, difficultyModel)
        startActivityForResult(intent, REQUEST_CODE_FOR_DIFFICULTY_LEVEL)
    }

    open fun navigateToAnimation() {
        val intent = Intent(this, ThemeActivity::class.java)
        intent.putExtra(ACTIVATE_THEME, activateThemeId)
        startActivityForResult(intent, REQUEST_CODE_FOR_THEME)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (data != null) {
            if (requestCode == REQUEST_CODE_FOR_THEME) {
                if (activateThemeId != data.getIntExtra(ACTIVATE_THEME, CAT_THEME_KEY))
                    isDataChange = true
                activateThemeId = data.getIntExtra(ACTIVATE_THEME, CAT_THEME_KEY)
                activateThemeId.let { alarmSettingViewModel.getThemeForUpdate(it) }

            } else if (requestCode == REQUEST_CODE_FOR_DIFFICULTY_LEVEL) {
                if (activateDifficultyId != data.getIntExtra(ACTIVATE_DIFFICULTY, LABEL_LOW))
                    isDataChange = true
                activateDifficultyId = data.getIntExtra(ACTIVATE_DIFFICULTY, LABEL_LOW)
                activateDifficultyId.let { alarmSettingViewModel.getDifficultyForUpdate(it) }
            }
        }
    }

    open fun navigateToClock() {
        val calendar: Calendar = Calendar.getInstance()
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

    open fun setClockView(timePickerDialog: TimePickerDialog) {
        val mNegativeButton: Button = timePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE)
        mNegativeButton.setTextColor(ContextCompat.getColor(this, R.color.grey))
        val mPositiveButton: Button = timePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE)
        mPositiveButton.setTextColor(ContextCompat.getColor(this, R.color.colorAccent))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mPositiveButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
            mNegativeButton.typeface = resources.getFont(R.font.proza_libre_semi_bold)
        }
    }

    open fun calculateTime(hourOfDay: Int, minute: Int) {
        val calendar: Calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, minute)
        var setHour = calendar.get(Calendar.HOUR_OF_DAY)

        if (setHour > 12) {
            setHour -= 12
        } else if (setHour == 0) {
            setHour += 12
        }
        val hour: String
        hour = if (setHour <= 9) {
            "0$setHour"
        } else {
            setHour.toString()
        }
        val setMin = calendar.get(Calendar.MINUTE)
        val min: String
        min = if (setMin <= 9) {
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
                .toString().trim()
        alarmSettingViewModel.onClockSetForAlarmEventLog(selectedTime)
        initSetAlarmTimeText(selectedTime)
        currentTimeInMillis = calendar.timeInMillis
    }

    private fun navigateToHome() {
        onBackPressed()
    }

    override fun initAlarmManager() {
        QuirkyAlarmManager.getInstance().setAlarmManager(this, alarmModel)
        navigateBackToHomeActivity()
    }

    open fun navigateBackToHomeActivity() {
        setResult(ALARM_SAVED)
        finish()
    }

    override fun onBackPressed() {
        if (isDataChange)
            showBackPopup()
        else
            super.onBackPressed()
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position <= mRepeatList.size) {
            isDataChange = true
            mRepeatList[position].isSelected = !mRepeatList[position].isSelected
            alarmSettingViewModel.onRepeatDaysSelectEventLog(
                mRepeatList[position].days,
                mRepeatList[position].isSelected
            )
        }
        initSetAlarmRepeatDaysText()
    }

    override fun onSnoozeClick(position: Int) {
        if (position > 0 && position <= mSnoozeList.size) {
            if (snoozeModel != mSnoozeList[position])
                isDataChange = true
            snoozeModel = mSnoozeList[position]
        }
        initSnoozeTimeText()
    }

    private fun initOnSuccessDeleteAlarm() {
        alarmSettingViewModel.mutableOnAlarmDeleteSuccess.observe(
            this,
            androidx.lifecycle.Observer { isSuccess ->
                run {
                    if (isSuccess) {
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