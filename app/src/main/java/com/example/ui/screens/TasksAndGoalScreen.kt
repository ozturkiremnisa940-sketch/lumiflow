package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.TaskFilter
import com.example.ui.components.DailyGoalDashboardCard
import com.example.ui.components.EditableTodoListCard
import com.example.ui.components.LumiSectionHeroHeader
import com.example.viewmodel.LumiUiState

@Composable
fun TasksAndGoalScreen(
    uiState: LumiUiState,
    onUpdateDailyGoalHours: (Float) -> Unit,
    onSelectTaskFilter: (TaskFilter) -> Unit,
    onAddMiniTask: (String) -> Unit,
    onToggleMiniTask: (Long, Boolean) -> Unit,
    onEditMiniTask: (Long, String) -> Unit,
    onDeleteMiniTask: (Long) -> Unit,
    onClearCompletedTasks: () -> Unit,
    onSetTaskAsGoal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCount = uiState.miniTasks.count { !it.isCompleted }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LumiSectionHeroHeader(
                title = "✅ Görevler & Hedef",
                subtitle = "Bugünkü çalışma hedefini takip et ve mini görevlerini odağa aktar.",
                badgeEmoji = "📌",
                badgeText = "$activeCount aktif"
            )
        }

        item {
            DailyGoalDashboardCard(
                uiState = uiState,
                onUpdateDailyGoalHours = onUpdateDailyGoalHours
            )
        }

        item {
            EditableTodoListCard(
                tasks = uiState.miniTasks,
                activeFilter = uiState.taskFilter,
                onSelectFilter = onSelectTaskFilter,
                onAddTask = onAddMiniTask,
                onToggleTask = onToggleMiniTask,
                onEditTask = onEditMiniTask,
                onDeleteTask = onDeleteMiniTask,
                onClearCompleted = onClearCompletedTasks,
                onSetTaskAsGoal = onSetTaskAsGoal
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
