package com.quirkyalarm.screens.splash.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.screens.intro.activity.IntroductionActivity
import com.quirkyalarm.screens.splash.SplashEnum
import com.quirkyalarm.screens.splash.viewmodel.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initSplash()
    }

    /**
     * Observing the data to navigate
     */
    private fun initSplash() {
        splashViewModel.splashData.observe(this) { splashEnum ->
            splashEnum?.let {
                when (it) {
                    SplashEnum.INTRODUCTION -> navigateToIntroduction()
                    SplashEnum.HOME -> navigateToHome()
                }
            }
        }
    }

    /**
     * Navigate to Introduction Activity
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun navigateToIntroduction() {
        val intent = Intent(this, IntroductionActivity::class.java)
        startActivity(intent)
        finish()
    }

    /**
     * Navigate to Home Activity
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun navigateToHome() {
        val homeIntent = Intent(this, HomeActivity::class.java)
        startActivity(homeIntent)
        finish()
    }
}