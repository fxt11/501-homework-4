package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CounterState(
    val count: Int = 0,
    val isAutoModeOn: Boolean = false,
    val intervalMillis: Long = 3000L
)

class CounterViewModel : ViewModel() {
    private val _state = MutableStateFlow(CounterState())
    val state: StateFlow<CounterState> = _state

    private var autoIncrementJob: Job? = null

    fun increment() {
        _state.update { it.copy(count = it.count + 1) }
    }

    fun decrement() {
        _state.update { it.copy(count = it.count - 1) }
    }

    fun reset() {
        _state.update { it.copy(count = 0) }
    }

    fun setAutoMode(enabled: Boolean) {
        _state.update { it.copy(isAutoModeOn = enabled) }
        restartAutoJobIfNeeded()
    }

    fun setIntervalSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(1, 60)
        _state.update { it.copy(intervalMillis = clamped * 1000L) }
        if (_state.value.isAutoModeOn) {
            restartAutoJob()
        }
    }

    private fun restartAutoJobIfNeeded() {
        if (_state.value.isAutoModeOn) {
            restartAutoJob()
        } else {
            stopAutoJob()
        }
    }

    private fun restartAutoJob() {
        stopAutoJob()
        autoIncrementJob = viewModelScope.launch {
            while (isActive && _state.value.isAutoModeOn) {
                delay(_state.value.intervalMillis)
                _state.update { current -> current.copy(count = current.count + 1) }
            }
        }
    }

    private fun stopAutoJob() {
        autoIncrementJob?.cancel()
        autoIncrementJob = null
    }
}


