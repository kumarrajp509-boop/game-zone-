package com.example.scienceclass9.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scienceclass9.ScienceClass9Engine
import com.example.scienceclass9.model.Sci9Chapter
import com.example.scienceclass9.model.Sci9QuizSession
import com.example.scienceclass9.model.Sci9ReaderSection
import com.example.scienceclass9.model.Sci9SearchHit
import com.example.scienceclass9.model.Sci9Subject
import com.example.scienceclass9.model.Sci9SubjectReport
import com.example.scienceclass9.model.Sci9UiState

@Composable
fun Sci9QuizHubTab(
    state: Sci9UiState,
    palette: Sci9Palette,
    onStartFullBookTest: () -> Unit,
    onStartSubjectTest: (Sci9Subject) -> Unit,
    onStartAssertionReason: () -> Unit,
    onStartWrongRetry: () -> Unit,
    onStartChapterQuiz: (String) -> Unit,
) {
    val wrongCount = state.progress.wrongQuestionIds.size
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Stats + Full-Book Mega Test Card
        item(key = "quiz_mega_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(palette.physicsAccent, palette.chemistryAccent, palette.biologyAccent)),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Text(
                        text = "कक्षा 9 विज्ञान टेस्ट एवं मूल्यांकन केंद्र",
                        color = palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "प्रत्येक प्रश्न के लिए 20 सेकंड टाइमर • तत्काल हिंदी व्याख्या • गलत प्रश्नों का पुनः अभ्यास",
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatBadgePill(
                            label = "पूर्ण टेस्ट",
                            value = "${state.progress.quizzesCompleted}",
                            accent = palette.physicsAccent,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatBadgePill(
                            label = "श्रेष्ठ सटीकता",
                            value = "${state.progress.bestAccuracy}%",
                            accent = palette.success,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatBadgePill(
                            label = "कुल अंक",
                            value = "${state.progress.totalScore}",
                            accent = palette.chemistryAccent,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Button(
                        onClick = onStartFullBookTest,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("sci9_start_mega_test"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "संपूर्ण पुस्तक मेगा टेस्ट (20 प्रश्न)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Subject-wise Test Cards
        item(key = "quiz_subject_row") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Text(
                    text = "विषयवार टेस्ट (Subject Tests)",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Sci9Subject.entries.forEach { subj ->
                        val accent = palette.accentFor(subj)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardBg,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onStartSubjectTest(subj) }
                                .testTag("sci9_subj_test_${subj.name.lowercase()}"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Text(
                                    text = subj.shortHindi,
                                    color = accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "टेस्ट शुरू ▶",
                                    color = palette.textSecondary,
                                    fontSize = 10.5.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Special Practice Modes (Assertion-Reason & Wrong Retry)
        item(key = "quiz_special_modes") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.archivedAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.archivedAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onStartAssertionReason)
                        .testTag("sci9_start_ar_drill"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "अभिकथन-कारण",
                            color = palette.archivedAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Assertion-Reason ड्रिल",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.error.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onStartWrongRetry)
                        .testTag("sci9_start_wrong_retry"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "गलत प्रश्न सुधार",
                            color = palette.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (wrongCount > 0) "$wrongCount प्रश्न शेष" else "सभी सही ✓",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        // Chapter-wise Quiz List
        item(key = "quiz_ch_hdr") {
            Text(
                text = "अध्यायवार टेस्ट चुनें (${state.chapters.size} अध्याय)",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(top = 4.dp),
            )
        }

        items(state.chapters, key = { "qch_${it.id}" }) { ch ->
            val accent = palette.accentFor(ch.subject, ch.isArchived)
            val totalPlayable = ch.mcqQuestions.size + ch.assertionReasonQuestions.size
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardBg,
                border = BorderStroke(0.9.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onStartChapterQuiz(ch.id) }
                    .testTag("sci9_quiz_ch_${ch.id}"),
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.18f)),
                    ) {
                        Text(
                            text = if (ch.isArchived) "EX" else "Ch ${ch.chapterNumber}",
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ch.title,
                            color = palette.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${ch.subject.shortHindi} • $totalPlayable MCQ + A-R प्रश्न",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent,
                    ) {
                        Text(
                            text = "शुरू ▶",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Sci9QuizPlayScreen(
    session: Sci9QuizSession,
    bookmarkedQuestionIds: Set<String>,
    palette: Sci9Palette,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onExit)

    val item = session.currentItem ?: return
    val accent = palette.accentFor(item.subject)
    val timerFraction by animateFloatAsState(
        targetValue = (session.secondsRemaining.toFloat() / Sci9QuizSession.SECONDS_PER_QUESTION.toFloat()).coerceIn(0f, 1f),
        label = "sci9QuizTimer",
    )
    val timerColor = when {
        session.secondsRemaining <= 5 -> palette.error
        session.secondsRemaining <= 10 -> palette.warning
        else -> palette.success
    }
    val optionLetters = listOf("A", "B", "C", "D")
    val isBookmarked = item.id in bookmarkedQuestionIds

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top Quiz Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.navBarBg)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("sci9_quiz_exit_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "टेस्ट बंद करें",
                        tint = palette.textPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.titleHindi,
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "प्रश्न ${session.currentIndex + 1} / ${session.items.size} • अंक: ${session.score}",
                        color = accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(
                    onClick = { onToggleBookmark(item.id) },
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("sci9_quiz_bookmark_btn"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "प्रश्न बुकमार्क",
                        tint = if (isBookmarked) palette.warning else palette.textSecondary,
                    )
                }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("sci9_quiz_pause_btn"),
                ) {
                    Icon(
                        imageVector = if (session.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = "रोकें/शुरू करें",
                        tint = palette.textPrimary,
                    )
                }
            }

            // Timer bar
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${item.chapterTitle} • ${item.difficulty.labelHindi}",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${session.secondsRemaining}s शेष",
                        color = timerColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.cardElevated),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(timerFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(timerColor),
                    )
                }
            }

            // Question + Options + Explanation Scroll Area
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                item(key = "q_card_${item.id}") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardBg,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text(
                                text = if (item.isAssertionReason) "अभिकथन-कारण प्रश्न • ${item.topic}" else "बहुविकल्पीय प्रश्न • ${item.topic}",
                                color = accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (item.isAssertionReason) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.cardElevated,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = item.prompt,
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.cardElevated,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = item.subPrompt,
                                        color = palette.textPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            } else {
                                Text(
                                    text = item.prompt,
                                    color = palette.textPrimary,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 22.sp,
                                )
                            }
                        }
                    }
                }

                // 4 Options
                items(item.options.size, key = { "opt_${item.id}_$it" }) { idx ->
                    val optText = item.options[idx]
                    val isSelected = session.selectedOptionIndex == idx
                    val isCorrectOpt = idx == item.correctIndex
                    val borderColor = when {
                        !session.isCurrentAnswered -> palette.cardBorder
                        isCorrectOpt -> palette.success
                        isSelected && !isCorrectOpt -> palette.error
                        else -> palette.cardBorder.copy(alpha = 0.5f)
                    }
                    val bgColor = when {
                        !session.isCurrentAnswered -> palette.cardBg
                        isCorrectOpt -> palette.success.copy(alpha = 0.18f)
                        isSelected && !isCorrectOpt -> palette.error.copy(alpha = 0.18f)
                        else -> palette.cardBg
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(if (session.isCurrentAnswered && (isCorrectOpt || isSelected)) 1.6.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !session.isCurrentAnswered && !session.isPaused) {
                                onSelectOption(idx)
                            }
                            .testTag("sci9_quiz_opt_$idx"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            session.isCurrentAnswered && isCorrectOpt -> palette.success
                                            session.isCurrentAnswered && isSelected -> palette.error
                                            else -> accent.copy(alpha = 0.22f)
                                        },
                                    ),
                            ) {
                                Text(
                                    text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                    color = if (session.isCurrentAnswered && (isCorrectOpt || isSelected)) Color.White else accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Text(
                                text = optText,
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 19.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Explanation after answering
                if (session.isCurrentAnswered) {
                    item(key = "exp_${item.id}") {
                        val lastRec = session.answers.lastOrNull()
                        val statusTitle = when {
                            lastRec?.timedOut == true -> "समय समाप्त! सही उत्तर देखें:"
                            lastRec?.isCorrect == true -> "बिल्कुल सही उत्तर! (+10 अंक)"
                            else -> "गलत उत्तर — सही व्याख्या पढ़ें:"
                        }
                        val statusColor = if (lastRec?.isCorrect == true) palette.success else palette.error
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = statusColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 620.dp),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Text(
                                    text = statusTitle,
                                    color = statusColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = item.explanation,
                                    color = palette.textPrimary,
                                    fontSize = 12.5.sp,
                                    lineHeight = 19.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Next / Finish Button
            if (session.isCurrentAnswered) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.navBarBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    val isLast = session.currentIndex + 1 >= session.items.size
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("sci9_quiz_next_btn"),
                    ) {
                        Text(
                            text = if (isLast) "परिणाम देखें ✓" else "अगला प्रश्न ▶",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.4.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Text(
                            text = "टेस्ट रोका गया है (Paused)",
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "आपका टाइमर सुरक्षित रूप से रुका हुआ है।",
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                        )
                        Button(
                            onClick = onTogglePause,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.success),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sci9_quiz_resume_btn"),
                        ) {
                            Text("टेस्ट जारी रखें ▶", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = onExit,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("टेस्ट से बाहर निकलें", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Sci9QuizResultScreen(
    session: Sci9QuizSession,
    palette: Sci9Palette,
    onRetryWrong: () -> Unit,
    onDone: () -> Unit,
) {
    BackHandler(onBack = onDone)

    val gradeLabel = when {
        session.accuracyPercent >= 90 -> "उत्कृष्ट प्रदर्शन! (A+)"
        session.accuracyPercent >= 75 -> "बहुत बढ़िया! (A)"
        session.accuracyPercent >= 60 -> "अच्छा प्रयास! (B)"
        else -> "अध्याय का पुनः रिवीजन करें"
    }
    val gradeColor = if (session.accuracyPercent >= 60) palette.success else palette.warning

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        item(key = "res_summary") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardBg,
                border = BorderStroke(1.5.dp, gradeColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = session.titleHindi,
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${session.accuracyPercent}%",
                        color = gradeColor,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = gradeLabel,
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatBadgePill("अंक", "${session.score}", palette.physicsAccent, palette, Modifier.weight(1f))
                        StatBadgePill("सही", "${session.correctCount}", palette.success, palette, Modifier.weight(1f))
                        StatBadgePill("गलत", "${session.wrongCount}", palette.error, palette, Modifier.weight(1f))
                        StatBadgePill(
                            "समय",
                            ScienceClass9Engine.formatDurationHindi(session.totalTimeSpentSec),
                            palette.chemistryAccent,
                            palette,
                            Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (session.wrongCount > 0) {
                            Button(
                                onClick = onRetryWrong,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.warning),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sci9_result_retry_wrong"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("गलत सुधारें", color = Color.Black, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            }
                        }
                        Button(
                            onClick = onDone,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sci9_result_done_btn"),
                        ) {
                            Text("पुस्तक पर लौटें", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item(key = "res_review_hdr") {
            Text(
                text = "सभी प्रश्नों की समीक्षा एवं हिंदी व्याख्या (${session.answers.size})",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            )
        }

        items(session.answers.size, key = { "rev_$it" }) { idx ->
            val rec = session.answers[idx]
            val stColor = if (rec.isCorrect) palette.success else palette.error
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, stColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Text(
                        text = "प्रश्न ${idx + 1} • ${if (rec.isCorrect) "सही ✓" else if (rec.timedOut) "समय समाप्त ⏱" else "गलत ✗"}",
                        color = stColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (rec.item.isAssertionReason) "${rec.item.prompt}\n${rec.item.subPrompt}" else rec.item.prompt,
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "सही उत्तर: ${rec.item.options.getOrElse(rec.item.correctIndex) { "" }}",
                        color = palette.success,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "व्याख्या: ${rec.item.explanation}",
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun Sci9RevisionTab(
    state: Sci9UiState,
    palette: Sci9Palette,
    onSelectChapter: (String) -> Unit,
    onOpenFullChapter: (String) -> Unit,
) {
    val selectedChapter: Sci9Chapter? = state.chapters.firstOrNull { it.id == state.revisionChapterId }
        ?: state.chapters.firstOrNull()

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "rev_title") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            ) {
                Text(
                    text = "त्वरित रिवीजन नोट्स (Quick Revision)",
                    color = palette.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "परीक्षा से पहले सूत्र, SI मात्रक, परिभाषाएँ और सारांश एक ही स्थान पर दोहराएँ",
                    color = palette.textSecondary,
                    fontSize = 11.5.sp,
                )
            }
        }

        item(key = "rev_ch_pills") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .horizontalScroll(rememberScrollState()),
            ) {
                state.chapters.forEach { ch ->
                    val label = if (ch.isArchived) "EX: ${ch.title.take(12)}" else "Ch ${ch.chapterNumber}: ${ch.title.take(12)}"
                    FilterChipPill(
                        label = label,
                        selected = ch.id == selectedChapter?.id,
                        accent = palette.accentFor(ch.subject, ch.isArchived),
                        palette = palette,
                        tag = "sci9_rev_ch_${ch.id}",
                        onClick = { onSelectChapter(ch.id) },
                    )
                }
            }
        }

        if (selectedChapter != null) {
            val accent = palette.accentFor(selectedChapter.subject, selectedChapter.isArchived)
            item(key = "rev_hdr_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.2.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedChapter.syllabusNote,
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = selectedChapter.title,
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenFullChapter(selectedChapter.id) }
                                .testTag("sci9_rev_open_chapter"),
                        ) {
                            Text(
                                text = "पूरा अध्याय ▶",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            item(key = "rev_notes_card") {
                RevisionSectionCard(
                    title = "त्वरित रिवीजन बिंदु (${selectedChapter.revisionNotes.size})",
                    accent = palette.success,
                    palette = palette,
                ) {
                    selectedChapter.revisionNotes.forEach { n ->
                        Text("✓ $n", color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }

            item(key = "rev_formulas_card") {
                RevisionSectionCard(
                    title = "प्रमुख सूत्र एवं SI मात्रक (${selectedChapter.formulas.size})",
                    accent = palette.physicsAccent,
                    palette = palette,
                ) {
                    selectedChapter.formulas.forEach { f ->
                        Text(
                            text = "• ${f.title}: ${f.expression}  [${f.siUnit}]",
                            color = palette.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }

            item(key = "rev_defs_card") {
                RevisionSectionCard(
                    title = "महत्वपूर्ण परिभाषाएँ (${selectedChapter.definitions.size})",
                    accent = palette.chemistryAccent,
                    palette = palette,
                ) {
                    selectedChapter.definitions.forEach { d ->
                        Text(
                            text = "${d.term}: ${d.meaning}",
                            color = palette.textPrimary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }

            item(key = "rev_summary_card") {
                RevisionSectionCard(
                    title = "अध्याय सारांश (${selectedChapter.summaryPoints.size})",
                    accent = accent,
                    palette = palette,
                ) {
                    selectedChapter.summaryPoints.forEach { s ->
                        Text("• $s", color = palette.textSecondary, fontSize = 12.5.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionSectionCard(
    title: String,
    accent: Color,
    palette: Sci9Palette,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Text(text = title, color = accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            content()
        }
    }
}

@Composable
fun Sci9SearchTab(
    state: Sci9UiState,
    palette: Sci9Palette,
    onUpdateQuery: (String) -> Unit,
    onOpenHit: (Sci9SearchHit) -> Unit,
) {
    val quickTags = listOf("न्यूटन", "कोशिका", "मोल", "गुरुत्वाकर्षण", "ध्वनि", "ऊतक", "बोहर", "आर्किमिडीज")
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "search_input_box") {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onUpdateQuery,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "टॉपिक, परिभाषा, सूत्र या प्रश्न खोजें (हिंदी / English)...",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "खोजें", tint = palette.accentPrimary)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onUpdateQuery("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "साफ़ करें", tint = palette.textSecondary)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedContainerColor = palette.cardBg,
                    unfocusedContainerColor = palette.cardBg,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .testTag("sci9_search_input"),
            )
        }

        item(key = "search_quick_tags") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .horizontalScroll(rememberScrollState()),
            ) {
                quickTags.forEach { tag ->
                    FilterChipPill(
                        label = tag,
                        selected = state.searchQuery == tag,
                        accent = palette.accentPrimary,
                        palette = palette,
                        tag = "sci9_qtag_$tag",
                        onClick = { onUpdateQuery(tag) },
                    )
                }
            }
        }

        if (state.searchQuery.isBlank()) {
            item(key = "search_hint") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "पूरी पुस्तक में तुरंत खोजें",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "सभी 15 अध्यायों के टॉपिक्स, परिभाषाएँ, सूत्र, पाठगत प्रश्न, अभ्यास प्रश्न, आंकिक प्रश्न और MCQ एक सेकंड में खोजें। ऊपर किसी भी शब्द पर टैप करें या टाइप करें।",
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }
        } else if (state.searchHits.isEmpty()) {
            item(key = "search_empty") {
                Text(
                    text = "\"${state.searchQuery}\" के लिए कोई परिणाम नहीं मिला।",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 18.dp),
                )
            }
        } else {
            item(key = "search_count") {
                Text(
                    text = "${state.searchHits.size} परिणाम मिले",
                    color = palette.accentPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                )
            }
            items(state.searchHits, key = { it.id }) { hit ->
                val accent = palette.accentFor(hit.subject, hit.isArchived)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardBg,
                    border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenHit(hit) }
                        .testTag("sci9_hit_${hit.id}"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "${hit.categoryBadge} • ${hit.chapterTitle}",
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = hit.title,
                            color = palette.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = hit.snippet,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Section 5: Live Final Completion Report for Physics, Chemistry, Biology, Archived, and Grand Total,
 * plus per-chapter 11-point Verification Status pills.
 */
@Composable
fun Sci9CompletionReportTab(
    state: Sci9UiState,
    palette: Sci9Palette,
    onOpenChapterChecklist: (String) -> Unit,
) {
    val report = state.completionReport ?: return
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "rep_banner") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.5.dp, palette.success),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .testTag("sci9_report_grand_banner"),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "सत्यापित रिपोर्ट",
                            tint = palette.success,
                            modifier = Modifier.size(26.dp),
                        )
                        Column {
                            Text(
                                text = "अंतिम पूर्णता एवं सत्यापन रिपोर्ट",
                                color = palette.textPrimary,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Final Completion Report • लाइव डेटाबेस सत्यापन (0 डुप्लिकेट)",
                                color = palette.success,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    SubjectReportMetricGrid(report.grandTotal, palette.success, palette)
                }
            }
        }

        // Per-Subject Reports: Physics, Chemistry, Biology
        items(report.subjectReports, key = { "rep_${it.titleHindi}" }) { subjReport ->
            val accent = when (subjReport.subject) {
                Sci9Subject.PHYSICS -> palette.physicsAccent
                Sci9Subject.CHEMISTRY -> palette.chemistryAccent
                Sci9Subject.BIOLOGY -> palette.biologyAccent
                null -> palette.accentPrimary
            }
            SubjectReportCard(
                report = subjReport,
                accent = accent,
                palette = palette,
            )
        }

        // Archived / Extra NCERT Chapters Report
        item(key = "rep_archived") {
            SubjectReportCard(
                report = report.archivedReport,
                accent = palette.archivedAccent,
                palette = palette,
            )
        }

        // Per-Chapter 11-Point Verification Matrix
        item(key = "rep_ch_matrix_hdr") {
            Text(
                text = "अध्यायवार 11-बिंदु सत्यापन स्थिति (टैप कर जाँच सूची देखें)",
                color = palette.textPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
            )
        }

        items(state.chapters, key = { "chkrow_${it.id}" }) { ch ->
            val chk = state.checklistsByChapter[ch.id]
            val accent = palette.accentFor(ch.subject, ch.isArchived)
            val isPass = chk?.isFullyComplete == true
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardBg,
                border = BorderStroke(0.9.dp, if (isPass) palette.success.copy(alpha = 0.55f) else palette.warning),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenChapterChecklist(ch.id) }
                    .testTag("sci9_report_ch_${ch.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isPass) palette.success else palette.warning,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (ch.isArchived) "संग्रहीत: ${ch.title}" else "अध्याय ${ch.chapterNumber}: ${ch.title}",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${ch.subject.shortHindi} • ${ch.topics.size} टॉपिक्स • ${ch.totalAllQuestions} प्रश्न",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = (if (isPass) palette.success else accent).copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "${chk?.passedCount ?: 0}/${chk?.totalCount ?: 11} (${chk?.verifiedPercent ?: 0}%)",
                            color = if (isPass) palette.success else palette.warning,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectReportCard(
    report: Sci9SubjectReport,
    accent: Color,
    palette: Sci9Palette,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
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
                Text(
                    text = report.titleHindi,
                    color = accent,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${report.verifiedContentPercent}% पूर्ण",
                    color = if (report.missingContentCount == 0) palette.success else palette.warning,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            SubjectReportMetricGrid(report, accent, palette)
        }
    }
}

@Composable
private fun SubjectReportMetricGrid(
    report: Sci9SubjectReport,
    accent: Color,
    palette: Sci9Palette,
) {
    val rows = listOf(
        "कुल अध्याय (Total Chapters)" to "${report.totalChapters}",
        "कुल टॉपिक्स (Total Topics)" to "${report.totalTopics}",
        "कुल उप-टॉपिक्स (Total Subtopics)" to "${report.totalSubtopics}",
        "कुल परिभाषाएँ (Total Definitions)" to "${report.totalDefinitions}",
        "कुल हल उदाहरण (Total Examples)" to "${report.totalExamples}",
        "कुल चित्र (Total Diagrams)" to "${report.totalDiagrams}",
        "कुल पाठगत प्रश्न (Total In-text Questions)" to "${report.totalInTextQuestions}",
        "कुल अभ्यास प्रश्न (Total Exercise Questions)" to "${report.totalExerciseQuestions}",
        "कुल परीक्षा/अभ्यास प्रश्न (Total Practice Questions)" to "${report.totalPracticeQuestions}",
        "सत्यापित सामग्री % (Verified Content %)" to "${report.verifiedContentPercent}%",
        "छूटी सामग्री संख्या (Missing Content Count)" to "${report.missingContentCount}",
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        rows.forEachIndexed { idx, (label, value) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (idx % 2 == 0) palette.cardElevated.copy(alpha = 0.65f) else Color.Transparent)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = label,
                    color = palette.textSecondary,
                    fontSize = 11.5.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = value,
                    color = if (idx == 10 && report.missingContentCount == 0) palette.success else accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
