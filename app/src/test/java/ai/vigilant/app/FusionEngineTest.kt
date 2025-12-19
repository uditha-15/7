package ai.vigilant.app

import ai.vigilant.app.sensing.FusionEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class FusionEngineTest {
    @Test fun testStates() {
        val f = FusionEngine()
        assertEquals(FusionEngine.State.IDLE, f.update(0.0,0.0,0.0,0.0, 0))
        // arm
        val s1 = f.update(0.6,0.0,0.0,0.0, 1000)
        // may go ARMED
        // trigger
        val s2 = f.update(0.9,0.0,0.0,0.0, 2000)
        // states are implementation-defined; ensure not IDLE after trigger path
        assertEquals(true, s2 != FusionEngine.State.IDLE)
    }
}