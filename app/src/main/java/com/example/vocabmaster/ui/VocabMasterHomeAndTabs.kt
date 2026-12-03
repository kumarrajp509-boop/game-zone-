package com.example.vocabmaster.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vocabmaster.model.VocabDifficulty
import com.example.vocabmaster.model.VocabLearnFilter
import com.example.vocabmaster.model.VocabQuizEngine
import com.example.vocabmaster.model.VocabTab
import com.example.vocabmaster.model.VocabTopic
import com.example.vocabmaster.model.VocabUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun VocabMasterDashboardScreen(
    uiState: VocabUiState,
    playerName: String,
    onBackToHub: () -> Unit,
    onSelectTab: (VocabTab) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onStartLevel: (Int) -> Unit,
    onStartRandom: (Boolean) -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartDifficulty: (VocabDifficulty) -> Unit,
    onStartTopic: (String, String) -> Unit,
    onStartSscExam: () -> Unit,
    onStartRetryWrong: () -> Unit,
    onUpdateSearch: (String) -> Unit,
    onSelectLearnFilter: (VocabLearnFilter) -> Unit,
    onSpeakWord: (String) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onToggleSaveWord: (String) -> Unit,
    onImportJsonUri: (Uri) -> Unit,
    onDeleteImportedPack: (String) -> Unit,
    onClearToast: () -> Unit,
) {
    val palette = rememberVocabPalette(uiState.progress.darkModeOverride)

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportJsonUri(uri)
    }

    BackHandler { onBackToHub() }

    val toast = uiState.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2600L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                VocabTopHeader(
                    playerName = playerName,
                    totalQuestions = uiState.totalAvailableQuestions,
                    palette = palette,
                    onBack = onBackToHub,
                    onToggleTheme = { onToggleDarkMode(palette.isDark) },
                )
            },
            bottomBar = {
                VocabBottomBar(
                    activeTab = uiState.activeTab,
                    palette = palette,
                    onSelectTab = onSelectTab,
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!uiState.isLoaded) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = palette.accentCyan)
                            Text("Loading Vocabulary Master Bank...", color = palette.textSecondary)
                        }
                    }
                } else if (uiState.loadError != null) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        Text(uiState.loadError, color = palette.accentRed, textAlign = TextAlign.Center)
                    }
                } else {
                    when (uiState.activeTab) {
                        VocabTab.HOME -> VocabHomeTabContent(
                            uiState = uiState,
                            palette = palette,
                            onStartDailyChallenge = onStartDailyChallenge,
                            onOpenDaily20Words = {
                                onSelectLearnFilter(VocabLearnFilter.DAILY_20)
                                onSelectTab(VocabTab.LEARN)
                            },
                            onStartRandom = onStartRandom,
                            onStartSscExam = onStartSscExam,
                            onStartRetryWrong = onStartRetryWrong,
                            onStartDifficulty = onStartDifficulty,
                            onStartTopic = onStartTopic,
                            onOpenLevels = { onSelectTab(VocabTab.LEVELS) },
                        )

                        VocabTab.LEVELS -> VocabLevelsTabContent(
                            uiState = uiState,
                            palette = palette,
                            onStartLevel = onStartLevel,
                        )

                        VocabTab.LEARN -> VocabLearnTabContent(
                            uiState = uiState,
                            palette = palette,
                            onUpdateSearch = onUpdateSearch,
                            onSelectFilter = onSelectLearnFilter,
                            onSpeakWord = onSpeakWord,
                            onToggleBookmark = onToggleBookmark,
                            onToggleSaveWord = onToggleSaveWord,
                        )

                        VocabTab.PROGRESS -> VocabProgressTabContent(
                            uiState = uiState,
                            palette = palette,
                            onStartRetryWrong = onStartRetryWrong,
                            onPickJsonToImport = {
                                jsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onDeleteImportedPack = onDeleteImportedPack,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = toast != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 18.dp, end = 18.dp),
        ) {
            if (toast != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.2.dp, palette.accentCyan),
                    shadowElevation = 8.dp,
                ) {
                    Text(
                        text = toast,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabTopHeader(
    playerName: String,
    totalQuestions: Int,
    palette: VocabPalette,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .testTag("vocab_back_to_hub_btn"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = palette.textPrimary)
            }
            Column {
                Text(
                    text = "VOCABULARY MASTER",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp),
                    color = palette.textPrimary,
                )
                Text(
                    text = "$playerName • $totalQuestions Verified Words",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentCyan,
                )
            }
        }

        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .testTag("vocab_theme_toggle_btn"),
        ) {
            Icon(
                imageVector = if (palette.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Toggle Dark or Light Mode",
                tint = palette.accentGold,
            )
        }
    }
}

@Composable
private fun VocabBottomBar(
    activeTab: VocabTab,
    palette: VocabPalette,
    onSelectTab: (VocabTab) -> Unit,
) {
    Surface(
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.border),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            VocabTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon = when (tab) {
                    VocabTab.HOME -> Icons.Filled.Home
                    VocabTab.LEVELS -> Icons.Filled.GridView
                    VocabTab.LEARN -> Icons.Filled.Book
                    VocabTab.PROGRESS -> Icons.Filled.BarChart
                }
                val tint = if (selected) palette.accentCyan else palette.textSecondary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) palette.accentCyan.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 6.dp)
                        .testTag("vocab_tab_${tab.name.lowercase()}"),
                ) {
                    Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(21.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = tint,
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabHomeTabContent(
    uiState: VocabUiState,
    palette: VocabPalette,
    onStartDailyChallenge: () -> Unit,
    onOpenDaily20Words: () -> Unit,
    onStartRandom: (Boolean) -> Unit,
    onStartSscExam: () -> Unit,
    onStartRetryWrong: () -> Unit,
    onStartDifficulty: (VocabDifficulty) -> Unit,
    onStartTopic: (String, String) -> Unit,
    onOpenLevels: () -> Unit,
) {
    val progress = uiState.progress
    val dailyDoneToday = progress.lastDailyChallengeDate == uiState.todayDateKey

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Live Metrics Strip
        item(key = "vocab_stats_strip") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                VocabMetricPill("Bank", "${uiState.totalAvailableQuestions}", palette.accentCyan, palette, Modifier.weight(1f))
                VocabMetricPill("Accuracy", "${progress.overallAccuracy}%", palette.accentGreen, palette, Modifier.weight(1f))
                VocabMetricPill("Streak", "${progress.dailyStreak}🔥", palette.accentGold, palette, Modifier.weight(1f))
                VocabMetricPill("Saved", "${progress.savedVocabWords.size}", palette.accentPurple, palette, Modifier.weight(1f))
            }
        }

        // 2. Daily Vocabulary Challenge Hero Card
        item(key = "vocab_daily_banner") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(palette.accentCyan, palette.accentPurple, palette.accentGold))),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAILY VOCABULARY CHALLENGE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                                color = palette.accentGold,
                            )
                            Text(
                                text = "SSC CGL • CHSL • CPO • MTS",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = if (dailyDoneToday) "Completed today! Replay anytime to improve accuracy." else "25 timed questions (15s each) + Daily 20 new words with Hindi meanings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onStartDailyChallenge,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041428)),
                            modifier = Modifier
                                .weight(1.2f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("vocab_daily_quiz_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Daily Quiz", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onOpenDaily20Words,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, palette.accentGold),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("vocab_daily_20_btn"),
                        ) {
                            Text("Daily 20 Words", color = palette.accentGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Core Quiz Modes (Random 25, Practice Mode, SSC Exam Mode, Level-Wise, Retry Wrong)
        item(key = "vocab_modes_title") {
            Text(
                text = "Quiz Modes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            )
        }

        item(key = "vocab_modes_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    VocabModeCard(
                        title = "Random 25",
                        subtitle = "15s Timed Mix",
                        accent = palette.accentCyan,
                        icon = Icons.Filled.Shuffle,
                        palette = palette,
                        onClick = { onStartRandom(true) },
                        modifier = Modifier.weight(1f).testTag("vocab_mode_random"),
                    )
                    VocabModeCard(
                        title = "Level-Wise",
                        subtitle = "20 Levels × 25 Q",
                        accent = palette.accentPurple,
                        icon = Icons.Filled.GridView,
                        palette = palette,
                        onClick = onOpenLevels,
                        modifier = Modifier.weight(1f).testTag("vocab_mode_levels"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    VocabModeCard(
                        title = "SSC CGL Exam",
                        subtitle = "+2 / -0.5 Marking",
                        accent = palette.accentGold,
                        icon = Icons.Filled.EmojiEvents,
                        palette = palette,
                        onClick = onStartSscExam,
                        modifier = Modifier.weight(1f).testTag("vocab_mode_exam"),
                    )
                    VocabModeCard(
                        title = "Practice Mode",
                        subtitle = "Relaxed • Untimed",
                        accent = palette.accentGreen,
                        icon = Icons.Filled.Timer,
                        palette = palette,
                        onClick = { onStartRandom(false) },
                        modifier = Modifier.weight(1f).testTag("vocab_mode_practice"),
                    )
                }
                // Retry Wrong Questions revision banner
                Surface(
                    onClick = onStartRetryWrong,
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    border = BorderStroke(1.2.dp, palette.accentRed.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().testTag("vocab_retry_wrong_banner"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.accentRed, modifier = Modifier.size(24.dp))
                            Column {
                                Text("Revision • Retry Wrong Questions", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (progress.wrongQuestionIds.isEmpty()) "All clear! Missed quiz words will appear here." else "${progress.wrongQuestionIds.size} wrong question(s) waiting to be mastered",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                        Text("DRILL", style = MaterialTheme.typography.labelLarge, color = palette.accentRed, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // 4. Difficulty Levels (Easy 150 / Moderate 200 / Hard 150)
        item(key = "vocab_diff_section") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                Text(
                    text = "Difficulty Levels",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DifficultyChipCard("Easy", "${uiState.easyCount} Qs", "आसान", palette.accentGreen, palette, { onStartDifficulty(VocabDifficulty.EASY) }, Modifier.weight(1f).testTag("vocab_diff_easy"))
                    DifficultyChipCard("Moderate", "${uiState.moderateCount} Qs", "मध्यम", palette.accentGold, palette, { onStartDifficulty(VocabDifficulty.MODERATE) }, Modifier.weight(1f).testTag("vocab_diff_moderate"))
                    DifficultyChipCard("Hard", "${uiState.hardCount} Qs", "कठिन", palette.accentRed, palette, { onStartDifficulty(VocabDifficulty.HARD) }, Modifier.weight(1f).testTag("vocab_diff_hard"))
                }
            }
        }

        // 5. SSC CGL Topic-Wise Dashboard
        item(key = "vocab_topics_section") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                Text(
                    text = "SSC CGL Topics & Categories",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                )
                val topics = remember { VocabTopic.entries }
                val pairs = remember(topics) { topics.chunked(2) }
                pairs.forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { topic ->
                            val count = if (topic == VocabTopic.ALL) {
                                uiState.totalAvailableQuestions
                            } else {
                                uiState.allQuestions.count { it.topic.equals(topic.key, ignoreCase = true) }
                            }
                            Surface(
                                onClick = { onStartTopic(topic.key, topic.label) },
                                shape = RoundedCornerShape(15.dp),
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 62.dp)
                                    .testTag("vocab_topic_${topic.name.lowercase()}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                ) {
                                    Text(topic.emoji, fontSize = 20.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(topic.label, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = if (count > 0) "$count Qs" else "Mixed Practice",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.accentCyan,
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabLevelsTabContent(
    uiState: VocabUiState,
    palette: VocabPalette,
    onStartLevel: (Int) -> Unit,
) {
    val maxLevel = remember(uiState.allQuestions) {
        (uiState.allQuestions.maxOfOrNull { it.level } ?: 20).coerceAtLeast(20)
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "levels_header") {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                Text("Level-Wise Vocabulary Tests", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                Text("25 unique questions per level • Easy (1–6), Moderate (7–14), Hard (15–20)", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }

        val groups = listOf(
            Triple("Easy Levels (1–6) • 150 Words", 1..6, palette.accentGreen),
            Triple("Moderate Levels (7–14) • 200 Words", 7..14, palette.accentGold),
            Triple("Hard Levels (15–$maxLevel) • 150+ Words", 15..maxLevel, palette.accentRed),
        )

        groups.forEach { (title, range, color) ->
            item(key = "group_$title") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = color)
                    val levels = range.toList()
                    levels.chunked(2).forEach { rowLevels ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowLevels.forEach { lv ->
                                val bestAcc = uiState.progress.completedLevelScores[lv]
                                val count = uiState.allQuestions.count { it.level == lv }
                                Surface(
                                    onClick = { onStartLevel(lv) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.card,
                                    border = BorderStroke(1.2.dp, if (bestAcc != null) color else palette.border),
                                    modifier = Modifier.weight(1f).testTag("vocab_level_$lv"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(12.dp),
                                    ) {
                                        Column {
                                            Text("Level $lv", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, fontWeight = FontWeight.ExtraBold)
                                            Text(
                                                text = if (bestAcc != null) "Best: $bestAcc%" else "$count Questions",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (bestAcc != null) color else palette.textSecondary,
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(color.copy(alpha = 0.18f)),
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Start Level $lv", tint = color, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (rowLevels.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabLearnTabContent(
    uiState: VocabUiState,
    palette: VocabPalette,
    onUpdateSearch: (String) -> Unit,
    onSelectFilter: (VocabLearnFilter) -> Unit,
    onSpeakWord: (String) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onToggleSaveWord: (String) -> Unit,
) {
    val daily20 = remember(uiState.allQuestions, uiState.todayDateKey) {
        VocabQuizEngine.selectDailyNewWords(uiState.allQuestions, uiState.todayDateKey)
    }

    val filteredList = remember(
        uiState.allQuestions,
        uiState.learnFilter,
        uiState.searchQuery,
        uiState.progress.bookmarkedQuestionIds,
        uiState.progress.savedVocabWords,
        daily20,
    ) {
        val base = when (uiState.learnFilter) {
            VocabLearnFilter.ALL -> uiState.allQuestions
            VocabLearnFilter.DAILY_20 -> daily20
            VocabLearnFilter.MY_VOCAB -> uiState.allQuestions.filter { it.word.lowercase() in uiState.progress.savedVocabWords }
            VocabLearnFilter.BOOKMARKS -> uiState.allQuestions.filter { it.id in uiState.progress.bookmarkedQuestionIds }
            VocabLearnFilter.EASY -> uiState.allQuestions.filter { it.difficulty == VocabDifficulty.EASY }
            VocabLearnFilter.MODERATE -> uiState.allQuestions.filter { it.difficulty == VocabDifficulty.MODERATE }
            VocabLearnFilter.HARD -> uiState.allQuestions.filter { it.difficulty == VocabDifficulty.HARD }
        }
        val q = uiState.searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.word.lowercase().contains(q) ||
                it.hindi.lowercase().contains(q) ||
                it.synonyms.any { s -> s.lowercase().contains(q) } ||
                it.antonyms.any { a -> a.lowercase().contains(q) }
        }
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "learn_search") {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onUpdateSearch,
                placeholder = { Text("Search English word, Hindi meaning, synonym...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = palette.accentCyan) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onUpdateSearch("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = palette.textSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedBorderColor = palette.accentCyan,
                    unfocusedBorderColor = palette.border,
                    focusedContainerColor = palette.card,
                    unfocusedContainerColor = palette.card,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("vocab_search_input"),
            )
        }

        item(key = "learn_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                items(VocabLearnFilter.entries) { filter ->
                    val selected = filter == uiState.learnFilter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) palette.accentCyan else palette.card,
                        border = BorderStroke(1.dp, if (selected) palette.accentCyan else palette.border),
                        modifier = Modifier.testTag("vocab_filter_${filter.name.lowercase()}"),
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color(0xFF041428) else palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        item(key = "learn_count") {
            Text(
                text = "Showing ${filteredList.size} word(s) • Tap speaker icon to hear pronunciation",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            )
        }

        if (filteredList.isEmpty()) {
            item(key = "learn_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("No matching words found", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Text("Try another search word or tap Star/Bookmark during quizzes to save words here.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(filteredList, key = { "learn_${it.id}" }) { q ->
                VocabWordDetailCard(
                    question = q,
                    isBookmarked = q.id in uiState.progress.bookmarkedQuestionIds,
                    isSavedToMyVocab = q.word.lowercase() in uiState.progress.savedVocabWords,
                    palette = palette,
                    onSpeakWord = onSpeakWord,
                    onToggleBookmark = { onToggleBookmark(q.id) },
                    onToggleSaveWord = { onToggleSaveWord(q.word) },
                    modifier = Modifier.widthIn(max = 580.dp),
                )
            }
        }
    }
}

@Composable
private fun VocabProgressTabContent(
    uiState: VocabUiState,
    palette: VocabPalette,
    onStartRetryWrong: () -> Unit,
    onPickJsonToImport: () -> Unit,
    onDeleteImportedPack: (String) -> Unit,
) {
    val progress = uiState.progress
    val last7Days = remember(progress.dailyActivity) {
        val fmtKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtDay = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        (0..6).map {
            val k = fmtKey.format(cal.time)
            val label = fmtDay.format(cal.time)
            val act = progress.dailyActivity[k]
            cal.add(Calendar.DAY_OF_YEAR, 1)
            Triple(label, act?.attempted ?: 0, act?.correct ?: 0)
        }
    }
    val maxDayAttempts = (last7Days.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Overview Stats Card
        item(key = "prog_overview") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.2.dp, palette.accentCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    Text("Your Vocabulary Progress", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        VocabMetricPill("Attempted", "${progress.totalAttempted}", palette.accentCyan, palette, Modifier.weight(1f))
                        VocabMetricPill("Accuracy", "${progress.overallAccuracy}%", palette.accentGreen, palette, Modifier.weight(1f))
                        VocabMetricPill("Best Score", "${progress.bestScore}", palette.accentGold, palette, Modifier.weight(1f))
                        VocabMetricPill("Streak", "${progress.dailyStreak}d", palette.accentPurple, palette, Modifier.weight(1f))
                    }
                    Text(
                        text = "Levels Completed: ${progress.completedLevelScores.size}/20 • Bookmarks: ${progress.bookmarkedQuestionIds.size} • Saved Words: ${progress.savedVocabWords.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
        }

        // 2. Weekly Progress Bar Chart
        item(key = "prog_weekly_chart") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Text("Weekly Progress Chart (Last 7 Days)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                    ) {
                        last7Days.forEach { (dayLabel, attempted, correct) ->
                            val frac = (attempted.toFloat() / maxDayAttempts.toFloat()).coerceIn(0f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            ) {
                                Text("$attempted", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = palette.accentCyan)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height((64f * frac).dp.coerceAtLeast(6.dp))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            if (attempted > 0) {
                                                Brush.verticalGradient(listOf(palette.accentCyan, palette.accentPurple))
                                            } else {
                                                Brush.verticalGradient(listOf(palette.track, palette.track))
                                            },
                                        ),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(dayLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 3. Topic-Wise Performance & Revision
        item(key = "prog_topics") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Text("Topic-Wise Performance", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    if (progress.topicStats.isEmpty()) {
                        Text("Complete your first quiz to see topic-wise accuracy & weak area coaching.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    } else {
                        progress.topicStats.values.sortedBy { it.accuracyPercent }.forEach { stat ->
                            val barColor = when {
                                stat.accuracyPercent >= 75 -> palette.accentGreen
                                stat.accuracyPercent >= 50 -> palette.accentGold
                                else -> palette.accentRed
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(stat.topic, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("${stat.correct}/${stat.attempted} (${stat.accuracyPercent}%)", style = MaterialTheme.typography.labelSmall, color = barColor, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { stat.accuracyPercent / 100f },
                                    color = barColor,
                                    trackColor = palette.track,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                )
                            }
                        }
                    }

                    if (progress.wrongQuestionIds.isNotEmpty()) {
                        Button(
                            onClick = onStartRetryWrong,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                        ) {
                            Text("Revise ${progress.wrongQuestionIds.size} Wrong Question(s)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Separate JSON Question Database & Import Tool
        item(key = "prog_json_import") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.2.dp, palette.accentPurple.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Text("JSON Vocabulary Database Manager", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                    Text(
                        text = "Built-in Bank: ${uiState.builtInCount} verified words (vocabulary_master_500.json)\nTotal Active Bank: ${uiState.totalAvailableQuestions} questions\nImport additional SSC JSON parts anytime without rebuilding the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )

                    if (uiState.importProgress.isImporting) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(uiState.importProgress.statusText, style = MaterialTheme.typography.labelSmall, color = palette.accentCyan)
                            LinearProgressIndicator(
                                progress = { uiState.importProgress.progressFraction },
                                color = palette.accentCyan,
                                trackColor = palette.track,
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            )
                        }
                    }

                    Button(
                        onClick = onPickJsonToImport,
                        enabled = !uiState.importProgress.isImporting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("vocab_import_json_btn"),
                    ) {
                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import JSON Question Pack", fontWeight = FontWeight.Bold)
                    }

                    uiState.importedPacks.forEach { pack ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.track)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pack.fileName, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${pack.questionCount} questions imported", style = MaterialTheme.typography.labelSmall, color = palette.accentGreen)
                            }
                            IconButton(onClick = { onDeleteImportedPack(pack.fileName) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete pack", tint = palette.accentRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabMetricPill(
    label: String,
    value: String,
    accent: Color,
    palette: VocabPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = palette.textSecondary)
    }
}

@Composable
private fun VocabModeCard(
    title: String,
    subtitle: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: VocabPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier.defaultMinSize(minHeight = 76.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun DifficultyChipCard(
    title: String,
    countText: String,
    hindiTag: String,
    accent: Color,
    palette: VocabPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = accent)
            Text(hindiTag, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
            Text(countText, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
    }
}
