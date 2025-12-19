package ai.vigilant.app.ml

import android.content.res.AssetManager
import org.tensorflow.lite.Interpreter
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.io.FileInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class YamnetClassifier @Inject constructor(
    private val assetManager: AssetManager
) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    
    // YamNet expects 15600 samples (0.975s at 16kHz)
    private val expectedSamples = 15600
    private val sampleRate = 16000
    
    // Distress sound class indices (these are common in audio classification)
    private val distressClasses = setOf(
        "Scream", "Crying", "Shouting", "Yell", "Wail", "Sob", "Shriek",
        "Alarm", "Siren", "Emergency", "Distress", "Panic", "Fear"
    )

    fun load() {
        try {
            interpreter = Interpreter(loadModelFile("ml/yamnet.tflite"))
            labels = loadLabels()
        } catch (e: Exception) {
            interpreter = null
            labels = emptyList()
        }
    }

    data class Result(
        val top5: List<Pair<String, Float>>,
        val distressScore: Float,
        val isDistress: Boolean
    )

    fun classify(frame: ShortArray): Result {
        val interpreter = interpreter ?: return Result(emptyList(), 0f, false)
        
        try {
            // Resample or pad to expected length
            val processedFrame = preprocessAudio(frame)
            
            // Convert to float32 input for TensorFlow Lite
            val inputArray = FloatArray(1 * expectedSamples) { i ->
                processedFrame[i].toFloat() / Short.MAX_VALUE.toFloat()
            }
            
            // Run inference
            val outputArray = Array(1) { FloatArray(labels.size) }
            interpreter.run(inputArray, outputArray)
            
            // Process results
            val probabilities = outputArray[0]
            val results = probabilities.zip(labels).sortedByDescending { it.first }
            val top5 = results.take(5).map { it.second to it.first }
            
            // Calculate distress score
            val distressScore = calculateDistressScore(results)
            val isDistress = distressScore > 0.5f
            
            return Result(top5, distressScore, isDistress)
        } catch (e: Exception) {
            return Result(emptyList(), 0f, false)
        }
    }
    
    private fun preprocessAudio(frame: ShortArray): ShortArray {
        return when {
            frame.size == expectedSamples -> frame
            frame.size > expectedSamples -> frame.take(expectedSamples).toShortArray()
            else -> {
                // Pad with zeros
                ShortArray(expectedSamples) { i ->
                    if (i < frame.size) frame[i] else 0
                }
            }
        }
    }
    
    private fun calculateDistressScore(results: List<Pair<Float, String>>): Float {
        var distressScore = 0f
        var totalWeight = 0f
        
        results.forEach { (probability, label) ->
            val normalizedLabel = label.lowercase().replace(" ", "")
            distressClasses.forEach { distressClass ->
                val normalizedDistress = distressClass.lowercase().replace(" ", "")
                if (normalizedLabel.contains(normalizedDistress) || 
                    normalizedDistress.contains(normalizedLabel)) {
                    distressScore += probability
                    totalWeight += 1f
                }
            }
        }
        
        return if (totalWeight > 0) distressScore / totalWeight else 0f
    }

    private fun loadLabels(): List<String> {
        return try {
            assetManager.open("ml/yamnet_class_map.csv")
                .bufferedReader()
                .readLines()
                .map { it.trim() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun loadModelFile(path: String): MappedByteBuffer {
        val fd = assetManager.openFd(path)
        FileInputStream(fd.fileDescriptor).use { fis ->
            val channel = fis.channel
            return channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.length)
        }
    }
    
    fun isLoaded(): Boolean = interpreter != null && labels.isNotEmpty()
    
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}