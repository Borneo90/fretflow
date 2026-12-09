package com.fretflow.guitar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fretflow.guitar.audio.AudioPlaybackVisualState
import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.CardMasteryLevel
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.QuizCard
import com.fretflow.guitar.ui.components.InteractiveFretboard
import com.fretflow.guitar.ui.components.KeepScreenOn
import com.fretflow.guitar.ui.theme.FretFlowColors
import com.fretflow.guitar.ui.theme.FretFlowTheme

@Composable
fun FlashcardQuizScreen(
    lesson: Lesson,
    leftHandedMode: Boolean,
    audioVisualState: AudioPlaybackVisualState,
    onBack: () -> Unit,
    onBackToLesson: () -> Unit,
    onPlayChordDemo: (FretboardState, Boolean) -> Unit,
    onTapString: (Int, Int, String) -> Unit,
    onCardRated: (cardId: String, level: CardMasteryLevel) -> Unit,
    onQuizMastered: () -> Unit
) {
    KeepScreenOn()

    var session by remember(lesson.id) { mutableStateOf(QuizSessionEngine.start(lesson.quizDeck)) }
    var showNoteNamesOnSolution by remember { mutableStateOf(true) }
    var fullNeckMode by remember { mutableStateOf(false) }
    var showingSecondarySolution by remember(session.currentCard?.id, session.totalRatings) {
        mutableStateOf(false)
    }

    LaunchedEffect(session.isComplete) {
        if (session.isComplete) {
            onQuizMastered()
        }
    }

    Scaffold(
        containerColor = FretFlowColors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FretFlowColors.Surface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = FretFlowColors.TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lesson ${lesson.orderIndex} Flashcard Quiz",
                            style = MaterialTheme.typography.titleMedium,
                            color = FretFlowColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${session.masteredCardIds.size} of ${session.totalUniqueCards} mastered • ${session.remainingQueue.size} left in queue",
                            style = MaterialTheme.typography.labelMedium,
                            color = FretFlowColors.TextSecondary
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { session.masteredFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = FretFlowColors.AccentEmerald,
                    trackColor = FretFlowColors.SurfaceElevated
                )
            }
        },
        bottomBar = {
            val card = session.currentCard
            if (card != null) {
                QuizBottomActionBar(
                    isRevealed = session.isRevealed,
                    onReveal = { session = QuizSessionEngine.reveal(session) },
                    onNeedPractice = {
                        onCardRated(card.id, CardMasteryLevel.LEARNING)
                        session = QuizSessionEngine.rateNeedPractice(session)
                    },
                    onGotIt = {
                        onCardRated(card.id, CardMasteryLevel.MASTERED)
                        session = QuizSessionEngine.rateGotIt(session)
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = audioVisualState.statusMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = FretFlowColors.AccentAmberContainer,
                    border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = FretFlowColors.AccentAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = audioVisualState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = FretFlowColors.TextPrimary
                        )
                    }
                }
            }

            if (session.isComplete) {
                QuizCompletionView(
                    lesson = lesson,
                    retryCount = session.retryCount,
                    onBackHome = onBack,
                    onRetryDeck = {
                        session = QuizSessionEngine.start(lesson.quizDeck)
                    },
                    onReviewSlides = onBackToLesson
                )
            } else {
                val card = session.currentCard!!
                AnimatedContent(
                    targetState = Triple(card.id, session.isRevealed, session.totalRatings),
                    label = "quizCardTransition",
                    modifier = Modifier.fillMaxSize()
                ) { (_, revealed, _) ->
                    if (!revealed) {
                        QuizCardFrontView(
                            card = card,
                            isRetry = session.isCurrentCardRetry,
                            onPlayAudioHint = {
                                onPlayChordDemo(card.solutionFretboardState, false)
                            },
                            onTapToReveal = {
                                session = QuizSessionEngine.reveal(session)
                            }
                        )
                    } else {
                        val activeSolution = if (showingSecondarySolution && card.secondarySolutionState != null) {
                            card.secondarySolutionState
                        } else {
                            card.solutionFretboardState
                        }
                        QuizCardBackView(
                            card = card,
                            activeSolution = activeSolution,
                            showingSecondary = showingSecondarySolution,
                            onSelectSecondary = { showingSecondarySolution = it },
                            showNoteNames = showNoteNamesOnSolution,
                            onToggleNoteNames = { showNoteNamesOnSolution = it },
                            fullNeckMode = fullNeckMode,
                            onToggleFullNeck = { fullNeckMode = it },
                            leftHandedMode = leftHandedMode,
                            highlightedString = audioVisualState.activeStringNumber,
                            onPlayReference = { onPlayChordDemo(activeSolution, false) },
                            onTapString = onTapString
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCardFrontView(
    card: QuizCard,
    isRetry: Boolean,
    onPlayAudioHint: () -> Unit,
    onTapToReveal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onTapToReveal,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = FretFlowColors.Surface,
            border = BorderStroke(1.5.dp, FretFlowColors.BorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FretFlowColors.AccentSkyContainer
                    ) {
                        Text(
                            text = card.promptType.badgeLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = FretFlowColors.AccentSky,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (isRetry) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = FretFlowColors.AccentCoralContainer
                        ) {
                            Text(
                                text = "REVIEW AGAIN",
                                style = MaterialTheme.typography.labelMedium,
                                color = FretFlowColors.AccentCoral,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Text(
                    text = card.promptText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = FretFlowColors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = card.subPrompt,
                    style = MaterialTheme.typography.bodyLarge,
                    color = FretFlowColors.TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = onPlayAudioHint,
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = FretFlowColors.AccentAmber
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hear Reference Preview",
                        color = FretFlowColors.AccentAmber,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Text(
                    text = "Play it on your guitar first, then tap Reveal below",
                    style = MaterialTheme.typography.labelMedium,
                    color = FretFlowColors.TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuizCardBackView(
    card: QuizCard,
    activeSolution: FretboardState,
    showingSecondary: Boolean,
    onSelectSecondary: (Boolean) -> Unit,
    showNoteNames: Boolean,
    onToggleNoteNames: (Boolean) -> Unit,
    fullNeckMode: Boolean,
    onToggleFullNeck: (Boolean) -> Unit,
    leftHandedMode: Boolean,
    highlightedString: Int?,
    onPlayReference: () -> Unit,
    onTapString: (Int, Int, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SOLUTION CHECK",
                    style = MaterialTheme.typography.labelMedium,
                    color = FretFlowColors.AccentEmerald
                )
                Text(
                    text = card.promptText,
                    style = MaterialTheme.typography.titleLarge,
                    color = FretFlowColors.TextPrimary
                )
            }
            OutlinedButton(
                onClick = onPlayReference,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = FretFlowColors.AccentAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Demo",
                    color = FretFlowColors.AccentAmber,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // If this card tests a transition between 2 shapes, let the user flip between them
        if (card.secondarySolutionState != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onSelectSecondary(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (!showingSecondary) FretFlowColors.AccentAmberContainer else FretFlowColors.SurfaceElevated,
                    border = BorderStroke(
                        1.5.dp,
                        if (!showingSecondary) FretFlowColors.AccentAmber else FretFlowColors.BorderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "1. ${card.solutionFretboardState.chordSymbol}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (!showingSecondary) FretFlowColors.AccentAmber else FretFlowColors.TextPrimary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = FretFlowColors.TextSecondary
                )
                Surface(
                    onClick = { onSelectSecondary(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (showingSecondary) FretFlowColors.AccentAmberContainer else FretFlowColors.SurfaceElevated,
                    border = BorderStroke(
                        1.5.dp,
                        if (showingSecondary) FretFlowColors.AccentAmber else FretFlowColors.BorderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "2. ${card.secondarySolutionState.chordSymbol}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (showingSecondary) FretFlowColors.AccentAmber else FretFlowColors.TextPrimary
                        )
                    }
                }
            }
        }

        InteractiveFretboard(
            state = activeSolution,
            showNoteNames = showNoteNames,
            onToggleNoteNames = onToggleNoteNames,
            fullNeckMode = fullNeckMode,
            onToggleFullNeck = onToggleFullNeck,
            leftHanded = leftHandedMode,
            highlightedString = highlightedString,
            onStringTap = onTapString
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = FretFlowColors.Surface,
            border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Key Checkpoint",
                    style = MaterialTheme.typography.labelLarge,
                    color = FretFlowColors.AccentSky
                )
                Text(
                    text = card.solutionSummary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = FretFlowColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun QuizBottomActionBar(
    isRevealed: Boolean,
    onReveal: () -> Unit,
    onNeedPractice: () -> Unit,
    onGotIt: () -> Unit
) {
    Surface(
        color = FretFlowColors.Surface,
        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
    ) {
        if (!isRevealed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(14.dp)
            ) {
                Button(
                    onClick = onReveal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FretFlowColors.AccentAmber,
                        contentColor = Color(0xFF171104)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reveal Solution",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNeedPractice,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    border = BorderStroke(1.5.dp, FretFlowColors.AccentCoral),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = FretFlowColors.AccentCoralContainer.copy(alpha = 0.45f),
                        contentColor = FretFlowColors.AccentCoral
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Need Practice",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Button(
                    onClick = onGotIt,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FretFlowColors.AccentEmerald,
                        contentColor = Color(0xFF041C14)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Got It!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizCompletionView(
    lesson: Lesson,
    retryCount: Int,
    onBackHome: () -> Unit,
    onRetryDeck: () -> Unit,
    onReviewSlides: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(FretFlowColors.AccentEmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = FretFlowColors.AccentEmerald,
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Lesson ${lesson.orderIndex} Mastered!",
            style = MaterialTheme.typography.headlineLarge,
            color = FretFlowColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (retryCount == 0) {
                "Flawless run! You recalled every shape and transition in \"${lesson.title}\" on the first try."
            } else {
                "Great persistence! You worked through $retryCount review ${if (retryCount == 1) "card" else "cards"} and locked in \"${lesson.title}\"."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = FretFlowColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FretFlowColors.AccentEmerald,
                contentColor = Color(0xFF041C14)
            )
        ) {
            Text(
                text = "Back to Lesson Roadmap",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetryDeck,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Quiz Again")
            }
            OutlinedButton(
                onClick = onReviewSlides,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Review Slides")
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1117, widthDp = 412, heightDp = 860)
@Composable
fun FlashcardQuizPreview() {
    FretFlowTheme {
        FlashcardQuizScreen(
            lesson = SeedCurriculumRepository.lessons.first(),
            leftHandedMode = false,
            audioVisualState = AudioPlaybackVisualState(),
            onBack = {},
            onBackToLesson = {},
            onPlayChordDemo = { _, _ -> },
            onTapString = { _, _, _ -> },
            onCardRated = { _, _ -> },
            onQuizMastered = {}
        )
    }
}
