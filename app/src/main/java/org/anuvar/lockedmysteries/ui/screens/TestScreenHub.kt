package org.anuvar.lockedmysteries.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.anuvar.lockedmysteries.data.TestCategory
import org.anuvar.lockedmysteries.data.TestStatus
import org.anuvar.lockedmysteries.data.TestStatusTracker
import org.anuvar.lockedmysteries.navigation.NavigationRoutes

/**
 * Main test screen hub - entry point for development
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreenHub(
    onNavigate: (String) -> Unit,
    onLaunchPlayMode: () -> Unit
) {
    val context = LocalContext.current
    val statusTracker = remember { TestStatusTracker(context) }
    val coroutineScope = rememberCoroutineScope()
    
    var showResetDialog by remember { mutableStateOf(false) }
    
    // Test screen definitions with hardcoded initial statuses
    val testScreens = remember {
        listOf(
            TestScreenDef(NavigationRoutes.TIME_SYSTEM_TEST, "Time System", TestCategory.FOUNDATION, emptyList(), TestStatus.PASS),
            TestScreenDef(NavigationRoutes.INPUT_SYSTEM_TEST, "Input System", TestCategory.FOUNDATION, emptyList(), TestStatus.UNTESTED),
            TestScreenDef(NavigationRoutes.REAL_WORLD_LOCATION_TEST, "Real-World Location", TestCategory.FOUNDATION, emptyList(), TestStatus.UNTESTED),
            TestScreenDef(NavigationRoutes.GAME_LOCATION_TEST, "Game Location", TestCategory.FOUNDATION, emptyList(), TestStatus.UNTESTED),
            TestScreenDef(NavigationRoutes.TIME_INPUT_INTEGRATION_TEST, "Time + Input Integration", TestCategory.INTEGRATION, 
                listOf(NavigationRoutes.TIME_SYSTEM_TEST, NavigationRoutes.INPUT_SYSTEM_TEST), TestStatus.UNTESTED),
        )
    }
    
    val testStatuses = remember { mutableStateMapOf<String, TestStatus>() }
    
    // Load statuses from tracker (will override hardcoded if available)
    LaunchedEffect(Unit) {
        testScreens.forEach { screen ->
            val trackedStatus = statusTracker.getTestStatus(screen.route)
            // Use tracked status if available, otherwise use hardcoded default
            testStatuses[screen.route] = if (trackedStatus != TestStatus.UNTESTED) trackedStatus else screen.defaultStatus
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LockedMysteries - Test Hub") },
                actions = {
                    Button(
                        onClick = { onLaunchPlayMode() },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text("Launch Play Mode")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Test Screens",
                    style = MaterialTheme.typography.headlineMedium
                )
                Button(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reset All Data")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Test screens list
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(testScreens) { screen ->
                    TestScreenCard(
                        screen = screen,
                        status = testStatuses[screen.route] ?: TestStatus.UNTESTED,
                        onNavigate = { onNavigate(screen.route) }
                    )
                }
            }
        }
    }
    
    // Reset confirmation dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data") },
            text = { Text("This will reset all test statuses and app data. Continue?") },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            statusTracker.resetAllTests()
                            testScreens.forEach { screen ->
                                testStatuses[screen.route] = TestStatus.UNTESTED
                            }
                            showResetDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Test screen definition
 */
data class TestScreenDef(
    val route: String,
    val name: String,
    val category: TestCategory,
    val dependencies: List<String>,
    val defaultStatus: TestStatus = TestStatus.UNTESTED
)

/**
 * Test screen card
 */
@Composable
fun TestScreenCard(
    screen: TestScreenDef,
    status: TestStatus,
    onNavigate: () -> Unit
) {
    Card(
        onClick = onNavigate,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = screen.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = screen.category.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Status indicator
            StatusChip(status = status)
        }
    }
}

/**
 * Status chip
 */
@Composable
fun StatusChip(status: TestStatus) {
    val (text, color) = when (status) {
        TestStatus.UNTESTED -> "Untested" to MaterialTheme.colorScheme.onSurfaceVariant
        TestStatus.PASS -> "Pass" to MaterialTheme.colorScheme.primary
        TestStatus.FAIL -> "Fail" to MaterialTheme.colorScheme.error
    }
    
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
