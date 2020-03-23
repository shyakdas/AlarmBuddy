package com.quirkyalarm.viewmodel.alarmsetting

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.*
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.DIFFICULTY_LABEL_MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.EASY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIFTEEN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FIVE_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRIDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAPPY_PENGU_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HARD
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.KITTY_PARTY_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MONDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.NOT_SELECTED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SATURDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SELECTED
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.SUNDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TEN_MIN
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THURSDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WEDNESDAY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.WORKOUT_HAM_THEME
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_DIFFICULTY_LEVEL
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_LABEL
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_REPEAT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_SNOOZE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_THEME
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ALARM_TIME
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CANCEL_ALARM_NOTE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DELETE_ALARM
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ON_ALARM_TIME_SET
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ON_CANCEL_CLOCK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.REPEAT_DAYS_SELECT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.REPEAT_DAYS_STATUS
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.SAVE_ALARM
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.SAVE_ALARM_NOTE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.UPDATE_ALARM
import com.quirkyalarm.viewmodel.base.BaseViewModel
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers


class AlarmSettingViewModel(application: Application) : BaseViewModel(application) {
    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()
    var mutableNote = MutableLiveData<String>()
    private var quirkyDatabase: QuirkyAlarmDatabase? =
        QuirkyAlarmDatabase.getAppDatabase(application)
    private var quirkyDao: QuirkyDao? = quirkyDatabase?.quirkyDao()
    private var compositeDisposable = CompositeDisposable()
    var mutableOnAlarmDeleteSuccess = MutableLiveData<Boolean>()
    var updateThemeModel = MutableLiveData<ThemeModel>()
    var updateDifficultyModel = MutableLiveData<DifficultyModel>()
    var converterUtils = ConverterUtils()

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
        Analytics.event(QuirkyAlarmEvent.ALARM_CLOCK).prop(TYPE, CLICK).logEvent()
    }

    fun alarmAnimationClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_ANIMATION).prop(TYPE, CLICK).logEvent()
    }

    fun alarmDifficultyClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_DIFFICULTY).prop(TYPE, CLICK).logEvent()
    }

    fun alarmRepeatClickEvent() {
        Analytics.event(QuirkyAlarmEvent.ALARM_REPEAT).prop(TYPE, CLICK).logEvent()
    }

    fun alarmLabelClickEvent() {
        Analytics.event(ALARM_LABEL).prop(TYPE, CLICK).logEvent()
    }

    fun alarmSnoozeClickEvent() {
        Analytics.event(ALARM_SNOOZE).prop(TYPE, CLICK).logEvent()
    }

    fun alarmSaveClickEvent(alarmModel: AlarmModel) {
        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            DIFFICULTY_LABEL_LOW -> EASY
            DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            CAT_THEME_KEY -> KITTY_PARTY_THEME
            DIFFICULTY_LABEL_MEDIUM -> WORKOUT_HAM_THEME
            DIFFICULTY_LABEL_HIGH -> HAPPY_PENGU_THEME
            else -> KITTY_PARTY_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(SAVE_ALARM)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL, alarmDifficultyLevel)
            .prop(ALARM_THEME, alarmTheme)
            .prop(ALARM_LABEL, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT, days)
            .prop(ALARM_SNOOZE, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun onClockCancelEventLog() {
        Analytics.event(ON_CANCEL_CLOCK).prop(TYPE, CLICK).logEvent()
    }

    fun onClockSetForAlarmEventLog(alarmTime: String) {
        Analytics.event(ON_ALARM_TIME_SET).prop(TYPE, CLICK).prop(ALARM_TIME, alarmTime).logEvent()
    }

    fun onRepeatDaysSelectEventLog(days: String, isSelected: Boolean) {
        val selectionStatus = if (isSelected) {
            SELECTED
        } else {
            NOT_SELECTED
        }
        Analytics.event(REPEAT_DAYS_SELECT).prop(TYPE, CLICK).prop(REPEAT_DAYS_SELECT, days)
            .prop(REPEAT_DAYS_STATUS, selectionStatus)
            .logEvent()
    }

    fun onAlarmLabelEventLog(alarmLabel: String) {
        Analytics.event(SAVE_ALARM_NOTE).prop(TYPE, CLICK).prop(SAVE_ALARM_NOTE, alarmLabel)
            .logEvent()
    }

    fun onAlarmLabelDismissEventLog() {
        Analytics.event(CANCEL_ALARM_NOTE).prop(TYPE, CLICK).logEvent()
    }

    fun alarmUpdateClickEvent(alarmModel: AlarmModel) {
        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            DIFFICULTY_LABEL_LOW -> EASY
            DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            CAT_THEME_KEY -> KITTY_PARTY_THEME
            DIFFICULTY_LABEL_MEDIUM -> WORKOUT_HAM_THEME
            DIFFICULTY_LABEL_HIGH -> HAPPY_PENGU_THEME
            else -> KITTY_PARTY_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(UPDATE_ALARM)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL, alarmDifficultyLevel)
            .prop(ALARM_THEME, alarmTheme)
            .prop(ALARM_LABEL, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT, days)
            .prop(ALARM_SNOOZE, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun deleteAlarmEventLog(alarmModel: AlarmModel) {
        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            DIFFICULTY_LABEL_LOW -> EASY
            DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            CAT_THEME_KEY -> KITTY_PARTY_THEME
            DIFFICULTY_LABEL_MEDIUM -> WORKOUT_HAM_THEME
            DIFFICULTY_LABEL_HIGH -> HAPPY_PENGU_THEME
            else -> KITTY_PARTY_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            converterUtils.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(DELETE_ALARM)
            .prop(TYPE, CLICK)
            .prop(ALARM_TIME, alarmModel.mAlarmTime)
            .prop(ALARM_DIFFICULTY_LEVEL, alarmDifficultyLevel)
            .prop(ALARM_THEME, alarmTheme)
            .prop(ALARM_LABEL, alarmModel.mAlarmLabel)
            .prop(ALARM_REPEAT, days)
            .prop(ALARM_SNOOZE, alarmModel.snoozeTime.toString()).logEvent()
    }
}