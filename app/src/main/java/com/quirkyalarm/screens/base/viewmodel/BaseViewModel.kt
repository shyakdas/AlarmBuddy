package com.quirkyalarm.screens.base.viewmodel

import android.text.TextUtils
import androidx.lifecycle.ViewModel
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.utils.ConverterUtils
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.*
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor() : ViewModel() {
    protected var themeConverter: ConverterUtils = ConverterUtils()

    protected fun getRepeatDays(alarmModel: AlarmModel): String {
        val selectedRepeatDays = ArrayList<String>()
        val repeatDays: ArrayList<RepeatModel> =
            themeConverter.jsonToRepeatItemList(alarmModel.mAlarmRepeatDays) as ArrayList<RepeatModel>

        repeatDays.forEach {
            if (it.isSelected) selectedRepeatDays.add(it.days)
        }
        return TextUtils.join(" , ", selectedRepeatDays)
    }

    protected fun getDifficultyLevel(alarmModel: AlarmModel): String {
        return when (alarmModel.difficultyId) {
            QuirkyAlarmConstant.DIFFICULTY_LABEL_LOW -> QuirkyAlarmConstant.EASY
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> QuirkyAlarmConstant.MEDIUM
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> QuirkyAlarmConstant.HARD
            else -> QuirkyAlarmConstant.EASY
        }
    }

    protected fun getThemeName(alarmModel: AlarmModel): String {
        return when (alarmModel.themeId) {
            QuirkyAlarmConstant.CAT_THEME_KEY -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_MEDIUM -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
            QuirkyAlarmConstant.DIFFICULTY_LABEL_HIGH -> QuirkyAlarmConstant.HAPPY_PENGU_THEME
            else -> QuirkyAlarmConstant.WORKOUT_HAM_THEME
        }
    }
}