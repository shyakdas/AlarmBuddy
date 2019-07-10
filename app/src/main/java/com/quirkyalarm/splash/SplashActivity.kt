package com.quirkyalarm.splash

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.home.HomeActivity

class SplashActivity : BaseActivity() {
    override fun onPositiveButtonClick() {

    }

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
}