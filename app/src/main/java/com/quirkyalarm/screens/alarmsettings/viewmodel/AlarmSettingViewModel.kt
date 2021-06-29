package com.quirkyalarm.screens.alarmsettings.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIFTEEN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIVE_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRIDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MONDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOT_SELECTED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SATURDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SELECTED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SUNDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TEN_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THURSDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WEDNESDAY
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_DIFFICULTY_LEVEL_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_LABEL_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_REPEAT_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_SNOOZE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_THEME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_TIME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CANCEL_ALARM_NOTE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DELETE_ALARM_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ON_ALARM_TIME_SET_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ON_CANCEL_CLOCK_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.REPEAT_DAYS_SELECT_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.REPEAT_DAYS_STATUS_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.SAVE_ALARM_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.SAVE_ALARM_NOTE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.UPDATE_ALARM_EVENT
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

    fun alarmClockClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_CLOCK_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmAnimationClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_ANIMATION_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmDifficultyClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_DIFFICULTY_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmRepeatClickEvent() {
        Analytics.event(ALARM_REPEAT_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmLabelClickEvent() {
        Analytics.event(ALARM_LABEL_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmSnoozeClickEvent() {
        Analytics.event(ALARM_SNOOZE_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmSaveClickEvent(alarmModel: AlarmModel) {
        Analytics.event(SAVE_ALARM_EVENT)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL_EVENT, getDifficultyLevel(alarmModel))
            .prop(ALARM_THEME_EVENT, getThemeName(alarmModel))
            .prop(ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT_EVENT, getRepeatDays(alarmModel))
            .prop(ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun onClockCancelEventLog() {
        Analytics.event(ON_CANCEL_CLOCK_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun onClockSetForAlarmEventLog(alarmTime: String) {
        Analytics.event(ON_ALARM_TIME_SET_EVENT).prop(TYPE, CLICK).prop(ALARM_TIME_EVENT, alarmTime)
            .logEvent()
    }

    fun onRepeatDaysSelectEventLog(days: String, isSelected: Boolean) {
        val selectionStatus = if (isSelected) {
            SELECTED
        } else {
            NOT_SELECTED
        }
        Analytics.event(REPEAT_DAYS_SELECT_EVENT).prop(TYPE, CLICK)
            .prop(REPEAT_DAYS_SELECT_EVENT, days)
            .prop(REPEAT_DAYS_STATUS_EVENT, selectionStatus)
            .logEvent()
    }

    fun onAlarmLabelEventLog(alarmLabel: String) {
        Analytics.event(SAVE_ALARM_NOTE_EVENT).prop(TYPE, CLICK)
            .prop(SAVE_ALARM_NOTE_EVENT, alarmLabel)
            .logEvent()
    }

    fun onAlarmLabelDismissEventLog() {
        Analytics.event(CANCEL_ALARM_NOTE_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmUpdateClickEvent(alarmModel: AlarmModel) {
        Analytics.event(UPDATE_ALARM_EVENT)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL_EVENT, getDifficultyLevel(alarmModel))
            .prop(ALARM_THEME_EVENT, getThemeName(alarmModel))
            .prop(ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT_EVENT, getRepeatDays(alarmModel))
            .prop(ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun deleteAlarmEventLog(alarmModel: AlarmModel) {
        Analytics.event(DELETE_ALARM_EVENT)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL_EVENT, getDifficultyLevel(alarmModel))
            .prop(ALARM_THEME_EVENT, getThemeName(alarmModel))
            .prop(ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT_EVENT, getRepeatDays(alarmModel))
            .prop(ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }
}