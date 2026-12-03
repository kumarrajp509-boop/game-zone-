package com.example.periodictable.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.periodictable.data.PeriodicTableParser
import com.example.periodictable.model.ChemicalElement
import com.example.periodictable.model.PeriodicLanguage
import com.example.periodictable.model.PeriodicTableUiState

@Composable
fun PeriodicCompareTab(
    uiState: PeriodicTableUiState,
    colors: PeriodicThemeColors,
    onSetCompareElements: (Int, Int) -> Unit,
    onSwapCompare: () -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val first = uiState.compareFirstElement ?: return
    val second = uiState.compareSecondElement ?: return
    val lang = uiState.progress.language
    var pickingSlot by remember { mutableIntStateOf(0) } // 0 = none, 1 = first, 2 = second

    if (pickingSlot != 0) {
        ElementPickerDialog(
            elements = uiState.elements,
            lang = lang,
            colors = colors,
            onDismiss = { pickingSlot = 0 },
            onSelect = { chosenZ ->
                if (pickingSlot == 1) {
                    onSetCompareElements(chosenZ, second.atomicNumber)
                } else {
                    onSetCompareElements(first.atomicNumber, chosenZ)
                }
                pickingSlot = 0
            },
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "cmp_header") {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) "दो तत्वों की तुलना करें" else "Compare Any Two Elements",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary,
                )
                Text(
                    text = "Tap either card below to pick any of the 118 elements side-by-side.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }

        // Dual Selector Cards + Swap Button
        item(key = "cmp_selectors") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CompareHeaderElementCard(
                    element = first,
                    lang = lang,
                    colors = colors,
                    testTag = "pt_cmp_pick_1",
                    onPick = { pickingSlot = 1 },
                    onOpenDetail = { onOpenDetail(first.atomicNumber) },
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    onClick = onSwapCompare,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.chipBg,
                    border = BorderStroke(1.dp, colors.accentCyan),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("pt_cmp_swap"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap elements", tint = colors.accentCyan)
                    }
                }

                CompareHeaderElementCard(
                    element = second,
                    lang = lang,
                    colors = colors,
                    testTag = "pt_cmp_pick_2",
                    onPick = { pickingSlot = 2 },
                    onOpenDetail = { onOpenDetail(second.atomicNumber) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Side-by-Side Comparison Matrix
        item(key = "cmp_table") {
            val rows = listOf(
                Triple("Atomic Number (Z)", "${first.atomicNumber}", "${second.atomicNumber}"),
                Triple("Atomic Mass", "${first.atomicMass} u", "${second.atomicMass} u"),
                Triple("Category", first.category.shortLabel, second.category.shortLabel),
                Triple("Metal / Non-metal", first.broadClass.labelEn, second.broadClass.labelEn),
                Triple("Physical State", first.physicalState.labelEn, second.physicalState.labelEn),
                Triple("Group / Period / Block", "G${first.group} • P${first.period} • ${first.block}", "G${second.group} • P${second.period} • ${second.block}"),
                Triple("Electron Shells", first.shells.joinToString(", "), second.shells.joinToString(", ")),
                Triple("Electron Config", first.electronConfiguration, second.electronConfiguration),
                Triple("Valency / Ox. States", first.valency, second.valency),
                Triple("Density", first.density, second.density),
                Triple("Melting Point", first.meltingPoint, second.meltingPoint),
                Triple("Boiling Point", first.boilingPoint, second.boilingPoint),
                Triple("Occurrence", first.occurrence.labelEn, second.occurrence.labelEn),
                Triple("Discovery Year", first.discoveryYear, second.discoveryYear),
                Triple("Key Uses", first.usesEn, second.usesEn),
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassCard,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    rows.forEachIndexed { idx, (label, leftVal, rightVal) ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = 6.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.accentCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = leftVal,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(colors.borderSubtle.copy(alpha = 0.5f)),
                                )
                                Text(
                                    text = rightVal,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (idx < rows.lastIndex) {
                            HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.35f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareHeaderElementCard(
    element: ChemicalElement,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    testTag: String,
    onPick: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = element.category.accent(colors.isDark)
    Surface(
        onClick = onPick,
        shape = RoundedCornerShape(18.dp),
        color = colors.glassCard,
        border = BorderStroke(1.4.dp, accent),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(10.dp),
        ) {
            Text(
                text = "TAP TO CHANGE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                color = accent,
            )
            Box(modifier = Modifier.size(68.dp)) {
                BohrAtom3DCanvas(
                    shells = element.shells,
                    accentColor = accent,
                    isDark = colors.isDark,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Text(
                text = "${element.atomicNumber} • ${element.symbol}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.textPrimary,
            )
            Text(
                text = element.shortName(lang),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Details →",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accentCyan,
                modifier = Modifier
                    .clickable(onClick = onOpenDetail)
                    .padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ElementPickerDialog(
    elements: List<ChemicalElement>,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(elements, query) {
        elements.filter { it.matchesSearch(query) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = if (lang == PeriodicLanguage.HINDI) "तत्व चुनें (1–118)" else "Pick an Element (1–118)",
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search name, symbol, or Z...") },
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(300.dp),
                ) {
                    items(filtered, key = { "pick_${it.atomicNumber}" }) { el ->
                        val accent = el.category.accent(colors.isDark)
                        Surface(
                            onClick = { onSelect(el.atomicNumber) },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.chipBg,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = "${el.atomicNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(28.dp),
                                )
                                Text(
                                    text = el.symbol,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(34.dp),
                                )
                                Text(
                                    text = "${el.nameEn} (${el.nameHi})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.accentCyan)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodicRevisionAndExamTab(
    uiState: PeriodicTableUiState,
    colors: PeriodicThemeColors,
    onFlipCard: () -> Unit,
    onStepCard: (Int, Int) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleRevised: (Int) -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val lang = uiState.progress.language
    val favs = uiState.progress.favoriteElements
    val revised = uiState.progress.revisedElements

    val deck = remember(uiState.elements, uiState.revisionOnlyFavorites, favs) {
        if (uiState.revisionOnlyFavorites && favs.isNotEmpty()) {
            uiState.elements.filter { it.atomicNumber in favs }
        } else {
            uiState.elements
        }
    }
    val safeIndex = if (deck.isEmpty()) 0 else uiState.revisionIndex.coerceIn(0, deck.lastIndex)
    val currentCard = deck.getOrNull(safeIndex)

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Revision Mastery Bar + Favorites Filter
        item(key = "rev_progress") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassCard,
                border = BorderStroke(1.dp, colors.accentGreen.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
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
                        Column {
                            Text(
                                text = if (lang == PeriodicLanguage.HINDI) "तत्व-वार रिवीजन मोड" else "Element-Wise Revision Mode",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "${revised.size} / 118 Elements Revised",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accentGreen,
                            )
                        }
                        Surface(
                            onClick = onToggleFavoritesOnly,
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.revisionOnlyFavorites) colors.accentRed.copy(alpha = 0.22f) else colors.chipBg,
                            border = BorderStroke(1.dp, if (uiState.revisionOnlyFavorites) colors.accentRed else colors.borderSubtle),
                        ) {
                            Text(
                                text = if (uiState.revisionOnlyFavorites) "❤️ Favourites Only" else "All 118 Deck",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.revisionOnlyFavorites) colors.accentRed else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    val pct = (revised.size / 118f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.chipBg),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pct.coerceAtLeast(if (revised.isNotEmpty()) 0.04f else 0f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(listOf(colors.accentCyan, colors.accentGreen))),
                        )
                    }
                }
            }
        }

        // 2. Interactive Revision Flashcard
        if (currentCard != null) {
            item(key = "rev_flashcard") {
                val accent = currentCard.category.accent(colors.isDark)
                val isMarked = currentCard.atomicNumber in revised

                Surface(
                    onClick = onFlipCard,
                    shape = RoundedCornerShape(22.dp),
                    color = colors.glassCard,
                    border = BorderStroke(1.6.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pt_revision_flashcard"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Card ${safeIndex + 1} / ${deck.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Flip, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                                Text(
                                    text = if (uiState.revisionFlipped) "Tap to Hide" else "Tap to Reveal",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                )
                            }
                        }

                        if (!uiState.revisionFlipped) {
                            // Front of Flashcard
                            Text(
                                text = "${currentCard.atomicNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent,
                            )
                            Text(
                                text = currentCard.symbol,
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "${currentCard.nameEn} • ${currentCard.nameHi}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Group ${currentCard.group} • Period ${currentCard.period} • ${currentCard.block}-block • Mass ${currentCard.atomicMass}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            // Back of Flashcard: Hindi meaning, Config, Valency, Uses & SSC Exam Fact
                            Text(
                                text = "${currentCard.nameEn} (${currentCard.nameHi}) — ${currentCard.category.labelEn}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Config: ${currentCard.electronConfiguration} | Valency: ${currentCard.valency}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentCyan,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = currentCard.whatIsItHi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.accentGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (lang == PeriodicLanguage.HINDI) currentCard.sscExamFactsHi else currentCard.sscExamFactsEn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        // Controls: Prev | Mark Revised | Full Details | Next
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = { onStepCard(-1, deck.size) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("pt_rev_prev"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = colors.textPrimary)
                            }

                            Button(
                                onClick = { onToggleRevised(currentCard.atomicNumber) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMarked) colors.accentGreen else colors.chipBg,
                                    contentColor = if (isMarked) Color(0xFF04200E) else colors.textPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("pt_rev_mark"),
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(if (isMarked) "Revised ✓" else "Mark Done", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { onOpenDetail(currentCard.atomicNumber) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = "Open Detail", tint = colors.accentCyan, modifier = Modifier.size(17.dp))
                            }

                            OutlinedButton(
                                onClick = { onStepCard(1, deck.size) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("pt_rev_next"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = colors.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // 3. SSC CGL & COMPETITIVE EXAM IMPORTANT FACTS SECTION
        item(key = "ssc_section_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Icon(Icons.Filled.School, contentDescription = null, tint = colors.accentGold, modifier = Modifier.size(22.dp))
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) "SSC CGL व प्रतियोगी परीक्षा के महत्वपूर्ण तथ्य" else "SSC CGL & Competitive Exam High-Yield Facts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.accentGold,
                )
            }
        }

        items(PeriodicTableParser.sscHighYieldHighlights, key = { it.id }) { highlight ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassCard,
                border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Text(
                        text = if (lang == PeriodicLanguage.HINDI) highlight.titleHi else "${highlight.titleEn} • ${highlight.titleHi}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.accentGold,
                    )
                    if (lang != PeriodicLanguage.HINDI) {
                        Text(highlight.summaryEn, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                    }
                    if (lang != PeriodicLanguage.ENGLISH) {
                        Text(
                            highlight.summaryHi,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lang == PeriodicLanguage.HINDI) colors.textPrimary else colors.textSecondary,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        highlight.elementNumbers.forEach { z ->
                            val el = uiState.elements.firstOrNull { it.atomicNumber == z }
                            if (el != null) {
                                val accent = el.category.accent(colors.isDark)
                                Surface(
                                    onClick = { onOpenDetail(z) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                ) {
                                    Text(
                                        text = "${el.symbol} (${el.atomicNumber})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
