package com.quirkyalarm.alarmsetting

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.Difficulty
import com.quirkyalarm.model.Repeat
import com.quirkyalarm.model.Snooze

class AlarmSettingViewModel : BaseViewModel() {

    private var mutableRepeatItem = MutableLiveData<ArrayList<Repeat>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<Snooze>>()

    /**
     * This is repeat list
     */

    fun repeatList(): LiveData<ArrayList<Repeat>> {
        val demoList: ArrayList<Repeat> = ArrayList()
        demoList.add(Repeat("M", true))
        demoList.add(Repeat("T", false))
        demoList.add(Repeat("W", true))
        demoList.add(Repeat("T", false))
        demoList.add(Repeat("F", false))
        demoList.add(Repeat("S", false))
        demoList.add(Repeat("S", false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    /**
     * This is the snooze list
     */

    fun snoozeList(): LiveData<ArrayList<Snooze>> {
        val demoList: ArrayList<Snooze> = ArrayList()
        demoList.add(Snooze("5 min", true))
        demoList.add(Snooze("10 min", false))
        demoList.add(Snooze("15 min", false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
    }
}