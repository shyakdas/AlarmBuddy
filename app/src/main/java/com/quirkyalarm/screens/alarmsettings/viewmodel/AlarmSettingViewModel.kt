package com.quirkyalarm.screens.alarmsettings.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.*
import com.quirkyalarm.screens.alarmsettings.repository.AlarmSettingRepository
import com.quirkyalarm.utils.QuirkyAlarmConstant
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AlarmSettingViewModel @Inject constructor(private val alarmSettingRepository: AlarmSettingRepository) :
    BaseViewModel() {
    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()
    var mutableNote = MutableLiveData<String>()
    var mutableOnAlarmDeleteSuccess = MutableLiveData<Boolean>()
    var updateThemeModel = MutableLiveData<ThemeModel>()
    var updateDifficultyModel = MutableLiveData<DifficultyModel>()
    var activatedThemeDataId: Int = QuirkyAlarmConstant.KITTY_PARTY_THEME_KEY
    var activatedDifficultyId = QuirkyAlarmConstant.LABEL_LOW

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
        viewModelScope.launch(Dispatchers.IO) {
            alarmSettingRepository.saveAlarm(alarmModel = alarmModel)
            withContext(Dispatchers.Main) {

            }
        }
    }

    fun setNoteInAlarm(note: String) {
        mutableNote.value = note
    }

    fun getNoteForAlarm(): LiveData<String> {
        return mutableNote
    }

    private fun deleteAlarm(alarmModel: AlarmModel) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmSettingRepository.deleteAlarm(alarmModel = alarmModel)
            withContext(Dispatchers.Main) {
                mutableOnAlarmDeleteSuccess.value = true
            }
        }
    }

    fun confirmDelete(isToDelete: Boolean, alarmModel: AlarmModel) {
        if (isToDelete) {
            deleteAlarm(alarmModel)
        }
    }

    /**
     * This method will return themeModel with respect to theme id
     * By default it will pass Kitty party theme
     */
    fun getThemeDataById(): LiveData<ThemeModel> {
        viewModelScope.launch(Dispatchers.IO) {
            val themeModel = alarmSettingRepository.getThemeById(themeId = activatedThemeDataId)
            withContext(Dispatchers.Main) {
                updateThemeModel.value = themeModel
            }
        }
        return updateThemeModel
    }

    /**
     * This method is using to set the activated alarm id
     */
    fun setActivatedThemeId(themeId: Int) {
        activatedThemeDataId = themeId
    }

    /**
     * This method will return difficultyModel with respect to difficulty id
     * By default it will pass Low Level difficulty
     */
    fun getDifficultyForUpdate(): LiveData<DifficultyModel> {
        viewModelScope.launch(Dispatchers.IO) {
            val difficultyModel =
                alarmSettingRepository.getDifficultyById(difficultyId = activatedDifficultyId)
            withContext(Dispatchers.Main) {
                updateDifficultyModel.value = difficultyModel
            }
        }
        return updateDifficultyModel
    }

    /**
     * This method is using to set the activated difficulty level id
     */
    fun setActivatedDifficultyLevelId(diffLevelId: Int) {
        activatedDifficultyId = diffLevelId
    }
}