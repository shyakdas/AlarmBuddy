package com.quirkyalarm.viewmodel.splash

import android.app.Application
import android.os.Handler
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.viewholder.base.BaseViewModel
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