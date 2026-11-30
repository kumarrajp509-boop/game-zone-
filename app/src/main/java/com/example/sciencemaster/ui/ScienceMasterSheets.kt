package com.example.sciencemaster.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sciencemaster.model.ScienceAchievement
import com.example.sciencemaster.model.ScienceMasterProfile
import com.example.sciencemaster.model.ScienceMasterSettings
import com.example.sciencemaster.model.ScienceSubject
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.VictoryGold
import kotlin.math.roundToInt

enum class ScienceSheetKind {
    NONE,
    ACHIEVEMENTS,
    SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScienceMasterSheetHost(
    sheetKind: ScienceSheetKind,
    profile: ScienceMasterProfile,
    settings: ScienceMasterSettings,
    achievements: List<ScienceAchievement>,
    onDismiss: () -> Unit,
    onUpdateSettings: ((ScienceMasterSettings) -> ScienceMasterSettings) -> Unit,
) {
    if (sheetKind == ScienceSheetKind.NONE) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
    ) {
        when (sheetKind) {
            ScienceSheetKind.ACHIEVEMENTS -> ScienceAchievementsSheetContent(
                profile = profile,
                achievements = achievements,
            )

            ScienceSheetKind.SETTINGS -> ScienceSettingsSheetContent(
                settings = settings,
                onUpdateSettings = onUpdateSettings,
            )

            ScienceSheetKind.NONE -> Unit
        }
    }
}

@Composable
private fun ScienceAchievementsSheetContent(
    profile: ScienceMasterProfile,
    achievements: List<ScienceAchievement>,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "🏆 उपलब्धियाँ एवं विषय आँकड़े",
                    style = MaterialTheme.typography.titleLarge,
                    color = VictoryGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "रैंक: ${profile.rankTitleHi} • कुल स्कोर: ${profile.totalScore} • सटीकता: ${profile.accuracyPercent}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSilver,
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GlassPanelSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Text(
                        text = "विषय-वार सही उत्तर",
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismWhite,
                    )
                    SubjectStatBar(ScienceSubject.PHYSICS, profile.physicsCorrect)
                    SubjectStatBar(ScienceSubject.CHEMISTRY, profile.chemistryCorrect)
                    SubjectStatBar(ScienceSubject.BIOLOGY, profile.biologyCorrect)
                }
            }
        }

        items(achievements, key = { it.id }) { badge ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (badge.unlocked) {
                    VictoryGold.copy(alpha = 0.14f)
                } else {
                    GlassPanelSurface.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (badge.unlocked) VictoryGold.copy(alpha = 0.7f) else MistSilver.copy(alpha = 0.2f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (badge.unlocked) VictoryGold.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.06f),
                            ),
                    ) {
                        Text(text = badge.emoji, fontSize = 22.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge.titleHi,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (badge.unlocked) VictoryGold else PrismWhite,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = badge.descriptionHi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSilver,
                        )
                    }
                    Text(
                        text = if (badge.unlocked) "✓ पूर्ण" else badge.progressText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (badge.unlocked) Color(0xFF3DFF9C) else NeonCyan,
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SubjectStatBar(subject: ScienceSubject, correctCount: Int) {
    val progress = (correctCount.toFloat() / 1500f).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "${subject.emoji} ${subject.hindiName}",
                style = MaterialTheme.typography.labelMedium,
                color = subject.accentColor,
            )
            Text(
                text = "$correctCount सही",
                style = MaterialTheme.typography.labelMedium,
                color = PrismWhite,
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceAtLeast(if (correctCount > 0) 0.03f else 0f) },
            color = subject.accentColor,
            trackColor = Color.White.copy(alpha = 0.1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
    }
}

@Composable
private fun ScienceSettingsSheetContent(
    settings: ScienceMasterSettings,
    onUpdateSettings: ((ScienceMasterSettings) -> ScienceMasterSettings) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = "⚙️ विज्ञान मास्टर सेटिंग्स",
            style = MaterialTheme.typography.titleLarge,
            color = NeonCyan,
            fontWeight = FontWeight.Bold,
        )

        SettingToggleRow(
            title = "ध्वनि प्रभाव (Sound Effects)",
            subtitle = "सही/गलत उत्तर और टाइमर टिक की ध्वनि",
            checked = settings.soundEnabled,
            testTag = "science_setting_sound",
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } },
        )

        SettingToggleRow(
            title = "वाइब्रेशन फ़ीडबैक (Vibration)",
            subtitle = "उत्तर चुनने और चेतावनी पर हल्का कंपन",
            checked = settings.vibrationEnabled,
            testTag = "science_setting_vibration",
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } },
        )

        SettingToggleRow(
            title = "समाधान के बाद स्वतः अगला प्रश्न",
            subtitle = "हिंदी व्याख्या दिखाने के बाद अपने आप आगे बढ़ें",
            checked = settings.autoAdvanceAfterSolution,
            testTag = "science_setting_auto_advance",
            onCheckedChange = { enabled -> onUpdateSettings { it.copy(autoAdvanceAfterSolution = enabled) } },
        )

        if (settings.autoAdvanceAfterSolution) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GlassPanelSurface.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "समाधान पढ़ने का समय",
                            style = MaterialTheme.typography.titleSmall,
                            color = PrismWhite,
                        )
                        Text(
                            text = "${settings.autoAdvanceDelaySec} सेकंड",
                            style = MaterialTheme.typography.labelLarge,
                            color = VictoryGold,
                        )
                    }
                    Slider(
                        value = settings.autoAdvanceDelaySec.toFloat(),
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(autoAdvanceDelaySec = v.roundToInt().coerceIn(2, 8)) }
                        },
                        valueRange = 2f..8f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassPanelSurface.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSilver)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepObsidian,
                    checkedTrackColor = NeonCyan,
                ),
            )
        }
    }
}
