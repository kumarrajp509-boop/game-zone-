package com.example.settings.model

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import java.net.URI
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale

enum class AppThemeMode(val label: String) {
    DARK("Dark Mode"),
    LIGHT("Light Mode"),
    SYSTEM("System Default"),
}

enum class AppAccentColor(val label: String, val primary: Color, val secondary: Color) {
    NEON_CYAN("Neon Cyan", Color(0xFF00E5FF), Color(0xFF3E8BFF)),
    NEON_PURPLE("Neon Purple", Color(0xFFB366FF), Color(0xFF00E5FF)),
    ELECTRIC_BLUE("Electric Blue", Color(0xFF3E8BFF), Color(0xFF00E5FF)),
    EMERALD_PULSE("Emerald", Color(0xFF2EE58D), Color(0xFF00E5FF)),
    VICTORY_GOLD("Solar Gold", Color(0xFFFFCA3A), Color(0xFFFF7A00)),
    CRIMSON_NEON("Crimson", Color(0xFFFF3D6E), Color(0xFFB366FF)),
}

enum class AppFontSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.90f),
    NORMAL("Normal", 1.00f),
    LARGE("Large", 1.10f),
    EXTRA_LARGE("Extra Large", 1.20f),
}

enum class AppLanguageOption(val label: String, val nativeLabel: String, val code: String) {
    ENGLISH("English", "English", "en"),
    HINDI("Hindi", "हिन्दी", "hi"),
    SPANISH("Spanish", "Español", "es"),
    FRENCH("French", "Français", "fr"),
}

enum class ProfileGender(val label: String) {
    PREFER_NOT_TO_SAY("Prefer not to say"),
    MALE("Male"),
    FEMALE("Female"),
    NON_BINARY("Non-binary"),
    OTHER("Other"),
}

enum class DefaultGameDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

data class UserProfileData(
    val fullName: String = "Gamer",
    val username: String = "gamezone_player",
    val dobYear: Int = 0, // 0 = not set
    val dobMonth: Int = 0, // 1..12
    val dobDay: Int = 0, // 1..31
    val gender: ProfileGender = ProfileGender.PREFER_NOT_TO_SAY,
    val bio: String = "Playing & mastering puzzles in GAME ZONE!",
    val avatarIndex: Int = 0,
    val customPhotoPath: String = "",
    val photoVersion: Long = 0L, // bumps whenever photo file is replaced so Compose reloads cleanly
    val createdDate: String = "",
    val isSignedOutSession: Boolean = false,
) {
    val hasValidDob: Boolean
        get() = dobYear in 1900..2100 && dobMonth in 1..12 && dobDay in 1..31

    val formattedDob: String
        get() = if (hasValidDob) String.format(Locale.US, "%04d-%02d-%02d", dobYear, dobMonth, dobDay) else "Not set"

    val calculatedAge: Int?
        get() = if (hasValidDob) AgeCalculator.calculateAge(dobYear, dobMonth, dobDay) else null
}

data class SecuritySettingsData(
    val privacyLockEnabled: Boolean = false,
    val pinSaltHex: String = "",
    val pinHashHex: String = "",
    val lastSecurityUpdateDate: String = "",
)

data class AppearanceSettingsData(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val accentColor: AppAccentColor = AppAccentColor.NEON_CYAN,
    val fontSize: AppFontSizeOption = AppFontSizeOption.NORMAL,
    val language: AppLanguageOption = AppLanguageOption.ENGLISH,
    val animationsEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
)

data class GamePreferencesData(
    val defaultDifficulty: DefaultGameDifficulty = DefaultGameDifficulty.MEDIUM,
    val defaultQuizTimerSec: Int = 15,
    val soundVolumePercent: Int = 85,
    val musicVolumePercent: Int = 65,
    val vibrationEnabled: Boolean = true,
    val autoSaveProgress: Boolean = true,
    val gameNotificationsEnabled: Boolean = true,
)

data class NotificationPreferencesData(
    val dailyRewards: Boolean = true,
    val dailyChallenges: Boolean = true,
    val newGames: Boolean = true,
    val appUpdates: Boolean = true,
    val achievements: Boolean = true,
    val specialEvents: Boolean = true,
)

enum class DistributionChannel(val label: String) {
    GOOGLE_PLAY("Google Play Store"),
    INDEPENDENT("Independent Signed Release"),
}

enum class UpdateStatus(val label: String) {
    IDLE("Not Checked Yet"),
    CHECKING("Checking for Updates..."),
    UP_TO_DATE("Already Up to Date"),
    UPDATE_AVAILABLE("Update Available"),
    DOWNLOADING("Downloading Verified APK..."),
    VERIFYING("Verifying Integrity & Signature..."),
    READY_TO_INSTALL("Verified & Ready to Install"),
    NOT_CONFIGURED("Release Server Not Configured"),
    ERROR("Update Check Failed"),
}

data class RemoteUpdateManifest(
    val versionCode: Long,
    val versionName: String,
    val downloadUrl: String,
    val sha256: String,
    val releaseDate: String,
    val description: String,
    val whatsNew: List<String>,
)

data class UpdateCenterState(
    val currentVersionName: String = "1.0",
    val currentVersionCode: Long = 1L,
    val distributionChannel: DistributionChannel = DistributionChannel.INDEPENDENT,
    val manifestServerUrl: String = "",
    val status: UpdateStatus = UpdateStatus.IDLE,
    val statusMessage: String = "Tap Check for Updates to verify the latest GAME ZONE release.",
    val lastCheckedDate: String = "Never",
    val latestManifest: RemoteUpdateManifest? = null,
    val downloadProgress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val verifiedApkPath: String = "",
    val verifiedSha256: String = "",
)

data class StorageStats(
    val totalAppBytes: Long = 0L,
    val savedProgressBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val downloadedAssetsBytes: Long = 0L,
    val savedFileCount: Int = 0,
    val cacheFileCount: Int = 0,
    val isScanning: Boolean = false,
)

data class AppSettingsSnapshot(
    val profile: UserProfileData = UserProfileData(),
    val security: SecuritySettingsData = SecuritySettingsData(),
    val appearance: AppearanceSettingsData = AppearanceSettingsData(),
    val gamePrefs: GamePreferencesData = GamePreferencesData(),
    val notifications: NotificationPreferencesData = NotificationPreferencesData(),
    val updateServerUrl: String = "",
    val lastUpdateCheckDate: String = "Never",
)

data class SettingsUiState(
    val isLoaded: Boolean = false,
    val settings: AppSettingsSnapshot = AppSettingsSnapshot(),
    val updateCenter: UpdateCenterState = UpdateCenterState(),
    val storage: StorageStats = StorageStats(),
    val toastMessage: String? = null,
)

val LocalAppSettings = staticCompositionLocalOf { AppSettingsSnapshot() }

object AgeCalculator {
    /**
     * Calendar-accurate age calculation from YYYY-MM-DD against [referenceCalendar].
     * Returns null if date is invalid or in the future.
     */
    fun calculateAge(
        year: Int,
        month: Int,
        day: Int,
        referenceCalendar: Calendar = Calendar.getInstance(),
    ): Int? {
        if (year < 1900 || month !in 1..12 || day !in 1..31) return null
        val maxDay = daysInMonth(year, month)
        if (day > maxDay) return null

        val refYear = referenceCalendar.get(Calendar.YEAR)
        val refMonth = referenceCalendar.get(Calendar.MONTH) + 1 // 1..12
        val refDay = referenceCalendar.get(Calendar.DAY_OF_MONTH)

        var age = refYear - year
        if (refMonth < month || (refMonth == month && refDay < day)) {
            age -= 1
        }
        if (age < 0 || age > 130) return null
        return age
    }

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        else -> 31
    }
}

object UpdateSecurityValidator {
    /**
     * Strict HTTPS validator for update manifests and APK download URLs.
     * Blocks plaintext HTTP, javascript:/file: schemes, localhost, and private LAN/metadata hosts.
     */
    fun isValidSecureHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            val uri = URI(trimmed)
            if (!uri.scheme.equals("https", ignoreCase = true)) return false
            val host = uri.host?.lowercase(Locale.US)?.trim() ?: return false
            if (host.isEmpty()) return false
            if (host == "localhost" || host.endsWith(".local") || host == "0.0.0.0" || host == "::1") return false
            if (host.startsWith("127.") || host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")) {
                return false
            }
            if (host.startsWith("172.")) {
                val secondOctet = host.split('.').getOrNull(1)?.toIntOrNull()
                if (secondOctet != null && secondOctet in 16..31) return false
            }
            true
        }.getOrDefault(false)
    }

    fun isValidSha256Hex(value: String): Boolean {
        val clean = value.trim()
        return clean.length == 64 && clean.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
    }

    fun constantTimeEquals(a: String, b: String): Boolean {
        val left = a.trim().lowercase(Locale.US)
        val right = b.trim().lowercase(Locale.US)
        if (left.length != right.length) return false
        var diff = 0
        for (i in left.indices) {
            diff = diff or (left[i].code xor right[i].code)
        }
        return diff == 0
    }

    fun hashPinWithSalt(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$saltHex:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

fun formatStorageSize(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe >= 1_073_741_824L -> String.format(Locale.US, "%.2f GB", safe / 1_073_741_824.0)
        safe >= 1_048_576L -> String.format(Locale.US, "%.2f MB", safe / 1_048_576.0)
        safe >= 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
        else -> "$safe B"
    }
}
