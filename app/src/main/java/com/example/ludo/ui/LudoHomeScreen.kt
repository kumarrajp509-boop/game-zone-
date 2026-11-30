package com.example.ludo.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ludo.LudoAppState
import com.example.ludo.model.AvatarCatalog
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

@Composable
fun LudoHomeScreen(
    appState: LudoAppState,
    onBackToHub: () -> Unit,
    onResumeMatch: () -> Unit,
    onOpenSheet: (LudoSheetKind) -> Unit,
) {
    BackHandler(onBack = onBackToHub)

    val profile = appState.profile
    val theme = profile.boardTheme
    val today = System.currentTimeMillis() / 86_400_000L
    val hasDailyReward = appState.dailyReward.canClaimToday(today)
    val avatarEmoji = AvatarCatalog.avatars.getOrNull(profile.avatarIndex)?.first ?: "👑"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.stageTop, SpaceBlack))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                // Top Bar: Back to Game Zone Hub + Profile Pill + Settings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("ludo_back_to_hub"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Game Zone Hub",
                            tint = PrismWhite,
                        )
                    }

                    // Profile & Coins Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, VictoryGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .clickable { onOpenSheet(LudoSheetKind.PROFILE) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("ludo_profile_pill"),
                    ) {
                        Text(avatarEmoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.playerName,
                                style = MaterialTheme.typography.titleSmall,
                                color = PrismWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "LV ${profile.level} • ${profile.xp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                        }
                        Text(
                            text = "${profile.coins} 🪙",
                            style = MaterialTheme.typography.labelLarge,
                            color = VictoryGold,
                        )
                    }

                    IconButton(
                        onClick = { onOpenSheet(LudoSheetKind.SETTINGS) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("ludo_home_settings"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Ludo Settings", tint = PrismWhite)
                    }
                }

                // Hero Banner: GAME KA KHAJANA – CLASSIC LUDO
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(VictoryGold, NeonCyan, NeonPurple)),
                            shape = RoundedCornerShape(26.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ludo_hero_banner_1795933428855),
                        contentDescription = "Game Ka Khajana Classic 3D Ludo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        SpaceBlack.copy(alpha = 0.42f),
                                        SpaceBlack.copy(alpha = 0.92f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "GAME KA KHAJANA",
                            style = MaterialTheme.typography.labelMedium,
                            color = VictoryGold,
                        )
                        Text(
                            text = "CLASSIC LUDO 3D",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PrismWhite,
                        )
                        Text(
                            text = "4-Tier AI • Pass & Play 2–4P • 3D Dice & Skins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSilver,
                        )
                    }
                }

                // Resume Saved Offline Match Banner (when an active match is saved)
                if (appState.savedMatch != null) {
                    Surface(
                        onClick = onResumeMatch,
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF10D978).copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, Color(0xFF10D978)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .testTag("ludo_resume_match_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Column {
                                Text("RESUME SAVED MATCH", style = MaterialTheme.typography.titleSmall, color = Color(0xFF7AF5B4))
                                Text(
                                    text = "${appState.savedMatch.activeSeats.size}P • ${appState.savedMatch.currentSeat?.name}'s turn",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PrismWhite,
                                )
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF7AF5B4), modifier = Modifier.size(28.dp))
                        }
                    }
                }

                // Primary Action Buttons
                Button(
                    onClick = { onOpenSheet(LudoSheetKind.OFFLINE_SETUP) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 58.dp)
                        .testTag("ludo_play_offline_button"),
                ) {
                    Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("PLAY OFFLINE VS COMPUTER", style = MaterialTheme.typography.labelLarge)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeModeCard(
                        title = "PLAY WITH FRIENDS",
                        subtitle = "2–4P Local Pass & Play",
                        icon = Icons.Filled.Group,
                        accent = NeonCyan,
                        onClick = { onOpenSheet(LudoSheetKind.FRIENDS_SETUP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_play_friends_button"),
                    )
                    HomeModeCard(
                        title = "PLAY ONLINE",
                        subtitle = "Cloud Sync Info",
                        icon = Icons.Filled.Public,
                        accent = NeonPurple,
                        onClick = { onOpenSheet(LudoSheetKind.ONLINE_INFO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_play_online_button"),
                    )
                }

                // Feature Dashboard Grid (Daily Rewards, Themes & Skins, Stats, Achievements, How To Play)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardTile(
                        title = "Daily Reward",
                        badge = if (hasDailyReward) "READY" else "CLAIMED",
                        icon = Icons.Filled.CardGiftcard,
                        accent = VictoryGold,
                        onClick = { onOpenSheet(LudoSheetKind.DAILY_REWARDS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_daily_rewards_tile"),
                    )
                    DashboardTile(
                        title = "Themes & Skins",
                        badge = profile.boardTheme.label,
                        icon = Icons.Filled.Palette,
                        accent = NeonCyan,
                        onClick = { onOpenSheet(LudoSheetKind.SKINS_STUDIO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_skins_tile"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardTile(
                        title = "Stats & History",
                        badge = "${profile.totalWins} Wins",
                        icon = Icons.Filled.BarChart,
                        accent = Color(0xFF10D978),
                        onClick = { onOpenSheet(LudoSheetKind.STATS_HISTORY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_stats_tile"),
                    )
                    DashboardTile(
                        title = "Achievements",
                        badge = "${appState.achievements.count { it.isUnlocked }}/${appState.achievements.size}",
                        icon = Icons.Filled.EmojiEvents,
                        accent = NeonPurple,
                        onClick = { onOpenSheet(LudoSheetKind.ACHIEVEMENTS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ludo_achievements_tile"),
                    )
                }

                Surface(
                    onClick = { onOpenSheet(LudoSheetKind.HOW_TO_PLAY) },
                    shape = RoundedCornerShape(16.dp),
                    color = GlassPanelSurface.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MistSilver.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("ludo_how_to_play_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("HOW TO PLAY & CLASSIC RULES", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun HomeModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = DeepObsidian.copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.58f)),
        modifier = modifier.defaultMinSize(minHeight = 92.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f)),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = PrismWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MistSilver, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DashboardTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = GlassPanelSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.defaultMinSize(minHeight = 76.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PrismWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(badge, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
