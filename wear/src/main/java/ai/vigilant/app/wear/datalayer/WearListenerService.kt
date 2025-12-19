package ai.vigilant.app.wear.datalayer

import ai.vigilant.app.wear.sensors.WearSensorStreamer
import android.content.Intent
import com.google.android.gms.wearable.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WearListenerService : WearableListenerService() {
    
    private lateinit var dataClient: DataClient
    private lateinit var messageClient: MessageClient
    private lateinit var sensorStreamer: WearSensorStreamer
    private val scope = CoroutineScope(Dispatchers.Default)
    
    override fun onCreate() {
        super.onCreate()
        dataClient = Wearable.getDataClient(this)
        messageClient = Wearable.getMessageClient(this)
        sensorStreamer = WearSensorStreamer(this)
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startSensorStreaming()
        return START_STICKY
    }
    
    private fun startSensorStreaming() {
        scope.launch {
            sensorStreamer.start()
            sensorStreamer.stream().collect { (sensorType, values) ->
                sendSensorData(sensorType, values)
            }
        }
    }
    
    private fun sendSensorData(sensorType: String, values: FloatArray) {
        val dataMap = DataMap().apply {
            putFloatArray(sensorType, values)
            putLong("timestamp", System.currentTimeMillis())
        }
        
        val request = PutDataMapRequest.create("/sensor_data").apply {
            dataMap.putAll(dataMap)
        }.asPutDataRequest()
        
        dataClient.putDataItem(request)
    }
    
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        // Handle incoming data from phone if needed
    }
    
    override fun onMessageReceived(messageEvent: MessageEvent) {
        when (messageEvent.path) {
            "/alert" -> {
                val message = String(messageEvent.data)
                // Handle alert from phone
                // Could show notification or vibrate watch
            }
        }
    }
}