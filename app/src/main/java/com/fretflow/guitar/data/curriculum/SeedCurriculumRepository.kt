package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.UserProgressState

/**
 * Complete 36-Lesson Beginner-to-Intermediate Guitar Curriculum (4 Stages, 12 Units).
 * Combines Stage 1 (1–12), Stage 2 (13–21), Stage 3 (22–28), and Stage 4 (29–36).
 */
object SeedCurriculumRepository {

    val lessons: List<Lesson> = buildList {
        addAll(Stage1Curriculum.lessons)
        addAll(Stage2Curriculum.lessons)
        addAll(Stage3Curriculum.lessons)
        addAll(Stage4Curriculum.lessons)
    }

    fun getLessonById(lessonId: String): Lesson? = lessons.firstOrNull { it.id == lessonId }

    fun lessonsForStage(stageNumber: Int): List<Lesson> =
        lessons.filter { it.stageNumber == stageNumber }

    fun nextRecommendedLesson(progress: UserProgressState): Lesson {
        return lessons.firstOrNull { it.id !in progress.masteredLessonIds } ?: lessons.last()
    }
}
