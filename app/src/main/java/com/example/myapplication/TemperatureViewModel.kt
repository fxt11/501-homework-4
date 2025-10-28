package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class TemperatureReading(
	val timestamp: Long,
	val value: Float
)

data class TemperatureUiState(
	val readings: List<TemperatureReading> = emptyList(),
	val current: Float? = null,
	val average: Float? = null,
	val min: Float? = null,
	val max: Float? = null,
	val isPaused: Boolean = false
)

class TemperatureViewModel : ViewModel() {
	private val _readings = MutableStateFlow<List<TemperatureReading>>(emptyList())
	private val _isPaused = MutableStateFlow(false)

	val uiState: StateFlow<TemperatureUiState> = combine(_readings, _isPaused) { readings, isPaused ->
		val values = readings.map { it.value }
		TemperatureUiState(
			readings = readings,
			current = readings.lastOrNull()?.value,
			average = if (values.isNotEmpty()) values.average().toFloat() else null,
			min = values.minOrNull(),
			max = values.maxOrNull(),
			isPaused = isPaused
		)
	}.stateIn(
		viewModelScope,
		SharingStarted.Eagerly,
		TemperatureUiState()
	)

	init {
		startGenerator()
	}

	fun togglePause() {
		_isPaused.update { !it }
	}

	private fun startGenerator() {
		viewModelScope.launch {
			while (isActive) {
				delay(2000)
				if (!_isPaused.value) {
					val reading = TemperatureReading(
						systemTime(),
						generateRandomTemperature()
					)
					_readings.update { current ->
						val updated = current + reading
						if (updated.size <= 20) updated else updated.takeLast(20)
					}
				}
			}
		}
	}

	private fun systemTime(): Long = System.currentTimeMillis()

	private fun generateRandomTemperature(): Float {
		return 65f + Random.nextFloat() * 20f
	}
}


