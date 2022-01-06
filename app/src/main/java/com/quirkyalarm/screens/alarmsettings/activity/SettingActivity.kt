package com.quirkyalarm.screens.alarmsettings.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.fragment.app.FragmentManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.addlabel.AddLabelDialog
import com.quirkyalarm.screens.alarmsettings.dialog.QuirkyAlarmTimePickerDialog
import com.quirkyalarm.screens.alarmsettings.fragment.AlarmSettingFragment
import com.quirkyalarm.screens.alarmsettings.listener.AlarmSettingListener
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.difficulty.activity.DifficultyActivity
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.screens.theme.activity.ThemeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.header_layout.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@AndroidEntryPoint
class SettingActivity : BaseActivity(R.layout.activity_setting), AlarmSettingListener,
    View.OnClickListener {

    private var fragmentManager: FragmentManager? = null
    private val alarmSettingViewModel by viewModels<AlarmSettingViewModel> { defaultViewModelProviderFactory }

    companion object {
        const val MODE_NEW_ALARM = 0
        const val MODE_EXISTING_ALARM = 1
    }

    private val themeResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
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
            if (result.resultCode == Activity.RESULT_OK) {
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
            delete.visibility = View.GONE
            alarmSettingViewModel.setAlarmDateTime(LocalDateTime.now())
            // By default snooze should ON.
            // TODO Need to handle this case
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
            val data = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)
            delete.visibility = View.VISIBLE
            assert(data != null)
            setVariablesInViewModel(
                mode = MODE_EXISTING_ALARM,
                alarmHour = data!!.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_HOUR),
                alarmMinute = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE),
                dayOfMonth = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_DAY),
                month = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MONTH),
                year = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_YEAR),
                isSnoozeOn = data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_SNOOZE_ON),
                isRepeatOn = data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_IS_REPEAT_ON),
                snoozeFreq = data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_FREQUENCY),
                snoozeIntervalInMins = data.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS),
                alarmType = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE),
                alarmVolume = data.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME),
                repeatDays = data.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS),
                alarmMessage = data.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE),
                hasUserChosenDate = data.getBoolean(ConstantsAndStatics.BUNDLE_KEY_HAS_USER_CHOSEN_DATE),
                activatedTheme = data.getInt(ConstantsAndStatics.BUNDLE_THEME),
                activatedDifficultyLevel = data.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL),
                vibrationStatus = data.getBoolean(ConstantsAndStatics.BUNDLE_VIBRATION_STATUS)
            )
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
        data.putParcelable(
            ConstantsAndStatics.BUNDLE_KEY_ALARM_TONE_URI,
            alarmSettingViewModel.getAlarmToneUri()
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
                alarmSettingViewModel.deleteAlarm()
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish()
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
        if (isSnoozeOn) {
            alarmSettingViewModel.setSnoozeFreq(snoozeFreq)
            alarmSettingViewModel.setSnoozeIntervalInMins(snoozeIntervalInMins)
        } else {
            alarmSettingViewModel.setSnoozeFreq(3)
            alarmSettingViewModel.setSnoozeIntervalInMins(5)
        }
        if (isRepeatOn && repeatDays != null) {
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
}