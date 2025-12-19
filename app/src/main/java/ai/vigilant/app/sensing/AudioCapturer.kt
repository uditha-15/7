package ai.vigilant.app.sensing

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioCapturer @Inject constructor(
    private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val out = Channel<ShortArray>(Channel.BUFFERED)
    private var running = false
    private var audioRecord: AudioRecord? = null

    fun frames(): Flow<ShortArray> = out.consumeAsFlow()

    fun start() {
        if (running) return
        running = true
        
        try {
            val sampleRate = 16000
            val channelConfig = AudioFormat.CHANNEL_IN_MONO
            val audioFormat = AudioFormat.ENCODING_PCM_16BIT
            val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )
            
            audioRecord?.startRecording()
            
            scope.launch {
                val frameSamples = 15360 // 0.96s at 16kHz
                val buf = ShortArray(frameSamples)
                while (running) {
                    var readTotal = 0
                    while (readTotal < frameSamples && running) {
                        val n = audioRecord?.read(buf, readTotal, frameSamples - readTotal) ?: 0
                        if (n > 0) readTotal += n else break
                    }
                    if (!running) break
                    out.trySend(buf.copyOf())
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AudioCapturer", "Failed to start audio recording", e)
            running = false
        }
    }

    fun stop() {
        running = false
        try { 
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        } catch (e: Throwable) {
            android.util.Log.e("AudioCapturer", "Error stopping audio recording", e)
        }
    }
}