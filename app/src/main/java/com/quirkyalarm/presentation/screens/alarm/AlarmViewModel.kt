package com.quirkyalarm.presentation.screens.alarm

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.model.Choice
import com.quirkyalarm.domain.model.Difficulty
import com.quirkyalarm.domain.usecase.GetAlarmConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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

    val chooseYourBuddy: List<Choice>
        get() = _alarmConfig.value?.gameOptions?.chooseYourBuddy.orEmpty()

    val difficulties: List<Difficulty>
        get() = alarmConfig.value?.gameOptions?.setDifficulty.orEmpty()

    val pickAGame: List<Choice>
        get() = alarmConfig.value?.gameOptions?.pickAGame.orEmpty()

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
            val now = System.currentTimeMillis()
            val delayToNextMinute = 60_000L - (now % 60_000L)
            delay(delayToNextMinute)

            while (true) {
                _currentTime.value = getFormattedTime()
                delay(60_000L)
            }
        }
    }

    private fun getFormattedTime(): String {
        val currentTimeMillis = System.currentTimeMillis()
        val formatter = android.text.format.DateFormat.getTimeFormat(applicationContext)
        return formatter.format(Date(currentTimeMillis))
    }
}
