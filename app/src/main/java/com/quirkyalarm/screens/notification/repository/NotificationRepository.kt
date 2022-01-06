package com.quirkyalarm.screens.notification.repository

interface NotificationRepository {

    /**
     * The method is responsible to update the snooze status
     */
    suspend fun updateSnoozeStatus(alarmId: Int, snoozeStatus:Boolean)
}