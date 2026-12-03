package com.example.scienceclass9.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scienceclass9.model.Sci9Chapter
import com.example.scienceclass9.model.Sci9ChapterChecklist
import com.example.scienceclass9.model.Sci9ReaderSection
import com.example.scienceclass9.model.Sci9Subject
import com.example.scienceclass9.model.Sci9UiState

@Composable
fun Sci9BookLibraryTab(
    state: Sci9UiState,
    palette: Sci9Palette,
    onSelectSubjectFilter: (Sci9Subject?) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onStartChapterQuiz: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    val activeChapters = remember(state.chapters, state.selectedSubjectFilter) {
        state.chapters.filter { ch ->
            !ch.isArchived && (state.selectedSubjectFilter == null || ch.subject == state.selectedSubjectFilter)
        }
    }
    val archivedChapters = remember(state.chapters) {
        state.chapters.filter { it.isArchived }
    }
    val grand = state.completionReport?.grandTotal

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Digital Textbook Hero Header
        item(key = "sci9_hero") {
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NCERT कक्षा 9 विज्ञान • संपूर्ण डिजिटल पुस्तक",
                                color = palette.accentPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Class 9 Science Book",
                                color = palette.textPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "भौतिकी • रसायन • जीव विज्ञान — 12 वर्तमान + 3 संग्रहीत अध्याय",
                                color = palette.textSecondary,
                                fontSize = 11.5.sp,
                            )
                        }
                        if (grand != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.success.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, palette.success.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "सत्यापित",
                                        tint = palette.success,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${grand.verifiedContentPercent}% सत्यापित",
                                        color = palette.success,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }

                    // Quick book stats row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatBadgePill(
                            label = "अध्याय पढ़े",
                            value = "${state.progress.completedChapterIds.size}/${state.chapters.size}",
                            accent = palette.physicsAccent,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatBadgePill(
                            label = "कुल टॉपिक्स",
                            value = "${grand?.totalTopics ?: 0} (${grand?.totalSubtopics ?: 0} उप)",
                            accent = palette.chemistryAccent,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        StatBadgePill(
                            label = "टेस्ट सटीकता",
                            value = "${state.progress.overallAccuracy}%",
                            accent = palette.biologyAccent,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Subject Filter Chips
        item(key = "sci9_subject_filters") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChipPill(
                    label = "सभी (12)",
                    selected = state.selectedSubjectFilter == null,
                    accent = palette.accentPrimary,
                    palette = palette,
                    tag = "sci9_filter_all",
                    onClick = { onSelectSubjectFilter(null) },
                )
                Sci9Subject.entries.forEach { subj ->
                    val count = state.chapters.count { !it.isArchived && it.subject == subj }
                    FilterChipPill(
                        label = "${subj.shortHindi} ($count)",
                        selected = state.selectedSubjectFilter == subj,
                        accent = palette.accentFor(subj),
                        palette = palette,
                        tag = "sci9_filter_${subj.name.lowercase()}",
                        onClick = { onSelectSubjectFilter(subj) },
                    )
                }
            }
        }

        // Active NCERT Chapters List
        items(activeChapters, key = { it.id }) { chapter ->
            val checklist = state.checklistsByChapter[chapter.id]
            Sci9ChapterListCard(
                chapter = chapter,
                checklist = checklist,
                isCompleted = chapter.id in state.progress.completedChapterIds,
                isBookmarked = chapter.id in state.progress.bookmarkedChapterIds,
                palette = palette,
                onOpen = { onOpenChapter(chapter.id) },
                onStartQuiz = { onStartChapterQuiz(chapter.id) },
                onToggleBookmark = { onToggleBookmark(chapter.id) },
            )
        }

        // Archived / Extra Content Section (Deleted NCERT Chapters — kept strictly separate!)
        if (archivedChapters.isNotEmpty()) {
            item(key = "sci9_archived_toggle") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.archivedAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.archivedAccent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onToggleArchived)
                        .testTag("sci9_archived_section_toggle"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "संग्रहीत / अतिरिक्त NCERT अध्याय (Archived — ${archivedChapters.size})",
                                color = palette.archivedAccent,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "पुराने पाठ्यक्रम से हटाए गए अध्याय अलग से सुरक्षित (प्रतियोगी परीक्षा हेतु)",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                        Icon(
                            imageVector = if (state.showArchivedSection) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "संग्रहीत अध्याय खोलें",
                            tint = palette.archivedAccent,
                        )
                    }
                }
            }

            if (state.showArchivedSection) {
                items(archivedChapters, key = { it.id }) { chapter ->
                    val checklist = state.checklistsByChapter[chapter.id]
                    Sci9ChapterListCard(
                        chapter = chapter,
                        checklist = checklist,
                        isCompleted = chapter.id in state.progress.completedChapterIds,
                        isBookmarked = chapter.id in state.progress.bookmarkedChapterIds,
                        palette = palette,
                        onOpen = { onOpenChapter(chapter.id) },
                        onStartQuiz = { onStartChapterQuiz(chapter.id) },
                        onToggleBookmark = { onToggleBookmark(chapter.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Sci9ChapterListCard(
    chapter: Sci9Chapter,
    checklist: Sci9ChapterChecklist?,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    palette: Sci9Palette,
    onOpen: () -> Unit,
    onStartQuiz: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val accent = palette.accentFor(chapter.subject, chapter.isArchived)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, if (isCompleted) palette.success.copy(alpha = 0.65f) else accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .testTag("sci9_chapter_card_${chapter.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.18f)),
                ) {
                    Text(
                        text = if (chapter.isArchived) "EX" else "Ch ${chapter.chapterNumber}",
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = chapter.subject.shortHindi,
                            color = accent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (checklist != null) {
                            Text(
                                text = "• ${checklist.verifiedPercent}% सत्यापित",
                                color = if (checklist.isFullyComplete) palette.success else palette.warning,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        text = chapter.title,
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = chapter.englishTitle,
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("sci9_bm_${chapter.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "अध्याय बुकमार्क",
                        tint = if (isBookmarked) palette.warning else palette.textSecondary,
                    )
                }
            }

            Text(
                text = "${chapter.topics.size} टॉपिक्स • ${chapter.definitions.size} परिभाषाएँ • ${chapter.diagrams.size} चित्र • ${chapter.totalAllQuestions} प्रश्न",
                color = palette.textSecondary,
                fontSize = 11.5.sp,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpen),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = if (isCompleted) "पुनः पढ़ें (पूर्ण ✓)" else "अध्याय पढ़ें",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onStartQuiz)
                        .testTag("sci9_quiz_btn_${chapter.id}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "टेस्ट दें",
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "टेस्ट",
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full 6-Section Digital Textbook Reader covering all 20 required NCERT elements + 11-Point Verification Checklist.
 */
@Composable
fun Sci9ChapterReaderScreen(
    chapter: Sci9Chapter,
    checklist: Sci9ChapterChecklist?,
    activeSection: Sci9ReaderSection,
    hideDiagramLabels: Boolean,
    isChapterCompleted: Boolean,
    bookmarkedQuestionIds: Set<String>,
    palette: Sci9Palette,
    onSelectSection: (Sci9ReaderSection) -> Unit,
    onToggleHideLabels: () -> Unit,
    onToggleChapterCompleted: () -> Unit,
    onToggleQuestionBookmark: (String) -> Unit,
    onStartChapterQuiz: () -> Unit,
) {
    val accent = palette.accentFor(chapter.subject, chapter.isArchived)

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal 6-section reader tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.navBarBg)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Sci9ReaderSection.entries.forEach { sec ->
                FilterChipPill(
                    label = sec.labelHindi,
                    selected = sec == activeSection,
                    accent = accent,
                    palette = palette,
                    tag = "sci9_sec_${sec.name.lowercase()}",
                    onClick = { onSelectSection(sec) },
                )
            }
        }

        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (activeSection) {
                Sci9ReaderSection.OVERVIEW -> {
                    item(key = "intro") {
                        ReaderBlockCard(
                            badge = chapter.syllabusNote,
                            title = "1. अध्याय परिचय — ${chapter.title}",
                            accent = accent,
                            palette = palette,
                        ) {
                            Text(
                                text = chapter.introduction,
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                                lineHeight = 21.sp,
                            )
                        }
                    }
                    items(chapter.topics, key = { "top_${it.code}" }) { topic ->
                        ReaderBlockCard(
                            badge = "टॉपिक ${topic.code}",
                            title = topic.title,
                            accent = accent,
                            palette = palette,
                        ) {
                            Text(
                                text = topic.summary,
                                color = palette.textSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            topic.subtopics.forEach { sub ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.cardElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(10.dp),
                                    ) {
                                        Text(
                                            text = "${sub.code} ${sub.title}",
                                            color = accent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = sub.content,
                                            color = palette.textPrimary,
                                            fontSize = 13.sp,
                                            lineHeight = 20.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "concepts_facts") {
                        ReaderBlockCard(
                            badge = "मुख्य अवधारणाएँ व तथ्य",
                            title = "महत्वपूर्ण Concepts एवं प्रमुख तथ्य",
                            accent = palette.success,
                            palette = palette,
                        ) {
                            chapter.concepts.forEach { c ->
                                Text(text = "• $c", color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "विशेष परीक्षा तथ्य:", color = palette.warning, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            chapter.keyFacts.forEach { f ->
                                Text(text = "★ $f", color = palette.textSecondary, fontSize = 12.5.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                }

                Sci9ReaderSection.CONCEPTS -> {
                    item(key = "defs") {
                        ReaderBlockCard(
                            badge = "परिभाषाएँ (${chapter.definitions.size})",
                            title = "सभी प्रमुख परिभाषाएँ (Definitions)",
                            accent = accent,
                            palette = palette,
                        ) {
                            chapter.definitions.forEach { d ->
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(text = d.term, color = accent, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text = d.meaning, color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                                }
                            }
                        }
                    }
                    item(key = "laws") {
                        ReaderBlockCard(
                            badge = "नियम एवं सिद्धांत (${chapter.laws.size})",
                            title = "सभी नियम व वैज्ञानिक सिद्धांत",
                            accent = palette.chemistryAccent,
                            palette = palette,
                        ) {
                            chapter.laws.forEach { law ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.cardElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(10.dp),
                                    ) {
                                        Text(text = law.name, color = palette.chemistryAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                        Text(text = law.statement, color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                                        Text(text = "महत्व: ${law.significance}", color = palette.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    item(key = "formulas") {
                        ReaderBlockCard(
                            badge = "सूत्र व SI मात्रक (${chapter.formulas.size})",
                            title = "सभी महत्वपूर्ण सूत्र एवं SI Units",
                            accent = palette.physicsAccent,
                            palette = palette,
                        ) {
                            chapter.formulas.forEach { f ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.physicsAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(0.8.dp, palette.physicsAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(10.dp),
                                    ) {
                                        Text(text = f.title, color = palette.physicsAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text(text = f.expression, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(text = "SI मात्रक: ${f.siUnit}", color = palette.success, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(text = f.variables, color = palette.textSecondary, fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                    item(key = "examples") {
                        ReaderBlockCard(
                            badge = "हल उदाहरण (${chapter.examples.size})",
                            title = "NCERT मानक हल उदाहरण (Examples)",
                            accent = palette.biologyAccent,
                            palette = palette,
                        ) {
                            chapter.examples.forEach { ex ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.cardElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(10.dp),
                                    ) {
                                        Text(text = ex.title, color = palette.biologyAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "प्रश्न: ${ex.problem}", color = palette.textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                        Text(text = "हल:\n${ex.solution}", color = palette.textSecondary, fontSize = 12.5.sp, lineHeight = 19.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Sci9ReaderSection.LAB_DIAGRAMS -> {
                    items(chapter.diagrams, key = { "dg_${it.diagramKey}" }) { diagram ->
                        Sci9DiagramCard(
                            diagram = diagram,
                            accent = accent,
                            palette = palette,
                            hideLabels = hideDiagramLabels,
                            onToggleHideLabels = onToggleHideLabels,
                            modifier = Modifier.widthIn(max = 620.dp),
                        )
                    }
                    items(chapter.activities, key = { "act_${it.code}" }) { act ->
                        ReaderBlockCard(
                            badge = act.code,
                            title = act.title,
                            accent = palette.chemistryAccent,
                            palette = palette,
                        ) {
                            Text(text = "उद्देश्य: ${act.aim}", color = palette.textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text(text = "विधि: ${act.procedure}", color = palette.textSecondary, fontSize = 12.5.sp, lineHeight = 18.sp)
                            Text(text = "प्रेक्षण: ${act.observation}", color = palette.textPrimary, fontSize = 12.5.sp, lineHeight = 18.sp)
                            Text(text = "निष्कर्ष: ${act.conclusion}", color = palette.success, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(chapter.tables, key = { "tbl_${it.title}" }) { tbl ->
                        ReaderBlockCard(
                            badge = "तुलनात्मक तालिका",
                            title = tbl.title,
                            accent = palette.physicsAccent,
                            palette = palette,
                        ) {
                            // Header row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = 0.2f))
                                    .padding(8.dp),
                            ) {
                                tbl.headers.forEach { h ->
                                    Text(
                                        text = h,
                                        color = palette.textPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            tbl.rows.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (idx % 2 == 0) Color.Transparent else palette.cardElevated.copy(alpha = 0.6f))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    row.forEach { cell ->
                                        Text(
                                            text = cell,
                                            color = palette.textSecondary,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Sci9ReaderSection.QUESTIONS -> {
                    item(key = "hdr_it") {
                        SectionSubHeader("पाठगत प्रश्न (In-text Questions — ${chapter.inTextQuestions.size})", accent)
                    }
                    items(chapter.inTextQuestions, key = { it.id }) { q ->
                        ExpandableQaCard(
                            id = q.id,
                            badge = "${q.sectionTag} • ${q.difficulty.labelHindi}",
                            question = q.question,
                            answer = q.answer,
                            extraNote = "व्याख्या: ${q.explanation}",
                            isBookmarked = q.id in bookmarkedQuestionIds,
                            accent = accent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(q.id) },
                        )
                    }
                    item(key = "hdr_ex") {
                        SectionSubHeader("अध्याय अभ्यास प्रश्न (Exercise Questions — ${chapter.exerciseQuestions.size})", palette.chemistryAccent)
                    }
                    items(chapter.exerciseQuestions, key = { it.id }) { q ->
                        ExpandableQaCard(
                            id = q.id,
                            badge = "${q.questionNo} • ${q.difficulty.labelHindi}",
                            question = q.question,
                            answer = q.answer,
                            extraNote = "व्याख्या: ${q.explanation}",
                            isBookmarked = q.id in bookmarkedQuestionIds,
                            accent = palette.chemistryAccent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(q.id) },
                        )
                    }
                    item(key = "hdr_num") {
                        SectionSubHeader("आंकिक प्रश्न एवं चरणबद्ध हल (Numericals — ${chapter.numericalQuestions.size})", palette.biologyAccent)
                    }
                    items(chapter.numericalQuestions, key = { it.id }) { num ->
                        ReaderBlockCard(
                            badge = "आंकिक प्रश्न • ${num.topic} • ${num.difficulty.labelHindi}",
                            title = num.question,
                            accent = palette.biologyAccent,
                            palette = palette,
                        ) {
                            Text(text = "दिया है: ${num.given}", color = palette.textSecondary, fontSize = 12.5.sp)
                            Text(text = "सूत्र: ${num.formula}", color = palette.physicsAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            num.steps.forEachIndexed { idx, step ->
                                Text(text = "चरण ${idx + 1}: $step", color = palette.textPrimary, fontSize = 12.5.sp)
                            }
                            Text(
                                text = "अंतिम उत्तर: ${num.finalAnswer}",
                                color = palette.success,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                Sci9ReaderSection.EXAM_BANK -> {
                    item(key = "quiz_cta_banner") {
                        Button(
                            onClick = onStartChapterQuiz,
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 620.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sci9_reader_start_quiz"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "इस अध्याय का MCQ व A-R टेस्ट शुरू करें",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    item(key = "hdr_sq") {
                        SectionSubHeader("लघु उत्तरीय प्रश्न (Short Answer — ${chapter.shortQuestions.size})", accent)
                    }
                    items(chapter.shortQuestions, key = { it.id }) { q ->
                        ExpandableQaCard(
                            id = q.id,
                            badge = "लघु उत्तरीय • ${q.topic}",
                            question = q.question,
                            answer = q.answer,
                            extraNote = "मुख्य बिंदु: ${q.keyPoints.joinToString(" | ")}",
                            isBookmarked = q.id in bookmarkedQuestionIds,
                            accent = accent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(q.id) },
                        )
                    }
                    item(key = "hdr_lq") {
                        SectionSubHeader("दीर्घ उत्तरीय प्रश्न (Long Answer — ${chapter.longQuestions.size})", palette.chemistryAccent)
                    }
                    items(chapter.longQuestions, key = { it.id }) { q ->
                        ExpandableQaCard(
                            id = q.id,
                            badge = "दीर्घ उत्तरीय • ${q.topic}",
                            question = q.question,
                            answer = q.answer,
                            extraNote = "मुख्य बिंदु: ${q.keyPoints.joinToString(" | ")}",
                            isBookmarked = q.id in bookmarkedQuestionIds,
                            accent = palette.chemistryAccent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(q.id) },
                        )
                    }
                    item(key = "hdr_cq") {
                        SectionSubHeader("अवधारणात्मक प्रश्न (Conceptual — ${chapter.conceptualQuestions.size})", palette.biologyAccent)
                    }
                    items(chapter.conceptualQuestions, key = { it.id }) { q ->
                        ExpandableQaCard(
                            id = q.id,
                            badge = "अवधारणात्मक • ${q.topic}",
                            question = q.question,
                            answer = q.answer,
                            extraNote = "वैज्ञानिक तर्क: ${q.reasoning}",
                            isBookmarked = q.id in bookmarkedQuestionIds,
                            accent = palette.biologyAccent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(q.id) },
                        )
                    }
                    item(key = "hdr_ar") {
                        SectionSubHeader("अभिकथन-कारण प्रश्न (Assertion-Reason — ${chapter.assertionReasonQuestions.size})", palette.archivedAccent)
                    }
                    items(chapter.assertionReasonQuestions, key = { it.id }) { ar ->
                        ExpandableQaCard(
                            id = ar.id,
                            badge = "अभिकथन-कारण • ${ar.topic}",
                            question = "${ar.assertion}\n${ar.reason}",
                            answer = "सही विकल्प: ${ar.options.getOrElse(ar.correctIndex) { "" }}",
                            extraNote = "व्याख्या: ${ar.explanation}",
                            isBookmarked = ar.id in bookmarkedQuestionIds,
                            accent = palette.archivedAccent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(ar.id) },
                        )
                    }
                    item(key = "hdr_mcq") {
                        SectionSubHeader("बहुविकल्पीय प्रश्न बैंक (MCQs — ${chapter.mcqQuestions.size})", accent)
                    }
                    items(chapter.mcqQuestions, key = { it.id }) { mcq ->
                        ExpandableQaCard(
                            id = mcq.id,
                            badge = "MCQ • ${mcq.topic} • ${mcq.difficulty.labelHindi}",
                            question = mcq.question,
                            answer = "सही उत्तर: ${mcq.options.getOrElse(mcq.correctIndex) { "" }}",
                            extraNote = "व्याख्या: ${mcq.explanation}",
                            isBookmarked = mcq.id in bookmarkedQuestionIds,
                            accent = accent,
                            palette = palette,
                            onToggleBookmark = { onToggleQuestionBookmark(mcq.id) },
                        )
                    }
                }

                Sci9ReaderSection.SUMMARY_CHECK -> {
                    item(key = "summary") {
                        ReaderBlockCard(
                            badge = "अध्याय सारांश",
                            title = "मुख्य सारांश बिंदु (Chapter Summary)",
                            accent = accent,
                            palette = palette,
                        ) {
                            chapter.summaryPoints.forEach { pt ->
                                Text(text = "• $pt", color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                    item(key = "rev_notes") {
                        ReaderBlockCard(
                            badge = "त्वरित रिवीजन नोट्स",
                            title = "परीक्षा हेतु Rapid Revision Notes",
                            accent = palette.warning,
                            palette = palette,
                        ) {
                            chapter.revisionNotes.forEach { note ->
                                Text(text = "⚡ $note", color = palette.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                    if (checklist != null) {
                        item(key = "checklist_card") {
                            ReaderBlockCard(
                                badge = "सत्यापन चेकलिस्ट • ${checklist.verifiedPercent}% Complete • Missing: ${checklist.missingCount}",
                                title = "अध्याय पूर्णता सत्यापन चेकलिस्ट (11/11 जाँच)",
                                accent = if (checklist.isFullyComplete) palette.success else palette.warning,
                                palette = palette,
                            ) {
                                checklist.items.forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (item.verified) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (item.verified) palette.success else palette.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.labelHindi,
                                                color = palette.textPrimary,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = item.detail,
                                                color = palette.textSecondary,
                                                fontSize = 11.sp,
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onToggleChapterCompleted,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isChapterCompleted) palette.success else accent,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("sci9_mark_chapter_complete"),
                                ) {
                                    Text(
                                        text = if (isChapterCompleted) "अध्याय पूर्ण चिह्नित ✓" else "अध्याय को पढ़ा हुआ चिह्नित करें",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderBlockCard(
    badge: String,
    title: String,
    accent: Color,
    palette: Sci9Palette,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Text(
                text = badge,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            content()
        }
    }
}

@Composable
private fun ExpandableQaCard(
    id: String,
    badge: String,
    question: String,
    answer: String,
    extraNote: String,
    isBookmarked: Boolean,
    accent: Color,
    palette: Sci9Palette,
    onToggleBookmark: () -> Unit,
) {
    var expanded by remember(id) { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = badge,
                    color = accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "प्रश्न बुकमार्क",
                        tint = if (isBookmarked) palette.warning else palette.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = question,
                color = palette.textPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 19.sp,
            )
            Text(
                text = if (expanded) "उत्तर छिपाएँ ▲" else "विस्तृत उत्तर देखें ▼",
                color = accent,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
            if (expanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.cardElevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(10.dp),
                    ) {
                        Text(
                            text = answer,
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        if (extraNote.isNotBlank()) {
                            Text(
                                text = extraNote,
                                color = palette.textSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionSubHeader(title: String, accent: Color) {
    Text(
        text = title,
        color = accent,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .padding(top = 4.dp),
    )
}

@Composable
fun StatBadgePill(
    label: String,
    value: String,
    accent: Color,
    palette: Sci9Palette,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.cardElevated,
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            Text(text = value, color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(text = label, color = palette.textSecondary, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    palette: Sci9Palette,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else palette.cardBg,
        border = BorderStroke(1.dp, if (selected) accent else palette.cardBorder),
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
