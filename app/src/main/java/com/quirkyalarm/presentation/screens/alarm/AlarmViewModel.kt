package com.quirkyalarm.presentation.screens.alarm

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.usecase.GetAlarmConfigUseCase

@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val getAlarmConfigUseCase: GetAlarmConfigUseCase
) : ViewModel() {

    private val _alarmConfig = mutableStateOf<AlarmGameConfig?>(null)
    val alarmConfig: State<AlarmGameConfig?> = _alarmConfig

    init {
        Log.d("TAG","SHYAK==init")
        loadAlarmConfig()
    }

    private fun loadAlarmConfig() {
        viewModelScope.launch {
            Log.d("TAG","SHYAK==loadAlarmConfig")
            _alarmConfig.value = getAlarmConfigUseCase()
        }
    }
}
