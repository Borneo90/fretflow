package com.fretflow.guitar.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Process
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.ui.components.StrumPattern
import com.fretflow.guitar.ui.components.StrumStroke
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Low-latency real-time stereo PCM audio mixer (44.1 kHz) powering:
 * 1. Polyphonic steel-string acoustic guitar strums, arpeggios, and interactive string taps.
 * 2. Sample-accurate acoustic drum grooves with 4-beat count-in, live BPM control (50-120 BPM),
 *    optional guide-guitar strums, and exact visual synchronization.
 */
class LowLatencyGuitarAudioEngine(
    private val scope: CoroutineScope
) : GuitarAudioEngine {

    private val _visualState = MutableStateFlow(AudioPlaybackVisualState())
    override val visualState: StateFlow<AudioPlaybackVisualState> = _visualState.asStateFlow()

    private val _grooveState = MutableStateFlow(GroovePlaybackState())
    override val grooveState: StateFlow<GroovePlaybackState> = _grooveState.asStateFlow()

    private val isRunning = AtomicBoolean(true)
    private val pendingVoices = ConcurrentLinkedQueue<ActiveVoice>()
    private val activeVoices = ArrayList<ActiveVoice>(32)
    private val humanRng = Random(2026)
    private var visualJob: Job? = null

    // Lock-free shared groove parameters read directly on the audio render thread
    @Volatile private var grooveActive = false
    @Volatile private var grooveLoop: List<FretboardState> = emptyList()
    @Volatile private var grooveBpm: Int = 72
    @Volatile private var grooveBeatsPerChord: Int = 4
    @Volatile private var grooveStyle: GrooveStyle = GrooveStyle.WARM_PULSE
    @Volatile private var grooveGuideGuitar: Boolean = true
    @Volatile private var grooveStrumSteps: List<StrumStroke> = StrumPattern.quarterDowns.steps
    @Volatile private var requestedChordIndex: Int = -1
    @Volatile private var grooveResetPending = false
    @Volatile private var outputMuted = false

    private val audioThread: Thread

    init {
        // Warm up acoustic guitar & drum buffers in the background so first tap is instant
        scope.launch(Dispatchers.Default) {
            AcousticGuitarSynth.warmUpSeedChords()
            AcousticDrumSynth.warmUp()
        }

        audioThread = Thread(::runAudioLoop, "FretFlow-AudioMixer").apply {
            isDaemon = true
            start()
        }
    }

    override fun playChordStrum(chord: FretboardState, arpeggiate: Boolean) {
        val activeStrings = chord.activeStringsLowToHigh()
        // Relaxed, natural rolling acoustic strum (~42ms per string, ~210ms total sweep)
        val staggerMs = if (arpeggiate) 270 else 42
        val staggerFrames = (AcousticGuitarSynth.SAMPLE_RATE * staggerMs) / 1000

        // Schedule acoustic voices in background to avoid blocking UI thread on first synthesis
        scope.launch(Dispatchers.Default) {
            activeStrings.forEachIndexed { idx, stringNum ->
                val fret = chord.fretForString(stringNum)
                val samples = AcousticGuitarSynth.getOrRenderNote(stringNum, fret)
                // Clean polyphonic gain curve (prevents 6-string bus saturation/harshness)
                val gain = if (arpeggiate) 0.70f else (0.44f - idx * 0.02f).coerceAtLeast(0.32f)
                // Subtle natural human strum acceleration curve across strings
                val humanOffsetFrames = if (arpeggiate) {
                    idx * staggerFrames
                } else {
                    (idx * staggerFrames) + (idx * idx * 65)
                }
                enqueueVoice(
                    samples = samples,
                    delayFrames = humanOffsetFrames,
                    stringTag = stringNum,
                    pan = panForString(stringNum),
                    gain = gain
                )
            }
        }

        // Synchronized fretboard string highlight animation
        visualJob?.cancel()
        visualJob = scope.launch {
            val modeLabel = if (arpeggiate) "String-by-string" else "Acoustic strum"
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = null,
                isPlayingDemo = true,
                statusMessage = "$modeLabel: ${chord.chordName} (${chord.chordSymbol})"
            )
            val visualStepMs = if (arpeggiate) 270L else 46L
            for (s in activeStrings) {
                _visualState.value = _visualState.value.copy(activeStringNumber = s)
                delay(visualStepMs)
            }
            delay(280L)
            _visualState.value = AudioPlaybackVisualState()
        }
    }

    override fun playStrumPatternDemo(chord: FretboardState, pattern: StrumPattern, bpm: Int) {
        visualJob?.cancel()
        val eighthMs = (60_000L / (bpm.coerceIn(50, 120) * 2L))
        visualJob = scope.launch {
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = null,
                isPlayingDemo = true,
                statusMessage = "Pattern: ${pattern.name} (${chord.chordSymbol})"
            )
            val steps = pattern.steps.take(8)
            steps.forEachIndexed { idx, stroke ->
                val isOffbeat = (idx % 2 == 1)
                if (isOffbeat) delay(12L) // subtle human pocket feel on "&" up-strums
                when (stroke) {
                    StrumStroke.DOWN -> {
                        val profile = humanStrumProfile(subdivision = idx, upward = false)
                        enqueueHumanizedChordAsync(chord, profile)
                    }
                    StrumStroke.UP -> {
                        val profile = humanStrumProfile(subdivision = idx, upward = true)
                        enqueueHumanizedChordAsync(chord, profile)
                    }
                    StrumStroke.MUTE -> {
                        dampAllGuitarStringsAsync()
                        pendingVoices.add(ActiveVoice(AcousticDrumSynth.palmChuck, 0, 0, -1, 0.62f, 0.62f, toneAlpha = 0.85f))
                    }
                    StrumStroke.REST -> { /* let previous chord ring naturally */ }
                }
                delay((eighthMs - if (isOffbeat) 12L else 0L).coerceAtLeast(30L))
            }
            delay(360L)
            _visualState.value = AudioPlaybackVisualState()
        }
    }

    private fun enqueueHumanizedChordAsync(chord: FretboardState, profile: StrumFeelProfile) {
        val selectedStrings = selectStringsForProfile(chord, profile)
        scope.launch(Dispatchers.Default) {
            var cumulativeDelay = profile.microTimingOffsetFrames
            selectedStrings.forEachIndexed { idx, stringNum ->
                val fret = chord.fretForString(stringNum)
                val samples = AcousticGuitarSynth.getOrRenderNote(stringNum, fret)
                val stringWeight = perStringWeight(idx, selectedStrings.size, profile)
                val velocityJitter = 1.0f + (humanRng.nextFloat() * 0.14f - 0.07f)
                val gain = (profile.baseGain * stringWeight * velocityJitter).coerceIn(0.10f, 0.56f)
                enqueueVoice(
                    samples = samples,
                    delayFrames = cumulativeDelay.coerceAtLeast(0),
                    stringTag = stringNum,
                    pan = panForString(stringNum),
                    gain = gain,
                    toneAlpha = profile.toneAlpha
                )
                val stepJitter = humanRng.nextInt(-60, 85)
                cumulativeDelay += (profile.staggerFrames + stepJitter).coerceAtLeast(180)
            }
        }
    }

    private fun dampAllGuitarStringsAsync() {
        val silence = FloatArray(1)
        for (s in 1..6) {
            pendingVoices.add(ActiveVoice(silence, 0, 0, s, 0f, 0f))
        }
    }

    override fun playTransitionDemo(
        first: FretboardState,
        second: FretboardState,
        onShowSecond: () -> Unit
    ) {
        visualJob?.cancel()
        visualJob = scope.launch {
            // Strum first chord
            val firstStrings = first.activeStringsLowToHigh()
            val staggerFrames = (AcousticGuitarSynth.SAMPLE_RATE * 40) / 1000
            scope.launch(Dispatchers.Default) {
                firstStrings.forEachIndexed { idx, s ->
                    val fret = first.fretForString(s)
                    val samples = AcousticGuitarSynth.getOrRenderNote(s, fret)
                    enqueueVoice(samples, idx * staggerFrames, s, panForString(s), (0.44f - idx * 0.02f).coerceAtLeast(0.32f))
                }
            }
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = null,
                isPlayingDemo = true,
                statusMessage = "Transition demo: ${first.chordSymbol} → ${second.chordSymbol}"
            )
            for (s in firstStrings) {
                _visualState.value = _visualState.value.copy(activeStringNumber = s)
                delay(42L)
            }
            delay(850L)

            // Flip UI to second chord and strum
            onShowSecond()
            val secondStrings = second.activeStringsLowToHigh()
            scope.launch(Dispatchers.Default) {
                secondStrings.forEachIndexed { idx, s ->
                    val fret = second.fretForString(s)
                    val samples = AcousticGuitarSynth.getOrRenderNote(s, fret)
                    enqueueVoice(samples, idx * staggerFrames, s, panForString(s), (0.44f - idx * 0.02f).coerceAtLeast(0.32f))
                }
            }
            for (s in secondStrings) {
                _visualState.value = _visualState.value.copy(activeStringNumber = s)
                delay(42L)
            }
            delay(320L)
            _visualState.value = AudioPlaybackVisualState()
        }
    }

    override fun playSingleString(stringNumber: Int, fret: Int, noteName: String) {
        scope.launch(Dispatchers.Default) {
            val samples = AcousticGuitarSynth.getOrRenderNote(stringNumber, fret)
            enqueueVoice(
                samples = samples,
                delayFrames = 0,
                stringTag = stringNumber,
                pan = panForString(stringNumber),
                gain = 0.72f
            )
        }

        visualJob?.cancel()
        visualJob = scope.launch {
            val fretLabel = if (fret == 0) "Open" else "Fret $fret"
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = stringNumber,
                isPlayingDemo = true,
                statusMessage = "String $stringNumber • $fretLabel ($noteName)"
            )
            delay(380L)
            _visualState.value = AudioPlaybackVisualState()
        }
    }

    override fun startGroove(
        chordLoop: List<FretboardState>,
        bpm: Int,
        beatsPerChord: Int,
        grooveName: String,
        playGuideGuitar: Boolean,
        strumPattern: StrumPattern
    ) {
        if (chordLoop.isEmpty()) return
        // Pre-warm all notes in this chord loop before count-in finishes
        scope.launch(Dispatchers.Default) {
            chordLoop.forEach { chord ->
                chord.activeStringsLowToHigh().forEach { s ->
                    val fret = chord.fretForString(s)
                    AcousticGuitarSynth.getOrRenderNote(s, fret)
                }
            }
            AcousticDrumSynth.warmUp()
        }

        grooveLoop = chordLoop
        grooveBpm = bpm.coerceIn(45, 140)
        grooveBeatsPerChord = beatsPerChord.coerceAtLeast(1)
        grooveGuideGuitar = playGuideGuitar
        grooveStrumSteps = strumPattern.steps
        grooveStyle = when {
            grooveName.contains("Pop", ignoreCase = true) -> GrooveStyle.POP_KIT
            grooveName.contains("Folk", ignoreCase = true) -> GrooveStyle.FOLK_GROOVE
            else -> GrooveStyle.WARM_PULSE
        }
        grooveResetPending = true
        grooveActive = true

        _grooveState.value = GroovePlaybackState(
            isPlaying = true,
            isCountingIn = true,
            countInBeat = 1,
            currentBeat = 1,
            currentSubdivision = 0,
            activeChordIndex = 0,
            completedCycles = 0,
            bpm = grooveBpm,
            playGuideGuitar = playGuideGuitar
        )
    }

    override fun updateGrooveBpm(bpm: Int) {
        val clamped = bpm.coerceIn(45, 140)
        grooveBpm = clamped
        _grooveState.value = _grooveState.value.copy(bpm = clamped)
    }

    override fun setGrooveGuideGuitar(enabled: Boolean) {
        grooveGuideGuitar = enabled
        _grooveState.value = _grooveState.value.copy(playGuideGuitar = enabled)
    }

    override fun selectGrooveChordIndex(index: Int) {
        requestedChordIndex = index
        _grooveState.value = _grooveState.value.copy(activeChordIndex = index)
    }

    override fun setOutputMuted(muted: Boolean) {
        outputMuted = muted
    }

    override fun stopGroove() {
        grooveActive = false
        _grooveState.value = _grooveState.value.copy(
            isPlaying = false,
            isCountingIn = false,
            countInBeat = 0
        )
    }

    override fun stop() {
        visualJob?.cancel()
        stopGroove()
        _visualState.value = AudioPlaybackVisualState()
    }

    override fun release() {
        stop()
        isRunning.set(false)
        audioThread.interrupt()
    }

    private fun enqueueVoice(
        samples: FloatArray,
        delayFrames: Int,
        stringTag: Int,
        pan: Float,
        gain: Float,
        toneAlpha: Float = 0.85f
    ) {
        // Equal-power-ish stereo pan (-1 = left, +1 = right)
        val clampedPan = pan.coerceIn(-0.8f, 0.8f)
        val leftGain = gain * (0.72f - clampedPan * 0.28f)
        val rightGain = gain * (0.72f + clampedPan * 0.28f)
        pendingVoices.add(
            ActiveVoice(
                samples = samples,
                position = 0,
                delayFrames = delayFrames,
                stringTag = stringTag,
                leftGain = leftGain,
                rightGain = rightGain,
                toneAlpha = toneAlpha
            )
        )
    }

    private fun enqueueHumanizedChordFromAudioThread(
        chord: FretboardState,
        profile: StrumFeelProfile
    ) {
        val selectedStrings = selectStringsForProfile(chord, profile)
        var cumulativeDelay = profile.microTimingOffsetFrames
        selectedStrings.forEachIndexed { idx, stringNum ->
            val fret = chord.fretForString(stringNum)
            val samples = AcousticGuitarSynth.getOrRenderNote(stringNum, fret)
            val stringWeight = perStringWeight(idx, selectedStrings.size, profile)
            val velocityJitter = 1.0f + (humanRng.nextFloat() * 0.16f - 0.08f)
            val gain = (profile.baseGain * stringWeight * velocityJitter).coerceIn(0.09f, 0.54f)
            addVoiceImmediate(
                ActiveVoice(
                    samples = samples,
                    position = 0,
                    delayFrames = cumulativeDelay.coerceAtLeast(0),
                    stringTag = stringNum,
                    leftGain = gain * (0.72f - panForString(stringNum) * 0.28f),
                    rightGain = gain * (0.72f + panForString(stringNum) * 0.28f),
                    toneAlpha = profile.toneAlpha
                )
            )
            val stepJitter = humanRng.nextInt(-55, 80)
            cumulativeDelay += (profile.staggerFrames + stepJitter).coerceAtLeast(170)
        }
    }

    /**
     * Shapes how a real acoustic guitarist varies emphasis, string coverage, pick speed,
     * brightness, and micro-timing pocket across every 8th-note slot of a 4/4 bar.
     */
    private fun humanStrumProfile(subdivision: Int, upward: Boolean): StrumFeelProfile {
        val sr = AcousticGuitarSynth.SAMPLE_RATE
        val humanMicroJitter = humanRng.nextInt(0, (sr * 0.005).toInt()) // 0..5ms natural touch feel
        return if (upward) {
            // Feathery upward flick: hits only top 2-3 skinny strings, sits slightly laid-back in the pocket
            val pocketSwingFrames = (sr * 0.011).toInt() + humanMicroJitter
            val isAccentUp = (subdivision == 5) // the iconic "3-&" syncopated lift in Old Faithful!
            StrumFeelProfile(
                upward = true,
                maxStrings = if (isAccentUp) 3 else 2,
                skipLowestBass = false,
                baseGain = if (isAccentUp) 0.29f else 0.21f,
                bassEmphasis = 0.70f,
                trebleEmphasis = 1.12f,
                staggerFrames = (sr * (if (isAccentUp) 13 else 10)) / 1000,
                toneAlpha = if (isAccentUp) 0.78f else 0.62f,
                microTimingOffsetFrames = pocketSwingFrames
            )
        } else {
            when (subdivision) {
                0 -> {
                    // Beat 1: Deep, warm, bass-anchored downbeat (bass notes ring warmly under the whole bar!)
                    StrumFeelProfile(
                        upward = false,
                        maxStrings = 6,
                        skipLowestBass = false,
                        baseGain = 0.42f,
                        bassEmphasis = 1.18f,
                        trebleEmphasis = 0.76f,
                        staggerFrames = (sr * 24) / 1000,
                        toneAlpha = 0.76f,
                        microTimingOffsetFrames = humanMicroJitter
                    )
                }
                2, 6 -> {
                    // Beats 2 & 4 (Backbeat Accent): Snappier wrist flick, brighter tone, skips heavy lowest bass mud
                    StrumFeelProfile(
                        upward = false,
                        maxStrings = 5,
                        skipLowestBass = true,
                        baseGain = 0.37f,
                        bassEmphasis = 0.78f,
                        trebleEmphasis = 1.18f,
                        staggerFrames = (sr * 13) / 1000,
                        toneAlpha = 0.94f,
                        microTimingOffsetFrames = humanMicroJitter
                    )
                }
                else -> {
                    // Beat 3 & soft connector downs: Warm, lighter brush in the middle of the strings
                    StrumFeelProfile(
                        upward = false,
                        maxStrings = 4,
                        skipLowestBass = false,
                        baseGain = 0.26f,
                        bassEmphasis = 0.95f,
                        trebleEmphasis = 0.78f,
                        staggerFrames = (sr * 20) / 1000,
                        toneAlpha = 0.56f,
                        microTimingOffsetFrames = humanMicroJitter + (sr * 0.004).toInt()
                    )
                }
            }
        }
    }

    private fun selectStringsForProfile(chord: FretboardState, profile: StrumFeelProfile): List<Int> {
        val active = chord.activeStringsLowToHigh() // e.g. [6, 5, 4, 3, 2, 1]
        if (active.isEmpty()) return emptyList()
        return if (profile.upward) {
            // Up-strums catch ONLY the top 2-3 skinny strings (High e -> B -> G) so bass stays ringing!
            active.reversed().take(minOf(profile.maxStrings, active.size))
        } else {
            val trimmed = if (profile.skipLowestBass && active.size >= 5) active.drop(1) else active
            trimmed.take(minOf(profile.maxStrings, trimmed.size))
        }
    }

    private fun perStringWeight(index: Int, total: Int, profile: StrumFeelProfile): Float {
        if (total <= 1) return 1.0f
        val progress = index.toFloat() / (total - 1).toFloat()
        return if (profile.upward) {
            // High e is hit first lightly, trailing softer as pick exits toward G string
            profile.trebleEmphasis * (1.0f - progress * 0.30f)
        } else {
            // Interpolate from bassEmphasis -> trebleEmphasis across the down-strum
            profile.bassEmphasis * (1.0f - progress) + profile.trebleEmphasis * progress
        }
    }

    private fun dampAllGuitarStringsImmediate() {
        for (i in activeVoices.indices) {
            val v = activeVoices[i]
            if (v.stringTag in 1..6 && v.fadeOutRemaining < 0) {
                v.fadeOutRemaining = STRING_DAMP_FRAMES
            }
        }
    }

    private fun addVoiceImmediate(newVoice: ActiveVoice) {
        // Softly damp any previous note ringing on the exact same guitar string (realistic fret mute)
        if (newVoice.stringTag in 1..6 && newVoice.delayFrames == 0) {
            for (i in activeVoices.indices) {
                val existing = activeVoices[i]
                if (existing.stringTag == newVoice.stringTag && existing.fadeOutRemaining < 0) {
                    existing.fadeOutRemaining = STRING_DAMP_FRAMES
                }
            }
        }
        if (activeVoices.size >= MAX_POLYPHONY) {
            activeVoices.removeAt(0)
        }
        activeVoices.add(newVoice)
    }

    private fun runAudioLoop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        val sampleRate = AcousticGuitarSynth.SAMPLE_RATE
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_FRAMES * 4 * 2)

        val builder = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBufBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
        }

        val track = runCatching { builder.build() }.getOrNull() ?: return
        val pcmBuffer = ShortArray(CHUNK_FRAMES * 2)

        // Sample-accurate 8th-note sequencer state
        var framesUntilNextSubdivision = 0.0
        var inCountIn = true
        var countInBeatsRemaining = 4
        var subdivisionInBar = 0 // 0..(beatsPerChord*2 - 1), even = downbeat, odd = "and"
        var chordIndex = 0
        var completedCycles = 0

        try {
            track.play()
            while (isRunning.get()) {
                // Drain newly queued UI/demo voices
                while (true) {
                    val v = pendingVoices.poll() ?: break
                    addVoiceImmediate(v)
                }

                // Reset groove clock cleanly when Start Groove is pressed
                if (grooveResetPending) {
                    grooveResetPending = false
                    inCountIn = true
                    countInBeatsRemaining = 4
                    subdivisionInBar = 0
                    chordIndex = 0
                    completedCycles = 0
                    framesUntilNextSubdivision = 0.0
                }

                // Handle manual chord tap during groove
                val manualIdx = requestedChordIndex
                if (manualIdx >= 0) {
                    requestedChordIndex = -1
                    val loopSize = grooveLoop.size
                    if (loopSize > 0) {
                        chordIndex = manualIdx.coerceIn(0, loopSize - 1)
                    }
                }

                val framesPerEighth = (sampleRate * 60.0) / (grooveBpm.coerceIn(45, 140) * 2.0)

                for (frame in 0 until CHUNK_FRAMES) {
                    // 1. Sample-accurate Groove & Drum Sequencer tick
                    if (grooveActive) {
                        if (framesUntilNextSubdivision <= 0.0) {
                            if (inCountIn) {
                                // Count-in plays on quarter notes (skip odd 8th subdivisions)
                                val countBeatNum = 5 - countInBeatsRemaining
                                val click = if (countBeatNum == 1) {
                                    AcousticDrumSynth.rimClickAccent
                                } else {
                                    AcousticDrumSynth.rimClickSoft
                                }
                                addVoiceImmediate(ActiveVoice(click, 0, 0, -1, 0.72f, 0.72f))
                                _grooveState.value = _grooveState.value.copy(
                                    isPlaying = true,
                                    isCountingIn = true,
                                    countInBeat = countBeatNum,
                                    currentBeat = countBeatNum,
                                    activeChordIndex = chordIndex
                                )
                                countInBeatsRemaining -= 1
                                if (countInBeatsRemaining <= 0) {
                                    inCountIn = false
                                    subdivisionInBar = 0
                                }
                                framesUntilNextSubdivision += framesPerEighth * 2.0
                            } else {
                                triggerGrooveSubdivision(
                                    style = grooveStyle,
                                    subdivision = subdivisionInBar,
                                    chordLoop = grooveLoop,
                                    chordIndex = chordIndex,
                                    playGuideGuitar = grooveGuideGuitar,
                                    strumSteps = grooveStrumSteps
                                )
                                val beatNumber = (subdivisionInBar / 2) + 1
                                _grooveState.value = _grooveState.value.copy(
                                    isPlaying = true,
                                    isCountingIn = false,
                                    countInBeat = 0,
                                    currentBeat = beatNumber,
                                    currentSubdivision = subdivisionInBar,
                                    activeChordIndex = chordIndex,
                                    completedCycles = completedCycles
                                )

                                val totalSubsPerBar = grooveBeatsPerChord * 2
                                subdivisionInBar += 1
                                if (subdivisionInBar >= totalSubsPerBar) {
                                    subdivisionInBar = 0
                                    val loopSize = grooveLoop.size.coerceAtLeast(1)
                                    val nextChord = (chordIndex + 1) % loopSize
                                    chordIndex = nextChord
                                    if (nextChord == 0) {
                                        completedCycles += 1
                                    }
                                }
                                framesUntilNextSubdivision += framesPerEighth
                            }
                        }
                        framesUntilNextSubdivision -= 1.0
                    }

                    // 2. Mix active polyphonic guitar + drum voices
                    var leftSum = 0.0f
                    var rightSum = 0.0f
                    var i = activeVoices.size - 1
                    while (i >= 0) {
                        val voice = activeVoices[i]
                        if (voice.delayFrames > 0) {
                            voice.delayFrames -= 1
                            // When a delayed strummed string actually starts, softly damp older ring on that string
                            if (voice.delayFrames == 0 && voice.stringTag in 1..6) {
                                for (j in activeVoices.indices) {
                                    val other = activeVoices[j]
                                    if (other !== voice && other.stringTag == voice.stringTag && other.fadeOutRemaining < 0) {
                                        other.fadeOutRemaining = STRING_DAMP_FRAMES
                                    }
                                }
                            }
                        } else {
                            if (voice.position >= voice.samples.size) {
                                activeVoices.removeAt(i)
                            } else {
                                var rawSample = voice.samples[voice.position]
                                voice.position += 1

                                // Per-voice dynamic tone filter: soft strums sound warmer/darker, accents brighter
                                val sample = if (voice.toneAlpha < 0.99f) {
                                    val filtered = voice.lpState + voice.toneAlpha * (rawSample - voice.lpState)
                                    voice.lpState = filtered
                                    filtered
                                } else {
                                    rawSample
                                }

                                var outSample = sample
                                if (voice.fadeOutRemaining >= 0) {
                                    val damp = voice.fadeOutRemaining.toFloat() / STRING_DAMP_FRAMES
                                    outSample *= damp
                                    voice.fadeOutRemaining -= 1
                                    if (voice.fadeOutRemaining <= 0) {
                                        activeVoices.removeAt(i)
                                    }
                                }
                                leftSum += outSample * voice.leftGain
                                rightSum += outSample * voice.rightGain
                            }
                        }
                        i -= 1
                    }

                    // 3. Soft warm analog limiter (tanh) prevents clipping; silent when routed to TV speakers
                    if (outputMuted) {
                        pcmBuffer[frame * 2] = 0
                        pcmBuffer[frame * 2 + 1] = 0
                    } else {
                        val limitedL = tanh((leftSum * 0.92f).toDouble()).toFloat()
                        val limitedR = tanh((rightSum * 0.92f).toDouble()).toFloat()
                        pcmBuffer[frame * 2] = (limitedL * Short.MAX_VALUE).roundToInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        pcmBuffer[frame * 2 + 1] = (limitedR * Short.MAX_VALUE).roundToInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                }

                track.write(pcmBuffer, 0, pcmBuffer.size, AudioTrack.WRITE_BLOCKING)
            }
        } catch (_: InterruptedException) {
            // Normal shutdown
        } finally {
            runCatching {
                track.pause()
                track.flush()
                track.release()
            }
        }
    }

    private fun triggerGrooveSubdivision(
        style: GrooveStyle,
        subdivision: Int,
        chordLoop: List<FretboardState>,
        chordIndex: Int,
        playGuideGuitar: Boolean,
        strumSteps: List<StrumStroke>
    ) {
        val currentChord = chordLoop.getOrNull(chordIndex)

        // Follow the EXACT 8th-note strumming pattern with human dynamics, string focus & pocket feel
        if (playGuideGuitar && currentChord != null && strumSteps.isNotEmpty()) {
            // Gently clear ringing strings right on chord change (subdivision 0) so harmonies stay crisp
            if (subdivision == 0) {
                dampAllGuitarStringsImmediate()
            }
            val stroke = strumSteps[subdivision % strumSteps.size]
            when (stroke) {
                StrumStroke.DOWN -> {
                    val profile = humanStrumProfile(subdivision = subdivision, upward = false)
                    enqueueHumanizedChordFromAudioThread(currentChord, profile)
                }
                StrumStroke.UP -> {
                    val profile = humanStrumProfile(subdivision = subdivision, upward = true)
                    enqueueHumanizedChordFromAudioThread(currentChord, profile)
                }
                StrumStroke.MUTE -> {
                    dampAllGuitarStringsImmediate()
                    val chuckGain = 0.60f + humanRng.nextFloat() * 0.14f
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.palmChuck, 0, 0, -1, chuckGain, chuckGain, toneAlpha = 0.9f))
                }
                StrumStroke.REST -> {
                    // Ghost stroke: let the active chord & bass root continue ringing naturally
                }
            }
        }

        // Acoustic drum kit patterns across 8 eighth-note subdivisions (0=1, 1=&, 2=2, 3=&, 4=3, 5=&, 6=4, 7=&)
        when (style) {
            GrooveStyle.WARM_PULSE -> {
                if (subdivision == 0 || subdivision == 4) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.kick, 0, 0, -1, 0.72f, 0.72f))
                }
                if (subdivision == 2 || subdivision == 6) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.snare, 0, 0, -1, 0.42f, 0.42f))
                }
                val shakerGain = if (subdivision % 2 == 0) 0.52f else 0.34f
                addVoiceImmediate(ActiveVoice(AcousticDrumSynth.shaker, 0, 0, -1, shakerGain, shakerGain * 0.9f))
            }

            GrooveStyle.FOLK_GROOVE -> {
                if (subdivision == 0 || subdivision == 3 || subdivision == 4) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.kick, 0, 0, -1, 0.76f, 0.76f))
                }
                if (subdivision == 2 || subdivision == 6) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.snare, 0, 0, -1, 0.56f, 0.54f))
                }
                val hatGain = if (subdivision % 2 == 0) 0.55f else 0.36f
                addVoiceImmediate(ActiveVoice(AcousticDrumSynth.closedHat, 0, 0, -1, hatGain * 0.85f, hatGain))
            }

            GrooveStyle.POP_KIT -> {
                if (subdivision == 0 || subdivision == 3 || subdivision == 4) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.kick, 0, 0, -1, 0.82f, 0.82f))
                }
                if (subdivision == 2 || subdivision == 6) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.snare, 0, 0, -1, 0.65f, 0.63f))
                }
                val hatGain = if (subdivision % 2 == 0) 0.62f else 0.40f
                addVoiceImmediate(ActiveVoice(AcousticDrumSynth.closedHat, 0, 0, -1, hatGain * 0.85f, hatGain))
                if (subdivision % 2 == 1) {
                    addVoiceImmediate(ActiveVoice(AcousticDrumSynth.shaker, 0, 0, -1, 0.32f, 0.38f))
                }
            }
        }
    }

    private fun panForString(stringNumber: Int): Float {
        // Subtle natural acoustic width: Low E slightly left -> High e slightly right
        return when (stringNumber) {
            6 -> -0.22f
            5 -> -0.14f
            4 -> -0.05f
            3 -> 0.05f
            2 -> 0.14f
            else -> 0.22f
        }
    }

    private enum class GrooveStyle {
        WARM_PULSE,
        FOLK_GROOVE,
        POP_KIT
    }

    private data class StrumFeelProfile(
        val upward: Boolean,
        val maxStrings: Int,
        val skipLowestBass: Boolean,
        val baseGain: Float,
        val bassEmphasis: Float,
        val trebleEmphasis: Float,
        val staggerFrames: Int,
        val toneAlpha: Float,
        val microTimingOffsetFrames: Int
    )

    private class ActiveVoice(
        val samples: FloatArray,
        var position: Int,
        var delayFrames: Int,
        val stringTag: Int,
        val leftGain: Float,
        val rightGain: Float,
        val toneAlpha: Float = 0.90f,
        var lpState: Float = 0.0f,
        var fadeOutRemaining: Int = -1
    )

    private companion object {
        const val CHUNK_FRAMES = 512
        const val MAX_POLYPHONY = 32
        const val STRING_DAMP_FRAMES = 704 // ~16ms gentle acoustic finger/palm release
    }
}
