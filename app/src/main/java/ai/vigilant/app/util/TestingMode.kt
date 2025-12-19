package ai.vigilant.app.util

import ai.vigilant.app.sensing.FusionEngine
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestingMode @Inject constructor(
    private val fusionEngine: FusionEngine
) {
    
    private var testingJob: Job? = null
    
    fun simulateDistressEvent() {
        testingJob?.cancel()
        testingJob = CoroutineScope(Dispatchers.Default).launch {
            // Simulate high audio risk
            fusionEngine.updateAudioRisk(0.9)
            
            delay(2000)
            
            // Simulate high motion risk
            fusionEngine.updateMotionRisk(0.8)
            
            delay(2000)
            
            // Simulate abnormal vitals
            fusionEngine.updateVitalsRisk(150f, 39.5f)
            
            delay(2000)
            
            // Simulate dwell risk
            fusionEngine.updateDwellRisk(0.7, Pair(37.7749, -122.4194))
            
            delay(5000)
            
            // Reset all risks
            resetSimulation()
        }
    }
    
    fun simulateMotionEvent() {
        testingJob?.cancel()
        testingJob = CoroutineScope(Dispatchers.Default).launch {
            // Simulate violent motion
            fusionEngine.updateMotionRisk(0.95)
            
            delay(3000)
            
            // Simulate high heart rate
            fusionEngine.updateVitalsRisk(180f, 37.0f)
            
            delay(5000)
            
            resetSimulation()
        }
    }
    
    fun simulateVitalsEvent() {
        testingJob?.cancel()
        testingJob = CoroutineScope(Dispatchers.Default).launch {
            // Simulate dangerous vitals
            fusionEngine.updateVitalsRisk(45f, 34.0f) // Low heart rate and temperature
            
            delay(3000)
            
            resetSimulation()
        }
    }
    
    fun simulateDwellEvent() {
        testingJob?.cancel()
        testingJob = CoroutineScope(Dispatchers.Default).launch {
            // Simulate long dwell in unsafe location
            fusionEngine.updateDwellRisk(1.0, Pair(37.7749, -122.4194))
            
            delay(5000)
            
            resetSimulation()
        }
    }
    
    private fun resetSimulation() {
        fusionEngine.updateAudioRisk(0.0)
        fusionEngine.updateMotionRisk(0.0)
        fusionEngine.updateVitalsRisk(75f, 36.5f)
        fusionEngine.updateDwellRisk(0.0, null)
    }
    
    fun stopSimulation() {
        testingJob?.cancel()
        resetSimulation()
    }
}
