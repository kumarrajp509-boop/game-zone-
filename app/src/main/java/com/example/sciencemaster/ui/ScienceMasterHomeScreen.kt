package com.example.sciencemaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sciencemaster.model.ScienceDifficultyTier
import com.example.sciencemaster.model.ScienceGameMode
import com.example.sciencemaster.model.ScienceMasterUiState
import com.example.sciencemaster.model.ScienceSubject
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val LabBgTop = Color(0xFF071327)
private val LabBgMid = Color(0xFF0B1C38)
private val LabBgBottom = Color(0xFF14112E)

@Composable
fun ScienceHubHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF071A33), Color(0xFF121842), Color(0xFF1D0F38)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )

        // Subtle lab hexagonal grid dots
        val dotColor = Color(0xFF00E5FF).copy(alpha = 0.12f)
        val stepX = w / 12f
        val stepY = h / 6f
        for (ix in 1..11) {
            for (iy in 1..5) {
                drawCircle(
                    color = dotColor,
                    radius = 2.2f,
                    center = Offset(ix * stepX, iy * stepY),
                )
            }
        }

        // Left glowing Physics Atom
        val atomCenter = Offset(w * 0.22f, h * 0.48f)
        val rx = minOf(w, h) * 0.34f
        val ry = rx * 0.38f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.35f), Color.Transparent),
                center = atomCenter,
                radius = rx * 1.1f,
            ),
            radius = rx * 1.1f,
            center = atomCenter,
        )
        listOf(0f, 60f, 120f).forEach { deg ->
            rotate(degrees = deg, pivot = atomCenter) {
                drawOval(
                    color = Color(0xFF00E5FF).copy(alpha = 0.85f),
                    topLeft = Offset(atomCenter.x - rx, atomCenter.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3f),
                )
            }
        }
        drawCircle(color = Color(0xFFFFD54F), radius = 9f, center = atomCenter)
        drawCircle(color = Color(0xFF00E5FF), radius = 5f, center = Offset(atomCenter.x + rx * 0.82f, atomCenter.y - ry * 0.45f))

        // Center Chemistry Flask
        val flaskCenterX = w * 0.54f
        val flaskTopY = h * 0.18f
        val flaskBottomY = h * 0.78f
        val flaskPath = Path().apply {
            moveTo(flaskCenterX - 16f, flaskTopY)
            lineTo(flaskCenterX + 16f, flaskTopY)
            lineTo(flaskCenterX + 16f, flaskTopY + h * 0.16f)
            lineTo(flaskCenterX + 50f, flaskBottomY)
            lineTo(flaskCenterX - 50f, flaskBottomY)
            lineTo(flaskCenterX - 16f, flaskTopY + h * 0.16f)
            close()
        }
        drawPath(
            path = flaskPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF6EC7).copy(alpha = 0.18f), Color(0xFFFF6EC7).copy(alpha = 0.65f)),
                startY = flaskTopY,
                endY = flaskBottomY,
            ),
        )
        drawPath(
            path = flaskPath,
            color = Color(0xFFFF6EC7),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round),
        )
        // Bubbles inside flask
        drawCircle(color = Color.White.copy(alpha = 0.75f), radius = 5f, center = Offset(flaskCenterX - 10f, flaskBottomY - 20f))
        drawCircle(color = Color(0xFF00E5FF), radius = 4f, center = Offset(flaskCenterX + 12f, flaskBottomY - 32f))
        drawCircle(color = Color(0xFFFFD54F), radius = 3.5f, center = Offset(flaskCenterX, flaskTopY - 10f))

        // Right Biology DNA Double Helix
        val dnaCenterX = w * 0.82f
        val dnaTop = h * 0.14f
        val dnaHeight = h * 0.68f
        val amp = 24f
        val strand1 = Path()
        val strand2 = Path()
        val steps = 28
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val y = dnaTop + t * dnaHeight
            val angle = t * 2.5 * Math.PI
            val x1 = dnaCenterX + (sin(angle) * amp).toFloat()
            val x2 = dnaCenterX - (sin(angle) * amp).toFloat()
            if (i == 0) {
                strand1.moveTo(x1, y)
                strand2.moveTo(x2, y)
            } else {
                strand1.lineTo(x1, y)
                strand2.lineTo(x2, y)
            }
            if (i % 4 == 0) {
                drawLine(
                    color = Color(0xFF3DFF9C).copy(alpha = 0.55f),
                    start = Offset(x1, y),
                    end = Offset(x2, y),
                    strokeWidth = 2.5f,
                )
            }
        }
        drawPath(strand1, color = Color(0xFF3DFF9C), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawPath(strand2, color = Color(0xFF00E5FF), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    }
}

@Composable
fun ScienceMasterHomeScreen(
    uiState: ScienceMasterUiState,
    onBackToHub: () -> Unit,
    onSelectTier: (ScienceDifficultyTier) -> Unit,
    onStartLevel: (Int) -> Unit,
    onContinueUnlocked: () -> Unit,
    onStartSpecialMode: (ScienceGameMode) -> Unit,
    onOpenSheet: (ScienceSheetKind) -> Unit,
    onClearToast: () -> Unit,
) {
    BackHandler { onBackToHub() }

    val toast = uiState.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2800L)
            onClearToast()
        }
    }

    val profile = uiState.profile
    val selectedTier = uiState.selectedTier
    val tierLevels = selectedTier.levelRange.toList()
    val tierCompletedCount = tierLevels.count { it in profile.completedLevels }
    val dailyDoneToday = uiState.todayDateKey in profile.completedDailyDates

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(LabBgTop, LabBgMid, LabBgBottom))),
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Bar
            item(key = "science_top_bar") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBackToHub,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPanelSurface.copy(alpha = 0.85f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .testTag("science_back_to_hub_button"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "गेम ज़ोन पर वापस जाएँ",
                                tint = PrismWhite,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "विज्ञान मास्टर क्विज़",
                                style = MaterialTheme.typography.titleLarge,
                                color = PrismWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${profile.rankTitleHi} • 4,500 हिंदी प्रश्न",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onOpenSheet(ScienceSheetKind.ACHIEVEMENTS) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPanelSurface.copy(alpha = 0.85f))
                                .border(1.dp, VictoryGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .testTag("science_achievements_button"),
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = "उपलब्धियाँ देखें",
                                tint = VictoryGold,
                            )
                        }
                        IconButton(
                            onClick = { onOpenSheet(ScienceSheetKind.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPanelSurface.copy(alpha = 0.85f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .testTag("science_settings_button"),
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "सेटिंग्स खोलें",
                                tint = NeonCyan,
                            )
                        }
                    }
                }
            }

            // Hero Campaign Card
            item(key = "science_hero_card") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian.copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(NeonCyan, Color(0xFFFF6EC7), Color(0xFF3DFF9C))),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ScienceSubject.entries.forEach { subj ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = subj.containerTint,
                                    border = BorderStroke(1.dp, subj.accentColor.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
                                    ) {
                                        Text(subj.emoji, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = subj.shortHindi,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = subj.accentColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // Stats Strip
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MetricPill("कुल स्कोर", "${profile.totalScore}", VictoryGold, Modifier.weight(1f))
                            MetricPill("पूर्ण लेवल", "${profile.completedLevels.size}/150", NeonCyan, Modifier.weight(1f))
                            MetricPill("सटीकता", "${profile.accuracyPercent}%", Color(0xFF3DFF9C), Modifier.weight(1f))
                            MetricPill("स्ट्रीक", "${profile.bestStreak}🔥", Color(0xFFFF8A4C), Modifier.weight(1f))
                        }

                        val currentTier = ScienceDifficultyTier.forLevel(profile.unlockedLevel)
                        Button(
                            onClick = onContinueUnlocked,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = SpaceBlack,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("science_continue_level_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "लेवल ${profile.unlockedLevel} खेलें (${currentTier.hindiLabel}) • 30 प्रश्न",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // 9 Special Game Modes Section
            item(key = "special_modes_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Text(
                        text = "⚡ विशेष विज्ञान गेम मोड्स (9 मोड्स)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrismWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "विषय-वार क्विज़, दैनिक चुनौती, 15s स्पीड, अभ्यास, परीक्षा एवं अनंत मोड",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSilver,
                    )
                }
            }

            item(key = "special_modes_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    items(ScienceGameMode.specialModes, key = { it.name }) { mode ->
                        val isDailyDone = mode == ScienceGameMode.DAILY_CHALLENGE && dailyDoneToday
                        Surface(
                            onClick = { onStartSpecialMode(mode) },
                            shape = RoundedCornerShape(20.dp),
                            color = GlassPanelSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, mode.accentColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .width(196.dp)
                                .defaultMinSize(minHeight = 132.dp)
                                .testTag("science_mode_${mode.name.lowercase()}"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(mode.emoji, fontSize = 24.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(mode.accentColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = when {
                                                isDailyDone -> "पूर्ण ✓"
                                                mode.isEndless -> "∞ अनंत"
                                                !mode.hasTimer -> "बिना समय"
                                                else -> "${mode.questionCount} प्रश्न"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = mode.accentColor,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = mode.titleHi,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrismWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = mode.subtitleHi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSilver,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 150-Level Progress Map Header + Tier Tabs
            item(key = "level_map_header") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "🗺️ 150-लेवल विज्ञान प्रोग्रेस मैप",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrismWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${profile.completedLevels.size}/150 पूर्ण",
                            style = MaterialTheme.typography.labelMedium,
                            color = VictoryGold,
                        )
                    }

                    // 5 Difficulty Tier Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ScienceDifficultyTier.entries, key = { it.name }) { tier ->
                            val selected = tier == selectedTier
                            Surface(
                                onClick = { onSelectTier(tier) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) tier.accentColor else GlassPanelSurface.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) tier.accentColor else tier.accentColor.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("science_tier_${tier.name.lowercase()}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = tier.hindiLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) SpaceBlack else PrismWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "लेवल ${tier.levelRange.first}–${tier.levelRange.last}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) SpaceBlack.copy(alpha = 0.8f) else MistSilver,
                                    )
                                }
                            }
                        }
                    }

                    // Tier Info & Progress Bar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GlassPanelSurface.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, selectedTier.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${selectedTier.hindiLabel} • ${selectedTier.subtitleHi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = selectedTier.accentColor,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "$tierCompletedCount/30",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrismWhite,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (tierCompletedCount / 30f).coerceIn(0f, 1f) },
                                color = selectedTier.accentColor,
                                trackColor = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }
            }

            // 5-Column Interactive Level Grid (6 rows of 5 = 30 levels for selected tier)
            val rows = tierLevels.chunked(5)
            items(rows.size, key = { "tier_${selectedTier.name}_row_$it" }) { rowIdx ->
                val rowLevels = rows[rowIdx]
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    rowLevels.forEach { lvl ->
                        val isCompleted = lvl in profile.completedLevels
                        val isUnlocked = lvl <= profile.unlockedLevel
                        val isCurrent = lvl == profile.unlockedLevel
                        val best = profile.levelBestScores[lvl] ?: 0

                        LevelMapTile(
                            levelNumber = lvl,
                            isCompleted = isCompleted,
                            isUnlocked = isUnlocked,
                            isCurrent = isCurrent,
                            bestScore = best,
                            accentColor = selectedTier.accentColor,
                            onClick = { onStartLevel(lvl) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        // Loading overlay while fetching level JSON
        if (uiState.isLoadingSession) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.65f)),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.dp, NeonCyan),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                        Text("प्रश्न तैयार किए जा रहे हैं...", color = PrismWhite, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }

        // Toast Banner
        if (toast != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepObsidian.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, VictoryGold),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
            ) {
                Text(
                    text = toast,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VictoryGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GlassPanelSurface.copy(alpha = 0.8f))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LevelMapTile(
    levelNumber: Int,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    bestScore: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isCurrent -> accentColor.copy(alpha = 0.22f)
        isCompleted -> Color(0xFF0E352A)
        isUnlocked -> GlassPanelSurface.copy(alpha = 0.85f)
        else -> Color(0xFF0C1222).copy(alpha = 0.72f)
    }
    val borderColor = when {
        isCurrent -> accentColor
        isCompleted -> Color(0xFF3DFF9C).copy(alpha = 0.75f)
        isUnlocked -> NeonCyan.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.1f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (isCurrent) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("science_level_tile_$levelNumber"),
    ) {
        if (!isUnlocked) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "लेवल $levelNumber लॉक है",
                tint = MistSilver.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "$levelNumber",
                style = MaterialTheme.typography.labelMedium,
                color = MistSilver.copy(alpha = 0.5f),
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "$levelNumber",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCurrent) accentColor else PrismWhite,
                    fontWeight = FontWeight.Bold,
                )
                if (isCompleted) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "लेवल $levelNumber पूर्ण",
                        tint = Color(0xFF3DFF9C),
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Text(
                text = when {
                    bestScore > 0 -> "$bestScore"
                    isCurrent -> "खेलें"
                    else -> "अनलॉक"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    bestScore > 0 -> VictoryGold
                    isCurrent -> accentColor
                    else -> MistSilver
                },
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}
