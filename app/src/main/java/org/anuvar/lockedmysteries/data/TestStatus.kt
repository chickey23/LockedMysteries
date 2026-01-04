package org.anuvar.lockedmysteries.data

/**
 * Test status for test screens
 */
enum class TestStatus {
    UNTESTED,
    PASS,
    FAIL
}

/**
 * Test screen category
 */
enum class TestCategory {
    FOUNDATION,
    ASTRONOMICAL,
    MAP,
    MOVEMENT,
    VIEW,
    LOCATION,
    ITEM,
    NPC,
    EPOCH,
    INTEGRATION
}

/**
 * Information about a test screen
 */
data class TestScreenInfo(
    val route: String,
    val name: String,
    val category: TestCategory,
    val dependencies: List<String>, // Routes of prerequisite tests
    val status: TestStatus = TestStatus.UNTESTED,
    val lastTested: Long? = null,
    val notes: String? = null
)
