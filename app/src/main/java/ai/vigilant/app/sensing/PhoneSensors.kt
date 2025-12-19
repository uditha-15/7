package ai.vigilant.app.sensing

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SensorData(
    val accelerometer: FloatArray,
    val gyroscope: FloatArray,
    val timestamp: Long
)

@Singleton
class PhoneSensors @Inject constructor(
    private val context: Context
) {
    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    
    fun sensorFlow(): Flow<SensorData> = callbackFlow {
        val accelBuffer = FloatArray(3)
        val gyroBuffer = FloatArray(3)
        var lastTimestamp = 0L
        
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelBuffer, 0, 3)
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        System.arraycopy(event.values, 0, gyroBuffer, 0, 3)
                        val now = System.currentTimeMillis()
                        if (now - lastTimestamp >= 100) { // Emit every 100ms
                            trySend(SensorData(
                                accelerometer = accelBuffer.copyOf(),
                                gyroscope = gyroBuffer.copyOf(),
                                timestamp = now
                            ))
                            lastTimestamp = now
                        }
                    }
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST) }
        gyroscope?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST) }
        
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
    
    fun isAvailable(): Boolean = accelerometer != null && gyroscope != null
}

