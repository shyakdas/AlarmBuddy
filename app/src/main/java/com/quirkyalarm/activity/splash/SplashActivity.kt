package com.quirkyalarm.activity.splash

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.viewmodel.splash.SplashViewModel

class SplashActivity : BaseActivity() {
    private lateinit var splashViewModel: SplashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No need to set any view, Splash View is set in style
        initViewModel()
        initData()
    }

    // Initialize the viewModel
    private fun initViewModel() {
        splashViewModel = ViewModelProviders.of(this).get(SplashViewModel::class.java)
    }

    // Initialize the viewModel data
    private fun initData() {
        splashViewModel.splash().observe(this, Observer {
            it?.let { resources ->
                if (resources) {
                    navigateToHome()
                }
            }
        })
    }

    // Navigating to Home Screen
    private fun navigateToHome() {
        val homeIntent = Intent(this, HomeActivity::class.java)
        startActivity(homeIntent)
        finish()
    }

    override fun initAlarmManager() {
    }
}