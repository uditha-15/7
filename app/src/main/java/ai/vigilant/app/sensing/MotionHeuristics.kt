package ai.vigilant.app.sensing

import ai.vigilant.app.util.Config
import kotlin.math.abs
import kotlin.math.sqrt

data class MotionMetrics(
    val accelMag: Double,
    val jerk: Double,
    val gyroRms: Double,
    val risk: Double
)

class MotionHeuristics {
    // TODO: Replace with real sliding windows fed by wear data
    fun compute(
        accel: List<FloatArray>, // ax, ay, az
        gyro: List<FloatArray>   // gx, gy, gz
    ): MotionMetrics {
        val accelMagList = accel.map { v -> sqrt((v[0]*v[0] + v[1]*v[1] + v[2]*v[2]).toDouble()) }
        val accelMag = if (accelMagList.isNotEmpty()) accelMagList.average() else 0.0
        var jerkSum = 0.0
        for (i in 1 until accelMagList.size) jerkSum += abs(accelMagList[i] - accelMagList[i-1])
        val jerk = if (accelMagList.size>1) jerkSum / (accelMagList.size-1) else 0.0
        var gyroSum = 0.0
        var n = 0
        for (g in gyro) { val rms = sqrt((g[0]*g[0] + g[1]*g[1] + g[2]*g[2]).toDouble()); gyroSum += rms; n++ }
        val gyroRms = if (n>0) gyroSum / n else 0.0

        val risk = normalize(accelMag, Config.motionAccelMagThreshold) * 0.4 +
                normalize(jerk, Config.motionJerkThreshold) * 0.4 +
                normalize(gyroRms, Config.motionGyroRmsThreshold) * 0.2
        return MotionMetrics(accelMag, jerk, gyroRms, risk.coerceIn(0.0,1.0))
    }

    private fun normalize(value: Double, threshold: Double): Double {
        // Simple linear normalization around threshold
        return (value / threshold).coerceIn(0.0, 1.5).coerceAtMost(1.0)
    }
}
