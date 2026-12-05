package com.example.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BossInterceptorState
import com.example.game.GameMode
import com.example.game.MysteryRevealBanner
import com.example.game.MysteryRewardType
import com.example.game.RacePhase
import com.example.game.RaceWorldState
import com.example.game.ZoneTransitionBanner
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.SkyDriftPalette
import kotlin.math.abs

@Composable
fun RaceScreen(
    state: RaceWorldState,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    tiltEnabled: Boolean,
    onStepFrame: (Float) -> Unit,
    onSteerDelta: (Float) -> Unit,
    onDoubleTapScreen: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleTilt: () -> Unit,
    onRestart: () -> Unit,
    onNavigateHome: () -> Unit
) {
    BackHandler {
        if (state.phase == RacePhase.PLAYING) {
            onTogglePause()
        } else {
            onNavigateHome()
        }
    }

    LaunchedEffect(state.phase) {
        if (state.phase == RacePhase.PLAYING) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSec = (frameNanos - lastNanos) / 1_000_000_000f
                        onStepFrame(dtSec)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val density = LocalDensity.current
    val tapSlopPx = with(density) { 26.dp.toPx() }
    var lastCanvasWidth by remember { mutableFloatStateOf(1080f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onSizeChanged { size: IntSize ->
                lastCanvasWidth = size.width.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(Unit) {
                var lastTapUpTimeMs = 0L
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var lastX = down.position.x
                    var totalMove = 0f

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                            ?: break

                        if (!change.pressed) {
                            if (totalMove < tapSlopPx) {
                                val now = System.currentTimeMillis()
                                if (now - lastTapUpTimeMs in 1L..340L) {
                                    lastTapUpTimeMs = 0L
                                    onDoubleTapScreen()
                                } else {
                                    lastTapUpTimeMs = now
                                }
                            }
                            break
                        } else {
                            val dx = change.position.x - lastX
                            val dy = change.position.y - down.position.y
                            totalMove += abs(dx) + abs(dy) * 0.15f
                            if (abs(dx) > 0.5f) {
                                val roadPixelSpan = (lastCanvasWidth * 0.42f).coerceAtLeast(120f)
                                onSteerDelta(dx / roadPixelSpan)
                            }
                            lastX = change.position.x
                        }
                    }
                }
            }
            .testTag("race_playfield")
    ) {
        RaceCanvas(state = state, modifier = Modifier.fillMaxSize())

        TopRaceHud(
            state = state,
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            onTogglePause = onTogglePause,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        // Stacked Dynamic Event Banners
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 80.dp, start = 16.dp, end = 16.dp)
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (state.gameMode == GameMode.TIME_ATTACK && state.phase == RacePhase.PLAYING) {
                TimeAttackTimerPill(secondsLeft = state.timeAttackRemainingSec)
            }

            AnimatedVisibility(
                visible = state.activeBoss != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut()
            ) {
                state.activeBoss?.let { BossInterceptorBar(boss = it) }
            }

            AnimatedVisibility(
                visible = state.zoneBanner != null && state.activeBoss == null,
                enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.9f),
                exit = fadeOut(tween(220))
            ) {
                state.zoneBanner?.let { ZoneArrivalPill(banner = it) }
            }

            AnimatedVisibility(
                visible = state.activeRevealBanner != null,
                enter = slideInVertically(
                    initialOffsetY = { -it / 2 },
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f)
                ) + fadeIn(tween(140)) + scaleIn(initialScale = 0.88f),
                exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(tween(220))
            ) {
                state.activeRevealBanner?.let { banner ->
                    MysteryGiftRevealCard(banner = banner)
                }
            }

            ActivePowerUpRow(state = state, tiltEnabled = tiltEnabled)
        }

        SkyFlightBottomHud(
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )

        AnimatedVisibility(
            visible = state.phase == RacePhase.PAUSED,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            PauseOverlay(
                tiltEnabled = tiltEnabled,
                musicEnabled = musicEnabled,
                onToggleTilt = onToggleTilt,
                onToggleMusic = onToggleMusic,
                onResume = onTogglePause,
                onRestart = onRestart,
                onHome = onNavigateHome
            )
        }

        AnimatedVisibility(
            visible = state.phase == RacePhase.GAME_OVER || state.phase == RacePhase.VICTORY,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(150))
        ) {
            RaceOverOverlay(
                state = state,
                onRestart = onRestart,
                onHome = onNavigateHome
            )
        }
    }
}

@Composable
private fun TimeAttackTimerPill(secondsLeft: Float) {
    val ext = SkyDriftPalette.extended
    val urgent = secondsLeft < 10f
    val color = if (urgent) DangerCrimson else ext.gold
    Surface(
        color = Color(0xE6111833),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.5.dp, color),
        modifier = Modifier.testTag("time_attack_timer")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Filled.Timer, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                text = "${"%.1f".format(secondsLeft)}s",
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "• RINGS +3s",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textMuted
            )
        }
    }
}

@Composable
private fun BossInterceptorBar(boss: BossInterceptorState) {
    val accent = boss.type.primaryColor
    val stageTag = if (boss.rushStage > 0) "STAGE ${boss.rushStage}/3 • " else ""
    Surface(
        color = Color(0xE61B0D24),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, accent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boss_hud_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Column {
                    Text(
                        text = "$stageTag${boss.type.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Text(
                        text = "${boss.type.subtitle} • ${"%.0f".format(boss.remainingSec)}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(boss.maxCores) { idx ->
                    val intact = idx < boss.coresRemaining
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(if (intact) accent else Color(0xFF3A2431))
                            .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoneArrivalPill(banner: ZoneTransitionBanner) {
    Surface(
        color = Color(0xD90E1630),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, banner.zone.accentColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Filled.Public, contentDescription = null, tint = banner.zone.accentColor, modifier = Modifier.size(16.dp))
            Text(
                text = "${banner.zone.displayName.uppercase()} • ${banner.zone.weatherLabel.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = banner.zone.accentColor
            )
        }
    }
}

@Composable
private fun TopRaceHud(
    state: RaceWorldState,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SkyDriftPalette.extended
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = ext.surfaceGlass,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ext.surfaceBorder.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${state.distanceMeters}m • ${state.difficulty.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = state.difficulty.accentColor
                        )
                        if (state.powerUps.doubleScoreTimer > 0f) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "2×", style = MaterialTheme.typography.labelSmall, color = ext.emerald, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text(text = state.score.toString(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Speed, contentDescription = null, tint = ext.cyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "${state.speedKmh}", style = MaterialTheme.typography.titleSmall, color = ext.cyan)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = ext.gold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "${state.starsCollected}", style = MaterialTheme.typography.labelMedium, color = ext.gold)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(color = ext.surfaceGlass, shape = CircleShape, border = BorderStroke(1.dp, ext.surfaceBorder.copy(alpha = 0.8f))) {
                IconButton(onClick = onToggleMusic, modifier = Modifier.size(48.dp).testTag("hud_music_toggle")) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        contentDescription = stringResource(if (musicEnabled) R.string.action_music_on else R.string.action_music_off),
                        tint = if (musicEnabled) ext.magenta else ext.textMuted
                    )
                }
            }
            Surface(color = ext.surfaceGlass, shape = CircleShape, border = BorderStroke(1.dp, ext.surfaceBorder.copy(alpha = 0.8f))) {
                IconButton(onClick = onToggleSound, modifier = Modifier.size(48.dp).testTag("hud_sound_toggle")) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(if (soundEnabled) R.string.action_sound_on else R.string.action_sound_off),
                        tint = if (soundEnabled) ext.cyan else ext.textMuted
                    )
                }
            }
            Surface(color = ext.surfaceGlass, shape = CircleShape, border = BorderStroke(1.dp, ext.surfaceBorder.copy(alpha = 0.8f))) {
                IconButton(onClick = onTogglePause, modifier = Modifier.size(48.dp).testTag("hud_pause_button")) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.action_pause),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MysteryGiftRevealCard(banner: MysteryRevealBanner) {
    val ext = SkyDriftPalette.extended
    val allRewards = MysteryRewardType.entries
    val displayedReward = if (banner.isShuffling) {
        val idx = ((banner.elapsedSec * 24f).toInt()) % allRewards.size
        allRewards[idx]
    } else {
        banner.reward
    }

    val accent = if (banner.isShuffling) ext.gold else displayedReward.accentColor

    Surface(
        color = Color(0xEB101733),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, accent),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mystery_reveal_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.5.dp, accent, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = rewardIcon(displayedReward), contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = banner.tier.label, style = MaterialTheme.typography.labelSmall, color = ext.gold)
                    if (!banner.isShuffling) {
                        Text(
                            text = "• ${displayedReward.rarity.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = displayedReward.rarity.badgeColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Text(
                    text = if (banner.isShuffling) "OPENING MYSTERY..." else displayedReward.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                if (!banner.isShuffling) {
                    Text(text = displayedReward.description, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 2)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivePowerUpRow(state: RaceWorldState, tiltEnabled: Boolean) {
    val ext = SkyDriftPalette.extended
    val p = state.powerUps
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (tiltEnabled) {
            PowerUpChip(label = "TILT ON", icon = Icons.Filled.ScreenRotation, color = ext.cyan)
        }
        if (state.mysteryComboCount > 0 && state.mysteryComboTimer > 0f) {
            PowerUpChip(
                label = "GIFT ${state.mysteryComboCount}× • ${"%.0f".format(state.mysteryComboTimer)}s",
                icon = Icons.Filled.LocalFireDepartment,
                color = ext.gold
            )
        }
        if (p.hasShield) PowerUpChip(label = "SHIELD", icon = Icons.Filled.Shield, color = ext.cyan)
        if (p.nitroTimer > 0f) PowerUpChip(label = "NITRO ${"%.1f".format(p.nitroTimer)}s", icon = Icons.Filled.Bolt, color = ext.coral)
        if (p.magnetTimer > 0f) PowerUpChip(label = "MAGNET ${"%.1f".format(p.magnetTimer)}s", icon = Icons.Filled.AutoAwesome, color = ext.magenta)
        if (p.doubleScoreTimer > 0f) PowerUpChip(label = "2× SCORE ${"%.1f".format(p.doubleScoreTimer)}s", icon = Icons.Filled.Star, color = ext.emerald)
        if (p.slowMoTimer > 0f) PowerUpChip(label = "SLOW-MO ${"%.1f".format(p.slowMoTimer)}s", icon = Icons.Filled.Timer, color = ext.violet)
    }
}

@Composable
private fun PowerUpChip(label: String, icon: ImageVector, color: Color) {
    Surface(color = Color(0xCC111833), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, color.copy(alpha = 0.85f))) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun SkyFlightBottomHud(state: RaceWorldState, modifier: Modifier = Modifier) {
    val ext = SkyDriftPalette.extended
    val readyToFly = state.skyFuel >= 0.18f
    val pulseTransition = rememberInfiniteTransition(label = "flight_prompt")
    val promptAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(680), repeatMode = RepeatMode.Reverse),
        label = "prompt_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.isFlying || readyToFly) {
            val pillColor = if (state.isFlying) ext.cyan else ext.gold
            Surface(
                color = Color(0xD90E1630),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, pillColor.copy(alpha = promptAlpha)),
                modifier = Modifier.alpha(if (state.isFlying) 1f else promptAlpha)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (state.isFlying) Icons.Filled.FlightTakeoff else Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = pillColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(
                            if (state.isFlying) R.string.hint_double_tap_land else R.string.hint_double_tap_fly
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = pillColor
                    )
                }
            }
        }

        Surface(
            color = ext.surfaceGlass,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (state.isFlying) ext.cyan else ext.surfaceBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Filled.FlightTakeoff,
                            contentDescription = null,
                            tint = if (state.isFlying) ext.cyan else ext.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.label_sky_fuel)} • ${state.currentZone.displayName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${(state.skyFuel * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.isFlying) ext.cyan else ext.gold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1F2B52))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.skyFuel.coerceIn(0f, 1f))
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (state.isFlying) listOf(ext.cyan, ext.magenta)
                                    else listOf(ext.coral, ext.gold, ext.cyan)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    tiltEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleTilt: () -> Unit,
    onToggleMusic: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    val ext = SkyDriftPalette.extended
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB070B19)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, ext.surfaceBorder),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = stringResource(R.string.label_paused), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = stringResource(R.string.hint_drag_to_steer), style = MaterialTheme.typography.bodySmall, color = ext.textMuted, textAlign = TextAlign.Center)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onToggleTilt,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pause_tilt_toggle"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (tiltEnabled) ext.cyan else ext.surfaceBorder)
                    ) {
                        Icon(Icons.Filled.ScreenRotation, contentDescription = null, tint = if (tiltEnabled) ext.cyan else ext.textMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (tiltEnabled) "TILT ON" else "TILT OFF", style = MaterialTheme.typography.labelSmall, color = if (tiltEnabled) ext.cyan else ext.textMuted)
                    }
                    OutlinedButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pause_music_toggle"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (musicEnabled) ext.magenta else ext.surfaceBorder)
                    ) {
                        Icon(if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff, contentDescription = null, tint = if (musicEnabled) ext.magenta else ext.textMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (musicEnabled) "MUSIC ON" else "MUSIC OFF", style = MaterialTheme.typography.labelSmall, color = if (musicEnabled) ext.magenta else ext.textMuted)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pause_resume_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.coral)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_restart_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.cyan)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = ext.cyan)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.labelLarge, color = ext.cyan)
                }
                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.surfaceBorder)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = ext.textMuted)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_home), style = MaterialTheme.typography.labelLarge, color = ext.textMuted)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RaceOverOverlay(
    state: RaceWorldState,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    val ext = SkyDriftPalette.extended
    val isVictory = state.phase == RacePhase.VICTORY
    val headline = when {
        isVictory -> stringResource(R.string.label_boss_rush_victory)
        state.gameMode == GameMode.TIME_ATTACK && state.timeAttackRemainingSec <= 0f -> stringResource(R.string.label_time_up)
        else -> stringResource(R.string.label_race_over)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC060916)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.5.dp, if (isVictory || state.isNewBest) ext.gold else ext.surfaceBorder),
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isVictory) {
                    Icon(imageVector = Icons.Filled.EmojiEvents, contentDescription = null, tint = ext.gold, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                } else if (state.isNewBest) {
                    Surface(color = ext.gold.copy(alpha = 0.18f), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, ext.gold)) {
                        Text(
                            text = stringResource(R.string.label_new_best),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.gold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(text = headline, style = MaterialTheme.typography.headlineMedium, color = if (isVictory) ext.gold else MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = state.score.toString(), style = MaterialTheme.typography.displayMedium, color = ext.gold)

                if (state.bossesDefeated > 0 || isVictory) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isVictory) "+2 BONUS WHEEL TOKENS EARNED!" else "+1 BONUS WHEEL TOKEN EARNED!",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.emerald
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryStatTile(label = stringResource(R.string.label_distance), value = "${state.distanceMeters}m", accent = ext.cyan, modifier = Modifier.weight(1f))
                    SummaryStatTile(label = stringResource(R.string.label_sky_time), value = "${"%.1f".format(state.skyFlightSeconds)}s", accent = ext.magenta, modifier = Modifier.weight(1f))
                    SummaryStatTile(label = stringResource(R.string.label_bosses_beaten), value = "${state.bossesDefeated}", accent = DangerCrimson, modifier = Modifier.weight(1f))
                    SummaryStatTile(label = stringResource(R.string.label_stars), value = "+${state.starsCollected}", accent = ext.gold, modifier = Modifier.weight(1f))
                }

                if (state.giftsCollectedThisRun.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${stringResource(R.string.label_gifts_collected_run)} (${state.giftsCollectedThisRun.size}) • MAX ${state.maxComboThisRun}×",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.giftsCollectedThisRun.distinct().forEach { reward ->
                            val count = state.giftsCollectedThisRun.count { it == reward }
                            Surface(
                                color = reward.accentColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, reward.accentColor.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = if (count > 1) "${reward.shortLabel} ×$count" else reward.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = reward.accentColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("gameover_restart_button"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.coral)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("gameover_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.surfaceBorder)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = ext.textMuted)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_home), style = MaterialTheme.typography.labelLarge, color = ext.textMuted)
                }
            }
        }
    }
}

@Composable
private fun SummaryStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

fun rewardIcon(reward: MysteryRewardType): ImageVector = when (reward) {
    MysteryRewardType.SKY_WINGS_OVERDRIVE -> Icons.Filled.FlightTakeoff
    MysteryRewardType.PLASMA_SHIELD -> Icons.Filled.Shield
    MysteryRewardType.MEGA_NITRO -> Icons.Filled.Bolt
    MysteryRewardType.STAR_MAGNET -> Icons.Filled.AutoAwesome
    MysteryRewardType.DOUBLE_SCORE -> Icons.Filled.Star
    MysteryRewardType.CHRONOS_SLOW -> Icons.Filled.Timer
    MysteryRewardType.CELESTIAL_JACKPOT -> Icons.Filled.CardGiftcard
}
