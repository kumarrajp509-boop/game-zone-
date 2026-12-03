package com.example.periodictable.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.periodictable.model.ChemicalElement
import com.example.periodictable.model.PeriodicLanguage

@Composable
fun PeriodicElementDetailScreen(
    element: ChemicalElement,
    lang: PeriodicLanguage,
    isFavorite: Boolean,
    isRevised: Boolean,
    colors: PeriodicThemeColors,
    onBack: () -> Unit,
    onStepElement: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleRevised: () -> Unit,
    onCycleLanguage: () -> Unit,
    onCompareWithAnother: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val accent = element.category.accent(colors.isDark)
    var animateOrbit by remember { mutableStateOf(true) }
    var is3DOrbit by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface.copy(alpha = 0.92f))
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pt_detail_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Periodic Table",
                            tint = colors.textPrimary,
                        )
                    }

                    // Prev / Current / Next Quick Navigation (1..118)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            onClick = { onStepElement(-1) },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.chipBg,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("pt_detail_prev"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous element", tint = colors.textPrimary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, accent),
                        ) {
                            Text(
                                text = "#${element.atomicNumber} ${element.symbol}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                        Surface(
                            onClick = { onStepElement(1) },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.chipBg,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("pt_detail_next"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next element", tint = colors.textPrimary)
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onCycleLanguage,
                            modifier = Modifier.testTag("pt_detail_lang"),
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = "Switch Language", tint = colors.accentCyan)
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("pt_detail_fav"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle Favourite",
                                tint = if (isFavorite) colors.accentRed else colors.textSecondary,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = innerPadding.calculateTopPadding() + 10.dp,
                    bottom = 26.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                // 1. HERO ELEMENT CARD (1. Atomic No, 2. English+Hindi Name, 3. Symbol, 4. Atomic Mass)
                item(key = "detail_hero") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.glassCard,
                        border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(accent, colors.accentCyan))),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                // Iconic Tile (matches Reference Image 1)
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.36f), accent.copy(alpha = 0.12f))))
                                        .border(2.dp, accent, RoundedCornerShape(18.dp))
                                        .padding(8.dp),
                                ) {
                                    Text(
                                        text = "${element.atomicNumber}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = accent,
                                        modifier = Modifier.align(Alignment.TopStart),
                                    )
                                    Text(
                                        text = "${element.block}-blk",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = colors.textSecondary,
                                        modifier = Modifier.align(Alignment.TopEnd),
                                    )
                                    Text(
                                        text = element.symbol,
                                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.textPrimary,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                    Text(
                                        text = "${element.atomicMass} u",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = element.nameEn,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = element.nameHi,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                    )
                                    Text(
                                        text = "${element.category.labelEn} • ${element.category.labelHi}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        MiniBadge("${element.broadClass.labelEn} (${element.broadClass.labelHi})", element.broadClass.color)
                                        MiniBadge(element.physicalState.labelEn.substringBefore(" "), element.physicalState.color)
                                    }
                                }
                            }

                            // Action Strip: Mark as Revised + Compare
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = onToggleRevised,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isRevised) colors.accentGreen else colors.chipBg,
                                        contentColor = if (isRevised) Color(0xFF032010) else colors.textPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("pt_detail_mark_revised"),
                                ) {
                                    Icon(
                                        imageVector = if (isRevised) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRevised) "Revised ✓" else "Mark Revised",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                }

                                Button(
                                    onClick = onCompareWithAnother,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.accentCyan.copy(alpha = 0.2f),
                                        contentColor = colors.accentCyan,
                                    ),
                                    border = BorderStroke(1.dp, colors.accentCyan),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("pt_detail_compare"),
                                ) {
                                    Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (lang == PeriodicLanguage.HINDI) "तुलना करें" else "Compare",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Scientific Uncertainty / Estimated Notice (only when applicable!)
                if (element.uncertaintyNoteEn.isNotBlank()) {
                    item(key = "detail_uncertainty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.accentGold.copy(alpha = if (colors.isDark) 0.14f else 0.12f),
                            border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(Icons.Filled.Warning, contentDescription = "Scientific uncertainty note", tint = colors.accentGold, modifier = Modifier.size(20.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "Scientific Uncertainty / Estimated Values",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.accentGold,
                                    )
                                    if (lang != PeriodicLanguage.HINDI) {
                                        Text(element.uncertaintyNoteEn, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                                    }
                                    if (lang != PeriodicLanguage.ENGLISH && element.uncertaintyNoteHi.isNotBlank()) {
                                        Text(element.uncertaintyNoteHi, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. WHAT IS THIS ELEMENT? (Item #6: Simple Hindi Explanation + English)
                item(key = "detail_what_is_it") {
                    DetailNarrativeCard(
                        icon = Icons.Filled.Info,
                        titleEn = "What is ${element.nameEn}? (यह तत्व क्या है?)",
                        accent = accent,
                        colors = colors,
                        hindiPrimaryFirst = true,
                        englishText = element.whatIsItEn,
                        hindiText = element.whatIsItHi,
                        lang = lang,
                    )
                }

                // 4. INTERACTIVE 3D / BOHR ATOM SHELL VISUALIZER (Inspired by Reference Images 1 & 2)
                item(key = "detail_atom_model") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.glassCard,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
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
                                        text = if (lang == PeriodicLanguage.HINDI) "परमाणु संरचना व इलेक्ट्रॉन कोश" else "Atomic Shell Model & Electron Config",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = element.electronConfiguration,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        onClick = { is3DOrbit = !is3DOrbit },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.chipBg,
                                        border = BorderStroke(1.dp, if (is3DOrbit) colors.accentCyan else colors.borderSubtle),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        ) {
                                            Icon(Icons.Filled.ViewInAr, contentDescription = "Toggle 3D/2D", tint = colors.accentCyan, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(if (is3DOrbit) "3D" else "2D", style = MaterialTheme.typography.labelSmall, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Surface(
                                        onClick = { animateOrbit = !animateOrbit },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.chipBg,
                                    ) {
                                        Box(modifier = Modifier.padding(6.dp)) {
                                            Icon(
                                                imageVector = if (animateOrbit) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Pause/Play orbit",
                                                tint = colors.textPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            BohrAtom3DCanvas(
                                shells = element.shells,
                                accentColor = accent,
                                isDark = colors.isDark,
                                animate = animateOrbit,
                                is3DPerspective = is3DOrbit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                            )

                            // K L M N O P Q Shell Chips
                            val shellNames = listOf("K", "L", "M", "N", "O", "P", "Q")
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                element.shells.forEachIndexed { idx, count ->
                                    val sName = shellNames.getOrElse(idx) { "S${idx + 1}" }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.16f),
                                        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.55f)),
                                    ) {
                                        Text(
                                            text = "$sName: $count",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. SCIENTIFIC FACT BOX (Covers items 1–4, 7–19 cleanly!)
                item(key = "detail_fact_box") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.glassCard,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text(
                                text = if (lang == PeriodicLanguage.HINDI) "वैज्ञानिक तथ्य बॉक्स (Fact Box)" else "Scientific Fact Box",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent,
                            )
                            HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.5f))

                            FactBoxRow("Atomic Number (परमाणु संख्या)", "${element.atomicNumber}", colors)
                            FactBoxRow("Chemical Symbol (प्रतीक)", element.symbol, colors)
                            FactBoxRow("Atomic Mass (परमाणु द्रव्यमान)", "${element.atomicMass} u" + if (element.isMassEstimated) " (isotope mass no.)" else "", colors)
                            FactBoxRow("Classification (वर्गीकरण)", "${element.broadClass.labelEn} (${element.broadClass.labelHi}) • ${element.category.labelEn}", colors)
                            FactBoxRow("Physical State (भौतिक अवस्था)", "${element.physicalState.labelEn} (${element.physicalState.labelHi})", colors)
                            FactBoxRow("Appearance & Colour (रंग व रूप)", bilingualInline(element.appearanceEn, element.appearanceHi, lang), colors)
                            FactBoxRow("Density (घनत्व)", element.density, colors)
                            FactBoxRow("Melting Point (गलनांक)", element.meltingPoint, colors)
                            FactBoxRow("Boiling Point (क्वथनांक)", element.boilingPoint, colors)
                            FactBoxRow("Electron Config (इलेक्ट्रॉन विन्यास)", element.electronConfiguration, colors)
                            FactBoxRow("Valency / Oxidation States (संयोजकता)", element.valency, colors)
                            FactBoxRow("Group & Period (वर्ग और आवर्त)", "Group ${element.group} • Period ${element.period}", colors)
                            FactBoxRow("Block (ब्लॉक)", "${element.block}-block", colors)
                            FactBoxRow("Natural / Synthetic (प्राकृतिक / कृत्रिम)", "${element.occurrence.labelEn} (${element.occurrence.labelHi})", colors)
                            FactBoxRow("Discovery Year (खोज वर्ष)", element.discoveryYear, colors)
                            FactBoxRow("Discoverer (खोजकर्ता)", bilingualInline(element.discovererEn, element.discovererHi, lang), colors, showDivider = false)
                        }
                    }
                }

                // 6. USES – Where and Why it is Used (Item #5)
                item(key = "detail_uses") {
                    DetailNarrativeCard(
                        icon = Icons.Filled.Build,
                        titleEn = "Uses — Where & Why It Is Used (प्रमुख उपयोग)",
                        accent = colors.accentCyan,
                        colors = colors,
                        englishText = element.usesEn,
                        hindiText = element.usesHi,
                        lang = lang,
                    )
                }

                // 7. DAILY LIFE APPLICATIONS (Item #21)
                item(key = "detail_daily_life") {
                    DetailNarrativeCard(
                        icon = Icons.Filled.Home,
                        titleEn = "Daily Life Applications (दैनिक जीवन में उपयोग)",
                        accent = colors.accentGreen,
                        colors = colors,
                        englishText = element.dailyLifeEn,
                        hindiText = element.dailyLifeHi,
                        lang = lang,
                    )
                }

                // 8. CHEMICAL PROPERTIES (Item #22)
                item(key = "detail_chemical_props") {
                    DetailNarrativeCard(
                        icon = Icons.Filled.Science,
                        titleEn = "Chemical Properties (रासायनिक गुण)",
                        accent = colors.accentPurple,
                        colors = colors,
                        englishText = element.chemicalPropertiesEn,
                        hindiText = element.chemicalPropertiesHi,
                        lang = lang,
                    )
                }

                // 9. IMPORTANT FACTS (Item #20)
                item(key = "detail_important_facts") {
                    DetailNarrativeCard(
                        icon = Icons.Filled.AutoAwesome,
                        titleEn = "Important Scientific Facts (महत्वपूर्ण तथ्य)",
                        accent = colors.accentGold,
                        colors = colors,
                        englishText = element.importantFactsEn,
                        hindiText = element.importantFactsHi,
                        lang = lang,
                    )
                }

                // 10. SSC CGL & COMPETITIVE EXAM IMPORTANT FACTS (Item #23)
                item(key = "detail_ssc_facts") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.accentGold.copy(alpha = if (colors.isDark) 0.14f else 0.10f),
                        border = BorderStroke(1.5.dp, colors.accentGold.copy(alpha = 0.85f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = colors.accentGold, modifier = Modifier.size(22.dp))
                                Text(
                                    text = "SSC CGL & Competitive Exam Facts",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.accentGold,
                                )
                            }
                            if (lang != PeriodicLanguage.HINDI) {
                                Text(
                                    text = element.sscExamFactsEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                )
                            }
                            if (lang != PeriodicLanguage.ENGLISH) {
                                Text(
                                    text = element.sscExamFactsHi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (lang == PeriodicLanguage.HINDI) colors.textPrimary else colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FactBoxRow(
    label: String,
    value: String,
    colors: PeriodicThemeColors,
    showDivider: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                modifier = Modifier.weight(0.46f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                modifier = Modifier.weight(0.54f),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.3f))
        }
    }
}

@Composable
private fun DetailNarrativeCard(
    icon: ImageVector,
    titleEn: String,
    accent: Color,
    colors: PeriodicThemeColors,
    englishText: String,
    hindiText: String,
    lang: PeriodicLanguage,
    hindiPrimaryFirst: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.glassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent,
                )
            }
            if (hindiPrimaryFirst) {
                if (lang != PeriodicLanguage.ENGLISH) {
                    Text(
                        text = hindiText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, lineHeight = 22.sp),
                        color = colors.textPrimary,
                    )
                }
                if (lang != PeriodicLanguage.HINDI) {
                    Text(
                        text = englishText,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = if (lang == PeriodicLanguage.ENGLISH) colors.textPrimary else colors.textSecondary,
                    )
                }
            } else {
                if (lang != PeriodicLanguage.HINDI) {
                    Text(
                        text = englishText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = colors.textPrimary,
                    )
                }
                if (lang != PeriodicLanguage.ENGLISH) {
                    Text(
                        text = hindiText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = if (lang == PeriodicLanguage.HINDI) colors.textPrimary else colors.textSecondary,
                    )
                }
            }
        }
    }
}

private fun bilingualInline(en: String, hi: String, lang: PeriodicLanguage): String = when (lang) {
    PeriodicLanguage.ENGLISH -> en
    PeriodicLanguage.HINDI -> hi
    PeriodicLanguage.BILINGUAL -> "$en\n$hi"
}
