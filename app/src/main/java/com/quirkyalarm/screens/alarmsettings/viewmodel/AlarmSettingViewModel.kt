package com.quirkyalarm.screens.alarmsettings.viewmodel

import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.RepeatModel
import com.quirkyalarm.model.SnoozeModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.alarmsettings.activity.SettingActivity
import com.quirkyalarm.screens.alarmsettings.repository.AlarmSettingRepository
import com.quirkyalarm.utils.ConstantsAndStatics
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
import kotlinx.coroutines.*
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.math.absoluteValue


@HiltViewModel
class AlarmSettingViewModel @Inject constructor(private val alarmSettingRepository: AlarmSettingRepository) :
    BaseViewModel() {

    /**
     * This the mutable repeat list, we are adding all the repeat data into this live data
     */
    private var mutableRepeatItem = MutableLiveData<ArrayList<RepeatModel>>()

    /**
     * This the mutable snooze list, we are adding all the snooze data into this live data
     */
    private var mutableSnoozeList = MutableLiveData<ArrayList<SnoozeModel>>()

    /**
     * This is the mutable note, we are observing the string value from the [AddLabelDialog::class]
     */
    var mutableNote = MutableLiveData<String>()

    /**
     * This is always a active theme, this theme is observing from @AlarmSettingActivity,
     * Default value of the theme is KittyParty
     */
    var updateThemeModel = MutableLiveData<ThemeModel>()

    /**
     * This is always a active difficulty level, this level is observing from @AlarmSettingActivity
     * Default value of the difficulty is LOW
     */
    var updateDifficultyModel = MutableLiveData<DifficultyModel>()

    /**
     * To get data we are storing the active theme id, in this field,
     * Default active theme id KittyParty
     */
    var activatedThemeDataId: Int = QuirkyAlarmConstant.KITTY_THEME_KEY

    /**
     * To get data we are storing the active difficulty id, in this field
     * Default active level is LOW
     */
    var activatedDifficultyId = QuirkyAlarmConstant.LABEL_LOW
    var onTimePickerDialogDismiss = MutableLiveData<Boolean>()

    /**
     * This variable indicates whether the fragment has been created for a new alarm, or to show the details of an existing alarm. It can have two
     * values only - [SettingActivity.MODE_EXISTING_ALARM] or [SettingActivity.MODE_NEW_ALARM].
     */
    private var mode: MutableLiveData<Int>? = null

    /**
     * The Uri of the alarm tone. Default value is [RingtoneManager.getActualDefaultRingtoneUri] with type [ ][RingtoneManager.TYPE_ALARM].
     */
    private var alarmToneUri: MutableLiveData<Uri>? = null

    /**
     * An integer ArrayList containing the days on which the alarm is to repeat.
     * The values follow [java.time.DayOfWeek] enum, i.e. Monday is 1 and Sunday is 7.
     */
    private var repeatDays: MutableLiveData<ArrayList<Int>>? = null

    /**
     * The snooze frequency, i.e. the number of times the alarm will be snoozed before it is cancelled automatically.
     */
    private var snoozeFreq: MutableLiveData<Int>? = null

    /**
     * The snooze interval in minutes.
     */
    private var snoozeIntervalInMins: MutableLiveData<Int>? = null

    /**
     * Represents whether repeat is ON or OFF.
     */
    private var isRepeatOn: MutableLiveData<Boolean>? = null

    /**
     * Indicates whether snooze is ON or OFF.
     */
    private var isSnoozeOn: MutableLiveData<Boolean>? = null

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

    /**
     * Represents the alarm type.
     */
    private var alarmType: MutableLiveData<Int>? = null

    /**
     * The alarm volume.
     */
    private var alarmVolume: MutableLiveData<Int>? = null

    /**
     * The old alarm hour. This variable is useful only when [.mode] = [SettingActivity.MODE_EXISTING_ALARM]. This is passed to
     * [SettingActivity] along with [.oldAlarmMinute] so that the old alarm can be identified and deleted.
     */
    private var oldAlarmHour: MutableLiveData<Int>? = null

    /**
     * The old alarm hour. This variable is useful only when [.mode] = [SettingActivity.MODE_EXISTING_ALARM]. This is passed to
     * [SettingActivity] along with [.oldAlarmHour] so that the old alarm can be identified and deleted.
     */
    private var oldAlarmMinute: MutableLiveData<Int>? = null

    /**
     * This field will contain the vibration status
     */
    private var vibration = true

    fun getRepeatList(): LiveData<ArrayList<RepeatModel>> {
        val demoList: ArrayList<RepeatModel> = ArrayList()
        demoList.add(RepeatModel(days = MONDAY, isSelected = false))
        demoList.add(RepeatModel(days = TUESDAY, isSelected = false))
        demoList.add(RepeatModel(days = WEDNESDAY, isSelected = false))
        demoList.add(RepeatModel(days = THURSDAY, isSelected = false))
        demoList.add(RepeatModel(days = FRIDAY, isSelected = false))
        demoList.add(RepeatModel(days = SATURDAY, isSelected = false))
        demoList.add(RepeatModel(days = SUNDAY, isSelected = false))
        if (!repeatDays?.value.isNullOrEmpty()) {
            repeatDays?.value?.iterator()?.forEachRemaining {
                demoList[it.absoluteValue - 1].isSelected = true
            }
        }

        mutableRepeatItem.value = demoList
        return mutableRepeatItem
    }

    fun getSnoozeList(): LiveData<ArrayList<SnoozeModel>> {
        val demoList: ArrayList<SnoozeModel> = ArrayList()
        demoList.add(SnoozeModel(snoozeTime = FIVE_MIN, isSelected = true))
        demoList.add(SnoozeModel(snoozeTime = TEN_MIN, isSelected = false))
        demoList.add(SnoozeModel(snoozeTime = FIFTEEN, isSelected = false))
        mutableSnoozeList.value = demoList
        return mutableSnoozeList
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
    fun getNoteForAlarm(): String? {
        if (mutableNote.value.isNullOrBlank()) {
            mutableNote.value = ""
        }
        return mutableNote.value!!
    }

    /**
     * This method will return themeModel with respect to theme id
     * By default it will pass Quirky party theme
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
     * Returning back to activated theme ID
     */
    fun getActivatedThemeId(): Int {
        return activatedThemeDataId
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

    /**
     * This method will return the activated difficulty level
     */
    fun getActivatedDifficultyLevelId(): Int {
        return activatedDifficultyId
    }

    fun getAlarmDateTime(): LocalDateTime? {
        return alarmDateTime?.value
    }

    /**
     * Set the alarm date and time.
     * @param alarmDateTime The value to be set. Cannot be null.
     */
    fun setAlarmDateTime(alarmDateTime: LocalDateTime) {
        if (this.alarmDateTime == null) {
            this.alarmDateTime = MutableLiveData()
        }
        this.alarmDateTime?.value = alarmDateTime
    }

    /**
     * Get whether the chosen date is same as today's date.
     * @return Same as in description.
     */
    fun getIsChosenDateToday(): Boolean {
        if (isChosenDateToday == null) {
            isChosenDateToday =
                MutableLiveData(getAlarmDateTime()?.toLocalDate() == LocalDate.now())
        }
        if (isChosenDateToday?.value == null) {
            return getAlarmDateTime()?.toLocalDate() == LocalDate.now()
        }
        return isChosenDateToday?.value!!
    }

    /**
     * Set whether the chosen date is same as today.
     * @param isChosenDateToday The value to be set.
     */
    fun setIsChosenDateToday(isChosenDateToday: Boolean) {
        if (this.isChosenDateToday == null) {
            this.isChosenDateToday = MutableLiveData()
        }
        this.isChosenDateToday?.value = isChosenDateToday
    }

    /**
     * Get whether the user has manually chosen a date. Default: `false`.
     * @return Same as in description.
     */
    fun getHasUserChosenDate(): Boolean {
        if (hasUserChosenDate == null) {
            hasUserChosenDate = MutableLiveData(false)
        }
        return if (hasUserChosenDate?.value == null) false else hasUserChosenDate?.value!!
    }

    /**
     * Set whether the user has manually chosen a date.
     * @param hasUserChosenDate The value to be set.
     */
    fun setHasUserChosenDate(hasUserChosenDate: Boolean) {
        if (this.hasUserChosenDate == null) {
            this.hasUserChosenDate = MutableLiveData()
        }
        this.hasUserChosenDate?.value = hasUserChosenDate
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
        this.minDate?.value = minDate
    }

    /**
     * This method will trigger on dismiss of the alarm picker dialog
     */
    fun setAlarmTimePickerDialogDismiss() {
        onTimePickerDialogDismiss.value = true
    }

    /**
     * Get the alarm type.
     * @return One of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or [ ][ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE]. Default is `ConstantsAndStatics#ALARM_TYPE_SOUND_ONLY`.
     */
    fun getAlarmType(): Int {
        if (alarmType == null) {
            alarmType = MutableLiveData(ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY)
        }
        return if (alarmType?.value == null) ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY else alarmType?.value!!
    }

    /**
     * Set the alarm type.
     * @param alarmType Should be one of [ConstantsAndStatics.ALARM_TYPE_SOUND_ONLY], [ConstantsAndStatics.ALARM_TYPE_VIBRATE_ONLY] or
     * [ConstantsAndStatics.ALARM_TYPE_SOUND_AND_VIBRATE].
     */
    fun setAlarmType(alarmType: Int) {
        if (this.alarmType == null) {
            this.alarmType = MutableLiveData()
        }
        this.alarmType?.value = alarmType
    }

    /**
     * Get whether snooze is ON or OFF. Default: `true`.
     * @return `true` is snooze is ON, otherwise `false`. Default: `true`.
     */
    fun getIsSnoozeOn(): Boolean {
        if (isSnoozeOn == null) {
            isSnoozeOn = MutableLiveData(true)
        }
        return if (isSnoozeOn?.value == null) true else isSnoozeOn?.value!!
    }

    /**
     * Set whether snooze is ON or OFF.
     * @param isSnoozeOn The value to be set.
     */
    fun setIsSnoozeOn(isSnoozeOn: Boolean) {
        if (this.isSnoozeOn == null) {
            this.isSnoozeOn = MutableLiveData()
        }
        this.isSnoozeOn?.value = isSnoozeOn
    }

    /**
     * Get whether repeat is ON or OFF. Default: `false`.
     * @return `true` is repeat is ON, otherwise `false`. Default: `false`.
     */
    fun getIsRepeatOn(): Boolean {
        if (isRepeatOn == null) {
            isRepeatOn = MutableLiveData(false)
        }
        return if (isRepeatOn?.value == null) false else isRepeatOn?.value!!
    }

    /**
     * Set whether repeat is ON or OFF.
     * @param isRepeatOn The value to be set.
     */
    fun setIsRepeatOn(isRepeatOn: Boolean) {
        if (this.isRepeatOn == null) {
            this.isRepeatOn = MutableLiveData()
        }
        this.isRepeatOn?.value = isRepeatOn
    }

    /**
     * Get the alarm volume. Returns 3 if not set previously.
     * @return Same as in description.
     */
    fun getAlarmVolume(): Int {
        return alarmVolume?.value!!
    }

    /**
     * Set the alarm volume.
     * @param alarmVolume The value to be set.
     */
    fun setAlarmVolume(alarmVolume: Int) {
        if (this.alarmVolume == null) {
            this.alarmVolume = MutableLiveData()
        }
        this.alarmVolume?.value = alarmVolume
    }

    /**
     * Get the snooze interval, i.e. the period after which the alarm should ring again. Returns 5 if not set previously.
     * @return Same as in description.
     */
    fun getSnoozeIntervalInMins(): Int {
        if (snoozeIntervalInMins == null) {
            snoozeIntervalInMins = MutableLiveData(5)
        }
        return if (snoozeIntervalInMins?.value == null) 5 else snoozeIntervalInMins?.value!!
    }

    /**
     * Set the snooze interval, i.e. the period after which the alarm should ring again.
     * @param snoozeIntervalInMins The value to be set.
     */
    fun setSnoozeIntervalInMins(snoozeIntervalInMins: Int) {
        if (this.snoozeIntervalInMins == null) {
            this.snoozeIntervalInMins = MutableLiveData()
        }
        this.snoozeIntervalInMins?.value = snoozeIntervalInMins
    }

    /**
     * Get the number of times the alarm will be snoozed. Returns 10 if not set previously.
     * @return Same as in description.
     */
    fun getSnoozeFreq(): Int {
        if (snoozeFreq == null) {
            snoozeFreq = MutableLiveData(10)
        }
        return if (snoozeFreq?.value == null) 10 else snoozeFreq?.value!!
    }

    /**
     * Set the number of times the alarm will be snoozed before being dismissed.
     * @param snoozeFreq The value to be set.
     */
    fun setSnoozeFreq(snoozeFreq: Int) {
        if (this.snoozeFreq == null) {
            this.snoozeFreq = MutableLiveData()
        }
        this.snoozeFreq?.value = snoozeFreq
    }

    /**
     * Get the days on which the alarm should repeat.
     * @return An ArrayList specifying the days on which the alarm should repeat. Follows [java.time.DayOfWeek] enum.
     */
    fun getRepeatDays(): ArrayList<Int>? {
        if (repeatDays?.value.isNullOrEmpty()) {
            repeatDays?.value = arrayListOf()
        }
        return repeatDays?.value
    }

    /**
     * Set the days on which the alarm should repeat.
     * @param repeatDays An ArrayList specifying the days on which the alarm should repeat. Must follow [java.time.DayOfWeek] enum.
     */
    fun setRepeatDays(repeatDays: ArrayList<Int>?) {
        if (this.repeatDays == null) {
            this.repeatDays = MutableLiveData()
        }
        this.repeatDays?.value = repeatDays
    }

    /**
     * Get the alarm tone Uri.
     * @return The alarm tone Uri.
     */
    fun getAlarmToneUri(): Uri {
        if (alarmToneUri == null) {
            alarmToneUri = MutableLiveData(Settings.System.DEFAULT_ALARM_ALERT_URI)
        }
        return if (alarmToneUri?.value == null) Settings.System.DEFAULT_ALARM_ALERT_URI else alarmToneUri?.value!!
    }

    /**
     * Set the alarm tone Uri.
     * @param alarmToneUri The value to be set.
     */
    fun setAlarmToneUri(alarmToneUri: Uri) {
        if (this.alarmToneUri == null) {
            this.alarmToneUri = MutableLiveData()
        }
        this.alarmToneUri?.value = alarmToneUri
    }

    /**
     * The mode in which this activity has been opened.
     * @return Either [SettingActivity.MODE_EXISTING_ALARM] or [SettingActivity.MODE_NEW_ALARM].
     */
    fun getMode(): Int {
        if (mode == null) {
            mode = MutableLiveData(SettingActivity.MODE_NEW_ALARM)
        }
        return if (mode?.value == null) SettingActivity.MODE_NEW_ALARM else mode?.value!!
    }

    /**
     * The mode in which this activity has been opened.
     * @param mode The value to be set. Either [SettingActivity.MODE_EXISTING_ALARM] or [SettingActivity.MODE_NEW_ALARM].
     */
    fun setMode(mode: Int) {
        if (this.mode == null) {
            this.mode = MutableLiveData()
        }
        this.mode?.value = mode
    }

    /**
     * Get the old alarm hour.
     * This should be called if and only if `mode` = [SettingActivity.MODE_EXISTING_ALARM]. Otherwise this method will throw a
     * `NullPointerException`.
     * @return The old alarm hour, if available. Otherwise throws `NullPointerException`.
     */
    fun getOldAlarmHour(): Int {
        if (oldAlarmHour == null || oldAlarmHour?.value == null) {
            throw NullPointerException("Old alarm hour was null.")
        }
        return oldAlarmHour?.value!!
    }

    /**
     * Set the old alarm hour.
     * This should be called if and only if `mode` = [SettingActivity.MODE_EXISTING_ALARM].
     * @param oldAlarmHour The value to be set.
     */
    fun setOldAlarmHour(oldAlarmHour: Int) {
        if (this.oldAlarmHour == null) {
            this.oldAlarmHour = MutableLiveData()
        }
        this.oldAlarmHour?.value = oldAlarmHour
    }

    /**
     * Get the old alarm minute.
     * This should be called if and only if `mode` = [SettingActivity.MODE_EXISTING_ALARM]. Otherwise this method will throw a
     * `NullPointerException`.
     * @return The old alarm minute, if available. Otherwise throws `NullPointerException`.
     */
    fun getOldAlarmMinute(): Int {
        if (oldAlarmMinute == null || oldAlarmMinute?.value == null) {
            throw java.lang.NullPointerException("Old alarm minute was null.")
        }
        return oldAlarmMinute?.value!!
    }

    /**
     * Set the old alarm minute.
     * This should be called if and only if `mode` = [SettingActivity.MODE_EXISTING_ALARM].
     * @param oldAlarmMinute The value to be set.
     */
    fun setOldAlarmMinute(oldAlarmMinute: Int) {
        if (this.oldAlarmMinute == null) {
            this.oldAlarmMinute = MutableLiveData()
        }
        this.oldAlarmMinute?.value = oldAlarmMinute
    }

    fun setAlarmVibration(isVibrationOn: Boolean) {
        vibration = isVibrationOn
    }

    fun getAlarmVibrationStatus(): Boolean {
        return vibration
    }

    fun deleteAlarm(): LiveData<Boolean> {
        val deletionComplete = MutableLiveData<Boolean>()
        val data = runBlocking {
            async(Dispatchers.IO) {
                alarmSettingRepository.deleteAlarm(
                    getAlarmDateTime()!!.hour,
                    getAlarmDateTime()!!.minute
                )
            }
        }
        deletionComplete.value = data.isCompleted
        return deletionComplete
    }

    fun equalBundles(updateBundle: Bundle, currentBundle: Bundle): Boolean {
        val updateAlarmHour = updateBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
        val updateAlarmMin = updateBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
        val updateTheme = updateBundle.getInt(ConstantsAndStatics.BUNDLE_THEME)
        val updateDifficulty = updateBundle.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL)
        val updateMessage = updateBundle.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE)
        val updateRepeatData =
            updateBundle.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
        val updateSnoozeData =
            updateBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS)
        val updatedVolumeData = updateBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME)

        val currentAlarmHour = currentBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
        val currentAlarmMin = currentBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_MINUTE)
        val currentTheme = currentBundle.getInt(ConstantsAndStatics.BUNDLE_THEME)
        val currentDifficulty = currentBundle.getInt(ConstantsAndStatics.BUNDLE_DIFFICULTY_LEVEL)
        val currentMessage = currentBundle.getString(ConstantsAndStatics.BUNDLE_KEY_ALARM_MESSAGE)
        val currentRepeatData =
            currentBundle.getIntegerArrayList(ConstantsAndStatics.BUNDLE_KEY_REPEAT_DAYS)
        val currentSnoozeData =
            currentBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_SNOOZE_TIME_IN_MINS)
        val currentVolumeData = currentBundle.getInt(ConstantsAndStatics.BUNDLE_KEY_ALARM_VOLUME)

        if (updateAlarmHour == currentAlarmHour &&
            updateAlarmMin == currentAlarmMin &&
            updateTheme == currentTheme &&
            updateDifficulty == currentDifficulty &&
            updateMessage.equals(currentMessage) &&
            updateRepeatData!! == currentRepeatData &&
            updateSnoozeData == currentSnoozeData &&
            updatedVolumeData == currentVolumeData
        ) {
            return true
        }
        return false
    }
}