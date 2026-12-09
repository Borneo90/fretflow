package com.fretflow.guitar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fretflow.guitar.cast.SecondaryTvDisplayManager
import com.fretflow.guitar.ui.screens.FlashcardQuizScreen
import com.fretflow.guitar.ui.screens.HomeScreen
import com.fretflow.guitar.ui.screens.LessonPlayerScreen
import com.fretflow.guitar.ui.screens.TvDisplayDialog
import com.fretflow.guitar.ui.theme.FretFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FretFlowTheme {
                FretFlowApp()
            }
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val LESSON = "lesson/{lessonId}"
    const val QUIZ = "quiz/{lessonId}"

    fun lesson(lessonId: String) = "lesson/$lessonId"
    fun quiz(lessonId: String) = "quiz/$lessonId"
}

@Composable
fun FretFlowApp(viewModel: FretFlowViewModel = viewModel()) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val audioVisual by viewModel.audioVisualState.collectAsStateWithLifecycle()
    val grooveState by viewModel.grooveState.collectAsStateWithLifecycle()
    val tvState by viewModel.tvPresentationState.collectAsStateWithLifecycle()

    var showTvDialog by remember { mutableStateOf(false) }

    // Phase 3A: Automatic HDMI / LG Screen Share Secondary Display Manager
    val secondaryDisplayManager = remember(context) {
        SecondaryTvDisplayManager(context) { connected ->
            viewModel.setSecondaryDisplayConnected(connected)
        }
    }
    DisposableEffect(secondaryDisplayManager) {
        secondaryDisplayManager.start()
        onDispose { secondaryDisplayManager.stop() }
    }
    LaunchedEffect(tvState) {
        secondaryDisplayManager.updateState(tvState)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                lessons = viewModel.lessons,
                progress = progress,
                isTvConnected = tvState.isConnectedToTv,
                onOpenTvDisplay = { showTvDialog = true },
                onOpenLesson = { lessonId ->
                    viewModel.stopAudioPreview()
                    navController.navigate(Routes.lesson(lessonId))
                },
                onOpenQuiz = { lessonId ->
                    viewModel.stopAudioPreview()
                    navController.navigate(Routes.quiz(lessonId))
                },
                onToggleDeveloperMode = viewModel::setDeveloperMode,
                onToggleLeftHanded = viewModel::setLeftHandedMode,
                onToggleDefaultNotes = viewModel::setShowNoteNamesDefault,
                onResetProgress = viewModel::resetAllProgress
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId").orEmpty()
            val lesson = viewModel.getLesson(lessonId)
            if (lesson != null) {
                LessonPlayerScreen(
                    lesson = lesson,
                    initialShowNoteNames = progress.showNoteNamesDefault,
                    leftHandedMode = progress.leftHandedMode,
                    isDrillCompleted = lesson.id in progress.completedDrillLessonIds,
                    audioVisualState = audioVisual,
                    grooveState = grooveState,
                    isTvConnected = tvState.isConnectedToTv,
                    onOpenTvDisplay = { showTvDialog = true },
                    onBack = {
                        viewModel.stopAudioPreview()
                        navController.popBackStack()
                    },
                    onOpenQuiz = {
                        viewModel.stopAudioPreview()
                        navController.navigate(Routes.quiz(lesson.id))
                    },
                    onPlayChordDemo = viewModel::playChordDemo,
                    onPlayStrumPatternDemo = viewModel::playStrumPatternDemo,
                    onPlayTransitionDemo = viewModel::playTransitionDemo,
                    onTapString = viewModel::playSingleString,
                    onStartGroove = viewModel::startGroove,
                    onUpdateGrooveBpm = viewModel::updateGrooveBpm,
                    onSetGrooveGuideGuitar = viewModel::setGrooveGuideGuitar,
                    onSelectGrooveChord = viewModel::selectGrooveChordIndex,
                    onStopGroove = viewModel::stopGroove,
                    onDrillCompleted = { viewModel.markDrillCompleted(lesson.id) },
                    onPublishTvState = viewModel::publishTvPresentation
                )
            }
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId").orEmpty()
            val lesson = viewModel.getLesson(lessonId)
            if (lesson != null) {
                FlashcardQuizScreen(
                    lesson = lesson,
                    leftHandedMode = progress.leftHandedMode,
                    audioVisualState = audioVisual,
                    onBack = {
                        viewModel.stopAudioPreview()
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    },
                    onBackToLesson = {
                        viewModel.stopAudioPreview()
                        navController.navigate(Routes.lesson(lesson.id)) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onPlayChordDemo = viewModel::playChordDemo,
                    onTapString = viewModel::playSingleString,
                    onCardRated = viewModel::rateQuizCard,
                    onQuizMastered = { viewModel.markLessonMastered(lesson.id) }
                )
            }
        }
    }

    if (showTvDialog) {
        TvDisplayDialog(
            tvState = tvState,
            onToggleWifiTvServer = viewModel::setWifiTvServerEnabled,
            onToggleRouteAudioToTv = viewModel::setRouteAudioToTv,
            onDismiss = { showTvDialog = false }
        )
    }
}
