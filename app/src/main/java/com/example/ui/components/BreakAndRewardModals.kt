package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LumiMood
import com.example.model.MascotAnimal
import com.example.model.MicroBreakType
import com.example.model.ReturnEase
import com.example.model.RewardResult
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.ActiveMicroBreakState
import com.example.viewmodel.LumiUiState
import java.util.Locale

@Composable
fun MicroBreakFullScreenOverlay(
    state: ActiveMicroBreakState,
    animal: MascotAnimal,
    petName: String,
    onTogglePause: () -> Unit,
    onFinishNow: () -> Unit,
    onSelectReturnEase: (ReturnEase) -> Unit,
    onCancel: () -> Unit
) {
    val lumiColors = LocalLumiColors.current
    BackHandler { onCancel() }

    val elapsed = (state.totalSeconds - state.remainingSeconds).coerceAtLeast(0)

    val infiniteTransition = rememberInfiniteTransition(label = "break_studio_motion")
    val holdShimmer by infiniteTransition.animateFloat(
        initialValue = 1.19f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hold_shimmer"
    )
    val eyeScanX by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eye_scan"
    )

    // Exact 19-second 4-7-8 Breathing cycle: mascot inhales, holds, and exhales WITH you!
    val breathVisualPhase: BreathVisualPhase = if (
        state.type == MicroBreakType.BREATHING && !state.isPaused && !state.awaitingReturnFeedback
    ) {
        val cycleSec = elapsed % 19
        when {
            cycleSec < 4 -> BreathVisualPhase.INHALE
            cycleSec < 11 -> BreathVisualPhase.HOLD
            else -> BreathVisualPhase.EXHALE
        }
    } else BreathVisualPhase.NONE

    // Articulated Neck & Shoulder Stretch poses synced with guidance steps!
    val stretchVisualPose: StretchVisualPose = if (
        state.type == MicroBreakType.STRETCH && !state.isPaused && !state.awaitingReturnFeedback
    ) {
        when ((elapsed / 15) % 4) {
            0 -> StretchVisualPose.NECK_RIGHT
            1 -> StretchVisualPose.NECK_LEFT
            2 -> StretchVisualPose.SHOULDER_ROLL
            else -> StretchVisualPose.ARMS_UP
        }
    } else StretchVisualPose.NONE

    val (phaseLabel, targetBreathScale, animDurationMs) = when (state.type) {
        MicroBreakType.BREATHING -> {
            val cycleSec = elapsed % 19
            when {
                cycleSec < 4 -> {
                    val left = 4 - cycleSec
                    val stepProgress = (cycleSec + 1) / 4f
                    Triple("🌬️ Burundan Nefes Al · $left sn", 0.91f + 0.30f * stepProgress, 950)
                }
                cycleSec < 11 -> {
                    val left = 11 - cycleSec
                    Triple("✨ Nefesini Tut · $left sn", holdShimmer, 600)
                }
                else -> {
                    val left = 19 - cycleSec
                    val stepProgress = (cycleSec - 10) / 8f
                    Triple("🍃 Yavaşça Nefes Ver · $left sn", 1.21f - 0.30f * stepProgress, 950)
                }
            }
        }
        MicroBreakType.STRETCH -> {
            val stepIdx = (elapsed / 15).coerceIn(0, state.type.guidanceSteps.lastIndex)
            Triple("🧘 ${state.type.guidanceSteps[stepIdx]}", 1.03f, 800)
        }
        MicroBreakType.EYE_REST -> {
            val stepIdx = (elapsed / 15).coerceIn(0, state.type.guidanceSteps.lastIndex)
            Triple("👀 ${state.type.guidanceSteps[stepIdx]}", 1.02f, 800)
        }
    }

    val breathScale by animateFloatAsState(
        targetValue = if (state.awaitingReturnFeedback) 1.0f else targetBreathScale,
        animationSpec = tween(durationMillis = animDurationMs, easing = FastOutSlowInEasing),
        label = "breath_scale"
    )

    val eyeGazeX = if (state.type == MicroBreakType.EYE_REST && !state.isPaused && !state.awaitingReturnFeedback) {
        eyeScanX
    } else 0f

    val clockText = String.format(
        Locale.US,
        "%02d:%02d",
        state.remainingSeconds / 60,
        state.remainingSeconds % 60
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        lumiColors.nightDeep,
                        lumiColors.nightCard,
                        lumiColors.nightDeep
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("micro_break_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar matching PDF dark studio pill chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = lumiColors.nightCard,
                    border = BorderStroke(1.dp, lumiColors.deepLavender.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${state.type.emoji} ${state.type.trTitle}",
                        style = MaterialTheme.typography.titleSmall,
                        color = lumiColors.nightText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("close_micro_break_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Moladan çık",
                        tint = lumiColors.nightText
                    )
                }
            }

            if (state.awaitingReturnFeedback) {
                // In-studio Post-Break Question!
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LumiMascot(
                        animal = animal,
                        petName = petName,
                        mood = LumiMood.HAPPY,
                        size = 176.dp,
                        onDarkSurface = true
                    )

                    Text(
                        text = "$petName soruyor:\nMola sonrası işe geri dönüş ne kadar kolaydı?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = lumiColors.nightText,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReturnEase.entries.forEach { ease ->
                            val accentBg = when (ease) {
                                ReturnEase.EASY -> lumiColors.mintSoft
                                ReturnEase.MEDIUM -> lumiColors.softLilac
                                ReturnEase.HARD -> lumiColors.pastelPink
                            }
                            Surface(
                                onClick = { onSelectReturnEase(ease) },
                                shape = RoundedCornerShape(18.dp),
                                color = accentBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("return_ease_${ease.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${ease.emoji} ${ease.trLabel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = lumiColors.deepPlum
                                    )
                                }
                            }
                        }
                    }
                }

                TextButton(onClick = onCancel) {
                    Text("Kapat", color = lumiColors.nightMuted)
                }
            } else {
                // Active Guided Break Studio Stage
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = lumiColors.deepLavender.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, lumiColors.deepLavender.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = phaseLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = lumiColors.nightText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }

                    LumiMascot(
                        animal = animal,
                        petName = petName,
                        mood = if (state.type == MicroBreakType.EYE_REST) LumiMood.CALM else LumiMood.GENTLE,
                        size = 232.dp,
                        breathScale = breathScale,
                        breathPhase = breathVisualPhase,
                        stretchPose = stretchVisualPose,
                        eyeGazeX = eyeGazeX,
                        onDarkSurface = true
                    )

                    Text(
                        text = clockText,
                        style = MaterialTheme.typography.displayLarge,
                        color = lumiColors.nightText,
                        modifier = Modifier.testTag("micro_break_clock")
                    )

                    Text(
                        text = state.type.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = lumiColors.nightMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Bottom Studio Controls
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = lumiColors.nightCard,
                                contentColor = lumiColors.nightText
                            ),
                            border = BorderStroke(1.dp, lumiColors.deepLavender.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.isPaused) "Devam Et" else "Duraklat")
                        }

                        Button(
                            onClick = onFinishNow,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = lumiColors.deepLavender,
                                contentColor = lumiColors.nightDeep
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("finish_micro_break_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Molayı Bitir", fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(onClick = onCancel) {
                        Text("Vazgeç", color = lumiColors.nightMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun FocusFullScreenOverlay(
    uiState: LumiUiState,
    onToggleTimer: () -> Unit,
    onStartQuickEyeRest: () -> Unit,
    onFinishNow: () -> Unit,
    onExitFullScreen: () -> Unit
) {
    val lumiColors = LocalLumiColors.current
    BackHandler { onExitFullScreen() }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.timerProgress.coerceIn(0f, 1f),
        animationSpec = tween(350),
        label = "fs_timer_ring"
    )
    val clockText = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.timerRemainingSeconds / 60,
        uiState.timerRemainingSeconds % 60
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        lumiColors.nightDeep,
                        lumiColors.nightCard,
                        lumiColors.nightDeep
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("focus_fullscreen_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = lumiColors.nightCard,
                    border = BorderStroke(1.dp, lumiColors.deepLavender.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${uiState.mascotAnimal.emoji} ${uiState.petName} ile Odak Stüdyosu",
                        style = MaterialTheme.typography.titleSmall,
                        color = lumiColors.nightText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                IconButton(
                    onClick = onExitFullScreen,
                    modifier = Modifier.testTag("exit_focus_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloseFullscreen,
                        contentDescription = "Tam ekrandan çık",
                        tint = lumiColors.nightText
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.focusGoalText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = lumiColors.deepLavender.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "🎯 ${uiState.focusGoalText}",
                            style = MaterialTheme.typography.titleSmall,
                            color = lumiColors.nightText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                LumiMascot(
                    animal = uiState.mascotAnimal,
                    petName = uiState.petName,
                    mood = if (uiState.isTimerRunning) LumiMood.FOCUSED else uiState.lumiMood,
                    size = 152.dp,
                    onDarkSurface = true
                )

                val trackColor = lumiColors.nightCard
                val activeColor = lumiColors.deepLavender
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sw = 14.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.displayLarge,
                            color = lumiColors.nightText
                        )
                        Text(
                            text = "${uiState.activeFocusMinutes} dk odak bloğu",
                            style = MaterialTheme.typography.labelMedium,
                            color = lumiColors.nightMuted
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleTimer,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = lumiColors.deepLavender,
                            contentColor = lumiColors.nightDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isTimerRunning) "Duraklat" else "Başlat",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onStartQuickEyeRest,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = lumiColors.mintSoft,
                            contentColor = lumiColors.deepPlum
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.RemoveRedEye, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("20-20-20 Göz", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onFinishNow,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = lumiColors.pastelPink,
                        contentColor = lumiColors.deepPlum
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.TaskAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Oturumu Tamamla (${uiState.activeFocusMinutes} dk)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun QuickEyeRest2020Dialog(
    animal: MascotAnimal,
    petName: String,
    remainingSeconds: Int,
    onCompleteEarly: () -> Unit,
    onCancel: () -> Unit
) {
    val lumiColors = LocalLumiColors.current
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "👀 20-20-20 Göz Dinlendirme",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LumiMascot(animal = animal, petName = petName, mood = LumiMood.GENTLE, size = 116.dp)
                Text(
                    text = "$remainingSeconds sn",
                    style = MaterialTheme.typography.displayMedium,
                    color = lumiColors.richLavender,
                    modifier = Modifier.testTag("quick_eye_rest_countdown")
                )
                Text(
                    text = "Ekrandan başını kaldır ve en az 6 metre uzağa yumuşakça bak. Gözlerini birkaç kez rahatça kırp.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCompleteEarly,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("complete_quick_eye_rest_button")
            ) {
                Text("Tamamladım (+5 XP)")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun SessionRewardDialog(
    animal: MascotAnimal,
    petName: String,
    reward: RewardResult,
    onDismiss: () -> Unit
) {
    val lumiColors = LocalLumiColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (reward.leveledUp) "🎉 $petName Seviye ${reward.newLevel} Oldu!" else "✨ Odak Bloğu Tamamlandı!",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LumiMascot(animal = animal, petName = petName, mood = LumiMood.CELEBRATE, size = 124.dp)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = lumiColors.softLilac,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "+${reward.xpGained} XP Kazanıldı",
                            style = MaterialTheme.typography.titleMedium,
                            color = lumiColors.richLavender
                        )
                        val foodTokens = buildList {
                            if (reward.bambooGained > 0) add("🎋 +${reward.bambooGained} Taze Bambu")
                            if (reward.appleGained > 0) add("🍎 +${reward.appleGained} Kırmızı Elma")
                            if (reward.strawberryGained > 0) add("🍓 +${reward.strawberryGained} Altın Çilek")
                        }
                        if (foodTokens.isNotEmpty()) {
                            Text(
                                text = foodTokens.joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (reward.newlyUnlockedBadges.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = lumiColors.mintSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Yeni Rozet Açıldı!",
                                style = MaterialTheme.typography.labelMedium,
                                color = lumiColors.mintDeep
                            )
                            reward.newlyUnlockedBadges.forEach { badge ->
                                Text(
                                    text = "${badge.emoji} ${badge.trTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("dismiss_reward_dialog_button")
            ) {
                Text("Harika!")
            }
        }
    )
}
