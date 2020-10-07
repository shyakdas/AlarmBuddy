package com.quirkyalarm.activity.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.activity.introduction.IntroductionActivity
import com.quirkyalarm.viewmodel.splash.SplashViewModel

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
                    navigateToHome()
                }
            }
        })
    }

    private fun navigateToHome() {
        val homeIntent = Intent(this, IntroductionActivity::class.java)
        startActivity(homeIntent)
        finish()
    }
}