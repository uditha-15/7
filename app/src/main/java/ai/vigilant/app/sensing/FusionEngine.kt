package ai.vigilant.app.sensing

import ai.vigilant.app.util.Config
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FusionEngine @Inject constructor() {
    enum class State { IDLE, ARMED, TRIGGERED }

    private val _state = MutableStateFlow(State.IDLE)
    val state: StateFlow<State> = _state
    private val _risk = MutableStateFlow(0.0)
    val risk: StateFlow<Double> = _risk

    // Individual sensor risk scores
    private val _audioRisk = MutableStateFlow(0.0)
    private val _motionRisk = MutableStateFlow(0.0)
    private val _vitalsRisk = MutableStateFlow(0.0)
    private val _dwellRisk = MutableStateFlow(0.0)

    // Current sensor data
    private val _currentHeartRate = MutableStateFlow(0f)
    private val _currentTemperature = MutableStateFlow(0f)
    private val _currentLocation = MutableStateFlow<Pair<Double, Double>?>(null)

    val currentHeartRate: StateFlow<Float> = _currentHeartRate
    val currentTemperature: StateFlow<Float> = _currentTemperature
    val currentLocation: StateFlow<Pair<Double, Double>?> = _currentLocation

    private var lastTriggeredAtMs: Long = 0

    init {
        // Start collecting the combined flow
        CoroutineScope(Dispatchers.Default).launch {
            combine(_audioRisk, _motionRisk, _vitalsRisk, _dwellRisk) { audio, motion, vitals, dwell ->
                val riskScore = audio.coerceIn(0.0, 1.0) * Config.fusionWeightAudio +
                        motion.coerceIn(0.0, 1.0) * Config.fusionWeightMotion +
                        vitals.coerceIn(0.0, 1.0) * Config.fusionWeightVitals +
                        dwell.coerceIn(0.0, 1.0) * Config.fusionWeightDwell
                
                _risk.value = riskScore.coerceIn(0.0, 1.0)
                updateState(riskScore)
            }.collect { }
        }
    }

    fun updateAudioRisk(risk: Double) {
        _audioRisk.value = risk.coerceIn(0.0, 1.0)
    }

    fun updateMotionRisk(risk: Double) {
        _motionRisk.value = risk.coerceIn(0.0, 1.0)
    }

    fun updateVitalsRisk(heartRate: Float, temperature: Float) {
        _currentHeartRate.value = heartRate
        _currentTemperature.value = temperature
        
        // Calculate vitals risk based on abnormal values
        val hrRisk = when {
            heartRate > 120 -> (heartRate - 120) / 80.0 // High heart rate
            heartRate < 50 -> (50 - heartRate) / 30.0 // Low heart rate
            else -> 0.0
        }.coerceIn(0.0, 1.0)
        
        val tempRisk = when {
            temperature > 38.0 -> (temperature - 38.0) / 5.0 // High temperature
            temperature < 35.0 -> (35.0 - temperature) / 5.0 // Low temperature
            else -> 0.0
        }.coerceIn(0.0, 1.0)
        
        _vitalsRisk.value = (hrRisk + tempRisk) / 2.0
    }

    fun updateDwellRisk(risk: Double, location: Pair<Double, Double>?) {
        _dwellRisk.value = risk.coerceIn(0.0, 1.0)
        _currentLocation.value = location
    }

    private fun updateState(riskScore: Double) {
        val nowMs = System.currentTimeMillis()
        val cooldownOver = (nowMs - lastTriggeredAtMs) >= Config.fusionCooldownSeconds * 1000

        when (_state.value) {
            State.IDLE -> {
                if (riskScore >= Config.fusionArmThreshold) _state.value = State.ARMED
            }
            State.ARMED -> {
                if (riskScore >= Config.fusionTriggerThreshold && cooldownOver) {
                    _state.value = State.TRIGGERED
                    lastTriggeredAtMs = nowMs
                } else if (riskScore < Config.fusionArmThreshold * 0.8) {
                    _state.value = State.IDLE
                }
            }
            State.TRIGGERED -> {
                if (cooldownOver && riskScore < Config.fusionArmThreshold * 0.6) {
                    _state.value = State.IDLE
                }
            }
        }
    }

    fun getDetailedRisk(): Map<String, Double> {
        return mapOf(
            "audio" to _audioRisk.value,
            "motion" to _motionRisk.value,
            "vitals" to _vitalsRisk.value,
            "dwell" to _dwellRisk.value,
            "total" to _risk.value
        )
    }
}
