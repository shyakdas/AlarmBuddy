package com.quirkyalarm.alarmsetting

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel

class AlarmSettingViewModel : BaseViewModel() {

    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()
    private var mutableDifficultyList = MutableLiveData<ArrayList<DifficultyModel>>()

    /**
     * This is repeat list
     * //todo we can also set it into string array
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

    /**
     * This is the snooze list
     * //todo we can also set it into string array
     */

    fun snoozeList(): LiveData<ArrayList<SnoozeModel>> {
        val demoList: ArrayList<SnoozeModel> = ArrayList()
        demoList.add(SnoozeModel("5 min", true))
        demoList.add(SnoozeModel("10 min", false))
        demoList.add(SnoozeModel("15 min", false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
    }

    /**
     * This is the Difficulty list
     * //todo we can also set it into string array
     */

    fun difficultyList(): LiveData<ArrayList<DifficultyModel>> {
        val demoList: ArrayList<DifficultyModel> = ArrayList()
        demoList.add(DifficultyModel("low", false))
        demoList.add(DifficultyModel("medium", true))
        demoList.add(DifficultyModel("high", false))
        mutableDifficultyList.value = demoList
        return mutableDifficultyList
    }
}