package com.example.hub.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hub.HubGameCardModel
import com.example.hub.HubGameCategory
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubSortOption
import com.example.hub.HubTab
import com.example.hub.HubUiState
import com.example.performance.LocalPerformanceSettings
import kotlinx.coroutines.delay

@Composable
fun HubHomeTab(
    uiState: HubUiState,
    playerName: String,
    playerLevel: Int,
    xpInLevel: Int,
    filteredGames: List<HubGameCardModel>,
    recentGames: List<HubGameCardModel>,
    favoriteGames: List<HubGameCardModel>,
    dailyRewardAvailable: Boolean,
    claimableMissionsCount: Int,
    claimableAchievementsCount: Int,
    onSelectCategory: (HubGameCategory) -> Unit,
    onSelectSort: (HubSortOption) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onLaunchGame: (HubGameId) -> Unit,
    onToggleFavorite: (HubGameId) -> Unit,
    onClaimDailyReward: () -> Unit,
    onOpenTab: (HubTab) -> Unit,
    onExplorePeriodicTable: () -> Unit = { onLaunchGame(HubGameId.PERIODIC_TABLE_MASTER) },
    onPlayChemistryQuiz: () -> Unit = { onLaunchGame(HubGameId.PERIODIC_TABLE_MASTER) },
    onOpenScienceClass8: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_8) },
    onOpenScienceClass8Daily: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_8) },
    onOpenScienceClass9Book: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_9) },
    onOpenScienceClass9Report: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_9) },
) {
    val perf = LocalPerformanceSettings.current
    val featuredList = HubGameId.featuredRotation
    var featuredIdx by remember { mutableIntStateOf(0) }

    // Auto-rotating featured carousel (pauses when animations reduced for low-end battery savings)
    LaunchedEffect(perf.enableAmbientBackgroundAnim, featuredList.size) {
        if (!perf.enableAmbientBackgroundAnim) return@LaunchedEffect
        while (true) {
            delay(4500L)
            featuredIdx = (featuredIdx + 1) % featuredList.size
        }
    }

    val gamePairs = remember(filteredGames) { filteredGames.chunked(2) }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Welcome Back 3-Part Glass Strip
        item(key = "home_welcome") {
            WelcomeBackGlassBar(
                playerName = playerName,
                dayStreak = uiState.persisted.dayStreak,
                totalGamesPlayed = uiState.persisted.totalGamesLaunched,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 2. Auto-Rotating Featured Game Carousel
        item(key = "home_featured") {
            FeaturedGameCarouselBanner(
                games = featuredList,
                currentIndex = featuredIdx,
                onSelectIndex = { featuredIdx = it },
                onPlay = { onLaunchGame(featuredList[featuredIdx]) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 2AA. Dedicated SCIENCE – CLASS 9 NCERT Complete Digital Textbook Home Section
        item(key = "home_science_class_9") {
            ScienceClass9HomeCard(
                onOpenBook = onOpenScienceClass9Book,
                onOpenReport = onOpenScienceClass9Report,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 2A. Dedicated SCIENCE MASTER – CLASS 8 Home Section (सरल हिंदी NCERT विज्ञान)
        item(key = "home_science_class_8") {
            ScienceClass8HomeCard(
                onOpenScienceClass8 = onOpenScienceClass8,
                onOpenDailyChallenge = onOpenScienceClass8Daily,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 2B. Dedicated PERIODIC TABLE MASTER Home Section (Learn All 118 Elements)
        item(key = "home_periodic_table_master") {
            PeriodicTableMasterHomeCard(
                onExplorePeriodicTable = onExplorePeriodicTable,
                onPlayChemistryQuiz = onPlayChemistryQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 3. Horizontal Scrollable Game Categories (Icon + Label Tiles)
        item(key = "home_categories") {
            CategoryTileRow(
                selected = uiState.selectedCategory,
                onSelect = onSelectCategory,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 4. Compact Search + Sort Row
        item(key = "home_search_sort") {
            CompactSearchAndSortBar(
                query = uiState.searchQuery,
                selectedSort = uiState.selectedSort,
                onQueryChange = onUpdateSearch,
                onSelectSort = onSelectSort,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 5. Compact 2-Column Game Cards Grid
        if (gamePairs.isEmpty()) {
            item(key = "home_empty_search") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HubPalette.GlassCard,
                    border = BorderStroke(1.dp, HubPalette.BorderBlue.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Text("No matching games found", style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary)
                        Text(
                            "Try clearing your search or switching back to All Games.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HubPalette.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(gamePairs.size, key = { "home_game_row_$it" }) { rowIdx ->
                val pair = gamePairs[rowIdx]
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    CompactGameGridCard(
                        model = pair[0],
                        onPlay = { onLaunchGame(pair[0].id) },
                        onToggleFavorite = { onToggleFavorite(pair[0].id) },
                        modifier = Modifier.weight(1f),
                    )
                    if (pair.size > 1) {
                        CompactGameGridCard(
                            model = pair[1],
                            onPlay = { onLaunchGame(pair[1].id) },
                            onToggleFavorite = { onToggleFavorite(pair[1].id) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 6. Favorite Games Shelf (when user has starred games)
        if (favoriteGames.isNotEmpty()) {
            item(key = "home_favorites") {
                FavoriteQuickRow(
                    favorites = favoriteGames,
                    onLaunchGame = onLaunchGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                )
            }
        }

        // 7. Daily Gaming Features Strip (exact match to reference!)
        item(key = "home_daily_features") {
            DailyGamingFeaturesStrip(
                dailyRewardAvailable = dailyRewardAvailable,
                claimableMissionsCount = claimableMissionsCount,
                claimableAchievementsCount = claimableAchievementsCount,
                onOpenDailyChallenge = { onLaunchGame(HubGameId.SCIENCE_MASTER) },
                onClickDailyReward = {
                    if (dailyRewardAvailable) onClaimDailyReward() else onOpenTab(HubTab.REWARDS)
                },
                onOpenMissions = { onOpenTab(HubTab.REWARDS) },
                onOpenAchievements = { onOpenTab(HubTab.REWARDS) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        // 8. Bottom 2-Panel Strip: Recently Played | Your Progress (exact match to reference!)
        item(key = "home_recent_and_progress") {
            RecentAndProgressRow(
                recentGames = recentGames,
                playerLevel = playerLevel,
                xpInLevel = xpInLevel,
                onLaunchGame = onLaunchGame,
                onSeeAllRecent = {
                    onSelectSort(HubSortOption.RECENTLY_PLAYED)
                    onOpenTab(HubTab.EXPLORE)
                },
                onOpenProgress = { onOpenTab(HubTab.PROFILE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }
    }
}

@Composable
private fun ScienceClass9HomeCard(
    onOpenBook: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = HubPalette.MidnightSurface,
        border = BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFF59E0B), Color(0xFF10B981))),
        ),
        shadowElevation = 8.dp,
        modifier = modifier.testTag("hub_science_class_9_section"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1D3D), Color(0xFF161D46), Color(0xFF0B2B36)),
                    ),
                )
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1.2f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF00C853))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "NEW • NCERT कक्षा 9",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "100% सत्यापित",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF10B981),
                        )
                    }
                    Text(
                        text = "Science – Class 9",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                        ),
                        color = HubPalette.Gold,
                    )
                    Text(
                        text = "NCERT कक्षा 9 संपूर्ण डिजिटल विज्ञान पुस्तक • सरल हिंदी",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = HubPalette.TextPrimary,
                        maxLines = 2,
                    )
                    Text(
                        text = "12 वर्तमान + 3 संग्रहीत अध्याय • 20 अनुभाग • चित्र, हल व रिपोर्ट",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = HubPalette.TextSecondary,
                        maxLines = 2,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenBook),
                ) {
                    GameThumbnailArt(gameId = HubGameId.SCIENCE_CLASS_9, modifier = Modifier.fillMaxSize())
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8))))
                        .clickable(onClick = onOpenBook)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_open_science_class_9_book_btn"),
                ) {
                    Text(
                        text = "डिजिटल पुस्तक खोलें",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color(0xFF031424),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(HubPalette.PlayGreenDeep, HubPalette.PlayGreen)))
                        .clickable(onClick = onOpenReport)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_science_class_9_report_btn"),
                ) {
                    Text(
                        text = "पूर्णता रिपोर्ट व टेस्ट",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScienceClass8HomeCard(
    onOpenScienceClass8: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = HubPalette.MidnightSurface,
        border = BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFFB923C), Color(0xFF4ADE80))),
        ),
        shadowElevation = 8.dp,
        modifier = modifier.testTag("hub_science_class_8_section"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1B38), Color(0xFF151942), Color(0xFF0D2832)),
                    ),
                )
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1.2f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF00C853))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "NEW • NCERT कक्षा 8",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "सरल हिंदी",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF38BDF8),
                        )
                    }
                    Text(
                        text = "Science – Class 8",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                        ),
                        color = HubPalette.Gold,
                    )
                    Text(
                        text = "SCIENCE MASTER – CLASS 8 • सरल हिंदी में NCERT विज्ञान",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = HubPalette.TextPrimary,
                        maxLines = 2,
                    )
                    Text(
                        text = "1,440 प्रश्न • 24 अध्याय • 3 विषय (भौतिक, रसायन, जीव)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = HubPalette.TextSecondary,
                        maxLines = 2,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenScienceClass8),
                ) {
                    GameThumbnailArt(gameId = HubGameId.SCIENCE_CLASS_8, modifier = Modifier.fillMaxSize())
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8))))
                        .clickable(onClick = onOpenScienceClass8)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_open_science_class_8_btn"),
                ) {
                    Text(
                        text = "अध्याय व क्विज़ खोलें",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color(0xFF031424),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(HubPalette.PlayGreenDeep, HubPalette.PlayGreen)))
                        .clickable(onClick = onOpenDailyChallenge)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_science_class_8_daily_btn"),
                ) {
                    Text(
                        text = "दैनिक विज्ञान चुनौती",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodicTableMasterHomeCard(
    onExplorePeriodicTable: () -> Unit,
    onPlayChemistryQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = HubPalette.MidnightSurface,
        border = BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(listOf(HubPalette.BorderCyan, HubPalette.BorderPurple, Color(0xFF39FF14))),
        ),
        shadowElevation = 8.dp,
        modifier = modifier.testTag("hub_periodic_table_master_section"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A193B), Color(0xFF131340), Color(0xFF0B223C)),
                    ),
                )
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1.2f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF00C853))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "NEW • 118 ELEMENTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "EN + हिंदी",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = HubPalette.BorderCyan,
                        )
                    }
                    Text(
                        text = "PERIODIC TABLE MASTER",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = HubPalette.Gold,
                    )
                    Text(
                        text = "Learn All 118 Elements",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = HubPalette.TextPrimary,
                    )
                    Text(
                        text = "3D Bohr Atom • Hindi Meanings • SSC Facts • Compare • 15s Quiz",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = HubPalette.TextSecondary,
                        maxLines = 2,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.2.dp, HubPalette.BorderCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onExplorePeriodicTable),
                ) {
                    GameThumbnailArt(gameId = HubGameId.PERIODIC_TABLE_MASTER, modifier = Modifier.fillMaxSize())
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF00A8E8), Color(0xFF28D7FF))))
                        .clickable(onClick = onExplorePeriodicTable)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_explore_periodic_table_btn"),
                ) {
                    Text(
                        text = "Explore Periodic Table",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color(0xFF031424),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(HubPalette.PlayGreenDeep, HubPalette.PlayGreen)))
                        .clickable(onClick = onPlayChemistryQuiz)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("hub_play_chemistry_quiz_btn"),
                ) {
                    Text(
                        text = "Play Chemistry Quiz",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeBackGlassBar(
    playerName: String,
    dayStreak: Int,
    totalGamesPlayed: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = HubPalette.GlassCard,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(HubPalette.BorderCyan.copy(alpha = 0.6f), HubPalette.BorderBlue.copy(alpha = 0.5f), HubPalette.BorderPurple.copy(alpha = 0.5f))),
        ),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            // Left: Wave + Welcome Back + Name + Motto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1.45f),
            ) {
                Text(text = "👋", fontSize = 26.sp)
                Column {
                    Text(
                        text = "Welcome Back!",
                        style = MaterialTheme.typography.labelSmall,
                        color = HubPalette.TextPrimary.copy(alpha = 0.9f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = playerName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = HubPalette.Gold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "👑", fontSize = 12.sp)
                    }
                    Text(
                        text = "Play More... Win More...",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontStyle = FontStyle.Italic,
                        ),
                        color = HubPalette.TextSecondary,
                        maxLines = 1,
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(HubPalette.BorderBlue.copy(alpha = 0.35f)),
            )

            // Middle: Day Streak
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.75f)
                    .padding(horizontal = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Whatshot,
                        contentDescription = null,
                        tint = Color(0xFFFF7A29),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "$dayStreak",
                        style = MaterialTheme.typography.titleSmall,
                        color = HubPalette.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "Day Streak",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = HubPalette.TextSecondary,
                    maxLines = 1,
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(HubPalette.BorderBlue.copy(alpha = 0.35f)),
            )

            // Right: Total Games Played
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.8f)
                    .padding(horizontal = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.SportsEsports,
                    contentDescription = null,
                    tint = HubPalette.BorderCyan,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "$totalGamesPlayed",
                    style = MaterialTheme.typography.titleSmall,
                    color = HubPalette.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Total Games",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = HubPalette.TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FeaturedGameCarouselBanner(
    games: List<HubGameId>,
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeGame = games.getOrElse(currentIndex) { games.first() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier,
    ) {
        Surface(
            onClick = onPlay,
            shape = RoundedCornerShape(22.dp),
            color = HubPalette.MidnightSurface,
            border = BorderStroke(
                1.6.dp,
                Brush.linearGradient(listOf(HubPalette.BorderCyan, HubPalette.BorderPurple, activeGame.accentColor)),
            ),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .testTag("hub_featured_banner"),
        ) {
            AnimatedContent(
                targetState = activeGame,
                transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(240)) },
                label = "featuredCarousel",
            ) { game ->
                Box(modifier = Modifier.fillMaxSize()) {
                    // Rich cosmic backdrop + right-side game artwork
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF102460),
                                        Color(0xFF1E134F),
                                        Color(0xFF2D0D4A),
                                    ),
                                ),
                            ),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    ) {
                        // Left copy + golden PLAY NOW CTA
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = game.title.uppercase(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 23.sp,
                                    ),
                                    color = HubPalette.Gold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = game.featuredSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = HubPalette.TextPrimary.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            Brush.horizontalGradient(listOf(HubPalette.Gold, HubPalette.GoldDeep)),
                                        )
                                        .border(1.dp, Color(0xFFFFF2B2), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                        .testTag("hub_featured_play_button"),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFF1A0E00),
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "PLAY NOW",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFF1A0E00),
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(HubPalette.DeepBlack.copy(alpha = 0.65f))
                                        .border(0.8.dp, HubPalette.BorderCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 7.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = game.levelRangeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = HubPalette.BorderCyan,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Right Framed Artwork Preview
                        Box(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, HubPalette.Gold.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                        ) {
                            GameThumbnailArt(gameId = game, modifier = Modifier.fillMaxSize())
                        }
                    }

                    // Top-left Popular / New Ribbon
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(topStart = 20.dp, bottomEnd = 14.dp))
                            .background(
                                Brush.horizontalGradient(listOf(HubPalette.CrimsonBadge, Color(0xFFFF6D00))),
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "🔥 ${game.promoBadge}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Carousel Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            games.indices.forEach { idx ->
                val isSelected = idx == currentIndex
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (isSelected) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) HubPalette.Gold else HubPalette.TextSecondary.copy(alpha = 0.4f))
                        .clickable { onSelectIndex(idx) },
                )
            }
        }
    }
}

@Composable
fun CategoryTileRow(
    selected: HubGameCategory,
    onSelect: (HubGameCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        items(HubGameCategory.entries, key = { it.name }) { category ->
            val isSelected = category == selected
            val icon: ImageVector = when (category) {
                HubGameCategory.ALL -> Icons.Filled.GridView
                HubGameCategory.BRAIN -> Icons.Filled.Psychology
                HubGameCategory.PUZZLE -> Icons.Filled.Extension
                HubGameCategory.MATH -> Icons.Filled.Calculate
                HubGameCategory.ARCADE -> Icons.Filled.SportsEsports
                HubGameCategory.STRATEGY -> Icons.Filled.EmojiEvents
                HubGameCategory.MEMORY -> Icons.Filled.Timeline
            }
            val iconTint = when (category) {
                HubGameCategory.ALL -> Color.White
                HubGameCategory.BRAIN -> HubPalette.Gold
                HubGameCategory.PUZZLE -> HubPalette.BorderCyan
                HubGameCategory.MATH -> Color(0xFF40C4FF)
                HubGameCategory.ARCADE -> Color(0xFF90CAF9)
                HubGameCategory.STRATEGY -> HubPalette.Gold
                HubGameCategory.MEMORY -> Color(0xFF3DFF9C)
            }

            Surface(
                onClick = { onSelect(category) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) Color(0xFF5D1FBF) else HubPalette.GlassCard,
                border = BorderStroke(
                    width = if (isSelected) 1.6.dp else 1.dp,
                    color = if (isSelected) Color(0xFFE080FF) else HubPalette.BorderBlue.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .width(74.dp)
                    .defaultMinSize(minHeight = 68.dp)
                    .testTag("hub_cat_${category.name.lowercase()}"),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.label,
                        tint = if (isSelected) Color.White else iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = category.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) Color.White else HubPalette.TextPrimary.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
fun CompactSearchAndSortBar(
    query: String,
    selectedSort: HubSortOption,
    onQueryChange: (String) -> Unit,
    onSelectSort: (HubSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(HubPalette.GlassCard)
                .border(1.dp, HubPalette.BorderBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search games",
                tint = HubPalette.BorderCyan,
                modifier = Modifier.size(18.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search games (2048, Science, Brick, Math...)",
                        style = MaterialTheme.typography.bodySmall,
                        color = HubPalette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = HubPalette.TextPrimary),
                    cursorBrush = SolidColor(HubPalette.BorderCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_search_input"),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search",
                    tint = HubPalette.TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") },
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Sort:",
                style = MaterialTheme.typography.labelSmall,
                color = HubPalette.TextSecondary,
            )
            HubSortOption.entries.forEach { option ->
                val isSelected = option == selectedSort
                Surface(
                    onClick = { onSelectSort(option) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) HubPalette.BorderCyan.copy(alpha = 0.2f) else HubPalette.GlassCard,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) HubPalette.BorderCyan else HubPalette.BorderBlue.copy(alpha = 0.3f),
                    ),
                    modifier = Modifier.testTag("hub_sort_${option.name.lowercase()}"),
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) HubPalette.BorderCyan else HubPalette.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteQuickRow(
    favorites: List<HubGameCardModel>,
    onLaunchGame: (HubGameId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = HubPalette.GlassCard,
        border = BorderStroke(1.dp, HubPalette.CrimsonBadge.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Text(
                text = "❤️ Favorite Games",
                style = MaterialTheme.typography.titleSmall,
                color = HubPalette.TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(favorites, key = { "fav_${it.id.name}" }) { model ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clickable { onLaunchGame(model.id) },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.2.dp, model.id.accentColor, RoundedCornerShape(14.dp)),
                        ) {
                            GameThumbnailArt(gameId = model.id, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = model.id.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = HubPalette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGamingFeaturesStrip(
    dailyRewardAvailable: Boolean,
    claimableMissionsCount: Int,
    claimableAchievementsCount: Int,
    onOpenDailyChallenge: () -> Unit,
    onClickDailyReward: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenAchievements: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = HubPalette.GlassCard,
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(listOf(HubPalette.BorderPurple.copy(alpha = 0.7f), HubPalette.BorderCyan.copy(alpha = 0.6f))),
        ),
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "🎁 Daily Gaming Features",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = HubPalette.TextPrimary,
                )
                Text(
                    text = "Claim Your Rewards! >>",
                    style = MaterialTheme.typography.labelSmall,
                    color = HubPalette.Gold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onOpenMissions),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DailyActionPill(
                    label = "Daily\nChallenge",
                    icon = Icons.Filled.EmojiEvents,
                    bgColors = listOf(Color(0xFF7B3E00), Color(0xFFB35D00)),
                    borderColor = HubPalette.Gold,
                    badgeCount = 0,
                    testTag = "hub_daily_challenge_pill",
                    onClick = onOpenDailyChallenge,
                    modifier = Modifier.weight(1f),
                )
                DailyActionPill(
                    label = if (dailyRewardAvailable) "Daily\nReward" else "Claimed\nToday",
                    icon = Icons.Filled.CardGiftcard,
                    bgColors = listOf(Color(0xFF0A4DA2), Color(0xFF1A78E8)),
                    borderColor = HubPalette.BorderCyan,
                    badgeCount = if (dailyRewardAvailable) 1 else 0,
                    testTag = "hub_daily_reward_pill",
                    onClick = onClickDailyReward,
                    modifier = Modifier.weight(1f),
                )
                DailyActionPill(
                    label = "Daily\nMission",
                    icon = Icons.Filled.Assignment,
                    bgColors = listOf(Color(0xFF0A6B2A), Color(0xFF15A342)),
                    borderColor = HubPalette.PlayGreen,
                    badgeCount = claimableMissionsCount,
                    testTag = "hub_daily_mission_pill",
                    onClick = onOpenMissions,
                    modifier = Modifier.weight(1f),
                )
                DailyActionPill(
                    label = "Achieve-\nments",
                    icon = Icons.Filled.MilitaryTech,
                    bgColors = listOf(Color(0xFF56189A), Color(0xFF8A2BE2)),
                    borderColor = HubPalette.BorderPurple,
                    badgeCount = claimableAchievementsCount,
                    testTag = "hub_achievements_pill",
                    onClick = onOpenAchievements,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DailyActionPill(
    label: String,
    icon: ImageVector,
    bgColors: List<Color>,
    borderColor: Color,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(bgColors))
                .border(1.dp, borderColor.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 5.dp, vertical = 6.dp)
                .testTag(testTag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                maxLines = 2,
            )
        }
        if (badgeCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(HubPalette.CrimsonBadge)
                    .border(1.dp, Color.White, CircleShape),
            ) {
                Text(
                    text = badgeCount.coerceAtMost(9).toString(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun RecentAndProgressRow(
    recentGames: List<HubGameCardModel>,
    playerLevel: Int,
    xpInLevel: Int,
    onLaunchGame: (HubGameId) -> Unit,
    onSeeAllRecent: () -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier,
    ) {
        // Left Panel: Recently Played
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HubPalette.GlassCard,
            border = BorderStroke(1.dp, HubPalette.BorderCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .weight(1.08f)
                .defaultMinSize(minHeight = 104.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "🕒 Recently Played",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = HubPalette.TextPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "See All >>",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = HubPalette.Gold,
                        modifier = Modifier.clickable(onClick = onSeeAllRecent),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (recentGames.isEmpty()) {
                    Text(
                        text = "Tap any game above to start your play history!",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                        color = HubPalette.TextSecondary,
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        recentGames.take(3).forEach { game ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, game.id.accentColor.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                                    .clickable { onLaunchGame(game.id) },
                            ) {
                                GameThumbnailArt(gameId = game.id, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        }

        // Right Panel: Your Progress
        Surface(
            onClick = onOpenProgress,
            shape = RoundedCornerShape(16.dp),
            color = HubPalette.GlassCard,
            border = BorderStroke(1.dp, HubPalette.BorderBlue.copy(alpha = 0.55f)),
            modifier = Modifier
                .weight(0.92f)
                .defaultMinSize(minHeight = 104.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(10.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "📊 Your Progress",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = HubPalette.TextPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "Level $playerLevel",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = HubPalette.TextPrimary,
                    )
                    Text(
                        text = "$xpInLevel / ${HubMetricsCalculator.XP_PER_LEVEL} XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = HubPalette.TextSecondary,
                    )
                    val fraction = (xpInLevel.toFloat() / HubMetricsCalculator.XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(HubPalette.TrackDark),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction.coerceAtLeast(if (xpInLevel > 0) 0.08f else 0f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(Brush.horizontalGradient(listOf(HubPalette.GoldDeep, HubPalette.Gold))),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "🏆", fontSize = 30.sp)
            }
        }
    }
}
