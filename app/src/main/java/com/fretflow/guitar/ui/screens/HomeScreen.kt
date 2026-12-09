package com.fretflow.guitar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.UserProgressState
import com.fretflow.guitar.ui.theme.FretFlowColors
import com.fretflow.guitar.ui.theme.FretFlowTheme

private data class StageTabInfo(
    val number: Int,
    val shortLabel: String,
    val fullTitle: String
)

private val stageTabs = listOf(
    StageTabInfo(1, "Stage 1", "Beginner Foundations"),
    StageTabInfo(2, "Stage 2", "Neck Map & Barre Chords"),
    StageTabInfo(3, "Stage 3", "Harmony, Keys & 7th Chords"),
    StageTabInfo(4, "Stage 4", "Triads, CAGED & Voice Leading")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    lessons: List<Lesson>,
    progress: UserProgressState,
    isTvConnected: Boolean = false,
    onOpenTvDisplay: () -> Unit = {},
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onToggleDeveloperMode: (Boolean) -> Unit,
    onToggleLeftHanded: (Boolean) -> Unit,
    onToggleDefaultNotes: (Boolean) -> Unit,
    onResetProgress: () -> Unit
) {
    val nextLesson = remember(lessons, progress.masteredLessonIds) {
        lessons.firstOrNull { it.id !in progress.masteredLessonIds } ?: lessons.firstOrNull()
    }
    var selectedStage by rememberSaveable { mutableIntStateOf(nextLesson?.stageNumber ?: 1) }

    val masteredCount = lessons.count { it.id in progress.masteredLessonIds }
    val masteryFraction = if (lessons.isEmpty()) 0f else masteredCount.toFloat() / lessons.size

    val stageLessons = remember(lessons, selectedStage) {
        lessons.filter { it.stageNumber == selectedStage }
    }
    val lessonsByUnit = remember(stageLessons) {
        stageLessons.groupBy { it.unitNumber to it.unitTitle }
    }

    Scaffold(
        containerColor = FretFlowColors.Background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top App Brand + TV Mode Button + Overall Mastery Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(FretFlowColors.AccentAmberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = FretFlowColors.AccentAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "FretFlow",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = FretFlowColors.TextPrimary
                                )
                                Text(
                                    text = "36-Lesson Beginner → Intermediate Path",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FretFlowColors.TextSecondary
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenTvDisplay,
                            shape = RoundedCornerShape(999.dp),
                            color = if (isTvConnected) FretFlowColors.AccentEmeraldContainer else FretFlowColors.SurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isTvConnected) FretFlowColors.AccentEmerald else FretFlowColors.AccentSky.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cast,
                                    contentDescription = "Open TV Display",
                                    tint = if (isTvConnected) FretFlowColors.AccentEmerald else FretFlowColors.AccentSky,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isTvConnected) "TV Live" else "TV Mode",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isTvConnected) FretFlowColors.AccentEmerald else FretFlowColors.TextPrimary
                                )
                            }
                        }
                    }

                    // Overall Mastery + Continue Practicing Quick-Launch Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = FretFlowColors.Surface,
                        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Overall Mastery",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FretFlowColors.TextPrimary
                                )
                                Text(
                                    text = "$masteredCount / ${lessons.size} Mastered",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FretFlowColors.AccentEmerald
                                )
                            }
                            LinearProgressIndicator(
                                progress = { masteryFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = FretFlowColors.AccentEmerald,
                                trackColor = FretFlowColors.SurfaceElevated
                            )

                            if (nextLesson != null) {
                                Surface(
                                    onClick = { onOpenLesson(nextLesson.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = FretFlowColors.AccentAmberContainer.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "CONTINUE • LESSON ${nextLesson.orderIndex}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = FretFlowColors.AccentAmber
                                            )
                                            Text(
                                                text = nextLesson.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = FretFlowColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Continue lesson",
                                            tint = FretFlowColors.AccentAmber,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = progress.showNoteNamesDefault,
                                    onClick = { onToggleDefaultNotes(!progress.showNoteNamesDefault) },
                                    label = {
                                        Text(
                                            text = if (progress.showNoteNamesDefault) "Note Names: ON" else "Note Names: OFF",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FretFlowColors.AccentSkyContainer,
                                        selectedLabelColor = FretFlowColors.AccentSky,
                                        containerColor = FretFlowColors.SurfaceElevated,
                                        labelColor = FretFlowColors.TextSecondary
                                    )
                                )
                                FilterChip(
                                    selected = progress.leftHandedMode,
                                    onClick = { onToggleLeftHanded(!progress.leftHandedMode) },
                                    label = {
                                        Text(
                                            text = if (progress.leftHandedMode) "Left-Handed Neck" else "Right-Handed Neck",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FretFlowColors.AccentAmberContainer,
                                        selectedLabelColor = FretFlowColors.AccentAmber,
                                        containerColor = FretFlowColors.SurfaceElevated,
                                        labelColor = FretFlowColors.TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    // Developer Mode Toggle Card
                    DeveloperModeCard(
                        enabled = progress.developerMode,
                        onToggle = onToggleDeveloperMode,
                        onResetProgress = onResetProgress
                    )
                }
            }

            // 4-Stage Curriculum Selector Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stageTabs.forEach { tab ->
                            val isSelected = selectedStage == tab.number
                            val stageList = lessons.filter { it.stageNumber == tab.number }
                            val stageDone = stageList.count { it.id in progress.masteredLessonIds }
                            Surface(
                                onClick = { selectedStage = tab.number },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) FretFlowColors.AccentAmber else FretFlowColors.Surface,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSelected) FretFlowColors.AccentAmber else FretFlowColors.BorderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tab.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color(0xFF141004) else FretFlowColors.TextPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "$stageDone/${stageList.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) Color(0xFF2B1F06) else FretFlowColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    val activeTab = stageTabs.first { it.number == selectedStage }
                    Text(
                        text = "${activeTab.shortLabel}: ${activeTab.fullTitle}",
                        style = MaterialTheme.typography.titleLarge,
                        color = FretFlowColors.TextPrimary
                    )
                }
            }

            // Units & Lessons inside the Selected Stage
            lessonsByUnit.forEach { (unitKey, unitLessons) ->
                val (unitNum, unitTitle) = unitKey
                item(key = "unit_header_$unitNum") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FretFlowColors.AccentSkyContainer
                        ) {
                            Text(
                                text = "UNIT $unitNum",
                                style = MaterialTheme.typography.labelMedium,
                                color = FretFlowColors.AccentSky,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = unitTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = FretFlowColors.TextSecondary
                        )
                    }
                }

                items(unitLessons, key = { it.id }) { lesson ->
                    val isMastered = lesson.id in progress.masteredLessonIds
                    val isDrillDone = lesson.id in progress.completedDrillLessonIds
                    val isUnlocked = progress.isLessonUnlocked(lesson, lessons)
                    val masteredCards = progress.lessonMasteredCardCount(lesson)

                    LessonRoadmapCard(
                        lesson = lesson,
                        isMastered = isMastered,
                        isDrillDone = isDrillDone,
                        isUnlocked = isUnlocked,
                        developerMode = progress.developerMode,
                        masteredCards = masteredCards,
                        totalCards = lesson.quizDeck.size,
                        onStartLesson = { onOpenLesson(lesson.id) },
                        onStartQuiz = { onOpenQuiz(lesson.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DeveloperModeCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onResetProgress: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) FretFlowColors.AccentSkyContainer.copy(alpha = 0.65f) else FretFlowColors.Surface,
        border = BorderStroke(
            1.dp,
            if (enabled) FretFlowColors.AccentSky else FretFlowColors.BorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = if (enabled) FretFlowColors.AccentSky else FretFlowColors.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Developer Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = FretFlowColors.TextPrimary
                        )
                        Text(
                            text = if (enabled) {
                                "All 36 lessons & quizzes unlocked freely"
                            } else {
                                "Enable to jump into any Stage 1–4 lesson"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = FretFlowColors.TextSecondary
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = FretFlowColors.Background,
                        checkedTrackColor = FretFlowColors.AccentSky
                    )
                )
            }

            if (enabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onResetProgress) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = FretFlowColors.AccentCoral
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset All Mastery",
                            color = FretFlowColors.AccentCoral,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonRoadmapCard(
    lesson: Lesson,
    isMastered: Boolean,
    isDrillDone: Boolean,
    isUnlocked: Boolean,
    developerMode: Boolean,
    masteredCards: Int,
    totalCards: Int,
    onStartLesson: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val borderColor = when {
        isMastered -> FretFlowColors.AccentEmerald.copy(alpha = 0.7f)
        isUnlocked -> FretFlowColors.BorderSubtle
        else -> FretFlowColors.BorderSubtle.copy(alpha = 0.55f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = FretFlowColors.Surface,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (isMastered) FretFlowColors.AccentEmeraldContainer
                                else FretFlowColors.AccentAmberContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lesson.orderIndex.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isMastered) FretFlowColors.AccentEmerald else FretFlowColors.AccentAmber
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "LESSON ${lesson.orderIndex} • ${lesson.estimatedMinutes} MIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = FretFlowColors.TextSecondary
                    )
                }

                when {
                    isMastered -> StatusPill(
                        label = "Mastered",
                        container = FretFlowColors.AccentEmeraldContainer,
                        content = FretFlowColors.AccentEmerald,
                        icon = Icons.Rounded.CheckCircle
                    )
                    developerMode -> StatusPill(
                        label = "Dev Unlocked",
                        container = FretFlowColors.AccentSkyContainer,
                        content = FretFlowColors.AccentSky,
                        icon = Icons.Rounded.LockOpen
                    )
                    isUnlocked -> StatusPill(
                        label = "Ready",
                        container = FretFlowColors.AccentAmberContainer,
                        content = FretFlowColors.AccentAmber,
                        icon = Icons.Rounded.School
                    )
                    else -> StatusPill(
                        label = "Soft Locked",
                        container = FretFlowColors.SurfaceElevated,
                        content = FretFlowColors.TextSecondary,
                        icon = Icons.Rounded.LockOpen
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = FretFlowColors.TextPrimary
                )
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FretFlowColors.TextSecondary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                lesson.chordsIntroduced.forEach { chord ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FretFlowColors.SurfaceElevated
                    ) {
                        Text(
                            text = chord,
                            style = MaterialTheme.typography.labelMedium,
                            color = FretFlowColors.AccentAmber,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = FretFlowColors.SurfaceElevated
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = if (isDrillDone) FretFlowColors.AccentEmerald else FretFlowColors.AccentAmber,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isDrillDone) "Daily Goal (Completed)" else "Daily Practice Goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDrillDone) FretFlowColors.AccentEmerald else FretFlowColors.AccentAmber
                        )
                        Text(
                            text = lesson.dailyDrillGoal,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FretFlowColors.TextPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${lesson.slides.size} micro-slides",
                    style = MaterialTheme.typography.labelMedium,
                    color = FretFlowColors.TextSecondary
                )
                Text(
                    text = "Flashcards: $masteredCards / $totalCards mastered",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (masteredCards == totalCards && totalCards > 0) {
                        FretFlowColors.AccentEmerald
                    } else {
                        FretFlowColors.TextSecondary
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartLesson,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isUnlocked) FretFlowColors.AccentAmber else FretFlowColors.SurfaceHighlight,
                        contentColor = if (isUnlocked) Color(0xFF1A1204) else FretFlowColors.TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUnlocked) "Start Lesson" else "Preview Lesson",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    border = BorderStroke(1.2.dp, FretFlowColors.AccentSky.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = FretFlowColors.AccentSky
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quiz (${lesson.quizDeck.size})",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    container: Color,
    content: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = container
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = content
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1117, widthDp = 412, heightDp = 860)
@Composable
fun HomeScreenPreview() {
    FretFlowTheme {
        HomeScreen(
            lessons = SeedCurriculumRepository.lessons,
            progress = UserProgressState(
                masteredLessonIds = setOf("lesson_1_open_em_am"),
                completedDrillLessonIds = setOf("lesson_1_open_em_am"),
                developerMode = true
            ),
            onOpenLesson = {},
            onOpenQuiz = {},
            onToggleDeveloperMode = {},
            onToggleLeftHanded = {},
            onToggleDefaultNotes = {},
            onResetProgress = {}
        )
    }
}
