package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.curriculum.CurriculumCatalog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CodeLabScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotionLessonScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PathsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.theme.AetherTutorTheme
import com.example.ui.viewmodel.MainDestination
import com.example.ui.viewmodel.TutorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TutorViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            AetherTutorTheme(
                themeMode = state.preferences.themeMode,
                fontScaleMultiplier = state.preferences.fontScaleMultiplier,
                reducedMotion = state.preferences.reducedMotion
            ) {
                AetherAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AetherAppRoot(viewModel: TutorViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(MainDestination.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // 1. Standalone / Tool-triggered Code Lab modal
    if (state.codeLab.isOpen) {
        CodeLabScreen(
            codeLab = state.codeLab,
            isCloudAiConnected = state.isCloudAiConnected,
            onClose = viewModel::closeCodeLab,
            onOpenApiSettings = {
                viewModel.closeCodeLab()
                currentTab = MainDestination.PROFILE
            },
            onCodeChange = viewModel::updateCodeLabCode,
            onLanguageChange = viewModel::updateCodeLabLanguage,
            onRun = viewModel::runCodeLab,
            onReview = viewModel::reviewCodeLabWithMentor
        )
        return
    }

    // 2. Onboarding Gate when profile is not completed yet
    val profile = state.profile
    if (profile == null || !profile.onboardingCompleted) {
        OnboardingScreen(
            isCloudAiConnected = state.isCloudAiConnected,
            onFinishOnboarding = { name, goal, courseId, style, pace, dailyMinutes, score, apiKey ->
                viewModel.completeOnboarding(
                    displayName = name,
                    primaryGoal = goal,
                    focusCourseId = courseId,
                    learningStyle = style,
                    pace = pace,
                    dailyGoalMinutes = dailyMinutes,
                    diagnosticScore = score,
                    geminiApiKey = apiKey
                )
            }
        )
        return
    }

    // 3. Active Notion Lesson Overlay
    val activeNotion = state.activeNotionId?.let { CurriculumCatalog.getNotion(it) }
    if (activeNotion != null) {
        NotionLessonScreen(
            notion = activeNotion,
            state = state,
            onBack = viewModel::closeNotion,
            onOpenApiSettings = {
                viewModel.closeNotion()
                currentTab = MainDestination.PROFILE
            },
            onToggleFavorite = { viewModel.toggleFavorite(activeNotion.id) },
            onToggleReview = { viewModel.toggleMarkedForReview(activeNotion.id) },
            onToggleFocusMode = { viewModel.setFocusMode(!state.preferences.focusModeEnabled) },
            onSimplifyWithSmartUi = { viewModel.triggerSmartUiSimplify(activeNotion.id) },
            onUndoSmartUi = viewModel::resetSmartUi,
            onOpenInCodeLab = viewModel::openCodeLab,
            onUpdateExerciseCode = viewModel::updateExerciseCode,
            onRevealHint = viewModel::revealNextHint,
            onSubmitExercise = { ex -> viewModel.submitExercise(activeNotion.id, ex) },
            onSubmitQuiz = { q, idx -> viewModel.submitQuizAnswer(activeNotion.id, q, idx) },
            onSaveNote = { content, id -> viewModel.saveNoteForNotion(activeNotion.id, content, id) },
            onAskMentorAboutNotion = {
                viewModel.closeNotion()
                currentTab = MainDestination.CHAT
                viewModel.sendChatMessage("Peux-tu m'aider sur la notion ${activeNotion.title} ?")
            }
        )
        return
    }

    // 4. Adaptive Main Shell (NavigationBar on Compact, NavigationRail on Medium/Expanded)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = iconForDestination(dest, selected),
                                        contentDescription = dest.labelFr
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.labelFr,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 0.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentTab != MainDestination.CHAT) {
                    FloatingActionButton(
                        onClick = { currentTab = MainDestination.CHAT },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_mentor_chat")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Ouvrir le mentor"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = iconForDestination(dest, selected),
                                        contentDescription = dest.labelFr
                                    )
                                },
                                label = { Text(dest.labelFr) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        MainDestination.HOME -> HomeScreen(
                            state = state,
                            onOpenNotion = { viewModel.openNotion(it) },
                            onOpenChat = { currentTab = MainDestination.CHAT },
                            onOpenCodeLab = { lang -> viewModel.openCodeLab(lang) },
                            onOpenApiSettings = { currentTab = MainDestination.PROFILE }
                        )
                        MainDestination.PATHS -> PathsScreen(
                            state = state,
                            onOpenNotion = { viewModel.openNotion(it) },
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                        MainDestination.PROJECTS -> ProjectsScreen(
                            state = state,
                            onProposeProject = viewModel::proposeProject,
                            onUpdateProjectCode = viewModel::updateProjectCode,
                            onToggleChecklist = viewModel::toggleProjectChecklist,
                            onReviewProject = viewModel::reviewProject,
                            onDeleteProject = viewModel::deleteProject,
                            onOpenInCodeLab = viewModel::openCodeLab,
                            onOpenApiSettings = { currentTab = MainDestination.PROFILE }
                        )
                        MainDestination.CHAT -> ChatScreen(
                            state = state,
                            onSendMessage = viewModel::sendChatMessage,
                            onTogglePin = viewModel::togglePinChatMessage,
                            onOpenApiSettings = { currentTab = MainDestination.PROFILE }
                        )
                        MainDestination.PROFILE -> ProfileSettingsScreen(
                            state = state,
                            onSaveGeminiApiKey = viewModel::saveGeminiApiKey,
                            onClearGeminiApiKey = viewModel::clearGeminiApiKey,
                            onTestGeminiApiKey = viewModel::testAndSaveGeminiApiKey,
                            onSelectGeminiModel = viewModel::setGeminiModelId,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetFontScale = viewModel::setFontScale,
                            onSetReducedMotion = viewModel::setReducedMotion,
                            onSetAiProactivity = viewModel::setAiProactivityHigh,
                            onClearChat = viewModel::clearChatHistory,
                            onResetAllData = viewModel::resetAllData
                        )
                    }
                }
            }
        }
    }
}

private fun iconForDestination(dest: MainDestination, selected: Boolean): ImageVector {
    return when (dest) {
        MainDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainDestination.PATHS -> if (selected) Icons.Filled.Map else Icons.Outlined.Map
        MainDestination.PROJECTS -> if (selected) Icons.Filled.FolderCopy else Icons.Outlined.FolderCopy
        MainDestination.CHAT -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        MainDestination.PROFILE -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
}
