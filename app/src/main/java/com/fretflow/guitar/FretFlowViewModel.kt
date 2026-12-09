package com.fretflow.guitar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fretflow.guitar.audio.AudioPlaybackVisualState
import com.fretflow.guitar.audio.GroovePlaybackState
import com.fretflow.guitar.audio.GuitarAudioEngine
import com.fretflow.guitar.audio.LowLatencyGuitarAudioEngine
import com.fretflow.guitar.cast.LiveTvCastController
import com.fretflow.guitar.cast.LocalTvWebServer
import com.fretflow.guitar.cast.TvCastController
import com.fretflow.guitar.cast.TvPresentationState
import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.CardMasteryLevel
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.UserProgressState
import com.fretflow.guitar.data.persistence.ProgressRepository
import com.fretflow.guitar.data.persistence.SharedPrefsProgressRepository
import com.fretflow.guitar.ui.components.StrumPattern
import kotlinx.coroutines.flow.StateFlow

class FretFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepository: ProgressRepository =
        SharedPrefsProgressRepository(application.applicationContext)

    private val audioEngine: GuitarAudioEngine =
        LowLatencyGuitarAudioEngine(viewModelScope)

    private val tvCastController: TvCastController = LiveTvCastController()

    private val localTvWebServer: LocalTvWebServer = LocalTvWebServer(
        scope = viewModelScope,
        stateProvider = { tvCastController.presentationState.value },
        onStatusChanged = { running, url, hasViewer ->
            tvCastController.setWifiServerStatus(running, url, hasViewer)
            syncPhoneSpeakerMute()
        },
        onTvAudioToggled = { enabled ->
            tvCastController.setTvBrowserAudioEnabled(enabled)
            syncPhoneSpeakerMute()
        }
    )

    val lessons: List<Lesson> = SeedCurriculumRepository.lessons
    val progressState: StateFlow<UserProgressState> = progressRepository.state
    val audioVisualState: StateFlow<AudioPlaybackVisualState> = audioEngine.visualState
    val grooveState: StateFlow<GroovePlaybackState> = audioEngine.grooveState
    val tvPresentationState: StateFlow<TvPresentationState> = tvCastController.presentationState

    fun getLesson(lessonId: String): Lesson? = SeedCurriculumRepository.getLessonById(lessonId)

    fun setDeveloperMode(enabled: Boolean) = progressRepository.setDeveloperMode(enabled)
    fun setLeftHandedMode(enabled: Boolean) = progressRepository.setLeftHandedMode(enabled)
    fun setShowNoteNamesDefault(enabled: Boolean) = progressRepository.setShowNoteNamesDefault(enabled)
    fun resetAllProgress() = progressRepository.resetAllProgress()

    fun markDrillCompleted(lessonId: String) = progressRepository.markDrillCompleted(lessonId)
    fun markLessonMastered(lessonId: String) = progressRepository.markLessonMastered(lessonId)
    fun rateQuizCard(cardId: String, level: CardMasteryLevel) =
        progressRepository.updateCardMastery(cardId, level)

    fun playChordDemo(chord: FretboardState, arpeggiate: Boolean = false) {
        audioEngine.playChordStrum(chord, arpeggiate)
        tvCastController.publishAudioEvent(
            type = if (arpeggiate) "arpeggio" else "strum",
            notes = chordToNotePairs(chord)
        )
    }

    fun playStrumPatternDemo(chord: FretboardState, pattern: StrumPattern, bpm: Int = 76) {
        audioEngine.playStrumPatternDemo(chord, pattern, bpm)
        tvCastController.publishAudioEvent(
            type = "pattern",
            notes = chordToNotePairs(chord),
            patternSteps = pattern.steps.map { it.code },
            bpm = bpm
        )
    }

    fun playTransitionDemo(
        first: FretboardState,
        second: FretboardState,
        onShowSecond: () -> Unit
    ) {
        tvCastController.publishAudioEvent("strum", chordToNotePairs(first))
        audioEngine.playTransitionDemo(first, second) {
            onShowSecond()
            tvCastController.publishAudioEvent("strum", chordToNotePairs(second))
        }
    }

    fun playSingleString(stringNumber: Int, fret: Int, noteName: String) {
        audioEngine.playSingleString(stringNumber, fret, noteName)
        tvCastController.publishAudioEvent("note", listOf(stringNumber to fret))
    }

    fun startGroove(
        chordLoop: List<FretboardState>,
        bpm: Int,
        beatsPerChord: Int,
        grooveName: String,
        playGuideGuitar: Boolean,
        strumPattern: StrumPattern
    ) {
        audioEngine.startGroove(chordLoop, bpm, beatsPerChord, grooveName, playGuideGuitar, strumPattern)
    }

    fun updateGrooveBpm(bpm: Int) = audioEngine.updateGrooveBpm(bpm)
    fun setGrooveGuideGuitar(enabled: Boolean) = audioEngine.setGrooveGuideGuitar(enabled)
    fun selectGrooveChordIndex(index: Int) = audioEngine.selectGrooveChordIndex(index)
    fun stopGroove() = audioEngine.stopGroove()
    fun stopAudioPreview() = audioEngine.stop()

    fun publishTvPresentation(state: TvPresentationState) {
        tvCastController.publishState(state)
    }

    fun setWifiTvServerEnabled(enabled: Boolean) {
        if (enabled) {
            localTvWebServer.start()
        } else {
            localTvWebServer.stop()
        }
        syncPhoneSpeakerMute()
    }

    fun setRouteAudioToTv(enabled: Boolean) {
        tvCastController.setRouteAudioToTv(enabled)
        syncPhoneSpeakerMute()
    }

    fun setSecondaryDisplayConnected(connected: Boolean) {
        tvCastController.setSecondaryDisplayConnected(connected)
        syncPhoneSpeakerMute()
    }

    private fun syncPhoneSpeakerMute() {
        audioEngine.setOutputMuted(tvCastController.presentationState.value.shouldMutePhoneSpeakers)
    }

    private fun chordToNotePairs(chord: FretboardState): List<Pair<Int, Int>> {
        return chord.activeStringsLowToHigh().map { s ->
            s to chord.fretForString(s)
        }
    }

    override fun onCleared() {
        super.onCleared()
        localTvWebServer.stop()
        audioEngine.release()
    }
}
