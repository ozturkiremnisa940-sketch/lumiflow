package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RhythmMode
import com.example.model.TimeSlot
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.LumiUiState
import java.util.Locale

@Composable
fun DailyCheckInSectionCard(
    petName: String,
    selectedTimeSlot: TimeSlot,
    selectedEnergy: Int,
    selectedFocus: Int,
    recommendedMode: RhythmMode?,
    checkedGentleTasks: Set<Int>,
    onSelectEnergy: (Int) -> Unit,
    onSelectFocus: (Int) -> Unit,
    onSubmitCheckIn: () -> Unit,
    onToggleGentleTask: (Int) -> Unit,
    onApplyRhythm: (RhythmMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    val energyLabels = listOf("Çok Düşük", "Düşük", "Orta", "İyi", "Yüksek")
    val focusLabels = listOf("Dağınık", "Zorlanıyor", "Dengeli", "Net", "Derin")

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Başlangıç Check-in",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${selectedTimeSlot.trLabel} için şu anki enerji ve odak düzeyini tek tıkla seç. $petName sana uygun ritmi önersin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CheckInScoreRow(
                title = "Enerji Seviyen",
                selected = selectedEnergy,
                labels = energyLabels,
                activeBg = lumiColors.pastelPink,
                activeBorder = lumiColors.blushPink,
                tagPrefix = "energy_score",
                onSelect = onSelectEnergy
            )

            CheckInScoreRow(
                title = "Odak Puanın",
                selected = selectedFocus,
                labels = focusLabels,
                activeBg = lumiColors.softLilac,
                activeBorder = lumiColors.deepLavender,
                tagPrefix = "focus_score",
                onSelect = onSelectFocus
            )

            Button(
                onClick = onSubmitCheckIn,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = lumiColors.royalPurple,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_checkin_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ritmi Öner & Check-in Kaydet",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            AnimatedVisibility(
                visible = recommendedMode != null,
                enter = fadeIn() + expandVertically()
            ) {
                recommendedMode?.let { mode ->
                    val bg = when (mode) {
                        RhythmMode.GENTLE -> lumiColors.mintSoft
                        RhythmMode.BALANCED -> lumiColors.softLilac
                        RhythmMode.DEEP_FLOW -> lumiColors.pastelPink
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = bg.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, lumiColors.softPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recommended_rhythm_panel")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$petName'nin Önerisi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = mode.trTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = "${mode.focusMinutes} dk / ${mode.breakMinutes} dk",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = lumiColors.richLavender,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Text(
                                text = mode.lumiMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (mode == RhythmMode.GENTLE) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Favorite,
                                                contentDescription = null,
                                                tint = lumiColors.blushPink,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "3 Hafif Mini Görev Önerisi",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        RhythmMode.gentleMiniTasks.forEachIndexed { idx, taskText ->
                                            val done = idx in checkedGentleTasks
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onToggleGentleTask(idx) }
                                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                                    .testTag("gentle_task_$idx"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = if (done) "Tamamlandı" else "Tamamlanmadı",
                                                    tint = if (done) lumiColors.mintDeep else lumiColors.mutedPlum,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = taskText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                                    color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            FilledTonalButton(
                                onClick = { onApplyRhythm(mode) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = lumiColors.richLavender
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Zamanlayıcıya Uygula (${mode.focusMinutes} dk)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckInScoreRow(
    title: String,
    selected: Int,
    labels: List<String>,
    activeBg: Color,
    activeBorder: Color,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "1–5 arası seç",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (score in 1..5) {
                val isSelected = score == selected
                Surface(
                    onClick = { onSelect(score) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) activeBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) activeBorder else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_$score")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = labels[score - 1],
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FocusTimerSectionCard(
    uiState: LumiUiState,
    onSelectRhythmMode: (RhythmMode) -> Unit,
    onSetCustomMinutes: (Int) -> Unit,
    onUpdateFocusGoal: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenFullScreen: () -> Unit,
    onCompleteSession: (Int) -> Unit,
    onStartQuickEyeRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    var showCustomDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.timerProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "timer_ring"
    )
    val clockText = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.timerRemainingSeconds / 60,
        uiState.timerRemainingSeconds % 60
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("focus_timer_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row with "Tam Ekran" + status badge (matches PDF!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Odak & Mola Zamanlayıcısı",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ritmini seç, 20-20-20 göz korumasıyla dengeli odaklan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = onOpenFullScreen,
                    shape = RoundedCornerShape(14.dp),
                    color = lumiColors.softLilac,
                    border = BorderStroke(1.dp, lumiColors.softPurple),
                    modifier = Modifier.testTag("open_focus_fullscreen_button")
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Tam Ekran",
                            tint = lumiColors.richLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tam Ekran",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = lumiColors.richLavender
                        )
                    }
                }
            }

            // Rhythm Preset Pills: 15/5, 25/5, 45/10, Özel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RhythmMode.entries.forEach { mode ->
                    val selected = uiState.customFocusMinutes == null && uiState.activeRhythmMode == mode
                    Surface(
                        onClick = { onSelectRhythmMode(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) lumiColors.royalPurple else lumiColors.lavenderMist,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) lumiColors.royalPurple else lumiColors.softLilacBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rhythm_pill_${mode.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                val isCustom = uiState.customFocusMinutes != null
                Surface(
                    onClick = { showCustomDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCustom) lumiColors.pastelPink else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        if (isCustom) 1.5.dp else 1.dp,
                        if (isCustom) lumiColors.blushPink else lumiColors.softLilacBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rhythm_pill_custom")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCustom) "${uiState.customFocusMinutes} dk" else "Özel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isCustom) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Focus Goal Input
            OutlinedTextField(
                value = uiState.focusGoalText,
                onValueChange = onUpdateFocusGoal,
                placeholder = {
                    Text(
                        text = "Bu odak bloğunda hedefin nedir? (isteğe bağlı)",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = lumiColors.richLavender,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = lumiColors.richLavender,
                    unfocusedBorderColor = lumiColors.softLilacBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_goal_input")
            )

            // Circular Countdown Clock Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = lumiColors.softLilac
                val activeColor = when {
                    uiState.customFocusMinutes != null -> lumiColors.blushPink
                    uiState.activeRhythmMode == RhythmMode.GENTLE -> lumiColors.mintAccent
                    uiState.activeRhythmMode == RhythmMode.DEEP_FLOW -> lumiColors.blushPink
                    else -> lumiColors.deepLavender
                }
                Box(
                    modifier = Modifier.size(204.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 13.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("focus_timer_clock")
                        )
                        Text(
                            text = "Odak · ${uiState.activeFocusMinutes} dk / ${uiState.activeRhythmMode.breakMinutes} dk mola",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 20-20-20 Nudge Banner
            AnimatedVisibility(visible = uiState.show2020Nudge) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = lumiColors.mintSoft,
                    border = BorderStroke(1.dp, lumiColors.mintAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "👀 20 dk oldu! 20 sn uzağa bakıp gözlerini dinlendir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onStartQuickEyeRest) {
                            Text("Başlat", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Start / Pause & Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleTimer,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = lumiColors.royalPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("timer_start_pause_button")
                ) {
                    Icon(
                        imageVector = if (uiState.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.isTimerRunning) "Duraklat" else "Başlat",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onResetTimer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, lumiColors.softPurple),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Sıfırla",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sıfırla", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            // Complete Session & Quick 20-20-20 Eye Rest
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showFinishDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = lumiColors.pastelPink,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("finish_session_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Oturumu Bitir", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = onStartQuickEyeRest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = lumiColors.mintSoft,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_eye_rest_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RemoveRedEye,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "20-20-20: ${uiState.lumiState.eyeRest2020Count}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showCustomDialog) {
        var customDraft by remember { mutableStateOf("${uiState.activeFocusMinutes}") }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Özel Odak Süresi", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = customDraft,
                    onValueChange = { customDraft = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Dakika (5–90 dk)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val mins = customDraft.toIntOrNull()
                    if (mins != null && mins in 5..90) {
                        onSetCustomMinutes(mins)
                    }
                    showCustomDialog = false
                }) {
                    Text("Uygula")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("İptal") }
            }
        )
    }

    if (showFinishDialog) {
        val elapsedMinutes = (uiState.timerElapsedSeconds / 60).coerceAtLeast(1)
        val plannedMinutes = uiState.activeFocusMinutes
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Odak Oturumunu Tamamla", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "5+ dk: 🎋 1 Bambu · 25+ dk: 🍎 1 Elma · 45+ dk: +1 🎋 & 🍓 Altın Çilek kazanırsın. Kaç dakika kaydetmek istersin?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onCompleteSession(plannedMinutes)
                    },
                    modifier = Modifier.testTag("confirm_finish_full_block")
                ) {
                    Text("Tam Blok ($plannedMinutes dk)")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (uiState.timerElapsedSeconds >= 60 && elapsedMinutes < plannedMinutes) {
                        TextButton(onClick = {
                            showFinishDialog = false
                            onCompleteSession(elapsedMinutes)
                        }) {
                            Text("Geçen ($elapsedMinutes dk)")
                        }
                    }
                    TextButton(onClick = { showFinishDialog = false }) { Text("Vazgeç") }
                }
            }
        )
    }
}
