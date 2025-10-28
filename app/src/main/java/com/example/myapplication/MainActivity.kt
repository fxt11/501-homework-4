package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val counterViewModel: CounterViewModel = viewModel(viewModelStoreOwner = this)
                val uiState by counterViewModel.state.collectAsStateWithLifecycle()

                NavHost(navController = navController, startDestination = "counter") {
                    composable("counter") {
                        CounterScreen(
                            state = uiState,
                            onIncrement = { counterViewModel.increment() },
                            onDecrement = { counterViewModel.decrement() },
                            onReset = { counterViewModel.reset() },
                            onToggleAuto = { enabled -> counterViewModel.setAutoMode(enabled) },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            intervalSeconds = (uiState.intervalMillis / 1000L).toInt(),
                            onIntervalChange = { seconds -> counterViewModel.setIntervalSeconds(seconds) },
                            onNavigateUp = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}