package com.example.vocabmaster.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.settings.model.AppThemeMode
import com.example.settings.model.LocalAppSettings
import com.example.vocabmaster.model.VocabDifficulty
import com.example.vocabmaster.model.VocabQuestion

data class VocabPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val card: Color,
    val cardElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val accentGold: Color,
    val accentGreen: Color,
    val accentRed: Color,
    val border: Color,
    val track: Color,
)

@Composable
fun rememberVocabPalette(darkOverride: Boolean?): VocabPalette {
    val globalTheme = LocalAppSettings.current.appearance.themeMode
    val sysDark = isSystemInDarkTheme()
    val isDark = darkOverride ?: when (globalTheme) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> sysDark
    }
    return remember(isDark) {
        if (isDark) {
            VocabPalette(
                isDark = true,
                bgTop = Color(0xFF070A18),
                bgBottom = Color(0xFF120C2B),
                card = Color(0xDD111938),
                cardElevated = Color(0xF517224A),
                textPrimary = Color(0xFFF6F9FF),
                textSecondary = Color(0xFFA2B3DA),
                accentCyan = Color(0xFF28D7FF),
                accentPurple = Color(0xFFB566FF),
                accentGold = Color(0xFFFFC933),
                accentGreen = Color(0xFF1EE068),
                accentRed = Color(0xFFFF4D6D),
                border = Color(0xFF2B3E75),
                track = Color(0xFF1D284D),
            )
        } else {
            VocabPalette(
                isDark = false,
                bgTop = Color(0xFFF2F6FF),
                bgBottom = Color(0xFFEDE6FF),
                card = Color(0xFAFFFFFF),
                cardElevated = Color(0xFFFFFFFF),
                textPrimary = Color(0xFF111936),
                textSecondary = Color(0xFF53638C),
                accentCyan = Color(0xFF0088CC),
                accentPurple = Color(0xFF7B2FF7),
                accentGold = Color(0xFFD98600),
                accentGreen = Color(0xFF0A9D46),
                accentRed = Color(0xFFD92B4B),
                border = Color(0xFFD2DCF7),
                track = Color(0xFFE3EAFD),
            )
        }
    }
}

fun difficultyColor(diff: VocabDifficulty, palette: VocabPalette): Color = when (diff) {
    VocabDifficulty.EASY -> palette.accentGreen
    VocabDifficulty.MODERATE -> palette.accentGold
    VocabDifficulty.HARD -> palette.accentRed
}

/**
 * Custom vibrant Game Zone Hub thumbnail artwork for Vocabulary Master.
 */
@Composable
fun VocabMasterHubHeroArt(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF1B104A),
                    Color(0xFF0D2866),
                    Color(0xFF094058),
                ),
            ),
        ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x6600E5FF), Color.Transparent),
                    center = Offset(w * 0.28f, h * 0.35f),
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.28f, h * 0.35f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66B566FF), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.62f),
                    radius = w * 0.5f,
                ),
                radius = w * 0.5f,
                center = Offset(w * 0.78f, h * 0.62f),
            )
            // Stylized glowing vocabulary book card silhouette
            val bookW = w * 0.56f
            val bookH = h * 0.58f
            val left = (w - bookW) / 2f
            val top = (h - bookH) / 2f
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFF28D7FF), Color(0xFF7B2FF7))),
                topLeft = Offset(left, top),
                size = Size(bookW, bookH),
                cornerRadius = CornerRadius(18f, 18f),
                alpha = 0.28f,
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF28D7FF))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "A-Z",
                        color = Color(0xFF041428),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFC933))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "हिंदी",
                        color = Color(0xFF261200),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Text(
                text = "500 WORDS",
                color = Color(0xFFF6F9FF),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
        }
    }
}

/**
 * Rich interactive Vocabulary Flashcard / Dictionary Card with Audio Pronunciation,
 * Hindi meaning, Synonyms, Antonyms, Example sentence, Bookmark & My Vocabulary toggles.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabWordDetailCard(
    question: VocabQuestion,
    isBookmarked: Boolean,
    isSavedToMyVocab: Boolean,
    palette: VocabPalette,
    onSpeakWord: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleSaveWord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val diffCol = difficultyColor(question.difficulty, palette)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = question.word,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.textPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(diffCol.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = question.difficulty.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = diffCol,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.accentPurple.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = question.examTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentPurple,
                            )
                        }
                    }
                    Text(
                        text = question.pronunciation,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accentCyan,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSpeakWord(question.word) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.accentCyan.copy(alpha = 0.14f))
                            .testTag("vocab_speak_${question.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Pronounce ${question.word}",
                            tint = palette.accentCyan,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onToggleSaveWord,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("vocab_save_${question.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSavedToMyVocab) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Save to My Vocabulary",
                            tint = if (isSavedToMyVocab) palette.accentGold else palette.textSecondary,
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("vocab_bookmark_${question.id}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Question",
                            tint = if (isBookmarked) palette.accentPurple else palette.textSecondary,
                        )
                    }
                }
            }

            // Hindi Meaning highlight box
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentGold.copy(alpha = 0.14f))
                    .border(1.dp, palette.accentGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "हिंदी अर्थ: ",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = question.hindi,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                )
            }

            // Synonyms & Antonyms Chips
            if (question.synonyms.isNotEmpty() || question.antonyms.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    question.synonyms.forEach { syn ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.accentGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "Syn: $syn",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentGreen,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    question.antonyms.forEach { ant ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.accentRed.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "Ant: $ant",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentRed,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Example sentence
            Text(
                text = "Example: ${question.example}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
        }
    }
}
