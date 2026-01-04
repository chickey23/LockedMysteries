package org.anuvar.lockedmysteries.systems.time

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for time system
 */
class TimeViewModel : ViewModel() {
    private val _timeState = MutableStateFlow(TimeState())
    val timeState: StateFlow<TimeState> = _timeState.asStateFlow()
    
    /**
     * Update time state
     */
    fun updateTimeState(update: (TimeState) -> TimeState) {
        _timeState.value = update(_timeState.value)
    }
    
    /**
     * Set speed multiplier
     */
    fun setSpeedMultiplier(multiplier: Float) {
        updateTimeState { it.copy(speedMultiplier = multiplier) }
    }
    
    /**
     * Reset time to current real time
     */
    fun resetTime() {
        updateTimeState {
            TimeState(
                baseDate = java.time.LocalDateTime.now(),
                speedMultiplier = 1.0f,
                accumulatedTimeOffset = 0L,
                lastFrameTime = System.currentTimeMillis(),
                currentRealTime = System.currentTimeMillis()
            )
        }
    }
    
    /**
     * Update frame (called every frame to advance time)
     */
    fun updateFrame() {
        val currentTime = System.currentTimeMillis()
        updateTimeState { state ->
            val deltaTime = currentTime - state.lastFrameTime
            val speedMultiplier = state.speedMultiplier
            
            // Accumulate time offset based on speed multiplier
            // If multiplier is 1.0, no offset accumulates
            // If multiplier is 2.0, time moves twice as fast (1 second real = 2 seconds simulated)
            val timeOffset = (deltaTime * (speedMultiplier - 1.0f)).toLong()
            
            state.copy(
                accumulatedTimeOffset = state.accumulatedTimeOffset + timeOffset,
                lastFrameTime = currentTime,
                currentRealTime = currentTime
            )
        }
    }
}
