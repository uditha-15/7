package ai.vigilant.app.ml

import android.util.Log
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HateSpeechDetector @Inject constructor() {
    
    // Dangerous words/phrases that indicate threat
    private val threatWords = setOf(
        // Physical threats
        "kill", "murder", "attack", "hurt", "hit", "beat", "stab", "shoot",
        "threat", "violence", "weapon", "gun", "knife", "danger",
        
        // Abuse/aggression
        "die", "dead", "killing", "revenge", "destroy", "eliminate",
        "smash", "crush", "punish", "torture", "abuse",
        
        // Fear indicators
        "afraid", "scared", "help", "stop", "don't", "no", "please stop",
        "let me go", "leave me alone", "back off", "stay away",
        
        // Desperate calls
        "police", "call 911", "emergency", "sos", "rescue", "save me"
    )
    
    // Hate speech indicators
    private val hateWords = setOf(
        "hate", "disgusting", "pathetic", "worthless", "trash",
        "stupid", "idiot", "moron", "slut", "whore"
    )
    
    // Offensive threats
    private val offensiveThreats = setOf(
        "fuck you", "damn you", "curse you", "wish you dead"
    )
    
    data class DetectionResult(
        val isThreat: Boolean,
        val threatLevel: Float, // 0.0 to 1.0
        val detectedWords: List<String>,
        val category: ThreatCategory
    )
    
    enum class ThreatCategory {
        PHYSICAL_THREAT,
        HATE_SPEECH,
        VERBAL_ABUSE,
        FEAR_INDICATOR,
        NONE
    }
    
    /**
     * Detect hate speech and threats from text
     * In a real implementation, this would use NLP/ML model
     */
    fun detectThreat(text: String): DetectionResult {
        val lowerText = text.lowercase(Locale.getDefault())
        val words = lowerText.split(Regex("\\s+"))
        
        val detectedThreats = mutableListOf<String>()
        var maxThreatLevel = 0f
        var category = ThreatCategory.NONE
        
        // Check for physical threats
        threatWords.forEach { threat ->
            if (lowerText.contains(threat)) {
                detectedThreats.add(threat)
                maxThreatLevel = maxOf(maxThreatLevel, 0.9f)
                category = ThreatCategory.PHYSICAL_THREAT
            }
        }
        
        // Check for offensive threats
        offensiveThreats.forEach { threat ->
            if (lowerText.contains(threat)) {
                detectedThreats.add(threat)
                maxThreatLevel = maxOf(maxThreatLevel, 0.7f)
                category = ThreatCategory.VERBAL_ABUSE
            }
        }
        
        // Check for hate speech
        hateWords.forEach { hate ->
            if (lowerText.contains(hate)) {
                detectedThreats.add(hate)
                maxThreatLevel = maxOf(maxThreatLevel, 0.6f)
                if (category == ThreatCategory.NONE) {
                    category = ThreatCategory.HATE_SPEECH
                }
            }
        }
        
        // Check for fear indicators (help me, stop, etc.)
        val fearIndicators = listOf("help", "stop", "police", "emergency", "sos")
        fearIndicators.forEach { fear ->
            if (lowerText.contains(fear)) {
                detectedThreats.add(fear)
                maxThreatLevel = maxOf(maxThreatLevel, 0.85f)
                category = ThreatCategory.FEAR_INDICATOR
            }
        }
        
        val isThreat = maxThreatLevel > 0.5f
        
        Log.d("HateSpeechDetector", "Text: '$text' -> Threat: $isThreat, Level: $maxThreatLevel, Words: $detectedThreats")
        
        return DetectionResult(
            isThreat = isThreat,
            threatLevel = maxThreatLevel,
            detectedWords = detectedThreats,
            category = category
        )
    }
    
    /**
     * Note: For full speech recognition, you would integrate:
     * - Google Speech-to-Text API
     * - Offline ASR model (Vosk, etc.)
     * - Custom trained model
     * 
     * Current implementation uses keyword matching for immediate functionality
     */
}

