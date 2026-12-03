package com.example.settings.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.settings.model.StorageStats
import com.example.settings.model.UpdateCenterState
import com.example.settings.model.UpdateStatus
import com.example.settings.model.formatStorageSize

@Composable
internal fun UpdateCenterSectionContent(
    updateCenter: UpdateCenterState,
    palette: SettingsThemePalette,
    onSaveServerUrl: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenPlayStore: () -> Unit,
) {
    var showServerConfig by remember { mutableStateOf(false) }
    var serverUrlDraft by remember(updateCenter.manifestServerUrl) { mutableStateOf(updateCenter.manifestServerUrl) }

    val statusColor = when (updateCenter.status) {
        UpdateStatus.UP_TO_DATE, UpdateStatus.READY_TO_INSTALL -> Color(0xFF2EE58D)
        UpdateStatus.UPDATE_AVAILABLE -> Color(0xFFFFCA3A)
        UpdateStatus.ERROR -> Color(0xFFFF4B6E)
        else -> palette.accent
    }

    // Status Banner
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = statusColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (updateCenter.status == UpdateStatus.CHECKING || updateCenter.status == UpdateStatus.DOWNLOADING || updateCenter.status == UpdateStatus.VERIFYING) {
                    CircularProgressIndicator(
                        color = statusColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = updateCenter.status.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                text = updateCenter.statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
            )
        }
    }

    SettingsInfoRow("Current App Version", "v${updateCenter.currentVersionName} (Build ${updateCenter.currentVersionCode})", palette)
    SettingsInfoRow(
        "Latest Available Version",
        updateCenter.latestManifest?.let { "v${it.versionName} (Build ${it.versionCode})" } ?: "Not fetched yet",
        palette,
    )
    SettingsInfoRow("Distribution Channel", updateCenter.distributionChannel.label, palette)
    SettingsInfoRow("Last Checked", updateCenter.lastCheckedDate, palette)

    // Update Description & What's New (only shown when a real manifest was fetched)
    updateCenter.latestManifest?.let { manifest ->
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(palette.trackBg.copy(alpha = 0.75f))
                .padding(12.dp),
        ) {
            Text(
                text = "What's New in v${manifest.versionName} (${manifest.releaseDate})",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(manifest.description, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
            manifest.whatsNew.forEach { bullet ->
                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
    }

    // Download Progress Bar
    if (updateCenter.status == UpdateStatus.DOWNLOADING || updateCenter.status == UpdateStatus.VERIFYING) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { updateCenter.downloadProgress.coerceIn(0f, 1f) },
                color = palette.accent,
                trackColor = palette.trackBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
            Text(
                text = "${formatStorageSize(updateCenter.downloadedBytes)} / ${if (updateCenter.totalBytes > 0) formatStorageSize(updateCenter.totalBytes) else "Downloading..."}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
        }
    }

    // Action Buttons: Check for Updates | Download Update | Install Update
    val isBusy = updateCenter.status == UpdateStatus.CHECKING ||
        updateCenter.status == UpdateStatus.DOWNLOADING ||
        updateCenter.status == UpdateStatus.VERIFYING

    Button(
        onClick = onCheckForUpdates,
        enabled = !isBusy,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 46.dp)
            .testTag("settings_check_updates_btn"),
    ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Check for Updates", fontWeight = FontWeight.ExtraBold)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        val canDownload = updateCenter.status == UpdateStatus.UPDATE_AVAILABLE && updateCenter.latestManifest != null
        Button(
            onClick = onDownloadUpdate,
            enabled = canDownload,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accentSecondary,
                contentColor = Color.White,
                disabledContainerColor = palette.trackBg,
                disabledContentColor = palette.textSecondary,
            ),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("settings_download_update_btn"),
        ) {
            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Download", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        val canInstall = updateCenter.status == UpdateStatus.READY_TO_INSTALL && updateCenter.verifiedApkPath.isNotBlank()
        Button(
            onClick = onInstallUpdate,
            enabled = canInstall,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2EE58D),
                contentColor = Color(0xFF00210D),
                disabledContainerColor = palette.trackBg,
                disabledContentColor = palette.textSecondary,
            ),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("settings_install_update_btn"),
        ) {
            Icon(Icons.Filled.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Install Update", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }

    // Play Store + Publisher HTTPS Server Configuration
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onOpenPlayStore,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.accent),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 42.dp),
        ) {
            Text("Google Play", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        OutlinedButton(
            onClick = { showServerConfig = !showServerConfig },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 42.dp)
                .testTag("settings_release_server_toggle"),
        ) {
            Text(
                text = if (showServerConfig) "Hide Server" else "Release Server",
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
    }

    if (showServerConfig) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(palette.trackBg.copy(alpha = 0.72f))
                .padding(12.dp),
        ) {
            Text(
                text = "HTTPS Release Manifest URL (Independent Distribution)",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Point to your HTTPS JSON manifest containing versionCode, versionName, downloadUrl (HTTPS signed APK), sha256, description, and whatsNew[]. Every downloaded APK is checked for SHA-256 and matching signing key.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
            OutlinedTextField(
                value = serverUrlDraft,
                onValueChange = { serverUrlDraft = it },
                label = { Text("https://your-domain.com/gamezone/update.json") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.borderSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_update_server_input"),
            )
            Button(
                onClick = { onSaveServerUrl(serverUrlDraft) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save HTTPS Release Server", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
internal fun StorageManagementSectionContent(
    storage: StorageStats,
    palette: SettingsThemePalette,
    onRefresh: () -> Unit,
    onClearCache: () -> Unit,
) {
    SettingsInfoRow("App Storage Used", formatStorageSize(storage.totalAppBytes), palette)
    SettingsInfoRow("Saved Progress & Profile (Protected)", "${formatStorageSize(storage.savedProgressBytes)} (${storage.savedFileCount} files)", palette)
    SettingsInfoRow("Cache Storage", "${formatStorageSize(storage.cacheBytes)} (${storage.cacheFileCount} files)", palette)
    SettingsInfoRow("Downloaded Assets & Temp Files", formatStorageSize(storage.downloadedAssetsBytes), palette)

    Text(
        text = "Clearing cache removes only temporary files and update caches. Your game progress, unlocked levels, high scores, and profile remain 100% safe.",
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onRefresh,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.accent),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp),
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Refresh", color = palette.accent, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onClearCache,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentSecondary, contentColor = Color.White),
            modifier = Modifier
                .weight(1.3f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("settings_clear_cache_btn"),
        ) {
            Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Clear Cache", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
internal fun PrivacyAndSecuritySectionContent(
    palette: SettingsThemePalette,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenDataUsage: () -> Unit,
    onOpenPermissions: () -> Unit,
    onExportAccountSummary: () -> Unit,
    onSecureLogout: () -> Unit,
) {
    SettingsActionRow("Privacy Policy", "How GAME ZONE protects your local data", Icons.Filled.Policy, palette, onOpenPrivacyPolicy)
    SettingsActionRow("Terms & Conditions", "Usage terms and fair-play guidelines", Icons.Filled.Gavel, palette, onOpenTerms)
    SettingsActionRow("Data Usage Information", "Zero background tracking • Offline-first storage", Icons.Filled.Description, palette, onOpenDataUsage)
    SettingsActionRow("Permissions Manager", "Review Camera, Notifications & system permissions", Icons.Filled.Tune, palette, onOpenPermissions)
    SettingsActionRow("Account Data Management", "Copy readable summary of your local profile data", Icons.Filled.ContentCopy, palette, onExportAccountSummary)
    SettingsActionRow("Secure Logout", "End active profile session safely", Icons.AutoMirrored.Filled.Logout, palette, onSecureLogout)
}

@Composable
internal fun HelpAndSupportSectionContent(
    currentVersion: String,
    palette: SettingsThemePalette,
    onOpenPerformanceSettings: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val faqs = remember {
        listOf(
            "Will clearing cache erase my game scores?" to "No. Clearing cache only removes temporary files. All levels, scores, favorites, and profile details stay permanently saved.",
            "How do updates keep my saved progress?" to "GAME ZONE verifies that every APK update uses the exact same package ID and official publisher signing key before handing off to Android.",
            "How can I boost FPS on older phones?" to "Open the Graphics & Battery Optimizer below and pick Low Graphics or Battery Saver mode.",
        )
    }
    var openFaqIdx by remember { mutableStateOf(-1) }

    faqs.forEachIndexed { idx, (q, a) ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.trackBg.copy(alpha = 0.72f))
                .clickable { openFaqIdx = if (openFaqIdx == idx) -1 else idx }
                .padding(12.dp),
        ) {
            Text(q, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            if (openFaqIdx == idx) {
                Spacer(Modifier.height(4.dp))
                Text(a, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
    }

    SettingsActionRow(
        title = "Graphics & Performance Optimizer",
        subtitle = "Adjust FPS target, glow effects & battery saver",
        icon = Icons.Filled.Speed,
        palette = palette,
        onClick = onOpenPerformanceSettings,
    )

    SettingsActionRow(
        title = "Contact Support",
        subtitle = "Send feedback or bug reports via email",
        icon = Icons.Filled.Email,
        palette = palette,
        onClick = {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:support@gamezoneapp.example")
                putExtra(Intent.EXTRA_SUBJECT, "GAME ZONE v$currentVersion Support Request")
                putExtra(Intent.EXTRA_TEXT, "App Version: v$currentVersion\nDescribe your question or issue below:\n\n")
            }
            runCatching { context.startActivity(Intent.createChooser(intent, "Contact GAME ZONE Support")) }
                .onFailure { onShowToast("No email app found. Support: support@gamezoneapp.example") }
        },
    )
}

@Composable
internal fun AboutGameZoneSectionContent(
    versionName: String,
    versionCode: Long,
    palette: SettingsThemePalette,
    onRateApp: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val context = LocalContext.current

    // Branded GAME ZONE Logo Card
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.trackBg.copy(alpha = 0.78f))
            .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.8.dp,
                    brush = Brush.linearGradient(listOf(palette.accent, palette.accentSecondary)),
                    shape = RoundedCornerShape(22.dp),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_game_zone_logo),
                contentDescription = "GAME ZONE Official Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = "GAME ZONE",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = palette.textPrimary,
        )
        Text(
            text = "GAME KA KHAJANA • v$versionName (Build $versionCode)",
            style = MaterialTheme.typography.labelMedium,
            color = palette.accent,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Developed by GAME ZONE Studio • All-in-One Offline Gaming & Brain Training Arena",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onRateApp,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFFFCA3A)),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("settings_rate_app_btn"),
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFCA3A), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Rate App", color = Color(0xFFFFCA3A), fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Play GAME ZONE – Game Ka Khajana!")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Check out GAME ZONE — 10 awesome puzzle, arcade, math, science & brain games in one fast Android app!",
                    )
                }
                runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share GAME ZONE")) }
                    .onFailure { onShowToast("Unable to open Share sheet.") }
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.accent),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("settings_share_app_btn"),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Share App", color = palette.accent, fontWeight = FontWeight.Bold)
        }
    }

    SettingsActionRow(
        title = "Official Website",
        subtitle = "Visit GAME ZONE releases & help portal",
        icon = Icons.Filled.Language,
        palette = palette,
        onClick = {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"))
                context.startActivity(intent)
            }.onFailure { onShowToast("Could not open browser.") }
        },
    )

    SettingsActionRow(
        title = "Verified Offline Architecture",
        subtitle = "100% private local saves • No hidden trackers",
        icon = Icons.Filled.VerifiedUser,
        palette = palette,
        onClick = { onShowToast("GAME ZONE v$versionName • Built with privacy & speed first.") },
    )

    Text(
        text = "© 2026 GAME ZONE. All rights reserved.",
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    )
}

internal const val PRIVACY_POLICY_TEXT = """
GAME ZONE Privacy Policy

1. Local-First Data Storage
Your profile details (name, username, date of birth, bio, cropped photo) and all game progress (levels, scores, XP, streaks, favorites) are stored locally in private app storage on your Android device.

2. Camera & Photo Picker
• Gallery selection uses the zero-permission Android Photo Picker so GAME ZONE only receives the single image you explicitly pick.
• Camera permission is requested only when you choose to take a new profile photo.

3. App Update Checks
Network access is used strictly when you manually tap Check for Updates or Download Update in the Update Center over HTTPS.

4. Your Control
You can edit your profile, clear temporary cache without affecting saves, or delete your local profile data at any time from Settings.
"""

internal const val TERMS_CONDITIONS_TEXT = """
GAME ZONE Terms & Conditions

1. Personal Use
GAME ZONE is provided as an interactive entertainment and educational gaming suite for personal, non-commercial use.

2. Saved Progress & Device Backups
Progress is stored privately on your device. Clearing temporary cache preserves saved data, while uninstalling the app or using Delete Account removes local profile data.

3. Software Updates
Updates are delivered only through Google Play or your verified HTTPS release server with checksum and digital signature verification.
"""

internal const val DATA_USAGE_TEXT = """
Data Usage Information

• Gameplay: 100% offline — 0 KB mobile data used during gameplay.
• Profile Photos: Stored locally as a compressed 512×512 JPEG inside private app storage.
• Update Center: Connects only when you tap Check for Updates or Download Update, strictly over HTTPS.
• Analytics & Trackers: Zero third-party ad trackers or background telemetry.
"""
