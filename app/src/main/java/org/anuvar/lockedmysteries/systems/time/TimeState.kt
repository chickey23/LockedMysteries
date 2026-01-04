package org.anuvar.lockedmysteries.systems.time

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Time state for the app
 */
data class TimeState(
    val baseDate: LocalDateTime = LocalDateTime.now(),
    val speedMultiplier: Float = 1.0f,
    val accumulatedTimeOffset: Long = 0L, // milliseconds
    val lastFrameTime: Long = System.currentTimeMillis(),
    val currentRealTime: Long = System.currentTimeMillis()
) {
    /**
     * Get simulated time (real time + accumulated offset)
     */
    fun getSimulatedTime(): LocalDateTime {
        val totalOffsetMs = accumulatedTimeOffset
        return baseDate.plusNanos(totalOffsetMs * 1_000_000L)
    }
    
    /**
     * Get time of day (0.0-24.0 hours)
     */
    fun getTimeOfDay(): Float {
        val simulated = getSimulatedTime()
        return simulated.hour + simulated.minute / 60f + simulated.second / 3600f
    }
}

/**
 * Speed multiplier options
 */
object TimeConstants {
    val SPEED_OPTIONS = listOf(
        1.0f,      // 1x
        20.0f,     // 20x
        60.0f,     // 60x
        1200.0f,   // 1.2Kx
        3600.0f,   // 3.6Kx
        72000.0f,  // 72Kx
        216000.0f, // 216Kx
        432000.0f, // 432Kx
        8600000.0f, // 8.6Mx
        25900000.0f // 25.9Mx
    )
    
    fun indexToMultiplier(index: Int): Float {
        return SPEED_OPTIONS.getOrElse(index.coerceIn(0, SPEED_OPTIONS.size - 1)) { 1.0f }
    }
    
    fun multiplierToIndex(multiplier: Float): Int {
        return SPEED_OPTIONS.indexOfFirst { it >= multiplier }.takeIf { it >= 0 } 
            ?: SPEED_OPTIONS.size - 1
    }
}

/**
 * Time cycles
 */
enum class TimeCycle {
    DAWN,      // 5:00 - 7:00
    MORNING,   // 7:00 - 11:00
    NOON,      // 11:00 - 13:00
    AFTERNOON, // 13:00 - 17:00
    DUSK,      // 17:00 - 19:00
    NIGHT      // 19:00 - 5:00
}

/**
 * Get time cycle from hour
 */
fun getTimeCycleFromHour(hour: Float): TimeCycle {
    return when {
        hour >= 5f && hour < 7f -> TimeCycle.DAWN
        hour >= 7f && hour < 11f -> TimeCycle.MORNING
        hour >= 11f && hour < 13f -> TimeCycle.NOON
        hour >= 13f && hour < 17f -> TimeCycle.AFTERNOON
        hour >= 17f && hour < 19f -> TimeCycle.DUSK
        else -> TimeCycle.NIGHT
    }
}
