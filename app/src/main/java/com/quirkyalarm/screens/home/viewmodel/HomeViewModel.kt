package com.quirkyalarm.screens.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.model.AlarmData
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatEntity
import com.quirkyalarm.screens.home.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject

@ExperimentalCoroutinesApi
@HiltViewModel
class HomeViewModel @Inject constructor(private val homeRepository: HomeRepository) :
    BaseViewModel() {

    private var alarmDataArrayList = MutableLiveData<ArrayList<AlarmData>>()
    private var alarmsCount = MutableLiveData<Int>()

    /**
     * Get the unique alarm ID.
     * @param hour          The alarm hour.
     * @param mins          The alarm minute.
     * @return The unique alarm ID if the alarm is present in the database, otherwise 0 (zero).
     */
    fun getAlarmId(hour: Int, mins: Int): Int {
        val alarmId = runBlocking {
            async(Dispatchers.IO) {
                homeRepository.getAlarmId(hour = hour, mins = mins)
            }
        }
        return alarmId.getCompleted()
    }

    fun removeAlarm(hour: Int, mins: Int) {
        val alarmId = AtomicInteger()
        runBlocking {
            async(Dispatchers.IO) {
                alarmId.set(getAlarmId(hour, mins))
                homeRepository.deleteAlarm(hour, mins)
            }
        }

        for (i in alarmDataArrayList.value!!.indices) {
            val alarmData = alarmDataArrayList.value!![i]
            if (alarmData.alarmTime == LocalTime.of(hour, mins)) {
                alarmDataArrayList.value!!.removeAt(i)
                break
            }
        }
        decrementAlarmsCount()
    }

    /**
     * Toggles the ON/OFF state of an alarm.
     * @param hour          The alarm hour.
     * @param mins          The alarm minute.
     * @param newAlarmState The new alarm state. 0 means OFF and 1 means ON.
     */
    fun toggleAlarmState(hour: Int, mins: Int, newAlarmState: Int): Int {
        val alarmId = AtomicInteger()
        viewModelScope.launch(Dispatchers.IO) {
            alarmId.set(getAlarmId(hour, mins))
            homeRepository.toggleAlarm(alarmId.get(), newAlarmState)
            withContext(Dispatchers.Main) {

            }
        }
        return isAlarmInTheList(hour, mins)
    }

    /**
     * Checks whether the alarm is already present in [.alarmDataArrayList].
     * @param hour The alarm hour.
     * @param mins The alarm minutes.
     * @return `-1` if the alarm is not present in the list, otherwise the index where the alarm is present.
     */
    private fun isAlarmInTheList(hour: Int, mins: Int): Int {
        if (alarmDataArrayList.value != null && alarmDataArrayList.value!!.size > 0) {
            for (alarmData in alarmDataArrayList.value!!) {
                if (alarmData.alarmTime == LocalTime.of(hour, mins)) {
                    return alarmDataArrayList.value!!.indexOf(alarmData)
                }
            }
        }
        return -1
    }

    /**
     * Get an [ArrayList] of [AlarmData] objects that can be used to instantiate the adapter.
     * @return An [ArrayList] of [AlarmData] objects
     */
    fun getAlarmDataArrayList(): ArrayList<AlarmData>? {
        return if (alarmDataArrayList.value == null) {
            ArrayList()
        } else {
            alarmDataArrayList.value
        }
    }

    /**
     * Updates the date of the alarm to the next feasible date, and then reads data into [.alarmDataArrayList].
     * @param force         Whether the operation is to be forced. If this is `true`, the method will not return until the thread has completed
     * execution.
     * Otherwise the thread will run in the background.
     */
    private fun init(force: Boolean) {
        if (alarmDataArrayList.value == null || force) {
            alarmDataArrayList = MutableLiveData(ArrayList<AlarmData>())

            viewModelScope.launch(Dispatchers.IO) {
                // Retrieve the list of alarms:
                var alarmEntityList: List<AlarmModel>? = homeRepository.getListOfAlarms()
                if (alarmEntityList != null) {
                    // Update the date
                    for (entity in alarmEntityList) {
                        var alarmDateTime: LocalDateTime

                        // Update the date if the alarm is OFF and the repeat is OFF.
                        if (!entity.isRepeatOn && !entity.isAlarmOn) {
                            alarmDateTime = LocalDateTime.of(
                                entity.alarmYear,
                                entity.alarmMonth,
                                entity.alarmDay,
                                entity.alarmHour,
                                entity.alarmMinutes
                            )
                            if (alarmDateTime.isBefore(LocalDateTime.now())) {
                                while (alarmDateTime.isBefore(LocalDateTime.now())) {
                                    alarmDateTime = alarmDateTime.plusDays(1)
                                }
                                homeRepository
                                    .updateAlarmDate(
                                        entity.alarmHour, entity.alarmMinutes,
                                        alarmDateTime.dayOfMonth,
                                        alarmDateTime.monthValue,
                                        alarmDateTime.year
                                    )
                                homeRepository.toggleHasUserChosenDate(entity.alarmID, 0)
                            }
                        }
                    }
                    // Now retrieve the alarms list again and fill up alarmDataArrayList
                    // for the RecyclerView.
                    alarmEntityList = homeRepository.getListOfAlarms()
                    alarmEntityList?.let {
                        for (entity in it) {
                            val alarmDateTime: LocalDateTime = LocalDateTime.of(
                                entity.alarmYear, entity.alarmMonth,
                                entity.alarmDay, entity.alarmHour, entity.alarmMinutes
                            )
                            val repeatDays: ArrayList<Int>? =
                                if (entity.isRepeatOn) ArrayList<Int>(
                                    homeRepository.getAlarmRepeatDays(entity.alarmID)
                                ) else null
                            alarmDataArrayList.value!!.add(
                                getAlarmDataObject(
                                    entity,
                                    alarmDateTime,
                                    repeatDays,
                                    entity.alarmCount
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Forces a re-read of data from the database.
     */
    fun forceInit() {
        init(true)
    }

    /**
     * Initialises [.alarmDataArrayList] and reads data into it from the database.
     */
    fun init() {
        init(false)
    }

    //--------------------------------------------------------------------------------------------------
    /**
     * Get an [AlarmData] object that can be added to `alarmDataArrayList`.
     *
     * @param entity        The [AlarmModel] object representing the alarm.
     * @param alarmDateTime The alarm date and time.
     * @return An [AlarmData] object that can be added to `alarmDataArrayList`.
     */
    private fun getAlarmDataObject(
        entity: AlarmModel,
        alarmDateTime: LocalDateTime,
        repeatDays: ArrayList<Int>?,
        countAlarm: Int
    ): AlarmData {
        return if (!entity.isRepeatOn) {
            AlarmData(
                entity.isAlarmOn,
                alarmDateTime,
                entity.alarmType,
                entity.alarmMessage,
                entity.alarmCount
            )
        } else {
            assert(repeatDays != null)
            AlarmData(
                entity.isAlarmOn,
                alarmDateTime.toLocalTime(),
                entity.alarmType,
                entity.alarmMessage,
                repeatDays!!,
                countAlarm
            )
        }
    }

    /**
     * Adds an alarm to the database.
     *
     * @param alarmEntity   The [AlarmModel] object that contanins all the alarm details.
     * @param repeatDays    The days in which the alarm is to be repeated, if repeat is ON. Otherwise, this value can be null.
     * @return An array consisting of TWO elements: the alarm ID at index 0 and the position at which the alarm was inserted at index 1. The latter
     * can be used
     * to scroll the [androidx.recyclerview.widget.RecyclerView] using [androidx.recyclerview.widget.RecyclerView.scrollToPosition].
     */
    fun addAlarm(alarmEntity: AlarmModel, repeatDays: ArrayList<Int>?): IntArray {

        val alarmID = AtomicInteger()

        val thread = Thread {

            ///////////////////////////////////////////////////////////////
            // First, add the alarm to the database.
            //////////////////////////////////////////////////////////////
            runBlocking {
                async(Dispatchers.IO) {
                    homeRepository.addAlarm(alarmEntity)
                    alarmID.set(
                        homeRepository.getAlarmId(alarmEntity.alarmHour, alarmEntity.alarmMinutes)
                    )
                    if (alarmEntity.isRepeatOn && repeatDays != null) {
                        Collections.sort(repeatDays)
                        for (day in repeatDays) {
                            homeRepository.insertRepeatData(RepeatEntity(alarmID.get(), day))
                        }
                    }
                }
            }
        }
        thread.start()

        val alarmDateTime = LocalDateTime.of(
            alarmEntity.alarmYear, alarmEntity.alarmMonth,
            alarmEntity.alarmDay, alarmEntity.alarmHour, alarmEntity.alarmMinutes
        )

        var scrollToPosition = 0

        val newAlarmData = getAlarmDataObject(alarmEntity, alarmDateTime, repeatDays, 0)

        if (alarmDataArrayList.value == null || alarmDataArrayList.value!!.size == 0) {
            alarmDataArrayList = MutableLiveData(ArrayList<AlarmData>())
            alarmDataArrayList.value?.add(newAlarmData)
        } else {
            // Check if the array list already has an alarm with same time, and remove it:
            val index = isAlarmInTheList(alarmEntity.alarmHour, alarmEntity.alarmMinutes)
            if (index != -1) {
                alarmDataArrayList.value!!.removeAt(index)
            }

            // Insert the new alarm at the correct position:
            for (i in alarmDataArrayList.value!!.indices) {
                if (alarmDataArrayList.value!![i].alarmTime.isBefore(alarmDateTime.toLocalTime())) {
                    if (i + 1 < alarmDataArrayList.value!!.size) {
                        if (alarmDataArrayList.value!![i + 1].alarmTime
                                .isAfter(alarmDateTime.toLocalTime())
                        ) {
                            alarmDataArrayList.value!!.add(i + 1, newAlarmData)
                            scrollToPosition = i + 1
                            break
                        }
                    } else {
                        alarmDataArrayList.value!!.add(newAlarmData)
                        scrollToPosition = alarmDataArrayList.value!!.size - 1
                        break
                    }
                }
                if (i == alarmDataArrayList.value!!.size - 1) {
                    alarmDataArrayList.value!!.add(0, newAlarmData)
                    break
                }
            }
        }

        try {
            thread.join()
        } catch (ignored: InterruptedException) {
        }

        incrementAlarmsCount()

        return intArrayOf(alarmID.get(), scrollToPosition)
    }

    /**
     * Increments the number of alarms by 1.
     */
    private fun incrementAlarmsCount() {
        if (alarmsCount.value == null) {
            alarmsCount = MutableLiveData<Int>()
            alarmsCount.setValue(1)
        } else {
            alarmsCount.setValue(alarmsCount.value!! + 1)
        }
    }

    /**
     * Decrements the number of alarms by 1.
     */
    private fun decrementAlarmsCount() {
        if (alarmsCount.value != null && alarmsCount.value!! > 0) {
            with(alarmsCount) { setValue(value!! - 1) }
        }
    }

    /**
     * Get the repeat days corresponding to a certain alarm.
     * @param hour          The alarm hour.
     * @param mins          The alarm minute.
     * @return An [ArrayList] containing the days in which the alarm is set to repeat. Will return an empty [ArrayList] if repeat is OFF.
     */
    @ExperimentalCoroutinesApi
    fun getRepeatDays(hour: Int, mins: Int): ArrayList<Int> {
        val repeatDays = AtomicReference(ArrayList<Int>())
        viewModelScope.launch(Dispatchers.IO) {
            val repeatList = homeRepository.getAlarmRepeatDays(getAlarmId(hour, mins))
            withContext(Dispatchers.Main) {
                repeatDays.set(repeatList as ArrayList<Int>?)
            }
        }
        return repeatDays.get()
    }

    /**
     * Get the [AlarmModel] object for a certain alarm.
     * @param hour          The alarm hour.
     * @param mins          The alarm minute.
     * @return The [AlarmModel] object for the alarm specified by `hour` and `mins`.
     */
    fun getAlarmEntity(hour: Int, mins: Int): AlarmModel {
        val alarmEntity = runBlocking {
            async(Dispatchers.IO) {
                homeRepository.getAlarmDetails(hour, mins)
            }
        }
        return alarmEntity.getCompleted()[0]
    }

    /**
     * This funtion will return back the number of alarm,
     * based on this number we will decide to set the empty view or not
     */
    fun getTotalNumberOfAlarm(): LiveData<Int> {
        val totalAlarm = MutableLiveData<Int>()
        viewModelScope.launch(Dispatchers.IO) {
            val data = homeRepository.getAlarmCount()
            withContext(Dispatchers.Main) {
                totalAlarm.value = data
            }
        }
        return totalAlarm
    }

    /**
     * Get the List of [AlarmModel] object for a certain alarm.
     * @param hour          The alarm hour.
     * @param mins          The alarm minute.
     * @return The [AlarmModel] object for the alarm specified by `hour` and `mins`.
     */
    fun getListOfAlarmEntity(hour: Int, mins: Int): List<AlarmModel> {
        val alarmEntity: AtomicReference<List<AlarmModel>> = AtomicReference<List<AlarmModel>>()
        runBlocking {
            async(Dispatchers.IO) {
                val list = homeRepository.getAlarmDetails(hour, mins)
                alarmEntity.set(list)

            }
        }
        return alarmEntity.get()
    }

    /**
     * This method will return the list of repeat days,
     * by alarm id
     * @param alarmId will return back the repeat days
     */
    fun getAlarmRepeatDays(alarmId: Int): List<Int> {
        val repeatDays = AtomicReference(ArrayList<Int>())
        runBlocking {
            async(Dispatchers.IO) {
                val repeatList = homeRepository.getAlarmRepeatDays(alarmId)
                repeatDays.set(repeatList as ArrayList<Int>)
            }
        }
        return repeatDays.get()
    }
}