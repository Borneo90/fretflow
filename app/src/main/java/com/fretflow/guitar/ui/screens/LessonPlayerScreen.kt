package com.fretflow.guitar.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fretflow.guitar.audio.AudioPlaybackVisualState
import com.fretflow.guitar.audio.GroovePlaybackState
import com.fretflow.guitar.cast.TvPresentationState
import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.LessonSlide
import com.fretflow.guitar.data.model.SlideType
import com.fretflow.guitar.ui.components.InteractiveFretboard
import com.fretflow.guitar.ui.components.KeepScreenOn
import com.fretflow.guitar.ui.components.StrumPattern
import com.fretflow.guitar.ui.components.StrummingPatternStrip
import com.fretflow.guitar.ui.theme.FretFlowColors
import com.fretflow.guitar.ui.theme.FretFlowTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LessonPlayerScreen(
    lesson: Lesson,
    initialShowNoteNames: Boolean,
    leftHandedMode: Boolean,
    isDrillCompleted: Boolean,
    audioVisualState: AudioPlaybackVisualState,
    grooveState: GroovePlaybackState,
    isTvConnected: Boolean = false,
    onOpenTvDisplay: (() -> Unit)? = null,
    onBack: () -> Unit,
    onOpenQuiz: () -> Unit,
    onPlayChordDemo: (FretboardState, Boolean) -> Unit,
    onPlayStrumPatternDemo: (FretboardState, StrumPattern, Int) -> Unit,
    onPlayTransitionDemo: (FretboardState, FretboardState, () -> Unit) -> Unit,
    onTapString: (Int, Int, String) -> Unit,
    onStartGroove: (List<FretboardState>, Int, Int, String, Boolean, StrumPattern) -> Unit,
    onUpdateGrooveBpm: (Int) -> Unit,
    onSetGrooveGuideGuitar: (Boolean) -> Unit,
    onSelectGrooveChord: (Int) -> Unit,
    onStopGroove: () -> Unit,
    onDrillCompleted: () -> Unit,
    onPublishTvState: (TvPresentationState) -> Unit
) {
    KeepScreenOn()

    DisposableEffect(Unit) {
        onDispose { onStopGroove() }
    }

    val pagerState = rememberPagerState(pageCount = { lesson.slides.size })
    val scope = rememberCoroutineScope()

    var showNoteNames by remember(initialShowNoteNames) { mutableStateOf(initialShowNoteNames) }
    var fullNeckMode by remember { mutableStateOf(false) }

    // Per-slide interactive state for Transition A/B toggle & Practice Drill
    var showingSecondaryChord by remember(pagerState.currentPage) { mutableStateOf(false) }
    var currentBpm by remember(lesson.id) { mutableFloatStateOf(lesson.backingTrackConfig.defaultBpm.toFloat()) }
    var manualReps by remember(pagerState.currentPage) { mutableIntStateOf(0) }
    var localChordIndex by remember(pagerState.currentPage) { mutableIntStateOf(0) }
    var playGuideGuitar by remember(lesson.id) { mutableStateOf(true) }
    var showDrillNotesExpanded by remember(pagerState.currentPage) { mutableStateOf(false) }

    // Stop groove automatically when swiping between slides
    LaunchedEffect(pagerState.currentPage) {
        onStopGroove()
    }

    val currentSlide = lesson.slides[pagerState.currentPage]

    // When Transition Auto-Loop is running, drive A/B state from grooveState.activeChordIndex
    val effectiveShowingSecondary = if (
        currentSlide.slideType == SlideType.TRANSITION && grooveState.isPlaying
    ) {
        (grooveState.activeChordIndex % 2) == 1
    } else {
        showingSecondaryChord
    }

    val activeLoopIndex = if (grooveState.isPlaying) {
        grooveState.activeChordIndex.coerceIn(0, (currentSlide.chordLoop.size - 1).coerceAtLeast(0))
    } else {
        localChordIndex.coerceIn(0, (currentSlide.chordLoop.size - 1).coerceAtLeast(0))
    }
    val completedReps = maxOf(manualReps, grooveState.completedCycles)

    // Auto-complete daily drill when groove cycles reach target reps
    LaunchedEffect(completedReps, currentSlide) {
        if (currentSlide.slideType == SlideType.PRACTICE_DRILL) {
            val target = currentSlide.targetReps ?: 4
            if (completedReps >= target) {
                onDrillCompleted()
            }
        }
    }

    val activeFretboardForDemo: FretboardState? = remember(
        currentSlide,
        effectiveShowingSecondary,
        activeLoopIndex
    ) {
        when (currentSlide.slideType) {
            SlideType.TRANSITION -> {
                if (effectiveShowingSecondary && currentSlide.secondaryFretboardState != null) {
                    currentSlide.secondaryFretboardState
                } else {
                    currentSlide.fretboardState
                }
            }
            SlideType.PRACTICE_DRILL -> {
                currentSlide.chordLoop.getOrNull(activeLoopIndex) ?: currentSlide.fretboardState
            }
            else -> currentSlide.fretboardState
        }
    }

    val strumPatternForLesson = remember(lesson.orderIndex) {
        when (lesson.orderIndex) {
            1 -> StrumPattern.quarterDowns
            2 -> StrumPattern.folkGroove
            else -> StrumPattern.popStrum
        }
    }

    // Emit live state for Phase 3 TV Presentation View (HDMI / Screen Share / Wi-Fi Smart TV)
    LaunchedEffect(
        currentSlide,
        activeFretboardForDemo,
        grooveState,
        currentBpm,
        activeLoopIndex,
        showNoteNames,
        leftHandedMode,
        effectiveShowingSecondary,
        playGuideGuitar
    ) {
        val sequenceChords: List<FretboardState> = when {
            currentSlide.slideType == SlideType.PRACTICE_DRILL && currentSlide.chordLoop.isNotEmpty() -> {
                currentSlide.chordLoop
            }
            currentSlide.slideType == SlideType.TRANSITION &&
                currentSlide.fretboardState != null &&
                currentSlide.secondaryFretboardState != null -> {
                listOf(currentSlide.fretboardState, currentSlide.secondaryFretboardState)
            }
            else -> emptyList()
        }
        val currentIdxInSequence = when (currentSlide.slideType) {
            SlideType.PRACTICE_DRILL -> activeLoopIndex
            SlideType.TRANSITION -> if (effectiveShowingSecondary) 1 else 0
            else -> 0
        }
        val upcoming = if (sequenceChords.size > 1) {
            sequenceChords[(currentIdxInSequence + 1) % sequenceChords.size]
        } else {
            currentSlide.secondaryFretboardState
        }
        val loopNoteSpecs = sequenceChords.map { chord ->
            chord.activeStringsLowToHigh().map { s ->
                s to chord.fretForString(s)
            }
        }
        val grooveNameForSlide = if (currentSlide.slideType == SlideType.TRANSITION) {
            "Warm Acoustic Pulse"
        } else {
            lesson.backingTrackConfig.grooveName
        }

        val activeStrumPattern = currentSlide.strumPattern ?: strumPatternForLesson

        onPublishTvState(
            TvPresentationState(
                isConnectedToTv = isTvConnected,
                lessonTitle = "Lesson ${lesson.orderIndex}: ${lesson.title}",
                headline = currentSlide.headline,
                coachTip = currentSlide.coachTip.orEmpty(),
                currentChord = activeFretboardForDemo,
                upcomingChord = upcoming,
                chordSequence = sequenceChords.map { it.chordSymbol },
                chordLoopSpecs = loopNoteSpecs,
                activeChordIndex = currentIdxInSequence,
                currentBeat = grooveState.currentBeat,
                currentSubdivision = grooveState.currentSubdivision,
                beatsPerBar = lesson.backingTrackConfig.beatsPerChord,
                bpm = currentBpm.roundToInt(),
                grooveName = grooveNameForSlide,
                strumSteps = activeStrumPattern.steps.map { it.code },
                playGuideGuitar = if (currentSlide.slideType == SlideType.TRANSITION) true else playGuideGuitar,
                isGroovePlaying = grooveState.isPlaying,
                isCountingIn = grooveState.isCountingIn,
                countInBeat = grooveState.countInBeat,
                showNoteNames = showNoteNames,
                leftHandedMode = leftHandedMode,
                slideNumber = pagerState.currentPage + 1,
                totalSlides = lesson.slides.size
            )
        )
    }

    Scaffold(
        containerColor = FretFlowColors.Background,
        topBar = {
            LessonTopBar(
                lesson = lesson,
                currentSlideIndex = pagerState.currentPage,
                isTvConnected = isTvConnected,
                onOpenTvDisplay = onOpenTvDisplay,
                onSelectSlide = { targetIdx ->
                    scope.launch { pagerState.animateScrollToPage(targetIdx) }
                },
                onBack = onBack,
                onOpenQuiz = onOpenQuiz
            )
        },
        bottomBar = {
            GuitarFriendlyBottomControls(
                currentIndex = pagerState.currentPage,
                totalSlides = lesson.slides.size,
                hasDemoChord = activeFretboardForDemo != null,
                isPlayingDemo = audioVisualState.isPlayingDemo,
                demoLabel = when {
                    currentSlide.slideType == SlideType.TRANSITION -> "Demo A→B"
                    currentSlide.strumPattern != null && currentSlide.slideType != SlideType.PRACTICE_DRILL -> "Play Pattern"
                    else -> "Play Demo"
                },
                onPrevious = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                onPlayDemo = {
                    if (currentSlide.slideType == SlideType.TRANSITION &&
                        currentSlide.fretboardState != null &&
                        currentSlide.secondaryFretboardState != null
                    ) {
                        onStopGroove()
                        showingSecondaryChord = false
                        onPlayTransitionDemo(
                            currentSlide.fretboardState,
                            currentSlide.secondaryFretboardState
                        ) {
                            showingSecondaryChord = true
                        }
                    } else if (currentSlide.strumPattern != null && activeFretboardForDemo != null) {
                        onPlayStrumPatternDemo(
                            activeFretboardForDemo,
                            currentSlide.strumPattern,
                            currentBpm.roundToInt()
                        )
                    } else {
                        activeFretboardForDemo?.let { onPlayChordDemo(it, false) }
                    }
                },
                onNextOrQuiz = {
                    if (pagerState.currentPage < lesson.slides.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onOpenQuiz()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Audio feedback pill when Play Demo, Pluck 1-by-1, or a string is tapped
            AnimatedVisibility(visible = audioVisualState.statusMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = FretFlowColors.AccentAmberContainer,
                    border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = FretFlowColors.AccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = audioVisualState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = FretFlowColors.TextPrimary
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val slide = lesson.slides[page]
                val isCurrentPage = page == pagerState.currentPage

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isLandscapeSplit = maxWidth > 620.dp && maxWidth > maxHeight

                    SlideContentBody(
                        lesson = lesson,
                        slide = slide,
                        strumPattern = strumPatternForLesson,
                        isLandscapeSplit = isLandscapeSplit,
                        showNoteNames = showNoteNames,
                        onToggleNoteNames = { showNoteNames = it },
                        fullNeckMode = fullNeckMode,
                        onToggleFullNeck = { fullNeckMode = it },
                        leftHandedMode = leftHandedMode,
                        highlightedString = if (isCurrentPage) audioVisualState.activeStringNumber else null,
                        showingSecondaryChord = if (isCurrentPage) effectiveShowingSecondary else false,
                        onSelectSecondaryChord = {
                            onStopGroove()
                            showingSecondaryChord = it
                        },
                        isTransitionLoopPlaying = isCurrentPage && slide.slideType == SlideType.TRANSITION && grooveState.isPlaying,
                        onToggleTransitionLoop = {
                            if (grooveState.isPlaying) {
                                onStopGroove()
                            } else if (slide.fretboardState != null && slide.secondaryFretboardState != null) {
                                onStartGroove(
                                    listOf(slide.fretboardState, slide.secondaryFretboardState),
                                    currentBpm.roundToInt().coerceIn(55, 90),
                                    4,
                                    "Warm Acoustic Pulse",
                                    true,
                                    slide.strumPattern ?: StrumPattern.quarterDowns
                                )
                            }
                        },
                        isGroovePlaying = if (isCurrentPage) grooveState.isPlaying else false,
                        isCountingIn = if (isCurrentPage) grooveState.isCountingIn else false,
                        countInBeat = if (isCurrentPage) grooveState.countInBeat else 0,
                        playGuideGuitar = playGuideGuitar,
                        onToggleGuideGuitar = { enabled ->
                            playGuideGuitar = enabled
                            onSetGrooveGuideGuitar(enabled)
                        },
                        onToggleGroove = {
                            if (grooveState.isPlaying) {
                                onStopGroove()
                            } else {
                                showDrillNotesExpanded = false
                                onStartGroove(
                                    slide.chordLoop,
                                    currentBpm.roundToInt(),
                                    lesson.backingTrackConfig.beatsPerChord,
                                    lesson.backingTrackConfig.grooveName,
                                    playGuideGuitar,
                                    slide.strumPattern ?: strumPatternForLesson
                                )
                            }
                        },
                        currentBpm = currentBpm,
                        onBpmChange = { newBpm ->
                            currentBpm = newBpm
                            onUpdateGrooveBpm(newBpm.roundToInt())
                        },
                        currentBeat = if (isCurrentPage) grooveState.currentBeat else 1,
                        currentSubdivision = if (isCurrentPage) grooveState.currentSubdivision else 0,
                        activeLoopIndex = if (isCurrentPage) activeLoopIndex else 0,
                        onSelectLoopIndex = { idx ->
                            localChordIndex = idx
                            onSelectGrooveChord(idx)
                        },
                        completedReps = if (isCurrentPage) completedReps else 0,
                        isDrillCompleted = isDrillCompleted,
                        showDrillNotesExpanded = showDrillNotesExpanded,
                        onToggleDrillNotes = { showDrillNotesExpanded = !showDrillNotesExpanded },
                        onAddManualRep = {
                            manualReps += 1
                            val target = slide.targetReps ?: 4
                            if (manualReps >= target) onDrillCompleted()
                        },
                        onHearPattern = { chord, pat ->
                            onPlayStrumPatternDemo(chord, pat, currentBpm.roundToInt())
                        },
                        onArpeggioPreview = { chord -> onPlayChordDemo(chord, true) },
                        onTapString = onTapString
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonTopBar(
    lesson: Lesson,
    currentSlideIndex: Int,
    isTvConnected: Boolean,
    onOpenTvDisplay: (() -> Unit)?,
    onSelectSlide: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FretFlowColors.Surface)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to lessons",
                    tint = FretFlowColors.TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lesson ${lesson.orderIndex}: ${lesson.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = FretFlowColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onOpenTvDisplay != null) {
                IconButton(onClick = onOpenTvDisplay) {
                    Icon(
                        imageVector = Icons.Rounded.Cast,
                        contentDescription = "TV Display & Remote",
                        tint = if (isTvConnected) FretFlowColors.AccentEmerald else FretFlowColors.TextSecondary
                    )
                }
            }
            TextButton(onClick = onOpenQuiz) {
                Icon(
                    imageVector = Icons.Rounded.Quiz,
                    contentDescription = null,
                    tint = FretFlowColors.AccentSky,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Quiz",
                    color = FretFlowColors.AccentSky,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Tappable Slide Stepper Pills (1 • 2 • 3 • ... • Drill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            lesson.slides.forEachIndexed { idx, slide ->
                val isSelected = idx == currentSlideIndex
                val pillLabel = if (slide.slideType == SlideType.PRACTICE_DRILL) "Drill" else "${idx + 1}"
                Surface(
                    onClick = { onSelectSlide(idx) },
                    modifier = Modifier
                        .weight(if (slide.slideType == SlideType.PRACTICE_DRILL) 1.35f else 1f)
                        .height(28.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        isSelected -> FretFlowColors.AccentAmber
                        idx < currentSlideIndex -> FretFlowColors.AccentAmberContainer.copy(alpha = 0.7f)
                        else -> FretFlowColors.SurfaceElevated
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = pillLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF141004) else FretFlowColors.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideContentBody(
    lesson: Lesson,
    slide: LessonSlide,
    strumPattern: StrumPattern,
    isLandscapeSplit: Boolean,
    showNoteNames: Boolean,
    onToggleNoteNames: (Boolean) -> Unit,
    fullNeckMode: Boolean,
    onToggleFullNeck: (Boolean) -> Unit,
    leftHandedMode: Boolean,
    highlightedString: Int?,
    showingSecondaryChord: Boolean,
    onSelectSecondaryChord: (Boolean) -> Unit,
    isTransitionLoopPlaying: Boolean,
    onToggleTransitionLoop: () -> Unit,
    isGroovePlaying: Boolean,
    isCountingIn: Boolean,
    countInBeat: Int,
    playGuideGuitar: Boolean,
    onToggleGuideGuitar: (Boolean) -> Unit,
    onToggleGroove: () -> Unit,
    currentBpm: Float,
    onBpmChange: (Float) -> Unit,
    currentBeat: Int,
    currentSubdivision: Int,
    activeLoopIndex: Int,
    onSelectLoopIndex: (Int) -> Unit,
    completedReps: Int,
    isDrillCompleted: Boolean,
    showDrillNotesExpanded: Boolean,
    onToggleDrillNotes: () -> Unit,
    onAddManualRep: () -> Unit,
    onHearPattern: (FretboardState, StrumPattern) -> Unit,
    onArpeggioPreview: (FretboardState) -> Unit,
    onTapString: (Int, Int, String) -> Unit
) {
    val displayedFretboard: FretboardState? = when (slide.slideType) {
        SlideType.TRANSITION -> {
            if (showingSecondaryChord && slide.secondaryFretboardState != null) {
                slide.secondaryFretboardState
            } else {
                slide.fretboardState
            }
        }
        SlideType.PRACTICE_DRILL -> {
            slide.chordLoop.getOrNull(activeLoopIndex) ?: slide.fretboardState
        }
        else -> slide.fretboardState
    }

    val isPracticeDrill = slide.slideType == SlideType.PRACTICE_DRILL

    if (isLandscapeSplit && displayedFretboard != null) {
        // TRUE LANDSCAPE STUDIO SPLIT VIEW (Left: Big Fretboard + Strum Strip; Right: Controls & Coaching)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InteractiveFretboard(
                    state = displayedFretboard,
                    showNoteNames = showNoteNames,
                    onToggleNoteNames = onToggleNoteNames,
                    fullNeckMode = fullNeckMode,
                    onToggleFullNeck = onToggleFullNeck,
                    leftHanded = leftHandedMode,
                    highlightedString = highlightedString,
                    compact = true,
                    onStringTap = onTapString
                )

                if (slide.slideType == SlideType.CHORD_SHAPE || isPracticeDrill || slide.strumPattern != null) {
                    val activePattern = slide.strumPattern ?: strumPattern
                    StrummingPatternStrip(
                        pattern = activePattern,
                        activeSubdivision = currentSubdivision,
                        isPlaying = isGroovePlaying && !isCountingIn,
                        onHearPattern = { onHearPattern(displayedFretboard, activePattern) }
                    )
                }

                PromotedPluckOneByOneButton(
                    chordSymbol = displayedFretboard.chordSymbol,
                    onClick = { onArpeggioPreview(displayedFretboard) }
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlideHeadlineBlock(slide = slide, compact = true)

                if (slide.slideType == SlideType.TRANSITION &&
                    slide.fretboardState != null &&
                    slide.secondaryFretboardState != null
                ) {
                    TransitionControlsBlock(
                        first = slide.fretboardState,
                        second = slide.secondaryFretboardState,
                        showingSecondary = showingSecondaryChord,
                        isAutoLoopPlaying = isTransitionLoopPlaying,
                        isCountingIn = isCountingIn,
                        countInBeat = countInBeat,
                        currentBeat = currentBeat,
                        onSelectSecondary = onSelectSecondaryChord,
                        onToggleAutoLoop = onToggleTransitionLoop
                    )
                }

                if (isPracticeDrill && slide.chordLoop.isNotEmpty()) {
                    PracticeDrillControlPanel(
                        lesson = lesson,
                        chordLoop = slide.chordLoop,
                        activeLoopIndex = activeLoopIndex,
                        currentBeat = currentBeat,
                        bpm = currentBpm,
                        isPlaying = isGroovePlaying,
                        isCountingIn = isCountingIn,
                        countInBeat = countInBeat,
                        playGuideGuitar = playGuideGuitar,
                        onToggleGuideGuitar = onToggleGuideGuitar,
                        completedReps = completedReps,
                        targetReps = slide.targetReps ?: 4,
                        isDrillCompleted = isDrillCompleted,
                        onSelectChordIndex = onSelectLoopIndex,
                        onTogglePlay = onToggleGroove,
                        onBpmChange = onBpmChange,
                        onAddManualRep = onAddManualRep
                    )
                }

                InstructionAndTipCards(slide = slide)
            }
        }
    } else {
        // PORTRAIT ERGONOMIC LAYOUT (Zero-scroll tuned on Practice Drills!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = if (isPracticeDrill) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (isPracticeDrill) 10.dp else 12.dp)
        ) {
            SlideHeadlineBlock(slide = slide, compact = isPracticeDrill)

            // Transition A <-> B Switcher + Hands-Free Auto-Loop
            if (slide.slideType == SlideType.TRANSITION &&
                slide.fretboardState != null &&
                slide.secondaryFretboardState != null
            ) {
                TransitionControlsBlock(
                    first = slide.fretboardState,
                    second = slide.secondaryFretboardState,
                    showingSecondary = showingSecondaryChord,
                    isAutoLoopPlaying = isTransitionLoopPlaying,
                    isCountingIn = isCountingIn,
                    countInBeat = countInBeat,
                    currentBeat = currentBeat,
                    onSelectSecondary = onSelectSecondaryChord,
                    onToggleAutoLoop = onToggleTransitionLoop
                )
            }

            // Compact Practice Drill Bar (kept sleek so Fretboard stays 100% visible without scrolling!)
            if (isPracticeDrill && slide.chordLoop.isNotEmpty()) {
                PracticeDrillControlPanel(
                    lesson = lesson,
                    chordLoop = slide.chordLoop,
                    activeLoopIndex = activeLoopIndex,
                    currentBeat = currentBeat,
                    bpm = currentBpm,
                    isPlaying = isGroovePlaying,
                    isCountingIn = isCountingIn,
                    countInBeat = countInBeat,
                    playGuideGuitar = playGuideGuitar,
                    onToggleGuideGuitar = onToggleGuideGuitar,
                    completedReps = completedReps,
                    targetReps = slide.targetReps ?: 4,
                    isDrillCompleted = isDrillCompleted,
                    onSelectChordIndex = onSelectLoopIndex,
                    onTogglePlay = onToggleGroove,
                    onBpmChange = onBpmChange,
                    onAddManualRep = onAddManualRep
                )
            }

            // Interactive Horizontal Fretboard
            if (displayedFretboard != null) {
                InteractiveFretboard(
                    state = displayedFretboard,
                    showNoteNames = showNoteNames,
                    onToggleNoteNames = onToggleNoteNames,
                    fullNeckMode = fullNeckMode,
                    onToggleFullNeck = onToggleFullNeck,
                    leftHanded = leftHandedMode,
                    highlightedString = highlightedString,
                    compact = isPracticeDrill,
                    onStringTap = onTapString
                )

                // Strumming Pattern Strip on Chord Shape & Practice Drill slides
                if (slide.slideType == SlideType.CHORD_SHAPE || isPracticeDrill || slide.strumPattern != null) {
                    val activePattern = slide.strumPattern ?: strumPattern
                    StrummingPatternStrip(
                        pattern = activePattern,
                        activeSubdivision = currentSubdivision,
                        isPlaying = isGroovePlaying && !isCountingIn,
                        onHearPattern = { onHearPattern(displayedFretboard, activePattern) }
                    )
                }

                // Promoted 48dp Guitar-Friendly "Pluck 1-by-1" button on non-drill slides
                if (!isPracticeDrill) {
                    PromotedPluckOneByOneButton(
                        chordSymbol = displayedFretboard.chordSymbol,
                        onClick = { onArpeggioPreview(displayedFretboard) }
                    )
                }
            }

            // On Practice Drills, collapse Instructions/Tip behind a 1-tap toggle so everything fits on 1 screen!
            if (isPracticeDrill) {
                Surface(
                    onClick = onToggleDrillNotes,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = FretFlowColors.Surface,
                    border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showDrillNotesExpanded) "Hide Drill Instructions & Tip" else "Show Drill Instructions & Tip",
                            style = MaterialTheme.typography.labelLarge,
                            color = FretFlowColors.TextSecondary
                        )
                        Icon(
                            imageVector = if (showDrillNotesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = FretFlowColors.TextSecondary
                        )
                    }
                }
                AnimatedVisibility(visible = showDrillNotesExpanded) {
                    InstructionAndTipCards(slide = slide)
                }
            } else {
                InstructionAndTipCards(slide = slide)
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SlideHeadlineBlock(slide: LessonSlide, compact: Boolean) {
    val typeLabel = when (slide.slideType) {
        SlideType.CONCEPT -> "CORE IDEA"
        SlideType.CHORD_SHAPE -> "CHORD SHAPE"
        SlideType.TRANSITION -> "CHORD TRANSITION"
        SlideType.PRACTICE_DRILL -> "DAILY PRACTICE DRILL"
    }
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
        if (!compact) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = FretFlowColors.SurfaceElevated
            ) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = FretFlowColors.AccentAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Text(
            text = slide.headline,
            style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
            color = FretFlowColors.TextPrimary
        )
    }
}

@Composable
private fun PromotedPluckOneByOneButton(
    chordSymbol: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        border = BorderStroke(1.2.dp, FretFlowColors.AccentSky.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = FretFlowColors.AccentSkyContainer.copy(alpha = 0.25f),
            contentColor = FretFlowColors.AccentSky
        )
    ) {
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Pluck $chordSymbol String-by-String (Check Buzz)",
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun TransitionControlsBlock(
    first: FretboardState,
    second: FretboardState,
    showingSecondary: Boolean,
    isAutoLoopPlaying: Boolean,
    isCountingIn: Boolean,
    countInBeat: Int,
    currentBeat: Int,
    onSelectSecondary: (Boolean) -> Unit,
    onToggleAutoLoop: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransitionChordToggleButton(
                symbol = first.chordSymbol,
                name = "From: ${first.chordName}",
                selected = !showingSecondary,
                onClick = { onSelectSecondary(false) },
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Switch chord preview",
                tint = FretFlowColors.AccentAmber,
                modifier = Modifier.size(24.dp)
            )
            TransitionChordToggleButton(
                symbol = second.chordSymbol,
                name = "To: ${second.chordName}",
                selected = showingSecondary,
                onClick = { onSelectSecondary(true) },
                modifier = Modifier.weight(1f)
            )
        }

        // Hands-Free Auto-Switch Button (keeps both hands on the guitar!)
        Button(
            onClick = onToggleAutoLoop,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isAutoLoopPlaying) FretFlowColors.AccentCoral else FretFlowColors.AccentEmeraldContainer,
                contentColor = if (isAutoLoopPlaying) Color(0xFF1A070B) else FretFlowColors.AccentEmerald
            )
        ) {
            Icon(
                imageVector = if (isAutoLoopPlaying) Icons.Rounded.Pause else Icons.Rounded.Loop,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isAutoLoopPlaying && isCountingIn -> "Hands-Free Switch: Count-In $countInBeat..."
                    isAutoLoopPlaying -> "Stop Auto-Switch (Beat $currentBeat of 4)"
                    else -> "Hands-Free Auto-Switch (${first.chordSymbol} ↔ ${second.chordSymbol})"
                },
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun InstructionAndTipCards(slide: LessonSlide) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = FretFlowColors.Surface,
            border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
        ) {
            Text(
                text = slide.instructionText,
                style = MaterialTheme.typography.bodyLarge,
                color = FretFlowColors.TextPrimary,
                modifier = Modifier.padding(14.dp)
            )
        }

        if (!slide.coachTip.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = FretFlowColors.AccentEmeraldContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, FretFlowColors.AccentEmerald.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = FretFlowColors.AccentEmerald,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Coach Tip",
                            style = MaterialTheme.typography.labelLarge,
                            color = FretFlowColors.AccentEmerald
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = slide.coachTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FretFlowColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransitionChordToggleButton(
    symbol: String,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) FretFlowColors.AccentAmberContainer else FretFlowColors.SurfaceElevated,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) FretFlowColors.AccentAmber else FretFlowColors.BorderSubtle
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleLarge,
                color = if (selected) FretFlowColors.AccentAmber else FretFlowColors.TextPrimary
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = FretFlowColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PracticeDrillControlPanel(
    lesson: Lesson,
    chordLoop: List<FretboardState>,
    activeLoopIndex: Int,
    currentBeat: Int,
    bpm: Float,
    isPlaying: Boolean,
    isCountingIn: Boolean,
    countInBeat: Int,
    playGuideGuitar: Boolean,
    onToggleGuideGuitar: (Boolean) -> Unit,
    completedReps: Int,
    targetReps: Int,
    isDrillCompleted: Boolean,
    onSelectChordIndex: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onBpmChange: (Float) -> Unit,
    onAddManualRep: () -> Unit
) {
    val beatsPerBar = lesson.backingTrackConfig.beatsPerChord

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = FretFlowColors.Surface,
        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Chord Sequence Bar (tappable to jump to any chord in the groove)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chordLoop.forEachIndexed { idx, chord ->
                    val isCurrent = idx == activeLoopIndex
                    Surface(
                        onClick = { onSelectChordIndex(idx) },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) FretFlowColors.AccentAmber else FretFlowColors.SurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) FretFlowColors.AccentAmber else FretFlowColors.BorderSubtle
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = chord.chordSymbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCurrent) Color(0xFF181205) else FretFlowColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // 4-Beat Visual Pulse + Count-In + Compact Guitar/Drums Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCountingIn) {
                        "Count-In: $countInBeat..."
                    } else {
                        "${bpm.roundToInt()} BPM"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCountingIn) FretFlowColors.AccentAmber else FretFlowColors.TextPrimary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (beat in 1..beatsPerBar) {
                        val isActive = isPlaying && beat == currentBeat
                        Box(
                            modifier = Modifier
                                .size(if (isActive) 22.dp else 18.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isActive && isCountingIn -> FretFlowColors.AccentCoral
                                        isActive && beat == 1 -> FretFlowColors.AccentAmber
                                        isActive -> FretFlowColors.AccentSky
                                        else -> FretFlowColors.SurfaceHighlight
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = beat.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActive) Color(0xFF0A0E14) else FretFlowColors.TextSecondary
                            )
                        }
                    }
                }

                FilterChip(
                    selected = playGuideGuitar,
                    onClick = { onToggleGuideGuitar(!playGuideGuitar) },
                    label = {
                        Text(
                            text = if (playGuideGuitar) "Gtr+Drums" else "Drums Only",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FretFlowColors.AccentAmberContainer,
                        selectedLabelColor = FretFlowColors.AccentAmber,
                        containerColor = FretFlowColors.SurfaceElevated,
                        labelColor = FretFlowColors.AccentSky
                    )
                )
            }

            // Compact Tempo Slider
            Slider(
                value = bpm,
                onValueChange = onBpmChange,
                valueRange = lesson.backingTrackConfig.minBpm.toFloat()..lesson.backingTrackConfig.maxBpm.toFloat(),
                modifier = Modifier.height(28.dp),
                colors = SliderDefaults.colors(
                    thumbColor = FretFlowColors.AccentAmber,
                    activeTrackColor = FretFlowColors.AccentAmber,
                    inactiveTrackColor = FretFlowColors.SurfaceHighlight
                )
            )

            // Play/Pause Groove + Rep Counter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) FretFlowColors.AccentCoral else FretFlowColors.AccentEmerald,
                        contentColor = Color(0xFF07130E)
                    )
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlaying) "Stop Groove" else "Start Groove",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onAddManualRep,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(
                        1.2.dp,
                        if (isDrillCompleted || completedReps >= targetReps) {
                            FretFlowColors.AccentEmerald
                        } else {
                            FretFlowColors.BorderSubtle
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (isDrillCompleted || completedReps >= targetReps) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Add
                        },
                        contentDescription = null,
                        tint = if (isDrillCompleted || completedReps >= targetReps) {
                            FretFlowColors.AccentEmerald
                        } else {
                            FretFlowColors.TextPrimary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reps $completedReps/$targetReps",
                        style = MaterialTheme.typography.labelLarge,
                        color = FretFlowColors.TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Oversized, high-contrast bottom dock built so a guitarist can tap cleanly
 * with a single free finger without precision aiming.
 */
@Composable
private fun GuitarFriendlyBottomControls(
    currentIndex: Int,
    totalSlides: Int,
    hasDemoChord: Boolean,
    isPlayingDemo: Boolean,
    demoLabel: String,
    onPrevious: () -> Unit,
    onPlayDemo: () -> Unit,
    onNextOrQuiz: () -> Unit
) {
    val isFirst = currentIndex == 0
    val isLast = currentIndex >= totalSlides - 1

    Surface(
        color = FretFlowColors.Surface,
        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = !isFirst,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (isFirst) FretFlowColors.BorderSubtle.copy(alpha = 0.35f) else FretFlowColors.BorderSubtle
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Previous slide",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Prev",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Button(
                onClick = onPlayDemo,
                enabled = hasDemoChord,
                modifier = Modifier
                    .weight(1.35f)
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlayingDemo) FretFlowColors.AccentSky else FretFlowColors.SurfaceHighlight,
                    contentColor = if (isPlayingDemo) Color(0xFF041C2B) else FretFlowColors.TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isPlayingDemo) "Playing..." else demoLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Button(
                onClick = onNextOrQuiz,
                modifier = Modifier
                    .weight(1.05f)
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLast) FretFlowColors.AccentEmerald else FretFlowColors.AccentAmber,
                    contentColor = Color(0xFF141004)
                )
            ) {
                Text(
                    text = if (isLast) "Quiz" else "Next",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isLast) Icons.Rounded.Quiz else Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1117, widthDp = 412, heightDp = 860)
@Composable
fun LessonPlayerPreview() {
    FretFlowTheme {
        LessonPlayerScreen(
            lesson = SeedCurriculumRepository.lessons[1],
            initialShowNoteNames = false,
            leftHandedMode = false,
            isDrillCompleted = false,
            audioVisualState = AudioPlaybackVisualState(),
            grooveState = GroovePlaybackState(),
            onBack = {},
            onOpenQuiz = {},
            onPlayChordDemo = { _, _ -> },
            onPlayStrumPatternDemo = { _, _, _ -> },
            onPlayTransitionDemo = { _, _, _ -> },
            onTapString = { _, _, _ -> },
            onStartGroove = { _, _, _, _, _, _ -> },
            onUpdateGrooveBpm = {},
            onSetGrooveGuideGuitar = {},
            onSelectGrooveChord = {},
            onStopGroove = {},
            onDrillCompleted = {},
            onPublishTvState = {}
        )
    }
}
