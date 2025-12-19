package ai.vigilant.app.sensing

import ai.vigilant.app.data.db.Incident
import ai.vigilant.app.data.db.IncidentDao
import ai.vigilant.app.util.Config
import ai.vigilant.app.util.LocationUtil
import ai.vigilant.app.util.SmsUtil
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val incidentDao: IncidentDao,
    private val settingsRepository: ai.vigilant.app.data.repo.SettingsRepository,
    private val smsUtil: SmsUtil
) {
    private var player: MediaPlayer? = null
    private var isCountdownActive = false
    private var cancellationIntent: (() -> Unit)? = null
    
    // Use atomic flag for alert state
    @Volatile
    private var currentAlertJob: Job? = null

    suspend fun trigger(lat: Double?, lng: Double?, risk: Double, labelsJson: String?) {
        // Prevent multiple simultaneous alerts - check if alert job is already running
        if (currentAlertJob?.isActive == true) {
            android.util.Log.d(Config.TAG_SERVICE, "Alert already in progress, ignoring duplicate (Job active)")
            return
        }
        
        // Start new alert job
        currentAlertJob = CoroutineScope(Dispatchers.Default).launch {
            executeAlert(lat, lng, risk, labelsJson)
        }
    }
    
    private suspend fun executeAlert(lat: Double?, lng: Double?, risk: Double, labelsJson: String?) {
        
        android.util.Log.e(Config.TAG_SERVICE, "🚨🚨🚨 ALERT TRIGGERED IN ALERTMANAGER! Risk: $risk 🚨🚨🚨")
        
        // 1. FIRST: Log incident to database immediately
        android.util.Log.w(Config.TAG_SERVICE, "Step 1: Logging incident to database...")
        try {
            incidentDao.insert(
                Incident(
                    timestampMs = System.currentTimeMillis(),
                    latitude = lat,
                    longitude = lng,
                    riskScore = risk,
                    labelsJson = labelsJson,
                    notes = null
                )
            )
            android.util.Log.w(Config.TAG_SERVICE, "✅ Incident logged to database")
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "❌ Failed to log incident", e)
        }
        
        // 2. Show countdown notification
        android.util.Log.w(Config.TAG_SERVICE, "Step 2: Showing countdown notification...")
        try {
            showCountdownNotification()
            android.util.Log.w(Config.TAG_SERVICE, "✅ Countdown notification shown")
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "❌ Failed to show countdown", e)
        }
        
        // 3. Wait for countdown period (10 seconds) before proceeding
        android.util.Log.w(Config.TAG_SERVICE, "Step 3: Starting ${Config.alertCountdownSeconds}s countdown...")
        isCountdownActive = true
        try {
            delay(Config.alertCountdownSeconds * 1000L)
            android.util.Log.w(Config.TAG_SERVICE, "✅ Countdown completed!")
        } catch (e: Exception) {
            // Countdown was cancelled
            android.util.Log.d(Config.TAG_SERVICE, "Alert countdown cancelled")
            return
        }
        
        if (!isCountdownActive) {
            android.util.Log.w(Config.TAG_SERVICE, "Countdown was cancelled by user")
            dismissCountdownNotification()
            return
        }
        
        // 4. Countdown completed - send SMS automatically
        android.util.Log.w(Config.TAG_SERVICE, "Step 4: === SENDING SMS TO EMERGENCY CONTACTS ===")
        try {
            sendSmsAutomatically(lat, lng)
            android.util.Log.w(Config.TAG_SERVICE, "✅ === SMS SEND COMPLETE ===")
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "❌ Failed to send SMS", e)
        }
        
        // 5. THEN: Play siren AFTER SMS is sent
        android.util.Log.w(Config.TAG_SERVICE, "Step 5: Waiting 1 second before siren...")
        delay(1000L) // Wait 1 second
        
        // 6. NOW play siren
        android.util.Log.w(Config.TAG_SERVICE, "Step 6: Playing police siren...")
        try {
            playSiren()
            android.util.Log.w(Config.TAG_SERVICE, "✅ Police siren started!")
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "❌ Failed to play siren", e)
        }
        
        android.util.Log.w(Config.TAG_SERVICE, "🚨 Emergency alert activated! SMS sent, siren playing")
        
        // Reset alert job after siren completes
        delay(32000L) // Wait for siren to auto-stop (30s) + buffer
        currentAlertJob = null
        android.util.Log.d(Config.TAG_SERVICE, "Alert job completed, ready for next alert")
    }
    
    private fun showCountdownNotification() {
        try {
            val notificationManager = ContextCompat.getSystemService(
                context,
                NotificationManager::class.java
            ) as NotificationManager
            
            val notification = NotificationCompat.Builder(context, Config.notificationChannelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("⚠️ ALERT TRIGGERED!")
                .setContentText("Emergency response starting in ${Config.alertCountdownSeconds}s... Tap to cancel")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVibrate(longArrayOf(0, 500, 200, 500))
                .setOngoing(true)
                .setAutoCancel(false)
                .build()
            
            notificationManager.notify(1001, notification)
            android.util.Log.w(Config.TAG_SERVICE, "Countdown notification posted (ID: 1001)")
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "Failed to show notification", e)
        }
    }
    
    private fun dismissCountdownNotification() {
        val notificationManager = ContextCompat.getSystemService(
            context,
            NotificationManager::class.java
        ) as NotificationManager
        notificationManager.cancel(1001)
    }
    
    fun cancelAlert() {
        isCountdownActive = false
        currentAlertJob?.cancel()
        currentAlertJob = null
        dismissCountdownNotification()
        stopSiren()
        android.util.Log.d(Config.TAG_SERVICE, "Alert cancelled by user")
    }

    private fun playSiren() {
        try {
            stopSiren()
            
            // Generate police-style siren using ToneGenerator
            android.util.Log.d(Config.TAG_SERVICE, "Playing police-style siren")
            
            // Play alternating high-low tones for police siren effect
            CoroutineScope(Dispatchers.Default).launch {
                val toneGen = ToneGenerator(android.media.AudioManager.STREAM_ALARM, 100)
                var toneCount = 0
                
                // Play for 30 seconds (60 tones at 0.5s each)
                while (toneCount < 60) {
                    if (toneCount % 2 == 0) {
                        // High tone (A5)
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                    } else {
                        // Low tone (D4)
                        toneGen.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 500)
                    }
                    toneCount++
                    delay(500)
                }
                
                toneGen.release()
                android.util.Log.d(Config.TAG_SERVICE, "Police siren completed")
            }
            
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "Failed to play siren", e)
        }
    }

    fun stopSiren() {
        try {
            player?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Throwable) {
            android.util.Log.e(Config.TAG_SERVICE, "Error stopping siren", e)
        }
        player = null
    }

    private suspend fun sendSmsAutomatically(lat: Double?, lng: Double?) {
        android.util.Log.w(Config.TAG_SERVICE, "sendSmsAutomatically called with lat=$lat, lng=$lng")
        
        // Get trusted contacts from settings
        val trustedContacts = getTrustedContacts()
        if (trustedContacts.isEmpty()) {
            android.util.Log.e(Config.TAG_SERVICE, "🚫 ERROR: No emergency contacts configured!")
            return
        }

        // Build SMS message
        val smsBody = buildString {
            append("🚨 SOS! I need help!")
            if (lat != null && lng != null) {
                append("\n\nLocation: ${LocationUtil.generateGoogleMapsLink(lat, lng)}")
            }
            append("\n\nThis is an automated emergency alert from VigilantAI.")
        }
        
        smsUtil.sendEmergencySms(trustedContacts, smsBody)
    }
    

    

    

    
    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        // Basic validation: should start with + and have 10-15 digits
        return phoneNumber.startsWith("+") && 
               phoneNumber.length >= 11 && 
               phoneNumber.length <= 16 &&
               phoneNumber.substring(1).all { it.isDigit() }
    }
    
    private suspend fun getTrustedContacts(): List<String> {
        return try {
            val contacts = settingsRepository.getEmergencyContactsSync()
            android.util.Log.w(Config.TAG_SERVICE, "Loaded ${contacts.size} emergency contacts: $contacts")
            contacts
        } catch (e: Exception) {
            android.util.Log.e(Config.TAG_SERVICE, "Failed to load emergency contacts", e)
            emptyList()
        }
    }
}
