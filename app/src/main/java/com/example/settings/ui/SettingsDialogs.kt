package com.example.settings.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.settings.model.AgeCalculator
import com.example.settings.model.ProfileGender
import com.example.settings.model.UserProfileData

@Composable
internal fun EditProfileModalDialog(
    palette: SettingsThemePalette,
    profile: UserProfileData,
    onSave: (
        fullName: String,
        username: String,
        dobYear: Int,
        dobMonth: Int,
        dobDay: Int,
        gender: ProfileGender,
        bio: String,
        avatarIndex: Int,
    ) -> Unit,
    onOpenPhotoStudio: () -> Unit,
    onDismiss: () -> Unit,
) {
    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var username by remember(profile) { mutableStateOf(profile.username) }
    var dobYearText by remember(profile) { mutableStateOf(if (profile.dobYear > 0) profile.dobYear.toString() else "") }
    var dobMonthText by remember(profile) { mutableStateOf(if (profile.dobMonth > 0) profile.dobMonth.toString() else "") }
    var dobDayText by remember(profile) { mutableStateOf(if (profile.dobDay > 0) profile.dobDay.toString() else "") }
    var selectedGender by remember(profile) { mutableStateOf(profile.gender) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    val avatarIdx by remember(profile) { mutableIntStateOf(profile.avatarIndex) }

    val parsedYear = dobYearText.toIntOrNull() ?: 0
    val parsedMonth = dobMonthText.toIntOrNull() ?: 0
    val parsedDay = dobDayText.toIntOrNull() ?: 0
    val liveAge = remember(parsedYear, parsedMonth, parsedDay) {
        AgeCalculator.calculateAge(parsedYear, parsedMonth, parsedDay)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.borderSubtle,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.textSecondary,
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.cardElevated,
            border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Edit My Profile",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textPrimary)
                    }
                }

                // Avatar Preview + Change Photo shortcut
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ProfileAvatarView(
                        customPhotoPath = profile.customPhotoPath,
                        photoVersion = profile.photoVersion,
                        avatarIndex = profile.avatarIndex,
                        size = 64.dp,
                        borderColor = palette.accent,
                    )
                    OutlinedButton(
                        onClick = onOpenPhotoStudio,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.accent),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Text("Change Photo / Avatar", color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(36) },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_fullname_input"),
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '.' }.take(24) },
                    label = { Text("Username") },
                    prefix = { Text("@", color = palette.accent) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_username_input"),
                )

                // Date of Birth -> Auto-calculated Age
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Date of Birth", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (liveAge != null) "Auto Age: $liveAge years" else "Enter YYYY / MM / DD",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (liveAge != null) Color(0xFF2EE58D) else palette.textSecondary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = dobYearText,
                            onValueChange = { dobYearText = it.filter(Char::isDigit).take(4) },
                            label = { Text("YYYY") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("settings_dob_year_input"),
                        )
                        OutlinedTextField(
                            value = dobMonthText,
                            onValueChange = { dobMonthText = it.filter(Char::isDigit).take(2) },
                            label = { Text("MM") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_dob_month_input"),
                        )
                        OutlinedTextField(
                            value = dobDayText,
                            onValueChange = { dobDayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("DD") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_dob_day_input"),
                        )
                    }
                }

                // Gender (optional)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Gender (Optional)", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ProfileGender.entries, key = { it.name }) { g ->
                            val picked = selectedGender == g
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (picked) palette.accent.copy(alpha = 0.24f) else palette.trackBg)
                                    .border(1.dp, if (picked) palette.accent else palette.borderSubtle, RoundedCornerShape(10.dp))
                                    .clickable { selectedGender = g }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = g.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (picked) palette.accent else palette.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Bio / About Me
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(160) },
                    label = { Text("Bio / About Me (${bio.length}/160)") },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_bio_input"),
                )

                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = {
                        val validDob = liveAge != null
                        onSave(
                            fullName,
                            username,
                            if (validDob) parsedYear else 0,
                            if (validDob) parsedMonth else 0,
                            if (validDob) parsedDay else 0,
                            selectedGender,
                            bio,
                            avatarIdx,
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("settings_save_profile_changes_btn"),
                ) {
                    Text("SAVE CHANGES", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
internal fun PrivacyPinSetupDialog(
    palette: SettingsThemePalette,
    currentlyEnabled: Boolean,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = {
            Text(
                text = if (currentlyEnabled) "Manage App Privacy Lock" else "Set 4-Digit Privacy PIN",
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Stored locally as a salted SHA-256 hash — your PIN is never stored or displayed in plain text.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { pin1 = it.filter(Char::isDigit).take(4); errorText = null },
                    label = { Text("Enter 4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { pin2 = it.filter(Char::isDigit).take(4); errorText = null },
                    label = { Text("Confirm 4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorText != null) {
                    Text(errorText!!, color = Color(0xFFFF4B6E), style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin1.length != 4 -> errorText = "PIN must be 4 digits."
                        pin1 != pin2 -> errorText = "PINs do not match."
                        else -> {
                            onEnablePin(pin1)
                            onDismiss()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
            ) {
                Text("Save PIN", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            Row {
                if (currentlyEnabled) {
                    TextButton(
                        onClick = {
                            onDisablePin()
                            onDismiss()
                        },
                    ) {
                        Text("Disable Lock", color = Color(0xFFFF4B6E))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        },
    )
}

@Composable
internal fun DeleteAccountConfirmDialog(
    palette: SettingsThemePalette,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text("Delete Local Profile?", color = Color(0xFFFF4B6E), fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "This permanently removes your custom profile name, photo, bio, and privacy lock settings from this device. Type DELETE below to confirm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it.uppercase().take(10) },
                    label = { Text("Type DELETE") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_delete_confirm_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmDelete()
                    onDismiss()
                },
                enabled = confirmText == "DELETE",
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4B6E), contentColor = Color.White),
            ) {
                Text("Delete Profile", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        },
    )
}

@Composable
internal fun InfoDocumentDialog(
    palette: SettingsThemePalette,
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text(title, color = palette.accent, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(body, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = palette.accent, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
internal fun PermissionsManagerDialog(
    palette: SettingsThemePalette,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val cameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text("Permissions Manager", color = palette.accent, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionRow("Camera (Profile Photo)", if (cameraGranted) "Granted" else "Not Granted", cameraGranted, palette)
                PermissionRow("Notifications", if (notifGranted) "Allowed" else "Off", notifGranted, palette)
                PermissionRow("Gallery Photo Picker", "Zero-Permission Private Picker", true, palette)
                PermissionRow("Vibration / Haptics", "Install-time Normal Permission", true, palette)
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null),
                            )
                            context.startActivity(intent)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Open Android System Settings", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = palette.textPrimary)
            }
        },
    )
}

@Composable
private fun PermissionRow(
    name: String,
    status: String,
    granted: Boolean,
    palette: SettingsThemePalette,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.trackBg)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(name, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = if (granted) Color(0xFF2EE58D) else Color(0xFFFFCA3A),
            fontWeight = FontWeight.Bold,
        )
    }
}
