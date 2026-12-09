package com.fretflow.guitar

import com.fretflow.guitar.audio.AcousticDrumSynth
import com.fretflow.guitar.audio.AcousticGuitarSynth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class AcousticSynthTest {

    @Test
    fun guitarFrequencies_matchConcertPitchAndOctaves() {
        assertEquals(82.4069, AcousticGuitarSynth.frequencyHz(6, 0), 0.01)
        assertEquals(110.0, AcousticGuitarSynth.frequencyHz(5, 0), 0.01)
        assertEquals(329.6276, AcousticGuitarSynth.frequencyHz(1, 0), 0.01)

        // 12th fret doubles frequency on every string
        for (s in 1..6) {
            val open = AcousticGuitarSynth.frequencyHz(s, 0)
            val octave = AcousticGuitarSynth.frequencyHz(s, 12)
            assertEquals(open * 2.0, octave, 0.05)
        }
    }

    @Test
    fun renderedAcousticString_isFiniteBoundedAudibleAndDecaysNaturally() {
        val samples = AcousticGuitarSynth.renderPluckedString(stringNumber = 5, fret = 3) // C3
        assertTrue(samples.size > AcousticGuitarSynth.SAMPLE_RATE * 2)

        var maxAbs = 0f
        for (s in samples) {
            assertFalse("Sample must not be NaN", s.isNaN())
            assertFalse("Sample must not be infinite", s.isInfinite())
            val a = abs(s)
            if (a > maxAbs) maxAbs = a
        }
        assertTrue("Guitar buffer must stay within [-1, 1]", maxAbs <= 1.0f)
        assertTrue("Guitar buffer must be clearly audible", maxAbs > 0.3f)

        // Attack RMS should be significantly stronger than late tail RMS (natural acoustic decay)
        val attackRms = rms(samples, start = 0, count = 8820) // first 200ms
        val tailRms = rms(samples, start = samples.size - 8820, count = 8820) // last 200ms
        assertTrue("Attack ($attackRms) should be louder than tail ($tailRms)", attackRms > tailRms * 3.0)
    }

    @Test
    fun drumOneShots_areFiniteBoundedAndAudible() {
        val kit = listOf(
            AcousticDrumSynth.kick,
            AcousticDrumSynth.snare,
            AcousticDrumSynth.closedHat,
            AcousticDrumSynth.shaker,
            AcousticDrumSynth.rimClickAccent,
            AcousticDrumSynth.rimClickSoft,
            AcousticDrumSynth.palmChuck
        )
        kit.forEach { buffer ->
            assertTrue(buffer.isNotEmpty())
            var peak = 0f
            for (v in buffer) {
                assertFalse(v.isNaN())
                assertFalse(v.isInfinite())
                val a = abs(v)
                if (a > peak) peak = a
            }
            assertTrue(peak in 0.05f..1.0f)
        }
    }

    private fun rms(data: FloatArray, start: Int, count: Int): Double {
        var sumSq = 0.0
        for (i in start until (start + count)) {
            val v = data[i].toDouble()
            sumSq += v * v
        }
        return sqrt(sumSq / count)
    }
}
