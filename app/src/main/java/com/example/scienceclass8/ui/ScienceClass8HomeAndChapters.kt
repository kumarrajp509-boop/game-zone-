package com.example.scienceclass8.ui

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scienceclass8.ScienceClass8Engine
import com.example.scienceclass8.model.Sci8ChapterMeta
import com.example.scienceclass8.model.Sci8ChapterProgress
import com.example.scienceclass8.model.Sci8Difficulty
import com.example.scienceclass8.model.Sci8Subject
import com.example.scienceclass8.model.Sci8Tab
import com.example.scienceclass8.model.Sci8UiState

@Composable
fun Sci8HomeTab(
    state: Sci8UiState,
    palette: Sci8Palette,
    onOpenSubject: (Sci8Subject) -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartPractice: () -> Unit,
    onStartExam: () -> Unit,
    onStartWrongPractice: () -> Unit,
    onOpenTab: (Sci8Tab) -> Unit,
) {
    val totalLevels = 24 * 3 // 72 levels across 24 chapters
    val completedLevels = state.progress.totalCompletedLevels

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sci8_home_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Overall Mastery Hero Banner
        item(key = "hero_stats") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "कक्षा 8 विज्ञान मास्टर",
                                color = palette.textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "NCERT आधारित ${state.totalQuestionsCount} प्रश्न • सरल हिंदी में",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.accentPrimary.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = "${completedLevels}/${totalLevels} स्तर",
                                color = palette.accentPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatMiniPill(
                            label = "सटीकता",
                            value = "${state.progress.overallAccuracy}%",
                            accent = palette.success,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniPill(
                            label = "कुल अंक",
                            value = "${state.progress.totalScore}",
                            accent = palette.accentGold,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniPill(
                            label = "स्ट्रीक",
                            value = "${state.progress.dailyStreak} दिन",
                            accent = Color(0xFFFB7185),
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 2. Daily Science Challenge Banner
        item(key = "daily_challenge") {
            val doneToday = state.isDailyDoneToday()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF0EA5E9)),
                        ),
                    )
                    .clickable(onClick = onStartDailyChallenge)
                    .padding(16.dp)
                    .testTag("sci8_daily_challenge_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = if (doneToday) "आज पूर्ण • फिर खेलें" else "दैनिक विज्ञान चुनौती",
                                color = Color(0xFFFEF08A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "आज के 20 मिश्रित विज्ञान प्रश्न",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "भौतिक + रसायन + जीव • 20 सेकंड प्रति प्रश्न",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFACC15),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "दैनिक चुनौती शुरू करें",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }

        // 3. Three Main Subjects Header
        item(key = "subjects_header") {
            Text(
                text = "मुख्य विषय चुनें (3 विषय • 24 अध्याय)",
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        // 4. Subject Cards (Physics, Chemistry, Biology)
        itemsIndexed(Sci8Subject.entries, key = { _, sub -> sub.id }) { _, subject ->
            val chapters = state.chaptersBySubject[subject].orEmpty()
            val progressPct = ScienceClass8Engine.computeSubjectProgressPercent(
                subject = subject,
                chapters = chapters.map { it.chapterId },
                progress = state.progress,
            )
            val totalQ = chapters.sumOf { it.totalQuestions }
            val completedInSub = chapters.sumOf { state.progress.chapterProgress[it.chapterId]?.completedLevelsCount ?: 0 }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.2.dp, subject.accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSubject(subject) }
                    .testTag("sci8_subject_card_${subject.id.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Sci8SubjectIconCanvas(subject = subject, size = 58.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = subject.titleHindi,
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "$totalQ प्रश्न",
                                color = subject.accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subject.subtitleHindi,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LinearProgressIndicator(
                                progress = { progressPct / 100f },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = subject.accentColor,
                                trackColor = palette.cardBorder.copy(alpha = 0.55f),
                            )
                            Text(
                                text = "${completedInSub}/${chapters.size * 3}",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "${subject.titleHindi} खोलें",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // 5. Special Study Modes Section
        item(key = "modes_header") {
            Text(
                text = "विशेष अभ्यास एवं परीक्षा मोड",
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        item(key = "modes_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickModeCard(
                        title = "अभ्यास मोड",
                        subtitle = "बिना समय सीमा • तुरंत व्याख्या",
                        icon = Icons.Filled.School,
                        accent = Color(0xFF22C55E),
                        palette = palette,
                        tag = "sci8_mode_practice",
                        onClick = onStartPractice,
                        modifier = Modifier.weight(1f),
                    )
                    QuickModeCard(
                        title = "परीक्षा मोड",
                        subtitle = "20 सेकंड टाइमर • वास्तविक जाँच",
                        icon = Icons.Filled.Quiz,
                        accent = Color(0xFFF59E0B),
                        palette = palette,
                        tag = "sci8_mode_exam",
                        onClick = onStartExam,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickModeCard(
                        title = "गलत प्रश्न अभ्यास",
                        subtitle = "${state.progress.wrongQuestionIds.size} प्रश्न सुधार के लिए",
                        icon = Icons.Filled.Refresh,
                        accent = Color(0xFFEF4444),
                        palette = palette,
                        tag = "sci8_mode_wrong",
                        onClick = onStartWrongPractice,
                        modifier = Modifier.weight(1f),
                    )
                    QuickModeCard(
                        title = "रिवीजन मोड",
                        subtitle = "अध्याय-वार त्वरित नोट्स व उत्तर",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accent = Color(0xFF38BDF8),
                        palette = palette,
                        tag = "sci8_mode_revision",
                        onClick = { onOpenTab(Sci8Tab.REVISION) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item(key = "bottom_space") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatMiniPill(
    label: String,
    value: String,
    accent: Color,
    palette: Sci8Palette,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun QuickModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    palette: Sci8Palette,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun Sci8ChaptersTab(
    state: Sci8UiState,
    palette: Sci8Palette,
    onSelectSubject: (Sci8Subject) -> Unit,
    onStartLevel: (Sci8ChapterMeta, Sci8Difficulty) -> Unit,
    onStartSubjectPractice: (Sci8Subject) -> Unit,
    onStartSubjectExam: (Sci8Subject) -> Unit,
) {
    val activeSubject = state.selectedSubject
    val chapters = state.chaptersBySubject[activeSubject].orEmpty()
    val subjectPct = ScienceClass8Engine.computeSubjectProgressPercent(
        subject = activeSubject,
        chapters = chapters.map { it.chapterId },
        progress = state.progress,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sci8_chapters_screen"),
    ) {
        // Subject switcher strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sci8Subject.entries.forEach { subject ->
                val selected = subject == activeSubject
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) subject.accentColor else palette.cardBg,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) subject.accentColor else palette.cardBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onSelectSubject(subject) }
                        .testTag("sci8_tab_sub_${subject.id.lowercase()}"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = subject.shortHindi,
                            color = if (selected) Color(0xFF0B1120) else palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Subject summary + quick Practice/Exam actions
            item(key = "subject_summary_${activeSubject.id}") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, activeSubject.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Sci8SubjectIconCanvas(subject = activeSubject, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeSubject.titleHindi,
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "${chapters.size} अध्याय • ${chapters.sumOf { it.totalQuestions }} प्रश्न • $subjectPct% पूर्ण",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { subjectPct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = activeSubject.accentColor,
                            trackColor = palette.cardBorder.copy(alpha = 0.55f),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onStartSubjectPractice(activeSubject) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = activeSubject.accentColor.copy(alpha = 0.18f),
                                    contentColor = activeSubject.accentColor,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sci8_sub_practice_btn"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("विषय अभ्यास", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onStartSubjectExam(activeSubject) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = activeSubject.accentColor,
                                    contentColor = Color(0xFF0B1120),
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sci8_sub_exam_btn"),
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("विषय परीक्षा", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // Chapter cards with 3 unlockable difficulty levels
            itemsIndexed(chapters, key = { _, ch -> ch.chapterId }) { index, chapter ->
                val cp = state.progress.chapterProgress[chapter.chapterId] ?: Sci8ChapterProgress(chapter.chapterId)
                ChapterLevelCard(
                    chapterNumber = index + 1,
                    chapter = chapter,
                    progress = cp,
                    palette = palette,
                    onSelectDifficulty = { diff -> onStartLevel(chapter, diff) },
                )
            }

            item(key = "chapters_bottom") { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun ChapterLevelCard(
    chapterNumber: Int,
    chapter: Sci8ChapterMeta,
    progress: Sci8ChapterProgress,
    palette: Sci8Palette,
    onSelectDifficulty: (Sci8Difficulty) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sci8_chapter_${chapter.chapterId}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(chapter.subject.accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$chapterNumber",
                        color = chapter.subject.accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.chapterName,
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${chapter.totalQuestions} प्रश्न • ${progress.completedLevelsCount}/3 स्तर पूर्ण",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                    )
                }
                if (progress.completedLevelsCount == 3) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "अध्याय पूर्ण",
                        tint = palette.success,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3 Unlockable Level Buttons: Easy -> Medium -> Hard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Sci8Difficulty.entries.forEach { diff ->
                    val unlocked = progress.isUnlocked(diff)
                    val completed = progress.isCompleted(diff)
                    val best = progress.bestScore(diff)
                    val borderColor = when {
                        completed -> palette.success
                        unlocked -> diff.dotColor.copy(alpha = 0.75f)
                        else -> palette.cardBorder
                    }
                    val bgColor = when {
                        completed -> palette.success.copy(alpha = 0.14f)
                        unlocked -> palette.cardElevated
                        else -> palette.cardBg.copy(alpha = 0.6f)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(bgColor)
                            .border(1.2.dp, borderColor, RoundedCornerShape(13.dp))
                            .clickable { onSelectDifficulty(diff) }
                            .padding(horizontal = 6.dp, vertical = 7.dp)
                            .testTag("sci8_lvl_${chapter.chapterId}_${diff.key.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "लॉक स्तर",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                } else if (completed) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "पूर्ण स्तर",
                                        tint = palette.success,
                                        modifier = Modifier.size(13.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(diff.dotColor),
                                    )
                                }
                                Text(
                                    text = diff.labelHindi,
                                    color = if (unlocked) palette.textPrimary else palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    best > 0 -> "सर्वश्रेष्ठ $best"
                                    unlocked -> "20 प्रश्न"
                                    else -> "लॉक"
                                },
                                color = palette.textSecondary,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
