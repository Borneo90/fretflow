package com.fretflow.guitar.audio

import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.ui.components.StrumPattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Snapshot of active string feedback so the fretboard can visually glow
 * strings during strum previews and live acoustic audio playback.
 */
data class AudioPlaybackVisualState(
    val activeStringNumber: Int? = null,
    val isPlayingDemo: Boolean = false,
    val statusMessage: String? = null
)

/**
 * Live beat, 8th-note subdivision, count-in, and chord-spotlight state emitted directly
 * from the sample-accurate audio groove clock so visuals stay locked to sound.
 */
data class GroovePlaybackState(
    val isPlaying: Boolean = false,
    val isCountingIn: Boolean = false,
    val countInBeat: Int = 0,
    val currentBeat: Int = 1,
    val currentSubdivision: Int = 0, // 0..7 -> 1 & 2 & 3 & 4 &
    val activeChordIndex: Int = 0,
    val completedCycles: Int = 0,
    val bpm: Int = 72,
    val playGuideGuitar: Boolean = true
)

/**
 * Low-latency guitar & backing groove audio interface.
 */
interface GuitarAudioEngine {
    val visualState: StateFlow<AudioPlaybackVisualState>
    val grooveState: StateFlow<GroovePlaybackState>

    fun playChordStrum(chord: FretboardState, arpeggiate: Boolean = false)
    fun playStrumPatternDemo(chord: FretboardState, pattern: StrumPattern, bpm: Int = 76)
    fun playTransitionDemo(
        first: FretboardState,
        second: FretboardState,
        onShowSecond: () -> Unit
    )
    fun playSingleString(stringNumber: Int, fret: Int, noteName: String)

    fun startGroove(
        chordLoop: List<FretboardState>,
        bpm: Int,
        beatsPerChord: Int,
        grooveName: String,
        playGuideGuitar: Boolean = true,
        strumPattern: StrumPattern = StrumPattern.quarterDowns
    )

    fun updateGrooveBpm(bpm: Int)
    fun setGrooveGuideGuitar(enabled: Boolean)
    fun selectGrooveChordIndex(index: Int)
    fun setOutputMuted(muted: Boolean)
    fun stopGroove()
    fun stop()
    fun release()
}

/**
 * Lightweight visual-only fallback engine kept for previews and unit tests.
 */
class VisualPreviewAudioEngine(
    private val scope: CoroutineScope
) : GuitarAudioEngine {

    private val _visualState = MutableStateFlow(AudioPlaybackVisualState())
    override val visualState: StateFlow<AudioPlaybackVisualState> = _visualState.asStateFlow()

    private val _grooveState = MutableStateFlow(GroovePlaybackState())
    override val grooveState: StateFlow<GroovePlaybackState> = _grooveState.asStateFlow()

    private var activeJob: Job? = null

    override fun playChordStrum(chord: FretboardState, arpeggiate: Boolean) {
        activeJob?.cancel()
        activeJob = scope.launch {
            val strings = chord.activeStringsLowToHigh()
            val modeLabel = if (arpeggiate) "Arpeggio" else "Strum"
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = null,
                isPlayingDemo = true,
                statusMessage = "$modeLabel: ${chord.chordSymbol}"
            )
            val stepDelayMs = if (arpeggiate) 240L else 45L
            for (s in strings) {
                _visualState.value = _visualState.value.copy(activeStringNumber = s)
                delay(stepDelayMs)
            }
            delay(220L)
            _visualState.value = AudioPlaybackVisualState()
        }
    }

    override fun playStrumPatternDemo(chord: FretboardState, pattern: StrumPattern, bpm: Int) {
        playChordStrum(chord, false)
    }

    override fun playTransitionDemo(
        first: FretboardState,
        second: FretboardState,
        onShowSecond: () -> Unit
    ) {
        activeJob?.cancel()
        activeJob = scope.launch {
            playChordStrum(first, false)
            delay(1100L)
            onShowSecond()
            playChordStrum(second, false)
        }
    }

    override fun playSingleString(stringNumber: Int, fret: Int, noteName: String) {
        activeJob?.cancel()
        activeJob = scope.launch {
            _visualState.value = AudioPlaybackVisualState(
                activeStringNumber = stringNumber,
                isPlayingDemo = true,
                statusMessage = "String $stringNumber • Fret $fret ($noteName)"
            )
            delay(360L)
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
        _grooveState.value = GroovePlaybackState(
            isPlaying = true,
            bpm = bpm,
            playGuideGuitar = playGuideGuitar
        )
    }

    override fun updateGrooveBpm(bpm: Int) {
        _grooveState.value = _grooveState.value.copy(bpm = bpm)
    }

    override fun setGrooveGuideGuitar(enabled: Boolean) {
        _grooveState.value = _grooveState.value.copy(playGuideGuitar = enabled)
    }

    override fun selectGrooveChordIndex(index: Int) {
        _grooveState.value = _grooveState.value.copy(activeChordIndex = index)
    }

    override fun setOutputMuted(muted: Boolean) {
        // No-op in visual fallback engine
    }

    override fun stopGroove() {
        _grooveState.value = _grooveState.value.copy(isPlaying = false, isCountingIn = false)
    }

    override fun stop() {
        activeJob?.cancel()
        stopGroove()
        _visualState.value = AudioPlaybackVisualState()
    }

    override fun release() {
        stop()
    }
}
