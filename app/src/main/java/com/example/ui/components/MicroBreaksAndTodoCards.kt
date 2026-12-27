package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MiniTaskEntity
import com.example.model.MicroBreakType
import com.example.model.RhythmMode
import com.example.model.TaskFilter
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.ReturnFeedbackBanner

@Composable
fun MicroBreakCardsSection(
    petName: String,
    returnFeedbackBanner: ReturnFeedbackBanner?,
    onStartMicroBreak: (MicroBreakType) -> Unit,
    onSwitchToGentleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(visible = returnFeedbackBanner != null) {
            returnFeedbackBanner?.let { banner ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (banner.suggestGentleMode) lumiColors.mintSoft else lumiColors.softLilac,
                    border = BorderStroke(
                        1.dp,
                        if (banner.suggestGentleMode) lumiColors.mintAccent else lumiColors.deepLavender
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("return_feedback_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "$petName'nin Mola Geri Bildirimi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = banner.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (banner.suggestGentleMode) {
                            Button(
                                onClick = onSwitchToGentleMode,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = lumiColors.mintDeep
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("switch_gentle_after_hard_break")
                            ) {
                                Text("Yumuşak Moda (${RhythmMode.GENTLE.shortLabel}) Geç", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, lumiColors.softLilacBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mikro Mola Kartları",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "45–60 saniyelik nazik molalarla zihnini ve bedenini tazele.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = lumiColors.softLilac
                    ) {
                        Text(
                            text = "45–60 sn",
                            style = MaterialTheme.typography.labelSmall,
                            color = lumiColors.richLavender,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                MicroBreakType.entries.forEach { breakType ->
                    val tintBg = when (breakType) {
                        MicroBreakType.BREATHING -> lumiColors.softLilac
                        MicroBreakType.STRETCH -> lumiColors.pastelPink
                        MicroBreakType.EYE_REST -> lumiColors.mintSoft
                    }
                    Surface(
                        onClick = { onStartMicroBreak(breakType) },
                        shape = RoundedCornerShape(18.dp),
                        color = tintBg.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, tintBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("micro_break_${breakType.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = breakType.emoji, fontSize = 22.sp)
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = breakType.trTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = breakType.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${breakType.durationSeconds} sn",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = lumiColors.richLavender,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditableTodoListCard(
    tasks: List<MiniTaskEntity>,
    activeFilter: TaskFilter,
    onSelectFilter: (TaskFilter) -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onEditTask: (Long, String) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onSetTaskAsGoal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    var draft by remember { mutableStateOf("") }
    var editingTaskId by remember { mutableStateOf<Long?>(null) }
    var editingText by remember { mutableStateOf("") }

    val completedCount = tasks.count { it.isCompleted }
    val filteredTasks = remember(tasks, activeFilter) {
        when (activeFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("todo_list_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "📝 Yapılacaklar Listesi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Görev ekle, satır içi düzenle, tamamla veya doğrudan odak bloğu hedefine aktar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Counter & Clear Completed row (matches PDF!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = lumiColors.softLilac
                ) {
                    Text(
                        text = "$completedCount / ${tasks.size} tamamlandı",
                        style = MaterialTheme.typography.labelMedium,
                        color = lumiColors.richLavender,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                if (completedCount > 0) {
                    TextButton(onClick = onClearCompleted) {
                        Text("Tamamlananları Temizle")
                    }
                }
            }

            // Add new task row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Yeni görev yaz... (ör. API dokümantasyonu)", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = lumiColors.richLavender,
                        unfocusedBorderColor = lumiColors.softLilacBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mini_task_input")
                )
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddTask(draft)
                            draft = ""
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = lumiColors.royalPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("add_mini_task_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = "Ekle", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ekle")
                }
            }

            // Filter pills: Tümü / Aktif / Tamamlanan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) lumiColors.royalPurple else lumiColors.lavenderMist,
                        border = BorderStroke(
                            1.dp,
                            if (selected) lumiColors.royalPurple else lumiColors.softLilacBorder
                        ),
                        modifier = Modifier.testTag("todo_filter_${filter.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.trLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = lumiColors.richLavender
                        )
                        Text(
                            text = "Bu filtrede görev yok. Yukarıdan nazik bir mini görev ekleyebilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredTasks.forEach { task ->
                        val isEditing = editingTaskId == task.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isEditing) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedTextField(
                                        value = editingText,
                                        onValueChange = { editingText = it },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("inline_edit_task_input")
                                    )
                                    IconButton(
                                        onClick = {
                                            if (editingText.isNotBlank()) {
                                                onEditTask(task.id, editingText)
                                            }
                                            editingTaskId = null
                                        },
                                        modifier = Modifier.testTag("save_inline_edit_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Düzenlemeyi kaydet",
                                            tint = lumiColors.mintDeep
                                        )
                                    }
                                    IconButton(onClick = { editingTaskId = null }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "İptal",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { onToggleTask(task.id, !task.isCompleted) }) {
                                        Icon(
                                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = if (task.isCompleted) "Tamamlandı" else "Tamamla",
                                            tint = if (task.isCompleted) lumiColors.mintDeep else lumiColors.mutedPlum
                                        )
                                    }
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                editingTaskId = task.id
                                                editingText = task.title
                                            }
                                            .padding(vertical = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { onSetTaskAsGoal(task.title) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Flag,
                                            contentDescription = "Odak hedefine aktar",
                                            tint = lumiColors.richLavender,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingTaskId = task.id
                                            editingText = task.title
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Görevi düzenle",
                                            tint = lumiColors.mutedPlum,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Görevi sil",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
