package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.DipsyIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DipsyIdleTest {
    @Test fun aliveBeforeTwentySeconds() { assertFalse(DipsyIdle.shouldBeStill(1_000, 1_000 + 19_999)) }
    @Test fun stillAtTwentySeconds() { assertTrue(DipsyIdle.shouldBeStill(1_000, 1_000 + 20_000)) }
    @Test fun aTouchRestartsTheTimer() {
        var wake = 0L
        assertTrue(DipsyIdle.shouldBeStill(wake, 25_000))
        wake = 25_000   // touch
        assertFalse(DipsyIdle.shouldBeStill(wake, 30_000))
        assertTrue(DipsyIdle.shouldBeStill(wake, 45_000))
    }
    @Test fun pokesAreThrottledToOneASecond() {
        assertFalse(DipsyIdle.shouldPoke(5_000, 5_500))
        assertTrue(DipsyIdle.shouldPoke(5_000, 6_000))
    }
    @Test fun timeoutIsTwentySeconds() { assertEquals(20_000L, DipsyIdle.STILL_AFTER_MS) }
}
