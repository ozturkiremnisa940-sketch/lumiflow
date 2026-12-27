package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.RhythmMode
import com.example.model.TimeSlot
import com.example.ui.components.DailyCheckInSectionCard
import com.example.ui.components.FocusTimerSectionCard
import com.example.ui.components.LumiSectionHeroHeader
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.LumiUiState

private enum class FocusSubTab { TIMER, CHECK_IN }

@Composable
fun FocusScreen(
    uiState: LumiUiState,
    isWideScreen: Boolean,
    onSelectTimeSlot: (TimeSlot) -> Unit,
    onSelectEnergy: (Int) -> Unit,
    onSelectFocus: (Int) -> Unit,
    onSubmitCheckIn: () -> Unit,
    onToggleGentleTask: (Int) -> Unit,
    onSelectRhythmMode: (RhythmMode) -> Unit,
    onSetCustomMinutes: (Int) -> Unit,
    onUpdateFocusGoal: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenFocusFullScreen: () -> Unit,
    onCompleteSession: (Int) -> Unit,
    onStartQuickEyeRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    var activeSubTab by remember { mutableStateOf(FocusSubTab.TIMER) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LumiSectionHeroHeader(
                title = "⏱️ Odak Stüdyosu",
                subtitle = "Zamanlayıcını başlat veya ${uiState.petName} ile enerji check-in yap.",
                badgeEmoji = "🎯",
                badgeText = "${uiState.activeFocusMinutes} dk",
                selectedTimeSlot = uiState.selectedTimeSlot,
                onSelectTimeSlot = onSelectTimeSlot
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FocusHeaderPill(
                        text = "Bugün: ${uiState.todaySummary.focusMinutes} dk",
                        modifier = Modifier.weight(1f)
                    )
                    FocusHeaderPill(
                        text = "Oturum: ${uiState.todaySummary.completedSessions}",
                        modifier = Modifier.weight(1f)
                    )
                    FocusHeaderPill(
                        text = "👀 Göz: ${uiState.todaySummary.eyeRestCount}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isWideScreen) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FocusTimerSectionCard(
                        uiState = uiState,
                        onSelectRhythmMode = onSelectRhythmMode,
                        onSetCustomMinutes = onSetCustomMinutes,
                        onUpdateFocusGoal = onUpdateFocusGoal,
                        onToggleTimer = onToggleTimer,
                        onResetTimer = onResetTimer,
                        onOpenFullScreen = onOpenFocusFullScreen,
                        onCompleteSession = onCompleteSession,
                        onStartQuickEyeRest = onStartQuickEyeRest,
                        modifier = Modifier.weight(1f)
                    )
                    DailyCheckInSectionCard(
                        petName = uiState.petName,
                        selectedTimeSlot = uiState.selectedTimeSlot,
                        selectedEnergy = uiState.selectedEnergy,
                        selectedFocus = uiState.selectedFocus,
                        recommendedMode = uiState.lastRecommendedMode,
                        checkedGentleTasks = uiState.checkedGentleTasks,
                        onSelectEnergy = onSelectEnergy,
                        onSelectFocus = onSelectFocus,
                        onSubmitCheckIn = onSubmitCheckIn,
                        onToggleGentleTask = onToggleGentleTask,
                        onApplyRhythm = onSelectRhythmMode,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                // Clean Purple Segmented Switcher for Timer vs Check-in
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FocusSubTabButton(
                            label = "Zamanlayıcı",
                            icon = Icons.Rounded.Timer,
                            selected = activeSubTab == FocusSubTab.TIMER,
                            onClick = { activeSubTab = FocusSubTab.TIMER },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("focus_subtab_timer")
                        )
                        FocusSubTabButton(
                            label = "Enerji Check-in",
                            icon = Icons.Rounded.AutoAwesome,
                            selected = activeSubTab == FocusSubTab.CHECK_IN,
                            onClick = { activeSubTab = FocusSubTab.CHECK_IN },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("focus_subtab_checkin")
                        )
                    }
                }
            }

            item {
                when (activeSubTab) {
                    FocusSubTab.TIMER -> FocusTimerSectionCard(
                        uiState = uiState,
                        onSelectRhythmMode = onSelectRhythmMode,
                        onSetCustomMinutes = onSetCustomMinutes,
                        onUpdateFocusGoal = onUpdateFocusGoal,
                        onToggleTimer = onToggleTimer,
                        onResetTimer = onResetTimer,
                        onOpenFullScreen = onOpenFocusFullScreen,
                        onCompleteSession = onCompleteSession,
                        onStartQuickEyeRest = onStartQuickEyeRest
                    )

                    FocusSubTab.CHECK_IN -> DailyCheckInSectionCard(
                        petName = uiState.petName,
                        selectedTimeSlot = uiState.selectedTimeSlot,
                        selectedEnergy = uiState.selectedEnergy,
                        selectedFocus = uiState.selectedFocus,
                        recommendedMode = uiState.lastRecommendedMode,
                        checkedGentleTasks = uiState.checkedGentleTasks,
                        onSelectEnergy = onSelectEnergy,
                        onSelectFocus = onSelectFocus,
                        onSubmitCheckIn = onSubmitCheckIn,
                        onToggleGentleTask = onToggleGentleTask,
                        onApplyRhythm = { mode ->
                            onSelectRhythmMode(mode)
                            activeSubTab = FocusSubTab.TIMER
                        }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun FocusHeaderPill(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun FocusSubTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) lumiColors.royalPurple else Color.Transparent,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else lumiColors.mutedPlum,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else lumiColors.mutedPlum
            )
        }
    }
}
