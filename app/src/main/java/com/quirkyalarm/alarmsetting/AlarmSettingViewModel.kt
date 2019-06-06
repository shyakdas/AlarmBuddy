package com.quirkyalarm.alarmsetting

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.RepeatModel

class AlarmSettingViewModel : BaseViewModel() {

    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()


    /**
     * For now, this is for test, need to set Db, can get data from DB
     */

    fun repeatList(): LiveData<ArrayList<RepeatModel>> {
        val demoList: ArrayList<RepeatModel> = ArrayList()
        demoList.add(RepeatModel("Mo", true))
        demoList.add(RepeatModel("Tu", false))
        demoList.add(RepeatModel("We", true))
        demoList.add(RepeatModel("Th", false))
        demoList.add(RepeatModel("Fr", false))
        demoList.add(RepeatModel("Sa", false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }
}