package com.quirkyalarm.alarmsetting

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.Consumer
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
    var updateThemeModel = MutableLiveData<ThemeModel>()
    var updateDifficultyModel = MutableLiveData<DifficultyModel>()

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
        demoList.add(SnoozeModel(snoozeTime = 5, isSelected = true))
        demoList.add(SnoozeModel(snoozeTime = 10, isSelected = false))
        demoList.add(SnoozeModel(snoozeTime = 15, isSelected = false))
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

    fun updateAlarmIntoDB(alarmModel: AlarmModel) {
        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao.updateAlarm(
                id = alarmModel.alarmId,
                alarmTimeMillis = alarmModel.alarm_time_millis,
                alarmTime = alarmModel.mAlarmTime,
                alarmRepeatDays = alarmModel.mAlarmRepeatDays,
                alarmLevel = alarmModel.mAlarmLabel,
                alarmStatus = alarmModel.mAlarmStatus,
                snoozeTime = alarmModel.snoozeTime,
                themeId = alarmModel.themeId,
                difficultyId = alarmModel.difficultyId
            )
        }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(Consumer { onSucess ->
            run {
                Log.e("TAG", "sucess $onSucess")
            }
        }, Consumer { error ->
            run {
                Log.e("TAG", "sucess ${error.localizedMessage}")
            }
        }))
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

    fun getThemeForUpdate(themeId: Int) {
        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao.getThemeById(themeId)
        }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe { themeModel ->
            run {
                updateThemeModel.value = themeModel
            }
        })
    }

    fun getDifficultyForUpdate(difficultyId: Int) {
        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao.getDifficultyLabelById(difficultyId)
        }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe { difficultyModel ->
            run {
                updateDifficultyModel.value = difficultyModel
            }
        })
    }
}