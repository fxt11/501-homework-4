package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapplication.model.LifecycleEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LifeTrackerViewModel : ViewModel() {
    private val _events = MutableStateFlow<List<LifecycleEvent>>(emptyList())
    val events: StateFlow<List<LifecycleEvent>> = _events.asStateFlow()
    
    private val _showSnackbar = MutableStateFlow(false)
    val showSnackbar: StateFlow<Boolean> = _showSnackbar.asStateFlow()
    private val _snackbarEvent = MutableStateFlow<LifecycleEvent?>(null)
    val snackbarEvent: StateFlow<LifecycleEvent?> = _snackbarEvent.asStateFlow()
    
    private val _snackbarNotificationsEnabled = MutableStateFlow(true)
    val snackbarNotificationsEnabled: StateFlow<Boolean> = _snackbarNotificationsEnabled.asStateFlow()
    
    fun addEvent(eventName: String) {
        val event = LifecycleEvent(eventName)
        val newList = _events.value + event
        _events.value = newList
        
        if (_snackbarNotificationsEnabled.value) {
            _snackbarEvent.value = event
            _showSnackbar.value = true
        }
    }
    
    fun snackbarShown() {
        _showSnackbar.value = false
        _snackbarEvent.value = null
    }
    
    fun clearEvents() {
        _events.value = emptyList()
    }
    
    fun setSnackbarNotificationsEnabled(enabled: Boolean) {
        _snackbarNotificationsEnabled.value = enabled
    }
}

