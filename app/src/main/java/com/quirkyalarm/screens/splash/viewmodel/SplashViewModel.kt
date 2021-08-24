package com.quirkyalarm.screens.splash.viewmodel

import android.content.Context
import androidx.lifecycle.liveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.screens.splash.SplashEnum
import com.quirkyalarm.utils.QuirkyAlarmSharedPref
import com.quirkyalarm.utils.SharedPreferenceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Splash ViewModel which will take decisions on screen to navigate with some delay
 */
@HiltViewModel
class SplashViewModel @Inject constructor(@ApplicationContext context: Context) : BaseViewModel() {

    companion object {
        const val SPLASH_CONSTANT: Long = 500
    }

    var splashData = liveData(Dispatchers.IO) {
        delay(SPLASH_CONSTANT)
        if (isFirstTimeUser((context))) {
            emit(SplashEnum.INTRODUCTION)
        } else {
            emit(SplashEnum.HOME)
        }
    }

    /**
     * Need to identify the user status,
     * if new user we need to navigate to Introduction activity after splash screen
     * else need to navigate the user to Home activity
     */
    // TODO Need to test this method with Junit
    private fun isFirstTimeUser(context: Context): Boolean {
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(context)
        sharedPreferenceUtils?.let {
            return it.getBoolanValue(QuirkyAlarmSharedPref.FIRST_TIME_USER, true)
        }
        return false
    }
}