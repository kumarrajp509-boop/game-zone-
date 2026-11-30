package com.example.performance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceSettingsSheet(
    visible: Boolean,
    settings: PerformanceSettings,
    deviceProfile: DeviceHardwareProfile,
    onDismiss: () -> Unit,
    onUpdateSettings: ((PerformanceSettings) -> PerformanceSettings) -> Unit,
    onApplyRecommended: () -> Unit,
) {
    if (!visible) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Speed, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("SMART GRAPHICS & PERFORMANCE", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                    Text("Adaptive speed engine for all Game Zone games", style = MaterialTheme.typography.bodySmall, color = MistSilver)
                }
            }

            // Detected Hardware & Auto Recommendation Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GlassPanelSurface.copy(alpha = 0.82f),
                border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(NeonCyan, Color(0xFF10D978)))),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = Color(0xFF10D978), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(deviceProfile.tierLabel, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF10D978).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFF10D978), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text("${deviceProfile.cpuCores} CORES", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7B7))
                        }
                    }
                    Text(
                        "Recommended for your phone: ${deviceProfile.recommendedQuality.title} (${deviceProfile.recommendedQuality.targetFpsLabel})",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                    )
                    Button(
                        onClick = onApplyRecommended,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10D978), contentColor = SpaceBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("perf_apply_recommended_button"),
                    ) {
                        Text("AUTO-OPTIMIZE FOR THIS DEVICE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 3 Graphics Mode Selector: Low / Medium / High
            Text("GRAPHICS QUALITY", style = MaterialTheme.typography.labelMedium, color = MistSilver)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                GraphicsQuality.entries.forEach { mode ->
                    val selected = settings.graphicsQuality == mode && !settings.batterySaverMode
                    val accent = when (mode) {
                        GraphicsQuality.LOW -> Color(0xFF10D978)
                        GraphicsQuality.MEDIUM -> NeonCyan
                        GraphicsQuality.HIGH -> Color(0xFFE040FB)
                    }
                    Surface(
                        onClick = {
                            onUpdateSettings {
                                it.copy(graphicsQuality = mode, batterySaverMode = false)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.22f) else GlassPanelSurface.copy(alpha = 0.7f),
                        border = BorderStroke(1.5.dp, if (selected) accent else Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 62.dp)
                            .testTag("perf_graphics_${mode.name.lowercase()}"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        ) {
                            Text(mode.shortLabel, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else PrismWhite)
                            Text(mode.targetFpsLabel, style = MaterialTheme.typography.labelSmall, color = MistSilver)
                        }
                    }
                }
            }
            Text(
                settings.effectiveQuality.description,
                style = MaterialTheme.typography.bodySmall,
                color = MistSilver,
            )

            // Switches: Battery Saver, Sound, Vibration, Reduce Animations
            PerfToggleRow(
                title = "Battery Saver Mode",
                subtitle = "Caps FPS (~33 FPS), disables heavy halos & parallax to cut heat",
                checked = settings.batterySaverMode,
                accent = VictoryGold,
                testTag = "perf_toggle_battery_saver",
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(batterySaverMode = enabled) } },
            )
            PerfToggleRow(
                title = "Master Sound (All Games)",
                subtitle = "Turn game sound effects & ambient music ON or OFF globally",
                checked = settings.soundEnabled,
                accent = NeonCyan,
                testTag = "perf_toggle_sound",
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } },
            )
            PerfToggleRow(
                title = "Vibration Feedback",
                subtitle = "Haptic feedback on hits, captures, explosions & wins",
                checked = settings.vibrationEnabled,
                accent = NeonCyan,
                testTag = "perf_toggle_vibration",
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } },
            )
            PerfToggleRow(
                title = "Reduce Animations",
                subtitle = "Disables screen shake, ambient drifting nebula & extra particles",
                checked = settings.reduceAnimations,
                accent = Color(0xFF10D978),
                testTag = "perf_toggle_reduce_animations",
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(reduceAnimations = enabled) } },
            )

            // Active Runtime Telemetry Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpaceBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.BatterySaver, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Active Budget: ${settings.effectiveQuality.targetFpsLabel} • Max ${settings.maxParticles} Particles",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrismWhite,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PerfToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = GlassPanelSurface.copy(alpha = 0.68f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSilver)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = accent),
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}
