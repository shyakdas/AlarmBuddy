package com.quirkyalarm.alarmsetting

import android.app.Application
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.os.Build
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList


class AlarmSettingViewModel(application: Application) : BaseViewModel(application) {
    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()
    var mutableNote = MutableLiveData<String>()
    private var quirkyDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(application)!!
    private var quirkyDao: QuirkyDao = quirkyDatabase.quirkyDao()
    private var compositeDisposable = CompositeDisposable()
    var mutableOnAlarmDeleteSuccess = MutableLiveData<Boolean>()

    fun repeatList(): LiveData<ArrayList<RepeatModel>> {
        val demoList: ArrayList<RepeatModel> = ArrayList()
        demoList.add(RepeatModel(days = "M", isSelected = true))
        demoList.add(RepeatModel(days = "T", isSelected = false))
        demoList.add(RepeatModel(days = "W", isSelected = true))
        demoList.add(RepeatModel(days = "T", isSelected = false))
        demoList.add(RepeatModel(days = "F", isSelected = false))
        demoList.add(RepeatModel(days = "S", isSelected = false))
        demoList.add(RepeatModel(days = "S", isSelected = false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    fun snoozeList(): LiveData<ArrayList<SnoozeModel>> {
        val demoList: ArrayList<SnoozeModel> = ArrayList()
        demoList.add(SnoozeModel(snoozeTime = "5 min", isSelected = true))
        demoList.add(SnoozeModel(snoozeTime = "10 min", isSelected = false))
        demoList.add(SnoozeModel(snoozeTime = "15 min", isSelected = false))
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

    fun saveAlarmIntoDB(alarmModel: AlarmModel) {

        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao.insertAlarm(
                alarmModel
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe())
    }

    fun addNoteInAlarm(note: String): LiveData<String> {
        mutableNote.value = note
        return mutableNote
    }

    private fun deleteAlarm(alarmModel: AlarmModel) {
        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao.deleteAlarm(
                alarmModel
            )
        }
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(
                {
                    mutableOnAlarmDeleteSuccess.value = true
                }, {
                    mutableOnAlarmDeleteSuccess.value = false
                }

            ))
    }

    fun confirmDelete(isToDelete: Boolean, alarmModel: AlarmModel) {
        if (isToDelete) {
            deleteAlarm(alarmModel)
        }
    }
}