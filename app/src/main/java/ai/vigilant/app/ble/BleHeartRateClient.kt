package ai.vigilant.app.ble

import ai.vigilant.app.util.Config
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.ParcelUuid
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleHeartRateClient @Inject constructor(
    private val context: Context
) {
    private val bluetoothManager: BluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    
    private val HEART_RATE_SERVICE_UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
    private val HEART_RATE_MEASUREMENT_UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
    
    private var gatt: BluetoothGatt? = null
    private var connectedDevice: BluetoothDevice? = null
    
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState
    
    private val _currentHeartRate = MutableStateFlow<Float?>(null)
    val currentHeartRate: StateFlow<Float?> = _currentHeartRate
    
    private val simulatedBaseline = Config.hrBaselineDefault
    private val hrHistory = mutableListOf<Float>()
    
    enum class ConnectionState {
        DISCONNECTED,
        SCANNING,
        CONNECTING,
        CONNECTED,
        SUBSCRIBED
    }
    
    fun heartRateFlow(): Flow<Float> = callbackFlow {
        var connectionAttempted = false
        
        // Try to connect to real watch
        launch {
            try {
                if (isBluetoothAvailable()) {
                    android.util.Log.d(Config.TAG_BLE, "Attempting BLE connection...")
                    startScanning()
                    connectionAttempted = true
                } else {
                    android.util.Log.w(Config.TAG_BLE, "Bluetooth not available")
                }
            } catch (e: Exception) {
                android.util.Log.e(Config.TAG_BLE, "Failed to start scanning", e)
            }
        }
        
        // Emit real HR if available
        launch {
            try {
                _currentHeartRate.collect { hr ->
                    hr?.let { 
                        android.util.Log.d(Config.TAG_BLE, "Emitting real HR: $hr")
                        trySend(it) 
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e(Config.TAG_BLE, "Error collecting real HR", e)
            }
        }
        
        // Fallback to simulated after 10 seconds if no connection
        launch {
            kotlinx.coroutines.delay(10000)
            if (!connectionAttempted || _currentHeartRate.value == null) {
                android.util.Log.w(Config.TAG_BLE, "Using simulated HR (no watch connected)")
                while (isActive) {
                    val simulatedHR = generateSimulatedHR()
                    trySend(simulatedHR)
                    kotlinx.coroutines.delay(1000)
                }
            }
        }
        
        awaitClose {
            disconnect()
        }
    }
    
    private fun startScanning() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            android.util.Log.w(Config.TAG_BLE, "Bluetooth not enabled")
            return
        }
        
        _connectionState.value = ConnectionState.SCANNING
        
        val scanner = bluetoothAdapter.bluetoothLeScanner
        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(HEART_RATE_SERVICE_UUID))
            .build()
        
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        
        scanner.startScan(listOf(filter), settings, object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device
                android.util.Log.d(Config.TAG_BLE, "Found BLE device: ${device.address}")
                scanner.stopScan(this)
                connectToDevice(device)
            }
            
            override fun onScanFailed(errorCode: Int) {
                android.util.Log.e(Config.TAG_BLE, "BLE scan failed: $errorCode")
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        })
    }
    
    private fun connectToDevice(device: BluetoothDevice) {
        _connectionState.value = ConnectionState.CONNECTING
        connectedDevice = device
        
        gatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            device.connectGatt(context, false, gattCallback)
        }
    }
    
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            android.util.Log.d(Config.TAG_BLE, "Connection state changed: $newState")
            
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    _connectionState.value = ConnectionState.CONNECTED
                    gatt.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    _connectionState.value = ConnectionState.DISCONNECTED
                    gatt.close()
                }
            }
        }
        
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(HEART_RATE_SERVICE_UUID)
                service?.let {
                    val characteristic = it.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)
                    characteristic?.let { char ->
                        gatt.setCharacteristicNotification(char, true)
                        
                        // Enable notifications
                        val descriptor = char.getDescriptor(
                            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
                        )
                        descriptor?.let {
                            it.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                            gatt.writeDescriptor(it)
                        }
                        
                        _connectionState.value = ConnectionState.SUBSCRIBED
                    }
                }
            }
        }
        
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            val data = characteristic.value
            if (data.isNotEmpty()) {
                val heartRate = parseHeartRate(data)
                heartRate?.let {
                    _currentHeartRate.value = it
                    android.util.Log.d(Config.TAG_BLE, "Heart rate: $it bpm")
                }
            }
        }
    }
    
    private fun parseHeartRate(data: ByteArray): Float? {
        if (data.isEmpty()) return null
        
        val flags = data[0].toInt()
        val format = (flags and 0x01) != 0
        
        return if (format) {
            // 16-bit heart rate
            ((data[1].toInt() and 0xFF) or ((data[2].toInt() and 0xFF) shl 8)).toFloat()
        } else {
            // 8-bit heart rate
            (data[1].toInt() and 0xFF).toFloat()
        }
    }
    
    private fun disconnect() {
        gatt?.disconnect()
        gatt?.close()
        gatt = null
        connectedDevice = null
    }
    
    private fun isBluetoothAvailable(): Boolean {
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled
    }
    
    private fun generateSimulatedHR(): Float {
        // Generate realistic simulated HR with some variation
        val variation = (Math.random() * 10 - 5).toFloat()
        val hr = simulatedBaseline + variation
        
        // Update history for risk calculation
        hrHistory.add(hr)
        if (hrHistory.size > Config.hrBaselineWindowSize) {
            hrHistory.removeFirst()
        }
        
        return hr.coerceIn(40f, 200f)
    }
    
    fun calculateRisk(heartRate: Float): Double {
        val baseline = hrHistory.average().toFloat().takeIf { it > 0 } ?: simulatedBaseline
        val ratio = heartRate / baseline
        
        return when {
            ratio > Config.hrSpikeThreshold -> {
                val excess = ratio - Config.hrSpikeThreshold
                (excess * 0.5).coerceIn(0.0, 1.0)
            }
            heartRate < 50 -> 0.8 // Dangerously low
            else -> 0.0
        }
    }
}

