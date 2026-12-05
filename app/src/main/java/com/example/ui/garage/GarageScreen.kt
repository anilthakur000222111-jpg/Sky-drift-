package com.example.ui.garage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.game.CarCosmetics
import com.example.game.CarStatType
import com.example.game.CarStyle
import com.example.game.CarUpgradeLevels
import com.example.game.DecalPattern
import com.example.game.PaintFinish
import com.example.game.UnderglowColor
import com.example.ui.game.drawCarBodyDetailed
import com.example.ui.theme.SkyDriftPalette

@Composable
fun GarageScreen(
    profile: PlayerProfile,
    onSelectOrUnlockCar: (CarStyle) -> Unit,
    onUpgradeCarStat: (String, CarStatType) -> Unit,
    onUpdateCarCosmetics: (String, PaintFinish?, DecalPattern?, UnderglowColor?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = SkyDriftPalette.extended

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1229), Color(0xFF131B3A), Color(0xFF090E21))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("garage_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_garage),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = ext.surfaceGlass,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = ext.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${profile.totalStars}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.gold
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.label_garage_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(CarStyle.entries, key = { it.id }) { car ->
                    val unlocked = car.id in profile.unlockedCarIds
                    val equipped = car.id == profile.selectedCarId
                    val canAffordUnlock = profile.totalStars >= car.costStars
                    val upgrades = profile.upgradesFor(car.id)
                    val cosmetics = profile.cosmeticsFor(car.id)

                    GarageCarCard(
                        car = car,
                        upgrades = upgrades,
                        cosmetics = cosmetics,
                        totalStars = profile.totalStars,
                        unlocked = unlocked,
                        equipped = equipped,
                        canAffordUnlock = canAffordUnlock,
                        onSelectOrUnlock = { onSelectOrUnlockCar(car) },
                        onUpgradeStat = { stat -> onUpgradeCarStat(car.id, stat) },
                        onUpdateCosmetics = { paint, decal, underglow ->
                            onUpdateCarCosmetics(car.id, paint, decal, underglow)
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun GarageCarCard(
    car: CarStyle,
    upgrades: CarUpgradeLevels,
    cosmetics: CarCosmetics,
    totalStars: Int,
    unlocked: Boolean,
    equipped: Boolean,
    canAffordUnlock: Boolean,
    onSelectOrUnlock: () -> Unit,
    onUpgradeStat: (CarStatType) -> Unit,
    onUpdateCosmetics: (PaintFinish?, DecalPattern?, UnderglowColor?) -> Unit
) {
    val ext = SkyDriftPalette.extended
    var activeTab by rememberSaveable(car.id) { mutableIntStateOf(0) } // 0 = TUNE, 1 = STYLE
    val borderColor = when {
        equipped -> car.wingColor
        unlocked -> ext.surfaceBorder
        else -> Color(0xFF232E54)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (equipped) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garage_car_${car.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = Color(0xFF0A1024),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        (cosmetics.underglow.color ?: car.wingColor).copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.size(96.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val w = size.width * 0.30f
                        val h = size.height * 0.56f

                        val glowTint = cosmetics.underglow.color ?: car.wingColor
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowTint.copy(alpha = 0.36f), Color.Transparent),
                                center = c,
                                radius = size.width * 0.48f
                            ),
                            radius = size.width * 0.48f,
                            center = c
                        )

                        cosmetics.underglow.color?.let { glowColor ->
                            drawOval(
                                color = glowColor.copy(alpha = 0.42f),
                                topLeft = Offset(c.x - w * 0.80f, c.y - h * 0.58f),
                                size = Size(w * 1.60f, h * 1.16f)
                            )
                        }

                        val wingSpan = w * 1.15f
                        val leftWing = Path().apply {
                            moveTo(c.x - w * 0.32f, c.y - h * 0.10f)
                            lineTo(c.x - w * 0.42f - wingSpan, c.y + h * 0.14f)
                            lineTo(c.x - w * 0.38f - wingSpan * 0.80f, c.y + h * 0.28f)
                            lineTo(c.x - w * 0.28f, c.y + h * 0.14f)
                            close()
                        }
                        val rightWing = Path().apply {
                            moveTo(c.x + w * 0.32f, c.y - h * 0.10f)
                            lineTo(c.x + w * 0.42f + wingSpan, c.y + h * 0.14f)
                            lineTo(c.x + w * 0.38f + wingSpan * 0.80f, c.y + h * 0.28f)
                            lineTo(c.x + w * 0.28f, c.y + h * 0.14f)
                            close()
                        }
                        drawPath(leftWing, color = car.wingColor.copy(alpha = 0.30f))
                        drawPath(leftWing, color = car.wingColor, style = Stroke(width = 2.5f))
                        drawPath(rightWing, color = car.wingColor.copy(alpha = 0.30f))
                        drawPath(rightWing, color = car.wingColor, style = Stroke(width = 2.5f))

                        drawCarBodyDetailed(
                            center = c,
                            w = w,
                            h = h,
                            style = car,
                            cosmetics = cosmetics
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = car.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = car.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onSelectOrUnlock,
                        enabled = unlocked || canAffordUnlock,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("garage_action_${car.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> ext.emerald.copy(alpha = 0.22f)
                                unlocked -> ext.cyan
                                canAffordUnlock -> ext.gold
                                else -> Color(0xFF232C4E)
                            },
                            contentColor = when {
                                equipped -> ext.emerald
                                unlocked -> Color(0xFF002026)
                                canAffordUnlock -> Color(0xFF2B1900)
                                else -> ext.textMuted
                            }
                        )
                    ) {
                        if (equipped) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.label_equipped), style = MaterialTheme.typography.labelLarge)
                        } else if (unlocked) {
                            Text(stringResource(R.string.label_select), style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.label_unlock_for, car.costStars),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // Per-Car TUNE | STYLE Panel (visible for all unlocked cars)
            if (unlocked) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = ext.surfaceBorder.copy(alpha = 0.55f))
                Spacer(modifier = Modifier.height(10.dp))

                // 2-Tab Segmented Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GarageSubTab(
                        icon = Icons.Filled.Build,
                        label = stringResource(R.string.label_tab_tune),
                        selected = activeTab == 0,
                        accent = ext.cyan,
                        onClick = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("garage_tab_tune_${car.id}")
                    )
                    GarageSubTab(
                        icon = Icons.Filled.Palette,
                        label = stringResource(R.string.label_tab_style),
                        selected = activeTab == 1,
                        accent = ext.magenta,
                        onClick = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("garage_tab_style_${car.id}")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeTab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTuningRow(
                            icon = Icons.Filled.Speed,
                            label = stringResource(R.string.label_stat_speed),
                            level = upgrades.speedLevel,
                            accent = ext.coral,
                            totalStars = totalStars,
                            onUpgrade = { onUpgradeStat(CarStatType.SPEED) },
                            testTag = "upgrade_${car.id}_speed"
                        )
                        StatTuningRow(
                            icon = Icons.Filled.FlightTakeoff,
                            label = stringResource(R.string.label_stat_wings),
                            level = upgrades.wingsLevel,
                            accent = ext.cyan,
                            totalStars = totalStars,
                            onUpgrade = { onUpgradeStat(CarStatType.WINGS) },
                            testTag = "upgrade_${car.id}_wings"
                        )
                        StatTuningRow(
                            icon = Icons.Filled.Bolt,
                            label = stringResource(R.string.label_stat_nitro),
                            level = upgrades.nitroLevel,
                            accent = ext.gold,
                            totalStars = totalStars,
                            onUpgrade = { onUpgradeStat(CarStatType.NITRO) },
                            testTag = "upgrade_${car.id}_nitro"
                        )
                    }
                } else {
                    CosmeticsCustomizerPanel(
                        car = car,
                        cosmetics = cosmetics,
                        onUpdateCosmetics = onUpdateCosmetics
                    )
                }
            }
        }
    }
}

@Composable
private fun GarageSubTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SkyDriftPalette.extended
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = 0.20f) else Color(0xFF0E152E),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else ext.surfaceBorder.copy(alpha = 0.6f)
        ),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else ext.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else ext.textMuted
            )
        }
    }
}

@Composable
private fun CosmeticsCustomizerPanel(
    car: CarStyle,
    cosmetics: CarCosmetics,
    onUpdateCosmetics: (PaintFinish?, DecalPattern?, UnderglowColor?) -> Unit
) {
    val ext = SkyDriftPalette.extended
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Paint Finish Swatches
        Text(
            text = stringResource(R.string.label_paint_finish),
            style = MaterialTheme.typography.labelSmall,
            color = ext.textMuted
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PaintFinish.entries.forEach { paint ->
                val active = cosmetics.paint == paint
                val swatchColor = paint.primaryOverride ?: car.bodyPrimary
                Surface(
                    onClick = { onUpdateCosmetics(paint, null, null) },
                    color = if (active) swatchColor.copy(alpha = 0.24f) else Color(0xFF0F1630),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) swatchColor else ext.surfaceBorder
                    ),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("paint_${car.id}_${paint.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                        )
                        Text(
                            text = paint.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else ext.textMuted
                        )
                    }
                }
            }
        }

        // Racing Decal Chips
        Text(
            text = stringResource(R.string.label_decal_pattern),
            style = MaterialTheme.typography.labelSmall,
            color = ext.textMuted
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DecalPattern.entries.forEach { decal ->
                val active = cosmetics.decal == decal
                Surface(
                    onClick = { onUpdateCosmetics(null, decal, null) },
                    color = if (active) ext.cyan.copy(alpha = 0.22f) else Color(0xFF0F1630),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) ext.cyan else ext.surfaceBorder
                    ),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("decal_${car.id}_${decal.id}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = decal.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else ext.textMuted
                        )
                    }
                }
            }
        }

        // Neon Underglow Chips
        Text(
            text = stringResource(R.string.label_neon_underglow),
            style = MaterialTheme.typography.labelSmall,
            color = ext.textMuted
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnderglowColor.entries.forEach { glow ->
                val active = cosmetics.underglow == glow
                val tint = glow.color ?: ext.textMuted
                Surface(
                    onClick = { onUpdateCosmetics(null, null, glow) },
                    color = if (active) tint.copy(alpha = 0.24f) else Color(0xFF0F1630),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) tint else ext.surfaceBorder
                    ),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("glow_${car.id}_${glow.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(glow.color ?: Color(0xFF323C5E))
                        )
                        Text(
                            text = glow.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else ext.textMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTuningRow(
    icon: ImageVector,
    label: String,
    level: Int,
    accent: Color,
    totalStars: Int,
    onUpgrade: () -> Unit,
    testTag: String
) {
    val ext = SkyDriftPalette.extended
    val maxed = level >= CarUpgradeLevels.MAX_LEVEL
    val cost = CarUpgradeLevels.upgradeCostForNextLevel(level)
    val canAfford = !maxed && totalStars >= cost

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                Text(
                    text = "LV $level/${CarUpgradeLevels.MAX_LEVEL}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (step in 1..CarUpgradeLevels.MAX_LEVEL) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (step <= level) accent else Color(0xFF1F2B52))
                    )
                }
            }
        }

        Button(
            onClick = onUpgrade,
            enabled = canAfford,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier
                .height(40.dp)
                .widthIn(min = 96.dp)
                .testTag(testTag),
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    maxed -> ext.emerald.copy(alpha = 0.18f)
                    canAfford -> ext.gold
                    else -> Color(0xFF232C4E)
                },
                contentColor = when {
                    maxed -> ext.emerald
                    canAfford -> Color(0xFF2B1900)
                    else -> ext.textMuted
                }
            )
        ) {
            Text(
                text = if (maxed) stringResource(R.string.label_maxed) else "+1 • ${cost}★",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
