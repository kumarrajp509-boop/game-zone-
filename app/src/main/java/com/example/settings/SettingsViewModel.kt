package com.example.settings

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.settings.data.ApkVerificationResult
import com.example.settings.data.AppUpdateManager
import com.example.settings.data.SettingsStorage
import com.example.settings.data.UpdateCheckResult
import com.example.settings.model.AppAccentColor
import com.example.settings.model.AppFontSizeOption
import com.example.settings.model.AppLanguageOption
import com.example.settings.model.AppSettingsSnapshot
import com.example.settings.model.AppThemeMode
import com.example.settings.model.DefaultGameDifficulty
import com.example.settings.model.GamePreferencesData
import com.example.settings.model.NotificationPreferencesData
import com.example.settings.model.ProfileGender
import com.example.settings.model.SecuritySettingsData
import com.example.settings.model.SettingsUiState
import com.example.settings.model.UpdateCenterState
import com.example.settings.model.UpdateSecurityValidator
import com.example.settings.model.UpdateStatus
import com.example.settings.model.UserProfileData
import com.example.settings.model.formatStorageSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    val storage = SettingsStorage(appContext)
    val updateManager = AppUpdateManager(appContext)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            updateCenter = UpdateCenterState(
                currentVersionName = updateManager.currentVersionName(),
                currentVersionCode = updateManager.currentVersionCode(),
                distributionChannel = updateManager.detectDistributionChannel(),
            ),
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        createNotificationChannelsIfSupported()
        viewModelScope.launch {
            val loaded = storage.load()
            val stats = storage.calculateStorageStats()
            _uiState.update { st ->
                st.copy(
                    isLoaded = true,
                    settings = loaded,
                    storage = stats,
                    updateCenter = st.updateCenter.copy(
                        manifestServerUrl = loaded.updateServerUrl,
                        lastCheckedDate = loaded.lastUpdateCheckDate,
                    ),
                )
            }
        }
    }

    // ---------- 1. PROFILE MANAGEMENT ----------

    fun saveProfileChanges(
        fullName: String,
        username: String,
        dobYear: Int,
        dobMonth: Int,
        dobDay: Int,
        gender: ProfileGender,
        bio: String,
        avatarIndex: Int,
    ) {
        val cleanName = fullName.trim().take(36).ifBlank { "Gamer" }
        val cleanUser = username.trim()
            .replace(Regex("[^a-zA-Z0-9_.]"), "")
            .take(24)
            .ifBlank { "gamezone_player" }
        val cleanBio = bio.trim().take(160)

        updateAndPersist("Profile saved permanently!") { cur ->
            cur.copy(
                profile = cur.profile.copy(
                    fullName = cleanName,
                    username = cleanUser,
                    dobYear = dobYear,
                    dobMonth = dobMonth,
                    dobDay = dobDay,
                    gender = gender,
                    bio = cleanBio,
                    avatarIndex = avatarIndex.coerceAtLeast(0),
                    isSignedOutSession = false,
                ),
            )
        }
    }

    fun selectProfileAvatar(avatarIndex: Int) {
        updateAndPersist("Profile avatar updated!") { cur ->
            cur.copy(
                profile = cur.profile.copy(
                    avatarIndex = avatarIndex.coerceAtLeast(0),
                    customPhotoPath = "",
                    photoVersion = System.currentTimeMillis(),
                ),
            )
        }
        viewModelScope.launch { storage.removeCustomProfilePhoto() }
    }

    suspend fun decodePhotoForCropping(uri: Uri): Bitmap? = storage.decodeBitmapFromUri(uri)

    fun createCameraCaptureFile(): File = storage.createCameraCaptureFile()

    fun saveCroppedPhoto(
        source: Bitmap,
        zoom: Float,
        offsetXFraction: Float,
        offsetYFraction: Float,
    ) {
        viewModelScope.launch {
            val savedPath = storage.saveCroppedProfilePhoto(source, zoom, offsetXFraction, offsetYFraction)
            if (savedPath != null) {
                updateAndPersist("Profile photo saved!") { cur ->
                    cur.copy(
                        profile = cur.profile.copy(
                            customPhotoPath = savedPath,
                            photoVersion = System.currentTimeMillis(),
                        ),
                    )
                }
                refreshStorageStats()
            } else {
                showToast("Could not save cropped photo.")
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            storage.removeCustomProfilePhoto()
            updateAndPersist("Profile photo reset to default avatar.") { cur ->
                cur.copy(
                    profile = cur.profile.copy(
                        customPhotoPath = "",
                        photoVersion = System.currentTimeMillis(),
                    ),
                )
            }
            refreshStorageStats()
        }
    }

    // ---------- 2. ACCOUNT & SECURITY ----------

    fun enablePrivacyPin(pin: String) {
        val cleanPin = pin.trim()
        if (cleanPin.length != 4 || !cleanPin.all { it.isDigit() }) {
            showToast("PIN must be exactly 4 digits.")
            return
        }
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val hashHex = UpdateSecurityValidator.hashPinWithSalt(cleanPin, saltHex)
        updateAndPersist("Privacy PIN lock enabled securely.") { cur ->
            cur.copy(
                security = SecuritySettingsData(
                    privacyLockEnabled = true,
                    pinSaltHex = saltHex,
                    pinHashHex = hashHex,
                    lastSecurityUpdateDate = SettingsStorage.todayDate(),
                ),
            )
        }
    }

    fun disablePrivacyPin() {
        updateAndPersist("Privacy PIN lock disabled.") { cur ->
            cur.copy(
                security = SecuritySettingsData(
                    privacyLockEnabled = false,
                    pinSaltHex = "",
                    pinHashHex = "",
                    lastSecurityUpdateDate = SettingsStorage.todayDate(),
                ),
            )
        }
    }

    fun verifyPrivacyPin(candidate: String): Boolean {
        val sec = _uiState.value.settings.security
        if (!sec.privacyLockEnabled || sec.pinSaltHex.isBlank() || sec.pinHashHex.isBlank()) return true
        val computed = UpdateSecurityValidator.hashPinWithSalt(candidate.trim(), sec.pinSaltHex)
        return UpdateSecurityValidator.constantTimeEquals(computed, sec.pinHashHex)
    }

    fun performSecureLogout() {
        updateAndPersist("Session signed out securely. Your saved game progress remains safe.") { cur ->
            cur.copy(
                profile = cur.profile.copy(isSignedOutSession = true),
            )
        }
    }

    fun resumeLocalSession() {
        updateAndPersist("Welcome back to GAME ZONE!") { cur ->
            cur.copy(
                profile = cur.profile.copy(isSignedOutSession = false),
            )
        }
    }

    fun deleteLocalAccountProfile() {
        viewModelScope.launch {
            storage.removeCustomProfilePhoto()
            val fresh = AppSettingsSnapshot(
                profile = UserProfileData(
                    fullName = "Gamer",
                    username = "gamezone_player",
                    createdDate = SettingsStorage.todayDate(),
                ),
                appearance = _uiState.value.settings.appearance,
                gamePrefs = _uiState.value.settings.gamePrefs,
                notifications = _uiState.value.settings.notifications,
            )
            _uiState.update {
                it.copy(
                    settings = fresh,
                    toastMessage = "Profile & account security data cleared.",
                )
            }
            storage.save(fresh)
            refreshStorageStats()
        }
    }

    // ---------- 3. APPEARANCE & PERSONALIZATION ----------

    fun setThemeMode(mode: AppThemeMode) {
        updateAndPersist("Theme switched to ${mode.label}") { cur ->
            cur.copy(appearance = cur.appearance.copy(themeMode = mode))
        }
    }

    fun setAccentColor(accent: AppAccentColor) {
        updateAndPersist("Accent color: ${accent.label}") { cur ->
            cur.copy(appearance = cur.appearance.copy(accentColor = accent))
        }
    }

    fun setFontSize(size: AppFontSizeOption) {
        updateAndPersist("Font size: ${size.label}") { cur ->
            cur.copy(appearance = cur.appearance.copy(fontSize = size))
        }
    }

    fun setLanguage(lang: AppLanguageOption) {
        updateAndPersist("Language set to ${lang.label} (${lang.nativeLabel})") { cur ->
            cur.copy(appearance = cur.appearance.copy(language = lang))
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        updateAndPersist(null) { cur ->
            cur.copy(appearance = cur.appearance.copy(animationsEnabled = enabled))
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        updateAndPersist(null) { cur ->
            cur.copy(appearance = cur.appearance.copy(soundEffectsEnabled = enabled))
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        updateAndPersist(null) { cur ->
            cur.copy(
                appearance = cur.appearance.copy(hapticFeedbackEnabled = enabled),
                gamePrefs = cur.gamePrefs.copy(vibrationEnabled = enabled),
            )
        }
    }

    // ---------- 4. GAME PREFERENCES ----------

    fun setDefaultDifficulty(diff: DefaultGameDifficulty) {
        updateAndPersist("Default difficulty: ${diff.label}") { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(defaultDifficulty = diff))
        }
    }

    fun setDefaultQuizTimer(seconds: Int) {
        updateAndPersist("Default quiz timer: ${seconds}s") { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(defaultQuizTimerSec = seconds.coerceIn(10, 60)))
        }
    }

    fun setSoundVolume(percent: Int) {
        updateAndPersist(null) { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(soundVolumePercent = percent.coerceIn(0, 100)))
        }
    }

    fun setMusicVolume(percent: Int) {
        updateAndPersist(null) { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(musicVolumePercent = percent.coerceIn(0, 100)))
        }
    }

    fun setAutoSaveProgress(enabled: Boolean) {
        updateAndPersist(null) { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(autoSaveProgress = enabled))
        }
    }

    fun setGameNotifications(enabled: Boolean) {
        updateAndPersist(null) { cur ->
            cur.copy(gamePrefs = cur.gamePrefs.copy(gameNotificationsEnabled = enabled))
        }
    }

    /** Resets ONLY game preferences — strictly preserves all game progress, scores, unlocked levels, and profile! */
    fun resetGameSettingsOnly() {
        updateAndPersist("Game settings reset to defaults. All game progress preserved!") { cur ->
            cur.copy(gamePrefs = GamePreferencesData())
        }
    }

    // ---------- 5. NOTIFICATIONS ----------

    fun updateNotificationPrefs(transform: (NotificationPreferencesData) -> NotificationPreferencesData) {
        updateAndPersist(null) { cur ->
            cur.copy(notifications = transform(cur.notifications))
        }
    }

    // ---------- 6. APP UPDATE CENTER ----------

    fun saveUpdateServerUrl(url: String) {
        val clean = url.trim()
        if (clean.isNotEmpty() && !UpdateSecurityValidator.isValidSecureHttpsUrl(clean)) {
            showToast("Please enter a valid public HTTPS URL (https://...).")
            return
        }
        updateAndPersist(if (clean.isEmpty()) "Release server URL cleared." else "HTTPS release server saved.") { cur ->
            cur.copy(updateServerUrl = clean)
        }
        _uiState.update { st ->
            st.copy(
                updateCenter = st.updateCenter.copy(
                    manifestServerUrl = clean,
                    status = UpdateStatus.IDLE,
                    latestManifest = null,
                    verifiedApkPath = "",
                    statusMessage = if (clean.isEmpty()) {
                        "Configure an HTTPS update manifest URL or use Google Play Store."
                    } else {
                        "Ready to check updates from configured HTTPS server."
                    },
                ),
            )
        }
    }

    fun checkForUpdates() {
        val serverUrl = _uiState.value.updateCenter.manifestServerUrl.trim()
        val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        _uiState.update { st ->
            st.copy(
                updateCenter = st.updateCenter.copy(
                    status = UpdateStatus.CHECKING,
                    statusMessage = "Contacting secure release source...",
                ),
            )
        }

        viewModelScope.launch {
            val result = updateManager.checkForUpdates(serverUrl)
            _uiState.update { st ->
                val updatedCenter = when (result) {
                    is UpdateCheckResult.UpToDate -> st.updateCenter.copy(
                        status = UpdateStatus.UP_TO_DATE,
                        lastCheckedDate = nowLabel,
                        latestManifest = result.manifest,
                        statusMessage = "GAME ZONE v${st.updateCenter.currentVersionName} is already up to date!",
                    )
                    is UpdateCheckResult.UpdateAvailable -> st.updateCenter.copy(
                        status = UpdateStatus.UPDATE_AVAILABLE,
                        lastCheckedDate = nowLabel,
                        latestManifest = result.manifest,
                        verifiedApkPath = "",
                        statusMessage = "New release v${result.manifest.versionName} is available to download.",
                    )
                    is UpdateCheckResult.NotConfigured -> st.updateCenter.copy(
                        status = UpdateStatus.NOT_CONFIGURED,
                        lastCheckedDate = nowLabel,
                        statusMessage = if (result.channel == com.example.settings.model.DistributionChannel.GOOGLE_PLAY) {
                            "Distributed via Google Play. Open Google Play Store to check for official updates."
                        } else {
                            "No HTTPS update server URL configured yet. Add your HTTPS release manifest URL below, or open Google Play."
                        },
                    )
                    is UpdateCheckResult.Error -> st.updateCenter.copy(
                        status = UpdateStatus.ERROR,
                        lastCheckedDate = nowLabel,
                        statusMessage = result.reason,
                    )
                }
                st.copy(
                    updateCenter = updatedCenter,
                    settings = st.settings.copy(lastUpdateCheckDate = nowLabel),
                )
            }
            storage.save(_uiState.value.settings)
        }
    }

    fun downloadAvailableUpdate() {
        val manifest = _uiState.value.updateCenter.latestManifest ?: return
        _uiState.update { st ->
            st.copy(
                updateCenter = st.updateCenter.copy(
                    status = UpdateStatus.DOWNLOADING,
                    downloadProgress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = 0L,
                    statusMessage = "Downloading v${manifest.versionName} securely over HTTPS...",
                ),
            )
        }
        viewModelScope.launch {
            val res = updateManager.downloadAndVerifyUpdate(manifest) { done, total ->
                val frac = if (total > 0L) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                _uiState.update { st ->
                    st.copy(
                        updateCenter = st.updateCenter.copy(
                            status = if (total > 0L && done >= total) UpdateStatus.VERIFYING else UpdateStatus.DOWNLOADING,
                            downloadProgress = frac,
                            downloadedBytes = done,
                            totalBytes = total,
                        ),
                    )
                }
            }
            _uiState.update { st ->
                when (res) {
                    is ApkVerificationResult.Verified -> st.copy(
                        updateCenter = st.updateCenter.copy(
                            status = UpdateStatus.READY_TO_INSTALL,
                            downloadProgress = 1f,
                            verifiedApkPath = res.apkFile.absolutePath,
                            verifiedSha256 = res.computedSha256,
                            statusMessage = "APK checksum & digital signature verified! Ready for Android installer.",
                        ),
                        toastMessage = "Update verified! Tap Install Update to continue.",
                    )
                    is ApkVerificationResult.Failed -> st.copy(
                        updateCenter = st.updateCenter.copy(
                            status = UpdateStatus.ERROR,
                            downloadProgress = 0f,
                            verifiedApkPath = "",
                            statusMessage = res.reason,
                        ),
                        toastMessage = res.reason,
                    )
                }
            }
            refreshStorageStats()
        }
    }

    fun installVerifiedUpdate() {
        val center = _uiState.value.updateCenter
        val launched = updateManager.launchSupportedInstallHandoff(center.latestManifest)
        if (!launched) {
            showToast("Unable to open installer or Play Store on this device.")
        } else {
            showToast("Opening supported Android update flow (your progress stays intact).")
        }
    }

    fun openPlayStoreForUpdates() {
        if (!updateManager.openPlayStoreListing()) {
            showToast("Google Play Store could not be opened on this device.")
        }
    }

    // ---------- 7. STORAGE MANAGEMENT ----------

    fun refreshStorageStats() {
        _uiState.update { it.copy(storage = it.storage.copy(isScanning = true)) }
        viewModelScope.launch {
            val stats = storage.calculateStorageStats()
            _uiState.update { it.copy(storage = stats) }
        }
    }

    fun clearCacheSafely() {
        viewModelScope.launch {
            val freed = storage.clearCachePreservingProgress()
            val updatedStats = storage.calculateStorageStats()
            _uiState.update {
                it.copy(
                    storage = updatedStats,
                    updateCenter = it.updateCenter.copy(verifiedApkPath = ""),
                    toastMessage = "Cleared ${formatStorageSize(freed)} cache. Saved progress & profile preserved!",
                )
            }
        }
    }

    fun buildExportableDataSummary(): String {
        val p = _uiState.value.settings.profile
        val s = _uiState.value.storage
        return """
            GAME ZONE – Account Data Summary
            Full Name: ${p.fullName}
            Username: @${p.username}
            Date of Birth: ${p.formattedDob}${p.calculatedAge?.let { " (Age $it)" } ?: ""}
            Gender: ${p.gender.label}
            Profile Created: ${p.createdDate}
            Saved Progress Storage: ${formatStorageSize(s.savedProgressBytes)} (${s.savedFileCount} files)
            Cache Storage: ${formatStorageSize(s.cacheBytes)}
            Storage Mode: 100% Local On-Device Storage
        """.trimIndent()
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun updateAndPersist(toast: String?, transform: (AppSettingsSnapshot) -> AppSettingsSnapshot) {
        var nextSnapshot: AppSettingsSnapshot? = null
        _uiState.update { st ->
            val updated = transform(st.settings)
            nextSnapshot = updated
            st.copy(
                settings = updated,
                toastMessage = toast ?: st.toastMessage,
            )
        }
        nextSnapshot?.let { snap ->
            viewModelScope.launch { storage.save(snap) }
        }
    }

    private fun createNotificationChannelsIfSupported() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channels = listOf(
                NotificationChannel("gz_daily_rewards", "Daily Rewards", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel("gz_daily_challenges", "Daily Challenges", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel("gz_game_updates", "New Games & Updates", NotificationManager.IMPORTANCE_LOW),
                NotificationChannel("gz_achievements", "Achievements & Events", NotificationManager.IMPORTANCE_DEFAULT),
            )
            nm.createNotificationChannels(channels)
        }
    }
}
