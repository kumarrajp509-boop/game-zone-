package com.example.settings.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import com.example.settings.model.AppAccentColor
import com.example.settings.model.AppFontSizeOption
import com.example.settings.model.AppLanguageOption
import com.example.settings.model.AppSettingsSnapshot
import com.example.settings.model.AppThemeMode
import com.example.settings.model.AppearanceSettingsData
import com.example.settings.model.DefaultGameDifficulty
import com.example.settings.model.GamePreferencesData
import com.example.settings.model.NotificationPreferencesData
import com.example.settings.model.ProfileGender
import com.example.settings.model.SecuritySettingsData
import com.example.settings.model.StorageStats
import com.example.settings.model.UserProfileData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsStorage(context: Context) {

    private val appContext = context.applicationContext
    private val saveFile = File(appContext.filesDir, SAVE_FILE_NAME)
    private val profileDir = File(appContext.filesDir, "profile")
    private val avatarPhotoFile = File(profileDir, "avatar_photo.jpg")

    suspend fun load(): AppSettingsSnapshot = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) {
            return@withContext AppSettingsSnapshot(
                profile = UserProfileData(createdDate = todayDate()),
            )
        }
        runCatching {
            val root = JSONObject(saveFile.readText())
            val pObj = root.optJSONObject("profile")
            val sObj = root.optJSONObject("security")
            val aObj = root.optJSONObject("appearance")
            val gObj = root.optJSONObject("gamePrefs")
            val nObj = root.optJSONObject("notifications")

            val savedPhotoPath = pObj?.optString("customPhotoPath", "") ?: ""
            val verifiedPhotoPath = if (savedPhotoPath.isNotBlank() && File(savedPhotoPath).exists()) {
                savedPhotoPath
            } else {
                ""
            }

            val profile = UserProfileData(
                fullName = pObj?.optString("fullName", "Gamer")?.ifBlank { "Gamer" } ?: "Gamer",
                username = pObj?.optString("username", "gamezone_player")?.ifBlank { "gamezone_player" } ?: "gamezone_player",
                dobYear = pObj?.optInt("dobYear", 0) ?: 0,
                dobMonth = pObj?.optInt("dobMonth", 0) ?: 0,
                dobDay = pObj?.optInt("dobDay", 0) ?: 0,
                gender = enumByName(pObj?.optString("gender", ""), ProfileGender.PREFER_NOT_TO_SAY),
                bio = pObj?.optString("bio", "Playing & mastering puzzles in GAME ZONE!") ?: "",
                avatarIndex = (pObj?.optInt("avatarIndex", 0) ?: 0).coerceAtLeast(0),
                customPhotoPath = verifiedPhotoPath,
                photoVersion = pObj?.optLong("photoVersion", 0L) ?: 0L,
                createdDate = pObj?.optString("createdDate", todayDate())?.ifBlank { todayDate() } ?: todayDate(),
                isSignedOutSession = pObj?.optBoolean("isSignedOutSession", false) ?: false,
            )

            val security = SecuritySettingsData(
                privacyLockEnabled = sObj?.optBoolean("privacyLockEnabled", false) ?: false,
                pinSaltHex = sObj?.optString("pinSaltHex", "") ?: "",
                pinHashHex = sObj?.optString("pinHashHex", "") ?: "",
                lastSecurityUpdateDate = sObj?.optString("lastSecurityUpdateDate", "") ?: "",
            )

            val appearance = AppearanceSettingsData(
                themeMode = enumByName(aObj?.optString("themeMode", ""), AppThemeMode.DARK),
                accentColor = enumByName(aObj?.optString("accentColor", ""), AppAccentColor.NEON_CYAN),
                fontSize = enumByName(aObj?.optString("fontSize", ""), AppFontSizeOption.NORMAL),
                language = enumByName(aObj?.optString("language", ""), AppLanguageOption.ENGLISH),
                animationsEnabled = aObj?.optBoolean("animationsEnabled", true) ?: true,
                soundEffectsEnabled = aObj?.optBoolean("soundEffectsEnabled", true) ?: true,
                hapticFeedbackEnabled = aObj?.optBoolean("hapticFeedbackEnabled", true) ?: true,
            )

            val gamePrefs = GamePreferencesData(
                defaultDifficulty = enumByName(gObj?.optString("defaultDifficulty", ""), DefaultGameDifficulty.MEDIUM),
                defaultQuizTimerSec = (gObj?.optInt("defaultQuizTimerSec", 15) ?: 15).coerceIn(10, 60),
                soundVolumePercent = (gObj?.optInt("soundVolumePercent", 85) ?: 85).coerceIn(0, 100),
                musicVolumePercent = (gObj?.optInt("musicVolumePercent", 65) ?: 65).coerceIn(0, 100),
                vibrationEnabled = gObj?.optBoolean("vibrationEnabled", true) ?: true,
                autoSaveProgress = gObj?.optBoolean("autoSaveProgress", true) ?: true,
                gameNotificationsEnabled = gObj?.optBoolean("gameNotificationsEnabled", true) ?: true,
            )

            val notifications = NotificationPreferencesData(
                dailyRewards = nObj?.optBoolean("dailyRewards", true) ?: true,
                dailyChallenges = nObj?.optBoolean("dailyChallenges", true) ?: true,
                newGames = nObj?.optBoolean("newGames", true) ?: true,
                appUpdates = nObj?.optBoolean("appUpdates", true) ?: true,
                achievements = nObj?.optBoolean("achievements", true) ?: true,
                specialEvents = nObj?.optBoolean("specialEvents", true) ?: true,
            )

            AppSettingsSnapshot(
                profile = profile,
                security = security,
                appearance = appearance,
                gamePrefs = gamePrefs,
                notifications = notifications,
                updateServerUrl = root.optString("updateServerUrl", ""),
                lastUpdateCheckDate = root.optString("lastUpdateCheckDate", "Never").ifBlank { "Never" },
            )
        }.getOrElse {
            AppSettingsSnapshot(profile = UserProfileData(createdDate = todayDate()))
        }
    }

    suspend fun save(snapshot: AppSettingsSnapshot) = withContext(Dispatchers.IO) {
        runCatching {
            val p = snapshot.profile
            val s = snapshot.security
            val a = snapshot.appearance
            val g = snapshot.gamePrefs
            val n = snapshot.notifications

            val root = JSONObject()
                .put("version", 1)
                .put("updateServerUrl", snapshot.updateServerUrl)
                .put("lastUpdateCheckDate", snapshot.lastUpdateCheckDate)
                .put(
                    "profile",
                    JSONObject()
                        .put("fullName", p.fullName)
                        .put("username", p.username)
                        .put("dobYear", p.dobYear)
                        .put("dobMonth", p.dobMonth)
                        .put("dobDay", p.dobDay)
                        .put("gender", p.gender.name)
                        .put("bio", p.bio)
                        .put("avatarIndex", p.avatarIndex)
                        .put("customPhotoPath", p.customPhotoPath)
                        .put("photoVersion", p.photoVersion)
                        .put("createdDate", p.createdDate.ifBlank { todayDate() })
                        .put("isSignedOutSession", p.isSignedOutSession),
                )
                .put(
                    "security",
                    JSONObject()
                        .put("privacyLockEnabled", s.privacyLockEnabled)
                        .put("pinSaltHex", s.pinSaltHex)
                        .put("pinHashHex", s.pinHashHex)
                        .put("lastSecurityUpdateDate", s.lastSecurityUpdateDate),
                )
                .put(
                    "appearance",
                    JSONObject()
                        .put("themeMode", a.themeMode.name)
                        .put("accentColor", a.accentColor.name)
                        .put("fontSize", a.fontSize.name)
                        .put("language", a.language.name)
                        .put("animationsEnabled", a.animationsEnabled)
                        .put("soundEffectsEnabled", a.soundEffectsEnabled)
                        .put("hapticFeedbackEnabled", a.hapticFeedbackEnabled),
                )
                .put(
                    "gamePrefs",
                    JSONObject()
                        .put("defaultDifficulty", g.defaultDifficulty.name)
                        .put("defaultQuizTimerSec", g.defaultQuizTimerSec)
                        .put("soundVolumePercent", g.soundVolumePercent)
                        .put("musicVolumePercent", g.musicVolumePercent)
                        .put("vibrationEnabled", g.vibrationEnabled)
                        .put("autoSaveProgress", g.autoSaveProgress)
                        .put("gameNotificationsEnabled", g.gameNotificationsEnabled),
                )
                .put(
                    "notifications",
                    JSONObject()
                        .put("dailyRewards", n.dailyRewards)
                        .put("dailyChallenges", n.dailyChallenges)
                        .put("newGames", n.newGames)
                        .put("appUpdates", n.appUpdates)
                        .put("achievements", n.achievements)
                        .put("specialEvents", n.specialEvents),
                )

            val tmp = File(saveFile.parentFile, "$SAVE_FILE_NAME.tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(saveFile)) {
                saveFile.writeText(root.toString())
                tmp.delete()
            }
        }
    }

    /**
     * Loads a downsampled bitmap safely (max 1024px) from a content URI for interactive crop & preview.
     */
    suspend fun decodeBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var sample = 1
            while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    /**
     * Renders a crisp 512x512 cropped profile photo applying the user's interactive zoom and normalized pan offset.
     */
    suspend fun saveCroppedProfilePhoto(
        source: Bitmap,
        zoom: Float,
        offsetXFraction: Float,
        offsetYFraction: Float,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (!profileDir.exists()) profileDir.mkdirs()
            val outSize = 512
            val outBitmap = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBitmap)

            val safeZoom = zoom.coerceIn(1f, 4f)
            val baseScale = maxOf(
                outSize.toFloat() / source.width.toFloat(),
                outSize.toFloat() / source.height.toFloat(),
            )
            val finalScale = baseScale * safeZoom

            val scaledW = source.width * finalScale
            val scaledH = source.height * finalScale

            val maxPanX = ((scaledW - outSize) / 2f).coerceAtLeast(0f)
            val maxPanY = ((scaledH - outSize) / 2f).coerceAtLeast(0f)
            val dx = (outSize - scaledW) / 2f + (offsetXFraction.coerceIn(-1f, 1f) * maxPanX)
            val dy = (outSize - scaledH) / 2f + (offsetYFraction.coerceIn(-1f, 1f) * maxPanY)

            val matrix = Matrix().apply {
                postScale(finalScale, finalScale)
                postTranslate(dx, dy)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(source, matrix, paint)

            val tmpFile = File(profileDir, "avatar_photo.jpg.tmp")
            FileOutputStream(tmpFile).use { fos ->
                outBitmap.compress(Bitmap.CompressFormat.JPEG, 92, fos)
            }
            outBitmap.recycle()
            if (!tmpFile.renameTo(avatarPhotoFile)) {
                tmpFile.copyTo(avatarPhotoFile, overwrite = true)
                tmpFile.delete()
            }
            avatarPhotoFile.absolutePath
        }.getOrNull()
    }

    suspend fun removeCustomProfilePhoto() = withContext(Dispatchers.IO) {
        runCatching {
            if (avatarPhotoFile.exists()) avatarPhotoFile.delete()
        }
    }

    fun createCameraCaptureFile(): File {
        val dir = File(appContext.cacheDir, "camera")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    suspend fun calculateStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        val savedPair = measureDir(appContext.filesDir)
        val cachePair = measureDir(appContext.cacheDir)
        val updatesDir = File(appContext.cacheDir, "updates")
        val cameraDir = File(appContext.cacheDir, "camera")
        val assetsBytes = measureDir(updatesDir).first + measureDir(cameraDir).first

        StorageStats(
            totalAppBytes = savedPair.first + cachePair.first,
            savedProgressBytes = savedPair.first,
            cacheBytes = cachePair.first,
            downloadedAssetsBytes = assetsBytes,
            savedFileCount = savedPair.second,
            cacheFileCount = cachePair.second,
            isScanning = false,
        )
    }

    /**
     * Safely clears ONLY cacheDir temporary files (camera captures, downloaded update caches, temp buffers).
     * Strictly preserves filesDir where all game saves, scores, unlocked levels, and user profile live!
     */
    suspend fun clearCachePreservingProgress(): Long = withContext(Dispatchers.IO) {
        val before = measureDir(appContext.cacheDir).first
        appContext.cacheDir.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
        val after = measureDir(appContext.cacheDir).first
        (before - after).coerceAtLeast(0L)
    }

    private fun measureDir(dir: File?): Pair<Long, Int> {
        if (dir == null || !dir.exists()) return 0L to 0
        var bytes = 0L
        var count = 0
        dir.walkTopDown().forEach { f ->
            if (f.isFile) {
                bytes += f.length()
                count++
            }
        }
        return bytes to count
    }

    private inline fun <reified T : Enum<T>> enumByName(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
    }

    companion object {
        const val SAVE_FILE_NAME = "game_zone_settings_v1.json"

        fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
