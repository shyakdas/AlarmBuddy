package com.quirkyalarm.splash

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.os.Handler
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SPLASH_CONSTANT

class SplashViewModel : BaseViewModel() {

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