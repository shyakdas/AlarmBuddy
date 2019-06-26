package com.quirkyalarm.home

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.AlarmItem

class HomeViewModel : BaseViewModel() {

    private var mutableAlarmItem = MutableLiveData<ArrayList<AlarmItem>>()

    /**
     * For now, this is for test, need to set Db, can get data from DB
     */

    fun alarmList(): LiveData<ArrayList<AlarmItem>> {
        val demoList: ArrayList<AlarmItem> = ArrayList()
//        demoList.add(AlarmItem("10.40", "M , T", " Morning Run", true))
//        demoList.add(AlarmItem("12.30", "M , T, W", " Morning Run", false))
//        demoList.add(AlarmItem("06.40", "M , T, Thu", " Morning Run", true))
//        demoList.add(AlarmItem("09.40", "M , T", " Morning Run", false))
//        demoList.add(AlarmItem("05.40", "M , T", " Morning Run", true))
//        demoList.add(AlarmItem("02.40", "M , T", " Morning Run", false))
//        demoList.add(AlarmItem("12.40", "M , T", " Morning Run", true))
        mutableAlarmItem.value = demoList
        return mutableAlarmItem
    }
}