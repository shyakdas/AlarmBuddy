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
    private var mutableDifficultyList = MutableLiveData<ArrayList<Difficulty>>()

    /**
     * This is repeat list
     * //todo we can also set it into string array
     */

    fun repeatList(): LiveData<ArrayList<Repeat>> {
        val demoList: ArrayList<Repeat> = ArrayList()
        demoList.add(Repeat("Mo", true))
        demoList.add(Repeat("Tu", false))
        demoList.add(Repeat("We", true))
        demoList.add(Repeat("Th", false))
        demoList.add(Repeat("Fr", false))
        demoList.add(Repeat("Sa", false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    /**
     * This is the snooze list
     * //todo we can also set it into string array
     */

    fun snoozeList(): LiveData<ArrayList<Snooze>> {
        val demoList: ArrayList<Snooze> = ArrayList()
        demoList.add(Snooze("5 min", true))
        demoList.add(Snooze("10 min", false))
        demoList.add(Snooze("15 min", false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
    }

    /**
     * This is the Difficulty list
     * //todo we can also set it into string array
     */

    fun difficultyList(): LiveData<ArrayList<Difficulty>> {
        val demoList: ArrayList<Difficulty> = ArrayList()
        demoList.add(Difficulty("low", false))
        demoList.add(Difficulty("medium", true))
        demoList.add(Difficulty("high", false))
        mutableDifficultyList.value = demoList
        return mutableDifficultyList
    }
}