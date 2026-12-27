package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RhythmMode
import com.example.ui.components.FocusFullScreenOverlay
import com.example.ui.components.LumiBottomNavigationBar
import com.example.ui.components.LumiNavigationRail
import com.example.ui.components.LumiSplashOverlay
import com.example.ui.components.MicroBreakFullScreenOverlay
import com.example.ui.components.QuickEyeRest2020Dialog
import com.example.ui.components.SessionRewardDialog
import com.example.ui.screens.BreaksScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TasksAndGoalScreen
import com.example.ui.screens.TrendsAndBadgesScreen
import com.example.ui.theme.LocalLumiColors
import com.example.ui.theme.LumiFlowTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.LumiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumiFlowTheme {
                LumiFlowApp()
            }
        }
    }
}

@Composable
fun LumiFlowApp(
    viewModel: LumiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lumiColors = LocalLumiColors.current
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    // Back from any secondary section returns cleanly to Home (Mascot Centerpiece)
    BackHandler(
        enabled = uiState.activeTab != AppTab.HOME &&
            uiState.activeMicroBreak == null &&
            !uiState.isFocusFullScreen &&
            !showLaunchSplash
    ) {
        viewModel.selectTab(AppTab.HOME)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(lumiColors.screenBackgroundGradient)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 740.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isWideScreen) {
                        LumiBottomNavigationBar(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        LumiNavigationRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier.widthIn(max = if (isWideScreen) 1000.dp else 640.dp)

                        Crossfade(
                            targetState = uiState.activeTab,
                            animationSpec = tween(durationMillis = 220),
                            label = "main_section_crossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onSelectTimeSlot = viewModel::selectTimeSlot,
                                    onNavigateTab = viewModel::selectTab,
                                    onSelectAnimal = viewModel::selectAnimal,
                                    onUpdatePetName = viewModel::updatePetName,
                                    onSelectHomeTheme = viewModel::selectHomeTheme,
                                    onToggleHomeDecor = viewModel::toggleHomeDecorItem,
                                    onPetLumi = viewModel::petLumi,
                                    onToggleMiniPlay = viewModel::toggleMiniPlayMode,
                                    onCatchPlayStar = viewModel::catchPlayStar,
                                    onSpinLumi = viewModel::spinLumi,
                                    onSelectMood = viewModel::previewLumiMood,
                                    onFeedLumi = viewModel::feedLumi,
                                    modifier = contentModifier
                                )

                                AppTab.FOCUS -> FocusScreen(
                                    uiState = uiState,
                                    isWideScreen = isWideScreen,
                                    onSelectTimeSlot = viewModel::selectTimeSlot,
                                    onSelectEnergy = viewModel::selectEnergy,
                                    onSelectFocus = viewModel::selectFocus,
                                    onSubmitCheckIn = viewModel::submitCheckIn,
                                    onToggleGentleTask = viewModel::toggleGentlePresetTask,
                                    onSelectRhythmMode = viewModel::selectRhythmMode,
                                    onSetCustomMinutes = viewModel::setCustomFocusMinutes,
                                    onUpdateFocusGoal = viewModel::updateFocusGoal,
                                    onToggleTimer = viewModel::toggleFocusTimer,
                                    onResetTimer = viewModel::resetFocusTimer,
                                    onOpenFocusFullScreen = { viewModel.setFocusFullScreen(true) },
                                    onCompleteSession = viewModel::finishFocusSessionWithMinutes,
                                    onStartQuickEyeRest = viewModel::startQuickEyeRest2020,
                                    modifier = contentModifier
                                )

                                AppTab.BREAKS -> BreaksScreen(
                                    uiState = uiState,
                                    onStartMicroBreak = viewModel::startMicroBreak,
                                    onStartQuickEyeRest = viewModel::startQuickEyeRest2020,
                                    onSwitchToGentleMode = {
                                        viewModel.selectRhythmMode(RhythmMode.GENTLE)
                                        viewModel.selectTab(AppTab.FOCUS)
                                    },
                                    modifier = contentModifier
                                )

                                AppTab.TASKS -> TasksAndGoalScreen(
                                    uiState = uiState,
                                    onUpdateDailyGoalHours = viewModel::updateDailyGoalHours,
                                    onSelectTaskFilter = viewModel::setTaskFilter,
                                    onAddMiniTask = viewModel::addMiniTask,
                                    onToggleMiniTask = viewModel::toggleMiniTask,
                                    onEditMiniTask = viewModel::editMiniTask,
                                    onDeleteMiniTask = viewModel::deleteMiniTask,
                                    onClearCompletedTasks = viewModel::clearCompletedMiniTasks,
                                    onSetTaskAsGoal = viewModel::setTaskAsFocusGoal,
                                    modifier = contentModifier
                                )

                                AppTab.TRENDS -> TrendsAndBadgesScreen(
                                    uiState = uiState,
                                    onCopyCsv = {
                                        copyCsvToClipboard(context, uiState.weeklyCsv)
                                        viewModel.showSnackbar(context.getString(R.string.csv_copied))
                                    },
                                    onShareCsv = {
                                        shareCsvText(context, uiState.weeklyCsv)
                                    },
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Focus Studio Overlay
        if (uiState.isFocusFullScreen) {
            FocusFullScreenOverlay(
                uiState = uiState,
                onToggleTimer = viewModel::toggleFocusTimer,
                onStartQuickEyeRest = viewModel::startQuickEyeRest2020,
                onFinishNow = { viewModel.finishFocusSessionWithMinutes(uiState.activeFocusMinutes) },
                onExitFullScreen = { viewModel.setFocusFullScreen(false) }
            )
        }

        // Full-Screen Guided Break Studio Overlay
        uiState.activeMicroBreak?.let { activeBreak ->
            MicroBreakFullScreenOverlay(
                state = activeBreak,
                animal = uiState.mascotAnimal,
                petName = uiState.petName,
                onTogglePause = viewModel::toggleMicroBreakPause,
                onFinishNow = viewModel::finishMicroBreakNow,
                onSelectReturnEase = viewModel::submitMicroBreakReturnEase,
                onCancel = viewModel::cancelMicroBreak
            )
        }

        // Quick 20-20-20 Eye Rest modal
        uiState.quickEyeRestRemainingSeconds?.let { rem ->
            QuickEyeRest2020Dialog(
                animal = uiState.mascotAnimal,
                petName = uiState.petName,
                remainingSeconds = rem,
                onCompleteEarly = viewModel::completeQuickEyeRestEarly,
                onCancel = viewModel::cancelQuickEyeRest2020
            )
        }

        // Focus Session Completion Reward celebration modal
        uiState.lastRewardResult?.let { reward ->
            SessionRewardDialog(
                animal = uiState.mascotAnimal,
                petName = uiState.petName,
                reward = reward,
                onDismiss = viewModel::dismissRewardResult
            )
        }

        // Welcoming launch splash artwork overlay
        LumiSplashOverlay(
            visible = showLaunchSplash,
            onFinished = { showLaunchSplash = false }
        )
    }
}

private fun copyCsvToClipboard(context: Context, csvText: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val clip = ClipData.newPlainText("LumiFlow Haftalık CSV", csvText)
    clipboard.setPrimaryClip(clip)
}

private fun shareCsvText(context: Context, csvText: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.csv_share_title))
        putExtra(Intent.EXTRA_TEXT, csvText)
    }
    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.csv_share_title)))
}
