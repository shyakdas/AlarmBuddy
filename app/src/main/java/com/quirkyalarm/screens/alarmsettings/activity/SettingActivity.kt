package com.quirkyalarm.screens.alarmsettings.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.fragment.app.FragmentManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.screens.alarmsettings.fragment.AlarmSettingFragment
import com.quirkyalarm.screens.alarmsettings.listener.AlarmSettingListener
import com.quirkyalarm.screens.alarmsettings.viewmodel.AlarmSettingViewModel
import com.quirkyalarm.screens.difficulty.activity.DifficultyActivity
import com.quirkyalarm.screens.theme.activity.ThemeActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingActivity : BaseActivity(R.layout.activity_setting), AlarmSettingListener {

    private var fragmentManager: FragmentManager? = null
    private val alarmSettingViewModel by viewModels<AlarmSettingViewModel> { defaultViewModelProviderFactory }
    private var activateThemeId: Int = QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fragmentManager = supportFragmentManager
        alarmSettingViewModel.setActivatedThemeId(activateThemeId)
        initAlarmSettingFragment()
    }

    override fun onResume() {
        super.onResume()
        alarmSettingViewModel.setActivatedThemeId(activateThemeId)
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

    override fun onRequestDifficultyLevel() {
        val intent = Intent(this, DifficultyActivity::class.java)
//        intent.putExtra(QuirkyAlarmConstant.THEME_KEY, themeModel)
//        intent.putExtra(QuirkyAlarmConstant.ACTIVATE_DIFFICULTY, difficultyModel)
        difficultyResultLauncher.launch(intent)
    }

    /**
     * This is the launcher result for theme
     */

    private fun updateTheme() {

    }

    /**
     * This is launcher result for difficulty
     */
    private var difficultyResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                val data: Intent? = result.data
            }
        }

    override fun onRequestAlarmNotes() {
    }
}