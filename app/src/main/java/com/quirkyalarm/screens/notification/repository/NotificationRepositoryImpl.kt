package com.quirkyalarm.screens.notification.repository

import com.quirkyalarm.base.BaseRepository
import com.quirkyalarm.database.QuirkyDao
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(private val dao: QuirkyDao) : BaseRepository(),
    NotificationRepository {

    override suspend fun updateSnoozeStatus(alarmId: Int, snoozeStatus: Boolean) {
        dao.updateSnoozeState(alarmId, snoozeStatus)
    }
}