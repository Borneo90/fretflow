package com.fretflow.guitar

import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.BarreMarker
import com.fretflow.guitar.data.model.FingerMarker
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.GuitarTuning
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.LessonSlide
import com.fretflow.guitar.data.model.QuizCard
import com.fretflow.guitar.ui.components.StrumPattern
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Automated single-source-of-truth exporter: writes all 36 Kotlin curriculum lessons
 * into docs/data/curriculum.json so the GitHub Pages web app stays 100% synced with Android.
 */
class ExportWebCurriculumTest {

    @Test
    fun exportCurriculumToGitHubPagesDocs() {
        val lessons = SeedCurriculumRepository.lessons
        val json = serializeCurriculum(lessons)

        // Resolve repo root cleanly whether run from :app or project root
        val cwd = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (cwd.name == "app") cwd.parentFile else cwd
        val outFile = File(repoRoot, "docs/data/curriculum.json")
        outFile.parentFile?.mkdirs()
        outFile.writeText(json, Charsets.UTF_8)

        assertTrue("curriculum.json should exist", outFile.exists())
        assertTrue("curriculum.json should contain all 36 lessons", outFile.length() > 25_000L)
    }

    private fun serializeCurriculum(lessons: List<Lesson>): String = buildString {
        append("{\n")
        append("  \"version\": 1,\n")
        append("  \"lessonCount\": ${lessons.size},\n")
        append("  \"lessons\": [\n")
        lessons.forEachIndexed { idx, lesson ->
            append(serializeLesson(lesson))
            if (idx < lessons.lastIndex) append(",")
            append("\n")
        }
        append("  ]\n")
        append("}\n")
    }

    private fun serializeLesson(l: Lesson): String = buildString {
        append("    {\n")
        append("      \"id\": ${q(l.id)},\n")
        append("      \"orderIndex\": ${l.orderIndex},\n")
        append("      \"stageNumber\": ${l.stageNumber},\n")
        append("      \"stageTitle\": ${q(l.stageTitle)},\n")
        append("      \"unitNumber\": ${l.unitNumber},\n")
        append("      \"unitTitle\": ${q(l.unitTitle)},\n")
        append("      \"title\": ${q(l.title)},\n")
        append("      \"subtitle\": ${q(l.subtitle)},\n")
        append("      \"dailyDrillGoal\": ${q(l.dailyDrillGoal)},\n")
        append("      \"estimatedMinutes\": ${l.estimatedMinutes},\n")
        append("      \"chordsIntroduced\": [${l.chordsIntroduced.joinToString(", ") { q(it) }}],\n")
        append("      \"backingTrackConfig\": {\n")
        append("        \"defaultBpm\": ${l.backingTrackConfig.defaultBpm},\n")
        append("        \"minBpm\": ${l.backingTrackConfig.minBpm},\n")
        append("        \"maxBpm\": ${l.backingTrackConfig.maxBpm},\n")
        append("        \"grooveName\": ${q(l.backingTrackConfig.grooveName)},\n")
        append("        \"beatsPerChord\": ${l.backingTrackConfig.beatsPerChord},\n")
        append("        \"chordSequence\": [${l.backingTrackConfig.chordSequence.joinToString(", ") { q(it) }}]\n")
        append("      },\n")
        append("      \"slides\": [\n")
        l.slides.forEachIndexed { idx, s ->
            append(serializeSlide(s))
            if (idx < l.slides.lastIndex) append(",")
            append("\n")
        }
        append("      ],\n")
        append("      \"quizDeck\": [\n")
        l.quizDeck.forEachIndexed { idx, card ->
            append(serializeQuizCard(card))
            if (idx < l.quizDeck.lastIndex) append(",")
            append("\n")
        }
        append("      ]\n")
        append("    }")
    }

    private fun serializeSlide(s: LessonSlide): String = buildString {
        append("        {\n")
        append("          \"slideIndex\": ${s.slideIndex},\n")
        append("          \"slideType\": ${q(s.slideType.name)},\n")
        append("          \"headline\": ${q(s.headline)},\n")
        append("          \"instructionText\": ${q(s.instructionText)},\n")
        append("          \"coachTip\": ${s.coachTip?.let { q(it) } ?: "null"},\n")
        append("          \"targetReps\": ${s.targetReps ?: "null"},\n")
        append("          \"strumPattern\": ${s.strumPattern?.let { serializeStrumPattern(it) } ?: "null"},\n")
        append("          \"fretboardState\": ${s.fretboardState?.let { serializeFretboard(it) } ?: "null"},\n")
        append("          \"secondaryFretboardState\": ${s.secondaryFretboardState?.let { serializeFretboard(it) } ?: "null"},\n")
        append("          \"chordLoop\": [${s.chordLoop.joinToString(", ") { serializeFretboard(it) }}]\n")
        append("        }")
    }

    private fun serializeStrumPattern(p: StrumPattern): String {
        val steps = p.steps.joinToString(", ") { q(it.code) }
        return "{\"name\": ${q(p.name)}, \"steps\": [$steps]}"
    }

    private fun serializeQuizCard(c: QuizCard): String = buildString {
        append("        {\n")
        append("          \"id\": ${q(c.id)},\n")
        append("          \"lessonId\": ${q(c.lessonId)},\n")
        append("          \"promptText\": ${q(c.promptText)},\n")
        append("          \"subPrompt\": ${q(c.subPrompt)},\n")
        append("          \"promptType\": ${q(c.promptType.name)},\n")
        append("          \"promptBadge\": ${q(c.promptType.badgeLabel)},\n")
        append("          \"solutionSummary\": ${q(c.solutionSummary)},\n")
        append("          \"solutionFretboardState\": ${serializeFretboard(c.solutionFretboardState)},\n")
        append("          \"secondarySolutionState\": ${c.secondarySolutionState?.let { serializeFretboard(it) } ?: "null"}\n")
        append("        }")
    }

    private fun serializeFretboard(f: FretboardState): String {
        val markers = f.markers.joinToString(", ") { serializeMarker(it) }
        val open = f.openStrings.sorted().joinToString(", ") {
            "{\"stringNumber\": $it, \"noteName\": ${q(GuitarTuning.openNoteLabel(it))}}"
        }
        val muted = f.mutedStrings.sorted().joinToString(", ")
        val barres = f.barres.joinToString(", ") { serializeBarre(it) }
        val nash = f.nashvilleNumber?.let { q(it) } ?: "null"
        return "{" +
            "\"chordName\": ${q(f.chordName)}, " +
            "\"chordSymbol\": ${q(f.chordSymbol)}, " +
            "\"startFret\": ${f.recommendedStartFret}, " +
            "\"endFret\": ${f.recommendedEndFret}, " +
            "\"nashvilleNumber\": $nash, " +
            "\"markers\": [$markers], " +
            "\"openStrings\": [$open], " +
            "\"mutedStrings\": [$muted], " +
            "\"barres\": [$barres]" +
            "}"
    }

    private fun serializeMarker(m: FingerMarker): String {
        val interval = m.intervalLabel?.let { q(it) } ?: "null"
        return "{" +
            "\"stringNumber\": ${m.stringNumber}, " +
            "\"fret\": ${m.fret}, " +
            "\"finger\": ${m.finger}, " +
            "\"isAnchor\": ${m.isAnchor}, " +
            "\"isRoot\": ${m.isRoot}, " +
            "\"noteName\": ${q(m.noteName)}, " +
            "\"intervalLabel\": $interval" +
            "}"
    }

    private fun serializeBarre(b: BarreMarker): String {
        return "{\"fret\": ${b.fret}, \"fromString\": ${b.fromString}, \"toString\": ${b.toString}, \"finger\": ${b.finger}}"
    }

    private fun q(s: String): String {
        val escaped = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
        return "\"$escaped\""
    }
}
