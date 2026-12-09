package com.fretflow.guitar.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates crisp, warm acoustic drum kit & woodblock count-in one-shots (44.1 kHz)
 * for sample-accurate backing tracks at any BPM without pitch distortion.
 */
object AcousticDrumSynth {

    private const val SR = AcousticGuitarSynth.SAMPLE_RATE

    val kick: FloatArray by lazy { renderKick() }
    val snare: FloatArray by lazy { renderSnare() }
    val closedHat: FloatArray by lazy { renderClosedHiHat() }
    val shaker: FloatArray by lazy { renderShaker() }
    val rimClickAccent: FloatArray by lazy { renderWoodblock(freqHz = 1180.0, gain = 0.65) }
    val rimClickSoft: FloatArray by lazy { renderWoodblock(freqHz = 860.0, gain = 0.45) }
    val palmChuck: FloatArray by lazy { renderPalmChuck() }

    fun warmUp() {
        // Trigger lazy initialization on background thread
        kick; snare; closedHat; shaker; rimClickAccent; rimClickSoft; palmChuck
    }

    private fun renderKick(): FloatArray {
        val len = (SR * 0.28).toInt()
        val out = FloatArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            // Natural acoustic bass drum pitch drop (148 Hz -> 50 Hz)
            val freq = 50.0 + 98.0 * exp(-t * 36.0)
            phase += 2.0 * PI * freq / SR
            val body = sin(phase) * exp(-t * 12.5)
            // Soft felt beater click
            val click = sin(2.0 * PI * 2100.0 * t) * exp(-t * 220.0) * 0.22
            val attack = (i / (SR * 0.002)).coerceAtMost(1.0)
            out[i] = ((body + click) * attack * 0.68).toFloat()
        }
        return out
    }

    private fun renderSnare(): FloatArray {
        val len = (SR * 0.22).toInt()
        val out = FloatArray(len)
        val rng = Random(1337)
        val hp = BiquadFilter.highPass(SR.toDouble(), 1100.0, 0.75)
        val lp = BiquadFilter.lowPass(SR.toDouble(), 6200.0, 0.8)
        var shellPhase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            // Warm wooden shell tone
            val shellFreq = 185.0 + 45.0 * exp(-t * 45.0)
            shellPhase += 2.0 * PI * shellFreq / SR
            val shell = sin(shellPhase) * exp(-t * 20.0) * 0.45
            // Crisp snare wire rattle
            val wireNoise = lp.process(hp.process(rng.nextDouble(-1.0, 1.0))) * exp(-t * 19.0) * 0.65
            val attack = (i / (SR * 0.0015)).coerceAtMost(1.0)
            out[i] = ((shell + wireNoise) * attack * 0.56).toFloat()
        }
        return out
    }

    private fun renderClosedHiHat(): FloatArray {
        val len = (SR * 0.065).toInt()
        val out = FloatArray(len)
        val rng = Random(9001)
        val hp = BiquadFilter.highPass(SR.toDouble(), 6400.0, 0.8)
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            val noise = hp.process(rng.nextDouble(-1.0, 1.0))
            // Subtle metallic shimmer harmonics
            val metal = (sin(2.0 * PI * 7350.0 * t) + sin(2.0 * PI * 9820.0 * t)) * 0.14
            val env = exp(-t * 62.0) * (i / (SR * 0.001)).coerceAtMost(1.0)
            out[i] = ((noise * 0.85 + metal) * env * 0.24).toFloat()
        }
        return out
    }

    private fun renderShaker(): FloatArray {
        val len = (SR * 0.075).toInt()
        val out = FloatArray(len)
        val rng = Random(5150)
        val hp = BiquadFilter.highPass(SR.toDouble(), 4200.0, 0.7)
        val lp = BiquadFilter.lowPass(SR.toDouble(), 9500.0, 0.7)
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            val env = sin(PI * (i.toDouble() / len)).pow(1.4)
            val grain = lp.process(hp.process(rng.nextDouble(-1.0, 1.0)))
            out[i] = (grain * env * 0.16).toFloat()
        }
        return out
    }

    private fun renderWoodblock(freqHz: Double, gain: Double): FloatArray {
        val len = (SR * 0.075).toInt()
        val out = FloatArray(len)
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            val tone = sin(2.0 * PI * freqHz * t) + 0.35 * sin(2.0 * PI * (freqHz * 1.48) * t)
            val env = exp(-t * 58.0) * (i / (SR * 0.0012)).coerceAtMost(1.0)
            out[i] = (tone * env * gain * 0.45).toFloat()
        }
        return out
    }

    /**
     * Crisp acoustic palm-muted string "chuck" (×) for rhythmic backbeat muting.
     */
    private fun renderPalmChuck(): FloatArray {
        val len = (SR * 0.075).toInt()
        val out = FloatArray(len)
        val rng = Random(4242)
        val hp = BiquadFilter.highPass(SR.toDouble(), 900.0, 0.8)
        val lp = BiquadFilter.lowPass(SR.toDouble(), 3400.0, 0.85)
        for (i in 0 until len) {
            val t = i.toDouble() / SR
            val scratch = lp.process(hp.process(rng.nextDouble(-1.0, 1.0))) * 0.72
            val woodThump = sin(2.0 * PI * 240.0 * t) * exp(-t * 65.0) * 0.30
            val env = exp(-t * 52.0) * (i / (SR * 0.002)).coerceAtMost(1.0)
            out[i] = ((scratch + woodThump) * env * 0.55).toFloat()
        }
        return out
    }
}
