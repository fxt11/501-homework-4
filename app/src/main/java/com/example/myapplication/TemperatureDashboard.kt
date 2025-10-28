package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding


import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TemperatureDashboardScreen(
	modifier: Modifier = Modifier,
	viewModel: TemperatureViewModel = viewModel()
) {
	val state by viewModel.uiState.collectAsStateWithLifecycle()

	Surface(modifier = modifier.fillMaxSize()) {
		Column(modifier = Modifier.padding(16.dp)) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = "Temperature Dashboard",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold
				)
				Button(onClick = { viewModel.togglePause() }) {
					Text(if (state.isPaused) "Resume" else "Pause")
				}
			}

			Spacer(modifier = Modifier.height(8.dp))

			TemperatureChart(readings = state.readings, modifier = Modifier
				.fillMaxWidth()
				.height(180.dp)
				.padding(vertical = 8.dp))

			StatsRow(state)

			Divider(modifier = Modifier.padding(vertical = 8.dp))

			ReadingsList(state.readings)
		}
	}
}

@Composable
private fun StatsRow(state: TemperatureUiState) {
	Row(
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.SpaceBetween
	) {
        StatBox(label = "Current", value = state.current, modifier = Modifier.weight(1f))
        StatBox(label = "Average", value = state.average, modifier = Modifier.weight(1f))
        StatBox(label = "Min", value = state.min, modifier = Modifier.weight(1f))
        StatBox(label = "Max", value = state.max, modifier = Modifier.weight(1f))
	}
}

@Composable
private fun StatBox(label: String, value: Float?, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
		Text(text = label, style = MaterialTheme.typography.labelMedium)
		Text(
			text = value?.let { String.format(Locale.getDefault(), "%.1f°F", it) } ?: "-",
			style = MaterialTheme.typography.titleMedium,
			fontWeight = FontWeight.SemiBold
		)
	}
}

@Composable
private fun ReadingsList(readings: List<TemperatureReading>) {
	val formatter = rememberTimeFormatter()
	LazyColumn(modifier = Modifier.fillMaxWidth()) {
		items(readings.asReversed()) { reading ->
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.padding(vertical = 8.dp),
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(text = formatter.format(Date(reading.timestamp)))
				Text(text = String.format(Locale.getDefault(), "%.1f°F", reading.value))
			}
			Divider()
		}
	}
}

@Composable
private fun TemperatureChart(readings: List<TemperatureReading>, modifier: Modifier = Modifier) {
	val primary = MaterialTheme.colorScheme.primary
	Canvas(modifier = modifier) {
		if (readings.size >= 2) {
			val minVal = 65f
			val maxVal = 85f
			val width = size.width
			val height = size.height
			val stepX = if (readings.size - 1 == 0) 0f else width / (readings.size - 1)
			val points = readings.mapIndexed { index, reading ->
				val ratio = ((reading.value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
				Offset(x = index * stepX, y = height - ratio * height)
			}
			for (i in 0 until points.size - 1) {
				drawLine(
					color = primary,
					start = points[i],
					end = points[i + 1],
					strokeWidth = 6f,
					cap = StrokeCap.Round
				)
			}
		}
	}
}

@Composable
private fun rememberTimeFormatter(): SimpleDateFormat {
	// Using SimpleDateFormat for compatibility across API levels
	return SimpleDateFormat("HH:mm:ss", Locale.getDefault())
}


