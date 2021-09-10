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
import java.time.LocalDate
import java.time.LocalDateTime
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
    var onTimePickerDialogDismiss = MutableLiveData<Boolean>()

    /**
     * Represents the smallest date that the date picker should support.
     */
    private var minDate: MutableLiveData<LocalDate>? = null

    /**
     * This variable indicates whether the date for the alarm is today. It will be `true` if the user does not choose a date via the date
     * picker, or chooses today as the alarm date.
     */
    private var isChosenDateToday: MutableLiveData<Boolean>? = null

    /**
     * A [LocalDateTime] object representing the alarm date and time.
     */
    var alarmDateTime: MutableLiveData<LocalDateTime>? = null

    /**
     * Indicates whether the user has chosen the date explicitly.
     * Say the user selects a time that is possible to reach today, but then explicitly choses tomorrow. In that case, the date will not be reverted
     * to today even if the time is reachable today.
     */
    private var hasUserChosenDate: MutableLiveData<Boolean>? = null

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

    /**
     * Setting alarm notes
     */
    fun setNoteInAlarm(note: String) {
        mutableNote.value = note
    }

    /**
     * Getter function to get back the notes
     */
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

    fun getAlarmDateTime(): LocalDateTime? {
        return alarmDateTime?.value
    }

    /**
     * Set the alarm date and time.
     *
     * @param alarmDateTime The value to be set. Cannot be null.
     */
    fun setAlarmDateTime(alarmDateTime: LocalDateTime) {
        if (this.alarmDateTime == null) {
            this.alarmDateTime = MutableLiveData()
        }
        this.alarmDateTime!!.value = alarmDateTime
    }

    /**
     * Get whether the chosen date is same as today's date.
     *
     * @return Same as in description.
     */
    fun getIsChosenDateToday(): Boolean {
        if (isChosenDateToday == null) {
            isChosenDateToday =
                MutableLiveData(getAlarmDateTime()!!.toLocalDate() == LocalDate.now())
        }
        if (isChosenDateToday!!.value == null) {
            return getAlarmDateTime()!!.toLocalDate() == LocalDate.now()
        }
        return isChosenDateToday!!.value!!
    }

    /**
     * Set whether the chosen date is same as today.
     *
     * @param isChosenDateToday The value to be set.
     */
    fun setIsChosenDateToday(isChosenDateToday: Boolean) {
        if (this.isChosenDateToday == null) {
            this.isChosenDateToday = MutableLiveData()
        }
        this.isChosenDateToday!!.value = isChosenDateToday
    }

    /**
     * Get whether the user has manually chosen a date. Default: `false`.
     *
     * @return Same as in description.
     */
    fun getHasUserChosenDate(): Boolean {
        if (hasUserChosenDate == null) {
            hasUserChosenDate = MutableLiveData(false)
        }
        return if (hasUserChosenDate!!.value == null) false else hasUserChosenDate!!.value!!
    }

    /**
     * Set whether the user has manually chosen a date.
     *
     * @param hasUserChosenDate The value to be set.
     */
    fun setHasUserChosenDate(hasUserChosenDate: Boolean) {
        if (this.hasUserChosenDate == null) {
            this.hasUserChosenDate = MutableLiveData()
        }
        this.hasUserChosenDate!!.value = hasUserChosenDate
    }

    /**
     * Get the minimum date allowed.
     * This will be set as the min date for the calendar shown while choosing date.
     * @return Same as in description.
     */
    fun getMinDate(): LocalDate? {
        return minDate?.value
    }

    /**
     * Set the minimum allowed date. This will be set as the min date for the calendar shown while choosing date.
     * @param minDate The value to be set.
     */
    fun setMinDate(minDate: LocalDate) {
        if (this.minDate == null) {
            this.minDate = MutableLiveData()
        }
        this.minDate!!.value = minDate
    }

    fun setAlarmTimePickerDialogDismiss() {
        onTimePickerDialogDismiss.value = true
    }
}