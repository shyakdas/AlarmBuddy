package com.quirkyalarm.screens.splash.viewmodel

import android.app.Application
import android.os.Handler
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SPLASH_CONSTANT

class SplashViewModel(application: Application) : BaseViewModel(application) {
    private var mSplashData = MutableLiveData<Boolean>()

    fun splash(): LiveData<Boolean> {
        Handler().postDelayed({
            run {
                mSplashData.value = true
            }
        }, SPLASH_CONSTANT)

        return mSplashData;
    }
}