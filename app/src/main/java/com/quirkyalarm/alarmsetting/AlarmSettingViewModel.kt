package com.quirkyalarm.alarmsetting

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.os.Build
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.Repeat
import com.quirkyalarm.model.Snooze
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList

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