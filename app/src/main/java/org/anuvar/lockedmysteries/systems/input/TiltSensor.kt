package org.anuvar.lockedmysteries.systems.input

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Tilt sensor state
 */
data class TiltState(
    val tiltX: Float = 0f, // Left/Right tilt (-1.0 to 1.0)
    val tiltY: Float = 0f, // Forward/Backward tilt (-1.0 to 1.0)
    val tiltZ: Float = 0f, // Rotation tilt (-1.0 to 1.0)
    val normalizedX: Float = 0f,
    val normalizedY: Float = 0f,
    val normalizedZ: Float = 0f
)

/**
 * Tilt sensor manager
 */
class TiltSensorManager(private val context: Context) : SensorEventListener {
    private val sensorManager: SensorManager = 
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private var listener: ((TiltState) -> Unit)? = null
    
    private val gravity = 9.8f // m/s²
    
    /**
     * Register tilt sensor listener
     */
    fun register(listener: (TiltState) -> Unit) {
        this.listener = listener
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }
    
    /**
     * Unregister tilt sensor listener
     */
    fun unregister() {
        sensorManager.unregisterListener(this)
        listener = null
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            
            // Normalize to -1.0 to 1.0 range
            val normalizedX = (x / gravity).coerceIn(-1f, 1f)
            val normalizedY = (y / gravity).coerceIn(-1f, 1f)
            val normalizedZ = (z / gravity).coerceIn(-1f, 1f)
            
            listener?.invoke(
                TiltState(
                    tiltX = x,
                    tiltY = y,
                    tiltZ = z,
                    normalizedX = normalizedX,
                    normalizedY = normalizedY,
                    normalizedZ = normalizedZ
                )
            )
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }
}

/**
 * Composable hook for tilt sensor
 */
@Composable
fun rememberTiltSensor(): TiltState? {
    val context = LocalContext.current
    var tiltState by remember { mutableStateOf<TiltState?>(null) }
    val sensorManager = remember { TiltSensorManager(context) }
    
    DisposableEffect(Unit) {
        sensorManager.register { state ->
            tiltState = state
        }
        onDispose {
            sensorManager.unregister()
        }
    }
    
    return tiltState
}
