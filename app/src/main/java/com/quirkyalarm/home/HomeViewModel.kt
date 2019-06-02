package com.quirkyalarm.home

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.AlarmItemModel

class HomeViewModel : BaseViewModel() {

    private var mutableAlarmItem = MutableLiveData<ArrayList<AlarmItemModel>>()

    /**
     * For now, this is for test, need to set Db, can get data from DB
     */

    fun alarmList(): LiveData<ArrayList<AlarmItemModel>> {
        val demoList: ArrayList<AlarmItemModel> = ArrayList()
        demoList.add(AlarmItemModel("10.40", "M , T", " Morning Run", true))
        demoList.add(AlarmItemModel("12.30", "M , T, W", " Morning Run", false))
        demoList.add(AlarmItemModel("06.40", "M , T, Thu", " Morning Run", true))
        demoList.add(AlarmItemModel("09.40", "M , T", " Morning Run", false))
        demoList.add(AlarmItemModel("05.40", "M , T", " Morning Run", true))
        demoList.add(AlarmItemModel("02.40", "M , T", " Morning Run", false))
        demoList.add(AlarmItemModel("12.40", "M , T", " Morning Run", true))

        mutableAlarmItem.value = demoList
        return mutableAlarmItem
    }
}