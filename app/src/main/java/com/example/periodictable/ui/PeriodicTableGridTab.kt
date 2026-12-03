package com.example.periodictable.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.periodictable.model.ChemicalElement
import com.example.periodictable.model.ElementCategory
import com.example.periodictable.model.PeriodicLanguage
import com.example.periodictable.model.PeriodicPropertyFilter
import com.example.periodictable.model.PeriodicTableUiState

@Composable
fun PeriodicTableExplorerTab(
    uiState: PeriodicTableUiState,
    colors: PeriodicThemeColors,
    onUpdateSearch: (String) -> Unit,
    onSelectCategory: (ElementCategory?) -> Unit,
    onSelectPropertyFilter: (PeriodicPropertyFilter) -> Unit,
    onToggleGridOrList: () -> Unit,
    onAdjustZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onSelectSpotlight: (Int) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCompareElement: (Int) -> Unit,
) {
    val lang = uiState.progress.language
    val favorites = uiState.progress.favoriteElements
    val revised = uiState.progress.revisedElements

    val matchingSet = remember(
        uiState.elements,
        uiState.searchQuery,
        uiState.selectedCategory,
        uiState.selectedPropertyFilter,
        favorites,
    ) {
        uiState.elements.filter { el ->
            el.matchesSearch(uiState.searchQuery) &&
                (uiState.selectedCategory == null || el.category == uiState.selectedCategory) &&
                el.matchesPropertyFilter(uiState.selectedPropertyFilter, favorites)
        }.map { it.atomicNumber }.toSet()
    }

    val filteredList = remember(uiState.elements, matchingSet) {
        uiState.elements.filter { it.atomicNumber in matchingSet }
    }

    val hasActiveFilter = uiState.searchQuery.isNotBlank() ||
        uiState.selectedCategory != null ||
        uiState.selectedPropertyFilter != PeriodicPropertyFilter.ALL

    val gridLookup = remember(uiState.elements) {
        uiState.elements.associateBy { it.gridRow to it.gridCol }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Search Bar + Grid/List Switcher + Match Counter
        item(key = "pt_search_row") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassCard)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search elements",
                        tint = colors.accentCyan,
                        modifier = Modifier.size(19.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = if (lang == PeriodicLanguage.HINDI) {
                                    "तत्व खोजें (नाम, प्रतीक, परमाणु संख्या...)"
                                } else {
                                    "Search name, Hindi, symbol, or Z (e.g. Fe, सोना, 79)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = onUpdateSearch,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                            cursorBrush = SolidColor(colors.accentCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pt_search_input"),
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onUpdateSearch("") },
                        )
                    }
                }

                Surface(
                    onClick = onToggleGridOrList,
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassCard,
                    border = BorderStroke(1.dp, colors.accentCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pt_toggle_view_mode"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (uiState.isGridTableMode) Icons.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = if (uiState.isGridTableMode) "Switch to Card List" else "Switch to 3D Periodic Table",
                            tint = colors.accentCyan,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // 2. Property Classification Filter Chips (Metals, Non-metals, Metalloids, Solid, Liquid, Gas, Synthetic, Favourites)
        item(key = "pt_property_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(PeriodicPropertyFilter.entries, key = { it.name }) { filter ->
                    val selected = filter == uiState.selectedPropertyFilter
                    val label = when (lang) {
                        PeriodicLanguage.HINDI -> filter.labelHi
                        else -> filter.labelEn
                    }
                    Surface(
                        onClick = { onSelectPropertyFilter(filter) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.accentCyan.copy(alpha = 0.22f) else colors.chipBg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) colors.accentCyan else colors.borderSubtle.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("pt_prop_${filter.name.lowercase()}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (filter == PeriodicPropertyFilter.FAVORITES) "❤️ $label (${favorites.size})" else label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                                color = if (selected) colors.accentCyan else colors.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // 3. Interactive 10-Category Color-Coded Legend
        item(key = "pt_category_legend") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (lang == PeriodicLanguage.HINDI) {
                            "रंग-आधारित 10 श्रेणियाँ (${matchingSet.size}/118 तत्व)"
                        } else {
                            "10 Color-Coded Categories • Showing ${matchingSet.size}/118"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textSecondary,
                    )
                    if (hasActiveFilter) {
                        Text(
                            text = if (lang == PeriodicLanguage.HINDI) "फ़िल्टर हटाएँ" else "Reset Filters",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentGold,
                            modifier = Modifier
                                .clickable {
                                    onUpdateSearch("")
                                    onSelectCategory(null)
                                    onSelectPropertyFilter(PeriodicPropertyFilter.ALL)
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(ElementCategory.entries, key = { it.name }) { cat ->
                        val isSelected = uiState.selectedCategory == cat
                        val catColor = cat.accent(colors.isDark)
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) catColor.copy(alpha = 0.28f) else colors.glassCard,
                            border = BorderStroke(
                                width = if (isSelected) 1.6.dp else 1.dp,
                                color = if (isSelected) catColor else catColor.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier.testTag("pt_cat_${cat.name.lowercase()}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(catColor),
                                )
                                Text(
                                    text = when (lang) {
                                        PeriodicLanguage.HINDI -> cat.labelHi
                                        else -> cat.shortLabel
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                    color = if (isSelected) catColor else colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Floating Selected Element 3D Spotlight Preview Card (matches sleek Reference Image 2!)
        uiState.spotlightElement?.let { spot ->
            item(key = "pt_spotlight") {
                SpotlightElementCard(
                    element = spot,
                    lang = lang,
                    isFavorite = spot.atomicNumber in favorites,
                    isRevised = spot.atomicNumber in revised,
                    colors = colors,
                    onOpenDetail = { onOpenDetail(spot.atomicNumber) },
                    onToggleFavorite = { onToggleFavorite(spot.atomicNumber) },
                    onCompare = { onCompareElement(spot.atomicNumber) },
                )
            }
        }

        // 5. Either Interactive 18-Column 3D Periodic Table Grid OR Fast Filterable Card List
        if (uiState.isGridTableMode) {
            item(key = "pt_3d_grid_canvas") {
                PeriodicTable3DGridCard(
                    gridLookup = gridLookup,
                    matchingSet = matchingSet,
                    hasActiveFilter = hasActiveFilter,
                    spotlightZ = uiState.spotlightAtomicNumber,
                    favorites = favorites,
                    zoom = uiState.tableZoom,
                    lang = lang,
                    colors = colors,
                    onAdjustZoom = onAdjustZoom,
                    onResetZoom = onResetZoom,
                    onTapElement = { z ->
                        if (uiState.spotlightAtomicNumber == z) {
                            onOpenDetail(z)
                        } else {
                            onSelectSpotlight(z)
                        }
                    },
                    onOpenDetail = onOpenDetail,
                )
            }
        } else {
            if (filteredList.isEmpty()) {
                item(key = "pt_empty_list") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassCard,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text(
                                text = if (lang == PeriodicLanguage.HINDI) "कोई तत्व नहीं मिला" else "No matching elements found",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Try searching by symbol (Au, Fe), Hindi name (सोना), or atomic number (1–118).",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(filteredList, key = { "pt_list_${it.atomicNumber}" }) { el ->
                    ElementListRowCard(
                        element = el,
                        lang = lang,
                        isFavorite = el.atomicNumber in favorites,
                        isRevised = el.atomicNumber in revised,
                        colors = colors,
                        onOpenDetail = { onOpenDetail(el.atomicNumber) },
                        onToggleFavorite = { onToggleFavorite(el.atomicNumber) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotlightElementCard(
    element: ChemicalElement,
    lang: PeriodicLanguage,
    isFavorite: Boolean,
    isRevised: Boolean,
    colors: PeriodicThemeColors,
    onOpenDetail: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCompare: () -> Unit,
) {
    val accent = element.category.accent(colors.isDark)
    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(20.dp),
        color = colors.glassCard,
        border = BorderStroke(
            1.4.dp,
            Brush.horizontalGradient(listOf(accent, colors.accentPurple.copy(alpha = 0.7f), colors.accentCyan)),
        ),
        shadowElevation = if (colors.isDark) 8.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pt_spotlight_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                // 3D Glowing Element Tile
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(accent.copy(alpha = 0.32f), accent.copy(alpha = 0.10f)),
                            ),
                        )
                        .border(1.8.dp, accent, RoundedCornerShape(16.dp))
                        .padding(6.dp),
                ) {
                    Text(
                        text = element.atomicNumber.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent,
                        modifier = Modifier.align(Alignment.TopStart),
                    )
                    Text(
                        text = element.physicalState.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = element.physicalState.color,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                    Text(
                        text = element.symbol,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    Text(
                        text = element.atomicMass,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = colors.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }

                // Middle Summary Info
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = element.nameEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isRevised) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Revised",
                                tint = colors.accentGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Text(
                        text = "${element.nameHi} • ${if (lang == PeriodicLanguage.HINDI) element.category.labelHi else element.category.labelEn}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Grp ${element.group} • Per ${element.period} • ${element.block}-block • ${element.electronConfiguration}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        MiniBadge(element.broadClass.labelEn, element.broadClass.color)
                        MiniBadge(element.physicalState.labelEn.substringBefore(" "), element.physicalState.color)
                        if (element.occurrence.isSynthetic) {
                            MiniBadge("Synthetic", colors.accentRed)
                        }
                    }
                }

                // Live Rotating 3D Bohr Atom Mini Preview
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp),
                ) {
                    BohrAtom3DCanvas(
                        shells = element.shells,
                        accentColor = accent,
                        isDark = colors.isDark,
                        is3DPerspective = true,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Action Buttons: Open Full 23-Point Details | Compare | Favourite
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = if (colors.isDark) Color(0xFF040914) else Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 42.dp)
                        .testTag("pt_spotlight_open_detail"),
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lang == PeriodicLanguage.HINDI) "पूरी जानकारी देखें" else "Explore Full Details",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }

                OutlinedButton(
                    onClick = onCompare,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.accentCyan.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .testTag("pt_spotlight_compare"),
                ) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = "Compare", tint = colors.accentCyan, modifier = Modifier.size(17.dp))
                }

                Surface(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.chipBg,
                    border = BorderStroke(1.dp, if (isFavorite) colors.accentRed else colors.borderSubtle),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("pt_spotlight_fav"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle Favourite",
                            tint = if (isFavorite) colors.accentRed else colors.textSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodicTable3DGridCard(
    gridLookup: Map<Pair<Int, Int>, ChemicalElement>,
    matchingSet: Set<Int>,
    hasActiveFilter: Boolean,
    spotlightZ: Int,
    favorites: Set<Int>,
    zoom: Float,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onAdjustZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onTapElement: (Int) -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val hScroll = rememberScrollState()
    val cellWidth: Dp = (60f * zoom).dp
    val cellHeight: Dp = (68f * zoom).dp
    val gap: Dp = (4f * zoom).coerceAtLeast(2.5f).dp

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.glassCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(10.dp),
        ) {
            // Toolbar: Instruction + Zoom Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) {
                        "स्क्रॉल करें • टैप = झलक • डबल टैप = विवरण"
                    } else {
                        "Scroll 18 Groups • Tap = Preview • Tap again = Full Info"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = { onAdjustZoom(-0.15f) },
                        shape = RoundedCornerShape(8.dp),
                        color = colors.chipBg,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("pt_zoom_out"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Remove, contentDescription = "Zoom out", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                    Surface(
                        onClick = onResetZoom,
                        shape = RoundedCornerShape(8.dp),
                        color = colors.chipBg,
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 7.dp)) {
                            Text(
                                text = "${(zoom * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentCyan,
                            )
                        }
                    }
                    Surface(
                        onClick = { onAdjustZoom(0.15f) },
                        shape = RoundedCornerShape(8.dp),
                        color = colors.chipBg,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("pt_zoom_in"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "Zoom in", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // 18-Column Scrollable 3D Periodic Table
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    // Group Headers 1..18
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Spacer(modifier = Modifier.width(22.dp))
                        for (col in 1..18) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.width(cellWidth),
                            ) {
                                Text(
                                    text = "$col",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = (9.5f * zoom).coerceIn(8f, 12f).sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }

                    // Main Periodic Table Periods 1..7
                    for (row in 1..7) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.width(22.dp),
                            ) {
                                Text(
                                    text = "$row",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textSecondary,
                                )
                            }
                            for (col in 1..18) {
                                val el = gridLookup[row to col]
                                when {
                                    el != null -> {
                                        PeriodicTile3D(
                                            element = el,
                                            isDimmed = hasActiveFilter && el.atomicNumber !in matchingSet,
                                            isSelected = el.atomicNumber == spotlightZ,
                                            isFavorite = el.atomicNumber in favorites,
                                            width = cellWidth,
                                            height = cellHeight,
                                            zoom = zoom,
                                            lang = lang,
                                            colors = colors,
                                            onClick = { onTapElement(el.atomicNumber) },
                                        )
                                    }
                                    row == 6 && col == 3 -> {
                                        SeriesPlaceholderTile(
                                            rangeText = "57–71",
                                            label = "La–Lu",
                                            color = ElementCategory.LANTHANIDE.accent(colors.isDark),
                                            width = cellWidth,
                                            height = cellHeight,
                                            zoom = zoom,
                                            onClick = { onOpenDetail(57) },
                                        )
                                    }
                                    row == 7 && col == 3 -> {
                                        SeriesPlaceholderTile(
                                            rangeText = "89–103",
                                            label = "Ac–Lr",
                                            color = ElementCategory.ACTINIDE.accent(colors.isDark),
                                            width = cellWidth,
                                            height = cellHeight,
                                            zoom = zoom,
                                            onClick = { onOpenDetail(89) },
                                        )
                                    }
                                    else -> {
                                        Spacer(modifier = Modifier.width(cellWidth).height(cellHeight))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // f-Block Rows: Row 9 = Lanthanides (57..71), Row 10 = Actinides (89..103)
                    listOf(
                        Triple(9, "57–71", ElementCategory.LANTHANIDE),
                        Triple(10, "89–103", ElementCategory.ACTINIDE),
                    ).forEach { (rowIdx, tag, cat) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            Spacer(modifier = Modifier.width(22.dp))
                            Box(
                                contentAlignment = Alignment.CenterEnd,
                                modifier = Modifier
                                    .width(cellWidth * 3 + gap * 2)
                                    .height(cellHeight)
                                    .padding(end = 6.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (lang == PeriodicLanguage.HINDI) cat.labelHi else cat.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = cat.accent(colors.isDark),
                                    )
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                            for (col in 4..18) {
                                val el = gridLookup[rowIdx to col]
                                if (el != null) {
                                    PeriodicTile3D(
                                        element = el,
                                        isDimmed = hasActiveFilter && el.atomicNumber !in matchingSet,
                                        isSelected = el.atomicNumber == spotlightZ,
                                        isFavorite = el.atomicNumber in favorites,
                                        width = cellWidth,
                                        height = cellHeight,
                                        zoom = zoom,
                                        lang = lang,
                                        colors = colors,
                                        onClick = { onTapElement(el.atomicNumber) },
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(cellWidth).height(cellHeight))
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
private fun PeriodicTile3D(
    element: ChemicalElement,
    isDimmed: Boolean,
    isSelected: Boolean,
    isFavorite: Boolean,
    width: Dp,
    height: Dp,
    zoom: Float,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onClick: () -> Unit,
) {
    val accent = element.category.accent(colors.isDark)
    val bgTop = if (isSelected) accent.copy(alpha = 0.42f) else accent.copy(alpha = if (colors.isDark) 0.19f else 0.14f)
    val bgBottom = if (isSelected) accent.copy(alpha = 0.22f) else colors.surface.copy(alpha = 0.92f)

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .alpha(if (isDimmed) 0.18f else 1f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(
                width = if (isSelected) 2.2.dp else 1.2.dp,
                color = if (isSelected) Color.White else accent.copy(alpha = if (colors.isDark) 0.85f else 0.72f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 3.dp)
            .testTag("pt_tile_${element.atomicNumber}"),
    ) {
        // Atomic number (top-left)
        Text(
            text = element.atomicNumber.toString(),
            fontSize = (8.5f * zoom).coerceIn(7f, 11f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            modifier = Modifier.align(Alignment.TopStart),
        )
        // State dot or Favorite indicator (top-right)
        if (isFavorite) {
            Text(
                text = "♥",
                fontSize = (8f * zoom).coerceIn(7f, 10f).sp,
                color = colors.accentRed,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 1.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(element.physicalState.color),
            )
        }

        // Chemical Symbol (center)
        Text(
            text = element.symbol,
            fontSize = (16f * zoom).coerceIn(11.5f, 22f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.Center),
        )

        // Element Name + Mass (bottom)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Text(
                text = element.shortName(lang),
                fontSize = (7.2f * zoom).coerceIn(6f, 9.5f).sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SeriesPlaceholderTile(
    rangeText: String,
    label: String,
    color: Color,
    width: Dp,
    height: Dp,
    zoom: Float,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(2.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = rangeText,
                fontSize = (8.5f * zoom).coerceIn(7f, 11f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
            )
            Text(
                text = label,
                fontSize = (7.5f * zoom).coerceIn(6.5f, 10f).sp,
                color = color.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun ElementListRowCard(
    element: ChemicalElement,
    lang: PeriodicLanguage,
    isFavorite: Boolean,
    isRevised: Boolean,
    colors: PeriodicThemeColors,
    onOpenDetail: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val accent = element.category.accent(colors.isDark)
    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(16.dp),
        color = colors.glassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pt_list_card_${element.atomicNumber}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(11.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.4.dp, accent, RoundedCornerShape(13.dp)),
            ) {
                Text(
                    text = element.atomicNumber.toString(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 5.dp, top = 3.dp),
                )
                Text(
                    text = element.symbol,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = element.displayName(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isRevised) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Revised", tint = colors.accentGreen, modifier = Modifier.size(15.dp))
                    }
                }
                Text(
                    text = "${element.category.labelEn} • Mass ${element.atomicMass} • ${element.physicalState.labelEn}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = element.electronConfiguration,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = accent,
                    maxLines = 1,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleFavorite),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favourite",
                    tint = if (isFavorite) colors.accentRed else colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun MiniBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .border(0.8.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
        )
    }
}
