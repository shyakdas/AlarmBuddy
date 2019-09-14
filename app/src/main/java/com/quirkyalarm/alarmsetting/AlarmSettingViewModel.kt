package com.quirkyalarm.alarmsetting

import android.app.Application
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.os.Build
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList

class AlarmSettingViewModel(application: Application) : BaseViewModel(application) {

    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()

    /**
     * This is repeat list
     */

    fun repeatList(): LiveData<ArrayList<RepeatModel>> {
        val demoList: ArrayList<RepeatModel> = ArrayList()
        demoList.add(RepeatModel("M", true))
        demoList.add(RepeatModel("T", false))
        demoList.add(RepeatModel("W", true))
        demoList.add(RepeatModel("T", false))
        demoList.add(RepeatModel("F", false))
        demoList.add(RepeatModel("S", false))
        demoList.add(RepeatModel("S", false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    /**
     * This is the snooze list
     */

    fun snoozeList(): LiveData<ArrayList<SnoozeModel>> {
        val demoList: ArrayList<SnoozeModel> = ArrayList()
        demoList.add(SnoozeModel("5 min", true))
        demoList.add(SnoozeModel("10 min", false))
        demoList.add(SnoozeModel("15 min", false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
    }


    fun getCurrentTime(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val current = LocalDateTime.now()
            val formatter = DateTimeFormatter.ofPattern("hh:mm:ss a")
            val currentTime: String = current.format(formatter)
            currentTime
        } else {
            val date = Date()
            val formatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
            val currentTime: String = formatter.format(date)
            currentTime
        }
    }
}