package ai.vigilant.app.service

import ai.vigilant.app.ble.BleHeartRateClient
import ai.vigilant.app.datalayer.PhoneDataLayerClient
import ai.vigilant.app.datalayer.WearData
import ai.vigilant.app.ml.VadGate
import ai.vigilant.app.ml.YamnetClassifier
import ai.vigilant.app.ml.HateSpeechDetector
import ai.vigilant.app.ml.SpeechRecognizer
import ai.vigilant.app.sensing.*
import ai.vigilant.app.sensing.DwellState
import ai.vigilant.app.sensing.HomeGeofence
import ai.vigilant.app.util.Config
import ai.vigilant.app.util.Notifications
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class GuardianService : Service() {
    companion object {
        const val ACTION_SIMULATE_DISTRESS = "ai.vigilant.app.action.SIMULATE_DISTRESS"
        const val ACTION_SIMULATE_MOTION = "ai.vigilant.app.action.SIMULATE_MOTION"
        const val ACTION_SIMULATE_VITALS = "ai.vigilant.app.action.SIMULATE_VITALS"
        const val ACTION_SIMULATE_DWELL = "ai.vigilant.app.action.SIMULATE_DWELL"
        const val ACTION_RESET_SIM = "ai.vigilant.app.action.RESET_SIM"
        const val ACTION_CANCEL_ALERT = "ai.vigilant.app.action.CANCEL_ALERT"
    }
    
    @Inject lateinit var audio: AudioCapturer
    @Inject lateinit var fusion: FusionEngine
    @Inject lateinit var alerts: AlertManager
    @Inject lateinit var yamnetClassifier: YamnetClassifier
    @Inject lateinit var motionHeuristics: MotionHeuristics
    @Inject lateinit var phoneSensors: PhoneSensors
    @Inject lateinit var bleClient: BleHeartRateClient
    @Inject lateinit var phoneDataLayerClient: PhoneDataLayerClient
    @Inject lateinit var hateSpeechDetector: HateSpeechDetector
    @Inject lateinit var speechRecognizer: SpeechRecognizer
    
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var monitoringJob: Job? = null
    private var vadGate = VadGate()
    private val speechBuffer = mutableListOf<ShortArray>()
    
    // Sensor data buffers
    private val accelerometerBuffer = mutableListOf<FloatArray>()
    private val gyroscopeBuffer = mutableListOf<FloatArray>()
    
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }
    
    private var isTestingMode = false
    private var simulatedRisks = mutableMapOf<String, Double>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Create notification channel
        createNotificationChannel()
        
        // Start foreground immediately
        startForeground(1, Notifications.foreground(
            this,
            Config.notificationChannelId,
            "VigilantAI Guardian",
            "Guardian Active"
        ))
        
        android.util.Log.d(Config.TAG_SERVICE, "GuardianService started")
        
        // Handle action intents
        when (intent?.action) {
            ACTION_SIMULATE_DISTRESS -> {
                android.util.Log.d(Config.TAG_SERVICE, "Simulating distress")
                simulatedRisks["audio"] = 0.95
                fusion.updateAudioRisk(0.95)
            }
            ACTION_SIMULATE_MOTION -> {
                android.util.Log.d(Config.TAG_SERVICE, "Simulating motion")
                simulatedRisks["motion"] = 0.9
                fusion.updateMotionRisk(0.9)
            }
            ACTION_SIMULATE_VITALS -> {
                android.util.Log.d(Config.TAG_SERVICE, "Simulating vitals")
                simulatedRisks["vitals"] = 0.85
                fusion.updateVitalsRisk(150f, 39.5f)
            }
            ACTION_SIMULATE_DWELL -> {
                android.util.Log.d(Config.TAG_SERVICE, "Simulating dwell")
                simulatedRisks["dwell"] = 0.85
                fusion.updateDwellRisk(0.85, Pair(37.7749, -122.4194))
            }
            ACTION_RESET_SIM -> {
                android.util.Log.d(Config.TAG_SERVICE, "Resetting simulation")
                simulatedRisks.clear()
                fusion.updateAudioRisk(0.0)
                fusion.updateMotionRisk(0.0)
                fusion.updateVitalsRisk(75f, 36.5f)
                fusion.updateDwellRisk(0.0, null)
            }
            ACTION_CANCEL_ALERT -> {
                android.util.Log.d(Config.TAG_SERVICE, "Cancelling alert")
                alerts.cancelAlert()
            }
        }

        // Initialize ML models
        try {
            yamnetClassifier.load()
            if (yamnetClassifier.isLoaded()) {
                android.util.Log.d(Config.TAG_SERVICE, "YamNet model loaded successfully")
            } else {
                android.util.Log.e(Config.TAG_SERVICE, "Failed to load YamNet model")
            }
            
            // Initialize speech recognizer
            speechRecognizer.initialize()
            
            // Start continuous speech recognition
            if (speechRecognizer.isAvailable()) {
                speechRecognizer.startListening { recognizedText ->
                    // Handle recognized speech
                    recognizedText.forEach { text ->
                        val detection = hateSpeechDetector.detectThreat(text)
                        if (detection.isThreat) {
                            android.util.Log.w(Config.TAG_AUDIO, "HATE SPEECH DETECTED! Text: '$text', Level: ${detection.threatLevel}, Words: ${detection.detectedWords}")
                            // Trigger immediate alert
                            scope.launch {
                                val location = getCurrentLocation()
                                alerts.trigger(
                                    lat = location?.first,
                                    lng = location?.second,
                                    risk = detection.threatLevel.toDouble(),
                                    labelsJson = """{"type":"hate_speech","category":"${detection.category}","text":"$text","words":${detection.detectedWords}}"""
                                )
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "Error loading ML models", e)
        }
        
        // Start monitoring
        startMonitoring()
        
        return START_STICKY
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Config.notificationChannelId,
                "Guardian Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Guardian service notifications"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = scope.launch {
            // Start audio processing
            launch { processAudio() }
            
            // Start GPS processing
            launch { processGPS() }
            
            // Start BLE heart rate processing
            launch { processHeartRate() }
            
            // Start watch data listener
            launch { processWatchData() }
            
            // Start phone sensors (accelerometer/gyroscope)
            launch { processPhoneSensors() }
            
            // Monitor fusion engine for alerts
            launch { monitorFusionEngine() }
            
            // Testing mode random risk modulation
            launch { processTestingMode() }
        }
    }

    private suspend fun processAudio() {
        try {
            audio.start()
            audio.frames().collectLatest { frame ->
                // Voice Activity Detection
                if (vadGate.isVoice(frame)) {
                    // Classify audio with YamNet
                    val result = yamnetClassifier.classify(frame)
                    
                    // Also check for threat keywords using audio pattern analysis
                    val threatKeywords = detectThreatKeywords(frame)
                    val threatRisk = threatKeywords.maxOfOrNull { it.threatLevel } ?: 0.0
                    
                    // Note: Speech recognition is handled separately by Android SpeechRecognizer
                    // which manages its own audio stream. Results are processed in onStartCommand()
                    
                    // Combine YamNet distress and threat detection
                    val combinedRisk = maxOf(result.distressScore.toDouble(), threatRisk)
                    
                    if (!isTestingMode || !simulatedRisks.containsKey("audio")) {
                        // Update fusion engine with combined audio/threat risk
                        fusion.updateAudioRisk(combinedRisk)
                    }
                    
                    // Log detection
                    if (result.isDistress) {
                        android.util.Log.d(Config.TAG_AUDIO, "Distress detected: ${result.top5}")
                    }
                    if (threatRisk > 0.5) {
                        android.util.Log.w(Config.TAG_AUDIO, "THREAT DETECTED! Risk: $threatRisk, Keywords: ${threatKeywords.map { it.word }}")
                        // Immediate alert for aggressive speech patterns
                        scope.launch {
                            val location = getCurrentLocation()
                            alerts.trigger(
                                lat = location?.first,
                                lng = location?.second,
                                risk = threatRisk,
                                labelsJson = """{"type":"threat","keywords":${threatKeywords.map { it.word }}}"""
                            )
                        }
                    }
                } else {
                    // No voice activity, reset audio risk
                    if (!isTestingMode || !simulatedRisks.containsKey("audio")) {
                        fusion.updateAudioRisk(0.0)
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_AUDIO, "Audio processing error", e)
        }
    }
    
    /**
     * Simple keyword-based threat detection using audio pattern analysis
     * Note: This is a simplified approach. For full speech recognition, integrate ASR model.
     */
    private fun detectThreatKeywords(frame: ShortArray): List<ThreatKeyword> {
        // For now, detect high-amplitude spikes with specific patterns
        // This mimics detection of shouted/threatened speech
        
        val threats = mutableListOf<ThreatKeyword>()
        
        // Calculate audio intensity
        val intensity = frame.map { kotlin.math.abs(it.toDouble()) }.average()
        val maxAmp = frame.maxOfOrNull { kotlin.math.abs(it.toDouble()) } ?: 0.0
        
        // High intensity patterns indicate aggressive speech
        if (intensity > 8000 && maxAmp > 15000) {
            // Pattern suggests threat/shouting
            threats.add(ThreatKeyword("aggressive_speech", 0.7))
        }
        
        // Sudden amplitude spikes indicate distress/threat
        var spikeCount = 0
        for (i in 1 until frame.size) {
            val diff = kotlin.math.abs(frame[i] - frame[i-1])
            if (diff > 10000) spikeCount++
        }
        
        if (spikeCount > 100) {
            threats.add(ThreatKeyword("emotional_distress", 0.8))
        }
        
        return threats
    }
    
    data class ThreatKeyword(val word: String, val threatLevel: Double)

    private suspend fun processGPS() {
        try {
            val homeGeofence = HomeGeofence(
                lat = 37.7749, // TODO: Load from SettingsRepository
                lng = -122.4194,
                radiusMeters = 100f
            )
            
            val gpsTracker = GpsTracker(fusedLocationClient, homeGeofence)
            
            gpsTracker.dwellFlow().collectLatest { dwellState ->
                when (dwellState) {
                    is DwellState.Moving -> {
                        if (!isTestingMode || !simulatedRisks.containsKey("dwell")) {
                            fusion.updateDwellRisk(0.0, getCurrentLocation())
                        }
                    }
                    is DwellState.Dwelling -> {
                        val risk = (dwellState.minutes.toDouble() / Config.dwellMinutesDefault.toDouble()).coerceIn(0.0, 1.0)
                        if (!isTestingMode || !simulatedRisks.containsKey("dwell")) {
                            fusion.updateDwellRisk(risk, getCurrentLocation())
                        }
                        android.util.Log.d(Config.TAG_GPS, "Dwelling detected: ${dwellState.minutes} minutes")
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_GPS, "GPS processing error", e)
        }
    }
    
    private suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return try {
            val location = fusedLocationClient.lastLocation.await()
            location?.let { Pair(it.latitude, it.longitude) }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_GPS, "Failed to get location", e)
            null
        }
    }

    private suspend fun processHeartRate() {
        try {
            bleClient.heartRateFlow().collect { heartRate ->
                try {
                    val risk = bleClient.calculateRisk(heartRate)
                    
                    if (!isTestingMode || !simulatedRisks.containsKey("vitals")) {
                        fusion.updateVitalsRisk(heartRate, 36.5f) // Temperature from sensors
                    }
                    
                    android.util.Log.d(Config.TAG_VITALS, "Heart rate: $heartRate bpm, risk: $risk")
                } catch (e: Exception) {
                    android.util.Log.e(Config.TAG_VITALS, "Error processing HR data", e)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_VITALS, "Heart rate flow error", e)
        }
    }
    
    private suspend fun processWatchData() {
        try {
            phoneDataLayerClient.startListening().collect { wearData ->
                try {
                    android.util.Log.d(Config.TAG_VITALS, "Received watch data: HR=${wearData.heartRate}, Temp=${wearData.temperature}")
                    
                    // Update vitals with watch data
                    if (!isTestingMode || !simulatedRisks.containsKey("vitals")) {
                        fusion.updateVitalsRisk(wearData.heartRate, wearData.temperature)
                    }
                    
                    // Add watch accelerometer/gyroscope data to buffers
                    accelerometerBuffer.add(wearData.accelerometer)
                    gyroscopeBuffer.add(wearData.gyroscope)
                    
                    // Keep buffer size manageable
                    if (accelerometerBuffer.size > 50) {
                        accelerometerBuffer.removeFirst()
                    }
                    if (gyroscopeBuffer.size > 50) {
                        gyroscopeBuffer.removeFirst()
                    }
                    
                    android.util.Log.d(Config.TAG_MOTION, "Watch motion data added: accel=${wearData.accelerometer.contentToString()}, gyro=${wearData.gyroscope.contentToString()}")
                } catch (e: Exception) {
                    android.util.Log.e(Config.TAG_VITALS, "Error processing watch data", e)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_VITALS, "Watch data flow error", e)
        }
    }

    private suspend fun processPhoneSensors() {
        try {
            if (!phoneSensors.isAvailable()) {
                android.util.Log.w(Config.TAG_MOTION, "Phone sensors not available")
                return
            }
            
            phoneSensors.sensorFlow().collectLatest { sensorData ->
                // Buffer sensor data
                accelerometerBuffer.add(sensorData.accelerometer)
                gyroscopeBuffer.add(sensorData.gyroscope)
                
                // Keep buffer size manageable
                if (accelerometerBuffer.size > 50) {
                    accelerometerBuffer.removeFirst()
                }
                if (gyroscopeBuffer.size > 50) {
                    gyroscopeBuffer.removeFirst()
                }
                
                // Process motion every second (using timer)
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_MOTION, "Phone sensors processing error", e)
        }
    }
    
    private suspend fun processMotion() {
        while (scope.isActive) {
            delay(1000) // Process motion every second
            
            if (accelerometerBuffer.isNotEmpty() && gyroscopeBuffer.isNotEmpty()) {
                try {
                    val motionMetrics = motionHeuristics.compute(
                        accelerometerBuffer.toList(),
                        gyroscopeBuffer.toList()
                    )
                    
                    if (!isTestingMode || !simulatedRisks.containsKey("motion")) {
                        fusion.updateMotionRisk(motionMetrics.risk)
                    }
                    
                    // Log high motion risk
                    if (motionMetrics.risk > 0.7) {
                        android.util.Log.d(Config.TAG_MOTION, "High motion risk: $motionMetrics")
                    }
                } catch (e: Exception) {
                    android.util.Log.e(Config.TAG_MOTION, "Motion processing error", e)
                }
            }
        }
    }

    private suspend fun monitorFusionEngine() {
        try {
            fusion.state.collectLatest { state ->
                android.util.Log.d(Config.TAG_FUSION, "Fusion state changed: $state")
                
                if (state == FusionEngine.State.TRIGGERED) {
                    val riskScore = fusion.risk.first()
                    val location = fusion.currentLocation.first()
                    
                    // Log fusion state
                    val detailedRisk = fusion.getDetailedRisk()
                    android.util.Log.w(Config.TAG_FUSION, "🚨 ALERT TRIGGERED! Risk: $riskScore, Details: $detailedRisk")
                    
                    // Trigger alert
                    alerts.trigger(
                        lat = location?.first,
                        lng = location?.second,
                        risk = riskScore,
                        labelsJson = """{"trigger":"fusion","audio":${detailedRisk["audio"]},"motion":${detailedRisk["motion"]},"vitals":${detailedRisk["vitals"]},"dwell":${detailedRisk["dwell"]}}"""
                    )
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_FUSION, "Fusion engine monitoring error", e)
        }
    }
    
    private suspend fun processTestingMode() {
        while (scope.isActive) {
            delay(2000) // Check every 2 seconds
            
            if (isTestingMode) {
                // Randomly modulate risks for testing
                val rand = Math.random()
                if (rand < 0.1) { // 10% chance to increase risk
                    val component = listOf("audio", "motion", "vitals", "dwell").random()
                    val risk = Math.random() * 0.5 + 0.5 // 0.5 to 1.0
                    
                    when (component) {
                        "audio" -> fusion.updateAudioRisk(risk)
                        "motion" -> fusion.updateMotionRisk(risk)
                        "vitals" -> fusion.updateVitalsRisk(75f + (Math.random() * 50).toFloat(), 36.5f)
                        "dwell" -> fusion.updateDwellRisk(risk, Pair(37.7749, -122.4194))
                    }
                    
                    android.util.Log.d(Config.TAG_SERVICE, "Testing mode: modulated $component risk to $risk")
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        android.util.Log.d(Config.TAG_SERVICE, "GuardianService destroyed")
        monitoringJob?.cancel()
        audio.stop()
        yamnetClassifier.close()
        alerts.stopSiren()
        scope.cancel()
    }
}

// Helper extension for LocationResult
private suspend fun Task<android.location.Location>.await(): android.location.Location? {
    return suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resume(null)
            }
        }
    }
}
