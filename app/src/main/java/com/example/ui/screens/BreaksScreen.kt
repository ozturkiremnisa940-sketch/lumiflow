package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LumiMood
import com.example.model.MicroBreakType
import com.example.model.RhythmMode
import com.example.ui.components.LumiMascot
import com.example.ui.components.LumiSectionHeroHeader
import com.example.ui.components.MicroBreakCardsSection
import com.example.ui.theme.LocalLumiColors
import com.example.viewmodel.LumiUiState

@Composable
fun BreaksScreen(
    uiState: LumiUiState,
    onStartMicroBreak: (MicroBreakType) -> Unit,
    onStartQuickEyeRest: () -> Unit,
    onSwitchToGentleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lumiColors = LocalLumiColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LumiSectionHeroHeader(
                title = "🌿 Mola & Nefes",
                subtitle = "${uiState.petName} nefes ve esneme egzersizlerinde sana canlı eşlik eder.",
                badgeEmoji = "🧘",
                badgeText = "${uiState.todaySummary.microBreakCount} mola"
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LumiMascot(
                            animal = uiState.mascotAnimal,
                            petName = uiState.petName,
                            mood = LumiMood.CALM,
                            size = 66.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Birlikte Dinlenelim",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Kısa bir mola zihnini tazeler. Nefes alırken ben de seninle nefes alacağım!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Dedicated 20-20-20 Quick Eye Rest Spotlight Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, lumiColors.softPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eye_rest_2020_spotlight_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(lumiColors.softLilac, MaterialTheme.colorScheme.surface)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = lumiColors.royalPurple,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.RemoveRedEye,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "20-20-20 Ekran Koruması",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = lumiColors.royalPurpleDark
                                    )
                                    Text(
                                        text = "20 sn uzağa bak · +5 Bonus XP kazan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = lumiColors.mintSoft
                            ) {
                                Text(
                                    text = "👀 ${uiState.lumiState.eyeRest2020Count}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = lumiColors.mintDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onStartQuickEyeRest,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = lumiColors.royalPurple,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("breaks_quick_eye_rest_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Şimdi 20 sn Göz Dinlendir", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Guided 45-60s Micro Break Studio Cards + Return Feedback Banner
        item {
            MicroBreakCardsSection(
                petName = uiState.petName,
                returnFeedbackBanner = uiState.returnFeedbackBanner,
                onStartMicroBreak = onStartMicroBreak,
                onSwitchToGentleMode = onSwitchToGentleMode
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
