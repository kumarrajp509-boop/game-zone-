package com.example.squaremaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.squaremaster.model.SquareAppTab
import com.example.squaremaster.model.SquareCatalog
import com.example.squaremaster.model.SquareEntry
import com.example.squaremaster.model.SquareLearnFilter
import com.example.squaremaster.model.SquareLevelTier
import com.example.squaremaster.model.SquareMasterUiState
import kotlinx.coroutines.delay

internal data class SquareThemeColors(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val accentBlue: Color,
    val accentGold: Color,
    val borderSubtle: Color,
    val trackBg: Color,
)

internal fun squareThemeFor(isDark: Boolean): SquareThemeColors = if (isDark) {
    SquareThemeColors(
        bgTop = Color(0xFF070A18),
        bgMid = Color(0xFF0C1230),
        bgBottom = Color(0xFF150E2F),
        cardSurface = Color(0xD9101936),
        cardElevated = Color(0xF0152147),
        textPrimary = Color(0xFFF5F8FF),
        textSecondary = Color(0xFF9FB2DA),
        accentCyan = Color(0xFF00E5FF),
        accentPurple = Color(0xFFB36BFF),
        accentBlue = Color(0xFF3E8BFF),
        accentGold = Color(0xFFFFCA3A),
        borderSubtle = Color(0x4D4F8BFF),
        trackBg = Color(0xFF1C274B),
    )
} else {
    SquareThemeColors(
        bgTop = Color(0xFFF0F5FF),
        bgMid = Color(0xFFE7EEFF),
        bgBottom = Color(0xFFF3ECFF),
        cardSurface = Color(0xF5FFFFFF),
        cardElevated = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF0F1833),
        textSecondary = Color(0xFF4F5E85),
        accentCyan = Color(0xFF0088B8),
        accentPurple = Color(0xFF7C3AED),
        accentBlue = Color(0xFF2563EB),
        accentGold = Color(0xFFD97706),
        borderSubtle = Color(0x402563EB),
        trackBg = Color(0xFFD7E2FA),
    )
}

/** Glowing mathematical numbers artwork for the Game Zone Home Screen card. */
@Composable
fun SquareMasterHubHeroArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF081230), Color(0xFF1A1048), Color(0xFF08223A)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
            )
            // Subtle glowing math grid lines
            val gridColor = Color(0xFF00E5FF).copy(alpha = 0.14f)
            val cols = 6
            val rows = 4
            for (c in 1 until cols) {
                drawLine(gridColor, Offset(w * c / cols, 0f), Offset(w * c / cols, h), strokeWidth = 1.5f)
            }
            for (r in 1 until rows) {
                drawLine(gridColor, Offset(0f, h * r / rows), Offset(w, h * r / rows), strokeWidth = 1.5f)
            }
            // Radial cyan & purple energy halos
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF00E5FF).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.45f),
                    radius = w * 0.45f,
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.25f, h * 0.45f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFB36BFF).copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.55f),
                    radius = w * 0.45f,
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.78f, h * 0.55f),
            )
            // Neon rounded tile frames
            val tileW = w * 0.28f
            val tileH = h * 0.50f
            drawRoundRect(
                color = Color(0xFF00E5FF).copy(alpha = 0.7f),
                topLeft = Offset(w * 0.08f, h * 0.24f),
                size = Size(tileW, tileH),
                cornerRadius = CornerRadius(16f, 16f),
                style = Stroke(width = 2.5f),
            )
            drawRoundRect(
                color = Color(0xFFB36BFF).copy(alpha = 0.85f),
                topLeft = Offset(w * 0.36f, h * 0.16f),
                size = Size(tileW, tileH * 1.15f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 3f),
            )
            drawRoundRect(
                color = Color(0xFFFFCA3A).copy(alpha = 0.75f),
                topLeft = Offset(w * 0.66f, h * 0.24f),
                size = Size(tileW, tileH),
                cornerRadius = CornerRadius(16f, 16f),
                style = Stroke(width = 2.5f),
            )
        }

        // Crisp glowing mathematical square tiles overlaid cleanly
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("12²", color = Color(0xFF00E5FF), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("144", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("25²", color = Color(0xFFE0A3FF), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("625", color = Color(0xFFFFCA3A), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("100²", color = Color(0xFFFFCA3A), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text("10000", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun SquareMasterScreen(
    uiState: SquareMasterUiState,
    onBackToHub: () -> Unit,
    onSelectTab: (SquareAppTab) -> Unit,
    onSelectLearnFilter: (SquareLearnFilter) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenNumberDetail: (Int) -> Unit,
    onCloseNumberDetail: () -> Unit,
    onStepDetailNumber: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleLearned: (Int) -> Unit,
    onContinueLearning: () -> Unit,
    onSelectPracticeTier: (SquareLevelTier?) -> Unit,
    onSubmitPracticeAnswer: (Int) -> Unit,
    onNextPracticeQuestion: () -> Unit,
    onResetPractice: () -> Unit,
    onSelectTestLength: (Int) -> Unit,
    onSelectTestTier: (SquareLevelTier?) -> Unit,
    onStartTest: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onSubmitTestAnswer: (Int) -> Unit,
    onNextTestQuestion: () -> Unit,
    onToggleTestPause: () -> Unit,
    onExitTest: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onShowToast: (String) -> Unit,
    onClearToast: () -> Unit,
) {
    val palette = remember(uiState.settings.isDarkMode) {
        squareThemeFor(uiState.settings.isDarkMode)
    }
    val clipboard = LocalClipboardManager.current

    BackHandler {
        when {
            uiState.detailNumber != null -> onCloseNumberDetail()
            uiState.activeTest != null && !uiState.activeTest.isFinished -> onToggleTestPause()
            uiState.activeTest != null -> onExitTest()
            uiState.activeTab != SquareAppTab.LEARN -> onSelectTab(SquareAppTab.LEARN)
            else -> onBackToHub()
        }
    }

    val toast = uiState.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2200L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Compact Top Header with Back, Title, Sound Mute Toggle, Light/Dark Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (uiState.activeTest != null) onExitTest() else onBackToHub()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                            .testTag("square_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Game Zone",
                            tint = palette.textPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SQUARE MASTER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "1 to 100 • ${uiState.profile.learnedPercent}% Learned",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentCyan,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                            .testTag("square_mute_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (uiState.settings.soundEnabled) "Mute sound" else "Unmute sound",
                            tint = if (uiState.settings.soundEnabled) palette.accentCyan else palette.textSecondary,
                        )
                    }
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                            .testTag("square_theme_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (uiState.settings.isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = palette.accentGold,
                        )
                    }
                }
            }

            // 3 Mode Tabs (Learn / Practice / Test) — hidden during active timed test
            if (uiState.activeTest == null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                ) {
                    SquareAppTab.entries.forEach { tab ->
                        val isSelected = tab == uiState.activeTab
                        Surface(
                            onClick = { onSelectTab(tab) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) palette.accentBlue else palette.cardSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.accentCyan else palette.borderSubtle,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("square_tab_${tab.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else palette.textSecondary,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Active Tab Body
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "squareModeSwitch",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { tab ->
                when (tab) {
                    SquareAppTab.LEARN -> SquareLearnModeBody(
                        uiState = uiState,
                        palette = palette,
                        onSelectFilter = onSelectLearnFilter,
                        onUpdateSearch = onUpdateSearch,
                        onOpenDetail = onOpenNumberDetail,
                        onToggleFavorite = onToggleFavorite,
                        onContinueLearning = onContinueLearning,
                        onStartDailyChallenge = onStartDailyChallenge,
                    )

                    SquareAppTab.PRACTICE -> SquarePracticeModeBody(
                        practice = uiState.practice,
                        profile = uiState.profile,
                        palette = palette,
                        onSelectTier = onSelectPracticeTier,
                        onSubmitOption = onSubmitPracticeAnswer,
                        onNextQuestion = onNextPracticeQuestion,
                        onReset = onResetPractice,
                    )

                    SquareAppTab.TEST -> SquareTestModeBody(
                        uiState = uiState,
                        palette = palette,
                        onSelectLength = onSelectTestLength,
                        onSelectTier = onSelectTestTier,
                        onStartTest = onStartTest,
                        onStartDailyChallenge = onStartDailyChallenge,
                        onSubmitAnswer = onSubmitTestAnswer,
                        onNextQuestion = onNextTestQuestion,
                        onTogglePause = onToggleTestPause,
                        onExitTest = onExitTest,
                    )
                }
            }
        }

        // Number Detail Popup Dialog
        val detailNum = uiState.detailNumber
        if (detailNum != null) {
            val entry = SquareCatalog.entryFor(detailNum)
            SquareNumberDetailDialog(
                entry = entry,
                isFavorite = detailNum in uiState.profile.favoriteNumbers,
                isLearned = detailNum in uiState.profile.learnedNumbers,
                palette = palette,
                onCopySquare = {
                    clipboard.setText(AnnotatedString(entry.fullCopySquareText))
                    onShowToast("Copied: ${entry.fullCopySquareText}")
                },
                onCopyAnswer = {
                    clipboard.setText(AnnotatedString(entry.answerText))
                    onShowToast("Copied Answer: ${entry.answerText}")
                },
                onToggleFavorite = { onToggleFavorite(detailNum) },
                onToggleLearned = { onToggleLearned(detailNum) },
                onPrevious = { onStepDetailNumber(-1) },
                onNext = { onStepDetailNumber(1) },
                onDismiss = onCloseNumberDetail,
            )
        }

        // Toast Feedback Banner
        if (toast != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.2.dp, palette.accentCyan),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
            ) {
                Text(
                    text = toast,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.accentCyan,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun SquareLearnModeBody(
    uiState: SquareMasterUiState,
    palette: SquareThemeColors,
    onSelectFilter: (SquareLearnFilter) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onContinueLearning: () -> Unit,
    onStartDailyChallenge: () -> Unit,
) {
    val profile = uiState.profile
    val filteredEntries = remember(uiState.learnFilter, uiState.searchQuery, profile.favoriteNumbers) {
        val byFilter = when (uiState.learnFilter) {
            SquareLearnFilter.ALL -> SquareCatalog.allEntries
            SquareLearnFilter.BEGINNER -> SquareCatalog.allEntries.filter { it.tier == SquareLevelTier.BEGINNER }
            SquareLearnFilter.EASY -> SquareCatalog.allEntries.filter { it.tier == SquareLevelTier.EASY }
            SquareLearnFilter.MEDIUM -> SquareCatalog.allEntries.filter { it.tier == SquareLevelTier.MEDIUM }
            SquareLearnFilter.HARD -> SquareCatalog.allEntries.filter { it.tier == SquareLevelTier.HARD }
            SquareLearnFilter.EXPERT -> SquareCatalog.allEntries.filter { it.tier == SquareLevelTier.EXPERT }
            SquareLearnFilter.FAVORITES -> SquareCatalog.allEntries.filter { it.number in profile.favoriteNumbers }
        }
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) {
            byFilter
        } else {
            byFilter.filter {
                it.number.toString().contains(q) ||
                    it.square.toString().contains(q) ||
                    it.formulaText.contains(q, ignoreCase = true)
            }
        }
    }
    val rows = remember(filteredEntries) { filteredEntries.chunked(4) }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Progress + Continue Learning + Daily Square Challenge Card
        item(key = "learn_hero_strip") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.3.dp, Brush.horizontalGradient(listOf(palette.accentCyan, palette.accentPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mastery Progress",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "${profile.learnedNumbers.size}/100 Squares Learned • ${profile.favoriteNumbers.size} Favorites",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                        Text(
                            text = "${profile.learnedPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.accentCyan,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (profile.learnedNumbers.size / 100f).coerceIn(0f, 1f) },
                        color = palette.accentCyan,
                        trackColor = palette.trackBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onContinueLearning,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("square_continue_learning_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Continue (${profile.nextRecommendedNumber}²)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1,
                            )
                        }
                        Button(
                            onClick = onStartDailyChallenge,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("square_daily_challenge_button"),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.isDailyCompletedToday) "Daily ✓" else "Daily Quiz",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item(key = "learn_search") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.cardSurface)
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search number or square", tint = palette.accentCyan, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.searchQuery.isEmpty()) {
                        Text(
                            text = "Search number (1–100) or square (e.g. 25 or 625)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onUpdateSearch,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accentCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("square_search_input"),
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = palette.textSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onUpdateSearch("") },
                    )
                }
            }
        }

        // Level Tier & Favorites Filter Chips
        item(key = "learn_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                items(SquareLearnFilter.entries, key = { it.name }) { filter ->
                    val selected = filter == uiState.learnFilter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.accentCyan else palette.cardSurface,
                        border = BorderStroke(1.dp, if (selected) palette.accentCyan else palette.borderSubtle),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("square_filter_${filter.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                            Text(
                                text = if (filter == SquareLearnFilter.FAVORITES) "❤️ ${filter.label}" else filter.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color(0xFF041322) else palette.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // 4-Column Responsive Glassmorphism Number Grid
        if (rows.isEmpty()) {
            item(key = "learn_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    Text(
                        text = if (uiState.learnFilter == SquareLearnFilter.FAVORITES) {
                            "No favorite squares yet. Tap the heart icon on any number to save it here!"
                        } else {
                            "No numbers match \"${uiState.searchQuery}\". Try a number from 1 to 100."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(rows.size, key = { "sq_row_$it" }) { rowIndex ->
                val rowEntries = rows[rowIndex]
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    rowEntries.forEach { entry ->
                        SquareGridCellCard(
                            entry = entry,
                            isLearned = entry.number in profile.learnedNumbers,
                            isFavorite = entry.number in profile.favoriteNumbers,
                            palette = palette,
                            onClick = { onOpenDetail(entry.number) },
                            onToggleFavorite = { onToggleFavorite(entry.number) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(4 - rowEntries.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SquareGridCellCard(
    entry: SquareEntry,
    isLearned: Boolean,
    isFavorite: Boolean,
    palette: SquareThemeColors,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        border = BorderStroke(
            width = if (isLearned) 1.4.dp else 1.dp,
            color = if (isLearned) entry.tier.accentColor.copy(alpha = 0.85f) else palette.borderSubtle,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 82.dp)
            .testTag("square_card_${entry.number}"),
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            if (isLearned) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Learned",
                    tint = entry.tier.accentColor,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(13.dp),
                )
            }
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                tint = if (isFavorite) Color(0xFFFF4D79) else palette.textSecondary.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clickable(onClick = onToggleFavorite),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 10.dp),
            ) {
                Text(
                    text = "${entry.number}²",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = entry.tier.accentColor,
                    maxLines = 1,
                )
                Text(
                    text = "= ${entry.square}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SquareNumberDetailDialog(
    entry: SquareEntry,
    isFavorite: Boolean,
    isLearned: Boolean,
    palette: SquareThemeColors,
    onCopySquare: () -> Unit,
    onCopyAnswer: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.cardElevated,
            border = BorderStroke(1.6.dp, Brush.linearGradient(listOf(palette.accentCyan, palette.accentPurple))),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("square_detail_dialog"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                // Header with Tier badge, Favorite, Close
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(entry.tier.accentColor.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${entry.tier.title} (${entry.tier.rangeLabel})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = entry.tier.accentColor,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(40.dp).testTag("square_detail_favorite_button"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle Favorite",
                                tint = if (isFavorite) Color(0xFFFF4D79) else palette.textSecondary,
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(40.dp).testTag("square_detail_close_button"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close dialog", tint = palette.textPrimary)
                        }
                    }
                }

                // Big Glowing Formula Showcase
                Text(
                    text = "${entry.number}²",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.accentCyan,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        DetailInfoRow("Number", "${entry.number}", palette.textPrimary, palette)
                        DetailInfoRow("Square", entry.multiplicationText, palette.accentPurple, palette)
                        DetailInfoRow("Answer", "${entry.square}", palette.accentGold, palette)
                    }
                }

                // Mental Math Explanation
                Text(
                    text = entry.buildExplanation(),
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )

                // Copy Square & Copy Answer Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onCopySquare,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("square_copy_square_button"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Copy Square", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onCopyAnswer,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("square_copy_answer_button"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Copy Answer", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Mark Learned Pill
                Surface(
                    onClick = onToggleLearned,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLearned) Color(0xFF2EE58D).copy(alpha = 0.16f) else palette.cardSurface,
                    border = BorderStroke(1.dp, if (isLearned) Color(0xFF2EE58D) else palette.borderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isLearned) Color(0xFF2EE58D) else palette.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLearned) "Marked as Learned ✓" else "Mark as Learned",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLearned) Color(0xFF2EE58D) else palette.textPrimary,
                        )
                    }
                }

                // Previous and Next Number Navigation
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = entry.number > 1,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("square_detail_prev_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (entry.number > 1) "Prev (${entry.number - 1})" else "Prev")
                    }
                    OutlinedButton(
                        onClick = onNext,
                        enabled = entry.number < 100,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.accentCyan),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("square_detail_next_button"),
                    ) {
                        Text(if (entry.number < 100) "Next (${entry.number + 1})" else "Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String,
    valueColor: Color,
    palette: SquareThemeColors,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = valueColor)
    }
}
