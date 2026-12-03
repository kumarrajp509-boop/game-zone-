package com.example.hub

import androidx.compose.ui.graphics.Color
import com.example.performance.HubSummarySnapshot
import com.example.ui.GameZoneDestination

enum class HubTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    REWARDS("Rewards"),
    LEADERBOARD("Leaderboard"),
    PROFILE("Profile"),
}

enum class HubGameCategory(val label: String, val shortLabel: String) {
    ALL("All Games", "All\nGames"),
    BRAIN("Brain Games", "Brain\nGames"),
    PUZZLE("Puzzle Games", "Puzzle\nGames"),
    MATH("Mathematics", "Mathematics"),
    ARCADE("Arcade", "Arcade"),
    STRATEGY("Strategy", "Strategy"),
    MEMORY("Memory Games", "Memory\nGames"),
}

enum class HubSortOption(val label: String) {
    POPULAR("Popular"),
    RECENTLY_PLAYED("Recently Played"),
    NEWEST("Newest"),
}

enum class HubGameId(
    val destination: GameZoneDestination,
    val title: String,
    val shortDescription: String,
    val featuredSubtitle: String,
    val promoBadge: String,
    val badgeColor: Color,
    val accentColor: Color,
    val levelRangeLabel: String,
    val categories: Set<HubGameCategory>,
    val popularityRank: Int,
    val newestRank: Int,
) {
    SCIENCE_CLASS_9(
        destination = GameZoneDestination.SCIENCE_CLASS_9,
        title = "Science – Class 9",
        shortDescription = "NCERT कक्षा 9 संपूर्ण डिजिटल पुस्तक",
        featuredSubtitle = "भौतिकी, रसायन, जीव विज्ञान • 12+3 अध्याय • चित्र, हल व रिपोर्ट!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF38BDF8),
        levelRangeLabel = "15 Chapters",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 0,
        newestRank = 0,
    ),
    SCIENCE_CLASS_8(
        destination = GameZoneDestination.SCIENCE_CLASS_8,
        title = "Science – Class 8",
        shortDescription = "कक्षा 8 विज्ञान • 1,440 प्रश्न",
        featuredSubtitle = "भौतिक, रसायन व जीव विज्ञान • 24 NCERT अध्याय • 20s क्विज़!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF38BDF8),
        levelRangeLabel = "24 Chapters",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 0,
        newestRank = 0,
    ),
    PERIODIC_TABLE_MASTER(
        destination = GameZoneDestination.PERIODIC_TABLE_MASTER,
        title = "PERIODIC TABLE MASTER",
        shortDescription = "Learn All 118 Elements",
        featuredSubtitle = "Interactive 3D Periodic Table in Hindi & English with Bohr Atom & 15s Chemistry Quiz!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF28D7FF),
        levelRangeLabel = "118 Elements",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 0,
        newestRank = 0,
    ),
    PUZZLE_2048(
        destination = GameZoneDestination.PUZZLE_2048,
        title = "2048 Puzzle Master",
        shortDescription = "Merge tiles & reach 2048!",
        featuredSubtitle = "Join the number puzzle and reach 2048!",
        promoBadge = "POPULAR",
        badgeColor = Color(0xFFFF3D57),
        accentColor = Color(0xFFFFC107),
        levelRangeLabel = "Lv. 1-100",
        categories = setOf(HubGameCategory.PUZZLE, HubGameCategory.BRAIN, HubGameCategory.STRATEGY),
        popularityRank = 1,
        newestRank = 2,
    ),
    VOCABULARY_MASTER(
        destination = GameZoneDestination.VOCABULARY_MASTER,
        title = "Vocabulary Master",
        shortDescription = "500 SSC Words • Hindi & Quiz",
        featuredSubtitle = "500 verified SSC CGL/CHSL words with Hindi meanings, audio & 15s quizzes!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF28D7FF),
        levelRangeLabel = "20 Levels",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 1,
        newestRank = 0,
    ),
    CUBE_MASTER(
        destination = GameZoneDestination.CUBE_MASTER,
        title = "CUBE MASTER",
        shortDescription = "Learn Cubes 1 to 100",
        featuredSubtitle = "1³–100³ Learning, Practice, Timed Quizzes & 5-Level Exams!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFFB366FF),
        levelRangeLabel = "1³–100³",
        categories = setOf(HubGameCategory.MATH, HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 2,
        newestRank = 1,
    ),
    SQUARE_MASTER(
        destination = GameZoneDestination.SQUARE_MASTER,
        title = "SQUARE MASTER",
        shortDescription = "Learn Squares 1 to 100",
        featuredSubtitle = "Master 1² to 100² with Learn, Practice & Timed Tests!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF00E5FF),
        levelRangeLabel = "1²–100²",
        categories = setOf(HubGameCategory.MATH, HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 3,
        newestRank = 1,
    ),
    SCIENCE_MASTER(
        destination = GameZoneDestination.SCIENCE_MASTER,
        title = "Science Master Quiz",
        shortDescription = "4,500 Hindi science questions!",
        featuredSubtitle = "150 levels of Physics, Chemistry & Biology in Hindi!",
        promoBadge = "NEW",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF00E5FF),
        levelRangeLabel = "Lv. 1-150",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY),
        popularityRank = 3,
        newestRank = 1,
    ),
    BRICK_BLAST(
        destination = GameZoneDestination.BRICK_BLAST,
        title = "Brick Blast",
        shortDescription = "Break bricks & score high!",
        featuredSubtitle = "Aim, shoot & smash through 500 neon stages!",
        promoBadge = "TOP GAME",
        badgeColor = Color(0xFFE91E63),
        accentColor = Color(0xFFE040FB),
        levelRangeLabel = "Lv. 1-500",
        categories = setOf(HubGameCategory.ARCADE, HubGameCategory.STRATEGY),
        popularityRank = 4,
        newestRank = 3,
    ),
    ARROW_PUZZLE(
        destination = GameZoneDestination.ARROW_PUZZLE,
        title = "Arrow Puzzle",
        shortDescription = "Tap arrows in order!",
        featuredSubtitle = "500 tap-away puzzles & 30 animal silhouettes!",
        promoBadge = "HOT",
        badgeColor = Color(0xFF00C853),
        accentColor = Color(0xFF4F46E5),
        levelRangeLabel = "Lv. 1-500",
        categories = setOf(HubGameCategory.PUZZLE, HubGameCategory.BRAIN),
        popularityRank = 5,
        newestRank = 4,
    ),
    MIND_NINJA(
        destination = GameZoneDestination.MIND_NINJA,
        title = "Mind Ninja",
        shortDescription = "Test your brain power!",
        featuredSubtitle = "115 playable Memory, IQ & Logic mini-games!",
        promoBadge = "NEW",
        badgeColor = Color(0xFFAA00FF),
        accentColor = Color(0xFFFF3B5C),
        levelRangeLabel = "115 Games",
        categories = setOf(HubGameCategory.BRAIN, HubGameCategory.MEMORY, HubGameCategory.PUZZLE),
        popularityRank = 6,
        newestRank = 5,
    ),
    MATH_MASTER(
        destination = GameZoneDestination.MATH_MASTER,
        title = "Math Master",
        shortDescription = "1,000 math challenge Qs!",
        featuredSubtitle = "Master 25 math categories across 3 difficulty tiers!",
        promoBadge = "1000 Qs",
        badgeColor = Color(0xFF00B0FF),
        accentColor = Color(0xFF00E5FF),
        levelRangeLabel = "25 Topics",
        categories = setOf(HubGameCategory.MATH, HubGameCategory.BRAIN),
        popularityRank = 7,
        newestRank = 6,
    ),
    CLASSIC_LUDO(
        destination = GameZoneDestination.CLASSIC_LUDO,
        title = "Classic Ludo 3D",
        shortDescription = "Roll dice & rule the board!",
        featuredSubtitle = "Play smart AI or local multiplayer in 3D!",
        promoBadge = "CLASSIC",
        badgeColor = Color(0xFFFF9100),
        accentColor = Color(0xFFFFD54F),
        levelRangeLabel = "Board 3D",
        categories = setOf(HubGameCategory.STRATEGY, HubGameCategory.ARCADE),
        popularityRank = 8,
        newestRank = 7,
    ),
    HOLO_TIC_TAC_TOE(
        destination = GameZoneDestination.HOLO_TIC_TAC_TOE,
        title = "Holo Tic Tac Toe",
        shortDescription = "Neon X-O strategy duels!",
        featuredSubtitle = "Beat adaptive AI on a holographic grid!",
        promoBadge = "ARCADE",
        badgeColor = Color(0xFF2979FF),
        accentColor = Color(0xFF00E5FF),
        levelRangeLabel = "Quick Match",
        categories = setOf(HubGameCategory.STRATEGY, HubGameCategory.PUZZLE),
        popularityRank = 9,
        newestRank = 8,
    );

    companion object {
        val featuredRotation: List<HubGameId> = listOf(
            SCIENCE_CLASS_9,
            SCIENCE_CLASS_8,
            PERIODIC_TABLE_MASTER,
            VOCABULARY_MASTER,
            PUZZLE_2048,
            CUBE_MASTER,
            SCIENCE_MASTER,
        )

        fun fromDestination(dest: GameZoneDestination): HubGameId? =
            entries.firstOrNull { it.destination == dest }
    }
}

data class HubGameCardModel(
    val id: HubGameId,
    val progressPercent: Int,
    val statSummary: String,
    val levelBadge: String,
    val isFavorite: Boolean,
    val hasResumeSaved: Boolean = false,
    val ctaLabel: String = "PLAY NOW",
)

data class HubDailyMission(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val claimed: Boolean,
) {
    val isCompleted: Boolean get() = current >= target
    val isClaimable: Boolean get() = isCompleted && !claimed
}

data class HubAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val claimed: Boolean,
) {
    val isUnlocked: Boolean get() = current >= target
    val isClaimable: Boolean get() = isUnlocked && !claimed
}

data class HubPersistedState(
    val playerName: String = "Gamer",
    val avatarIndex: Int = 0,
    val hubCoins: Int = 0,
    val hubXp: Int = 0,
    val totalGamesLaunched: Int = 0,
    val dayStreak: Int = 1,
    val lastActiveDate: String = "",
    val lastDailyRewardDate: String = "",
    val dailyRewardCycleDay: Int = 0,
    val favoriteGameIds: List<String> = emptyList(),
    val recentlyPlayedIds: List<String> = emptyList(),
    val gamesPlayedTodayDate: String = "",
    val gamesPlayedTodayIds: List<String> = emptyList(),
    val launchesTodayCount: Int = 0,
    val claimedMissionDate: String = "",
    val claimedMissionIds: List<String> = emptyList(),
    val claimedAchievementIds: List<String> = emptyList(),
)

data class HubRewardToast(
    val id: Long,
    val title: String,
    val coinsEarned: Int,
    val xpEarned: Int,
    val isCelebration: Boolean = false,
)

data class HubUiState(
    val isLoaded: Boolean = false,
    val activeTab: HubTab = HubTab.HOME,
    val selectedCategory: HubGameCategory = HubGameCategory.ALL,
    val selectedSort: HubSortOption = HubSortOption.POPULAR,
    val searchQuery: String = "",
    val persisted: HubPersistedState = HubPersistedState(),
    val todayDateKey: String = "",
    val rewardToast: HubRewardToast? = null,
) {
    fun isDailyRewardAvailable(): Boolean =
        todayDateKey.isNotBlank() && persisted.lastDailyRewardDate != todayDateKey
}

object HubMetricsCalculator {
    const val XP_PER_LEVEL = 1000

    fun computeTotalXp(summary: HubSummarySnapshot, persisted: HubPersistedState): Int {
        val from2048 = ((summary.puzzle2048UnlockedLevel - 1).coerceAtLeast(0) * 35) + (summary.puzzle2048BestScore / 50)
        val fromBrick = ((summary.brickUnlockedLevel - 1).coerceAtLeast(0) * 20) + (summary.brickStars * 10)
        val fromArrow = ((summary.arrowUnlockedLevel - 1).coerceAtLeast(0) * 20) + (summary.arrowStars * 10)
        val fromNinja = summary.ninjaPlayedCount * 30
        val fromScience = (summary.scienceCompletedLevels * 40) + (summary.scienceTotalScore / 15)
        val fromMath = ((summary.mathLevel - 1).coerceAtLeast(0) * 60) + (summary.mathBestScore / 10)
        val fromLudo = ((summary.ludoLevel - 1).coerceAtLeast(0) * 80)
        val fromSquare = (summary.squareMasterLearnedCount * 12) + (summary.squareMasterBestScore / 10)
        val fromCube = summary.cubeMasterXp + (summary.cubeMasterLearnedCount * 10)
        val fromVocab = (summary.vocabCompletedLevels * 45) + (summary.vocabAttempted * 2)
        val fromPeriodic = (summary.periodicRevisedCount * 10) + (summary.periodicQuizBestScore * 2)
        val fromScienceClass8 = (summary.scienceClass8CompletedLevels * 35) + (summary.scienceClass8TotalScore / 15)
        val fromScienceClass9 = (summary.scienceClass9CompletedChapters * 50) + (summary.scienceClass9TotalScore / 15)
        return (persisted.hubXp + from2048 + fromBrick + fromArrow + fromNinja + fromScience + fromMath + fromLudo + fromSquare + fromCube + fromVocab + fromPeriodic + fromScienceClass8 + fromScienceClass9)
            .coerceAtLeast(0)
    }

    fun computePlayerLevel(totalXp: Int): Int = (totalXp / XP_PER_LEVEL) + 1

    fun computeXpInCurrentLevel(totalXp: Int): Int = totalXp % XP_PER_LEVEL

    fun computeTotalCoins(summary: HubSummarySnapshot, persisted: HubPersistedState): Int =
        (summary.ludoCoins + persisted.hubCoins).coerceAtLeast(0)

    fun buildGameCardModel(
        id: HubGameId,
        summary: HubSummarySnapshot,
        favorites: Set<String>,
    ): HubGameCardModel {
        val isFav = id.name in favorites
        return when (id) {
            HubGameId.SCIENCE_CLASS_9 -> {
                val pct = ((summary.scienceClass9CompletedChapters * 100) / 15).coerceIn(0, 100)
                val stat = if (summary.scienceClass9CompletedChapters > 0) "${summary.scienceClass9CompletedChapters}/15 Chapters" else "12+3 NCERT Ch"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "15 Ch",
                    isFavorite = isFav,
                    ctaLabel = "OPEN BOOK",
                )
            }
            HubGameId.SCIENCE_CLASS_8 -> {
                val pct = ((summary.scienceClass8CompletedLevels * 100) / 72).coerceIn(0, 100)
                val stat = if (summary.scienceClass8CompletedLevels > 0) "${summary.scienceClass8CompletedLevels}/72 Levels" else "1,440 Hindi Qs"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "24 Ch",
                    isFavorite = isFav,
                    ctaLabel = "START",
                )
            }
            HubGameId.PERIODIC_TABLE_MASTER -> {
                val pct = ((summary.periodicRevisedCount * 100) / 118).coerceIn(0, 100)
                val stat = if (summary.periodicRevisedCount > 0) "${summary.periodicRevisedCount}/118 Revised" else "118 Elements"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "118 Elem",
                    isFavorite = isFav,
                    ctaLabel = "EXPLORE",
                )
            }
            HubGameId.PUZZLE_2048 -> {
                val pct = (((summary.puzzle2048UnlockedLevel - 1).coerceAtLeast(0) * 100) / 100).coerceIn(0, 100)
                val stat = if (summary.puzzle2048BestScore > 0) "Best ${summary.puzzle2048BestScore}" else "Lv. ${summary.puzzle2048UnlockedLevel}/100"
                HubGameCardModel(id, pct, stat, "Lv. ${summary.puzzle2048UnlockedLevel}-100", isFav)
            }
            HubGameId.VOCABULARY_MASTER -> {
                val pct = ((summary.vocabCompletedLevels * 100) / 20).coerceIn(0, 100)
                val stat = if (summary.vocabCompletedLevels > 0) "${summary.vocabCompletedLevels}/20 Levels" else "500 Words"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "Lv. ${summary.vocabCompletedLevels.coerceAtLeast(1)}/20",
                    isFavorite = isFav,
                    ctaLabel = "PLAY NOW",
                )
            }
            HubGameId.CUBE_MASTER -> {
                val pct = summary.cubeMasterLearnedCount.coerceIn(0, 100)
                val stat = if (pct > 0) "$pct/100 Learned" else "1³ to 100³"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "1³–100³",
                    isFavorite = isFav,
                    ctaLabel = "PLAY NOW",
                )
            }
            HubGameId.SQUARE_MASTER -> {
                val pct = summary.squareMasterLearnedCount.coerceIn(0, 100)
                val stat = if (pct > 0) "$pct/100 Learned" else "1² to 100²"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "1²–100²",
                    isFavorite = isFav,
                    ctaLabel = "START LEARNING",
                )
            }
            HubGameId.SCIENCE_MASTER -> {
                val pct = ((summary.scienceCompletedLevels * 100) / 150).coerceIn(0, 100)
                val stat = if (summary.scienceTotalScore > 0) "${summary.scienceTotalScore} pts" else "Lv. ${summary.scienceUnlockedLevel}/150"
                HubGameCardModel(id, pct, stat, "Lv. ${summary.scienceUnlockedLevel}-150", isFav)
            }
            HubGameId.BRICK_BLAST -> {
                val pct = (((summary.brickUnlockedLevel - 1).coerceAtLeast(0) * 100) / 500).coerceIn(0, 100)
                val stat = if (summary.brickStars > 0) "${summary.brickStars} ⭐" else "Lv. ${summary.brickUnlockedLevel}/500"
                HubGameCardModel(id, pct, stat, "Lv. ${summary.brickUnlockedLevel}-500", isFav)
            }
            HubGameId.ARROW_PUZZLE -> {
                val pct = (((summary.arrowUnlockedLevel - 1).coerceAtLeast(0) * 100) / 500).coerceIn(0, 100)
                val stat = if (summary.arrowStars > 0) "${summary.arrowStars} ⭐" else "Lv. ${summary.arrowUnlockedLevel}/500"
                HubGameCardModel(id, pct, stat, "Lv. ${summary.arrowUnlockedLevel}-500", isFav)
            }
            HubGameId.MIND_NINJA -> {
                val pct = ((summary.ninjaPlayedCount * 100) / 115).coerceIn(0, 100)
                val stat = "${summary.ninjaPlayedCount}/115 Played"
                HubGameCardModel(id, pct, stat, "Lv. 1-115", isFav)
            }
            HubGameId.MATH_MASTER -> {
                val pct = ((summary.mathLevel - 1).coerceAtLeast(0) * 10).coerceIn(0, 100)
                val stat = if (summary.mathBestScore > 0) "Best ${summary.mathBestScore}" else "LV ${summary.mathLevel}"
                HubGameCardModel(id, pct, stat, "LV ${summary.mathLevel}", isFav)
            }
            HubGameId.CLASSIC_LUDO -> {
                val pct = ((summary.ludoLevel - 1).coerceAtLeast(0) * 10).coerceIn(0, 100)
                val stat = if (summary.hasSavedLudoMatch) "Match Saved" else "LV ${summary.ludoLevel}"
                HubGameCardModel(
                    id = id,
                    progressPercent = pct,
                    statSummary = stat,
                    levelBadge = "LV ${summary.ludoLevel}",
                    isFavorite = isFav,
                    hasResumeSaved = summary.hasSavedLudoMatch,
                    ctaLabel = if (summary.hasSavedLudoMatch) "RESUME" else "PLAY NOW",
                )
            }
            HubGameId.HOLO_TIC_TAC_TOE -> {
                HubGameCardModel(id, 0, "Quick Arena", "3D AI", isFav)
            }
        }
    }

    fun buildDailyMissions(uiState: HubUiState): List<HubDailyMission> {
        val p = uiState.persisted
        val today = uiState.todayDateKey
        val claimedToday = if (p.claimedMissionDate == today) p.claimedMissionIds.toSet() else emptySet()
        val launchesToday = if (p.gamesPlayedTodayDate == today) p.launchesTodayCount else 0
        val distinctToday = if (p.gamesPlayedTodayDate == today) p.gamesPlayedTodayIds.distinct().size else 0
        val dailyClaimedCount = if (p.lastDailyRewardDate == today) 1 else 0

        return listOf(
            HubDailyMission(
                id = "mission_daily_checkin",
                title = "Daily Check-In",
                description = "Collect your Daily Login Reward",
                current = dailyClaimedCount,
                target = 1,
                rewardCoins = 50,
                rewardXp = 60,
                claimed = "mission_daily_checkin" in claimedToday,
            ),
            HubDailyMission(
                id = "mission_play_one",
                title = "Warm-Up Match",
                description = "Launch & play any game today",
                current = launchesToday.coerceAtMost(1),
                target = 1,
                rewardCoins = 75,
                rewardXp = 80,
                claimed = "mission_play_one" in claimedToday,
            ),
            HubDailyMission(
                id = "mission_explore_two",
                title = "Arena Explorer",
                description = "Play 2 different games today",
                current = distinctToday.coerceAtMost(2),
                target = 2,
                rewardCoins = 120,
                rewardXp = 140,
                claimed = "mission_explore_two" in claimedToday,
            ),
            HubDailyMission(
                id = "mission_play_three",
                title = "Gaming Marathon",
                description = "Play 3 game sessions today",
                current = launchesToday.coerceAtMost(3),
                target = 3,
                rewardCoins = 150,
                rewardXp = 180,
                claimed = "mission_play_three" in claimedToday,
            ),
        )
    }

    fun buildAchievements(summary: HubSummarySnapshot, persisted: HubPersistedState): List<HubAchievement> {
        val claimed = persisted.claimedAchievementIds.toSet()
        val totalXp = computeTotalXp(summary, persisted)
        val playerLevel = computePlayerLevel(totalXp)
        val distinctPlayed = persisted.recentlyPlayedIds.distinct().size
        return listOf(
            HubAchievement(
                id = "ach_first_launch",
                title = "Welcome Challenger",
                description = "Play your first game in Game Zone",
                emoji = "🎮",
                current = persisted.totalGamesLaunched.coerceAtMost(1),
                target = 1,
                rewardCoins = 100,
                rewardXp = 100,
                claimed = "ach_first_launch" in claimed,
            ),
            HubAchievement(
                id = "ach_multi_gamer",
                title = "All-Rounder",
                description = "Try 4 different games in the collection",
                emoji = "🌟",
                current = distinctPlayed.coerceAtMost(4),
                target = 4,
                rewardCoins = 200,
                rewardXp = 220,
                claimed = "ach_multi_gamer" in claimed,
            ),
            HubAchievement(
                id = "ach_ten_sessions",
                title = "Dedicated Player",
                description = "Play 10 total game sessions",
                emoji = "🔥",
                current = persisted.totalGamesLaunched.coerceAtMost(10),
                target = 10,
                rewardCoins = 250,
                rewardXp = 300,
                claimed = "ach_ten_sessions" in claimed,
            ),
            HubAchievement(
                id = "ach_streak_3",
                title = "3-Day Streak",
                description = "Visit Game Zone 3 days in a row",
                emoji = "⚡",
                current = persisted.dayStreak.coerceAtMost(3),
                target = 3,
                rewardCoins = 180,
                rewardXp = 200,
                claimed = "ach_streak_3" in claimed,
            ),
            HubAchievement(
                id = "ach_science_starter",
                title = "Science Scholar",
                description = "Complete 1 level in Science Master Quiz",
                emoji = "🧪",
                current = summary.scienceCompletedLevels.coerceAtMost(1),
                target = 1,
                rewardCoins = 150,
                rewardXp = 180,
                claimed = "ach_science_starter" in claimed,
            ),
            HubAchievement(
                id = "ach_level_3",
                title = "Rising Champion",
                description = "Reach Game Zone Player Level 3",
                emoji = "👑",
                current = playerLevel.coerceAtMost(3),
                target = 3,
                rewardCoins = 300,
                rewardXp = 350,
                claimed = "ach_level_3" in claimed,
            ),
        )
    }

    fun dailyRewardCoinsForCycleDay(cycleDayIndex: Int): Int = when (cycleDayIndex % 7) {
        0 -> 100
        1 -> 150
        2 -> 200
        3 -> 250
        4 -> 300
        5 -> 400
        else -> 600
    }
}
