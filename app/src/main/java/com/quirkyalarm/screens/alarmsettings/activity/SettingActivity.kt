package com.quirkyalarm.screens.alarmsettings.activity

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.addlabel.AddLabelDialog
import com.quirkyalarm.screens.alarmsettings.dialog.AlarmDeleteDialog
import com.quirkyalarm.screens.alarmsettings.dialog.DialogListener
import com.quirkyalarm.screens.alarmsettings.dialog.QuirkyAlarmTimePickerDialog
import com.quirkyalarm.screens.alarmsettings.dialog.UpdateAlarmDialog
import com.quirkyalarm.screens.alarmsettings.fragment.AlarmSettingFragment
import com.quirkyalarm.screens.alarmsettings.listener.AlarmDeleteListener
import com.quirkyalarm.screens.alarmsettings.listener.AlarmSettingListener
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.difficulty.activity.DifficultyActivity
import com.quirkyalarm.screens.theme.activity.ThemeActivity
import com.quirkyalarm.utils.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.header_layout.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@ExperimentalCoroutinesApi
@AndroidEntryPoint
class SettingActivity : BaseActivity(R.layout.activity_setting), AlarmSettingListener,
    View.OnClickListener, DialogListener, AlarmDeleteListener {

    private var fragmentManager: FragmentManager? = null
    private val alarmSettingViewModel by viewModels<AlarmSettingViewModel> { defaultViewModelProviderFactory }
    private var isUpdateAlarm: Boolean = false
    private var updateBundleData: Bundle? = null

    companion object {
        const val MODE_NEW_ALARM = 0
        const val MODE_EXISTING_ALARM = 1
    }

    private val themeResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    alarmSettingViewModel.setActivatedThemeId(
                        it.getIntExtra(
                            QuirkyAlarmConstant.ACTIVATE_THEME,
                            QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
                        )
                    )
                }
            }
        }

    private var difficultyResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    alarmSettingViewModel.setActivatedDifficultyLevelId(
                        it.getIntExtra(
                            QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                            QuirkyAlarmConstant.LABEL_LOW
                        )
                    )
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fragmentManager = supportFragmentManager
        initListener()
        if (intent.action == ConstantsAndStatics.ACTION_NEW_ALARM) {
            isUpdateAlarm = false
            delete.visibility = View.GONE
            alarmSettingViewModel.setAlarmDateTime(LocalDateTime.now())
            // By default snooze should ON.
            alarmSettingViewModel.setIsSnoozeOn(false)
            // By default value of snooze
            alarmSettingViewModel.setSnoozeIntervalInMins(5)
            // By default snooze freq is 3
            alarmSettingViewModel.setSnoozeFreq(3)
            // By default alarm volume time is 50
            alarmSettingViewModel.setAlarmVolume(QuirkyAlarmUtils.getSystemCurrentVolume(this))
            // By default alarm repeat is OFF
            alarmSettingViewModel.setIsRepeatOn(false)
            // By default vibration will be ON
            alarmSettingViewModel.setAlarmVibration(true)
            // By Default theme
            alarmSettingViewModel.setActivatedThemeId(QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY)
            alarmSettingViewModel.setAlarmType(ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY)
            alarmSettingViewModel.setAlarmToneUri(Settings.System.DEFAULT_ALARM_ALERT_URI)
            alarmSettingViewModel.setMode(MODE_NEW_ALARM)
        } else if (intent.action == ConstantsAndStatics.ACTION_EXISTING_ALARM) {
            updateBundleData =
                intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)
            delete.visibility = View.VISIBLE
            isUpdateAlarm = true
            assert(updateBundleData != null)
            updateBundleData?.let {
                setVariablesInViewModel(
                    mode = MODE_EXISTING_ALARM,
                    alarmHour = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
                    alarmMinute = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE),
                    dayOfMonth = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY),
                    month = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH),
                    year = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR),
                    isSnoozeOn = it.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON),
                    isRepeatOn = it.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON),
                    snoozeFreq = it.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY),
                    snoozeIntervalInMins = it.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS),
                    alarmType = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE),
                    alarmVolume = it.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
                    repeatDays = it.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS),
                    alarmMessage = it.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE),
                    hasUserChosenDate = it.getBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE),
                    activatedTheme = it.getInt(ConstantsAndStatics.BUNDLE_THEME),
                    activatedDifficultyLevel = it.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL),
                    vibrationStatus = it.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS)
                )
            }
        }
        initAlarmSettingFragment()
    }

    private fun initListener() {
        back_button.setOnClickListener(this)
        delete.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        alarmSettingViewModel.setActivatedThemeId(alarmSettingViewModel.getActivatedThemeId())
        alarmSettingViewModel.setActivatedDifficultyLevelId(alarmSettingViewModel.getActivatedDifficultyLevelId())
    }

    private fun initAlarmSettingFragment() {
        fragmentManager?.beginTransaction()
            ?.replace(R.id.setting_fragment, AlarmSettingFragment())
            ?.commit()
    }

    override fun onSaveButtonClick() {
        val data = getCurrentAlarmData()

        if (alarmSettingViewModel.getMode() == MODE_EXISTING_ALARM) {
            data.putInt(
                ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_HOUR,
                alarmSettingViewModel.getOldAlarmHour()
            )
            data.putInt(
                ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_MINUTE,
                alarmSettingViewModel.getOldAlarmMinute()
            )
        }

        if (isUpdateAlarm) {
            if (!alarmSettingViewModel.equalBundles(updateBundleData!!, data)) {
                confirmDialog(getString(R.string.update_alarm))
                val updateAlarm = UpdateAlarmDialog(this)
                updateAlarm.newInstance(this)
                updateAlarm.show(fragmentManager!!, getString(R.string.update_alarm))
            } else {
                navigateToHomeActivity(data)
            }
        } else {
            navigateToHomeActivity(data)
        }

        // Track event
        trackClickEventWithData(QuirkyAnalyticsEventsKey.SAVE_ALARM, data.toString())
    }

    private fun getCurrentAlarmData(): Bundle {
        val data = Bundle()
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR,
            alarmSettingViewModel.getAlarmDateTime()!!.hour
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE,
            alarmSettingViewModel.getAlarmDateTime()!!.minute
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY,
            alarmSettingViewModel.getAlarmDateTime()!!.dayOfMonth
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH,
            alarmSettingViewModel.getAlarmDateTime()!!.monthValue
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR,
            alarmSettingViewModel.getAlarmDateTime()!!.year
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE,
            alarmSettingViewModel.getAlarmType()
        )
        data.putBoolean(
            ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON,
            alarmSettingViewModel.getIsSnoozeOn()
        )
        data.putBoolean(
            ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON,
            alarmSettingViewModel.getIsRepeatOn()
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME,
            alarmSettingViewModel.getAlarmVolume()
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS,
            alarmSettingViewModel.getSnoozeIntervalInMins()
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY,
            alarmSettingViewModel.getSnoozeFreq()
        )
        data.putIntegerArrayList(
            ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS,
            alarmSettingViewModel.getRepeatDays()
        )
        data.putString(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE,
            alarmSettingViewModel.getNoteForAlarm()
        )
        data.putBoolean(
            ConstantsAndStatics.BUNDLE_VIBRATION_STATUS,
            alarmSettingViewModel.getAlarmVibrationStatus()
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL,
            alarmSettingViewModel.getActivatedDifficultyLevelId()
        )
        data.putInt(
            ConstantsAndStatics.BUNDLE_THEME,
            alarmSettingViewModel.getActivatedThemeId()
        )
        if (alarmSettingViewModel.getIsRepeatOn()) {
            data.putBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE, false)
        } else {
            data.putBoolean(
                ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE,
                alarmSettingViewModel.getHasUserChosenDate()
            )
        }

        if (alarmSettingViewModel.getMode() == MODE_EXISTING_ALARM) {
            data.putInt(
                ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_HOUR,
                alarmSettingViewModel.getOldAlarmHour()
            )
            data.putInt(
                ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_MINUTE,
                alarmSettingViewModel.getOldAlarmMinute()
            )
        }
        return data
    }

    override fun onBackPressed() {
        if (isUpdateAlarm) {
            if (alarmSettingViewModel.equalBundles(updateBundleData!!, getCurrentAlarmData())) {
                confirmDialog(getString(R.string.update_alarm))
                val updateAlarm = UpdateAlarmDialog(this, true)
                updateAlarm.newInstance(this)
                updateAlarm.show(fragmentManager!!, getString(R.string.update_alarm))
            } else {
                super.onBackPressed()
            }
        } else {
            super.onBackPressed()
        }
    }

    private fun navigateToHomeActivity(data: Bundle) {
        val intent = Intent().putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, data)
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onRequestAlarmTheme() {
        val intent = Intent(this, ThemeActivity::class.java)
        intent.putExtra(
            QuirkyAlarmConstant.ACTIVATE_THEME,
            alarmSettingViewModel.getActivatedThemeId()
        )
        themeResultLauncher.launch(intent)
    }

    override fun onRequestDifficultyLevel(
        themeModel: ThemeModel,
        difficultyModel: DifficultyModel
    ) {
        val intent = Intent(this, DifficultyActivity::class.java)
        intent.putExtra(QuirkyAlarmConstant.THEME_KEY, themeModel)
        intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, difficultyModel)
        difficultyResultLauncher.launch(intent)
    }

    override fun onRequestAlarmNotes(alarmNote: String) {
        confirmDialog(getString(R.string.alarm_label_dialog))
        val alarmLabelDialogFragment =
            AddLabelDialog()
        alarmLabelDialogFragment.newInstance(alarmNote)
        alarmLabelDialogFragment.show(fragmentManager!!, getString(R.string.alarm_label_dialog))
    }

    override fun onRequestAlarmTime() {
        confirmDialog(getString(R.string.alarm_time_dialog))
        val alarmTimePicker = QuirkyAlarmTimePickerDialog()
        alarmTimePicker.newInstance()
        alarmTimePicker.show(fragmentManager!!, getString(R.string.alarm_time_dialog))
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button -> {
                finish()
            }
            R.id.delete -> {
                val alarmTimePicker = AlarmDeleteDialog(this)
                alarmTimePicker.newInstance(this)
                alarmTimePicker.show(fragmentManager!!, getString(R.string.alarm_time_dialog))
            }
        }
    }

    private fun setVariablesInViewModel(
        mode: Int,
        alarmHour: Int,
        alarmMinute: Int,
        dayOfMonth: Int,
        month: Int,
        year: Int,
        isSnoozeOn: Boolean,
        isRepeatOn: Boolean,
        snoozeFreq: Int,
        snoozeIntervalInMins: Int,
        alarmType: Int,
        alarmVolume: Int,
        repeatDays: ArrayList<Int>?,
        alarmMessage: String?,
        hasUserChosenDate: Boolean,
        activatedTheme: Int,
        activatedDifficultyLevel: Int,
        vibrationStatus: Boolean
    ) {
        alarmSettingViewModel.setMode(mode)
        alarmSettingViewModel.setAlarmDateTime(
            LocalDateTime.of(
                year,
                month,
                dayOfMonth,
                alarmHour,
                alarmMinute
            )
        )
        alarmSettingViewModel.setIsSnoozeOn(isSnoozeOn)
        alarmSettingViewModel.setIsRepeatOn(isRepeatOn)
        alarmSettingViewModel.setAlarmType(alarmType)
        alarmSettingViewModel.setAlarmVolume(alarmVolume)
        alarmSettingViewModel.setSnoozeFreq(snoozeFreq)
        alarmSettingViewModel.setSnoozeIntervalInMins(snoozeIntervalInMins)
        if (repeatDays != null) {
            alarmSettingViewModel.setRepeatDays(repeatDays)
        } else {
            alarmSettingViewModel.setRepeatDays(null)
        }
        alarmSettingViewModel.setIsChosenDateToday(
            alarmSettingViewModel.getAlarmDateTime()?.toLocalDate()!!.equals(LocalDate.now())
        )
        if (alarmSettingViewModel.getIsChosenDateToday()) {
            alarmSettingViewModel.setMinDate(
                alarmSettingViewModel.getAlarmDateTime()!!.toLocalDate()
            )
        } else {
            if (!alarmSettingViewModel.getAlarmDateTime()?.toLocalTime()!!
                    .isAfter(LocalTime.now())
            ) {
                alarmSettingViewModel.setMinDate(LocalDate.now().plusDays(1))
            } else {
                alarmSettingViewModel.setMinDate(LocalDate.now())
            }
        }
        alarmSettingViewModel.setNoteInAlarm(alarmMessage!!)
        alarmSettingViewModel.setHasUserChosenDate(hasUserChosenDate)
        if (mode == MODE_EXISTING_ALARM) {
            alarmSettingViewModel.setOldAlarmHour(alarmHour)
            alarmSettingViewModel.setOldAlarmMinute(alarmMinute)
        }
        alarmSettingViewModel.setActivatedThemeId(activatedTheme)
        alarmSettingViewModel.setActivatedDifficultyLevelId(activatedDifficultyLevel)
        alarmSettingViewModel.setAlarmVibration(vibrationStatus)
    }

    override fun onUpdateDialogSaveButtonClicked() {
        isUpdateAlarm = false
        onSaveButtonClick()
    }

    override fun onDiscardClick() {
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        QuirkyAlarmExoPlayer.releasePlayer()
    }

    override fun onAlarmItemDelete() {
        alarmSettingViewModel.deleteAlarm().observe(this) {
            if (it) {
                val bundle = Bundle()
                bundle.putInt(
                    ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_HOUR,
                    alarmSettingViewModel.getOldAlarmHour()
                )
                bundle.putInt(
                    ConstantsAndStatics.BUNDLE_KEY_OLD_ALARM_MINUTE,
                    alarmSettingViewModel.getOldAlarmMinute()
                )
                bundle.putBoolean(ConstantsAndStatics.BUNDLE_KEY_ALARM_DELETE, true)
                val intent = Intent()
                intent.putExtra(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS, bundle)
                setResult(RESULT_OK, intent)
                finish()
                // Track event
                trackClickEventWithData(
                    QuirkyAnalyticsEventsKey.DELETE_ALARM,
                    bundle.toString()
                )
            }
        }
    }
}