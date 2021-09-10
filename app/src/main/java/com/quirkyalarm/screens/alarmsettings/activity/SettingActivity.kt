package com.quirkyalarm.screens.alarmsettings.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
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
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDateTime

@AndroidEntryPoint
class SettingActivity : BaseActivity(R.layout.activity_setting), AlarmSettingListener {

    private var fragmentManager: FragmentManager? = null
    private val alarmSettingViewModel by viewModels<AlarmSettingViewModel> { defaultViewModelProviderFactory }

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
        initAlarmSettingFragment()
        alarmSettingViewModel.setAlarmDateTime(LocalDateTime.now())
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
}