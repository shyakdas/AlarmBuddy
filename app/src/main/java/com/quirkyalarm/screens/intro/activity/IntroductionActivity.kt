package com.quirkyalarm.screens.intro.activity

import android.os.Bundle
import androidx.activity.viewModels
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.screens.intro.fragment.IntroWelcomeFragment
import com.quirkyalarm.screens.intro.viewmodel.IntroductionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi

@ExperimentalCoroutinesApi
@AndroidEntryPoint
class IntroductionActivity : BaseActivity(R.layout.activity_introduction) {

    private val introductionViewModel by viewModels<IntroductionViewModel> { defaultViewModelProviderFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        initThemeAndDifficultyData()
    }

    private fun initThemeAndDifficultyData() {
        introductionViewModel.saveTheme()
        introductionViewModel.saveDifficulty()
    }

    override fun initView() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.introductionFragment, IntroWelcomeFragment()).addToBackStack(null)
            .commit()
        supportFragmentManager.executePendingTransactions()
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 2) {
            supportFragmentManager.popBackStack()
        } else {
            finish()
        }
    }
}