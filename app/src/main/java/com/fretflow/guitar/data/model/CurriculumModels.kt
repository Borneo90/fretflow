package com.fretflow.guitar.data.model

import com.fretflow.guitar.ui.components.StrumPattern

/**
 * Guitar string numbers follow standard convention:
 * 6 = Low E (thickest, bottom of horizontal fretboard)
 * 5 = A
 * 4 = D
 * 3 = G
 * 2 = B
 * 1 = High e (thinnest, top of horizontal fretboard)
 */
object GuitarTuning {
    private val chromaticNotes = listOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    )

    // Semitone offset from C for standard tuning EADGBE (strings 6 down to 1)
    private val openStringSemitones = mapOf(
        6 to 4,  // E
        5 to 9,  // A
        4 to 2,  // D
        3 to 7,  // G
        2 to 11, // B
        1 to 4   // E
    )

    fun noteName(stringNumber: Int, fret: Int): String {
        val base = openStringSemitones[stringNumber] ?: return ""
        val idx = (base + fret).mod(12)
        return chromaticNotes[idx]
    }

    fun openNoteLabel(stringNumber: Int): String = noteName(stringNumber, 0)
}

data class FingerMarker(
    val stringNumber: Int,
    val fret: Int,
    val finger: Int, // 1 = Index, 2 = Middle, 3 = Ring, 4 = Pinky
    val isAnchor: Boolean = false,
    val isRoot: Boolean = false,
    val noteOverride: String? = null,
    val intervalLabel: String? = null // e.g. "R", "3", "b3", "5", "b7", "7", "9"
) {
    val noteName: String
        get() = noteOverride ?: GuitarTuning.noteName(stringNumber, fret)
}

/**
 * Represents a finger barring multiple strings at a single fret (e.g. mini-barre F on strings 1..2
 * or full E-shape barre on strings 1..6).
 */
data class BarreMarker(
    val fret: Int,
    val fromString: Int, // highest string number in the barre (e.g. 6 or 5 or 2)
    val toString: Int,   // lowest string number in the barre (e.g. 1 or 2)
    val finger: Int = 1
)

data class FretboardState(
    val chordName: String,
    val chordSymbol: String,
    val markers: List<FingerMarker>,
    val openStrings: Set<Int>,
    val mutedStrings: Set<Int>,
    val barres: List<BarreMarker> = emptyList(),
    val recommendedStartFret: Int = 1,
    val recommendedEndFret: Int = 5,
    val nashvilleNumber: String? = null // e.g. "I", "IV", "V", "vi", "V/vi"
) {
    fun noteForString(stringNumber: Int): String? {
        if (stringNumber in mutedStrings) return null
        val fretted = markers.firstOrNull { it.stringNumber == stringNumber }
        if (fretted != null) return fretted.noteName
        val barre = barres.firstOrNull {
            val lo = minOf(it.fromString, it.toString)
            val hi = maxOf(it.fromString, it.toString)
            stringNumber in lo..hi
        }
        if (barre != null) return GuitarTuning.noteName(stringNumber, barre.fret)
        return if (stringNumber in openStrings) GuitarTuning.openNoteLabel(stringNumber) else null
    }

    fun fretForString(stringNumber: Int): Int {
        val fretted = markers.firstOrNull { it.stringNumber == stringNumber }
        if (fretted != null) return fretted.fret
        val barre = barres.firstOrNull {
            val lo = minOf(it.fromString, it.toString)
            val hi = maxOf(it.fromString, it.toString)
            stringNumber in lo..hi
        }
        return barre?.fret ?: 0
    }

    fun activeStringsLowToHigh(): List<Int> {
        return (6 downTo 1).filter { it !in mutedStrings }
    }
}

enum class SlideType {
    CONCEPT,
    CHORD_SHAPE,
    TRANSITION,
    PRACTICE_DRILL
}

data class LessonSlide(
    val slideIndex: Int,
    val slideType: SlideType,
    val headline: String,
    val instructionText: String,
    val coachTip: String? = null,
    val fretboardState: FretboardState? = null,
    val secondaryFretboardState: FretboardState? = null,
    val chordLoop: List<FretboardState> = emptyList(),
    val strumPattern: StrumPattern? = null,
    val demoAudioAsset: String? = null,
    val targetReps: Int? = null
)

enum class QuizPromptType(val badgeLabel: String) {
    SHAPE_RECALL("Shape Recall"),
    TRANSITION("Transition"),
    NOTE_RECALL("Note Check"),
    EAR_CHECK("Ear Check")
}

enum class CardMasteryLevel {
    NEW,
    LEARNING,
    MASTERED
}

data class QuizCard(
    val id: String,
    val lessonId: String,
    val promptText: String,
    val subPrompt: String,
    val promptType: QuizPromptType,
    val solutionFretboardState: FretboardState,
    val secondarySolutionState: FretboardState? = null,
    val solutionSummary: String,
    val audioPreviewAsset: String? = null
)

data class BackingTrackConfig(
    val defaultBpm: Int,
    val minBpm: Int,
    val maxBpm: Int,
    val grooveName: String,
    val beatsPerChord: Int,
    val chordSequence: List<String>
)

data class Lesson(
    val id: String,
    val orderIndex: Int,
    val stageNumber: Int = 1,
    val stageTitle: String = "Beginner Foundations",
    val unitNumber: Int = 1,
    val unitTitle: String = "First Open Shapes & Instant Music",
    val title: String,
    val subtitle: String,
    val dailyDrillGoal: String,
    val estimatedMinutes: Int,
    val chordsIntroduced: List<String>,
    val slides: List<LessonSlide>,
    val quizDeck: List<QuizCard>,
    val backingTrackConfig: BackingTrackConfig
)

data class UserProgressState(
    val masteredLessonIds: Set<String> = emptySet(),
    val completedDrillLessonIds: Set<String> = emptySet(),
    val cardMastery: Map<String, CardMasteryLevel> = emptyMap(),
    val developerMode: Boolean = false,
    val showNoteNamesDefault: Boolean = false,
    val leftHandedMode: Boolean = false
) {
    fun isLessonUnlocked(lesson: Lesson, allLessons: List<Lesson>): Boolean {
        if (developerMode || lesson.orderIndex == 1) return true
        val previous = allLessons.firstOrNull { it.orderIndex == lesson.orderIndex - 1 }
        return previous == null || previous.id in masteredLessonIds
    }

    fun lessonMasteredCardCount(lesson: Lesson): Int {
        return lesson.quizDeck.count { cardMastery[it.id] == CardMasteryLevel.MASTERED }
    }
}
