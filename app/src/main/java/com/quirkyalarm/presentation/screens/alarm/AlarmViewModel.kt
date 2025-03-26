package com.quirkyalarm.presentation.screens.alarm

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.usecase.GetAlarmConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class AlarmViewModel @Inject constructor(
    application: Application,
    private val getAlarmConfigUseCase: GetAlarmConfigUseCase
) : ViewModel() {

    private val applicationContext = application.applicationContext

    private val _alarmConfig = mutableStateOf<AlarmGameConfig?>(null)
    val alarmConfig: State<AlarmGameConfig?> = _alarmConfig

    private val _currentTime = MutableStateFlow(getFormattedTime())
    val currentTime: StateFlow<String> = _currentTime

    init {
        loadAlarmConfig()
        startClockUpdater()
    }

    private fun loadAlarmConfig() {
        viewModelScope.launch {
            _alarmConfig.value = getAlarmConfigUseCase()
        }
    }

    private fun startClockUpdater() {
        viewModelScope.launch {
            while (true) {
                _currentTime.value = getFormattedTime()
                delay(60_000L) // update every 1 minute
            }
        }
    }

    private fun getFormattedTime(): String {
        val currentTimeMillis = System.currentTimeMillis()
        val formatter = android.text.format.DateFormat.getTimeFormat(applicationContext)
        return formatter.format(Date(currentTimeMillis))
    }
}
