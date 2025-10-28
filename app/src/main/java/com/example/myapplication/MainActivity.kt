package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.observer.LifeTrackerObserver
import com.example.myapplication.ui.LifeTrackerScreen
import com.example.myapplication.ui.SettingsScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.LifeTrackerViewModel

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: LifeTrackerViewModel
    private lateinit var observer: LifeTrackerObserver
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        viewModel = ViewModelProvider(this)[LifeTrackerViewModel::class.java]
        observer = LifeTrackerObserver(viewModel)
        lifecycle.addObserver(observer)
        
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                LifeTrackerApp(viewModel)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        lifecycle.removeObserver(observer)
    }
}

@Composable
fun LifeTrackerApp(viewModel: LifeTrackerViewModel) {
    val snackbarNotificationsEnabled by viewModel.snackbarNotificationsEnabled.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }
    
    if (showSettings) {
        SettingsScreen(
            snackbarNotificationsEnabled = snackbarNotificationsEnabled,
            onSnackbarNotificationsChanged = { enabled ->
                viewModel.setSnackbarNotificationsEnabled(enabled)
            },
            onBack = { showSettings = false }
        )
    } else {
        LifeTrackerScreen(
            viewModel = viewModel,
            onShowSettings = { showSettings = true }
        )
    }
}