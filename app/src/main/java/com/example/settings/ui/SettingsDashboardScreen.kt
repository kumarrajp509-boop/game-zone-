package com.example.settings.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.settings.model.AppAccentColor
import com.example.settings.model.AppFontSizeOption
import com.example.settings.model.AppLanguageOption
import com.example.settings.model.AppThemeMode
import com.example.settings.model.DefaultGameDifficulty
import com.example.settings.model.NotificationPreferencesData
import com.example.settings.model.ProfileGender
import com.example.settings.model.SettingsUiState
import kotlinx.coroutines.delay
import java.io.File

internal data class SettingsThemePalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardGlass: Color,
    val cardElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val borderSubtle: Color,
    val trackBg: Color,
)

@Composable
internal fun rememberSettingsPalette(
    themeMode: AppThemeMode,
    accentColor: AppAccentColor,
): SettingsThemePalette {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    return remember(isDark, accentColor) {
        if (isDark) {
            SettingsThemePalette(
                isDark = true,
                bgTop = Color(0xFF070912),
                bgBottom = Color(0xFF100B26),
                cardGlass = Color(0xD9101834),
                cardElevated = Color(0xF5141E40),
                textPrimary = Color(0xFFF6F9FF),
                textSecondary = Color(0xFF9FB0D6),
                accent = accentColor.primary,
                accentSecondary = accentColor.secondary,
                borderSubtle = accentColor.primary.copy(alpha = 0.28f),
                trackBg = Color(0xFF1B2444),
            )
        } else {
            SettingsThemePalette(
                isDark = false,
                bgTop = Color(0xFFF3F6FF),
                bgBottom = Color(0xFFECE6FF),
                cardGlass = Color(0xF5FFFFFF),
                cardElevated = Color(0xFFFFFFFF),
                textPrimary = Color(0xFF0F1733),
                textSecondary = Color(0xFF4F5E85),
                accent = accentColor.secondary,
                accentSecondary = accentColor.primary,
                borderSubtle = accentColor.secondary.copy(alpha = 0.30f),
                trackBg = Color(0xFFE1E8FA),
            )
        }
    }
}

@Composable
fun SettingsDashboardScreen(
    uiState: SettingsUiState,
    playerLevel: Int,
    totalXp: Int,
    onBackToHub: () -> Unit,
    onOpenPerformanceSettings: () -> Unit,
    onSaveProfile: (String, String, Int, Int, Int, ProfileGender, String, Int) -> Unit,
    onDecodePhoto: suspend (Uri) -> Bitmap?,
    onCreateCameraFile: () -> File,
    onSaveCroppedPhoto: (Bitmap, Float, Float, Float) -> Unit,
    onSelectAvatar: (Int) -> Unit,
    onRemovePhoto: () -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onLogout: () -> Unit,
    onResumeSession: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetAccentColor: (AppAccentColor) -> Unit,
    onSetFontSize: (AppFontSizeOption) -> Unit,
    onSetLanguage: (AppLanguageOption) -> Unit,
    onSetAnimations: (Boolean) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetDefaultDifficulty: (DefaultGameDifficulty) -> Unit,
    onSetDefaultQuizTimer: (Int) -> Unit,
    onSetSoundVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onSetAutoSave: (Boolean) -> Unit,
    onSetGameNotifications: (Boolean) -> Unit,
    onResetGameSettings: () -> Unit,
    onUpdateNotificationPrefs: ((NotificationPreferencesData) -> NotificationPreferencesData) -> Unit,
    onSaveUpdateServerUrl: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onRefreshStorage: () -> Unit,
    onClearCache: () -> Unit,
    onBuildDataExportSummary: () -> String,
    onShowToast: (String) -> Unit,
    onClearToast: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val settings = uiState.settings
    val profile = settings.profile
    val palette = rememberSettingsPalette(settings.appearance.themeMode, settings.appearance.accentColor)

    var showEditProfile by remember { mutableStateOf(false) }
    var showPhotoStudio by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPermissionsDialog by remember { mutableStateOf(false) }
    var infoDialogPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Section expansion states (clean expandable dashboard cards!)
    var expandedAccount by remember { mutableStateOf(true) }
    var expandedAppearance by remember { mutableStateOf(true) }
    var expandedGamePrefs by remember { mutableStateOf(false) }
    var expandedNotifications by remember { mutableStateOf(false) }
    var expandedUpdateCenter by remember { mutableStateOf(true) }
    var expandedStorage by remember { mutableStateOf(false) }
    var expandedPrivacy by remember { mutableStateOf(false) }
    var expandedHelp by remember { mutableStateOf(false) }
    var expandedAbout by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onShowToast(if (granted) "Notification permission granted!" else "Notification permission denied in system settings.")
    }

    BackHandler { onBackToHub() }

    LaunchedEffect(Unit) {
        onRefreshStorage()
    }

    val toast = uiState.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2500L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onBackToHub,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Game Zone",
                        tint = palette.textPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SETTINGS & CONTROL CENTER",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "GAME ZONE • v${uiState.updateCenter.currentVersionName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                    )
                }
            }

            // Ordered 10-Section Settings Dashboard
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // ========== 1. MY PROFILE ==========
                item(key = "sec_1_profile") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardGlass,
                        border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 580.dp)
                            .testTag("settings_section_profile"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "1. MY PROFILE",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp),
                                    color = palette.accent,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clickable { showPhotoStudio = true }
                                        .testTag("settings_avatar_photo_trigger"),
                                ) {
                                    ProfileAvatarView(
                                        customPhotoPath = profile.customPhotoPath,
                                        photoVersion = profile.photoVersion,
                                        avatarIndex = profile.avatarIndex,
                                        size = 76.dp,
                                        borderColor = palette.accent,
                                    )
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(palette.accent),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CameraAlt,
                                            contentDescription = "Edit Photo",
                                            tint = Color(0xFF04101C),
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.fullName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = palette.textPrimary,
                                    )
                                    Text(
                                        text = "@${profile.username} • Lv. $playerLevel ($totalXp XP)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    val agePart = profile.calculatedAge?.let { "Age $it • DOB ${profile.formattedDob}" } ?: "DOB not set"
                                    val genderPart = if (profile.gender != ProfileGender.PREFER_NOT_TO_SAY) " • ${profile.gender.label}" else ""
                                    Text(
                                        text = "$agePart$genderPart",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                    )
                                }
                            }

                            if (profile.bio.isNotBlank()) {
                                Text(
                                    text = profile.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { showEditProfile = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 46.dp)
                                        .testTag("settings_edit_profile_btn"),
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Edit Profile", fontWeight = FontWeight.ExtraBold)
                                }
                                OutlinedButton(
                                    onClick = { showPhotoStudio = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.accentSecondary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 46.dp)
                                        .testTag("settings_customize_photo_btn"),
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Photo Studio", color = palette.accentSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // ========== 2. ACCOUNT & SECURITY ==========
                item(key = "sec_2_account") {
                    ExpandableSettingsSection(
                        title = "2. Account & Security",
                        subtitle = if (settings.security.privacyLockEnabled) "Privacy PIN Active • Local Device Profile" else "Local Device Profile • Offline Encrypted",
                        icon = Icons.Filled.Security,
                        palette = palette,
                        expanded = expandedAccount,
                        onToggle = { expandedAccount = !expandedAccount },
                    ) {
                        SettingsActionRow(
                            title = "Edit Profile Details",
                            subtitle = "Name, username, date of birth, gender & bio",
                            icon = Icons.Filled.Edit,
                            palette = palette,
                            onClick = { showEditProfile = true },
                        )
                        SettingsActionRow(
                            title = "Account Security (App Privacy PIN)",
                            subtitle = if (settings.security.privacyLockEnabled) "4-Digit PIN enabled (Salted SHA-256)" else "Set an optional local 4-digit privacy lock",
                            icon = Icons.Filled.Lock,
                            palette = palette,
                            onClick = { showPinDialog = true },
                        )
                        SettingsInfoRow(
                            label = "Login Information",
                            value = if (profile.isSignedOutSession) "Signed Out (Guest Session)" else "Local Profile • Since ${profile.createdDate}",
                            palette = palette,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { if (profile.isSignedOutSession) onResumeSession() else onLogout() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("settings_logout_btn"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (profile.isSignedOutSession) "Sign In Local" else "Logout",
                                    color = palette.accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFFF4B6E)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("settings_delete_account_btn"),
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = Color(0xFFFF4B6E), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete Account", color = Color(0xFFFF4B6E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // ========== 3. APPEARANCE & PERSONALIZATION ==========
                item(key = "sec_3_appearance") {
                    ExpandableSettingsSection(
                        title = "3. Appearance & Personalization",
                        subtitle = "${settings.appearance.themeMode.label} • ${settings.appearance.accentColor.label} • ${settings.appearance.fontSize.label}",
                        icon = Icons.Filled.Palette,
                        palette = palette,
                        expanded = expandedAppearance,
                        onToggle = { expandedAppearance = !expandedAppearance },
                    ) {
                        // Theme Mode
                        SettingsSubLabel("App Theme", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AppThemeMode.entries.forEach { mode ->
                                SettingsOptionChip(
                                    label = mode.label.replace(" Mode", ""),
                                    selected = settings.appearance.themeMode == mode,
                                    palette = palette,
                                    onClick = { onSetThemeMode(mode) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // Accent Color Swatches
                        SettingsSubLabel("Accent Color", palette)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AppAccentColor.entries, key = { it.name }) { acc ->
                                val picked = settings.appearance.accentColor == acc
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.clickable { onSetAccentColor(acc) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(acc.primary, acc.secondary)))
                                            .border(if (picked) 2.5.dp else 1.dp, if (picked) Color.White else palette.borderSubtle, CircleShape),
                                    )
                                    Text(
                                        text = acc.label.split(" ").last(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (picked) palette.accent else palette.textSecondary,
                                    )
                                }
                            }
                        }

                        // Font Size
                        SettingsSubLabel("Font Size", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            AppFontSizeOption.entries.forEach { sz ->
                                SettingsOptionChip(
                                    label = sz.label,
                                    selected = settings.appearance.fontSize == sz,
                                    palette = palette,
                                    onClick = { onSetFontSize(sz) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // App Language
                        SettingsSubLabel("App Language", palette)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AppLanguageOption.entries, key = { it.name }) { lang ->
                                SettingsOptionChip(
                                    label = "${lang.label} (${lang.nativeLabel})",
                                    selected = settings.appearance.language == lang,
                                    palette = palette,
                                    onClick = { onSetLanguage(lang) },
                                )
                            }
                        }

                        SettingsToggleRow(
                            title = "Animations",
                            subtitle = "Smooth transitions & visual effects across games",
                            checked = settings.appearance.animationsEnabled,
                            palette = palette,
                            onCheckedChange = onSetAnimations,
                        )
                        SettingsToggleRow(
                            title = "Sound Effects",
                            subtitle = "In-game audio feedback and quiz sounds",
                            checked = settings.appearance.soundEffectsEnabled,
                            palette = palette,
                            onCheckedChange = onSetSoundEffects,
                        )
                        SettingsToggleRow(
                            title = "Haptic Feedback",
                            subtitle = "Tactile vibration on button taps and tile merges",
                            checked = settings.appearance.hapticFeedbackEnabled,
                            palette = palette,
                            onCheckedChange = onSetHaptics,
                        )
                    }
                }

                // ========== 4. GAME PREFERENCES ==========
                item(key = "sec_4_game_prefs") {
                    ExpandableSettingsSection(
                        title = "4. Game Preferences",
                        subtitle = "${settings.gamePrefs.defaultDifficulty.label} • ${settings.gamePrefs.defaultQuizTimerSec}s Timer • Vol ${settings.gamePrefs.soundVolumePercent}%",
                        icon = Icons.Filled.SportsEsports,
                        palette = palette,
                        expanded = expandedGamePrefs,
                        onToggle = { expandedGamePrefs = !expandedGamePrefs },
                    ) {
                        SettingsSubLabel("Default Game Difficulty", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            DefaultGameDifficulty.entries.forEach { diff ->
                                SettingsOptionChip(
                                    label = diff.label,
                                    selected = settings.gamePrefs.defaultDifficulty == diff,
                                    palette = palette,
                                    onClick = { onSetDefaultDifficulty(diff) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        SettingsSubLabel("Default Quiz Timer", palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(10, 15, 20, 30).forEach { sec ->
                                SettingsOptionChip(
                                    label = "${sec}s",
                                    selected = settings.gamePrefs.defaultQuizTimerSec == sec,
                                    palette = palette,
                                    onClick = { onSetDefaultQuizTimer(sec) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // Sound & Music Volume Sliders
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Sound Effects Volume", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("${settings.gamePrefs.soundVolumePercent}%", style = MaterialTheme.typography.labelMedium, color = palette.accent, fontWeight = FontWeight.ExtraBold)
                            }
                            Slider(
                                value = settings.gamePrefs.soundVolumePercent.toFloat(),
                                onValueChange = { onSetSoundVolume(it.toInt()) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Music Volume", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("${settings.gamePrefs.musicVolumePercent}%", style = MaterialTheme.typography.labelMedium, color = palette.accentSecondary, fontWeight = FontWeight.ExtraBold)
                            }
                            Slider(
                                value = settings.gamePrefs.musicVolumePercent.toFloat(),
                                onValueChange = { onSetMusicVolume(it.toInt()) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(thumbColor = palette.accentSecondary, activeTrackColor = palette.accentSecondary),
                            )
                        }

                        SettingsToggleRow(
                            title = "Vibration Settings",
                            subtitle = "Enable vibration across supported games",
                            checked = settings.gamePrefs.vibrationEnabled,
                            palette = palette,
                            onCheckedChange = onSetHaptics,
                        )
                        SettingsToggleRow(
                            title = "Auto Save Progress",
                            subtitle = "Automatically save game levels, streaks & quiz history",
                            checked = settings.gamePrefs.autoSaveProgress,
                            palette = palette,
                            onCheckedChange = onSetAutoSave,
                        )
                        SettingsToggleRow(
                            title = "Game Notifications",
                            subtitle = "Show in-game reward banners and challenge reminders",
                            checked = settings.gamePrefs.gameNotificationsEnabled,
                            palette = palette,
                            onCheckedChange = onSetGameNotifications,
                        )

                        OutlinedButton(
                            onClick = onOpenPerformanceSettings,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp),
                        ) {
                            Text("Open Graphics & Battery Optimizer", color = palette.accent, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onResetGameSettings,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFCA3A)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("settings_reset_game_prefs_btn"),
                        ) {
                            Text("Reset Game Settings (Keeps Saved Progress)", color = Color(0xFFFFCA3A), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ========== 5. NOTIFICATIONS ==========
                item(key = "sec_5_notifications") {
                    ExpandableSettingsSection(
                        title = "5. Notifications",
                        subtitle = "Manage daily rewards, challenges & update alerts",
                        icon = Icons.Filled.Notifications,
                        palette = palette,
                        expanded = expandedNotifications,
                        onToggle = { expandedNotifications = !expandedNotifications },
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                            if (!hasPerm) {
                                Button(
                                    onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 44.dp),
                                ) {
                                    Text("Allow System Notifications", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        val n = settings.notifications
                        SettingsToggleRow("Daily Rewards Notifications", "Remind to claim daily login coins & XP", n.dailyRewards, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(dailyRewards = v) }
                        }
                        SettingsToggleRow("Daily Challenges", "Daily quiz & puzzle challenge alerts", n.dailyChallenges, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(dailyChallenges = v) }
                        }
                        SettingsToggleRow("New Game Notifications", "Get notified when new games join Game Zone", n.newGames, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(newGames = v) }
                        }
                        SettingsToggleRow("App Update Notifications", "Alert when a verified new version is released", n.appUpdates, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(appUpdates = v) }
                        }
                        SettingsToggleRow("Achievement Notifications", "Badge unlocks and milestone celebrations", n.achievements, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(achievements = v) }
                        }
                        SettingsToggleRow("Special Events Notifications", "Seasonal tournaments & bonus XP events", n.specialEvents, palette) { v ->
                            onUpdateNotificationPrefs { it.copy(specialEvents = v) }
                        }
                    }
                }

                // ========== 6. UPDATE CENTER ==========
                item(key = "sec_6_update_center") {
                    ExpandableSettingsSection(
                        title = "6. Update Center",
                        subtitle = "v${uiState.updateCenter.currentVersionName} • ${uiState.updateCenter.status.label}",
                        icon = Icons.Filled.SystemUpdate,
                        palette = palette,
                        expanded = expandedUpdateCenter,
                        onToggle = { expandedUpdateCenter = !expandedUpdateCenter },
                    ) {
                        UpdateCenterSectionContent(
                            updateCenter = uiState.updateCenter,
                            palette = palette,
                            onSaveServerUrl = onSaveUpdateServerUrl,
                            onCheckForUpdates = onCheckForUpdates,
                            onDownloadUpdate = onDownloadUpdate,
                            onInstallUpdate = onInstallUpdate,
                            onOpenPlayStore = onOpenPlayStore,
                        )
                    }
                }

                // ========== 7. STORAGE MANAGEMENT ==========
                item(key = "sec_7_storage") {
                    ExpandableSettingsSection(
                        title = "7. Storage Management",
                        subtitle = "App storage, cache & protected game saves",
                        icon = Icons.Filled.Storage,
                        palette = palette,
                        expanded = expandedStorage,
                        onToggle = { expandedStorage = !expandedStorage },
                    ) {
                        StorageManagementSectionContent(
                            storage = uiState.storage,
                            palette = palette,
                            onRefresh = onRefreshStorage,
                            onClearCache = onClearCache,
                        )
                    }
                }

                // ========== 8. PRIVACY & SECURITY ==========
                item(key = "sec_8_privacy") {
                    ExpandableSettingsSection(
                        title = "8. Privacy & Security",
                        subtitle = "Policy, permissions, data summary & secure logout",
                        icon = Icons.Filled.Shield,
                        palette = palette,
                        expanded = expandedPrivacy,
                        onToggle = { expandedPrivacy = !expandedPrivacy },
                    ) {
                        PrivacyAndSecuritySectionContent(
                            palette = palette,
                            onOpenPrivacyPolicy = { infoDialogPair = "Privacy Policy" to PRIVACY_POLICY_TEXT },
                            onOpenTerms = { infoDialogPair = "Terms & Conditions" to TERMS_CONDITIONS_TEXT },
                            onOpenDataUsage = { infoDialogPair = "Data Usage Information" to DATA_USAGE_TEXT },
                            onOpenPermissions = { showPermissionsDialog = true },
                            onExportAccountSummary = {
                                clipboard.setText(AnnotatedString(onBuildDataExportSummary()))
                                onShowToast("Account data summary copied to clipboard!")
                            },
                            onSecureLogout = onLogout,
                        )
                    }
                }

                // ========== 9. HELP & SUPPORT ==========
                item(key = "sec_9_help") {
                    ExpandableSettingsSection(
                        title = "9. Help & Support",
                        subtitle = "FAQs, troubleshooting & direct support",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        palette = palette,
                        expanded = expandedHelp,
                        onToggle = { expandedHelp = !expandedHelp },
                    ) {
                        HelpAndSupportSectionContent(
                            currentVersion = uiState.updateCenter.currentVersionName,
                            palette = palette,
                            onOpenPerformanceSettings = onOpenPerformanceSettings,
                            onShowToast = onShowToast,
                        )
                    }
                }

                // ========== 10. ABOUT GAME ZONE ==========
                item(key = "sec_10_about") {
                    ExpandableSettingsSection(
                        title = "10. About GAME ZONE",
                        subtitle = "GAME KA KHAJANA • v${uiState.updateCenter.currentVersionName}",
                        icon = Icons.Filled.Info,
                        palette = palette,
                        expanded = expandedAbout,
                        onToggle = { expandedAbout = !expandedAbout },
                    ) {
                        AboutGameZoneSectionContent(
                            versionName = uiState.updateCenter.currentVersionName,
                            versionCode = uiState.updateCenter.currentVersionCode,
                            palette = palette,
                            onRateApp = onOpenPlayStore,
                            onShowToast = onShowToast,
                        )
                    }
                }
            }
        }

        // Modals
        if (showEditProfile) {
            EditProfileModalDialog(
                palette = palette,
                profile = profile,
                onSave = onSaveProfile,
                onOpenPhotoStudio = {
                    showEditProfile = false
                    showPhotoStudio = true
                },
                onDismiss = { showEditProfile = false },
            )
        }

        if (showPhotoStudio) {
            ProfilePhotoStudioDialog(
                palette = palette,
                currentPhotoPath = profile.customPhotoPath,
                currentPhotoVersion = profile.photoVersion,
                currentAvatarIndex = profile.avatarIndex,
                onDecodePhoto = onDecodePhoto,
                onCreateCameraFile = onCreateCameraFile,
                onSaveCroppedPhoto = onSaveCroppedPhoto,
                onSelectAvatar = onSelectAvatar,
                onRemovePhoto = onRemovePhoto,
                onShowMessage = onShowToast,
                onDismiss = { showPhotoStudio = false },
            )
        }

        if (showPinDialog) {
            PrivacyPinSetupDialog(
                palette = palette,
                currentlyEnabled = settings.security.privacyLockEnabled,
                onEnablePin = onEnablePin,
                onDisablePin = onDisablePin,
                onDismiss = { showPinDialog = false },
            )
        }

        if (showDeleteConfirm) {
            DeleteAccountConfirmDialog(
                palette = palette,
                onConfirmDelete = onDeleteAccount,
                onDismiss = { showDeleteConfirm = false },
            )
        }

        if (showPermissionsDialog) {
            PermissionsManagerDialog(
                palette = palette,
                onDismiss = { showPermissionsDialog = false },
            )
        }

        infoDialogPair?.let { (title, body) ->
            InfoDocumentDialog(
                palette = palette,
                title = title,
                body = body,
                onDismiss = { infoDialogPair = null },
            )
        }

        // Toast Banner
        if (toast != null) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 18.dp, start = 18.dp, end = 18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.3.dp, palette.accent),
                    shadowElevation = 10.dp,
                ) {
                    Text(
                        text = toast,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ExpandableSettingsSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    palette: SettingsThemePalette,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.cardGlass,
        border = BorderStroke(1.1.dp, if (expanded) palette.accent.copy(alpha = 0.65f) else palette.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accent.copy(alpha = 0.16f)),
                ) {
                    Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = palette.accent,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun SettingsSubLabel(text: String, palette: SettingsThemePalette) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = palette.accent,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
internal fun SettingsOptionChip(
    label: String,
    selected: Boolean,
    palette: SettingsThemePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.accent.copy(alpha = 0.22f) else palette.trackBg,
        border = BorderStroke(1.dp, if (selected) palette.accent else palette.borderSubtle),
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) palette.accent else palette.textPrimary,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: SettingsThemePalette,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(palette.trackBg.copy(alpha = 0.72f))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
            ),
        )
    }
}

@Composable
internal fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    palette: SettingsThemePalette,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(palette.trackBg.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
    }
}

@Composable
internal fun SettingsInfoRow(
    label: String,
    value: String,
    palette: SettingsThemePalette,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(palette.trackBg.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.Bold)
    }
}
