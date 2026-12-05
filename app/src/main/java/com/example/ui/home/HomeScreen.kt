package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.game.CarStyle
import com.example.game.DifficultyPreset
import com.example.game.GameMode
import com.example.game.LaunchBoost
import com.example.game.MysteryRewardType
import com.example.game.RaceZone
import com.example.ui.theme.SkyDriftPalette

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    onStartRace: () -> Unit,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectDifficulty: (DifficultyPreset) -> Unit,
    onSelectZone: (RaceZone) -> Unit,
    onOpenGarage: () -> Unit,
    onOpenMysteryVault: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenSpinWheel: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleTilt: () -> Unit
) {
    val ext = SkyDriftPalette.extended
    val equippedCar = CarStyle.fromId(profile.selectedCarId)
    val selectedMode = GameMode.fromId(profile.selectedGameModeId)
    val selectedDifficulty = DifficultyPreset.fromId(profile.selectedDifficultyId)
    val selectedZone = RaceZone.fromId(profile.selectedZoneId)
    val discoveredTypes = profile.giftDiscoveryCounts.count { it.value > 0 }
    val claimableCount = profile.claimableRewardCount
    val wheelBadgeCount = (if (profile.isFreeDailySpinReady) 1 else 0) + profile.bonusSpinTokens

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_skydrift_1796488940556),
            contentDescription = stringResource(R.string.cd_hero_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xAA080D1F),
                            0.25f to Color(0x36090E21),
                            0.46f to Color(0xC2090E21),
                            0.74f to Color(0xF5090E21),
                            1.0f to Color(0xFF090E21)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Stars + Quick Toggles (Tilt, Music, SFX)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ext.surfaceGlass,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = ext.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${profile.totalStars}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.gold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickToggleCircle(
                        icon = Icons.Filled.ScreenRotation,
                        active = profile.tiltSteeringEnabled,
                        activeColor = ext.emerald,
                        contentDescription = stringResource(
                            if (profile.tiltSteeringEnabled) R.string.action_tilt_on
                            else R.string.action_tilt_off
                        ),
                        onClick = onToggleTilt,
                        testTag = "home_tilt_toggle"
                    )
                    QuickToggleCircle(
                        icon = if (profile.musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        active = profile.musicEnabled,
                        activeColor = ext.magenta,
                        contentDescription = stringResource(
                            if (profile.musicEnabled) R.string.action_music_on
                            else R.string.action_music_off
                        ),
                        onClick = onToggleMusic,
                        testTag = "home_music_toggle"
                    )
                    QuickToggleCircle(
                        icon = if (profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                        else Icons.AutoMirrored.Filled.VolumeOff,
                        active = profile.soundEnabled,
                        activeColor = ext.cyan,
                        contentDescription = stringResource(
                            if (profile.soundEnabled) R.string.action_sound_on
                            else R.string.action_sound_off
                        ),
                        onClick = onToggleSound,
                        testTag = "home_sound_toggle"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.labelMedium,
                color = ext.cyan,
                textAlign = TextAlign.Center
            )

            // Active Spin Wheel Launch Boost pill if queued
            if (profile.pendingLaunchBoost != LaunchBoost.NONE) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = profile.pendingLaunchBoost.accentColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, profile.pendingLaunchBoost.accentColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = profile.pendingLaunchBoost.accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "NEXT RACE BOOST: ${profile.pendingLaunchBoost.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            // Middle scrollable configuration deck (prevents clipping on compact screens)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Bottom
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                // Game Mode Selector Row
                SectionHeaderRow(
                    icon = Icons.Filled.Flag,
                    label = stringResource(R.string.label_game_mode),
                    tint = selectedMode.accentColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val active = mode == selectedMode
                        Surface(
                            onClick = { onSelectGameMode(mode) },
                            color = if (active) mode.accentColor.copy(alpha = 0.24f) else ext.surfaceGlass,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) mode.accentColor else ext.surfaceBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mode_chip_${mode.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else ext.textMuted,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = when (mode) {
                                        GameMode.ENDLESS -> "Zones"
                                        GameMode.TIME_ATTACK -> "60s Blitz"
                                        GameMode.BOSS_RUSH -> "3 Bosses"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mode.accentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Difficulty Selector Row
                SectionHeaderRow(
                    icon = Icons.Filled.Speed,
                    label = stringResource(R.string.label_difficulty),
                    tint = selectedDifficulty.accentColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyPreset.entries.forEach { preset ->
                        val active = preset == selectedDifficulty
                        val multText = "${preset.scoreMultiplier}×"
                        Surface(
                            onClick = { onSelectDifficulty(preset) },
                            color = if (active) preset.accentColor.copy(alpha = 0.22f) else ext.surfaceGlass,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) preset.accentColor else ext.surfaceBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("difficulty_chip_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else ext.textMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = multText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = preset.accentColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Track Zone Selector Strip
                SectionHeaderRow(
                    icon = Icons.Filled.Public,
                    label = stringResource(R.string.label_starting_zone),
                    tint = selectedZone.accentColor
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RaceZone.entries.forEach { zone ->
                        val active = zone == selectedZone
                        Surface(
                            onClick = { onSelectZone(zone) },
                            color = if (active) zone.accentColor.copy(alpha = 0.22f) else ext.surfaceGlass,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) zone.accentColor else ext.surfaceBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("zone_chip_${zone.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = zone.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else ext.textMuted
                                )
                                Text(
                                    text = zone.weatherLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = zone.accentColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Compact Mode Record & Gifts Bar
                val recordLabel = when (selectedMode) {
                    GameMode.ENDLESS -> stringResource(R.string.label_best_score)
                    GameMode.TIME_ATTACK -> "BEST 60S"
                    GameMode.BOSS_RUSH -> "RUSH WINS"
                }
                val recordValue = when (selectedMode) {
                    GameMode.ENDLESS -> profile.bestScore.toString()
                    GameMode.TIME_ATTACK -> profile.bestTimeAttackScore.toString()
                    GameMode.BOSS_RUSH -> "${profile.bossRushWins}"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeStatCard(
                        icon = Icons.Filled.EmojiEvents,
                        label = recordLabel,
                        value = recordValue,
                        accent = ext.gold,
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatCard(
                        icon = Icons.Filled.CardGiftcard,
                        label = stringResource(R.string.label_gifts_found),
                        value = "${profile.totalGiftsOpened}",
                        accent = ext.magenta,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Primary RACE NOW CTA
            Button(
                onClick = onStartRace,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("race_now_button"),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(ext.coral, Color(0xFFFF8C42))
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.action_race_now)} • ${selectedMode.label.uppercase()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Hub Tiles: Garage, Missions, Spin Wheel, Mystery Vault
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeHubButton(
                    icon = Icons.Filled.DirectionsCar,
                    title = stringResource(R.string.action_garage),
                    subtitle = equippedCar.displayName.substringBefore(" "),
                    accent = ext.cyan,
                    badgeCount = 0,
                    onClick = onOpenGarage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_garage_button")
                )
                HomeHubButton(
                    icon = Icons.Filled.MilitaryTech,
                    title = stringResource(R.string.action_missions),
                    subtitle = if (claimableCount > 0) "Claim!" else "Daily",
                    accent = ext.emerald,
                    badgeCount = claimableCount,
                    onClick = onOpenMissions,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_missions_button")
                )
                HomeHubButton(
                    icon = Icons.Filled.Casino,
                    title = stringResource(R.string.action_spin_wheel),
                    subtitle = if (profile.isFreeDailySpinReady) "FREE!" else "${profile.bonusSpinTokens} Tkn",
                    accent = ext.magenta,
                    badgeCount = wheelBadgeCount,
                    onClick = onOpenSpinWheel,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_wheel_button")
                )
                HomeHubButton(
                    icon = Icons.Filled.CardGiftcard,
                    title = stringResource(R.string.action_mystery_vault),
                    subtitle = "$discoveredTypes/${MysteryRewardType.entries.size}",
                    accent = ext.gold,
                    badgeCount = 0,
                    onClick = onOpenMysteryVault,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_mystery_vault_button")
                )
            }
        }
    }
}

@Composable
private fun QuickToggleCircle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = SkyDriftPalette.extended
    Surface(
        color = if (active) activeColor.copy(alpha = 0.20f) else ext.surfaceGlass,
        shape = CircleShape,
        border = BorderStroke(1.dp, if (active) activeColor.copy(alpha = 0.75f) else ext.surfaceBorder)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeColor else ext.textMuted,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    val ext = SkyDriftPalette.extended
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.textMuted
        )
    }
}

@Composable
private fun HomeStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val ext = SkyDriftPalette.extended
    Surface(
        color = ext.surfaceGlass,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.surfaceBorder.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            Column {
                Text(text = value, style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
            }
        }
    }
}

@Composable
private fun HomeHubButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SkyDriftPalette.extended
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            color = ext.surfaceGlass,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1
                )
            }
        }

        if (badgeCount > 0) {
            Surface(
                color = ext.coral,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeCount.coerceAtMost(9).toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
