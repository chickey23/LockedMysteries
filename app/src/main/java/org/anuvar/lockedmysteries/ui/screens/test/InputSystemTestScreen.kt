package org.anuvar.lockedmysteries.ui.screens.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.anuvar.lockedmysteries.data.TestStatus
import org.anuvar.lockedmysteries.data.TestStatusTracker
import org.anuvar.lockedmysteries.systems.input.*
import org.anuvar.lockedmysteries.systems.time.TimeConstants
import kotlinx.coroutines.launch

/**
 * Test screen for Input System (Tilt Sensor)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSystemTestScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val statusTracker = remember { TestStatusTracker(context) }
    val coroutineScope = rememberCoroutineScope()
    
    val tiltState = rememberTiltSensor()
    val accumulator = remember { InputAccumulator() }
    
    var lastNormalizedY by remember { mutableStateOf(0f) }
    var gauge by remember { mutableStateOf(0f) }
    var tiltAngle by remember { mutableStateOf(0f) }
    var speedIndex by remember { mutableStateOf(0) }
    
    // Update accumulator and calculations
    LaunchedEffect(tiltState?.normalizedY) {
        tiltState?.let { state ->
            val deltaY = state.normalizedY - lastNormalizedY
            gauge = accumulator.update(state.normalizedY, deltaY)
            tiltAngle = calculateTiltAngle(state.normalizedY)
            speedIndex = tiltAngleToSpeedIndex(tiltAngle)
            lastNormalizedY = state.normalizedY
        }
    }
    
    // Update status when test completes (remove auto-PASS - let user test first)
    // Status will be updated programmatically when test passes
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input System Test") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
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
            // Tilt values display
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Raw Tilt Values (m/s²)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "X: ${tiltState?.tiltX?.let { String.format("%.2f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Y: ${tiltState?.tiltY?.let { String.format("%.2f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Z: ${tiltState?.tiltZ?.let { String.format("%.2f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Normalized values
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Normalized Values (-1.0 to 1.0)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "X: ${tiltState?.normalizedX?.let { String.format("%.3f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Y: ${tiltState?.normalizedY?.let { String.format("%.3f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Z: ${tiltState?.normalizedZ?.let { String.format("%.3f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Tilt angle and range
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tilt Angle (Expanded Range)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Angle: ${String.format("%.1f", tiltAngle)}°",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Range: -30° (back/up) to +45° (forward/down)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Upright: 0° (parallel to ground)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Reactive Area: ~75° total (±30° back, +45° forward)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Side-to-side tilt visualization
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Side-to-Side Tilt (X-Axis)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Left", style = MaterialTheme.typography.bodySmall)
                        androidx.compose.foundation.layout.BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            val maxWidth = constraints.maxWidth
                            val tiltX = tiltState?.normalizedX ?: 0f
                            // Calculate offset from center: -1.0 (left) to +1.0 (right)
                            // Map to pixel offset (max 40% of width from center)
                            val maxOffsetRatio = 0.4f
                            val offsetPixels = (tiltX * maxWidth * maxOffsetRatio).toInt()
                            
                            // Background bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .align(Alignment.Center)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.shapes.small
                                    )
                            )
                            // Center marker
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(40.dp)
                                    .align(Alignment.Center)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            // Tilt indicator
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(offsetPixels, 0) }
                                    .size(20.dp)
                                    .align(Alignment.Center)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.shapes.small
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "●",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Text("Right", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tilt X: ${tiltState?.normalizedX?.let { String.format("%.3f", it) } ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Gauge accumulation
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Gauge",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = gauge,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Gauge: ${String.format("%.3f", gauge)} (0.0 to 1.0)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Speed index mapping
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Speed Index Mapping",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Current Index: $speedIndex",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Speed Multiplier: ${TimeConstants.indexToMultiplier(speedIndex)}x",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Speed Options:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TimeConstants.SPEED_OPTIONS.forEachIndexed { index, multiplier ->
                        Text(
                            text = "  [$index] ${formatSpeedMultiplier(multiplier)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (index == speedIndex) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            
            // Reset button
            Button(
                onClick = { accumulator.reset(); gauge = 0f },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Reset Gauge")
            }
        }
    }
}

private fun formatSpeedMultiplier(multiplier: Float): String {
    return when {
        multiplier < 1000f -> "${multiplier.toInt()}x"
        multiplier < 1000000f -> "${(multiplier / 1000f).toInt()}Kx"
        else -> "${(multiplier / 1000000f).toInt()}Mx"
    }
}
