package com.quirkyalarm.screens.splash.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.screens.intro.activity.IntroductionActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.SharedPreferenceUtils
import com.quirkyalarm.screens.splash.viewmodel.SplashViewModel

class SplashActivity : AppCompatActivity() {
    private lateinit var splashViewModel: SplashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initViewModel()
        initData()
    }

    private fun initViewModel() {
        splashViewModel = ViewModelProvider(
            this,
            defaultViewModelProviderFactory
        ).get(SplashViewModel::class.java)
    }

    private fun initData() {
        splashViewModel.splash().observe(this, Observer {
            it?.let { resources ->
                if (resources) {
                    navigateToNextScreen()
                }
            }
        })
    }

    private fun navigateToNextScreen() {
        var isFirstTimeUser: Boolean
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(this)
        sharedPreferenceUtils?.let {
            isFirstTimeUser = it.getBoolanValue(QuirkyAlarmConstant.FIRST_TIME_USER, true)
            if (isFirstTimeUser) {
                navigateToIntroduction()
            } else {
                navigateToHome()
            }
        }
    }

    private fun navigateToIntroduction() {
        val intent = Intent(this, IntroductionActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun navigateToHome() {
        val homeIntent = Intent(this, HomeActivity::class.java)
        startActivity(homeIntent)
        finish()
    }
}