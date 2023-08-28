package com.quirkyalarm.screens.nextGen.home

import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.SharedPreferenceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class NgHomeViewModel @Inject constructor(private val sharedPreferenceUtils: SharedPreferenceUtils) : BaseViewModel() {

    val isFirstTimeUserFlow: Flow<Boolean> = flow {
        val isFirstTime = sharedPreferenceUtils.getBoolanValue(ConstantsAndStatics.FIRST_TIME_USER, true)
        emit(isFirstTime)
    }
}