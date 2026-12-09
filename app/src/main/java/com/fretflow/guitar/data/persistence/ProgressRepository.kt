package com.fretflow.guitar.data.persistence

import android.content.Context
import android.content.SharedPreferences
import com.fretflow.guitar.data.model.CardMasteryLevel
import com.fretflow.guitar.data.model.UserProgressState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Local persistence layer for mastery progress, flashcard ratings,
 * fretboard preferences, and Developer Mode testing toggle.
 */
interface ProgressRepository {
    val state: StateFlow<UserProgressState>

    fun setDeveloperMode(enabled: Boolean)
    fun setShowNoteNamesDefault(enabled: Boolean)
    fun setLeftHandedMode(enabled: Boolean)
    fun markDrillCompleted(lessonId: String)
    fun markLessonMastered(lessonId: String)
    fun updateCardMastery(cardId: String, level: CardMasteryLevel)
    fun resetAllProgress()
}

class SharedPrefsProgressRepository(context: Context) : ProgressRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitialState())
    override val state: StateFlow<UserProgressState> = _state.asStateFlow()

    private fun loadInitialState(): UserProgressState {
        val mastered = prefs.getStringSet(KEY_MASTERED_LESSONS, emptySet())?.toSet().orEmpty()
        val drills = prefs.getStringSet(KEY_COMPLETED_DRILLS, emptySet())?.toSet().orEmpty()
        val rawCards = prefs.getString(KEY_CARD_MASTERY, "").orEmpty()
        val cardMap = parseCardMastery(rawCards)
        return UserProgressState(
            masteredLessonIds = mastered,
            completedDrillLessonIds = drills,
            cardMastery = cardMap,
            developerMode = prefs.getBoolean(KEY_DEV_MODE, false),
            showNoteNamesDefault = prefs.getBoolean(KEY_NOTE_NAMES, false),
            leftHandedMode = prefs.getBoolean(KEY_LEFT_HANDED, false)
        )
    }

    override fun setDeveloperMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEV_MODE, enabled).apply()
        _state.update { it.copy(developerMode = enabled) }
    }

    override fun setShowNoteNamesDefault(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTE_NAMES, enabled).apply()
        _state.update { it.copy(showNoteNamesDefault = enabled) }
    }

    override fun setLeftHandedMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LEFT_HANDED, enabled).apply()
        _state.update { it.copy(leftHandedMode = enabled) }
    }

    override fun markDrillCompleted(lessonId: String) {
        _state.update { current ->
            val updated = current.completedDrillLessonIds + lessonId
            prefs.edit().putStringSet(KEY_COMPLETED_DRILLS, updated).apply()
            current.copy(completedDrillLessonIds = updated)
        }
    }

    override fun markLessonMastered(lessonId: String) {
        _state.update { current ->
            val updated = current.masteredLessonIds + lessonId
            prefs.edit().putStringSet(KEY_MASTERED_LESSONS, updated).apply()
            current.copy(masteredLessonIds = updated)
        }
    }

    override fun updateCardMastery(cardId: String, level: CardMasteryLevel) {
        _state.update { current ->
            val updated = current.cardMastery.toMutableMap().apply { put(cardId, level) }
            prefs.edit().putString(KEY_CARD_MASTERY, serializeCardMastery(updated)).apply()
            current.copy(cardMastery = updated)
        }
    }

    override fun resetAllProgress() {
        val keepDev = _state.value.developerMode
        val keepNotes = _state.value.showNoteNamesDefault
        val keepLeft = _state.value.leftHandedMode
        prefs.edit()
            .remove(KEY_MASTERED_LESSONS)
            .remove(KEY_COMPLETED_DRILLS)
            .remove(KEY_CARD_MASTERY)
            .apply()
        _state.value = UserProgressState(
            developerMode = keepDev,
            showNoteNamesDefault = keepNotes,
            leftHandedMode = keepLeft
        )
    }

    private fun serializeCardMastery(map: Map<String, CardMasteryLevel>): String {
        return map.entries.joinToString(separator = ";") { "${it.key}=${it.value.name}" }
    }

    private fun parseCardMastery(serialized: String): Map<String, CardMasteryLevel> {
        if (serialized.isBlank()) return emptyMap()
        return serialized.split(";").mapNotNull { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) {
                val level = runCatching { CardMasteryLevel.valueOf(parts[1]) }.getOrNull()
                if (level != null) parts[0] to level else null
            } else {
                null
            }
        }.toMap()
    }

    private companion object {
        const val PREFS_NAME = "fretflow_progress_v1"
        const val KEY_MASTERED_LESSONS = "mastered_lessons"
        const val KEY_COMPLETED_DRILLS = "completed_drills"
        const val KEY_CARD_MASTERY = "card_mastery"
        const val KEY_DEV_MODE = "developer_mode"
        const val KEY_NOTE_NAMES = "show_note_names_default"
        const val KEY_LEFT_HANDED = "left_handed_mode"
    }
}
