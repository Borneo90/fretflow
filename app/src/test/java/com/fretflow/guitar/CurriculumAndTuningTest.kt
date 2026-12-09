package com.fretflow.guitar

import com.fretflow.guitar.data.curriculum.ChordLibrary
import com.fretflow.guitar.data.curriculum.IntermediateChordLibrary
import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.GuitarTuning
import com.fretflow.guitar.data.model.UserProgressState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndTuningTest {

    @Test
    fun standardTuningNoteCalculation_matchesOpenBarreTriadAndSlashChords() {
        // C Major: X 3 2 0 1 0 -> null, C, E, G, C, E
        val cChord = ChordLibrary.cMajorStandard
        assertNull(cChord.noteForString(6))
        assertEquals("C", cChord.noteForString(5))
        assertEquals("E", cChord.noteForString(4))
        assertEquals("G", cChord.noteForString(3))
        assertEquals("C", cChord.noteForString(2))
        assertEquals("E", cChord.noteForString(1))

        // F Major Full Barre (1 3 3 2 1 1 -> F, C, F, A, C, F)
        val fBarre = IntermediateChordLibrary.fMajorBarre
        assertEquals("F", fBarre.noteForString(6))
        assertEquals("C", fBarre.noteForString(5))
        assertEquals("F", fBarre.noteForString(4))
        assertEquals("A", fBarre.noteForString(3))
        assertEquals("C", fBarre.noteForString(2))
        assertEquals("F", fBarre.noteForString(1))
        assertEquals(1, fBarre.fretForString(6))
        assertEquals(1, fBarre.fretForString(1))

        // Bm A-Shape Barre (X 2 4 4 3 2 -> null, B, F#, B, D, F#)
        val bmBarre = IntermediateChordLibrary.bMinorBarre
        assertNull(bmBarre.noteForString(6))
        assertEquals("B", bmBarre.noteForString(5))
        assertEquals("F#", bmBarre.noteForString(4))
        assertEquals("B", bmBarre.noteForString(3))
        assertEquals("D", bmBarre.noteForString(2))
        assertEquals("F#", bmBarre.noteForString(1))

        // Top-3 G Triad at fret 7-8-7 -> D, G, B
        val gTriad = IntermediateChordLibrary.triadGTop2ndInv
        assertNull(gTriad.noteForString(6))
        assertEquals("D", gTriad.noteForString(3))
        assertEquals("G", gTriad.noteForString(2))
        assertEquals("B", gTriad.noteForString(1))

        // D/F# Slash Chord -> F#, null, D, A, D, F#
        val dSlash = IntermediateChordLibrary.dOverFSharp
        assertEquals("F#", dSlash.noteForString(6))
        assertNull(dSlash.noteForString(5))
        assertEquals("D", dSlash.noteForString(4))

        // 12th fret octave matches open string
        for (s in 1..6) {
            assertEquals(GuitarTuning.noteName(s, 0), GuitarTuning.noteName(s, 12))
        }
    }

    @Test
    fun developerMode_unlocksAll36LessonsImmediately() {
        val lessons = SeedCurriculumRepository.lessons
        val defaultProgress = UserProgressState(developerMode = false)
        assertTrue(defaultProgress.isLessonUnlocked(lessons[0], lessons))
        assertFalse(defaultProgress.isLessonUnlocked(lessons[1], lessons))
        assertFalse(defaultProgress.isLessonUnlocked(lessons.last(), lessons))

        val devProgress = defaultProgress.copy(developerMode = true)
        lessons.forEach { lesson ->
            assertTrue("Dev mode must unlock ${lesson.id}", devProgress.isLessonUnlocked(lesson, lessons))
        }
    }

    @Test
    fun fullCurriculum_has36UniqueSequentialLessonsAcross4StagesAnd12Units() {
        val lessons = SeedCurriculumRepository.lessons
        assertEquals(36, lessons.size)
        assertEquals((1..36).toList(), lessons.map { it.orderIndex })
        assertEquals(36, lessons.map { it.id }.toSet().size)
        assertEquals(setOf(1, 2, 3, 4), lessons.map { it.stageNumber }.toSet())
        assertEquals((1..12).toSet(), lessons.map { it.unitNumber }.toSet())

        val allQuizIds = mutableSetOf<String>()
        lessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.orderIndex} needs slides", lesson.slides.isNotEmpty())
            assertTrue("Lesson ${lesson.orderIndex} needs quiz cards", lesson.quizDeck.isNotEmpty())
            lesson.quizDeck.forEach { card ->
                assertTrue("Duplicate quiz card id ${card.id}", allQuizIds.add(card.id))
            }
        }
        assertTrue("Should have 100+ total flashcards across 36 lessons", allQuizIds.size >= 100)
        assertEquals(listOf("G", "Em", "C", "Am"), lessons[2].backingTrackConfig.chordSequence)
    }
}
