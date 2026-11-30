package com.example.performance

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

enum class GraphicsQuality(
    val title: String,
    val shortLabel: String,
    val description: String,
    val targetFpsLabel: String,
) {
    LOW(
        title = "Low Graphics",
        shortLabel = "Low",
        description = "Best for 2GB–3GB RAM phones • Minimal glow & particles",
        targetFpsLabel = "30–35 FPS",
    ),
    MEDIUM(
        title = "Medium Graphics",
        shortLabel = "Medium",
        description = "Balanced visuals & smooth frame pacing for 4GB devices",
        targetFpsLabel = "50 FPS",
    ),
    HIGH(
        title = "High Graphics",
        shortLabel = "High",
        description = "Full neon halos, parallax tilt & rich particle bursts (6GB+)",
        targetFpsLabel = "60 FPS",
    ),
}

data class DeviceHardwareProfile(
    val totalRamGb: Float = 4.0f,
    val cpuCores: Int = 8,
    val isLowRamDevice: Boolean = false,
    val recommendedQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val tierLabel: String = "Mid-Range Device",
)

data class PerformanceSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val batterySaverMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val reduceAnimations: Boolean = false,
    val userCustomized: Boolean = false,
) {
    /** Effective rendering quality accounting for Battery Saver override. */
    val effectiveQuality: GraphicsQuality
        get() = if (batterySaverMode) GraphicsQuality.LOW else graphicsQuality

    /** Adaptive frame tick delay — never forces 60 FPS on devices or modes that shouldn't burn CPU. */
    val targetFrameDelayMs: Long
        get() = when {
            batterySaverMode -> 30L // ~33 FPS
            effectiveQuality == GraphicsQuality.LOW -> 28L // ~35 FPS
            effectiveQuality == GraphicsQuality.MEDIUM -> 20L // ~50 FPS
            else -> 16L // 60 FPS
        }

    /** Dynamic particle budget for Canvas explosions & effects. */
    val maxParticles: Int
        get() = when {
            reduceAnimations -> 0
            batterySaverMode -> 10
            effectiveQuality == GraphicsQuality.LOW -> 16
            effectiveQuality == GraphicsQuality.MEDIUM -> 36
            else -> 70
        }

    val enableNeonGlow: Boolean
        get() = effectiveQuality != GraphicsQuality.LOW && !batterySaverMode

    val enableAmbientBackgroundAnim: Boolean
        get() = effectiveQuality != GraphicsQuality.LOW && !batterySaverMode && !reduceAnimations

    val enableTiltParallax: Boolean
        get() = effectiveQuality == GraphicsQuality.HIGH && !batterySaverMode && !reduceAnimations

    val enableScreenShake: Boolean
        get() = !reduceAnimations && !batterySaverMode
}

/**
 * Fast lock-free holder so ViewModels, SoundEngines, and Canvas renderers read global
 * performance & audio settings without causing Compose recomposition cascades.
 */
object PerformanceConfigHolder {
    private val _state = MutableStateFlow(PerformanceSettings())
    val state: StateFlow<PerformanceSettings> = _state.asStateFlow()

    @Volatile
    var current: PerformanceSettings = PerformanceSettings()
        private set

    fun update(settings: PerformanceSettings) {
        current = settings
        _state.value = settings
    }
}

val LocalPerformanceSettings = staticCompositionLocalOf { PerformanceSettings() }

object DeviceCapabilityDetector {

    fun detect(context: Context): DeviceHardwareProfile {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamBytes = memInfo.totalMem.coerceAtLeast(1_073_741_824L)
        val ramGb = ((totalRamBytes.toDouble() / 1_073_741_824.0) * 10.0).roundToInt() / 10f
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
        val isLowRam = am?.isLowRamDevice == true

        val recommended = when {
            isLowRam || ramGb <= 3.2f || cores <= 4 -> GraphicsQuality.LOW
            ramGb <= 5.2f -> GraphicsQuality.MEDIUM
            else -> GraphicsQuality.HIGH
        }
        val tierLabel = when (recommended) {
            GraphicsQuality.LOW -> "Budget / Low-RAM Device (${ramGb}GB)"
            GraphicsQuality.MEDIUM -> "Balanced Device (${ramGb}GB)"
            GraphicsQuality.HIGH -> "High-Performance Device (${ramGb}GB)"
        }
        return DeviceHardwareProfile(
            totalRamGb = ramGb,
            cpuCores = cores,
            isLowRamDevice = isLowRam,
            recommendedQuality = recommended,
            tierLabel = tierLabel,
        )
    }

    fun recommendedSettings(profile: DeviceHardwareProfile): PerformanceSettings = PerformanceSettings(
        graphicsQuality = profile.recommendedQuality,
        batterySaverMode = profile.isLowRamDevice,
        soundEnabled = true,
        vibrationEnabled = !profile.isLowRamDevice,
        reduceAnimations = profile.isLowRamDevice,
        userCustomized = false,
    )
}

/**
 * Lightweight Hub progress cache read asynchronously on Dispatchers.IO so cold startup NEVER
 * instantiates all 5 game ViewModels or parses the 1,000-question Math bank until the user taps a game.
 */
data class HubSummarySnapshot(
    val ludoPlayerName: String = "",
    val ludoLevel: Int = 1,
    val ludoCoins: Int = 500,
    val ludoAvatarIndex: Int = 0,
    val hasSavedLudoMatch: Boolean = false,
    val mathLevel: Int = 1,
    val mathBestScore: Int = 0,
    val ninjaRankTitle: String = "Beginner Ninja",
    val ninjaRankEmoji: String = "🥋",
    val ninjaPlayedCount: Int = 0,
    val arrowUnlockedLevel: Int = 1,
    val arrowStars: Int = 0,
    val brickUnlockedLevel: Int = 1,
    val brickStars: Int = 0,
    val puzzle2048BestScore: Int = 0,
    val puzzle2048UnlockedLevel: Int = 1,
    val puzzle2048HighestTile: Int = 0,
    val scienceUnlockedLevel: Int = 1,
    val scienceCompletedLevels: Int = 0,
    val scienceTotalScore: Int = 0,
    val squareMasterLearnedCount: Int = 0,
    val squareMasterBestScore: Int = 0,
    val squareMasterBestAccuracy: Int = 0,
    val cubeMasterLearnedCount: Int = 0,
    val cubeMasterBestScore: Int = 0,
    val cubeMasterXp: Int = 0,
    val cubeMasterUnlockedTier: Int = 0,
)

class PerformanceViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsFile = File(appContext.filesDir, "game_zone_perf_v1.json")

    val deviceProfile: DeviceHardwareProfile = DeviceCapabilityDetector.detect(appContext)

    private val _settings = MutableStateFlow(DeviceCapabilityDetector.recommendedSettings(deviceProfile))
    val settings: StateFlow<PerformanceSettings> = _settings.asStateFlow()

    private val _hubSummary = MutableStateFlow(HubSummarySnapshot())
    val hubSummary: StateFlow<HubSummarySnapshot> = _hubSummary.asStateFlow()

    init {
        PerformanceConfigHolder.update(_settings.value)
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = loadPersistedSettings()
            if (loaded != null) {
                PerformanceConfigHolder.update(loaded)
                _settings.value = loaded
            }
            refreshHubSummarySync()
        }
    }

    fun updateSettings(transform: (PerformanceSettings) -> PerformanceSettings) {
        val next = transform(_settings.value).copy(userCustomized = true)
        PerformanceConfigHolder.update(next)
        _settings.value = next
        viewModelScope.launch(Dispatchers.IO) {
            persistSettings(next)
        }
    }

    fun applyRecommendedDefaults() {
        val rec = DeviceCapabilityDetector.recommendedSettings(deviceProfile)
        PerformanceConfigHolder.update(rec)
        _settings.value = rec
        viewModelScope.launch(Dispatchers.IO) {
            persistSettings(rec)
        }
    }

    fun refreshHubSummary() {
        viewModelScope.launch(Dispatchers.IO) {
            refreshHubSummarySync()
        }
    }

    private fun refreshHubSummarySync() {
        val dir = appContext.filesDir
        var summary = HubSummarySnapshot()

        // 1. Brick Blast summary
        runCatching {
            val f = File(dir, "brick_blast_progress_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    var stars = 0
                    p.optJSONObject("levelRecords")?.let { rec ->
                        val keys = rec.keys()
                        while (keys.hasNext()) stars += rec.optJSONObject(keys.next())?.optInt("stars", 0) ?: 0
                    }
                    summary = summary.copy(
                        brickUnlockedLevel = p.optInt("highestUnlockedLevel", 1).coerceIn(1, 500),
                        brickStars = stars,
                    )
                }
            }
        }

        // 2. Arrow Puzzle summary
        runCatching {
            val f = File(dir, "arrow_puzzle_progress_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    var stars = 0
                    p.optJSONObject("levelRecords")?.let { rec ->
                        val keys = rec.keys()
                        while (keys.hasNext()) stars += rec.optJSONObject(keys.next())?.optInt("stars", 0) ?: 0
                    }
                    summary = summary.copy(
                        arrowUnlockedLevel = p.optInt("highestUnlockedLevel", 1).coerceIn(1, 500),
                        arrowStars = stars,
                    )
                }
            }
        }

        // 3. Mind Ninja summary
        runCatching {
            val f = File(dir, "mind_ninja_progress_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    val played = p.optJSONArray("playedActivityIds")?.length() ?: 0
                    val xp = p.optInt("xp", 0)
                    val rank = com.example.mindninja.model.NinjaRank.forXp(xp)
                    summary = summary.copy(
                        ninjaRankTitle = rank.title,
                        ninjaRankEmoji = rank.badgeEmoji,
                        ninjaPlayedCount = played,
                    )
                }
            }
        }

        // 4. Math Master summary
        runCatching {
            val f = File(dir, "math_master_save_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    summary = summary.copy(
                        mathLevel = p.optInt("level", 1).coerceAtLeast(1),
                        mathBestScore = p.optInt("highestScore", 0),
                    )
                }
            }
        }

        // 5. Ludo summary
        runCatching {
            val f = File(dir, "ludo_save_v1.json")
            if (f.exists()) {
                val root = JSONObject(f.readText())
                val p = root.optJSONObject("profile")
                if (p != null) {
                    summary = summary.copy(
                        ludoPlayerName = p.optString("name", "").trim(),
                        ludoLevel = p.optInt("level", 1).coerceAtLeast(1),
                        ludoCoins = p.optInt("coins", 500),
                        ludoAvatarIndex = p.optInt("avatarIndex", 0),
                        hasSavedLudoMatch = root.has("savedMatch") && !root.isNull("savedMatch"),
                    )
                }
            }
        }

        // 6. 2048 Puzzle Master summary
        runCatching {
            val f = File(dir, "puzzle_2048_save_v1.json")
            if (f.exists()) {
                val s = JSONObject(f.readText()).optJSONObject("stats")
                if (s != null) {
                    summary = summary.copy(
                        puzzle2048BestScore = s.optInt("overallBestScore", 0),
                        puzzle2048UnlockedLevel = s.optInt("highestUnlockedLevel", 1).coerceIn(1, 100),
                        puzzle2048HighestTile = s.optInt("highestTileEver", 0),
                    )
                }
            }
        }

        // 7. Science Master Quiz summary
        runCatching {
            val f = File(dir, "science_master_save_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    summary = summary.copy(
                        scienceUnlockedLevel = p.optInt("unlockedLevel", 1).coerceIn(1, 150),
                        scienceCompletedLevels = p.optJSONArray("completedLevels")?.length() ?: 0,
                        scienceTotalScore = p.optInt("totalScore", 0).coerceAtLeast(0),
                    )
                }
            }
        }

        // 8. Square Master (1 to 100) summary
        runCatching {
            val f = File(dir, "square_master_save_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    val learned = (p.optJSONArray("learnedNumbers")?.length() ?: 0).coerceIn(0, 100)
                    val bestScore = maxOf(
                        p.optInt("testBestScore", 0),
                        p.optInt("practiceBestScore", 0),
                    ).coerceAtLeast(0)
                    val bestAcc = p.optInt("testBestAccuracy", 0).coerceIn(0, 100)
                    summary = summary.copy(
                        squareMasterLearnedCount = learned,
                        squareMasterBestScore = bestScore,
                        squareMasterBestAccuracy = bestAcc,
                    )
                }
            }
        }

        // 9. Cube Master (1 to 100) summary
        runCatching {
            val f = File(dir, "cube_master_save_v1.json")
            if (f.exists()) {
                val p = JSONObject(f.readText()).optJSONObject("profile")
                if (p != null) {
                    summary = summary.copy(
                        cubeMasterLearnedCount = (p.optJSONArray("learnedNumbers")?.length() ?: 0).coerceIn(0, 100),
                        cubeMasterBestScore = p.optInt("bestScore", 0).coerceAtLeast(0),
                        cubeMasterXp = p.optInt("totalXp", 0).coerceAtLeast(0),
                        cubeMasterUnlockedTier = p.optInt("unlockedTierIndex", 0).coerceIn(0, 4),
                    )
                }
            }
        }

        _hubSummary.update { summary }
    }

    private fun loadPersistedSettings(): PerformanceSettings? {
        if (!settingsFile.exists()) return null
        return runCatching {
            val obj = JSONObject(settingsFile.readText())
            val qName = obj.optString("graphicsQuality", deviceProfile.recommendedQuality.name)
            val quality = GraphicsQuality.entries.firstOrNull { it.name == qName } ?: deviceProfile.recommendedQuality
            PerformanceSettings(
                graphicsQuality = quality,
                batterySaverMode = obj.optBoolean("batterySaverMode", false),
                soundEnabled = obj.optBoolean("soundEnabled", true),
                vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                reduceAnimations = obj.optBoolean("reduceAnimations", false),
                userCustomized = obj.optBoolean("userCustomized", false),
            )
        }.getOrNull()
    }

    private fun persistSettings(s: PerformanceSettings) {
        runCatching {
            val obj = JSONObject()
                .put("graphicsQuality", s.graphicsQuality.name)
                .put("batterySaverMode", s.batterySaverMode)
                .put("soundEnabled", s.soundEnabled)
                .put("vibrationEnabled", s.vibrationEnabled)
                .put("reduceAnimations", s.reduceAnimations)
                .put("userCustomized", s.userCustomized)
            settingsFile.writeText(obj.toString())
        }
    }
}
