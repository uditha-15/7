package ai.vigilant.app.ml

import ai.vigilant.app.util.Config
import kotlin.math.sqrt

class VadGate(
    private val rmsThreshold: Double = Config.vadRmsThreshold,
    private val zcrThreshold: Double = Config.vadZcrThreshold,
    private val hangoverFrames: Int = Config.vadHangoverFrames
) {
    private var hang = 0

    fun isVoice(frame: ShortArray): Boolean {
        val rms = rms(frame)
        val zcr = zcr(frame)
        val active = rms >= rmsThreshold || zcr >= zcrThreshold
        if (active) { hang = hangoverFrames; return true }
        if (hang > 0) { hang -= 1; return true }
        return false
    }

    private fun rms(x: ShortArray): Double {
        var sum = 0.0
        for (v in x) { val f = v.toDouble() / Short.MAX_VALUE; sum += f*f }
        return sqrt(sum / x.size)
    }

    private fun zcr(x: ShortArray): Double {
        var c = 0
        for (i in 1 until x.size) {
            val a = x[i-1]
            val b = x[i]
            if ((a >= 0 && b < 0) || (a < 0 && b >= 0)) c++
        }
        return c.toDouble() / x.size
    }
}
