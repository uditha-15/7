package ai.vigilant.app

import ai.vigilant.app.ml.VadGate
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class VadGateTest {
    @Test fun testSilence() {
        val gate = VadGate(rmsThreshold = 0.05, zcrThreshold = 0.2, hangoverFrames = 2)
        val frame = ShortArray(15360) { 0 }
        assertFalse(gate.isVoice(frame))
    }
    @Test fun testToneActive() {
        val gate = VadGate(rmsThreshold = 0.01, zcrThreshold = 0.05, hangoverFrames = 1)
        val frame = ShortArray(15360) { i -> if (i % 20 < 10) 2000 else -2000 }
        assertTrue(gate.isVoice(frame))
    }
}
