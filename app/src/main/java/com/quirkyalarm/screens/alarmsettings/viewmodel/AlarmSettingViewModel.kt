package com.quirkyalarm.screens.alarmsettings.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIFTEEN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIVE_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRIDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MONDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SATURDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SUNDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TEN_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THURSDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WEDNESDAY
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers


class AlarmSettingViewModel : BaseViewModel() {
    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()
    var mutableNote = MutableLiveData<String>()
    private var quirkyDatabase: QuirkyAlarmDatabase? =
        QuirkyAlarmDatabase.getAppDatabase(QuirkyAlarmApplication.applicationContext())
    private var quirkyDao: QuirkyDao? = quirkyDatabase?.quirkyDao()
    private var compositeDisposable = CompositeDisposable()
    var mutableOnAlarmDeleteSuccess = MutableLiveData<Boolean>()
    var updateThemeModel = MutableLiveData<ThemeModel>()
    var updateDifficultyModel = MutableLiveData<DifficultyModel>()

    fun repeatList(): LiveData<ArrayList<RepeatModel>> {
        val demoList: ArrayList<RepeatModel> = ArrayList()
        demoList.add(RepeatModel(days = MONDAY, isSelected = false))
        demoList.add(RepeatModel(days = TUESDAY, isSelected = false))
        demoList.add(RepeatModel(days = WEDNESDAY, isSelected = false))
        demoList.add(RepeatModel(days = THURSDAY, isSelected = false))
        demoList.add(RepeatModel(days = FRIDAY, isSelected = false))
        demoList.add(RepeatModel(days = SATURDAY, isSelected = false))
        demoList.add(RepeatModel(days = SUNDAY, isSelected = false))
        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    fun snoozeList(): LiveData<ArrayList<SnoozeModel>> {
        val demoList: ArrayList<SnoozeModel> = ArrayList()
        demoList.add(SnoozeModel(snoozeTime = FIVE_MIN, isSelected = true))
        demoList.add(SnoozeModel(snoozeTime = TEN_MIN, isSelected = false))
        demoList.add(SnoozeModel(snoozeTime = FIFTEEN, isSelected = false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
    }

    fun saveAlarmIntoDB(alarmModel: AlarmModel) {

        compositeDisposable.addAll(Single.fromCallable {
            quirkyDao?.insertAlarm(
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
            quirkyDao?.deleteAlarm(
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
        compositeDisposable.addAll(
            Single.fromCallable {
                quirkyDao?.getThemeById(themeId)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe { themeModel ->
                    run {
                        updateThemeModel.value = themeModel
                    }
                })
    }

    fun getDifficultyForUpdate(difficultyId: Int) {
        compositeDisposable.addAll(
            Single.fromCallable {
                quirkyDao?.getDifficultyLabelById(difficultyId)
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe { difficultyModel ->
                    run {
                        updateDifficultyModel.value = difficultyModel
                    }
                })
    }
}