package com.quirkyalarm.screens.alarmsettings.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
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
import com.quirkyalarm.screens.theme.activity.ThemeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.header_layout.*
import java.time.LocalDateTime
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

    // Initializing the values
    private var activateThemeId: Int = QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
    private var activateDiffId: Int = QuirkyAlarmConstant.LABEL_LOW

    private val themeResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    activateThemeId = it.getIntExtra(
                        QuirkyAlarmConstant.ACTIVATE_THEME,
                        QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
                    )
                }
            }
        }

    private var difficultyResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent: Intent? = result.data
                intent?.let {
                    activateDiffId = it.getIntExtra(
                        QuirkyAlarmConstant.ACTIVATE_DIFFICULTY,
                        QuirkyAlarmConstant.LABEL_LOW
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
            alarmSettingViewModel.setIsSnoozeOn(true)
            // By default value of snooze
            alarmSettingViewModel.setSnoozeIntervalInMins(1)
            // By default snooze freq is 3
            alarmSettingViewModel.setSnoozeFreq(3)
            // By default alarm volume time is 50
            alarmSettingViewModel.setAlarmVolume(50)
            // By default alarm repeat is OFF
            alarmSettingViewModel.setIsRepeatOn(false)
            // By default vibration will be ON
            alarmSettingViewModel.setAlarmVibration(true)
            // TODO Need to fix
            alarmSettingViewModel.setAlarmType(ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY)
            alarmSettingViewModel.setAlarmToneUri(Settings.System.DEFAULT_ALARM_ALERT_URI)
            alarmSettingViewModel.setMode(MODE_NEW_ALARM)
        } else if (intent.action == ConstantsAndStatics.ACTION_EXISTING_ALARM) {
            val data = intent.extras?.getBundle(ConstantsAndStatics.BUNDLE_KEY_ALARM_DETAILS)

        }
        initAlarmSettingFragment()
    }

    private fun initListener() {
        back_button.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        alarmSettingViewModel.setActivatedThemeId(activateThemeId)
        alarmSettingViewModel.setActivatedDifficultyLevelId(activateDiffId)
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
        data.putInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_TYPE, alarmSettingViewModel.getAlarmType())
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
        intent.putExtra(QuirkyAlarmConstant.ACTIVATE_THEME, activateThemeId)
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
        }
    }
}