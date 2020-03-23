package com.quirkyalarm.viewmodel.theme

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_DIFFICULTY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.EASY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HARD
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGUE_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUNE_NOT_MUTE
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ACTIVATE_ANIMATION
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ANIMATION_TAB_CHANGE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ANIMATION_TAB_CHANGE_NAME
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CORRECT_TAP_IN_NOTIFICATION
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DIFFICULTY_TAB_CHANGE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DIFFICULTY_TAB_CHANGE_NAME
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TUNE_MUTE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.WRONG_TAP_IN_NOTIFICATION
import com.quirkyalarm.viewmodel.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import java.util.*

open class ThemeViewModel(application: Application) : BaseViewModel(application) {
    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var mutableDifficultyItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(application)!!
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    private var themeConverter: ConverterUtils = ConverterUtils()
    var mutableIsAlarmOff = MutableLiveData<Boolean>()
    var mutableSnoozeAlarm = MutableLiveData<Boolean>()

    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(quirkyAlarmDatabase.quirkyDao().getThemeItem(themeId).subscribeOn(
                Schedulers.io()
            )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { item ->
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToThemeItemList(item.mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.value = itemList
            })
        return mutableThemeItemData
    }

    fun getDifficultyData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        compositeDisposable.add(
            quirkyAlarmDatabase.quirkyDao().getDifficultyItem(themeId).subscribeOn(
                    Schedulers.io()
                ).observeOn(AndroidSchedulers.mainThread())
                .subscribe { item ->
                    val itemList: List<ThemeItemModel> =
                        themeConverter.jsonToThemeItemList(item.mList) as ArrayList<ThemeItemModel>
                    mutableDifficultyItemData.value = itemList as ArrayList<ThemeItemModel>
                }
        )
        return mutableDifficultyItemData
    }

    fun setTurnOffAlarm(isTurnOff: Boolean) {
        mutableIsAlarmOff.value = isTurnOff
    }

    fun setSnoozeAlarm(isSnoozeOff: Boolean) {
        mutableSnoozeAlarm.value = isSnoozeOff
    }

    fun onTapAnimationChangeLogEvent(position: Int) {
        val animationSelectedName = when (position) {
            0 -> CAT_THEME
            1 -> HAMSTER_THEME
            2 -> PENGUE_THEME
            else -> CAT_THEME
        }
        Analytics.event(ANIMATION_TAB_CHANGE).prop(TYPE, CLICK)
            .prop(ANIMATION_TAB_CHANGE_NAME, animationSelectedName).logEvent()
    }

    fun onMuteTuneLogEvent(isMute: Boolean) {
        val muteStatus = if (isMute) {
            TUNE_MUTE
        } else {
            TUNE_NOT_MUTE
        }
        Analytics.event(TUNE_MUTE).prop(TUNE_MUTE, muteStatus).prop(TYPE, CLICK).logEvent()
    }

    fun onActivateThemeLogEvent(position: Int) {
        val animationSelectedName = when (position) {
            0 -> CAT_THEME
            1 -> HAMSTER_THEME
            2 -> PENGUE_THEME
            else -> CAT_THEME
        }
        Analytics.event(ACTIVATE_ANIMATION).prop(ACTIVATE_ANIMATION, animationSelectedName)
            .prop(TYPE, CLICK).logEvent()
    }

    fun onTapDifficultyChangeLogEvent(position: Int) {
        val difficultySelectedName = when (position) {
            0 -> EASY
            1 -> MEDIUM
            2 -> HARD
            else -> EASY
        }
        Analytics.event(DIFFICULTY_TAB_CHANGE).prop(TYPE, CLICK)
            .prop(DIFFICULTY_TAB_CHANGE_NAME, difficultySelectedName).logEvent()
    }

    fun onActivateDifficultyLogEvent(position: Int) {
        val difficultySelectedName = when (position) {
            0 -> EASY
            1 -> MEDIUM
            2 -> HARD
            else -> EASY
        }
        Analytics.event(QuirkyAlarmEvent.ACTIVATE_DIFFICULTY)
            .prop(ACTIVATE_DIFFICULTY, difficultySelectedName)
            .prop(TYPE, CLICK).logEvent()
    }

    fun onWrongTapLogEvent() {
        Analytics.event(WRONG_TAP_IN_NOTIFICATION).prop(TYPE, CLICK).logEvent()
    }


    fun onCorrectTapLogEvent() {
        Analytics.event(CORRECT_TAP_IN_NOTIFICATION).prop(TYPE, CLICK).logEvent()
    }

    fun snoozeAndOffAlarmEventLog(type: String, alarmModel: AlarmModel?) {
        val alarmDifficultyLevel: String = when (alarmModel?.difficultyId) {
            QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW -> EASY
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel?.themeId) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> QuirkyAlarmConstant.KITTY_PARTY_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> QuirkyAlarmConstant.HAPPY_PENGU_THEME
            else -> QuirkyAlarmConstant.KITTY_PARTY_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            alarmModel?.mAlarmRepeatDays?.let { themeConverter.jsonToRepeatItemList(it) } as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(type)
            .prop(TYPE, CLICK)
            .prop(QuirkyAlarmEvent.ALARM_TIME, alarmModel.mAlarmTime)
            .prop(QuirkyAlarmEvent.ALARM_DIFFICULTY_LEVEL, alarmDifficultyLevel)
            .prop(QuirkyAlarmEvent.ALARM_THEME, alarmTheme)
            .prop(QuirkyAlarmEvent.ALARM_LABEL, alarmModel.mAlarmLabel)
            .prop(QuirkyAlarmEvent.ALARM_REPEAT, days)
            .prop(QuirkyAlarmEvent.ALARM_SNOOZE, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun onAlarmSuccessLogEvent(alarmModel: AlarmModel) {
        val alarmDifficultyLevel: String = when (alarmModel.difficultyId) {
            QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW -> EASY
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> MEDIUM
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> HARD
            else -> EASY
        }

        val alarmTheme: String = when (alarmModel.themeId) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> QuirkyAlarmConstant.HAPPY_PENGU_THEME
            else -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
        }
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            themeConverter.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        val days = android.text.TextUtils.join(" , ", selectedRepeatDays)
        Analytics.event(QuirkyAlarmEvent.ON_SUCCESS_ALARM_RECEIVE)
            .prop(TYPE, CLICK)
            .prop(QuirkyAlarmEvent.ALARM_TIME, alarmModel.mAlarmTime)
            .prop(QuirkyAlarmEvent.ALARM_DIFFICULTY_LEVEL, alarmDifficultyLevel)
            .prop(QuirkyAlarmEvent.ALARM_THEME, alarmTheme)
            .prop(QuirkyAlarmEvent.ALARM_LABEL, alarmModel.mAlarmLabel)
            .prop(QuirkyAlarmEvent.ALARM_REPEAT, days)
            .prop(QuirkyAlarmEvent.ALARM_SNOOZE, alarmModel.snoozeTime.toString()).logEvent()
    }
}