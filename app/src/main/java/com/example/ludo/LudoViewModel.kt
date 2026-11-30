package com.example.ludo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ludo.audio.LudoSoundEngine
import com.example.ludo.data.LudoLocalStorage
import com.example.ludo.data.PersistedLudoBundle
import com.example.ludo.engine.LudoAiEngine
import com.example.ludo.engine.LudoBoardGeometry
import com.example.ludo.engine.LudoRulesEngine
import com.example.ludo.model.AchievementItem
import com.example.ludo.model.AudioGraphicsSettings
import com.example.ludo.model.BoardTheme
import com.example.ludo.model.DailyRewardState
import com.example.ludo.model.DiceSkin
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoGameState
import com.example.ludo.model.LudoParticleBurst
import com.example.ludo.model.MatchHistoryRecord
import com.example.ludo.model.MatchSetupConfig
import com.example.ludo.model.PlayerProfile
import com.example.ludo.model.PlayerType
import com.example.ludo.model.TokenSkin
import com.example.ludo.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class LudoAppState(
    val isLoaded: Boolean = false,
    val profile: PlayerProfile = PlayerProfile(),
    val dailyReward: DailyRewardState = DailyRewardState(),
    val matchHistory: List<MatchHistoryRecord> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val settings: AudioGraphicsSettings = AudioGraphicsSettings(),
    val savedMatch: LudoGameState? = null,
    val activeMatch: LudoGameState? = null,
    val lastSetupConfig: MatchSetupConfig = MatchSetupConfig(),
    val dailyClaimMessage: String? = null,
)

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LudoLocalStorage(application)
    val soundEngine = LudoSoundEngine()

    private val _state = MutableStateFlow(LudoAppState())
    val state: StateFlow<LudoAppState> = _state.asStateFlow()

    private var turnJob: Job? = null
    private var burstSeq: Long = 1L

    init {
        viewModelScope.launch {
            val bundle = storage.load()
            soundEngine.updateSettings(bundle.settings)
            val achievements = storage.computeAchievements(bundle.profile, bundle.matchHistory)
            _state.update {
                it.copy(
                    isLoaded = true,
                    profile = bundle.profile,
                    dailyReward = bundle.dailyReward,
                    matchHistory = bundle.matchHistory,
                    achievements = achievements,
                    settings = bundle.settings,
                    savedMatch = bundle.savedMatch,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        turnJob?.cancel()
        soundEngine.release()
    }

    fun pauseOnBackground() {
        soundEngine.stopBackgroundMusic()
        _state.update { st ->
            val active = st.activeMatch ?: return@update st
            if (active.isPaused || active.phase == TurnPhase.GAME_OVER) st else st.copy(activeMatch = active.copy(isPaused = true))
        }
    }

    fun startNewMatch(config: MatchSetupConfig) {
        soundEngine.playButtonClick()
        turnJob?.cancel()

        val profile = _state.value.profile
        val enrichedConfig = config.copy(
            seatNames = config.seatNames.toMutableMap().apply {
                if (config.seatTypes[LudoColor.RED] == PlayerType.HUMAN &&
                    (this[LudoColor.RED].isNullOrBlank() || this[LudoColor.RED] == "You")
                ) {
                    this[LudoColor.RED] = profile.playerName
                }
            },
        )
        val freshMatch = LudoRulesEngine.createNewMatch(enrichedConfig).let { match ->
            match.copy(
                seats = match.seats.map { seat ->
                    if (seat.color == LudoColor.RED && seat.type == PlayerType.HUMAN) {
                        seat.copy(avatarIndex = profile.avatarIndex)
                    } else {
                        seat
                    }
                },
            )
        }

        _state.update {
            it.copy(
                activeMatch = freshMatch,
                savedMatch = freshMatch,
                lastSetupConfig = enrichedConfig,
            )
        }
        persistCurrentBundle()
        soundEngine.startBackgroundMusic()
        scheduleAiTurnIfNeeded()
    }

    fun resumeSavedMatch(): Boolean {
        val saved = _state.value.savedMatch ?: return false
        soundEngine.playButtonClick()
        turnJob?.cancel()
        val resumed = saved.copy(isPaused = false, phase = TurnPhase.WAITING_FOR_ROLL)
        _state.update { it.copy(activeMatch = resumed) }
        soundEngine.startBackgroundMusic()
        scheduleAiTurnIfNeeded()
        return true
    }

    fun replayLastMatch() {
        startNewMatch(_state.value.lastSetupConfig)
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playButtonClick()
        val match = _state.value.activeMatch ?: return
        if (paused) {
            turnJob?.cancel()
            val pausedState = match.copy(isPaused = true)
            _state.update { it.copy(activeMatch = pausedState, savedMatch = pausedState) }
            persistCurrentBundle()
        } else {
            val resumed = match.copy(isPaused = false)
            _state.update { it.copy(activeMatch = resumed) }
            scheduleAiTurnIfNeeded()
        }
    }

    fun leaveMatchToHome() {
        soundEngine.playButtonClick()
        turnJob?.cancel()
        soundEngine.stopBackgroundMusic()
        val current = _state.value.activeMatch
        val keepSaved = if (current != null && current.phase != TurnPhase.GAME_OVER) {
            current.copy(isPaused = false, phase = TurnPhase.WAITING_FOR_ROLL, validTokenIds = emptySet())
        } else {
            null
        }
        _state.update { it.copy(activeMatch = null, savedMatch = keepSaved) }
        persistCurrentBundle()
    }

    fun onDiceTapped() {
        val match = _state.value.activeMatch ?: return
        if (match.isPaused || match.phase != TurnPhase.WAITING_FOR_ROLL) return
        if (match.currentSeat?.type != PlayerType.HUMAN) return
        rollDiceInternal()
    }

    fun onTokenTapped(tokenId: String) {
        val match = _state.value.activeMatch ?: return
        if (match.isPaused || match.phase != TurnPhase.SELECTING_TOKEN) return
        if (match.currentSeat?.type != PlayerType.HUMAN) return
        if (tokenId !in match.validTokenIds) return
        animateAndApplyTokenMove(tokenId)
    }

    private fun scheduleAiTurnIfNeeded() {
        val match = _state.value.activeMatch ?: return
        if (match.isPaused || match.phase == TurnPhase.GAME_OVER) return
        if (match.currentSeat?.type != PlayerType.COMPUTER) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            delay(520L)
            val snapshot = _state.value.activeMatch ?: return@launch
            if (!snapshot.isPaused && snapshot.phase == TurnPhase.WAITING_FOR_ROLL &&
                snapshot.currentSeat?.type == PlayerType.COMPUTER
            ) {
                rollDiceInternal()
            }
        }
    }

    private fun rollDiceInternal() {
        val initial = _state.value.activeMatch ?: return
        if (initial.phase != TurnPhase.WAITING_FOR_ROLL || initial.isPaused) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            soundEngine.playDiceRoll()
            updateMatch {
                it.copy(
                    phase = TurnPhase.ROLLING_DICE,
                    validTokenIds = emptySet(),
                    statusBanner = "${it.currentSeat?.name ?: ""} rolling…",
                )
            }

            // Realistic dice tumble duration
            delay(540L)

            val match = _state.value.activeMatch ?: return@launch
            if (match.isPaused) return@launch

            val rolled = Random.nextInt(1, 7)
            val seatName = match.currentSeat?.name ?: match.currentTurnColor.displayName
            val nextConsecutiveSixes = if (rolled == 6) match.consecutiveSixes + 1 else 0

            val updatedSixesMap = match.stats.sixesByColor.toMutableMap().apply {
                if (rolled == 6) {
                    this[match.currentTurnColor] = (this[match.currentTurnColor] ?: 0) + 1
                }
            }
            val updatedStats = match.stats.copy(
                totalTurns = match.stats.totalTurns + 1,
                sixesByColor = updatedSixesMap,
            )

            // Classic rule: 3 consecutive 6s forfeits the turn
            if (nextConsecutiveSixes >= 3) {
                updateMatch {
                    it.copy(
                        diceValue = rolled,
                        consecutiveSixes = 0,
                        stats = updatedStats,
                        statusBanner = "Triple 6! $seatName's turn passes!",
                    )
                }
                delay(850L)
                advanceToNextPlayer()
                return@launch
            }

            val validIds = LudoRulesEngine.getValidTokenIds(
                tokens = match.tokens,
                color = match.currentTurnColor,
                diceValue = rolled,
            )

            if (validIds.isEmpty()) {
                updateMatch {
                    it.copy(
                        diceValue = rolled,
                        consecutiveSixes = 0,
                        validTokenIds = emptySet(),
                        stats = updatedStats,
                        statusBanner = "$seatName rolled $rolled — No legal moves",
                    )
                }
                delay(760L)
                advanceToNextPlayer()
                return@launch
            }

            updateMatch {
                it.copy(
                    diceValue = rolled,
                    consecutiveSixes = nextConsecutiveSixes,
                    validTokenIds = validIds,
                    phase = TurnPhase.SELECTING_TOKEN,
                    stats = updatedStats,
                    statusBanner = if (it.currentSeat?.type == PlayerType.HUMAN) {
                        "$seatName rolled $rolled — Select a glowing token"
                    } else {
                        "$seatName rolled $rolled"
                    },
                )
            }

            val postRoll = _state.value.activeMatch ?: return@launch
            if (postRoll.currentSeat?.type == PlayerType.COMPUTER) {
                delay(420L)
                val aiChoice = LudoAiEngine.chooseTokenId(
                    tokens = postRoll.tokens,
                    aiColor = postRoll.currentTurnColor,
                    diceValue = rolled,
                    difficulty = postRoll.difficulty,
                )
                if (aiChoice != null) {
                    animateAndApplyTokenMove(aiChoice)
                } else {
                    advanceToNextPlayer()
                }
            } else if (validIds.size == 1) {
                // Smooth auto-move when human has strictly one valid choice (keeps gameplay snappy!)
                delay(320L)
                animateAndApplyTokenMove(validIds.first())
            }
        }
    }

    private fun animateAndApplyTokenMove(tokenId: String) {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            val startMatch = _state.value.activeMatch ?: return@launch
            val token = startMatch.tokens.firstOrNull { it.id == tokenId } ?: return@launch
            val dice = startMatch.diceValue
            val steps = LudoRulesEngine.buildStepPath(token, dice)
            if (steps.isEmpty()) return@launch

            updateMatch {
                it.copy(
                    phase = TurnPhase.ANIMATING_MOVE,
                    validTokenIds = emptySet(),
                    hoppingTokenId = tokenId,
                    hopFraction = 0f,
                )
            }

            // Animate cell-to-cell hopping smoothly with subtle bounce arc + rising hop SFX
            val stepDelayMs = if (_state.value.settings.highGraphics3D) 135L else 95L
            steps.forEachIndexed { idx, nextProg ->
                soundEngine.playTokenHop(idx)
                updateMatch { current ->
                    val moved = current.tokens.map { t ->
                        if (t.id == tokenId) t.copy(progress = nextProg) else t
                    }
                    current.copy(
                        tokens = moved,
                        hoppingTokenId = tokenId,
                        hopFraction = 1f,
                    )
                }
                delay(stepDelayMs / 2)
                updateMatch { it.copy(hopFraction = 0f) }
                delay(stepDelayMs / 2)
            }

            // Resolve landing rules (captures, home finish, bonus turn, winner detection)
            val preResolve = _state.value.activeMatch ?: return@launch
            val outcome = LudoRulesEngine.resolveLanding(
                tokens = startMatch.tokens,
                movedTokenId = tokenId,
                diceValue = dice,
            )

            val seatName = preResolve.currentSeat?.name ?: preResolve.currentTurnColor.displayName
            val landingCell = LudoBoardGeometry.cellForProgress(
                color = token.color,
                tokenIndex = token.tokenIndex,
                progress = outcome.landingProgress,
            )
            val (normX, normY) = LudoBoardGeometry.normalizedCenter(landingCell)

            val updatedCaptures = preResolve.stats.capturesByColor.toMutableMap().apply {
                if (outcome.capturedTokens.isNotEmpty()) {
                    this[token.color] = (this[token.color] ?: 0) + outcome.capturedTokens.size
                }
            }

            var burst: LudoParticleBurst? = null
            if (outcome.capturedTokens.isNotEmpty()) {
                soundEngine.playCapture()
                burst = LudoParticleBurst(
                    id = burstSeq++,
                    normX = normX,
                    normY = normY,
                    color = outcome.capturedTokens.first().color.primaryColor,
                    isCelebration = false,
                )
            } else if (outcome.reachedHome) {
                soundEngine.playHomeReached()
                burst = LudoParticleBurst(
                    id = burstSeq++,
                    normX = normX,
                    normY = normY,
                    color = token.color.primaryColor,
                    isCelebration = true,
                )
            }

            val updatedStats = preResolve.stats.copy(capturesByColor = updatedCaptures)

            // Check if player just won the match!
            if (outcome.playerFinishedAllTokens) {
                val finalRankings = LudoRulesEngine.buildFinalRankings(
                    seats = preResolve.seats,
                    tokens = outcome.updatedTokens,
                    existingRankings = preResolve.rankings + token.color,
                )
                val winnerSeat = preResolve.seats.firstOrNull { it.color == finalRankings.first() }
                val humanWon = winnerSeat?.type == PlayerType.HUMAN
                val xpGain = if (humanWon) 120 + (preResolve.difficulty.ordinal * 40) else 45
                val coinGain = if (humanWon) 150 + (preResolve.difficulty.ordinal * 50) else 40

                soundEngine.stopBackgroundMusic()
                soundEngine.playVictoryFanfare()

                val finishedMatch = preResolve.copy(
                    tokens = outcome.updatedTokens,
                    phase = TurnPhase.GAME_OVER,
                    rankings = finalRankings,
                    hoppingTokenId = null,
                    hopFraction = 0f,
                    lastBurst = LudoParticleBurst(burstSeq++, 0.5f, 0.5f, token.color.primaryColor, isCelebration = true),
                    stats = updatedStats,
                    statusBanner = "${winnerSeat?.name ?: token.color.displayName} WINS!",
                    xpAwarded = xpGain,
                    coinsAwarded = coinGain,
                )

                recordCompletedMatch(finishedMatch, humanWon, xpGain, coinGain)
                return@launch
            }

            // Bonus turn or pass to next player
            val bonusReason = when {
                outcome.capturedTokens.isNotEmpty() -> "$seatName captured a token! Bonus roll!"
                outcome.reachedHome -> "$seatName reached HOME! Bonus roll!"
                dice == 6 -> "$seatName rolled 6! Bonus roll!"
                else -> null
            }

            if (outcome.grantsBonusTurn && bonusReason != null) {
                updateMatch {
                    it.copy(
                        tokens = outcome.updatedTokens,
                        phase = TurnPhase.WAITING_FOR_ROLL,
                        hoppingTokenId = null,
                        hopFraction = 0f,
                        lastBurst = burst ?: it.lastBurst,
                        lastCapturedTokenId = outcome.capturedTokens.firstOrNull()?.id,
                        stats = updatedStats,
                        statusBanner = bonusReason,
                    )
                }
                persistSavedMatchSnapshot()
                scheduleAiTurnIfNeeded()
            } else {
                updateMatch {
                    it.copy(
                        tokens = outcome.updatedTokens,
                        hoppingTokenId = null,
                        hopFraction = 0f,
                        lastBurst = burst ?: it.lastBurst,
                        lastCapturedTokenId = outcome.capturedTokens.firstOrNull()?.id,
                        stats = updatedStats,
                    )
                }
                advanceToNextPlayer()
            }
        }
    }

    private fun advanceToNextPlayer() {
        val current = _state.value.activeMatch ?: return
        val nextColor = LudoRulesEngine.nextTurnColor(
            seats = current.seats,
            currentColor = current.currentTurnColor,
            rankings = current.rankings,
        )
        val nextName = current.seats.firstOrNull { it.color == nextColor }?.name ?: nextColor.displayName

        updateMatch {
            it.copy(
                currentTurnColor = nextColor,
                phase = TurnPhase.WAITING_FOR_ROLL,
                consecutiveSixes = 0,
                validTokenIds = emptySet(),
                hoppingTokenId = null,
                hopFraction = 0f,
                statusBanner = "$nextName's turn — Roll the dice!",
            )
        }
        persistSavedMatchSnapshot()
        scheduleAiTurnIfNeeded()
    }

    private fun recordCompletedMatch(
        finished: LudoGameState,
        humanWon: Boolean,
        xpGain: Int,
        coinGain: Int,
    ) {
        val winnerColor = finished.rankings.firstOrNull() ?: LudoColor.RED
        val winnerName = finished.seats.firstOrNull { it.color == winnerColor }?.name ?: winnerColor.displayName
        val humanColors = finished.seats.filter { it.isActive && it.type == PlayerType.HUMAN }.map { it.color }.toSet()
        val humanCaptures = humanColors.sumOf { finished.stats.capturesByColor[it] ?: 0 }
        val humanSixes = humanColors.sumOf { finished.stats.sixesByColor[it] ?: 0 }
        val totalCapturesAll = finished.stats.capturesByColor.values.sum()

        val record = MatchHistoryRecord(
            id = "m_${System.currentTimeMillis()}",
            timestampMillis = System.currentTimeMillis(),
            winnerName = winnerName,
            winnerColor = winnerColor,
            playerCount = finished.activeSeats.size,
            difficulty = finished.difficulty,
            humanWon = humanWon,
            totalTurns = finished.stats.totalTurns,
            totalCaptures = totalCapturesAll,
        )

        _state.update { app ->
            val old = app.profile
            val updatedProfile = old.copy(
                xp = old.xp + xpGain,
                coins = old.coins + coinGain,
                totalMatches = old.totalMatches + 1,
                totalWins = old.totalWins + if (humanWon) 1 else 0,
                totalCaptures = old.totalCaptures + humanCaptures,
                totalSixes = old.totalSixes + humanSixes,
                expertWins = old.expertWins + if (humanWon && finished.difficulty == com.example.ludo.model.LudoDifficulty.EXPERT) 1 else 0,
            )
            val updatedHistory = listOf(record) + app.matchHistory.take(29)
            app.copy(
                activeMatch = finished,
                savedMatch = null,
                profile = updatedProfile,
                matchHistory = updatedHistory,
                achievements = storage.computeAchievements(updatedProfile, updatedHistory),
            )
        }
        persistCurrentBundle()
    }

    // ---- Profile, Cosmetics, Daily Rewards & Settings ----

    fun updatePlayerProfile(name: String, avatarIndex: Int) {
        soundEngine.playButtonClick()
        val cleaned = name.trim().ifBlank { "Champion" }.take(18)
        _state.update { app ->
            app.copy(
                profile = app.profile.copy(
                    playerName = cleaned,
                    avatarIndex = avatarIndex.coerceIn(0, 7),
                ),
            )
        }
        persistCurrentBundle()
    }

    fun selectBoardTheme(theme: BoardTheme) {
        soundEngine.playButtonClick()
        _state.update { it.copy(profile = it.profile.copy(boardTheme = theme)) }
        persistCurrentBundle()
    }

    fun selectDiceSkin(skin: DiceSkin) {
        soundEngine.playButtonClick()
        _state.update { it.copy(profile = it.profile.copy(diceSkin = skin)) }
        persistCurrentBundle()
    }

    fun selectTokenSkin(skin: TokenSkin) {
        soundEngine.playButtonClick()
        _state.update { it.copy(profile = it.profile.copy(tokenSkin = skin)) }
        persistCurrentBundle()
    }

    fun claimDailyReward() {
        val today = System.currentTimeMillis() / 86_400_000L
        val currentDaily = _state.value.dailyReward
        if (!currentDaily.canClaimToday(today)) return

        soundEngine.playHomeReached()
        val rewardTable = listOf(100, 150, 200, 250, 350, 500, 1000)
        val dayIndex = currentDaily.streakDay.coerceIn(0, 6)
        val coinsWon = rewardTable[dayIndex]
        val xpWon = 40 + dayIndex * 15

        _state.update { app ->
            val updatedProfile = app.profile.copy(
                coins = app.profile.coins + coinsWon,
                xp = app.profile.xp + xpWon,
            )
            app.copy(
                profile = updatedProfile,
                dailyReward = DailyRewardState(
                    streakDay = (dayIndex + 1) % 7,
                    lastClaimEpochDay = today,
                ),
                dailyClaimMessage = "Claimed +$coinsWon Coins & +$xpWon XP (Day ${dayIndex + 1})!",
            )
        }
        persistCurrentBundle()
    }

    fun clearDailyClaimMessage() {
        _state.update { it.copy(dailyClaimMessage = null) }
    }

    fun updateSettings(settings: AudioGraphicsSettings) {
        soundEngine.updateSettings(settings)
        _state.update { it.copy(settings = settings) }
        persistCurrentBundle()
    }

    fun toggleMuteQuick() {
        val current = _state.value.settings
        val updated = current.copy(isMuted = !current.isMuted)
        updateSettings(updated)
        if (!updated.isMuted && _state.value.activeMatch != null) {
            soundEngine.startBackgroundMusic()
        }
    }

    private fun updateMatch(transform: (LudoGameState) -> LudoGameState) {
        _state.update { app ->
            val current = app.activeMatch ?: return@update app
            app.copy(activeMatch = transform(current))
        }
    }

    private fun persistSavedMatchSnapshot() {
        val active = _state.value.activeMatch ?: return
        if (active.phase == TurnPhase.GAME_OVER) return
        _state.update { it.copy(savedMatch = active) }
        persistCurrentBundle()
    }

    private fun persistCurrentBundle() {
        val snap = _state.value
        viewModelScope.launch {
            storage.save(
                PersistedLudoBundle(
                    profile = snap.profile,
                    dailyReward = snap.dailyReward,
                    matchHistory = snap.matchHistory,
                    settings = snap.settings,
                    savedMatch = snap.savedMatch,
                ),
            )
        }
    }
}
