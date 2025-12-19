package ai.vigilant.app.util

object Config {
    // Audio VAD settings
    const val vadRmsThreshold: Double = 0.02
    const val vadZcrThreshold: Double = 0.1
    const val vadHangoverFrames: Int = 3

    // Motion detection thresholds
    const val motionAccelMagThreshold: Double = 15.0
    const val motionJerkThreshold: Double = 20.0
    const val motionGyroRmsThreshold: Double = 3.0

    // GPS Dwell settings
    const val dwellRadiusMeters: Float = 20f
    const val dwellMinutesDefault: Long = 10

    // Fusion Engine weights (as per requirements)
    const val fusionWeightAudio: Double = 0.45
    const val fusionWeightMotion: Double = 0.30
    const val fusionWeightVitals: Double = 0.15
    const val fusionWeightDwell: Double = 0.10

    // Fusion Engine thresholds (as per requirements)
    const val fusionArmThreshold: Double = 0.55
    const val fusionTriggerThreshold: Double = 0.70
    const val fusionCooldownSeconds: Long = 45

    // BLE Heart Rate settings
    const val hrBaselineDefault: Float = 75f
    const val hrBaselineWindowSize: Int = 30
    const val hrSpikeThreshold: Float = 1.5f

    // Alert settings
    const val alertCountdownSeconds: Int = 10

    // Testing mode
    const val testingModeEnabled: Boolean = false

    // Notifications
    const val notificationChannelId: String = "guardian"
    
    // Logging tags
    const val TAG_AUDIO = "VigilantAudio"
    const val TAG_MOTION = "VigilantMotion"
    const val TAG_GPS = "VigilantGPS"
    const val TAG_VITALS = "VigilantVitals"
    const val TAG_FUSION = "VigilantFusion"
    const val TAG_SERVICE = "VigilantService"
    const val TAG_BLE = "VigilantBLE"
}