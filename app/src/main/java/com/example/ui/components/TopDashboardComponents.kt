package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DateUtils
import com.example.model.TimeSlot
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.AppTab
import com.example.viewmodel.LumiUiState
import java.util.Locale

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val lumiDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavDestination(AppTab.FOCUS, R.string.nav_focus, Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_tab_focus"),
    NavDestination(AppTab.BREAKS, R.string.nav_breaks, Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_tab_breaks"),
    NavDestination(AppTab.TASKS, R.string.nav_tasks, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_tab_tasks"),
    NavDestination(AppTab.TRENDS, R.string.nav_trends, Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "nav_tab_trends")
)

@Composable
fun LumiBottomNavigationBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = lumiColors.softLilacBorder, thickness = 1.dp)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            lumiDestinations.forEach { dest ->
                val selected = activeTab == dest.tab
                val label = stringResource(dest.labelRes)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(dest.tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = lumiColors.royalPurple,
                        selectedTextColor = lumiColors.royalPurple,
                        indicatorColor = lumiColors.softLilac,
                        unselectedIconColor = lumiColors.mutedPlum,
                        unselectedTextColor = lumiColors.mutedPlum
                    ),
                    modifier = Modifier.testTag(dest.testTag)
                )
            }
        }
    }
}

@Composable
fun LumiNavigationRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = lumiColors.royalPurple,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🫧", fontSize = 22.sp)
                }
            }
        },
        modifier = modifier
    ) {
        lumiDestinations.forEach { dest ->
            val selected = activeTab == dest.tab
            val label = stringResource(dest.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(dest.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = lumiColors.royalPurple,
                    selectedTextColor = lumiColors.royalPurple,
                    indicatorColor = lumiColors.softLilac,
                    unselectedIconColor = lumiColors.mutedPlum,
                    unselectedTextColor = lumiColors.mutedPlum
                ),
                modifier = Modifier.testTag(dest.testTag)
            )
        }
    }
}

@Composable
fun LumiSectionHeroHeader(
    title: String,
    subtitle: String,
    badgeEmoji: String,
    badgeText: String,
    selectedTimeSlot: TimeSlot? = null,
    onSelectTimeSlot: ((TimeSlot) -> Unit)? = null,
    modifier: Modifier = Modifier,
    extraContent: (@Composable () -> Unit)? = null
) {
    val lumiColors = LocalLumiColors.current

    Surface(
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(lumiColors.heroPurpleGradient)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.92f, size.height * 0.12f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(lumiColors.orchidGlow.copy(alpha = 0.35f), Color.Transparent),
                            center = Offset(size.width * 0.08f, size.height * 0.95f),
                            radius = size.width * 0.4f
                        ),
                        radius = size.width * 0.4f,
                        center = Offset(size.width * 0.08f, size.height * 0.95f)
                    )
                }
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(text = badgeEmoji, fontSize = 15.sp)
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                if (selectedTimeSlot != null && onSelectTimeSlot != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeSlot.entries.forEach { slot ->
                            val isSelected = slot == selectedTimeSlot
                            Surface(
                                onClick = { onSelectTimeSlot(slot) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color.White else Color.White.copy(alpha = 0.24f)
                                ),
                                modifier = Modifier.testTag("timeslot_${slot.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = slot.trLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) lumiColors.royalPurple else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                extraContent?.invoke()
            }
        }
    }
}

@Composable
fun DailyGoalDashboardCard(
    uiState: LumiUiState,
    onUpdateDailyGoalHours: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current
    val summary = uiState.todaySummary
    val progressAnim by animateFloatAsState(
        targetValue = uiState.dailyGoalProgress,
        animationSpec = spring(),
        label = "daily_goal_progress"
    )
    var showCustomGoal by remember { mutableStateOf(false) }
    var customHoursInput by remember(uiState.dailyGoalMinutes) {
        mutableStateOf(
            if (uiState.dailyGoalMinutes % 60 == 0) "${uiState.dailyGoalMinutes / 60}"
            else String.format(Locale.US, "%.1f", uiState.dailyGoalMinutes / 60f)
        )
    }

    val avgText = if (summary.avgEnergy != null && summary.avgFocus != null) {
        String.format(Locale.US, "%.1f / %.1f", summary.avgEnergy, summary.avgFocus)
    } else {
        "—"
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_goal_dashboard_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Rich Purple Progress Spotlight
            Surface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(lumiColors.heroPurpleGradient)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "☀️ Günlük Çalışma Hedefi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${DateUtils.formatHoursMinutes(summary.focusMinutes)} / ${DateUtils.formatGoalHours(uiState.dailyGoalMinutes)}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "%${uiState.dailyGoalPercent}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressAnim },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            color = lumiColors.warmGold,
                            trackColor = Color.White.copy(alpha = 0.24f),
                            strokeCap = StrokeCap.Round
                        )

                        Text(
                            text = when {
                                summary.focusMinutes == 0 -> "Hedefine başlamak için ilk odak bloğunu başlat!"
                                uiState.dailyGoalPercent >= 100 -> "🎉 Günlük çalışma hedefine ulaştın! Harika bir denge!"
                                else -> "Nazik adımlarla ilerliyorsun — hedefinin %${uiState.dailyGoalPercent}'i tamamlandı."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Preset goal chips + custom hours toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(2, 4, 6, 8).forEach { hrs ->
                    val isSelected = uiState.dailyGoalMinutes == hrs * 60
                    Surface(
                        onClick = { onUpdateDailyGoalHours(hrs.toFloat()) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) lumiColors.royalPurple else lumiColors.lavenderMist,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) lumiColors.royalPurple else lumiColors.softLilacBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goal_preset_${hrs}h")
                    ) {
                        Box(
                            modifier = Modifier.height(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$hrs sa",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    onClick = { showCustomGoal = !showCustomGoal },
                    shape = RoundedCornerShape(14.dp),
                    color = if (showCustomGoal) lumiColors.softLilac else lumiColors.lavenderMist,
                    border = BorderStroke(
                        1.dp,
                        if (showCustomGoal) lumiColors.richLavender else lumiColors.softLilacBorder
                    ),
                    modifier = Modifier.testTag("toggle_custom_goal_button")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Özel hedef",
                            tint = lumiColors.royalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showCustomGoal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customHoursInput,
                        onValueChange = { customHoursInput = it.replace(",", ".") },
                        label = { Text("Özel hedef (0.5–16 sa)", style = MaterialTheme.typography.labelSmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = lumiColors.royalPurple,
                            unfocusedBorderColor = lumiColors.softLilacBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_goal_hours_input")
                    )
                    Surface(
                        onClick = {
                            val parsed = customHoursInput.toFloatOrNull()
                            if (parsed != null && parsed in 0.5f..16f) {
                                onUpdateDailyGoalHours(parsed)
                                showCustomGoal = false
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = lumiColors.royalPurple,
                        modifier = Modifier.testTag("apply_custom_goal_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .height(52.dp)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Ayarla",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Summary Stat Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMiniStat(
                    icon = Icons.Rounded.Schedule,
                    label = "Odak Süresi",
                    value = "${summary.focusMinutes} dk",
                    bg = lumiColors.softLilac,
                    tint = lumiColors.royalPurple,
                    modifier = Modifier.weight(1f)
                )
                DashboardMiniStat(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Oturumlar",
                    value = "${summary.completedSessions}",
                    bg = lumiColors.mintSoft,
                    tint = lumiColors.mintDeep,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardMiniStat(
                    icon = Icons.Rounded.RemoveRedEye,
                    label = "20-20-20 Göz",
                    value = "${summary.eyeRestCount}",
                    bg = lumiColors.pastelPink,
                    tint = lumiColors.royalPurpleDark,
                    modifier = Modifier.weight(1f)
                )
                DashboardMiniStat(
                    icon = Icons.Rounded.SelfImprovement,
                    label = "Mikro Mola",
                    value = "${summary.microBreakCount}",
                    bg = lumiColors.warmPeach,
                    tint = lumiColors.deepPlum,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = lumiColors.lavenderMist,
                border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = lumiColors.royalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ortalama Enerji / Odak",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = avgText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.royalPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardMiniStat(
    icon: ImageVector,
    label: String,
    value: String,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
