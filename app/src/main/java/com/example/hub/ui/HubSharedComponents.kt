package com.example.hub.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.arrowpuzzle.ui.ArrowHubHeroArt
import com.example.brickblast.ui.BrickBlastHubHeroArt
import com.example.hub.HubGameCardModel
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubRewardToast
import com.example.hub.HubTab
import com.example.ludo.model.AvatarCatalog
import com.example.performance.LocalPerformanceSettings
import com.example.cubemaster.ui.CubeMasterHubHeroArt
import com.example.puzzle2048.ui.Puzzle2048HubHeroArt
import com.example.sciencemaster.ui.ScienceHubHeroArt
import com.example.settings.ui.ProfileAvatarView
import com.example.periodictable.ui.PeriodicMasterHubHeroArt
import com.example.scienceclass8.ui.ScienceClass8HubHeroArt
import com.example.scienceclass9.ui.ScienceClass9HubHeroArt
import com.example.squaremaster.ui.SquareMasterHubHeroArt
import com.example.vocabmaster.ui.VocabMasterHubHeroArt
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

object HubPalette {
    val DeepBlack = Color(0xFF070912)
    val MidnightSurface = Color(0xFF0E1428)
    val GlassCard = Color(0xCC111936)
    val GlassCardElevated = Color(0xE6151F42)
    val BorderCyan = Color(0xFF28C8FF)
    val BorderPurple = Color(0xFFB14CFF)
    val BorderBlue = Color(0xFF3A7BFF)
    val Gold = Color(0xFFFFC933)
    val GoldDeep = Color(0xFFFF9800)
    val PlayGreen = Color(0xFF1CE04D)
    val PlayGreenDeep = Color(0xFF00A83E)
    val CrimsonBadge = Color(0xFFFF3358)
    val TextPrimary = Color(0xFFF6F9FF)
    val TextSecondary = Color(0xFF9FB0D6)
    val TrackDark = Color(0xFF1C2545)
}

@Composable
fun GameThumbnailArt(
    gameId: HubGameId,
    modifier: Modifier = Modifier,
) {
    when (gameId) {
        HubGameId.SCIENCE_CLASS_9 -> ScienceClass9HubHeroArt(modifier = modifier)
        HubGameId.SCIENCE_CLASS_8 -> ScienceClass8HubHeroArt(modifier = modifier)
        HubGameId.PERIODIC_TABLE_MASTER -> PeriodicMasterHubHeroArt(modifier = modifier)
        HubGameId.PUZZLE_2048 -> Puzzle2048HubHeroArt(modifier = modifier)
        HubGameId.VOCABULARY_MASTER -> VocabMasterHubHeroArt(modifier = modifier)
        HubGameId.CUBE_MASTER -> CubeMasterHubHeroArt(modifier = modifier)
        HubGameId.SQUARE_MASTER -> SquareMasterHubHeroArt(modifier = modifier)
        HubGameId.SCIENCE_MASTER -> ScienceHubHeroArt(modifier = modifier)
        HubGameId.BRICK_BLAST -> BrickBlastHubHeroArt(modifier = modifier)
        HubGameId.ARROW_PUZZLE -> ArrowHubHeroArt(modifier = modifier)
        HubGameId.MIND_NINJA -> Image(
            painter = painterResource(id = R.drawable.img_mind_ninja_banner_1796001112792),
            contentDescription = gameId.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        HubGameId.MATH_MASTER -> Image(
            painter = painterResource(id = R.drawable.img_math_master_banner),
            contentDescription = gameId.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        HubGameId.CLASSIC_LUDO -> Image(
            painter = painterResource(id = R.drawable.img_ludo_hero_banner_1795933428855),
            contentDescription = gameId.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        HubGameId.HOLO_TIC_TAC_TOE -> Image(
            painter = painterResource(id = R.drawable.img_hologrid_icon_1795932505975),
            contentDescription = gameId.title,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

@Composable
fun HubTopHeader(
    avatarIndex: Int,
    customPhotoPath: String = "",
    photoVersion: Long = 0L,
    playerLevel: Int,
    xpInLevel: Int,
    totalCoins: Int,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val perf = LocalPerformanceSettings.current

    val coinScale = if (perf.enableAmbientBackgroundAnim) {
        val infinite = rememberInfiniteTransition(label = "coinPulse")
        val s by infinite.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "coinScaleVal",
        )
        s
    } else {
        1f
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        // Row 1: Crowned Game Controller Logo + GAME ZONE / GAME KA KHAJANA + Avatar + Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF040714))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(HubPalette.Gold, HubPalette.BorderCyan)),
                            shape = RoundedCornerShape(14.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_game_zone_logo),
                        contentDescription = "GAME ZONE Official Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "GAME ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                            ),
                            color = HubPalette.TextPrimary,
                        )
                        Text(
                            text = "ZONE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                            ),
                            color = HubPalette.Gold,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(1.5.dp)
                                .background(HubPalette.Gold),
                        )
                        Text(
                            text = "GAME KA KHAJANA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp,
                            ),
                            color = HubPalette.TextPrimary.copy(alpha = 0.9f),
                        )
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(1.5.dp)
                                .background(HubPalette.Gold),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileAvatarView(
                    customPhotoPath = customPhotoPath,
                    photoVersion = photoVersion,
                    avatarIndex = avatarIndex,
                    size = 48.dp,
                    borderColor = HubPalette.BorderCyan,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenProfile)
                        .testTag("hub_header_avatar_button"),
                )

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HubPalette.GlassCardElevated)
                        .border(1.2.dp, HubPalette.BorderBlue.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .testTag("hub_performance_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings & Profile Control Center",
                        tint = HubPalette.TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Row 2: Player Level + XP Progress Pill | Animated Coin Balance + Green '+' Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Level + XP Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(HubPalette.GlassCard)
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(HubPalette.BorderPurple, HubPalette.BorderBlue)),
                        shape = RoundedCornerShape(20.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF5324A8), Color(0xFF281966))),
                        )
                        .border(1.dp, HubPalette.BorderPurple.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = HubPalette.Gold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Lv. $playerLevel",
                        style = MaterialTheme.typography.labelMedium,
                        color = HubPalette.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$xpInLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = HubPalette.Gold,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = " / ${HubMetricsCalculator.XP_PER_LEVEL} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = HubPalette.TextSecondary,
                        )
                    }
                    val xpFraction = (xpInLevel.toFloat() / HubMetricsCalculator.XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(HubPalette.TrackDark),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpFraction.coerceAtLeast(if (xpInLevel > 0) 0.06f else 0f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(HubPalette.GoldDeep, HubPalette.Gold)),
                                ),
                        )
                    }
                }
            }

            // Coin Balance Pill with animated coin icon + green '+' CTA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(HubPalette.GlassCard)
                    .border(
                        width = 1.dp,
                        color = HubPalette.BorderBlue.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(20.dp),
                    )
                    .clickable(onClick = onOpenRewards)
                    .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                    .testTag("hub_coin_balance_pill"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .scale(coinScale)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(HubPalette.Gold, HubPalette.GoldDeep)))
                        .border(1.dp, Color(0xFFFFF3B0), CircleShape),
                ) {
                    Text(
                        text = "$",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4A2500),
                    )
                }

                Text(
                    text = formatCompactNumber(totalCoins),
                    style = MaterialTheme.typography.labelLarge,
                    color = HubPalette.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(HubPalette.PlayGreen, HubPalette.PlayGreenDeep)),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Collect Daily Coins",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CompactGameGridCard(
    model: HubGameCardModel,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.7f),
        label = "cardScale_${model.id.name}",
    )

    val borderBrush = Brush.linearGradient(
        listOf(
            model.id.accentColor.copy(alpha = 0.85f),
            HubPalette.BorderBlue.copy(alpha = 0.55f),
            model.id.accentColor.copy(alpha = 0.45f),
        ),
    )

    Surface(
        onClick = onPlay,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = HubPalette.MidnightSurface,
        border = BorderStroke(1.3.dp, borderBrush),
        shadowElevation = 6.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("hub_game_card_${model.id.name.lowercase()}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Artwork Thumbnail Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp),
            ) {
                GameThumbnailArt(
                    gameId = model.id,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, HubPalette.MidnightSurface.copy(alpha = 0.92f)),
                            ),
                        ),
                )

                // Top-left promo ribbon badge (NEW / TOP GAME / HOT / POPULAR)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(topStart = 16.dp, bottomEnd = 12.dp))
                        .background(model.id.badgeColor)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = model.id.promoBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color.White,
                    )
                }

                // Top-right Level Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(HubPalette.DeepBlack.copy(alpha = 0.78f))
                        .border(0.8.dp, HubPalette.BorderCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = model.levelBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = HubPalette.TextPrimary,
                        maxLines = 1,
                    )
                }

                // Bottom-right Favorite heart icon
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(HubPalette.DeepBlack.copy(alpha = 0.62f))
                        .clickable(onClick = onToggleFavorite)
                        .testTag("hub_fav_${model.id.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = if (model.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (model.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (model.isFavorite) HubPalette.CrimsonBadge else HubPalette.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Card Info + Progress + Vibrant Green PLAY NOW Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    text = model.id.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    color = HubPalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = model.id.shortDescription,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                    color = HubPalette.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )

                // Progress indicator + real %
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(HubPalette.TrackDark),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((model.progressPercent / 100f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(model.id.accentColor, HubPalette.PlayGreen),
                                    ),
                                ),
                        )
                    }
                    Text(
                        text = "${model.progressPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = HubPalette.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                // Green PLAY NOW CTA (exact match to reference!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(HubPalette.PlayGreenDeep, HubPalette.PlayGreen, HubPalette.PlayGreenDeep),
                            ),
                        )
                        .border(1.dp, Color(0xFF9BFFB2).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .padding(vertical = 6.dp)
                        .testTag("hub_play_${model.id.name.lowercase()}_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = model.ctaLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.4.sp,
                            ),
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HubBottomNavBar(
    activeTab: HubTab,
    unclaimedRewardCount: Int,
    onSelectTab: (HubTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xF50A0F24),
        border = BorderStroke(1.dp, HubPalette.BorderBlue.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            HubTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val icon: ImageVector = when (tab) {
                    HubTab.HOME -> Icons.Filled.Home
                    HubTab.EXPLORE -> Icons.Filled.Explore
                    HubTab.REWARDS -> Icons.Filled.CardGiftcard
                    HubTab.LEADERBOARD -> Icons.Filled.EmojiEvents
                    HubTab.PROFILE -> Icons.Filled.Person
                }
                val itemColor = if (isSelected) HubPalette.Gold else HubPalette.TextSecondary

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    listOf(
                                        HubPalette.BorderPurple.copy(alpha = 0.38f),
                                        HubPalette.Gold.copy(alpha = 0.14f),
                                    ),
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) HubPalette.Gold.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 5.dp)
                        .testTag("hub_nav_${tab.name.lowercase()}"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = itemColor,
                                modifier = Modifier.size(22.dp),
                            )
                            if (tab == HubTab.REWARDS && unclaimedRewardCount > 0) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(HubPalette.CrimsonBadge),
                                ) {
                                    Text(
                                        text = unclaimedRewardCount.coerceAtMost(9).toString(),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = itemColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardCelebrationOverlay(
    toast: HubRewardToast?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(2600L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(220)),
        modifier = modifier,
    ) {
        if (toast != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xF2121A3B),
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(HubPalette.Gold, HubPalette.BorderCyan))),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (toast.isCelebration) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val colors = listOf(HubPalette.Gold, HubPalette.BorderCyan, HubPalette.PlayGreen, HubPalette.BorderPurple)
                                for (i in 0 until 12) {
                                    val angle = (i * 30.0) * Math.PI / 180.0
                                    val cx = size.width * (0.12f + (i % 6) * 0.15f)
                                    val cy = size.height * (0.25f + ((i * 37) % 50) / 100f)
                                    drawCircle(
                                        color = colors[i % colors.size].copy(alpha = 0.35f),
                                        radius = 4f + (i % 3) * 1.5f,
                                        center = Offset(cx + cos(angle).toFloat() * 6f, cy + sin(angle).toFloat() * 4f),
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = toast.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HubPalette.Gold,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Added to your Game Zone balance!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HubPalette.TextSecondary,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (toast.coinsEarned > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(HubPalette.Gold.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text("+${toast.coinsEarned} 🪙", color = HubPalette.Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (toast.xpEarned > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(HubPalette.BorderCyan.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text("+${toast.xpEarned} XP", color = HubPalette.BorderCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HubLoadingSkeleton(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "skeletonShimmer")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(listOf(HubPalette.BorderCyan, HubPalette.BorderPurple)),
                    shape = RoundedCornerShape(20.dp),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_game_zone_logo),
                contentDescription = "Loading GAME ZONE",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = "Loading GAME ZONE • GAME KA KHAJANA",
            style = MaterialTheme.typography.labelMedium,
            color = HubPalette.TextSecondary,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(HubPalette.GlassCard.copy(alpha = alpha)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(HubPalette.GlassCard.copy(alpha = alpha)),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(HubPalette.GlassCard.copy(alpha = alpha)),
                )
            }
        }
    }
}

fun formatCompactNumber(value: Int): String = when {
    value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
    value >= 10_000 -> String.format("%.1fK", value / 1_000f)
    else -> "%,d".format(value)
}
