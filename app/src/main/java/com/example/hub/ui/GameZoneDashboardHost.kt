package com.example.hub.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.hub.HubGameCategory
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubSortOption
import com.example.hub.HubTab
import com.example.hub.HubUiState
import com.example.performance.HubSummarySnapshot
import com.example.performance.PerformanceSettings

@Composable
fun GameZoneDashboardHost(
    hubState: HubUiState,
    summary: HubSummarySnapshot,
    perfSettings: PerformanceSettings,
    onSelectTab: (HubTab) -> Unit,
    onSelectCategory: (HubGameCategory) -> Unit,
    onSelectSort: (HubSortOption) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onToggleFavorite: (HubGameId) -> Unit,
    onLaunchGame: (HubGameId) -> Unit,
    onClaimDailyReward: () -> Unit,
    onClaimMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onUpdateProfile: (String, Int) -> Unit,
    onDismissRewardToast: () -> Unit,
    onOpenPerformanceSettings: () -> Unit,
    onOpenFullSettings: () -> Unit = onOpenPerformanceSettings,
    onExplorePeriodicTable: () -> Unit = { onLaunchGame(HubGameId.PERIODIC_TABLE_MASTER) },
    onPlayChemistryQuiz: () -> Unit = { onLaunchGame(HubGameId.PERIODIC_TABLE_MASTER) },
    onOpenScienceClass8: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_8) },
    onOpenScienceClass8Daily: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_8) },
    onOpenScienceClass9Book: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_9) },
    onOpenScienceClass9Report: () -> Unit = { onLaunchGame(HubGameId.SCIENCE_CLASS_9) },
    customPhotoPath: String = "",
    photoVersion: Long = 0L,
) {
    BackHandler(enabled = hubState.activeTab != HubTab.HOME) {
        onSelectTab(HubTab.HOME)
    }

    val persisted = hubState.persisted
    val effectivePlayerName = remember(persisted.playerName, summary.ludoPlayerName) {
        if (persisted.playerName != "Gamer" && persisted.playerName.isNotBlank()) {
            persisted.playerName
        } else if (summary.ludoPlayerName.isNotBlank()) {
            summary.ludoPlayerName
        } else {
            "Gamer"
        }
    }
    val effectiveAvatar = if (persisted.avatarIndex != 0) persisted.avatarIndex else summary.ludoAvatarIndex

    val totalXp = remember(summary, persisted) {
        HubMetricsCalculator.computeTotalXp(summary, persisted)
    }
    val playerLevel = remember(totalXp) { HubMetricsCalculator.computePlayerLevel(totalXp) }
    val xpInLevel = remember(totalXp) { HubMetricsCalculator.computeXpInCurrentLevel(totalXp) }
    val totalCoins = remember(summary, persisted) {
        HubMetricsCalculator.computeTotalCoins(summary, persisted)
    }

    val favoriteSet = remember(persisted.favoriteGameIds) { persisted.favoriteGameIds.toSet() }
    val allGameCards = remember(summary, favoriteSet) {
        HubGameId.entries.map { id ->
            HubMetricsCalculator.buildGameCardModel(id, summary, favoriteSet)
        }
    }

    val recentOrderMap = remember(persisted.recentlyPlayedIds) {
        persisted.recentlyPlayedIds.withIndex().associate { (idx, name) -> name to idx }
    }

    val filteredGames = remember(allGameCards, hubState.selectedCategory, hubState.selectedSort, hubState.searchQuery, recentOrderMap) {
        val query = hubState.searchQuery.trim().lowercase()
        val byCategory = if (hubState.selectedCategory == HubGameCategory.ALL) {
            allGameCards
        } else {
            allGameCards.filter { hubState.selectedCategory in it.id.categories }
        }
        val byQuery = if (query.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { card ->
                card.id.title.lowercase().contains(query) ||
                    card.id.shortDescription.lowercase().contains(query) ||
                    card.id.categories.any { it.label.lowercase().contains(query) }
            }
        }
        when (hubState.selectedSort) {
            HubSortOption.POPULAR -> byQuery.sortedBy { it.id.popularityRank }
            HubSortOption.NEWEST -> byQuery.sortedBy { it.id.newestRank }
            HubSortOption.RECENTLY_PLAYED -> byQuery.sortedWith(
                compareBy<com.example.hub.HubGameCardModel> { recentOrderMap[it.id.name] ?: Int.MAX_VALUE }
                    .thenBy { it.id.popularityRank },
            )
        }
    }

    val recentGames = remember(allGameCards, persisted.recentlyPlayedIds) {
        persisted.recentlyPlayedIds.mapNotNull { idName ->
            allGameCards.firstOrNull { it.id.name == idName }
        }
    }

    val favoriteGames = remember(allGameCards, favoriteSet) {
        allGameCards.filter { it.id.name in favoriteSet }
    }

    val dailyMissions = remember(hubState) { HubMetricsCalculator.buildDailyMissions(hubState) }
    val achievements = remember(summary, persisted) { HubMetricsCalculator.buildAchievements(summary, persisted) }
    val dailyRewardAvailable = hubState.isDailyRewardAvailable()
    val claimableMissionsCount = dailyMissions.count { it.isClaimable }
    val claimableAchievementsCount = achievements.count { it.isClaimable }
    val totalUnclaimedRewards = (if (dailyRewardAvailable) 1 else 0) + claimableMissionsCount + claimableAchievementsCount

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A1026),
                        HubPalette.DeepBlack,
                        Color(0xFF090D1D),
                    ),
                ),
            ),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0C1430), Color(0xCC070912)),
                            ),
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    HubTopHeader(
                        avatarIndex = effectiveAvatar,
                        customPhotoPath = customPhotoPath,
                        photoVersion = photoVersion,
                        playerLevel = playerLevel,
                        xpInLevel = xpInLevel,
                        totalCoins = totalCoins,
                        onOpenProfile = { onSelectTab(HubTab.PROFILE) },
                        onOpenSettings = onOpenFullSettings,
                        onOpenRewards = { onSelectTab(HubTab.REWARDS) },
                        modifier = Modifier.widthIn(max = 580.dp),
                    )
                }
            },
            bottomBar = {
                HubBottomNavBar(
                    activeTab = hubState.activeTab,
                    unclaimedRewardCount = totalUnclaimedRewards,
                    onSelectTab = onSelectTab,
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!hubState.isLoaded) {
                    HubLoadingSkeleton()
                } else {
                    AnimatedContent(
                        targetState = hubState.activeTab,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "hubTabTransition",
                        modifier = Modifier.fillMaxSize(),
                    ) { tab ->
                        when (tab) {
                            HubTab.HOME -> HubHomeTab(
                                uiState = hubState,
                                playerName = effectivePlayerName,
                                playerLevel = playerLevel,
                                xpInLevel = xpInLevel,
                                filteredGames = filteredGames,
                                recentGames = recentGames,
                                favoriteGames = favoriteGames,
                                dailyRewardAvailable = dailyRewardAvailable,
                                claimableMissionsCount = claimableMissionsCount,
                                claimableAchievementsCount = claimableAchievementsCount,
                                onSelectCategory = onSelectCategory,
                                onSelectSort = onSelectSort,
                                onUpdateSearch = onUpdateSearch,
                                onLaunchGame = onLaunchGame,
                                onToggleFavorite = onToggleFavorite,
                                onClaimDailyReward = onClaimDailyReward,
                                onOpenTab = onSelectTab,
                                onExplorePeriodicTable = onExplorePeriodicTable,
                                onPlayChemistryQuiz = onPlayChemistryQuiz,
                                onOpenScienceClass8 = onOpenScienceClass8,
                                onOpenScienceClass8Daily = onOpenScienceClass8Daily,
                                onOpenScienceClass9Book = onOpenScienceClass9Book,
                                onOpenScienceClass9Report = onOpenScienceClass9Report,
                            )

                            HubTab.EXPLORE -> HubExploreTab(
                                uiState = hubState,
                                filteredGames = filteredGames,
                                recentGames = recentGames,
                                favoriteGames = favoriteGames,
                                onSelectCategory = onSelectCategory,
                                onSelectSort = onSelectSort,
                                onUpdateSearch = onUpdateSearch,
                                onLaunchGame = onLaunchGame,
                                onToggleFavorite = onToggleFavorite,
                            )

                            HubTab.REWARDS -> HubRewardsTab(
                                uiState = hubState,
                                dailyMissions = dailyMissions,
                                achievements = achievements,
                                onClaimDailyReward = onClaimDailyReward,
                                onClaimMission = onClaimMission,
                                onClaimAchievement = onClaimAchievement,
                                onLaunchGame = onLaunchGame,
                            )

                            HubTab.LEADERBOARD -> HubLeaderboardTab(
                                playerName = effectivePlayerName,
                                avatarIndex = effectiveAvatar,
                                customPhotoPath = customPhotoPath,
                                photoVersion = photoVersion,
                                playerLevel = playerLevel,
                                totalXp = totalXp,
                                totalCoins = totalCoins,
                                summary = summary,
                                allGameCards = allGameCards,
                                onLaunchGame = onLaunchGame,
                            )

                            HubTab.PROFILE -> HubProfileTab(
                                uiState = hubState,
                                playerName = effectivePlayerName,
                                avatarIndex = effectiveAvatar,
                                customPhotoPath = customPhotoPath,
                                photoVersion = photoVersion,
                                playerLevel = playerLevel,
                                xpInLevel = xpInLevel,
                                totalCoins = totalCoins,
                                perfSettings = perfSettings,
                                favoriteGames = favoriteGames,
                                onUpdateProfile = onUpdateProfile,
                                onOpenSettings = onOpenPerformanceSettings,
                                onOpenFullSettings = onOpenFullSettings,
                                onLaunchGame = onLaunchGame,
                            )
                        }
                    }
                }
            }
        }

        // Coin & Achievement Celebration Overlay
        RewardCelebrationOverlay(
            toast = hubState.rewardToast,
            onDismiss = onDismissRewardToast,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 6.dp),
        )
    }
}
