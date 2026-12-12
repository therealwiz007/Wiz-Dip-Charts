package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.DipsyExpression
import com.wizlabs.wizdipcharts.engine.FeelPolicy
import com.wizlabs.wizdipcharts.engine.Hap
import com.wizlabs.wizdipcharts.engine.Slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeelPolicyTest {
    @Test fun sameSoundNotWithin120ms() {
        var t = 0L; val p = FeelPolicy { t }
        assertTrue(p.allow("success", false)); t = 100; assertFalse(p.allow("success", false)); t = 121; assertTrue(p.allow("success", false))
    }
    @Test fun mascotSoundsAtMostOncePer600ms() {
        var t = 0L; val p = FeelPolicy { t }
        assertTrue(p.allow("mascot_happy", true)); t = 300; assertFalse(p.allow("mascot_worried", true)); t = 601; assertTrue(p.allow("mascot_worried", true))
    }
    @Test fun fiveTapsInTwoSecondsMakeDipsyDizzy() {
        var t = 0L; val p = FeelPolicy { t }
        val seen = (1..5).map { t += 300; p.tapSlot() }
        assertEquals("mascot_dizzy", seen.last())
    }
    @Test fun voicesRotateOneToThree() {
        var t = 0L; val p = FeelPolicy { t }
        val seen = (1..3).map { t += 3000; p.tapSlot() }
        assertEquals(listOf("mascot_voice_1", "mascot_voice_2", "mascot_voice_3"), seen)
    }
    @Test fun signatureNeedsRecentTouch() {
        var t = 0L; val p = FeelPolicy { t }
        // taps spread over more than 30 s never reach the signature
        val seen = (1..6).map { t += 31_000; p.tapSlot() }
        assertFalse("mascot_signature" in seen)
    }
    @Test fun pitchStaysInsideSixPercent() {
        val p = FeelPolicy { 0L }
        assertEquals(0.94f, p.rate(0.0), 1e-6f); assertEquals(1.06f, p.rate(1.0), 1e-6f)
    }
    @Test fun everySlotHasAFileAndNeutralHasNoSound() {
        assertNull(Slot.forEmotion(DipsyExpression.NEUTRAL))
        assertEquals(Hap.SUCCESS, Slot.READING_DONE.haptic)
        assertEquals(Slot.READING_DONE, Slot.byFile("reading_done"))
    }
}
