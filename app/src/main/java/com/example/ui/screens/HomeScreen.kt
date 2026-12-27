package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FoodType
import com.example.model.HomeDecorItem
import com.example.model.LumiMood
import com.example.model.MascotAnimal
import com.example.model.MascotHomeTheme
import com.example.model.TimeSlot
import com.example.ui.components.LumiMascot
import com.example.ui.components.LumiSectionHeroHeader
import com.example.ui.components.MascotHouseBackdrop
import com.example.ui.theme.LocalLumiColors
import com.example.ui.theme.VibrantPinkAction
import com.example.ui.theme.VibrantPinkSoft
import com.example.viewmodel.AppTab
import com.example.viewmodel.LumiUiState
import java.util.Locale

private enum class MascotLoungeTab(val label: String, val icon: ImageVector) {
    CARE("Bakım & Besle", Icons.Rounded.Favorite),
    IDENTITY("Maskot & Ruh", Icons.Rounded.Pets),
    HOUSE("Evini Tasarla", Icons.Rounded.Home)
}

@Composable
fun HomeScreen(
    uiState: LumiUiState,
    onSelectTimeSlot: (TimeSlot) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onSelectAnimal: (MascotAnimal) -> Unit,
    onUpdatePetName: (String) -> Unit,
    onSelectHomeTheme: (MascotHomeTheme) -> Unit,
    onToggleHomeDecor: (HomeDecorItem) -> Unit,
    onPetLumi: () -> Unit,
    onToggleMiniPlay: () -> Unit,
    onCatchPlayStar: () -> Unit,
    onSpinLumi: () -> Unit,
    onSelectMood: (LumiMood) -> Unit,
    onFeedLumi: (FoodType) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    val lumi = uiState.lumiState
    val animal = uiState.mascotAnimal
    val petName = uiState.petName

    var activeLoungeTab by remember { mutableStateOf(MascotLoungeTab.CARE) }
    var isEditingName by remember { mutableStateOf(false) }
    var draftName by remember(petName) { mutableStateOf(petName) }

    val xpFraction by animateFloatAsState(
        targetValue = (lumi.xp.toFloat() / lumi.xpToNextLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "home_xp_bar"
    )
    val hungerFraction by animateFloatAsState(
        targetValue = (lumi.hunger / 100f).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "home_hunger_bar"
    )
    val happyFraction by animateFloatAsState(
        targetValue = (lumi.happiness / 100f).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "home_happy_bar"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Rich Purple Brand & Time-Slot Header with Live Level/XP Progress
        item {
            LumiSectionHeroHeader(
                title = "🫧 LumiFlow",
                subtitle = "${animal.emoji} $petName ile sakin odak ve enerji dengesi",
                badgeEmoji = "✨",
                badgeText = "Sv. ${lumi.level}",
                selectedTimeSlot = uiState.selectedTimeSlot,
                onSelectTimeSlot = onSelectTimeSlot
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.lumiMood.emoji} Ruh Hali: ${uiState.lumiMood.trLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${lumi.xp} / ${lumi.xpToNextLevel} XP",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { xpFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = lumiColors.warmGold,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        // 2. GRAND CENTERPIECE: 3D Chubby Mascot Inside Cozy House + Speech Bubble
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, lumiColors.softPurple),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mascot_studio_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, lumiColors.deepLavender.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                            .testTag("mascot_house_stage")
                    ) {
                        MascotHouseBackdrop(
                            theme = uiState.homeTheme,
                            timeSlot = uiState.selectedTimeSlot,
                            decorItems = uiState.homeDecorItems,
                            isMiniPlayActive = uiState.isMiniPlayActive,
                            onCatchPlayStar = onCatchPlayStar,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Top-left identity glass tag inside the house stage
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = lumiColors.royalPurpleDark.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                        .testTag("mascot_identity_badge")
                                ) {
                                    Text(
                                        text = "${animal.emoji} $petName · ${animal.trName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                // Center 3D chubby interactive mascot
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 34.dp, bottom = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    LumiMascot(
                                        animal = animal,
                                        petName = petName,
                                        mood = uiState.lumiMood,
                                        size = 196.dp,
                                        interactive3D = true,
                                        spinTrigger = uiState.spinTrigger,
                                        danceTrigger = uiState.danceTrigger,
                                        jumpTrigger = uiState.jumpTrigger,
                                        onTap = onPetLumi
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, lumiColors.softLilacBorder)
                                    ) {
                                        Text(
                                            text = if (uiState.isMiniPlayActive) {
                                                "⭐ Yıldızlara dokun · Yakalanan: ${uiState.playStarsCaught}"
                                            } else {
                                                "${uiState.homeTheme.emoji} ${uiState.homeTheme.trName} · 360° çevir veya sev"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = lumiColors.royalPurpleDark,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Stylish Purple-Tinted Speech Bubble
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = lumiColors.softLilac,
                        border = BorderStroke(1.dp, lumiColors.softPurple),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = lumiColors.royalPurple,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = uiState.lumiSpeech,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Clean 3-Tab Segmented Lounge Switcher (No cluttered walls!)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = lumiColors.lavenderMist,
                        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MascotLoungeTab.entries.forEach { tab ->
                                val selected = tab == activeLoungeTab
                                Surface(
                                    onClick = { activeLoungeTab = tab },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) lumiColors.royalPurple else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lounge_tab_${tab.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else lumiColors.mutedPlum,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else lumiColors.mutedPlum,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tabbed Mascot Lounge Content
                    when (activeLoungeTab) {
                        MascotLoungeTab.CARE -> {
                            MascotCareAndFeedPanel(
                                petName = petName,
                                animal = animal,
                                hunger = lumi.hunger,
                                happiness = lumi.happiness,
                                hungerFraction = hungerFraction,
                                happyFraction = happyFraction,
                                bambooCount = lumi.bambooCount,
                                appleCount = lumi.appleCount,
                                strawberryCount = lumi.strawberryCount,
                                isMiniPlayActive = uiState.isMiniPlayActive,
                                onPetLumi = onPetLumi,
                                onToggleMiniPlay = onToggleMiniPlay,
                                onSpinLumi = onSpinLumi,
                                onFeedLumi = onFeedLumi
                            )
                        }

                        MascotLoungeTab.IDENTITY -> {
                            MascotIdentityAndMoodPanel(
                                petName = petName,
                                animal = animal,
                                currentMood = uiState.lumiMood,
                                isEditingName = isEditingName,
                                draftName = draftName,
                                onStartEditName = {
                                    draftName = petName
                                    isEditingName = !isEditingName
                                },
                                onDraftNameChange = { if (it.length <= 20) draftName = it },
                                onSaveName = {
                                    onUpdatePetName(draftName)
                                    isEditingName = false
                                },
                                onCancelEditName = { isEditingName = false },
                                onSelectAnimal = onSelectAnimal,
                                onSelectMood = onSelectMood
                            )
                        }

                        MascotLoungeTab.HOUSE -> {
                            MascotHouseDesignerPanel(
                                petName = petName,
                                activeTheme = uiState.homeTheme,
                                activeDecor = uiState.homeDecorItems,
                                onSelectHomeTheme = onSelectHomeTheme,
                                onToggleHomeDecor = onToggleHomeDecor
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick-Jump Purple Shortcuts to Other Dedicated Sections
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Hızlı Geçiş",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = lumiColors.royalPurpleDark,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val focusSubtitle = if (uiState.isTimerRunning) {
                    String.format(
                        Locale.US,
                        "Aktif · %02d:%02d",
                        uiState.timerRemainingSeconds / 60,
                        uiState.timerRemainingSeconds % 60
                    )
                } else {
                    "${uiState.activeFocusMinutes} dk hazır"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickShortcutCard(
                        title = "Odak Başlat",
                        subtitle = focusSubtitle,
                        icon = Icons.Rounded.PlayArrow,
                        gradient = Brush.linearGradient(listOf(lumiColors.royalPurple, lumiColors.richLavender)),
                        onClick = { onNavigateTab(AppTab.FOCUS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_focus")
                    )
                    HomeQuickShortcutCard(
                        title = "Nefes & Mola",
                        subtitle = "${uiState.todaySummary.microBreakCount} mola bugün",
                        icon = Icons.Rounded.SelfImprovement,
                        gradient = Brush.linearGradient(listOf(lumiColors.royalPurpleDark, lumiColors.orchidGlow)),
                        onClick = { onNavigateTab(AppTab.BREAKS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_breaks")
                    )
                }

                Surface(
                    onClick = { onNavigateTab(AppTab.TASKS) },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_shortcut_tasks")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = lumiColors.softLilac,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrackChanges,
                                        contentDescription = null,
                                        tint = lumiColors.royalPurple
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Günlük Hedef & Görevler",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hedef %${uiState.dailyGoalPercent} · ${uiState.miniTasks.count { !it.isCompleted }} aktif görev",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = lumiColors.royalPurple
                        ) {
                            Text(
                                text = "Aç",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun HomeQuickShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MascotCareAndFeedPanel(
    petName: String,
    animal: MascotAnimal,
    hunger: Int,
    happiness: Int,
    hungerFraction: Float,
    happyFraction: Float,
    bambooCount: Int,
    appleCount: Int,
    strawberryCount: Int,
    isMiniPlayActive: Boolean,
    onPetLumi: () -> Unit,
    onToggleMiniPlay: () -> Unit,
    onSpinLumi: () -> Unit,
    onFeedLumi: (FoodType) -> Unit
) {
    val lumiColors = LocalLumiColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Tokluk & Mutluluk Progress Bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomePetStatBar(
                label = "Tokluk",
                valueText = "$hunger%",
                progress = hungerFraction,
                barColor = lumiColors.mintAccent,
                trackColor = lumiColors.mintSoft,
                modifier = Modifier.weight(1f)
            )
            HomePetStatBar(
                label = "Mutluluk",
                valueText = "$happiness%",
                progress = happyFraction,
                barColor = VibrantPinkAction,
                trackColor = lumiColors.pastelPink,
                modifier = Modifier.weight(1f)
            )
        }

        // Primary Pet Actions
        Button(
            onClick = onPetLumi,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VibrantPinkAction,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pet_action_love")
        ) {
            Icon(imageVector = Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "$petName'i Sev (+5 Mutluluk)", style = MaterialTheme.typography.labelLarge)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onToggleMiniPlay,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isMiniPlayActive) lumiColors.mintSoft else lumiColors.softLilac,
                    contentColor = if (isMiniPlayActive) lumiColors.mintDeep else lumiColors.royalPurple
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pet_action_play")
            ) {
                Icon(imageVector = Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isMiniPlayActive) "Oyunu Bitir" else "Oyna & Dans",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            FilledTonalButton(
                onClick = onSpinLumi,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = VibrantPinkSoft,
                    contentColor = VibrantPinkAction
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pet_action_spin")
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("360° Döndür", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }

        // Food Inventory
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${animal.feedPromptGenitive} Besle",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = lumiColors.royalPurpleDark
            )
            Text(
                text = "Odakla ödül kazan",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HomeFoodTile(
                food = FoodType.BAMBOO,
                count = bambooCount,
                bgColor = lumiColors.mintSoft,
                badgeColor = lumiColors.mintDeep,
                onFeed = { onFeedLumi(FoodType.BAMBOO) },
                modifier = Modifier.weight(1f)
            )
            HomeFoodTile(
                food = FoodType.APPLE,
                count = appleCount,
                bgColor = lumiColors.pastelPink,
                badgeColor = VibrantPinkAction,
                onFeed = { onFeedLumi(FoodType.APPLE) },
                modifier = Modifier.weight(1f)
            )
            HomeFoodTile(
                food = FoodType.GOLDEN_STRAWBERRY,
                count = strawberryCount,
                bgColor = lumiColors.softLilac,
                badgeColor = lumiColors.royalPurple,
                onFeed = { onFeedLumi(FoodType.GOLDEN_STRAWBERRY) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MascotIdentityAndMoodPanel(
    petName: String,
    animal: MascotAnimal,
    currentMood: LumiMood,
    isEditingName: Boolean,
    draftName: String,
    onStartEditName: () -> Unit,
    onDraftNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onCancelEditName: () -> Unit,
    onSelectAnimal: (MascotAnimal) -> Unit,
    onSelectMood: (LumiMood) -> Unit
) {
    val lumiColors = LocalLumiColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Name Row + Edit Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Maskotunu Seç & İsim Ver",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = lumiColors.royalPurpleDark
            )
            Surface(
                onClick = onStartEditName,
                shape = RoundedCornerShape(14.dp),
                color = if (isEditingName) lumiColors.pastelPink else lumiColors.softLilac,
                border = BorderStroke(1.dp, lumiColors.softPurple),
                modifier = Modifier.testTag("rename_mascot_button")
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "İsim Ver",
                        tint = lumiColors.royalPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "İsim Değiştir",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.royalPurple
                    )
                }
            }
        }

        AnimatedVisibility(visible = isEditingName) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = onDraftNameChange,
                    label = { Text("Maskot adı (maks. 20 karakter)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = lumiColors.royalPurple,
                        unfocusedBorderColor = lumiColors.softLilacBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pet_name_input")
                )
                IconButton(
                    onClick = onSaveName,
                    modifier = Modifier.testTag("save_pet_name_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Check, contentDescription = "İsmi kaydet", tint = lumiColors.mintDeep)
                }
                IconButton(onClick = onCancelEditName) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "İptal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 6 Switchable Animals Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MascotAnimal.entries.chunked(3).forEach { rowAnimals ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAnimals.forEach { item ->
                        val isSelected = item == animal
                        Surface(
                            onClick = { onSelectAnimal(item) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) lumiColors.royalPurple else lumiColors.lavenderMist,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) lumiColors.royalPurple else lumiColors.softLilacBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("animal_btn_${item.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${item.emoji} ${item.trName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Ruh Hali İfadesi",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = lumiColors.royalPurpleDark
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                LumiMood.HAPPY,
                LumiMood.CELEBRATE,
                LumiMood.CALM,
                LumiMood.FOCUSED,
                LumiMood.SAD,
                LumiMood.ANGRY
            ).forEach { mood ->
                val selected = mood == currentMood
                Surface(
                    onClick = { onSelectMood(mood) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) lumiColors.royalPurple else lumiColors.lavenderMist,
                    border = BorderStroke(
                        1.dp,
                        if (selected) lumiColors.royalPurple else lumiColors.softLilacBorder
                    ),
                    modifier = Modifier.testTag("mood_chip_${mood.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mood.emoji} ${mood.trLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MascotHouseDesignerPanel(
    petName: String,
    activeTheme: MascotHomeTheme,
    activeDecor: Set<HomeDecorItem>,
    onSelectHomeTheme: (MascotHomeTheme) -> Unit,
    onToggleHomeDecor: (HomeDecorItem) -> Unit
) {
    val lumiColors = LocalLumiColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("house_customizer_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "🏡 $petName'nin Oda Teması",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = lumiColors.royalPurpleDark
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MascotHomeTheme.entries.forEach { theme ->
                val selected = theme == activeTheme
                Surface(
                    onClick = { onSelectHomeTheme(theme) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) lumiColors.royalPurple else lumiColors.lavenderMist,
                    border = BorderStroke(
                        1.dp,
                        if (selected) lumiColors.royalPurple else lumiColors.softLilacBorder
                    ),
                    modifier = Modifier.testTag("home_theme_${theme.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${theme.emoji} ${theme.trName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Text(
            text = "✨ Oda Eşyaları (Aç / Kapat)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = lumiColors.royalPurpleDark
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HomeDecorItem.entries.forEach { item ->
                val active = item in activeDecor
                Surface(
                    onClick = { onToggleHomeDecor(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) lumiColors.mintSoft else lumiColors.lavenderMist,
                    border = BorderStroke(
                        1.dp,
                        if (active) lumiColors.mintAccent else lumiColors.softLilacBorder
                    ),
                    modifier = Modifier.testTag("home_decor_${item.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${item.emoji} ${item.trName}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePetStatBar(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = barColor,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun HomeFoodTile(
    food: FoodType,
    count: Int,
    bgColor: Color,
    badgeColor: Color,
    onFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enabled = count > 0
    Surface(
        onClick = onFeed,
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) bgColor else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (enabled) badgeColor.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline),
        modifier = modifier.testTag("feed_${food.name.lowercase()}")
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            Surface(
                shape = CircleShape,
                color = if (enabled) badgeColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = food.emoji, fontSize = 24.sp)
                Text(
                    text = food.trName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "+${food.hungerGain} Tok · +${food.xpGain} XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
