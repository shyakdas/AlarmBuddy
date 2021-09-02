package com.quirkyalarm.screens.home.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.model.AlarmModel
import javax.inject.Inject

/**
 * Here we will implement @HomeRepository class,
 * Data manipulation should present here
 */
class HomeRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    HomeRepository {

    override suspend fun getAlarmList(): List<AlarmModel> {
        return dao.getAlarmList()
    }

    override suspend fun toggleOnOffAlarm(alarmId: Long, alarmStatus: Boolean) {
      //  dao.updateAlarmStatus(alarmStatus = alarmStatus, alarmId = alarmId)
    }
}