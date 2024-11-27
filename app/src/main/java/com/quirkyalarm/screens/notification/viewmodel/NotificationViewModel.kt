package com.quirkyalarm.screens.notification.viewmodel

import androidx.lifecycle.viewModelScope
import com.quirkyalarm.base.BaseViewModel
import com.quirkyalarm.screens.notification.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class NotificationViewModel @Inject constructor(
    private val notificationRepository:
    NotificationRepository
) : BaseViewModel() {

    private var alarmId: Int? = null

    fun updateSnoozeStatus(alarmId: Int, snoozeStatus: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            notificationRepository.updateSnoozeStatus(alarmId, snoozeStatus)
        }
    }

    fun setAlarmId(id: Int) {
        alarmId = id
    }

    fun getAlarmId(): Int? {
        return alarmId
    }
}