package org.anuvar.lockedmysteries.ui.screens.test

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.anuvar.lockedmysteries.data.TestStatus
import org.anuvar.lockedmysteries.data.TestStatusTracker
import org.anuvar.lockedmysteries.systems.time.*

/**
 * Test screen for Time System
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeSystemTestScreen(
    viewModel: TimeViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val statusTracker = remember { TestStatusTracker(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // Mark as PASS when screen is displayed (tested)
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            statusTracker.updateTestStatus(
                route = "time_system_test",
                status = TestStatus.PASS
            )
        }
    }
    val timeState by viewModel.timeState.collectAsState()
    
    // Update frame every 100ms
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateFrame()
            kotlinx.coroutines.delay(100)
        }
    }
    
    val simulatedTime = timeState.getSimulatedTime()
    val timeOfDay = timeState.getTimeOfDay()
    val timeCycle = getTimeCycleFromHour(timeOfDay)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Time System Test") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real-time clock
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Real-Time Clock",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = java.time.LocalDateTime.now().toString(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            
            // Subjective time clock
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Subjective Time Clock",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = simulatedTime.toString(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Time of Day: ${String.format("%.2f", timeOfDay)} hours",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Time Cycle: ${timeCycle.name}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Speed multiplier controls
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Speed Multiplier",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Current: ${timeState.speedMultiplier}x",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Speed multiplier buttons
                    TimeConstants.SPEED_OPTIONS.chunked(5).forEach { rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowOptions.forEach { multiplier ->
                                FilterChip(
                                    selected = timeState.speedMultiplier == multiplier,
                                    onClick = { viewModel.setSpeedMultiplier(multiplier) },
                                    label = {
                                        Text(formatSpeedMultiplier(multiplier))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            
            // Time progression info
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Time Progression",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Accumulated Offset: ${timeState.accumulatedTimeOffset} ms",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Base Date: ${timeState.baseDate}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Reset button
            Button(
                onClick = { viewModel.resetTime() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Reset Time")
            }
        }
    }
}

/**
 * Format speed multiplier for display
 */
private fun formatSpeedMultiplier(multiplier: Float): String {
    return when {
        multiplier < 1000f -> "${multiplier.toInt()}x"
        multiplier < 1000000f -> "${(multiplier / 1000f).toInt()}Kx"
        else -> "${(multiplier / 1000000f).toInt()}Mx"
    }
}
