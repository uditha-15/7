package ai.vigilant.app.wear.datalayer

import android.content.Context
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class WearDataLayerClient(context: Context) {
    private val dataClient: DataClient = Wearable.getDataClient(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    private var job: Job? = null
    private val batch = mutableListOf<Pair<String, FloatArray>>()

    fun startCollect(flow: kotlinx.coroutines.flow.Flow<Pair<String, FloatArray>>){
        job?.cancel()
        job = scope.launch {
            flow.collect { ev ->
                batch.add(ev)
                if (batch.size >= 10) {
                    sendBatch()
                }
            }
        }
    }

    fun stop() { job?.cancel(); job = null }

    private fun sendBatch(){
        val request = PutDataMapRequest.create("/vigilant/stream")
        val dataMap = request.dataMap
        
        // Parse sensor data from batch
        val heartRate = batch.find { it.first == "hr" }?.second?.get(0) ?: 0f
        val temperature = batch.find { it.first == "temp" }?.second?.get(0) ?: 0f
        val accel = batch.find { it.first == "accel" }?.second ?: floatArrayOf(0f, 0f, 0f)
        val gyro = batch.find { it.first == "gyro" }?.second ?: floatArrayOf(0f, 0f, 0f)
        
        // Validate data before sending
        if (heartRate > 0 && heartRate < 220) {
            dataMap.putFloat("heart_rate", heartRate)
        }
        if (temperature > 0) {
            dataMap.putFloat("temperature", temperature)
        }
        if (accel.isNotEmpty()) {
            dataMap.putFloatArray("accelerometer", accel)
        }
        if (gyro.isNotEmpty()) {
            dataMap.putFloatArray("gyroscope", gyro)
        }
        dataMap.putLong("timestamp", System.currentTimeMillis())
        
        // Send via Data Layer
        dataClient.putDataItem(request.asPutDataRequest())
        batch.clear()
        
        android.util.Log.d("WearDataLayerClient", "Sent batch: HR=$heartRate, Temp=$temperature")
    }
}
