package com.quirkyalarm.screens.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.model.AlarmModel
import com.quirkyalarm.screens.base.viewmodel.BaseViewModel
import com.quirkyalarm.screens.home.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val homeRepository: HomeRepository) :
    BaseViewModel() {
    private var mutableAlarmItem = MutableLiveData<List<AlarmModel>>()

    fun initAlarmData(): LiveData<List<AlarmModel>> {
        viewModelScope.launch(Dispatchers.IO) {
            val alarmListData = homeRepository.getAlarmList()
            withContext(Dispatchers.Main) {
                mutableAlarmItem.value = alarmListData
            }
        }
        return mutableAlarmItem
    }

    fun updateAlarmStatus(alarmId: Long, alarmStatus: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            homeRepository.toggleOnOffAlarm(alarmId = alarmId, alarmStatus = alarmStatus)
            withContext(Dispatchers.Main) {
                // If we want to do something on success of alarm-update
            }
        }
    }
}