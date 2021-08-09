package com.quirkyalarm.screens.theme.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.QuirkyAlarmApplication
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.screens.theme.repository.ThemeRepository
import com.quirkyalarm.utils.Analytics
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_DIFFICULTY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.CAT_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.EASY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HAMSTER_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.HARD
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.PENGUE_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.TUNE_NOT_MUTE
import com.quirkyalarm.utils.QuirkyAlarmEvent
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ACTIVATE_ANIMATION_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ANIMATION_TAB_CHANGE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.ANIMATION_TAB_CHANGE_NAME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CLICK
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.CORRECT_TAP_IN_NOTIFICATION_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DIFFICULTY_TAB_CHANGE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.DIFFICULTY_TAB_CHANGE_NAME_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TUNE_MUTE_EVENT
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.TYPE
import com.quirkyalarm.utils.QuirkyAlarmEvent.Companion.WRONG_TAP_IN_NOTIFICATION_EVENT
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.ArrayList

@HiltViewModel
open class ThemeViewModel @Inject constructor(private val themeRepository: ThemeRepository) :
    BaseViewModel() {

    private var mutableThemeItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var mutableDifficultyItemData = MutableLiveData<ArrayList<ThemeItemModel>>()
    private var quirkyAlarmDatabase: QuirkyAlarmDatabase =
        QuirkyAlarmDatabase.getAppDatabase(QuirkyAlarmApplication.applicationContext())!!
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    var mutableIsAlarmOff = MutableLiveData<Boolean>()
    var mutableSnoozeAlarm = MutableLiveData<Boolean>()

    fun getThemeItemData(themeId: Int): LiveData<ArrayList<ThemeItemModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val themeData = themeRepository.getThemeData(themeId = themeId)
            withContext(Dispatchers.Main) {
                // TODO Need to change the way to get theme itemModel
                val itemList: ArrayList<ThemeItemModel> =
                    themeConverter.jsonToThemeItemList(themeData[0].mList) as ArrayList<ThemeItemModel>
                mutableThemeItemData.postValue(itemList)
            }
        }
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
        Analytics.event(ANIMATION_TAB_CHANGE_EVENT).prop(TYPE, CLICK)
            .prop(ANIMATION_TAB_CHANGE_NAME_EVENT, getThemeNameByPosition(position)).logEvent()
    }

    fun onMuteTuneLogEvent(isMute: Boolean) {
        val muteStatus = if (isMute) {
            TUNE_MUTE_EVENT
        } else {
            TUNE_NOT_MUTE
        }
        Analytics.event(TUNE_MUTE_EVENT).prop(TUNE_MUTE_EVENT, muteStatus).prop(TYPE, CLICK)
            .logEvent()
    }

    fun onActivateThemeLogEvent(position: Int) {
        Analytics.event(ACTIVATE_ANIMATION_EVENT)
            .prop(ACTIVATE_ANIMATION_EVENT, getThemeNameByPosition(position))
            .prop(TYPE, CLICK).logEvent()
    }

    private fun getThemeNameByPosition(position: Int): String {
        return when (position) {
            0 -> CAT_THEME
            1 -> HAMSTER_THEME
            2 -> PENGUE_THEME
            else -> CAT_THEME
        }
    }

    fun onTapDifficultyChangeLogEvent(position: Int) {
        Analytics.event(DIFFICULTY_TAB_CHANGE_EVENT).prop(TYPE, CLICK)
            .prop(DIFFICULTY_TAB_CHANGE_NAME_EVENT, getDifficultyNameByPosition(position))
            .logEvent()
    }

    fun onActivateDifficultyLogEvent(position: Int) {
        Analytics.event(QuirkyAlarmEvent.ACTIVATE_DIFFICULTY_EVENT)
            .prop(ACTIVATE_DIFFICULTY, getDifficultyNameByPosition(position))
            .prop(TYPE, CLICK).logEvent()
    }

    private fun getDifficultyNameByPosition(position: Int): String {
        return when (position) {
            0 -> EASY
            1 -> MEDIUM
            2 -> HARD
            else -> EASY
        }
    }

    fun onWrongTapLogEvent() {
        Analytics.event(WRONG_TAP_IN_NOTIFICATION_EVENT).prop(TYPE, CLICK).logEvent()
    }


    fun onCorrectTapLogEvent() {
        Analytics.event(CORRECT_TAP_IN_NOTIFICATION_EVENT).prop(TYPE, CLICK).logEvent()
    }

    fun dismissSnoozeAlarmLogEvent(type: String, alarmModel: AlarmModel?) {
        Analytics.event(type)
            .prop(TYPE, CLICK)
            .prop(QuirkyAlarmEvent.ALARM_TIME_EVENT, alarmModel?.mAlarmTime)
            .prop(QuirkyAlarmEvent.ALARM_DIFFICULTY_LEVEL_EVENT, getDifficultyLevel(alarmModel!!))
            .prop(QuirkyAlarmEvent.ALARM_THEME_EVENT, getThemeName(alarmModel))
            .prop(QuirkyAlarmEvent.ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(QuirkyAlarmEvent.ALARM_REPEAT_EVENT, getRepeatDays(alarmModel))
            .prop(QuirkyAlarmEvent.ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }

    fun onAlarmSuccessLogEvent(alarmModel: AlarmModel) {
        Analytics.event(QuirkyAlarmEvent.ON_SUCCESS_ALARM_RECEIVE_EVENT)
            .prop(TYPE, CLICK)
            .prop(QuirkyAlarmEvent.ALARM_TIME_EVENT, alarmModel.mAlarmTime)
            .prop(QuirkyAlarmEvent.ALARM_DIFFICULTY_LEVEL_EVENT, getDifficultyLevel(alarmModel))
            .prop(QuirkyAlarmEvent.ALARM_THEME_EVENT, getThemeName(alarmModel))
            .prop(QuirkyAlarmEvent.ALARM_LABEL_EVENT, alarmModel.mAlarmLabel)
            .prop(QuirkyAlarmEvent.ALARM_REPEAT_EVENT, getRepeatDays(alarmModel))
            .prop(QuirkyAlarmEvent.ALARM_SNOOZE_EVENT, alarmModel.snoozeTime.toString()).logEvent()
    }
}