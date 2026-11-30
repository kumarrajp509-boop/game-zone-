package com.example.ludo.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludo.model.AchievementItem
import com.example.ludo.model.AudioGraphicsSettings
import com.example.ludo.model.AvatarCatalog
import com.example.ludo.model.BoardTheme
import com.example.ludo.model.DailyRewardState
import com.example.ludo.model.DiceSkin
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoDifficulty
import com.example.ludo.model.MatchHistoryRecord
import com.example.ludo.model.MatchSetupConfig
import com.example.ludo.model.PlayerProfile
import com.example.ludo.model.PlayerType
import com.example.ludo.model.TokenSkin
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassElevatedSurface
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

enum class LudoSheetKind {
    NONE,
    OFFLINE_SETUP,
    FRIENDS_SETUP,
    ONLINE_INFO,
    SKINS_STUDIO,
    PROFILE,
    DAILY_REWARDS,
    STATS_HISTORY,
    ACHIEVEMENTS,
    HOW_TO_PLAY,
    SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LudoSheetHost(
    sheetKind: LudoSheetKind,
    profile: PlayerProfile,
    dailyReward: DailyRewardState,
    history: List<MatchHistoryRecord>,
    achievements: List<AchievementItem>,
    settings: AudioGraphicsSettings,
    dailyClaimMessage: String?,
    onDismiss: () -> Unit,
    onStartMatch: (MatchSetupConfig) -> Unit,
    onOpenFriendsSetup: () -> Unit,
    onSelectTheme: (BoardTheme) -> Unit,
    onSelectDiceSkin: (DiceSkin) -> Unit,
    onSelectTokenSkin: (TokenSkin) -> Unit,
    onUpdateProfile: (String, Int) -> Unit,
    onClaimDailyReward: () -> Unit,
    onUpdateSettings: (AudioGraphicsSettings) -> Unit,
) {
    if (sheetKind == LudoSheetKind.NONE) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            when (sheetKind) {
                LudoSheetKind.OFFLINE_SETUP -> MatchSetupSheetContent(
                    defaultFriendsMode = false,
                    playerName = profile.playerName,
                    onLaunch = { cfg ->
                        onDismiss()
                        onStartMatch(cfg)
                    },
                )
                LudoSheetKind.FRIENDS_SETUP -> MatchSetupSheetContent(
                    defaultFriendsMode = true,
                    playerName = profile.playerName,
                    onLaunch = { cfg ->
                        onDismiss()
                        onStartMatch(cfg)
                    },
                )
                LudoSheetKind.ONLINE_INFO -> OnlineInfoSheetContent(
                    onPlayLocalFriends = onOpenFriendsSetup,
                    onClose = onDismiss,
                )
                LudoSheetKind.SKINS_STUDIO -> SkinsStudioSheetContent(
                    profile = profile,
                    onSelectTheme = onSelectTheme,
                    onSelectDiceSkin = onSelectDiceSkin,
                    onSelectTokenSkin = onSelectTokenSkin,
                    onDone = onDismiss,
                )
                LudoSheetKind.PROFILE -> ProfileSheetContent(
                    profile = profile,
                    onSave = { name, avatar ->
                        onUpdateProfile(name, avatar)
                        onDismiss()
                    },
                )
                LudoSheetKind.DAILY_REWARDS -> DailyRewardsSheetContent(
                    dailyReward = dailyReward,
                    claimMessage = dailyClaimMessage,
                    onClaim = onClaimDailyReward,
                    onClose = onDismiss,
                )
                LudoSheetKind.STATS_HISTORY -> StatsHistorySheetContent(
                    profile = profile,
                    history = history,
                    onClose = onDismiss,
                )
                LudoSheetKind.ACHIEVEMENTS -> AchievementsSheetContent(
                    achievements = achievements,
                    onClose = onDismiss,
                )
                LudoSheetKind.HOW_TO_PLAY -> HowToPlaySheetContent(onClose = onDismiss)
                LudoSheetKind.SETTINGS -> AudioGraphicsSheetContent(
                    settings = settings,
                    onUpdate = onUpdateSettings,
                    onClose = onDismiss,
                )
                LudoSheetKind.NONE -> Unit
            }
        }
    }
}

@Composable
private fun MatchSetupSheetContent(
    defaultFriendsMode: Boolean,
    playerName: String,
    onLaunch: (MatchSetupConfig) -> Unit,
) {
    var playerCount by remember { mutableIntStateOf(if (defaultFriendsMode) 2 else 4) }
    var difficulty by remember { mutableStateOf(LudoDifficulty.MEDIUM) }

    val seatTypes = remember(defaultFriendsMode) {
        mutableStateMapOf(
            LudoColor.RED to PlayerType.HUMAN,
            LudoColor.GREEN to if (defaultFriendsMode) PlayerType.HUMAN else PlayerType.COMPUTER,
            LudoColor.YELLOW to if (defaultFriendsMode) PlayerType.HUMAN else PlayerType.COMPUTER,
            LudoColor.BLUE to if (defaultFriendsMode) PlayerType.HUMAN else PlayerType.COMPUTER,
        )
    }

    val activeColors = when (playerCount) {
        2 -> listOf(LudoColor.RED, LudoColor.YELLOW)
        3 -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW)
        else -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = if (defaultFriendsMode) "PASS & PLAY WITH FRIENDS" else "OFFLINE MATCH SETUP",
            style = MaterialTheme.typography.headlineSmall,
            color = VictoryGold,
        )

        Text("PLAYERS", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(2, 3, 4).forEach { count ->
                ChoicePill(
                    label = "$count PLAYERS",
                    selected = playerCount == count,
                    accent = NeonCyan,
                    onClick = { playerCount = count },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("setup_players_$count"),
                )
            }
        }

        Text("SEAT CONFIGURATION (TAP TO TOGGLE HUMAN / AI)", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            activeColors.forEachIndexed { idx, color ->
                val type = seatTypes[color] ?: PlayerType.COMPUTER
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPanelSurface)
                        .border(1.dp, color.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable {
                            seatTypes[color] = if (type == PlayerType.HUMAN) PlayerType.COMPUTER else PlayerType.HUMAN
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(color.primaryColor),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (idx == 0 && type == PlayerType.HUMAN) "$playerName (${color.displayName})" else "${color.displayName} Seat",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrismWhite,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (type == PlayerType.HUMAN) Icons.Filled.Group else Icons.Filled.SmartToy,
                            contentDescription = null,
                            tint = if (type == PlayerType.HUMAN) NeonCyan else VictoryGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (type == PlayerType.HUMAN) "HUMAN" else "BOT AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (type == PlayerType.HUMAN) NeonCyan else VictoryGold,
                        )
                    }
                }
            }
        }

        val hasAnyAi = activeColors.any { seatTypes[it] == PlayerType.COMPUTER }
        if (hasAnyAi) {
            Text("COMPUTER AI DIFFICULTY", style = MaterialTheme.typography.labelMedium, color = MistSilver)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                LudoDifficulty.entries.forEach { diff ->
                    ChoicePill(
                        label = diff.label.uppercase(),
                        selected = difficulty == diff,
                        accent = VictoryGold,
                        onClick = { difficulty = diff },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setup_diff_${diff.name.lowercase()}"),
                    )
                }
            }
            Text(
                text = difficulty.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
            )
        }

        Button(
            onClick = {
                val names = mapOf(
                    LudoColor.RED to if (seatTypes[LudoColor.RED] == PlayerType.HUMAN) playerName else "Crimson AI",
                    LudoColor.GREEN to if (seatTypes[LudoColor.GREEN] == PlayerType.HUMAN) "Player 2" else "Nova AI",
                    LudoColor.YELLOW to if (seatTypes[LudoColor.YELLOW] == PlayerType.HUMAN) {
                        if (playerCount == 2) "Player 2" else "Player 3"
                    } else {
                        "Titan AI"
                    },
                    LudoColor.BLUE to if (seatTypes[LudoColor.BLUE] == PlayerType.HUMAN) "Player 4" else "Orion AI",
                )
                onLaunch(
                    MatchSetupConfig(
                        playerCount = playerCount,
                        seatTypes = seatTypes.toMap(),
                        seatNames = names,
                        difficulty = difficulty,
                    ),
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
                .testTag("launch_ludo_match_button"),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("START CLASSIC LUDO", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun OnlineInfoSheetContent(
    onPlayLocalFriends: () -> Unit,
    onClose: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("ONLINE MULTIPLAYER", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        }
        Text(
            text = "Real-time online rooms, private room codes, global matchmaking, and cloud leaderboards require Firebase Cloud Sync (which was skipped during setup).",
            style = MaterialTheme.typography.bodyLarge,
            color = PrismWhite,
        )
        Text(
            text = "Right now you can enjoy full 2, 3, or 4 player Offline AI matches and Local Pass & Play with friends on this device—with zero internet required.",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
        )
        Button(
            onClick = onPlayLocalFriends,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp),
        ) {
            Icon(Icons.Filled.Group, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("PLAY LOCAL PASS & PLAY (2-4P)", style = MaterialTheme.typography.labelLarge)
        }
        Surface(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            color = GlassPanelSurface,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                Text("CLOSE", style = MaterialTheme.typography.labelLarge, color = MistSilver)
            }
        }
    }
}

@Composable
private fun SkinsStudioSheetContent(
    profile: PlayerProfile,
    onSelectTheme: (BoardTheme) -> Unit,
    onSelectDiceSkin: (DiceSkin) -> Unit,
    onSelectTokenSkin: (TokenSkin) -> Unit,
    onDone: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("THEMES & SKINS STUDIO", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)

        Text("BOARD THEME", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BoardTheme.entries.take(2).forEach { theme ->
                ThemeCard(theme, profile.boardTheme == theme, { onSelectTheme(theme) }, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BoardTheme.entries.drop(2).forEach { theme ->
                ThemeCard(theme, profile.boardTheme == theme, { onSelectTheme(theme) }, Modifier.weight(1f))
            }
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        Text("3D DICE SKIN", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            DiceSkin.entries.forEach { skin ->
                ChoicePill(
                    label = skin.label,
                    selected = profile.diceSkin == skin,
                    accent = skin.rimColor,
                    onClick = { onSelectDiceSkin(skin) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        Text("TOKEN SKIN", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TokenSkin.entries.take(2).forEach { skin ->
                ChoicePill(skin.label, profile.tokenSkin == skin, NeonCyan, { onSelectTokenSkin(skin) }, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TokenSkin.entries.drop(2).forEach { skin ->
                ChoicePill(skin.label, profile.tokenSkin == skin, NeonPurple, { onSelectTokenSkin(skin) }, Modifier.weight(1f))
            }
        }

        Button(
            onClick = onDone,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("APPLY & CLOSE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ThemeCard(
    theme: BoardTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = theme.stageTop,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) VictoryGold else SlateDim.copy(alpha = 0.4f)),
        modifier = modifier.defaultMinSize(minHeight = 58.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(theme.frameInner)
                    .border(2.dp, theme.accentGold, CircleShape),
            )
            Text(
                text = theme.label,
                style = MaterialTheme.typography.labelMedium,
                color = PrismWhite,
            )
        }
    }
}

@Composable
private fun ProfileSheetContent(
    profile: PlayerProfile,
    onSave: (String, Int) -> Unit,
) {
    var nameInput by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    var selectedAvatar by remember(profile.avatarIndex) { mutableIntStateOf(profile.avatarIndex) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("PLAYER PROFILE", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(GlassPanelSurface)
                .padding(14.dp),
        ) {
            Column {
                Text("LEVEL ${profile.level}", style = MaterialTheme.typography.titleSmall, color = VictoryGold)
                Text("${profile.xpIntoLevel} / ${profile.xpPerLevel} XP to next level", style = MaterialTheme.typography.bodyMedium, color = MistSilver)
            }
            Text("${profile.coins} 🪙", style = MaterialTheme.typography.titleMedium, color = VictoryGold)
        }

        LinearProgressIndicator(
            progress = { profile.xpIntoLevel.toFloat() / profile.xpPerLevel.toFloat() },
            color = VictoryGold,
            trackColor = GlassElevatedSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
        )

        OutlinedTextField(
            value = nameInput,
            onValueChange = { if (it.length <= 18) nameInput = it },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("CHOOSE AVATAR", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AvatarCatalog.avatars.take(4).forEachIndexed { idx, (emoji, _) ->
                AvatarBadge(emoji, selectedAvatar == idx, { selectedAvatar = idx }, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AvatarCatalog.avatars.drop(4).forEachIndexed { offset, (emoji, _) ->
                val idx = offset + 4
                AvatarBadge(emoji, selectedAvatar == idx, { selectedAvatar = idx }, Modifier.weight(1f))
            }
        }

        Button(
            onClick = { onSave(nameInput, selectedAvatar) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp),
        ) {
            Text("SAVE PROFILE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AvatarBadge(
    emoji: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) VictoryGold.copy(alpha = 0.22f) else GlassPanelSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) VictoryGold else SlateDim.copy(alpha = 0.35f)),
        modifier = modifier.defaultMinSize(minHeight = 54.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
            Text(emoji, fontSize = 24.sp)
        }
    }
}

@Composable
private fun DailyRewardsSheetContent(
    dailyReward: DailyRewardState,
    claimMessage: String?,
    onClaim: () -> Unit,
    onClose: () -> Unit,
) {
    val today = System.currentTimeMillis() / 86_400_000L
    val canClaim = dailyReward.canClaimToday(today)
    val rewards = listOf(100, 150, 200, 250, 350, 500, 1000)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("DAILY KHAJANA REWARDS", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        }

        if (claimMessage != null) {
            Text(claimMessage, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            rewards.take(4).forEachIndexed { idx, coins ->
                DayRewardTile(idx + 1, coins, idx < dailyReward.streakDay, idx == dailyReward.streakDay && canClaim, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            rewards.drop(4).forEachIndexed { offset, coins ->
                val idx = offset + 4
                DayRewardTile(idx + 1, coins, idx < dailyReward.streakDay, idx == dailyReward.streakDay && canClaim, Modifier.weight(1f))
            }
        }

        Button(
            onClick = if (canClaim) onClaim else onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (canClaim) VictoryGold else GlassElevatedSurface,
                contentColor = if (canClaim) SpaceBlack else PrismWhite,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("claim_daily_reward_button"),
        ) {
            Text(
                text = if (canClaim) "CLAIM DAY ${dailyReward.streakDay + 1} REWARD" else "COME BACK TOMORROW",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun DayRewardTile(
    day: Int,
    coins: Int,
    claimed: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isToday -> VictoryGold.copy(alpha = 0.24f)
                    claimed -> NeonCyan.copy(alpha = 0.14f)
                    else -> GlassPanelSurface
                },
            )
            .border(
                width = if (isToday) 1.8.dp else 1.dp,
                color = if (isToday) VictoryGold else SlateDim.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp),
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Text("DAY $day", style = MaterialTheme.typography.labelSmall, color = MistSilver)
        Spacer(modifier = Modifier.height(4.dp))
        Text(if (claimed) "✓" else "🪙", fontSize = 18.sp, color = if (claimed) NeonCyan else VictoryGold)
        Text("+$coins", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
    }
}

@Composable
private fun StatsHistorySheetContent(
    profile: PlayerProfile,
    history: List<MatchHistoryRecord>,
    onClose: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("STATISTICS & MATCH HISTORY", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MiniStatBox("MATCHES", profile.totalMatches.toString(), NeonCyan, Modifier.weight(1f))
            MiniStatBox("WINS", profile.totalWins.toString(), VictoryGold, Modifier.weight(1f))
            MiniStatBox("WIN RATE", "${profile.winRatePercent}%", NeonPurple, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MiniStatBox("CAPTURES", profile.totalCaptures.toString(), Color(0xFFFF3B5C), Modifier.weight(1f))
            MiniStatBox("6s ROLLED", profile.totalSixes.toString(), Color(0xFF10D978), Modifier.weight(1f))
            MiniStatBox("LEVEL", "LV ${profile.level}", VictoryGold, Modifier.weight(1f))
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))
        Text("RECENT MATCHES", style = MaterialTheme.typography.labelMedium, color = MistSilver)

        if (history.isEmpty()) {
            Text(
                text = "No completed matches yet. Play a Classic Ludo match to record your victories and stats here!",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
            )
        } else {
            history.take(8).forEach { rec ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPanelSurface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(rec.winnerColor.primaryColor),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${rec.winnerName} Won (${rec.playerCount}P)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = PrismWhite,
                            )
                            Text(
                                text = "${rec.difficulty.label} • ${rec.totalTurns} turns • ${rec.totalCaptures} captures",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSilver,
                            )
                        }
                    }
                    Text(
                        text = if (rec.humanWon) "WIN" else "AI",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (rec.humanWon) VictoryGold else MistSilver,
                    )
                }
            }
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("CLOSE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun MiniStatBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlassPanelSurface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
        Text(value, style = MaterialTheme.typography.titleMedium, color = accent)
    }
}

@Composable
private fun AchievementsSheetContent(
    achievements: List<AchievementItem>,
    onClose: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ACHIEVEMENTS", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        achievements.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface)
                    .border(
                        1.dp,
                        if (item.isUnlocked) VictoryGold.copy(alpha = 0.7f) else SlateDim.copy(alpha = 0.25f),
                        RoundedCornerShape(14.dp),
                    )
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (item.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (item.isUnlocked) VictoryGold else SlateDim,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                        Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MistSilver)
                    }
                }
                Text(
                    text = "${item.progress.coerceAtMost(item.target)}/${item.target}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.isUnlocked) VictoryGold else NeonCyan,
                )
            }
        }
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("DONE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HowToPlaySheetContent(onClose: () -> Unit) {
    val rules = listOf(
        "1. Launch on a 6" to "Roll a 6 on the 3D dice to bring any token out of your colored Home Yard onto your glowing Start square.",
        "2. Bonus Turns" to "Rolling a 6, capturing an opponent's token, or landing a token inside the center Home Crown grants an extra roll! Rolling three 6s in a row forfeits the turn.",
        "3. Safe Star Zones" to "The 4 colored Start squares and 4 golden Star squares protect tokens from being captured.",
        "4. Capturing Opponents" to "Land on an opponent's token on any non-safe square to blast it back to their base.",
        "5. Exact Roll to Win" to "Travel clockwise around the 52-square outer track into your colored Home Stretch. You need an exact dice roll to enter the Center Crown. First player to get all 4 tokens Home wins!",
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("HOW TO PLAY CLASSIC LUDO", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        rules.forEach { (heading, body) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface)
                    .padding(12.dp),
            ) {
                Text(heading, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                Spacer(modifier = Modifier.height(4.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = PrismWhite)
            }
        }
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("GOT IT!", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AudioGraphicsSheetContent(
    settings: AudioGraphicsSettings,
    onUpdate: (AudioGraphicsSettings) -> Unit,
    onClose: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("SOUND & GRAPHICS SETTINGS", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Mute All Audio", style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                Text("Silence dice, hops, captures, and music", style = MaterialTheme.typography.bodyMedium, color = MistSilver)
            }
            Switch(
                checked = settings.isMuted,
                onCheckedChange = { onUpdate(settings.copy(isMuted = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = NeonCyan),
            )
        }

        Column {
            Text("SFX Volume (${(settings.sfxVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = MistSilver)
            Slider(
                value = settings.sfxVolume,
                onValueChange = { onUpdate(settings.copy(sfxVolume = it, isMuted = false)) },
                colors = SliderDefaults.colors(thumbColor = VictoryGold, activeTrackColor = VictoryGold),
            )
        }

        Column {
            Text("Music Volume (${(settings.musicVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = MistSilver)
            Slider(
                value = settings.musicVolume,
                onValueChange = { onUpdate(settings.copy(musicVolume = it, isMuted = false)) },
                colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple),
            )
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("3D High Graphics Mode", style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                Text("Turn off for 2D Lite fallback on low-end Android phones", style = MaterialTheme.typography.bodyMedium, color = MistSilver)
            }
            Switch(
                checked = settings.highGraphics3D,
                onCheckedChange = { onUpdate(settings.copy(highGraphics3D = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = VictoryGold),
            )
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("DONE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.24f) else GlassPanelSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else SlateDim.copy(alpha = 0.35f)),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) PrismWhite else MistSilver,
                maxLines = 1,
            )
        }
    }
}
