package com.quirkyalarm.presentation.screens.alarm

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quirkyalarm.domain.model.AlarmGameConfig
import com.quirkyalarm.domain.model.Choice
import com.quirkyalarm.domain.model.Difficulty
import com.quirkyalarm.domain.model.RepeatDay
import com.quirkyalarm.domain.model.SnoozeOption
import com.quirkyalarm.domain.usecase.GetAlarmConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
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

    val repeatDays: List<RepeatDay>
        get() = alarmConfig.value?.otherOptions?.repeatDays.orEmpty()

    val selectedRepeatDays = mutableStateMapOf<String, Boolean>()

    val snoozeOptions: List<SnoozeOption>
        get() = alarmConfig.value?.otherOptions?.snoozeOptions.orEmpty()

    val selectedSnoozeOption = mutableStateOf(
        snoozeOptions.firstOrNull { it.isSelected }?.time ?: "5 Min"
    )

    init {
        loadAlarmConfig()
        startClockUpdater()
    }

    private fun loadAlarmConfig() {
        viewModelScope.launch {
            _alarmConfig.value = getAlarmConfigUseCase()
            syncRepeatDays()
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

    private fun syncRepeatDays() {
        repeatDays.forEach { day ->
            selectedRepeatDays[day.day] = day.isSelected
        }
    }

    fun updateSelectedTime(hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }

        val formatter = android.text.format.DateFormat.getTimeFormat(applicationContext)
        _currentTime.value = formatter.format(cal.time)
    }
}
