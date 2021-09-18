package com.quirkyalarm.screens.home.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.model.RepeatEntity
import javax.inject.Inject

/**
 * Here we will implement @HomeRepository class,
 * Data manipulation should present here
 */
class HomeRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    HomeRepository {

    override suspend fun toggleAlarm(alarmId: Int, newAlarmState: Int) {
        return dao.toggleAlarm(alarmId, newAlarmState)
    }

    override suspend fun getAlarmId(hour: Int, mins: Int): Int {
        return dao.getAlarmId(hour, mins)
    }

    override suspend fun deleteAlarm(hour: Int, mins: Int) {
        return dao.deleteAlarm(hour, mins)
    }

    override suspend fun getListOfAlarms(): List<AlarmModel>? {
        return dao.getAlarms()
    }

    override suspend fun updateAlarmDate(
        hour: Int,
        mins: Int,
        newDayOfMonth: Int,
        newMonth: Int,
        newYear: Int
    ) {
        return dao.updateAlarmDate(hour, mins, newDayOfMonth, newMonth, newYear)
    }

    override suspend fun toggleHasUserChosenDate(alarmId: Int, newState: Int) {
        return dao.toggleHasUserChosenDate(alarmId, newState)
    }

    override suspend fun getAlarmRepeatDays(alarmId: Int): List<Int>? {
        return dao.getAlarmRepeatDays(alarmId)
    }

    override suspend fun addAlarm(alarmEntity: AlarmModel) {
        return dao.addAlarm(alarmEntity)
    }

    override suspend fun insertRepeatData(repeatEntity: RepeatEntity) {
        return dao.insertRepeatData(repeatEntity)
    }

    override suspend fun getAlarmDetails(hour: Int, mins: Int): List<AlarmModel> {
        return dao.getAlarmDetails(hour, mins)
    }

    override suspend fun getAlarmCount(): Int? {
        return dao.getNumberOfAlarms()
    }
}