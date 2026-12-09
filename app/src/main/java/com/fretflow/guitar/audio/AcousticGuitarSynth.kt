package com.fretflow.guitar.audio

import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Physical-modeling steel-string acoustic guitar synthesizer (44.1 kHz).
 *
 * Uses Extended Karplus-Strong string synthesis with:
 * - Thiran fractional-delay allpass tuning (concert pitch accurate to <1 cent across all frets)
 * - Soundhole pick-position comb filtering + smoothed pink-noise / pluck displacement excitation
 * - Wound bronze vs. plain steel string damping curves
 * - Spruce-top Dreadnought acoustic body resonator (Helmholtz air + top-plate + woody mid formants)
 */
object AcousticGuitarSynth {

    const val SAMPLE_RATE = 44_100
    private const val NOTE_DURATION_SEC = 2.6f

    // Standard tuning open string frequencies (Hz), A4 = 440 Hz
    private val openStringHz = mapOf(
        6 to 82.4069,  // Low E2
        5 to 110.0000, // A2
        4 to 146.8324, // D3
        3 to 195.9977, // G3
        2 to 246.9417, // B3
        1 to 329.6276  // High e4
    )

    private val noteCache = ConcurrentHashMap<Long, FloatArray>()

    fun frequencyHz(stringNumber: Int, fret: Int): Double {
        val base = openStringHz[stringNumber] ?: 110.0
        return base * 2.0.pow(fret / 12.0)
    }

    /**
     * Returns a cached or newly rendered 44.1kHz mono float buffer normalized to natural guitar loudness.
     */
    fun getOrRenderNote(stringNumber: Int, fret: Int): FloatArray {
        val key = (stringNumber.toLong() shl 8) or (fret.toLong() and 0xFF)
        return noteCache.computeIfAbsent(key) {
            renderPluckedString(stringNumber, fret)
        }
    }

    /**
     * Pre-warms common open chord notes on a background thread so the very first tap has zero lag.
     */
    fun warmUpSeedChords() {
        val seedNotes = listOf(
            6 to 0, 6 to 3,
            5 to 0, 5 to 2, 5 to 3,
            4 to 0, 4 to 2,
            3 to 0, 3 to 2,
            2 to 0, 2 to 1,
            1 to 0, 1 to 3
        )
        seedNotes.forEach { (s, f) -> getOrRenderNote(s, f) }
    }

    fun renderPluckedString(stringNumber: Int, fret: Int): FloatArray {
        val freq = frequencyHz(stringNumber, fret)
        val totalSamples = (SAMPLE_RATE * NOTE_DURATION_SEC).toInt()
        val output = FloatArray(totalSamples)

        // String-dependent tonal characteristics (warm phosphor-bronze acoustic tone)
        val isWound = stringNumber >= 4
        val brightness = when (stringNumber) {
            6 -> 0.44
            5 -> 0.47
            4 -> 0.50
            3 -> 0.54
            2 -> 0.58
            else -> 0.61
        }
        val decayFactor = when (stringNumber) {
            6 -> 0.9978
            5 -> 0.9975
            4 -> 0.9971
            3 -> 0.9966
            2 -> 0.9961
            else -> 0.9956
        }

        // Loop lowpass filter: y[n] = (1 - s)*x[n] + s*x[n-1] -> group delay = s samples
        val lowpassS = (1.0 - brightness).coerceIn(0.28, 0.58)
        val exactPeriod = SAMPLE_RATE.toDouble() / freq
        var delayLen = floor(exactPeriod - lowpassS - 0.5).toInt().coerceAtLeast(16)
        var frac = (exactPeriod - lowpassS) - delayLen
        if (frac < 0.25) {
            delayLen -= 1
            frac += 1.0
        }
        // First-order Thiran allpass coefficient for exact concert pitch
        val allpassC = (1.0 - frac) / (1.0 + frac)

        // Deterministic seed per note so tone is consistent and warm
        val rng = Random(stringNumber * 1009 + fret * 97 + 42)
        val delayLine = DoubleArray(delayLen)

        // 1. Generate warm plucked excitation: heavily smoothed pink noise + soft triangular pluck
        val rawNoise = DoubleArray(delayLen)
        var pinkState = 0.0
        for (i in 0 until delayLen) {
            val white = rng.nextDouble(-1.0, 1.0)
            pinkState = 0.84 * pinkState + 0.16 * white
            // Smooth triangular displacement gives round, woody fundamental warmth
            val pos = i.toDouble() / delayLen
            val tri = if (pos < 0.28) pos / 0.28 else (1.0 - pos) / 0.72
            val shapedTri = (tri * 2.0 - 1.0) * (if (isWound) 0.55 else 0.42)
            rawNoise[i] = pinkState * 0.55 + shapedTri
        }

        // 2. Apply gentle soundhole pick-position comb filter (~20% from bridge for round tone)
        val pickPos = (0.20 + (stringNumber - 1) * 0.012).coerceIn(0.18, 0.28)
        val pickDelay = (delayLen * pickPos).toInt().coerceIn(2, delayLen - 1)
        var mean = 0.0
        for (i in 0 until delayLen) {
            val delayed = if (i >= pickDelay) rawNoise[i - pickDelay] else 0.0
            val v = rawNoise[i] - 0.72 * delayed
            delayLine[i] = v
            mean += v
        }
        mean /= delayLen

        // Remove DC and apply 2-pass smoothing so the pluck sounds warm & woody (zero harsh buzz)
        for (i in 0 until delayLen) {
            delayLine[i] -= mean
        }
        repeat(2) {
            var prevSmooth = delayLine[delayLen - 1]
            for (i in 0 until delayLen) {
                val smoothed = 0.52 * delayLine[i] + 0.48 * prevSmooth
                prevSmooth = smoothed
                delayLine[i] = smoothed
            }
        }

        // 3. Warm Dreadnought acoustic body resonator (tames harsh phone-speaker 2-4kHz mids)
        val airMode = BiquadFilter.peaking(SAMPLE_RATE.toDouble(), 110.0, q = 2.6, gainDb = 3.8)
        val topPlateMode = BiquadFilter.peaking(SAMPLE_RATE.toDouble(), 220.0, q = 2.8, gainDb = 3.2)
        val midWoodMode = BiquadFilter.peaking(SAMPLE_RATE.toDouble(), 420.0, q = 2.2, gainDb = 1.6)
        val phoneHarshCut = BiquadFilter.peaking(SAMPLE_RATE.toDouble(), 2300.0, q = 1.2, gainDb = -3.2)
        val silkLowPass = BiquadFilter.lowPass(SAMPLE_RATE.toDouble(), 3100.0, q = 0.707)

        // 4. Run waveguide string loop + acoustic body filtering
        var writePtr = 0
        var prevLpInput = 0.0
        var prevAllpassIn = 0.0
        var prevAllpassOut = 0.0
        var dcPrevIn = 0.0
        var dcPrevOut = 0.0

        val attackSamples = (SAMPLE_RATE * 0.0075).toInt().coerceAtLeast(1) // 7.5ms gentle thumb/pick roll
        val fadeStart = (totalSamples * 0.80).toInt()
        val fadeLen = (totalSamples - fadeStart).coerceAtLeast(1)
        var peak = 0.0001

        val tempOut = DoubleArray(totalSamples)
        for (n in 0 until totalSamples) {
            val current = delayLine[writePtr]

            // Frequency-dependent string damping (weighted 1-zero lowpass)
            val lpOut = ((1.0 - lowpassS) * current + lowpassS * prevLpInput) * decayFactor
            prevLpInput = current

            // Thiran 1st-order allpass fractional delay
            val apOut = allpassC * lpOut + prevAllpassIn - allpassC * prevAllpassOut
            prevAllpassIn = lpOut
            prevAllpassOut = apOut

            delayLine[writePtr] = apOut
            writePtr = (writePtr + 1) % delayLen

            // Pass string bridge vibration through acoustic guitar wooden body
            var sample = current
            sample = airMode.process(sample)
            sample = topPlateMode.process(sample)
            sample = midWoodMode.process(sample)
            sample = phoneHarshCut.process(sample)
            sample = silkLowPass.process(sample)

            // DC blocker
            val dcOut = sample - dcPrevIn + 0.995 * dcPrevOut
            dcPrevIn = sample
            dcPrevOut = dcOut

            // Gentle cosine-like attack + smooth natural release envelope
            var env = 1.0
            if (n < attackSamples) {
                val t = n.toDouble() / attackSamples
                env *= t * t * (3.0 - 2.0 * t) // smoothstep: silky zero-click onset
            }
            if (n > fadeStart) {
                val t = (n - fadeStart).toDouble() / fadeLen
                env *= (1.0 - t) * (1.0 - t)
            }

            val finalSample = dcOut * env
            tempOut[n] = finalSample
            val a = abs(finalSample)
            if (a > peak) peak = a
        }

        // Normalize gently with warm bass-to-treble balance (plenty of polyphonic headroom)
        val targetGain = when (stringNumber) {
            6 -> 0.48
            5 -> 0.46
            4 -> 0.44
            3 -> 0.41
            2 -> 0.39
            else -> 0.37
        }
        val scale = targetGain / peak
        for (n in 0 until totalSamples) {
            output[n] = (tempOut[n] * scale).toFloat()
        }
        return output
    }
}

/**
 * Standard Audio EQ Cookbook 2nd-order biquad filter for acoustic guitar body resonance.
 */
internal class BiquadFilter(
    private val b0: Double,
    private val b1: Double,
    private val b2: Double,
    private val a1: Double,
    private val a2: Double
) {
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun process(x: Double): Double {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y
    }

    companion object {
        fun peaking(sampleRate: Double, freqHz: Double, q: Double, gainDb: Double): BiquadFilter {
            val a = 10.0.pow(gainDb / 40.0)
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)

            val b0 = 1.0 + alpha * a
            val b1 = -2.0 * cosW0
            val b2 = 1.0 - alpha * a
            val a0 = 1.0 + alpha / a
            val a1 = -2.0 * cosW0
            val a2 = 1.0 - alpha / a

            return BiquadFilter(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
        }

        fun lowPass(sampleRate: Double, freqHz: Double, q: Double): BiquadFilter {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)

            val b0 = (1.0 - cosW0) / 2.0
            val b1 = 1.0 - cosW0
            val b2 = (1.0 - cosW0) / 2.0
            val a0 = 1.0 + alpha
            val a1 = -2.0 * cosW0
            val a2 = 1.0 - alpha

            return BiquadFilter(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
        }

        fun highPass(sampleRate: Double, freqHz: Double, q: Double): BiquadFilter {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)

            val b0 = (1.0 + cosW0) / 2.0
            val b1 = -(1.0 + cosW0)
            val b2 = (1.0 + cosW0) / 2.0
            val a0 = 1.0 + alpha
            val a1 = -2.0 * cosW0
            val a2 = 1.0 - alpha

            return BiquadFilter(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
        }
    }
}
