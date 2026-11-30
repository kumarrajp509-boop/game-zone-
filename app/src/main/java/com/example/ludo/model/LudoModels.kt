package com.example.ludo.model

import androidx.compose.ui.graphics.Color

enum class LudoColor(
    val displayName: String,
    val startTrackIndex: Int,
    val primaryColor: Color,
    val lightColor: Color,
    val darkColor: Color,
) {
    RED(
        displayName = "Red",
        startTrackIndex = 0,
        primaryColor = Color(0xFFFF3B5C),
        lightColor = Color(0xFFFF8096),
        darkColor = Color(0xFF9E112B),
    ),
    GREEN(
        displayName = "Green",
        startTrackIndex = 13,
        primaryColor = Color(0xFF10D978),
        lightColor = Color(0xFF7AF5B4),
        darkColor = Color(0xFF0A7D45),
    ),
    YELLOW(
        displayName = "Yellow",
        startTrackIndex = 26,
        primaryColor = Color(0xFFFFC928),
        lightColor = Color(0xFFFFE588),
        darkColor = Color(0xFFB37D00),
    ),
    BLUE(
        displayName = "Blue",
        startTrackIndex = 39,
        primaryColor = Color(0xFF2994FF),
        lightColor = Color(0xFF82C4FF),
        darkColor = Color(0xFF0E4FA8),
    ),
}

enum class PlayerType {
    HUMAN,
    COMPUTER,
}

enum class LudoDifficulty(val label: String, val tagline: String) {
    EASY("Easy", "Relaxed random valid moves"),
    MEDIUM("Medium", "Balanced tactical decisions"),
    HARD("Hard", "Targets captures & safe stars"),
    EXPERT("Expert", "Threat lookahead & mastery"),
}

enum class BoardTheme(
    val id: String,
    val label: String,
    val frameOuter: Color,
    val frameInner: Color,
    val tileLight: Color,
    val tileTint: Color,
    val gridLine: Color,
    val accentGold: Color,
    val stageTop: Color,
    val stageBottom: Color,
) {
    ROYAL_CLASSIC(
        id = "royal_classic",
        label = "Royal Classic",
        frameOuter = Color(0xFF5A3317),
        frameInner = Color(0xFF8F5729),
        tileLight = Color(0xFFFDF8EE),
        tileTint = Color(0xFFEDE2CE),
        gridLine = Color(0xFFBDA98C),
        accentGold = Color(0xFFFFD15C),
        stageTop = Color(0xFF140D2E),
        stageBottom = Color(0xFF070513),
    ),
    NEON_CYBER(
        id = "neon_cyber",
        label = "Neon Cyber",
        frameOuter = Color(0xFF0A142E),
        frameInner = Color(0xFF162C5E),
        tileLight = Color(0xFF131D3B),
        tileTint = Color(0xFF1A284F),
        gridLine = Color(0xFF3A5A9E),
        accentGold = Color(0xFF00E5FF),
        stageTop = Color(0xFF060C1E),
        stageBottom = Color(0xFF02040A),
    ),
    EMERALD_PALACE(
        id = "emerald_palace",
        label = "Emerald Palace",
        frameOuter = Color(0xFF0B3B2E),
        frameInner = Color(0xFF176651),
        tileLight = Color(0xFFF2FAF6),
        tileTint = Color(0xFFD7EFE4),
        gridLine = Color(0xFF8CBBA7),
        accentGold = Color(0xFFFFD54F),
        stageTop = Color(0xFF07211A),
        stageBottom = Color(0xFF030E0B),
    ),
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        label = "Midnight Gold",
        frameOuter = Color(0xFF2B2212),
        frameInner = Color(0xFF57441F),
        tileLight = Color(0xFF1C1B24),
        tileTint = Color(0xFF262432),
        gridLine = Color(0xFF635334),
        accentGold = Color(0xFFFFCA28),
        stageTop = Color(0xFF14111C),
        stageBottom = Color(0xFF07060B),
    ),
}

enum class DiceSkin(
    val id: String,
    val label: String,
    val bodyLight: Color,
    val bodyDark: Color,
    val pipColor: Color,
    val rimColor: Color,
) {
    IVORY_CLASSIC(
        id = "ivory",
        label = "Ivory Gold",
        bodyLight = Color(0xFFFFFBF2),
        bodyDark = Color(0xFFE3D5BC),
        pipColor = Color(0xFF23180E),
        rimColor = Color(0xFFFFD54F),
    ),
    OBSIDIAN_GOLD(
        id = "obsidian",
        label = "Obsidian",
        bodyLight = Color(0xFF2A2E3F),
        bodyDark = Color(0xFF11131C),
        pipColor = Color(0xFFFFD54F),
        rimColor = Color(0xFFFFC107),
    ),
    HOLO_CYAN(
        id = "holo_cyan",
        label = "Holo Cyan",
        bodyLight = Color(0xFF15385C),
        bodyDark = Color(0xFF081A30),
        pipColor = Color(0xFF00E5FF),
        rimColor = Color(0xFF7CEEFF),
    ),
    RUBY_CRYSTAL(
        id = "ruby",
        label = "Ruby Glow",
        bodyLight = Color(0xFF7A1230),
        bodyDark = Color(0xFF3B0716),
        pipColor = Color(0xFFFFF3C4),
        rimColor = Color(0xFFFF7A9A),
    ),
}

enum class TokenSkin(val id: String, val label: String) {
    ROYAL_PAWN("royal_pawn", "Royal Pawn"),
    CROWN_GEM("crown_gem", "Crown Gem"),
    NEON_CORE("neon_core", "Neon Core"),
    STAR_SHIELD("star_shield", "Star Shield"),
}

enum class TurnPhase {
    WAITING_FOR_ROLL,
    ROLLING_DICE,
    SELECTING_TOKEN,
    ANIMATING_MOVE,
    GAME_OVER,
}

data class LudoToken(
    val color: LudoColor,
    val tokenIndex: Int,
    /** -1 = in base, 0..50 = outer track, 51..55 = home column, 56 = finished home */
    val progress: Int = -1,
) {
    val id: String get() = "${color.name}_$tokenIndex"
    val isInBase: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == 56
    val isOnOuterTrack: Boolean get() = progress in 0..50
    val isOnHomeStretch: Boolean get() = progress in 51..55

    fun globalTrackIndex(): Int? {
        if (!isOnOuterTrack) return null
        return (color.startTrackIndex + progress) % 52
    }
}

data class LudoPlayerSeat(
    val color: LudoColor,
    val name: String,
    val type: PlayerType,
    val avatarIndex: Int = 0,
    val isActive: Boolean = true,
)

data class LudoMatchStats(
    val totalTurns: Int = 0,
    val capturesByColor: Map<LudoColor, Int> = emptyMap(),
    val sixesByColor: Map<LudoColor, Int> = emptyMap(),
    val startedAtMillis: Long = System.currentTimeMillis(),
)

data class LudoParticleBurst(
    val id: Long,
    val normX: Float,
    val normY: Float,
    val color: Color,
    val isCelebration: Boolean = false,
)

data class LudoGameState(
    val seats: List<LudoPlayerSeat> = emptyList(),
    val tokens: List<LudoToken> = emptyList(),
    val currentTurnColor: LudoColor = LudoColor.RED,
    val phase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val diceValue: Int = 6,
    val consecutiveSixes: Int = 0,
    val validTokenIds: Set<String> = emptySet(),
    val difficulty: LudoDifficulty = LudoDifficulty.MEDIUM,
    val rankings: List<LudoColor> = emptyList(),
    val statusBanner: String = "Tap dice to roll!",
    val stats: LudoMatchStats = LudoMatchStats(),
    val isPaused: Boolean = false,
    val lastBurst: LudoParticleBurst? = null,
    val lastCapturedTokenId: String? = null,
    val hoppingTokenId: String? = null,
    val hopFraction: Float = 0f,
    val xpAwarded: Int = 0,
    val coinsAwarded: Int = 0,
) {
    val activeSeats: List<LudoPlayerSeat> get() = seats.filter { it.isActive }
    val currentSeat: LudoPlayerSeat? get() = seats.firstOrNull { it.color == currentTurnColor }
    val winnerColor: LudoColor? get() = rankings.firstOrNull()
}

data class MatchSetupConfig(
    val playerCount: Int = 4,
    val seatTypes: Map<LudoColor, PlayerType> = mapOf(
        LudoColor.RED to PlayerType.HUMAN,
        LudoColor.GREEN to PlayerType.COMPUTER,
        LudoColor.YELLOW to PlayerType.COMPUTER,
        LudoColor.BLUE to PlayerType.COMPUTER,
    ),
    val seatNames: Map<LudoColor, String> = mapOf(
        LudoColor.RED to "You",
        LudoColor.GREEN to "Nova AI",
        LudoColor.YELLOW to "Titan AI",
        LudoColor.BLUE to "Orion AI",
    ),
    val difficulty: LudoDifficulty = LudoDifficulty.MEDIUM,
)

data class PlayerProfile(
    val playerName: String = "Champion",
    val avatarIndex: Int = 0,
    val xp: Int = 0,
    val coins: Int = 250,
    val totalMatches: Int = 0,
    val totalWins: Int = 0,
    val totalCaptures: Int = 0,
    val totalSixes: Int = 0,
    val expertWins: Int = 0,
    val boardTheme: BoardTheme = BoardTheme.ROYAL_CLASSIC,
    val diceSkin: DiceSkin = DiceSkin.IVORY_CLASSIC,
    val tokenSkin: TokenSkin = TokenSkin.ROYAL_PAWN,
) {
    val level: Int get() = (xp / 200) + 1
    val xpIntoLevel: Int get() = xp % 200
    val xpPerLevel: Int get() = 200
    val winRatePercent: Int get() = if (totalMatches == 0) 0 else ((totalWins * 100f) / totalMatches).toInt()
}

data class DailyRewardState(
    val streakDay: Int = 0, // 0..6 next day to claim
    val lastClaimEpochDay: Long = -1L,
) {
    fun canClaimToday(todayEpochDay: Long): Boolean = lastClaimEpochDay < todayEpochDay
}

data class MatchHistoryRecord(
    val id: String,
    val timestampMillis: Long,
    val winnerName: String,
    val winnerColor: LudoColor,
    val playerCount: Int,
    val difficulty: LudoDifficulty,
    val humanWon: Boolean,
    val totalTurns: Int,
    val totalCaptures: Int,
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class AudioGraphicsSettings(
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.35f,
    val isMuted: Boolean = false,
    val highGraphics3D: Boolean = true,
)

object AvatarCatalog {
    val avatars: List<Pair<String, String>> = listOf(
        "👑" to "Royal Crown",
        "🦁" to "Golden Lion",
        "🐉" to "Cyber Dragon",
        "🦊" to "Swift Fox",
        "🦅" to "Sky Falcon",
        "⚡" to "Volt Striker",
        "💎" to "Prism Ace",
        "🚀" to "Star Pilot",
    )
}
