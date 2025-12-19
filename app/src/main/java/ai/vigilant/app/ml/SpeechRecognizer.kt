package ai.vigilant.app.ml

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechRecognizer @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "SpeechRecognizer"
    }
    
    private var speechRecognizer: android.speech.SpeechRecognizer? = null
    private var isInitialized = false
    
    /**
     * Initialize Android built-in speech recognizer
     * Falls back gracefully if not available
     */
    fun initialize() {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                isInitialized = true
                Log.d(TAG, "Android SpeechRecognizer initialized successfully")
            } else {
                Log.w(TAG, "Speech recognition not available on this device")
                isInitialized = false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to initialize SpeechRecognizer", e)
            isInitialized = false
        }
    }
    
    private var onResultsCallback: ((List<String>) -> Unit)? = null
    
    /**
     * Start continuous speech recognition
     * Android SpeechRecognizer manages its own microphone
     * Results are delivered via callback
     */
    fun startListening(onResults: (List<String>) -> Unit) {
        if (!isInitialized || speechRecognizer == null) {
            Log.w(TAG, "Speech recognition not available")
            return
        }
        
        onResultsCallback = onResults
        
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.d(TAG, "Ready for speech")
            }
            
            override fun onBeginningOfSpeech() {
                Log.d(TAG, "Beginning of speech")
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Audio level changed
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                // Audio buffer received
            }
            
            override fun onEndOfSpeech() {
                Log.d(TAG, "End of speech")
            }
            
            override fun onError(error: Int) {
                when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> Log.d(TAG, "Audio error")
                    SpeechRecognizer.ERROR_CLIENT -> Log.d(TAG, "Client error")
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> Log.d(TAG, "Insufficient permissions")
                    SpeechRecognizer.ERROR_NETWORK -> Log.d(TAG, "Network error")
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> Log.d(TAG, "Network timeout")
                    SpeechRecognizer.ERROR_NO_MATCH -> Log.d(TAG, "No match")
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> Log.d(TAG, "Recognizer busy")
                    SpeechRecognizer.ERROR_SERVER -> Log.d(TAG, "Server error")
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> Log.d(TAG, "Speech timeout")
                    else -> Log.d(TAG, "Unknown error: $error")
                }
                
                // Restart listening on error
                speechRecognizer?.startListening(createRecognitionIntent())
            }
            
            override fun onResults(results: Bundle) {
                val matches = results.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                ) ?: emptyList()
                
                if (matches.isNotEmpty()) {
                    Log.d(TAG, "Recognized: ${matches.joinToString(", ")}")
                    onResultsCallback?.invoke(matches)
                }
                
                // Restart listening for continuous recognition
                speechRecognizer?.startListening(createRecognitionIntent())
            }
            
            override fun onPartialResults(partialResults: Bundle) {
                val matches = partialResults.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                ) ?: emptyList()
                
                if (matches.isNotEmpty()) {
                    Log.d(TAG, "Partial: ${matches.joinToString(", ")}")
                }
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                // Event received
            }
        }
        
        try {
            speechRecognizer?.setRecognitionListener(listener)
            speechRecognizer?.startListening(createRecognitionIntent())
            Log.d(TAG, "Started continuous speech recognition")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting recognition", e)
        }
    }
    
    private fun createRecognitionIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }
    
    fun stopListening() {
        speechRecognizer?.stopListening()
        onResultsCallback = null
        Log.d(TAG, "Stopped speech recognition")
    }
    
    /**
     * Recognize speech from audio buffer (legacy method)
     * Returns empty list - Android SpeechRecognizer manages its own audio
     */
    suspend fun recognizeSpeech(audio: ShortArray): List<String> {
        // Android SpeechRecognizer doesn't accept raw audio frames
        // Use startListening() for continuous recognition instead
        return emptyList()
    }
    
    /**
     * Check if speech recognition is available
     */
    fun isAvailable(): Boolean = isInitialized
    
    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        isInitialized = false
        Log.d(TAG, "SpeechRecognizer destroyed")
    }
}

