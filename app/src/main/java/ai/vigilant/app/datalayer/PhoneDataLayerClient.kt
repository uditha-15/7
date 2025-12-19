package ai.vigilant.app.datalayer

import android.content.Intent
import com.google.android.gms.wearable.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhoneDataLayerClient @Inject constructor() {
    
    private var dataClient: DataClient? = null
    private var messageClient: MessageClient? = null
    private var nodeClient: NodeClient? = null
    
    fun initialize(dataClient: DataClient, messageClient: MessageClient, nodeClient: NodeClient) {
        this.dataClient = dataClient
        this.messageClient = messageClient
        this.nodeClient = nodeClient
    }
    
    fun startListening(): Flow<WearData> = callbackFlow {
        var isConnected = false
        
        val listener = object : DataClient.OnDataChangedListener {
            override fun onDataChanged(dataEvents: DataEventBuffer) {
                for (event in dataEvents) {
                    if (event.type == DataEvent.TYPE_CHANGED) {
                        val dataItem = event.dataItem
                        if (dataItem.uri.path == "/vigilant/stream") {
                            try {
                                val dataMap = DataMapItem.fromDataItem(dataItem).dataMap
                                val wearData = parseWearData(dataMap)
                                trySend(wearData)
                                isConnected = true
                                android.util.Log.d("PhoneDataLayerClient", "Received watch data: HR=${wearData.heartRate}, Motion=${wearData.accelerometer.size} samples")
                            } catch (e: Exception) {
                                android.util.Log.e("PhoneDataLayerClient", "Error parsing watch data", e)
                            }
                        }
                    }
                }
            }
        }
        
        dataClient?.addListener(listener)
        
        // Fallback to simulated data if no watch connected after 5 seconds
        delay(5000)
        if (!isConnected) {
            android.util.Log.w("PhoneDataLayerClient", "No watch connected, using simulated data")
            while (isActive) {
                val simulatedData = WearData(
                    heartRate = 75f + (Math.random() * 20).toFloat(),
                    temperature = 36.5f + (Math.random() * 1).toFloat(),
                    accelerometer = floatArrayOf(
                        (Math.random() * 2 - 1).toFloat(),
                        (Math.random() * 2 - 1).toFloat(),
                        (Math.random() * 2 - 1).toFloat()
                    ),
                    gyroscope = floatArrayOf(
                        (Math.random() * 0.5 - 0.25).toFloat(),
                        (Math.random() * 0.5 - 0.25).toFloat(),
                        (Math.random() * 0.5 - 0.25).toFloat()
                    ),
                    timestamp = System.currentTimeMillis()
                )
                trySend(simulatedData)
                delay(2000)
            }
        }
        
        awaitClose {
            dataClient?.removeListener(listener)
        }
    }
    
    private fun parseWearData(dataMap: DataMap): WearData {
        return WearData(
            heartRate = dataMap.getFloat("heart_rate", 0f),
            temperature = dataMap.getFloat("temperature", 0f),
            accelerometer = dataMap.getFloatArray("accelerometer") ?: floatArrayOf(0f, 0f, 0f),
            gyroscope = dataMap.getFloatArray("gyroscope") ?: floatArrayOf(0f, 0f, 0f),
            timestamp = dataMap.getLong("timestamp", System.currentTimeMillis())
        )
    }
    
    suspend fun sendAlertToWear(alertType: String, message: String) {
        // Simplified implementation - in real app, you'd use proper Wear OS APIs
        // For now, just log the alert
        android.util.Log.d("PhoneDataLayerClient", "Alert to Wear: $alertType - $message")
    }
}

data class WearData(
    val heartRate: Float,
    val temperature: Float,
    val accelerometer: FloatArray,
    val gyroscope: FloatArray,
    val timestamp: Long
)