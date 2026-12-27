package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BadgeProgress
import com.example.model.WeeklyDayRow
import com.example.ui.components.LumiMascot
import com.example.ui.components.LumiSectionHeroHeader
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.LumiUiState
import java.util.Locale

@Composable
fun TrendsAndBadgesScreen(
    uiState: LumiUiState,
    onCopyCsv: () -> Unit,
    onShareCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = uiState.badges.count { it.isUnlocked }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LumiSectionHeroHeader(
                title = "✨ Trend & Rozetler",
                subtitle = "Haftalık odak ritmini ve ${uiState.petName} ile açtığın başarıları incele.",
                badgeEmoji = "🏆",
                badgeText = "$unlockedCount / ${uiState.badges.size}"
            )
        }

        item {
            LumiWeeklyInsightCard(
                uiState = uiState,
                onCopyCsv = onCopyCsv,
                onShareCsv = onShareCsv
            )
        }

        item {
            WeeklyFocusChartCard(rows = uiState.weeklyRows)
        }

        item {
            WeeklyBreakdownListCard(rows = uiState.weeklyRows)
        }

        item {
            BadgesCollectionCard(badges = uiState.badges)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun LumiWeeklyInsightCard(
    uiState: LumiUiState,
    onCopyCsv: () -> Unit,
    onShareCsv: () -> Unit
) {
    val lumiColors = LocalLumiColors.current

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softPurple),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_insight_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(lumiColors.softPurpleCardGradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LumiMascot(
                    animal = uiState.mascotAnimal,
                    petName = uiState.petName,
                    mood = uiState.lumiMood,
                    size = 80.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = lumiColors.royalPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.mascotAnimal.emoji} ${uiState.petName} Haftalık İçgörüsü",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = lumiColors.royalPurple
                        )
                    }
                    Text(
                        text = uiState.weeklyInsight,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCopyCsv,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = lumiColors.royalPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CSV Kopyala", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onShareCsv,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, lumiColors.royalPurple),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = lumiColors.royalPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CSV Paylaş",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.royalPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyFocusChartCard(rows: List<WeeklyDayRow>) {
    val lumiColors = LocalLumiColors.current
    val maxMinutes = (rows.maxOfOrNull { it.focusMinutes } ?: 0).coerceAtLeast(30)
    val totalWeekMinutes = rows.sumOf { it.focusMinutes }
    val totalWeekEyeRests = rows.sumOf { it.eyeRestCount }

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
                Text(
                    text = "7 Günlük Odak Grafiği",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = lumiColors.royalPurpleDark
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = lumiColors.softLilac
                ) {
                    Text(
                        text = "$totalWeekMinutes dk · 👀 $totalWeekEyeRests",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.royalPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            val barBrush = Brush.verticalGradient(listOf(lumiColors.orchidGlow, lumiColors.royalPurple))
            val todayBrush = Brush.verticalGradient(listOf(lumiColors.mintAccent, lumiColors.mintDeep))
            val trackColor = lumiColors.softLilac

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .padding(top = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (rows.isEmpty()) return@Canvas
                    val count = rows.size
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(30.dp.toPx())
                    val maxBarHeight = size.height - 6.dp.toPx()

                    rows.forEachIndexed { idx, row ->
                        val cx = slotWidth * idx + slotWidth / 2f
                        val left = cx - barWidth / 2f
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, maxBarHeight),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                        val fraction = (row.focusMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                        val filledHeight = (maxBarHeight * fraction).coerceAtLeast(if (row.focusMinutes > 0) 12.dp.toPx() else 0f)
                        if (filledHeight > 0f) {
                            drawRoundRect(
                                brush = if (idx == rows.lastIndex) todayBrush else barBrush,
                                topLeft = Offset(left, maxBarHeight - filledHeight),
                                size = Size(barWidth, filledHeight),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                rows.forEach { row ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = row.shortDayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${row.focusMinutes}d",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = lumiColors.royalPurpleDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBreakdownListCard(rows: List<WeeklyDayRow>) {
    val lumiColors = LocalLumiColors.current

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Son 7 Gün Detayları",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = lumiColors.royalPurpleDark
            )

            rows.reversed().forEach { row ->
                val energyFocusText = if (row.avgEnergy != null && row.avgFocus != null) {
                    String.format(Locale.US, "⚡%.1f · 🎯%.1f", row.avgEnergy, row.avgFocus)
                } else {
                    "Check-in yok"
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = lumiColors.lavenderMist,
                    border = BorderStroke(1.dp, lumiColors.softLilacBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${row.displayDate} · ${row.dayName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = lumiColors.softLilac
                            ) {
                                Text(
                                    text = row.dominantTimeSlot,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = lumiColors.royalPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${row.sessionCount} oturum · ${row.focusMinutes} dk odak",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "👀 ${row.eyeRestCount} · $energyFocusText",
                                style = MaterialTheme.typography.bodySmall,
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
}

@Composable
private fun BadgesCollectionCard(badges: List<BadgeProgress>) {
    val lumiColors = LocalLumiColors.current
    val unlockedCount = badges.count { it.isUnlocked }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, lumiColors.softLilacBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badges_collection_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = lumiColors.royalPurple
                    )
                    Text(
                        text = "Rozet Koleksiyonu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.royalPurpleDark
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = lumiColors.mintSoft
                ) {
                    Text(
                        text = "$unlockedCount / ${badges.size} açık",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = lumiColors.mintDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            badges.forEach { badge ->
                val bg = if (badge.isUnlocked) lumiColors.mintSoft.copy(alpha = 0.72f) else lumiColors.lavenderMist
                val border = if (badge.isUnlocked) lumiColors.mintAccent else lumiColors.softLilacBorder
                val fraction = (badge.current.toFloat() / badge.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("badge_${badge.type.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = badge.type.emoji, fontSize = 24.sp)
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = badge.type.trTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (badge.isUnlocked) "Kazanıldı ✓" else "${badge.current}/${badge.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (badge.isUnlocked) lumiColors.mintDeep else lumiColors.royalPurple,
                                    textAlign = TextAlign.End
                                )
                            }

                            Text(
                                text = badge.type.trDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(7.dp)),
                                color = if (badge.isUnlocked) lumiColors.mintAccent else lumiColors.royalPurple,
                                trackColor = lumiColors.softLilac,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}
