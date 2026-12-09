package com.fretflow.guitar.cast

import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.GuitarTuning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class TvConnectionMode {
    NONE,
    SECONDARY_DISPLAY,
    WIFI_BROWSER,
    BOTH
}

data class TvAudioEvent(
    val id: Long,
    val type: String, // "strum", "arpeggio", "note", "pattern"
    val notes: List<Pair<Int, Int>>, // (stringNumber, fret)
    val patternSteps: List<String> = emptyList(),
    val bpm: Int = 76
)

/**
 * Shared living-room TV Performance View payload driven simultaneously to:
 * - Phase 3A: Native Android Presentation API (HDMI / LG Screen Share / Miracast)
 * - Phase 3B: Local Wi-Fi Smart TV Browser Server (2018 LG OLED65C8PUA webOS & any browser)
 */
data class TvPresentationState(
    val isConnectedToTv: Boolean = false,
    val connectionMode: TvConnectionMode = TvConnectionMode.NONE,
    val wifiServerUrl: String? = null,
    val wifiServerRunning: Boolean = false,
    val hasActiveWifiViewer: Boolean = false,
    val hasSecondaryDisplay: Boolean = false,
    val tvAudioEnabledOnBrowser: Boolean = false,
    val routeAudioToTv: Boolean = true,
    val lessonTitle: String = "FretFlow",
    val headline: String = "Select a lesson on your phone to begin",
    val coachTip: String = "",
    val currentChord: FretboardState? = null,
    val upcomingChord: FretboardState? = null,
    val chordSequence: List<String> = emptyList(),
    val chordLoopSpecs: List<List<Pair<Int, Int>>> = emptyList(),
    val activeChordIndex: Int = 0,
    val currentBeat: Int = 1,
    val currentSubdivision: Int = 0,
    val beatsPerBar: Int = 4,
    val bpm: Int = 72,
    val grooveName: String = "Warm Acoustic Pulse",
    val strumSteps: List<String> = listOf("D", "R", "D", "R", "D", "R", "D", "R"),
    val playGuideGuitar: Boolean = true,
    val isGroovePlaying: Boolean = false,
    val isCountingIn: Boolean = false,
    val countInBeat: Int = 0,
    val grooveRunId: Long = 0L,
    val lastAudioEvent: TvAudioEvent? = null,
    val showNoteNames: Boolean = false,
    val leftHandedMode: Boolean = false,
    val slideNumber: Int = 1,
    val totalSlides: Int = 1
) {
    val shouldMutePhoneSpeakers: Boolean
        get() = wifiServerRunning && hasActiveWifiViewer && tvAudioEnabledOnBrowser && routeAudioToTv

    fun toJsonString(): String {
        val root = JSONObject()
        root.put("lessonTitle", lessonTitle)
        root.put("headline", headline)
        root.put("coachTip", coachTip)
        root.put("activeChordIndex", activeChordIndex)
        root.put("currentBeat", currentBeat)
        root.put("currentSubdivision", currentSubdivision)
        root.put("beatsPerBar", beatsPerBar)
        root.put("bpm", bpm)
        root.put("grooveName", grooveName)
        val strumArr = JSONArray()
        strumSteps.forEach { strumArr.put(it) }
        root.put("strumSteps", strumArr)
        root.put("playGuideGuitar", playGuideGuitar)
        root.put("isGroovePlaying", isGroovePlaying)
        root.put("isCountingIn", isCountingIn)
        root.put("countInBeat", countInBeat)
        root.put("grooveRunId", grooveRunId)
        root.put("routeAudioToTv", routeAudioToTv)
        root.put("showNoteNames", showNoteNames)
        root.put("leftHandedMode", leftHandedMode)
        root.put("slideNumber", slideNumber)
        root.put("totalSlides", totalSlides)
        root.put("currentChord", currentChord?.toJsonObject() ?: JSONObject.NULL)
        root.put("upcomingChord", upcomingChord?.toJsonObject() ?: JSONObject.NULL)

        val seqArr = JSONArray()
        chordSequence.forEach { seqArr.put(it) }
        root.put("chordSequence", seqArr)

        val loopSpecsArr = JSONArray()
        chordLoopSpecs.forEach { chordNotes ->
            val notesArr = JSONArray()
            chordNotes.forEach { (s, f) ->
                val nObj = JSONObject()
                nObj.put("s", s)
                nObj.put("f", f)
                notesArr.put(nObj)
            }
            loopSpecsArr.put(notesArr)
        }
        root.put("chordLoopSpecs", loopSpecsArr)

        if (lastAudioEvent != null) {
            val evObj = JSONObject()
            evObj.put("id", lastAudioEvent.id)
            evObj.put("type", lastAudioEvent.type)
            evObj.put("bpm", lastAudioEvent.bpm)
            val pArr = JSONArray()
            lastAudioEvent.patternSteps.forEach { pArr.put(it) }
            evObj.put("patternSteps", pArr)
            val notesArr = JSONArray()
            lastAudioEvent.notes.forEach { (s, f) ->
                val nObj = JSONObject()
                nObj.put("s", s)
                nObj.put("f", f)
                notesArr.put(nObj)
            }
            evObj.put("notes", notesArr)
            root.put("lastAudioEvent", evObj)
        } else {
            root.put("lastAudioEvent", JSONObject.NULL)
        }

        return root.toString()
    }

    private fun FretboardState.toJsonObject(): JSONObject {
        val obj = JSONObject()
        obj.put("chordName", chordName)
        obj.put("chordSymbol", chordSymbol)
        obj.put("startFret", recommendedStartFret)
        obj.put("endFret", recommendedEndFret)

        val markersArr = JSONArray()
        markers.forEach { m ->
            val mObj = JSONObject()
            mObj.put("stringNumber", m.stringNumber)
            mObj.put("fret", m.fret)
            mObj.put("finger", m.finger)
            mObj.put("isAnchor", m.isAnchor)
            mObj.put("noteName", m.noteName)
            markersArr.put(mObj)
        }
        obj.put("markers", markersArr)

        val openArr = JSONArray()
        openStrings.forEach { s ->
            val sObj = JSONObject()
            sObj.put("stringNumber", s)
            sObj.put("noteName", GuitarTuning.openNoteLabel(s))
            openArr.put(sObj)
        }
        obj.put("openStrings", openArr)

        val mutedArr = JSONArray()
        mutedStrings.forEach { mutedArr.put(it) }
        obj.put("mutedStrings", mutedArr)

        val barresArr = JSONArray()
        barres.forEach { b ->
            val bObj = JSONObject()
            bObj.put("fret", b.fret)
            bObj.put("fromString", b.fromString)
            bObj.put("toString", b.toString)
            bObj.put("finger", b.finger)
            barresArr.put(bObj)
        }
        obj.put("barres", barresArr)
        return obj
    }
}

interface TvCastController {
    val presentationState: StateFlow<TvPresentationState>
    fun publishState(state: TvPresentationState)
    fun publishAudioEvent(
        type: String,
        notes: List<Pair<Int, Int>>,
        patternSteps: List<String> = emptyList(),
        bpm: Int = 76
    )
    fun setWifiServerStatus(running: Boolean, url: String?, hasViewer: Boolean)
    fun setTvBrowserAudioEnabled(enabled: Boolean)
    fun setRouteAudioToTv(enabled: Boolean)
    fun setSecondaryDisplayConnected(connected: Boolean)
    fun clear()
}

class LiveTvCastController : TvCastController {
    private val _presentationState = MutableStateFlow(TvPresentationState())
    override val presentationState: StateFlow<TvPresentationState> = _presentationState.asStateFlow()

    private var eventSeq = 1L

    override fun publishState(state: TvPresentationState) {
        val current = _presentationState.value
        val mode = computeMode(current.hasSecondaryDisplay, current.hasActiveWifiViewer)
        val newGrooveRunId = if (state.isGroovePlaying && !current.isGroovePlaying) {
            current.grooveRunId + 1
        } else {
            current.grooveRunId
        }
        _presentationState.value = state.copy(
            isConnectedToTv = mode != TvConnectionMode.NONE,
            connectionMode = mode,
            wifiServerUrl = current.wifiServerUrl,
            wifiServerRunning = current.wifiServerRunning,
            hasActiveWifiViewer = current.hasActiveWifiViewer,
            hasSecondaryDisplay = current.hasSecondaryDisplay,
            tvAudioEnabledOnBrowser = current.tvAudioEnabledOnBrowser,
            routeAudioToTv = current.routeAudioToTv,
            grooveRunId = newGrooveRunId,
            lastAudioEvent = current.lastAudioEvent
        )
    }

    override fun publishAudioEvent(
        type: String,
        notes: List<Pair<Int, Int>>,
        patternSteps: List<String>,
        bpm: Int
    ) {
        val current = _presentationState.value
        val nextId = ++eventSeq
        _presentationState.value = current.copy(
            lastAudioEvent = TvAudioEvent(
                id = nextId,
                type = type,
                notes = notes,
                patternSteps = patternSteps,
                bpm = bpm
            )
        )
    }

    override fun setWifiServerStatus(running: Boolean, url: String?, hasViewer: Boolean) {
        val current = _presentationState.value
        val activeViewer = running && hasViewer
        val mode = computeMode(current.hasSecondaryDisplay, activeViewer)
        _presentationState.value = current.copy(
            wifiServerRunning = running,
            wifiServerUrl = url,
            hasActiveWifiViewer = activeViewer,
            tvAudioEnabledOnBrowser = if (activeViewer) current.tvAudioEnabledOnBrowser else false,
            isConnectedToTv = mode != TvConnectionMode.NONE,
            connectionMode = mode
        )
    }

    override fun setTvBrowserAudioEnabled(enabled: Boolean) {
        _presentationState.value = _presentationState.value.copy(
            tvAudioEnabledOnBrowser = enabled
        )
    }

    override fun setRouteAudioToTv(enabled: Boolean) {
        _presentationState.value = _presentationState.value.copy(
            routeAudioToTv = enabled
        )
    }

    override fun setSecondaryDisplayConnected(connected: Boolean) {
        val current = _presentationState.value
        val mode = computeMode(connected, current.hasActiveWifiViewer)
        _presentationState.value = current.copy(
            hasSecondaryDisplay = connected,
            isConnectedToTv = mode != TvConnectionMode.NONE,
            connectionMode = mode
        )
    }

    override fun clear() {
        val current = _presentationState.value
        _presentationState.value = TvPresentationState(
            isConnectedToTv = current.isConnectedToTv,
            connectionMode = current.connectionMode,
            wifiServerUrl = current.wifiServerUrl,
            wifiServerRunning = current.wifiServerRunning,
            hasActiveWifiViewer = current.hasActiveWifiViewer,
            hasSecondaryDisplay = current.hasSecondaryDisplay,
            tvAudioEnabledOnBrowser = current.tvAudioEnabledOnBrowser,
            routeAudioToTv = current.routeAudioToTv
        )
    }

    private fun computeMode(hasSecondary: Boolean, hasWifi: Boolean): TvConnectionMode = when {
        hasSecondary && hasWifi -> TvConnectionMode.BOTH
        hasSecondary -> TvConnectionMode.SECONDARY_DISPLAY
        hasWifi -> TvConnectionMode.WIFI_BROWSER
        else -> TvConnectionMode.NONE
    }
}
