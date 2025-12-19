package ai.vigilant.app.wear.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch

class WearSensorStreamer(context: Context) : SensorEventListener {
    private val mgr = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val scope = CoroutineScope(Dispatchers.Default)
    private val out = Channel<Pair<String, FloatArray>>(Channel.BUFFERED)

    fun stream() = out.consumeAsFlow()

    fun start() {
        mgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also {
            mgr.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        mgr.getDefaultSensor(Sensor.TYPE_GYROSCOPE)?.also {
            mgr.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        mgr.getDefaultSensor(Sensor.TYPE_HEART_RATE)?.also {
            mgr.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        mgr.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)?.also {
            mgr.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() { mgr.unregisterListener(this) }

    override fun onSensorChanged(event: SensorEvent) {
        val key = when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> "accel"
            Sensor.TYPE_GYROSCOPE -> "gyro"
            Sensor.TYPE_HEART_RATE -> "hr"
            Sensor.TYPE_AMBIENT_TEMPERATURE -> "temp"
            else -> return
        }
        out.trySend(key to event.values.clone())
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
