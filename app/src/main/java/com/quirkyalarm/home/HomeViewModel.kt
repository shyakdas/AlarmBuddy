package com.quirkyalarm.home

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.AlarmItem

class HomeViewModel : BaseViewModel() {

    private var mutableAlarmItem = MutableLiveData<ArrayList<AlarmItem>>()

    fun alarmList(): LiveData<ArrayList<AlarmItem>> {
        return mutableAlarmItem
    }
}