package org.anuvar.lockedmysteries.systems.input

/**
 * Input accumulator for gauge-based controls
 * Accumulates tilt input for speed control
 */
class InputAccumulator {
    private var gauge: Float = 0f // 0.0 to 1.0
    
    // Accumulation parameters (slowed down)
    private val accumulateRate = 0.005f // Per frame when tilting (reduced from 0.02f)
    private val decayRate = 0.002f // Per frame when returning (reduced from 0.01f)
    private val resetThreshold = 0.12f // Fast motion threshold
    
    /**
     * Update gauge based on tilt
     * @param normalizedY Normalized Y-axis tilt (-1.0 to 1.0)
     * @param deltaY Change in Y tilt (for fast motion detection)
     */
    fun update(normalizedY: Float, deltaY: Float = 0f): Float {
        // Calculate tilt angle: -30° (back) to +45° (forward)
        // Accumulation starts at -30° (tilted back/up) and increases as we tilt forward
        // At -30°: normalizedY ≈ 0.5 (sin(30°))
        // At 0° (upright): normalizedY ≈ 0
        // At +45° (forward): normalizedY ≈ -0.707 (sin(-45°))
        
        val backTiltThreshold = 0.5f // sin(30°) - 30° above plane
        val forwardTiltThreshold = -0.707f // sin(-45°) - 45° below plane
        
        when {
            // Fast upright motion resets gauge
            deltaY > resetThreshold -> {
                gauge = 0f
            }
            // In reactive range: accumulation starts at -30° (backTiltThreshold = 0.5)
            // and fills as we tilt forward to +45° (forwardTiltThreshold = -0.707)
            normalizedY <= backTiltThreshold && normalizedY >= forwardTiltThreshold -> {
                // Map normalizedY from [backTiltThreshold, forwardTiltThreshold] to [0, 1]
                // When normalizedY = backTiltThreshold (0.5) at -30°: gauge = 0.0
                // When normalizedY = forwardTiltThreshold (-0.707) at +45°: gauge = 1.0
                val range = backTiltThreshold - forwardTiltThreshold // 0.5 - (-0.707) = 1.207
                val position = backTiltThreshold - normalizedY // Distance from back threshold (0.0 at -30°, 1.207 at +45°)
                val targetGauge = (position / range).coerceIn(0f, 1f)
                
                // Smoothly approach target gauge based on tilt position
                val difference = targetGauge - gauge
                when {
                    difference > accumulateRate -> {
                        gauge = (gauge + accumulateRate).coerceIn(0f, 1f)
                    }
                    difference < -decayRate -> {
                        gauge = (gauge - decayRate).coerceIn(0f, 1f)
                    }
                    else -> {
                        gauge = targetGauge // Snap to target when close
                    }
                }
            }
            // Outside reactive range - decay gauge
            else -> {
                gauge = (gauge - decayRate).coerceIn(0f, 1f)
            }
        }
        return gauge
    }
    
    /**
     * Get current gauge value
     */
    fun getGauge(): Float = gauge
    
    /**
     * Reset gauge
     */
    fun reset() {
        gauge = 0f
    }
}

/**
 * Calculate tilt angle from normalized Y value
 * Expanded reactive area: ~30° above plane + 45° below plane = 75° total
 * Upright is parallel to ground (normalizedY = 0)
 */
fun calculateTiltAngle(normalizedY: Float): Float {
    // Normalized Y: -1.0 (straight down) to 1.0 (straight up)
    // Upright (parallel to ground): normalizedY ≈ 0
    // We want: -30° (tilted back/up) to +45° (tilted forward/down)
    
    // When normalizedY = 1.0 (straight up), that's 90° above plane
    // When normalizedY = -1.0 (straight down), that's 90° below plane
    
    // For 30° above plane (tilted back): sin(30°) ≈ 0.5, so normalizedY ≈ 0.5
    // For 45° below plane (tilted forward): sin(-45°) ≈ -0.707, so normalizedY ≈ -0.707
    
    val backTiltThreshold = 0.5f // sin(30°) - 30° above plane
    val forwardTiltThreshold = -0.707f // sin(-45°) - 45° below plane
    
    return when {
        normalizedY > backTiltThreshold -> {
            // Between upright and 30° back
            val ratio = normalizedY / backTiltThreshold
            -30f * ratio // Negative because it's "back" from reference
        }
        normalizedY >= 0f -> 0f // Upright (parallel to ground)
        normalizedY < forwardTiltThreshold -> 45f // Maximum forward tilt (45°)
        else -> {
            // Between upright and 45° forward
            val ratio = normalizedY / forwardTiltThreshold
            45f * ratio
        }
    }
}

/**
 * Check if tilt is in reactive range (within ±30° of horizontal or forward)
 */
fun isInReactiveRange(normalizedY: Float): Boolean {
    val backTiltThreshold = 0.5f // sin(30°)
    val forwardTiltThreshold = -0.707f // sin(-45°)
    return normalizedY >= forwardTiltThreshold && normalizedY <= backTiltThreshold
}

/**
 * Get speed multiplier index from tilt angle
 * Maps -30° to +45° tilt to speed multiplier indices (0-6 for 7 speed options)
 * -30° (back) = index 0, +45° (forward) = index 6
 */
fun tiltAngleToSpeedIndex(angle: Float): Int {
    // Map -30° to +45° to indices 0-6
    // Range: 75° total (-30° to +45°)
    val normalizedAngle = (angle + 30f) / 75f // Normalize to 0-1
    val index = (normalizedAngle * 6f).toInt().coerceIn(0, 6)
    return index
}
