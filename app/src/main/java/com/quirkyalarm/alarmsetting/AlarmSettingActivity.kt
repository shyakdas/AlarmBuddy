package com.quirkyalarm.alarmsetting

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.widget.Toast
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.dialog.AddLabelDialog
import com.quirkyalarm.dialog.DeleteDialog
import com.quirkyalarm.dialog.adapter.RepeatAdapter
import com.quirkyalarm.dialog.adapter.SnoozeAdapter
import com.quirkyalarm.difficulty.DifficultyActivity
import com.quirkyalarm.home.HomeActivity
import com.quirkyalarm.home.HomeViewModel
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.theme.ThemeActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.IS_ALARM_ITEM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.activity_alarm_setting.*
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.android.synthetic.main.include_repeat.*
import kotlinx.android.synthetic.main.include_snooze.*
import net.cachapa.expandablelayout.ExpandableLayout
import java.util.*


class AlarmSettingActivity : BaseActivity(), View.OnClickListener, ItemClickListener {
    private lateinit var alarmSettingViewModel: AlarmSettingViewModel
    private val fragmentManager = supportFragmentManager
    private lateinit var expandableRepeatLayout: ExpandableLayout
    private lateinit var expandableSnoozeLayout: ExpandableLayout
    private lateinit var mRepeatList: ArrayList<RepeatModel>
    private lateinit var mSnoozeList: ArrayList<SnoozeModel>
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var themeModel: ThemeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_setting)
        initView()
        initIntentData()
        initViewModel()
    }

    override fun onResume() {
        super.onResume()
        initSetCurrentTime()
        initTheme()
        initDifficultyTheme()
        initRepeatList()
        initSnoozeList()
    }

    private fun initSetCurrentTime() {
        val time = alarmSettingViewModel.getCurrentTime()
        val formatTime = time.substring(0, 5).plus(time.substring(8, 11))
        alarm_time.text = formatTime
    }

    private fun initTheme() {
        homeViewModel.initThemeData().observe(this, android.arch.lifecycle.Observer { themeList ->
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
            .observe(this, android.arch.lifecycle.Observer { difficultyList ->
                difficultyList?.forEach {
                    if (it.isActive) {
                        val difficultyModel = it
                        difficulty_name.text = difficultyModel.label
                    }
                }
            })
    }

    private fun initView() {
        expandableRepeatLayout = findViewById(R.id.expandable_repeat_layout)
        expandableSnoozeLayout = findViewById(R.id.expandable_snooze_layout)
        repeat_recycler_view.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        snooze_recycler_view.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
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
            .observe(this, android.arch.lifecycle.Observer { mRepeatData ->
                mRepeatList = mRepeatData!!
                repeat_recycler_view.adapter = RepeatAdapter(mRepeatData, this)
            })
    }

    private fun initSnoozeList() {
        alarmSettingViewModel.snoozeList()
            .observe(this, android.arch.lifecycle.Observer { mSnoozeData ->
                mSnoozeList = mSnoozeData!!
                snooze_recycler_view.adapter = SnoozeAdapter(mSnoozeData, this)
            })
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
            R.id.save_alarm -> saveAlarm()
            R.id.expandable_repeat_layout -> navigateToAlarmRepeat()
            R.id.expandable_snooze_layout -> navigateToSnooze()
        }
    }

    // Save the alarm
    private fun saveAlarm() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.save_this_alarm))
        builder.setPositiveButton(getString(R.string.save)) { dialog, which ->
            // todo save to db
            onPositiveButtonClick()
        }
        builder.setNegativeButton(getString(R.string.cancel)) { dialog, which ->
            dialog.dismiss()
        }
        builder.show()
    }

    // Navigate to Delete Dialog Fragment
    private fun navigateToDelete() {
        removeFragment(getString(R.string.delete_dialog))
        val deleteDialogFragment = DeleteDialog()
        deleteDialogFragment.newInstance(alarmSettingViewModel)
        deleteDialogFragment.show(fragmentManager, getString(R.string.delete_dialog))
    }

    // User can set the snooze time
    private fun navigateToSnooze() {
        if (expandableSnoozeLayout.isExpanded) {
            expandableSnoozeLayout.collapse()
            viewVisibilityGone(expandableSnoozeLayout)
        } else {
            viewVisibilityIsVisible(expandableSnoozeLayout)
            expandableSnoozeLayout.expand()
        }
    }

    // User can set the alarm label¬
    private fun navigateToAlarmLabel() {
        removeFragment(getString(R.string.alarm_label_dialog))
        val alarmLabelDialogFragment = AddLabelDialog()
        alarmLabelDialogFragment.newInstance(alarmSettingViewModel)
        alarmLabelDialogFragment.show(fragmentManager, getString(R.string.alarm_label_dialog))
    }

    // User can select multiple days to repeat alarm
    private fun navigateToAlarmRepeat() {
        if (expandableRepeatLayout.isExpanded) {
            expandableRepeatLayout.collapse()
            viewVisibilityGone(expandableRepeatLayout)
        } else {
            viewVisibilityIsVisible(expandableRepeatLayout)
            expandableRepeatLayout.expand()
        }
    }

    // User can select the difficulty level of theme
    private fun navigateToAnimationDifficulty() {
        val intent = Intent(this, DifficultyActivity::class.java)
        intent.putExtra(THEME_KEY, themeModel)
        startActivity(intent)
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
        val mHour = calendar.get(Calendar.HOUR)
        val mMinute = calendar.get(Calendar.MINUTE)
        val mSeconds = calendar.get(Calendar.SECOND)

        val timePickerDialog = TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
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

    // On PositiveBottom click on Save
    override fun onPositiveButtonClick() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onItemClick(position: Int) {
        if (position >= 0 && position <= mRepeatList.size) {
            mRepeatList[position].isSelected = !mRepeatList[position].isSelected
        }
    }
}