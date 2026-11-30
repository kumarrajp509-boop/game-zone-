package com.example.hub

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.performance.HubSummarySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HubViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val saveFile = File(appContext.filesDir, SAVE_FILE_NAME)

    private val _uiState = MutableStateFlow(
        HubUiState(todayDateKey = todayKey()),
    )
    val uiState: StateFlow<HubUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val today = todayKey()
            val loaded = loadFromDisk()
            val withStreak = applyDailyStreakUpdate(loaded, today)
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    todayDateKey = today,
                    persisted = withStreak,
                )
            }
            if (withStreak != loaded) {
                persistToDisk(withStreak)
            }
        }
    }

    fun selectTab(tab: HubTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectCategory(category: HubGameCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectSort(sort: HubSortOption) {
        _uiState.update { it.copy(selectedSort = sort) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavorite(gameId: HubGameId) {
        val key = gameId.name
        var nextPersisted: HubPersistedState? = null
        _uiState.update { st ->
            val current = st.persisted.favoriteGameIds.toMutableList()
            if (key in current) current.remove(key) else current.add(0, key)
            val updated = st.persisted.copy(favoriteGameIds = current)
            nextPersisted = updated
            st.copy(persisted = updated)
        }
        nextPersisted?.let { saveAsync(it) }
    }

    fun recordGameLaunch(gameId: HubGameId) {
        val today = todayKey()
        var nextPersisted: HubPersistedState? = null
        _uiState.update { st ->
            val p = st.persisted
            val nextRecent = (listOf(gameId.name) + p.recentlyPlayedIds.filterNot { it == gameId.name }).take(8)
            val isSameDay = p.gamesPlayedTodayDate == today
            val todayIds = if (isSameDay) {
                (p.gamesPlayedTodayIds + gameId.name).distinct()
            } else {
                listOf(gameId.name)
            }
            val launchesToday = if (isSameDay) p.launchesTodayCount + 1 else 1
            val updated = p.copy(
                totalGamesLaunched = p.totalGamesLaunched + 1,
                hubXp = p.hubXp + 15,
                recentlyPlayedIds = nextRecent,
                gamesPlayedTodayDate = today,
                gamesPlayedTodayIds = todayIds,
                launchesTodayCount = launchesToday,
            )
            nextPersisted = updated
            st.copy(todayDateKey = today, persisted = updated)
        }
        nextPersisted?.let { saveAsync(it) }
    }

    fun claimDailyLoginReward() {
        val state = _uiState.value
        val today = todayKey()
        if (state.persisted.lastDailyRewardDate == today) return

        val cycleDay = state.persisted.dailyRewardCycleDay % 7
        val coins = HubMetricsCalculator.dailyRewardCoinsForCycleDay(cycleDay)
        val xp = 80 + (cycleDay * 20)
        val updated = state.persisted.copy(
            hubCoins = state.persisted.hubCoins + coins,
            hubXp = state.persisted.hubXp + xp,
            lastDailyRewardDate = today,
            dailyRewardCycleDay = (cycleDay + 1) % 7,
        )
        _uiState.update {
            it.copy(
                todayDateKey = today,
                persisted = updated,
                rewardToast = HubRewardToast(
                    id = System.nanoTime(),
                    title = "Day ${cycleDay + 1} Daily Reward Claimed!",
                    coinsEarned = coins,
                    xpEarned = xp,
                    isCelebration = true,
                ),
            )
        }
        saveAsync(updated)
    }

    fun claimDailyMission(missionId: String) {
        val state = _uiState.value
        val today = todayKey()
        val mission = HubMetricsCalculator.buildDailyMissions(state)
            .firstOrNull { it.id == missionId } ?: return
        if (!mission.isClaimable) return

        val existing = if (state.persisted.claimedMissionDate == today) {
            state.persisted.claimedMissionIds
        } else {
            emptyList()
        }
        val updated = state.persisted.copy(
            hubCoins = state.persisted.hubCoins + mission.rewardCoins,
            hubXp = state.persisted.hubXp + mission.rewardXp,
            claimedMissionDate = today,
            claimedMissionIds = (existing + mission.id).distinct(),
        )
        _uiState.update {
            it.copy(
                todayDateKey = today,
                persisted = updated,
                rewardToast = HubRewardToast(
                    id = System.nanoTime(),
                    title = "Mission Complete: ${mission.title}",
                    coinsEarned = mission.rewardCoins,
                    xpEarned = mission.rewardXp,
                    isCelebration = true,
                ),
            )
        }
        saveAsync(updated)
    }

    fun claimAchievement(achievementId: String, summary: HubSummarySnapshot) {
        val state = _uiState.value
        val achievement = HubMetricsCalculator.buildAchievements(summary, state.persisted)
            .firstOrNull { it.id == achievementId } ?: return
        if (!achievement.isClaimable) return

        val updated = state.persisted.copy(
            hubCoins = state.persisted.hubCoins + achievement.rewardCoins,
            hubXp = state.persisted.hubXp + achievement.rewardXp,
            claimedAchievementIds = (state.persisted.claimedAchievementIds + achievement.id).distinct(),
        )
        _uiState.update {
            it.copy(
                persisted = updated,
                rewardToast = HubRewardToast(
                    id = System.nanoTime(),
                    title = "${achievement.emoji} Achievement Unlocked: ${achievement.title}",
                    coinsEarned = achievement.rewardCoins,
                    xpEarned = achievement.rewardXp,
                    isCelebration = true,
                ),
            )
        }
        saveAsync(updated)
    }

    fun updateProfile(playerName: String, avatarIndex: Int) {
        val cleanName = playerName.trim().take(24).ifBlank { "Gamer" }
        var nextPersisted: HubPersistedState? = null
        _uiState.update { st ->
            val updated = st.persisted.copy(
                playerName = cleanName,
                avatarIndex = avatarIndex.coerceAtLeast(0),
            )
            nextPersisted = updated
            st.copy(persisted = updated)
        }
        nextPersisted?.let { saveAsync(it) }
    }

    fun clearRewardToast() {
        _uiState.update { it.copy(rewardToast = null) }
    }

    private fun saveAsync(state: HubPersistedState) {
        viewModelScope.launch {
            persistToDisk(state)
        }
    }

    private fun applyDailyStreakUpdate(state: HubPersistedState, today: String): HubPersistedState {
        if (state.lastActiveDate == today) return state
        val yesterday = yesterdayKey()
        val nextStreak = when (state.lastActiveDate) {
            yesterday -> state.dayStreak + 1
            "" -> 1
            else -> 1
        }
        return state.copy(
            dayStreak = nextStreak,
            lastActiveDate = today,
        )
    }

    private suspend fun loadFromDisk(): HubPersistedState = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) return@withContext HubPersistedState()
        runCatching {
            val obj = JSONObject(saveFile.readText())
            HubPersistedState(
                playerName = obj.optString("playerName", "Gamer").ifBlank { "Gamer" },
                avatarIndex = obj.optInt("avatarIndex", 0).coerceAtLeast(0),
                hubCoins = obj.optInt("hubCoins", 0).coerceAtLeast(0),
                hubXp = obj.optInt("hubXp", 0).coerceAtLeast(0),
                totalGamesLaunched = obj.optInt("totalGamesLaunched", 0).coerceAtLeast(0),
                dayStreak = obj.optInt("dayStreak", 1).coerceAtLeast(1),
                lastActiveDate = obj.optString("lastActiveDate", ""),
                lastDailyRewardDate = obj.optString("lastDailyRewardDate", ""),
                dailyRewardCycleDay = obj.optInt("dailyRewardCycleDay", 0).coerceAtLeast(0),
                favoriteGameIds = obj.optJSONArray("favoriteGameIds").toStringList(),
                recentlyPlayedIds = obj.optJSONArray("recentlyPlayedIds").toStringList(),
                gamesPlayedTodayDate = obj.optString("gamesPlayedTodayDate", ""),
                gamesPlayedTodayIds = obj.optJSONArray("gamesPlayedTodayIds").toStringList(),
                launchesTodayCount = obj.optInt("launchesTodayCount", 0).coerceAtLeast(0),
                claimedMissionDate = obj.optString("claimedMissionDate", ""),
                claimedMissionIds = obj.optJSONArray("claimedMissionIds").toStringList(),
                claimedAchievementIds = obj.optJSONArray("claimedAchievementIds").toStringList(),
            )
        }.getOrElse { HubPersistedState() }
    }

    private suspend fun persistToDisk(s: HubPersistedState) = withContext(Dispatchers.IO) {
        runCatching {
            val obj = JSONObject()
                .put("playerName", s.playerName)
                .put("avatarIndex", s.avatarIndex)
                .put("hubCoins", s.hubCoins)
                .put("hubXp", s.hubXp)
                .put("totalGamesLaunched", s.totalGamesLaunched)
                .put("dayStreak", s.dayStreak)
                .put("lastActiveDate", s.lastActiveDate)
                .put("lastDailyRewardDate", s.lastDailyRewardDate)
                .put("dailyRewardCycleDay", s.dailyRewardCycleDay)
                .put("favoriteGameIds", JSONArray(s.favoriteGameIds))
                .put("recentlyPlayedIds", JSONArray(s.recentlyPlayedIds))
                .put("gamesPlayedTodayDate", s.gamesPlayedTodayDate)
                .put("gamesPlayedTodayIds", JSONArray(s.gamesPlayedTodayIds))
                .put("launchesTodayCount", s.launchesTodayCount)
                .put("claimedMissionDate", s.claimedMissionDate)
                .put("claimedMissionIds", JSONArray(s.claimedMissionIds))
                .put("claimedAchievementIds", JSONArray(s.claimedAchievementIds))
            val tmp = File(saveFile.parentFile, "$SAVE_FILE_NAME.tmp")
            tmp.writeText(obj.toString())
            if (!tmp.renameTo(saveFile)) {
                saveFile.writeText(obj.toString())
                tmp.delete()
            }
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val list = ArrayList<String>(length())
        for (i in 0 until length()) {
            val item = optString(i, "")
            if (item.isNotBlank()) list.add(item)
        }
        return list
    }

    companion object {
        const val SAVE_FILE_NAME = "game_zone_hub_v1.json"

        private fun todayKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        private fun yesterdayKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
}
