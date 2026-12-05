package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.game.BossInterceptorState
import com.example.game.BossLaserBeam
import com.example.game.BossType
import com.example.game.CarCosmetics
import com.example.game.CarStyle
import com.example.game.CloudPuff
import com.example.game.DecalPattern
import com.example.game.EmpMine
import com.example.game.FloatingCallout
import com.example.game.GiftBoxTier
import com.example.game.MysteryGiftBox
import com.example.game.RaceWorldState
import com.example.game.RaceZone
import com.example.game.RivalCar
import com.example.game.RivalKind
import com.example.game.SkyDrone
import com.example.game.SkyRing
import com.example.game.StarCoin
import com.example.game.StormCloud
import com.example.game.WeatherType
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.AsphaltEdge
import com.example.ui.theme.CoralTurbo
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBoost
import com.example.ui.theme.MysteryAmber
import com.example.ui.theme.MysteryGold
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PrismaticMagenta
import com.example.ui.theme.ShoulderStripeA
import com.example.ui.theme.ShoulderStripeB
import com.example.ui.theme.SkyFlightHorizon
import com.example.ui.theme.SkyFlightMid
import com.example.ui.theme.SkyFlightTop
import com.example.ui.theme.VividViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RaceCanvas(
    state: RaceWorldState,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val alt = state.altitude
        val shakeX = if (state.screenShake > 0f) {
            sin(state.elapsedSec * 72f) * state.screenShake * 14f
        } else 0f
        val shakeY = if (state.screenShake > 0f) {
            cos(state.elapsedSec * 64f) * state.screenShake * 10f
        } else 0f

        withTransform({
            translate(left = shakeX, top = shakeY)
        }) {
            drawDynamicZoneBackdrop(
                previousZone = state.previousZone,
                currentZone = state.currentZone,
                blend = state.zoneBlend,
                altitude = alt,
                elapsed = state.elapsedSec
            )

            val roadScale = 1f - alt * 0.16f
            val roadWidth = (size.width * 0.84f * roadScale).coerceAtMost(size.height * 0.72f)
            val roadLeft = (size.width - roadWidth) / 2f

            val leftGlow = lerp(state.previousZone.roadGlowLeft, state.currentZone.roadGlowLeft, state.zoneBlend)
            val rightGlow = lerp(state.previousZone.roadGlowRight, state.currentZone.roadGlowRight, state.zoneBlend)

            drawHighwayRoad(
                roadLeft = roadLeft,
                roadWidth = roadWidth,
                scroll = state.roadScrollOffset,
                altitude = alt,
                isNitro = state.powerUps.nitroTimer > 0f,
                leftGlow = leftGlow,
                rightGlow = rightGlow
            )

            fun worldX(normX: Float): Float = size.width / 2f + normX * (roadWidth * 0.50f)
            fun worldY(normY: Float): Float = normY * size.height

            val groundEntityScale = 1f - alt * 0.20f
            val groundDimAlpha = 1f - alt * 0.35f

            state.starCoins.filter { !it.isSkyStar }.forEach { star ->
                drawStarCoin(
                    center = Offset(worldX(star.x), worldY(star.y)),
                    radius = (roadWidth * 0.045f) * groundEntityScale,
                    spinPhase = star.spinPhase,
                    isSkyStar = false,
                    alpha = groundDimAlpha
                )
            }

            state.empMines.forEach { mine ->
                drawEmpMine(
                    center = Offset(worldX(mine.x), worldY(mine.y)),
                    radius = (roadWidth * 0.075f) * groundEntityScale,
                    mine = mine,
                    alpha = groundDimAlpha
                )
            }

            state.mysteryBoxes.filter { it.tier == GiftBoxTier.ROAD_GOLD }.forEach { box ->
                drawMysteryGiftBox(
                    center = Offset(worldX(box.x), worldY(box.y)),
                    boxSize = (roadWidth * 0.135f) * groundEntityScale,
                    box = box,
                    alpha = groundDimAlpha,
                    textMeasurer = textMeasurer
                )
            }

            state.rivals.forEach { rival ->
                drawRivalCar(
                    center = Offset(worldX(rival.x), worldY(rival.y)),
                    roadWidth = roadWidth * groundEntityScale,
                    rival = rival,
                    alpha = groundDimAlpha
                )
            }

            drawSkyClouds(clouds = state.clouds, altitude = alt)

            // Telegraphed Boss Laser Beams (Storm Titan & Solar Hydra!)
            state.bossLasers.forEach { laser ->
                drawBossLaserBeam(
                    lanePx = worldX(laser.laneX),
                    laneWidth = roadWidth * 0.22f,
                    laser = laser,
                    color = state.activeBoss?.type?.primaryColor ?: MysteryAmber
                )
            }

            val skyLayerAlpha = (0.30f + alt * 0.70f).coerceIn(0f, 1f)

            state.stormClouds.forEach { storm ->
                drawStormCloud(
                    center = Offset(worldX(storm.x), worldY(storm.y)),
                    radius = roadWidth * storm.radiusNorm * (0.85f + alt * 0.25f),
                    storm = storm,
                    alpha = skyLayerAlpha
                )
            }

            state.skyRings.forEach { ring ->
                drawSkyRing(
                    center = Offset(worldX(ring.x), worldY(ring.y)),
                    ringWidth = roadWidth * 0.25f * (0.85f + alt * 0.25f),
                    ring = ring,
                    alpha = skyLayerAlpha,
                    elapsed = state.elapsedSec
                )
            }

            state.skyDrones.forEach { drone ->
                drawSkyDrone(
                    center = Offset(worldX(drone.x), worldY(drone.y)),
                    droneSize = roadWidth * 0.145f * (0.85f + alt * 0.25f),
                    drone = drone,
                    alpha = skyLayerAlpha,
                    elapsed = state.elapsedSec
                )
            }

            state.starCoins.filter { it.isSkyStar }.forEach { star ->
                drawStarCoin(
                    center = Offset(worldX(star.x), worldY(star.y)),
                    radius = (roadWidth * 0.052f) * (0.85f + alt * 0.25f),
                    spinPhase = star.spinPhase,
                    isSkyStar = true,
                    alpha = skyLayerAlpha
                )
            }

            state.mysteryBoxes.filter { it.tier != GiftBoxTier.ROAD_GOLD }.forEach { box ->
                val boxAlpha = if (box.tier == GiftBoxTier.BOSS_CORE) 1f else (0.38f + alt * 0.62f)
                drawMysteryGiftBox(
                    center = Offset(worldX(box.x), worldY(box.y)),
                    boxSize = (roadWidth * 0.155f) * (0.84f + alt * 0.24f),
                    box = box,
                    alpha = boxAlpha.coerceIn(0f, 1f),
                    textMeasurer = textMeasurer
                )
            }

            state.activeBoss?.let { boss ->
                drawBossGunship(
                    center = Offset(worldX(boss.x), worldY(boss.y)),
                    bossWidth = roadWidth * 0.46f,
                    boss = boss,
                    elapsed = state.elapsedSec
                )
            }

            state.particles.forEach { p ->
                val lifeRatio = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = lifeRatio * 0.9f),
                    radius = p.size * (0.5f + lifeRatio * 0.8f),
                    center = Offset(worldX(p.x), worldY(p.y))
                )
            }

            val playerPx = Offset(worldX(state.playerX), worldY(state.playerY))
            drawPlayerAeroCar(
                groundPos = playerPx,
                roadWidth = roadWidth,
                state = state
            )

            drawAmbientWeatherOverlay(
                weatherType = state.currentZone.weatherType,
                elapsed = state.elapsedSec,
                altitude = alt
            )

            if (state.speedKmh > 195 || alt > 0.25f || state.powerUps.nitroTimer > 0f) {
                drawSpeedStreaks(
                    elapsed = state.elapsedSec,
                    intensity = ((state.speedKmh - 170) / 180f + alt * 0.45f).coerceIn(0.15f, 1f),
                    color = if (state.powerUps.nitroTimer > 0f) MysteryGold else state.currentZone.accentColor
                )
            }

            state.callouts.forEach { callout ->
                drawFloatingCallout(
                    pos = Offset(worldX(callout.x), worldY(callout.y)),
                    callout = callout,
                    textMeasurer = textMeasurer
                )
            }

            if (state.powerUps.slowMoTimer > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x559D4EDD)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.65f
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawBossLaserBeam(
    lanePx: Float,
    laneWidth: Float,
    laser: BossLaserBeam,
    color: Color
) {
    if (!laser.isFiring) {
        val pulse = 0.35f + 0.45f * abs(sin(laser.elapsedSec * 18f))
        drawRect(
            color = color.copy(alpha = 0.16f * pulse),
            topLeft = Offset(lanePx - laneWidth * 0.42f, size.height * 0.14f),
            size = Size(laneWidth * 0.84f, size.height * 0.86f)
        )
        drawLine(
            color = color.copy(alpha = 0.85f * pulse),
            start = Offset(lanePx, size.height * 0.14f),
            end = Offset(lanePx, size.height),
            strokeWidth = 4f
        )
    } else {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = 0.85f),
                    Color.White,
                    color.copy(alpha = 0.85f),
                    Color.Transparent
                ),
                startX = lanePx - laneWidth * 0.55f,
                endX = lanePx + laneWidth * 0.55f
            ),
            topLeft = Offset(lanePx - laneWidth * 0.55f, size.height * 0.14f),
            size = Size(laneWidth * 1.10f, size.height * 0.86f)
        )
    }
}

private fun DrawScope.drawDynamicZoneBackdrop(
    previousZone: RaceZone,
    currentZone: RaceZone,
    blend: Float,
    altitude: Float,
    elapsed: Float
) {
    val zoneTop = lerp(previousZone.skyTop, currentZone.skyTop, blend)
    val zoneMid = lerp(previousZone.skyMid, currentZone.skyMid, blend)
    val zoneBottom = lerp(previousZone.skyHorizon, currentZone.skyHorizon, blend)

    val top = lerp(zoneTop, SkyFlightTop, altitude * 0.55f)
    val mid = lerp(zoneMid, SkyFlightMid, altitude * 0.45f)
    val bottom = lerp(zoneBottom, SkyFlightHorizon, altitude * 0.35f)

    drawRect(brush = Brush.verticalGradient(colors = listOf(top, mid, bottom)))

    if (currentZone.weatherType == WeatherType.AURORA_RIBBONS) {
        val ribbonAlpha = 0.22f + altitude * 0.20f
        for (r in 0..2) {
            val yBase = size.height * (0.14f + r * 0.16f)
            val path = Path().apply {
                moveTo(0f, yBase)
                for (step in 1..6) {
                    val px = size.width * (step / 6f)
                    val py = yBase + sin(elapsed * 1.4f + step * 1.1f + r) * 34f
                    lineTo(px, py)
                }
            }
            drawPath(
                path = path,
                color = (if (r % 2 == 0) EmeraldBoost else PrismaticMagenta).copy(alpha = ribbonAlpha),
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )
        }
    }

    val starAlphaBase = 0.22f + altitude * 0.68f
    for (i in 0 until 26) {
        val sx = ((i * 197.3f) % 1f) * size.width
        val sy = (((i * 83.7f + elapsed * (0.04f + altitude * 0.14f)) % 1f)) * size.height
        val twinkle = 0.55f + 0.45f * sin(elapsed * 3.5f + i * 1.9f)
        drawCircle(
            color = Color.White.copy(alpha = (starAlphaBase * twinkle).coerceIn(0f, 0.95f)),
            radius = if (i % 4 == 0) 3.2f else 1.8f,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawAmbientWeatherOverlay(
    weatherType: WeatherType,
    elapsed: Float,
    altitude: Float
) {
    when (weatherType) {
        WeatherType.NEON_RAIN -> {
            for (i in 0 until 24) {
                val x = ((i * 91.7f + elapsed * 140f) % (size.width + 80f)) - 40f
                val y = ((i * 157.3f + elapsed * 980f) % (size.height + 120f)) - 60f
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.30f + altitude * 0.12f),
                    start = Offset(x, y),
                    end = Offset(x - 10f, y + 36f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
        }
        WeatherType.HEAT_DUST -> {
            for (i in 0 until 14) {
                val x = ((i * 143.1f + elapsed * 240f) % (size.width + 60f)) - 30f
                val y = ((i * 119.5f + elapsed * 420f) % size.height)
                drawCircle(
                    color = MysteryGold.copy(alpha = 0.26f),
                    radius = 2.5f + (i % 3),
                    center = Offset(x, y)
                )
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawHighwayRoad(
    roadLeft: Float,
    roadWidth: Float,
    scroll: Float,
    altitude: Float,
    isNitro: Boolean,
    leftGlow: Color,
    rightGlow: Color
) {
    val roadAlpha = 1f - altitude * 0.42f

    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, leftGlow.copy(alpha = 0.25f * roadAlpha), Color.Transparent),
            startX = roadLeft - 28f,
            endX = roadLeft + 24f
        ),
        topLeft = Offset(roadLeft - 28f, 0f),
        size = Size(52f, size.height)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, rightGlow.copy(alpha = 0.25f * roadAlpha), Color.Transparent),
            startX = roadLeft + roadWidth - 24f,
            endX = roadLeft + roadWidth + 28f
        ),
        topLeft = Offset(roadLeft + roadWidth - 24f, 0f),
        size = Size(52f, size.height)
    )

    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                AsphaltEdge.copy(alpha = roadAlpha),
                AsphaltDark.copy(alpha = roadAlpha),
                AsphaltDark.copy(alpha = roadAlpha),
                AsphaltEdge.copy(alpha = roadAlpha)
            ),
            startX = roadLeft,
            endX = roadLeft + roadWidth
        ),
        topLeft = Offset(roadLeft, 0f),
        size = Size(roadWidth, size.height)
    )

    val curbWidth = (roadWidth * 0.032f).coerceAtLeast(6f)
    val segmentCount = 14
    val segmentHeight = size.height / segmentCount
    val pixelOffset = scroll * segmentHeight * 2f

    for (i in -2..segmentCount + 1) {
        val segY = i * segmentHeight + (pixelOffset % (segmentHeight * 2f)) - segmentHeight
        val stripeColor = if (i % 2 == 0) ShoulderStripeA else ShoulderStripeB
        drawRect(
            color = stripeColor.copy(alpha = 0.85f * roadAlpha),
            topLeft = Offset(roadLeft, segY),
            size = Size(curbWidth, segmentHeight)
        )
        drawRect(
            color = stripeColor.copy(alpha = 0.85f * roadAlpha),
            topLeft = Offset(roadLeft + roadWidth - curbWidth, segY),
            size = Size(curbWidth, segmentHeight)
        )
    }

    val dashCount = 9
    val dashSpacing = size.height / dashCount
    val dashLen = dashSpacing * 0.48f
    val dashOffset = scroll * dashSpacing
    val laneLineColor = if (isNitro) MysteryGold else Color(0xFF94A8E0)

    for (lane in 1..3) {
        val x = roadLeft + roadWidth * (lane / 4f)
        for (j in -1..dashCount) {
            val y = j * dashSpacing + dashOffset
            drawRoundRect(
                color = laneLineColor.copy(alpha = (if (lane == 2) 0.72f else 0.45f) * roadAlpha),
                topLeft = Offset(x - 3f, y),
                size = Size(6f, dashLen),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

private fun DrawScope.drawSkyClouds(clouds: List<CloudPuff>, altitude: Float) {
    val boostAlpha = 0.14f + altitude * 0.62f
    clouds.forEach { cloud ->
        val cx = size.width * 0.5f + cloud.x * size.width * 0.55f
        val cy = cloud.y * size.height
        val r = size.width * cloud.radiusFactor
        val cloudColor = lerp(Color(0xFF4B2E83), Color(0xFFD8E8FF), altitude)
        val a = (cloud.alpha * boostAlpha * 1.4f).coerceIn(0.05f, 0.42f)

        drawCircle(color = cloudColor.copy(alpha = a), radius = r, center = Offset(cx, cy))
        drawCircle(
            color = cloudColor.copy(alpha = a * 0.85f),
            radius = r * 0.72f,
            center = Offset(cx - r * 0.65f, cy + r * 0.12f)
        )
        drawCircle(
            color = cloudColor.copy(alpha = a * 0.85f),
            radius = r * 0.68f,
            center = Offset(cx + r * 0.62f, cy + r * 0.15f)
        )
    }
}

private fun DrawScope.drawStormCloud(
    center: Offset,
    radius: Float,
    storm: StormCloud,
    alpha: Float
) {
    val darkCore = Color(0xFF1D173A).copy(alpha = 0.88f * alpha)
    val rim = VividViolet.copy(alpha = 0.55f * alpha)

    drawCircle(
        brush = Brush.radialGradient(colors = listOf(rim, Color.Transparent), center = center, radius = radius * 1.35f),
        radius = radius * 1.35f,
        center = center
    )
    drawCircle(color = darkCore, radius = radius * 0.72f, center = center)
    drawCircle(color = darkCore, radius = radius * 0.56f, center = Offset(center.x - radius * 0.54f, center.y + 8f))
    drawCircle(color = darkCore, radius = radius * 0.52f, center = Offset(center.x + radius * 0.54f, center.y + 6f))

    val boltFlash = abs(sin(storm.lightningPhase))
    if (boltFlash > 0.35f) {
        val bolt = Path().apply {
            moveTo(center.x - radius * 0.12f, center.y - radius * 0.25f)
            lineTo(center.x + radius * 0.16f, center.y)
            lineTo(center.x - radius * 0.06f, center.y + radius * 0.08f)
            lineTo(center.x + radius * 0.18f, center.y + radius * 0.45f)
        }
        drawPath(path = bolt, color = Color.White.copy(alpha = boltFlash * alpha), style = Stroke(4.5f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawSkyDrone(
    center: Offset,
    droneSize: Float,
    drone: SkyDrone,
    alpha: Float,
    elapsed: Float
) {
    val half = droneSize / 2f
    val beamPath = Path().apply {
        moveTo(center.x, center.y + half * 0.4f)
        lineTo(center.x - half * 1.1f, center.y + half * 2.1f)
        lineTo(center.x + half * 1.1f, center.y + half * 2.1f)
        close()
    }
    drawPath(
        path = beamPath,
        brush = Brush.verticalGradient(
            colors = listOf(DangerCrimson.copy(alpha = 0.40f * alpha), Color.Transparent),
            startY = center.y + half * 0.4f,
            endY = center.y + half * 2.1f
        )
    )

    val rotorGlow = ElectricCyan.copy(alpha = (0.55f + 0.35f * sin(elapsed * 22f)) * alpha)
    for (rx in floatArrayOf(center.x - half * 0.85f, center.x + half * 0.85f)) {
        drawCircle(color = rotorGlow, radius = half * 0.38f, center = Offset(rx, center.y), style = Stroke(3.5f))
    }

    val hull = Path().apply {
        moveTo(center.x, center.y - half * 0.65f)
        lineTo(center.x + half * 0.72f, center.y)
        lineTo(center.x, center.y + half * 0.65f)
        lineTo(center.x - half * 0.72f, center.y)
        close()
    }
    drawPath(hull, color = Color(0xFF1F2744).copy(alpha = alpha))
    drawPath(hull, color = DangerCrimson.copy(alpha = 0.95f * alpha), style = Stroke(3.5f))
    drawCircle(color = DangerCrimson.copy(alpha = alpha), radius = half * 0.25f, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.9f * alpha), radius = half * 0.10f, center = center)
}

private fun DrawScope.drawEmpMine(center: Offset, radius: Float, mine: EmpMine, alpha: Float) {
    val pulse = 0.85f + 0.25f * sin(mine.pulsePhase)
    drawCircle(color = DangerCrimson.copy(alpha = 0.32f * alpha), radius = radius * 1.45f * pulse, center = center)
    drawCircle(color = Color(0xFF23132B).copy(alpha = alpha), radius = radius * 0.85f, center = center)
    drawCircle(color = DangerCrimson.copy(alpha = alpha), radius = radius * 0.85f, center = center, style = Stroke(4f))
    drawCircle(color = MysteryGold.copy(alpha = alpha), radius = radius * 0.32f * pulse, center = center)
}

private fun DrawScope.drawBossGunship(
    center: Offset,
    bossWidth: Float,
    boss: BossInterceptorState,
    elapsed: Float
) {
    val halfW = bossWidth / 2f
    val halfH = bossWidth * 0.26f
    val flash = boss.hitFlashSec > 0f
    val primaryColor = if (flash) Color.White else boss.type.primaryColor
    val secondaryColor = boss.type.secondaryColor

    drawCircle(
        brush = Brush.radialGradient(colors = listOf(primaryColor.copy(alpha = 0.45f), Color.Transparent), center = center, radius = halfW * 1.2f),
        radius = halfW * 1.2f,
        center = center
    )

    val wingPath = when (boss.type) {
        BossType.SKY_WARDEN -> Path().apply {
            moveTo(center.x, center.y - halfH)
            lineTo(center.x + halfW, center.y - halfH * 0.15f)
            lineTo(center.x + halfW * 0.78f, center.y + halfH * 0.85f)
            lineTo(center.x + halfW * 0.28f, center.y + halfH * 0.55f)
            lineTo(center.x, center.y + halfH)
            lineTo(center.x - halfW * 0.28f, center.y + halfH * 0.55f)
            lineTo(center.x - halfW * 0.78f, center.y + halfH * 0.85f)
            lineTo(center.x - halfW, center.y - halfH * 0.15f)
            close()
        }
        BossType.STORM_TITAN -> Path().apply {
            moveTo(center.x - halfW * 0.6f, center.y - halfH * 0.85f)
            lineTo(center.x + halfW * 0.6f, center.y - halfH * 0.85f)
            lineTo(center.x + halfW, center.y + halfH * 0.20f)
            lineTo(center.x + halfW * 0.5f, center.y + halfH)
            lineTo(center.x - halfW * 0.5f, center.y + halfH)
            lineTo(center.x - halfW, center.y + halfH * 0.20f)
            close()
        }
        BossType.SOLAR_HYDRA -> Path().apply {
            moveTo(center.x, center.y - halfH * 1.05f)
            lineTo(center.x + halfW * 0.42f, center.y - halfH * 0.25f)
            lineTo(center.x + halfW * 1.08f, center.y - halfH * 0.55f)
            lineTo(center.x + halfW * 0.85f, center.y + halfH * 0.90f)
            lineTo(center.x, center.y + halfH * 0.55f)
            lineTo(center.x - halfW * 0.85f, center.y + halfH * 0.90f)
            lineTo(center.x - halfW * 1.08f, center.y - halfH * 0.55f)
            lineTo(center.x - halfW * 0.42f, center.y - halfH * 0.25f)
            close()
        }
    }

    drawPath(
        path = wingPath,
        brush = Brush.verticalGradient(colors = listOf(Color(0xFF2B1C3D), Color(0xFF121629)))
    )
    drawPath(wingPath, color = primaryColor, style = Stroke(width = 4.2f))

    val corePulse = 0.88f + 0.15f * sin(elapsed * 12f)
    drawCircle(color = primaryColor, radius = halfH * 0.46f * corePulse, center = center)
    drawCircle(color = secondaryColor, radius = halfH * 0.22f, center = center)
}

private fun DrawScope.drawRivalCar(
    center: Offset,
    roadWidth: Float,
    rival: RivalCar,
    alpha: Float
) {
    val w = roadWidth * when (rival.kind) {
        RivalKind.TRUCK -> 0.17f
        RivalKind.SPORT -> 0.145f
        RivalKind.SEDAN -> 0.148f
    }
    val h = roadWidth * when (rival.kind) {
        RivalKind.TRUCK -> 0.34f
        RivalKind.SPORT -> 0.25f
        RivalKind.SEDAN -> 0.26f
    }

    drawRoundRect(
        color = Color.Black.copy(alpha = 0.42f * alpha),
        topLeft = Offset(center.x - w * 0.54f + 4f, center.y - h * 0.48f + 8f),
        size = Size(w * 1.08f, h * 1.02f),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
    )

    val wheelW = w * 0.16f
    val wheelH = h * 0.20f
    for (wx in floatArrayOf(center.x - w * 0.55f, center.x + w * 0.39f)) {
        drawRoundRect(
            color = Color(0xFF0A0D18).copy(alpha = alpha),
            topLeft = Offset(wx, center.y - h * 0.34f),
            size = Size(wheelW, wheelH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF0A0D18).copy(alpha = alpha),
            topLeft = Offset(wx, center.y + h * 0.14f),
            size = Size(wheelW, wheelH),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(rival.accentColor.copy(alpha = alpha), rival.bodyColor.copy(alpha = alpha)),
            startY = center.y - h / 2f,
            endY = center.y + h / 2f
        ),
        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
    )

    val cabinTop = if (rival.kind == RivalKind.TRUCK) center.y + h * 0.05f else center.y - h * 0.20f
    val cabinH = if (rival.kind == RivalKind.TRUCK) h * 0.28f else h * 0.44f
    drawRoundRect(
        color = Color(0xFF101933).copy(alpha = 0.88f * alpha),
        topLeft = Offset(center.x - w * 0.36f, cabinTop),
        size = Size(w * 0.72f, cabinH),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )

    drawRoundRect(
        color = Color(0xFFFF3355).copy(alpha = 0.95f * alpha),
        topLeft = Offset(center.x - w * 0.42f, center.y + h * 0.42f),
        size = Size(w * 0.26f, h * 0.07f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = Color(0xFFFF3355).copy(alpha = 0.95f * alpha),
        topLeft = Offset(center.x + w * 0.16f, center.y + h * 0.42f),
        size = Size(w * 0.26f, h * 0.07f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawMysteryGiftBox(
    center: Offset,
    boxSize: Float,
    box: MysteryGiftBox,
    alpha: Float,
    textMeasurer: TextMeasurer
) {
    val bobOffset = sin(box.bobPhase) * (boxSize * 0.14f)
    val c = Offset(center.x, center.y + bobOffset)

    val glowColor = when (box.tier) {
        GiftBoxTier.ROAD_GOLD -> MysteryGold
        GiftBoxTier.SKY_PRISMATIC -> PrismaticMagenta
        GiftBoxTier.BOSS_CORE -> DangerCrimson
    }
    val boxTopColor = when (box.tier) {
        GiftBoxTier.ROAD_GOLD -> MysteryGold
        GiftBoxTier.SKY_PRISMATIC -> Color(0xFF56CCF2)
        GiftBoxTier.BOSS_CORE -> DangerCrimson
    }
    val boxBottomColor = when (box.tier) {
        GiftBoxTier.ROAD_GOLD -> MysteryAmber
        GiftBoxTier.SKY_PRISMATIC -> Color(0xFF9D4EDD)
        GiftBoxTier.BOSS_CORE -> MysteryGold
    }
    val ribbonColor = when (box.tier) {
        GiftBoxTier.ROAD_GOLD -> ElectricCyan
        GiftBoxTier.SKY_PRISMATIC -> MysteryGold
        GiftBoxTier.BOSS_CORE -> Color.White
    }

    val pulse = 0.88f + 0.16f * sin(box.bobPhase * 1.4f)
    drawCircle(
        brush = Brush.radialGradient(colors = listOf(glowColor.copy(alpha = 0.58f * alpha), Color.Transparent), center = c, radius = boxSize * 1.2f * pulse),
        radius = boxSize * 1.2f * pulse,
        center = c
    )

    if (box.tier != GiftBoxTier.ROAD_GOLD) {
        rotate(degrees = box.bobPhase * 32f, pivot = c) {
            drawOval(
                color = ribbonColor.copy(alpha = 0.78f * alpha),
                topLeft = Offset(c.x - boxSize * 0.80f, c.y - boxSize * 0.34f),
                size = Size(boxSize * 1.60f, boxSize * 0.68f),
                style = Stroke(width = 3.5f)
            )
        }
    }

    val half = boxSize / 2f
    drawOval(
        color = Color.Black.copy(alpha = 0.30f * alpha),
        topLeft = Offset(center.x - half * 0.85f, center.y + half * 0.80f),
        size = Size(boxSize * 0.85f, boxSize * 0.25f)
    )

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(boxTopColor.copy(alpha = alpha), boxBottomColor.copy(alpha = alpha)),
            start = Offset(c.x - half, c.y - half),
            end = Offset(c.x + half, c.y + half)
        ),
        topLeft = Offset(c.x - half, c.y - half),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(boxSize * 0.20f, boxSize * 0.20f)
    )

    val ribbonThick = boxSize * 0.18f
    drawRect(color = ribbonColor.copy(alpha = 0.92f * alpha), topLeft = Offset(c.x - ribbonThick / 2f, c.y - half), size = Size(ribbonThick, boxSize))
    drawRect(color = ribbonColor.copy(alpha = 0.92f * alpha), topLeft = Offset(c.x - half, c.y - ribbonThick / 2f), size = Size(boxSize, ribbonThick))

    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f * alpha),
        topLeft = Offset(c.x - half, c.y - half),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(boxSize * 0.20f, boxSize * 0.20f),
        style = Stroke(width = 3f)
    )

    drawCircle(color = Color(0xFF0E1530).copy(alpha = 0.90f * alpha), radius = boxSize * 0.28f, center = c)
    val emblemText = if (box.tier == GiftBoxTier.BOSS_CORE) "★" else "?"
    val qLayout = textMeasurer.measure(
        text = emblemText,
        style = TextStyle(
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (boxSize * 0.30f).coerceIn(11f, 22f).sp,
            color = Color.White.copy(alpha = alpha)
        )
    )
    drawText(textLayoutResult = qLayout, topLeft = Offset(c.x - qLayout.size.width / 2f, c.y - qLayout.size.height / 2f))
}

private fun DrawScope.drawSkyRing(
    center: Offset,
    ringWidth: Float,
    ring: SkyRing,
    alpha: Float,
    elapsed: Float
) {
    val ringHeight = ringWidth * 0.34f
    val ringColor = if (ring.passed) ElectricCyan else MysteryGold
    val effectiveAlpha = if (ring.passed) alpha * 0.45f else alpha

    drawOval(
        color = ringColor.copy(alpha = 0.25f * effectiveAlpha),
        topLeft = Offset(center.x - ringWidth * 0.6f, center.y - ringHeight * 0.7f),
        size = Size(ringWidth * 1.2f, ringHeight * 1.4f)
    )
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(
                ElectricCyan.copy(alpha = effectiveAlpha),
                ringColor.copy(alpha = effectiveAlpha),
                Color.White.copy(alpha = effectiveAlpha),
                ringColor.copy(alpha = effectiveAlpha),
                ElectricCyan.copy(alpha = effectiveAlpha)
            )
        ),
        topLeft = Offset(center.x - ringWidth / 2f, center.y - ringHeight / 2f),
        size = Size(ringWidth, ringHeight),
        style = Stroke(width = 7f + sin(elapsed * 8f) * 1.5f)
    )
}

private fun DrawScope.drawStarCoin(
    center: Offset,
    radius: Float,
    spinPhase: Float,
    isSkyStar: Boolean,
    alpha: Float
) {
    val scaleX = (0.45f + 0.55f * abs(cos(spinPhase))).coerceIn(0.35f, 1f)
    val mainColor = if (isSkyStar) ElectricCyan else MysteryGold

    drawCircle(color = mainColor.copy(alpha = 0.28f * alpha), radius = radius * 1.5f, center = center)
    val path = Path().apply {
        for (i in 0 until 8) {
            val r = if (i % 2 == 0) radius else radius * 0.44f
            val angle = (i * PI / 4.0) - PI / 2.0
            val px = center.x + (cos(angle) * r * scaleX).toFloat()
            val py = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path = path, color = mainColor.copy(alpha = alpha))
    drawCircle(color = Color.White.copy(alpha = 0.9f * alpha), radius = radius * 0.28f * scaleX, center = center)
}

private fun DrawScope.drawPlayerAeroCar(
    groundPos: Offset,
    roadWidth: Float,
    state: RaceWorldState
) {
    val alt = state.altitude
    val style = state.carStyle
    val cosmetics = state.carCosmetics
    val isNitro = state.powerUps.nitroTimer > 0f
    val blinkAlpha = if (state.powerUps.invulnerableTimer > 0f) {
        if ((state.elapsedSec * 16f).toInt() % 2 == 0) 0.50f else 1f
    } else 1f

    val baseW = roadWidth * 0.165f
    val baseH = roadWidth * 0.285f
    val carScale = 1f + alt * 0.28f
    val w = baseW * carScale
    val h = baseH * carScale
    val liftY = alt * (roadWidth * 0.22f)
    val carCenter = Offset(groundPos.x, groundPos.y - liftY)

    drawOval(
        color = Color.Black.copy(alpha = (0.45f - alt * 0.20f).coerceAtLeast(0.14f)),
        topLeft = Offset(
            groundPos.x - baseW * (0.58f + alt * 0.18f),
            groundPos.y - baseH * 0.35f + alt * 28f
        ),
        size = Size(baseW * (1.16f + alt * 0.36f), baseH * (0.78f - alt * 0.15f))
    )

    if (state.powerUps.magnetTimer > 0f) {
        val pulseR = w * (1.25f + 0.25f * sin(state.elapsedSec * 9f))
        drawCircle(color = PrismaticMagenta.copy(alpha = 0.28f), radius = pulseR, center = carCenter, style = Stroke(4f))
    }

    rotate(degrees = state.steerTilt * (10f + alt * 12f), pivot = carCenter) {
        if (alt > 0.04f) {
            val wingSpan = w * (1.35f * alt)
            val wingY = carCenter.y + h * 0.04f
            val wingTint = cosmetics.underglow.color ?: style.wingColor
            val leftWing = Path().apply {
                moveTo(carCenter.x - w * 0.35f, wingY - h * 0.16f)
                lineTo(carCenter.x - w * 0.45f - wingSpan, wingY + h * 0.10f)
                lineTo(carCenter.x - w * 0.42f - wingSpan * 0.82f, wingY + h * 0.26f)
                lineTo(carCenter.x - w * 0.32f, wingY + h * 0.14f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(carCenter.x + w * 0.35f, wingY - h * 0.16f)
                lineTo(carCenter.x + w * 0.45f + wingSpan, wingY + h * 0.10f)
                lineTo(carCenter.x + w * 0.42f + wingSpan * 0.82f, wingY + h * 0.26f)
                lineTo(carCenter.x + w * 0.32f, wingY + h * 0.14f)
                close()
            }
            drawPath(leftWing, color = wingTint.copy(alpha = 0.36f * alt * blinkAlpha))
            drawPath(leftWing, color = wingTint.copy(alpha = 0.95f * alt * blinkAlpha), style = Stroke(3.5f))
            drawPath(rightWing, color = wingTint.copy(alpha = 0.36f * alt * blinkAlpha))
            drawPath(rightWing, color = wingTint.copy(alpha = 0.95f * alt * blinkAlpha), style = Stroke(3.5f))
        }

        val flameLen = h * (0.24f + alt * 0.24f + (if (isNitro) 0.36f else 0f)) *
            (0.85f + 0.15f * sin(state.elapsedSec * 45f))
        val flameOuter = if (isNitro) MysteryGold else if (alt > 0.3f) ElectricCyan else CoralTurbo

        for (fx in floatArrayOf(carCenter.x - w * 0.22f, carCenter.x + w * 0.22f)) {
            val flamePath = Path().apply {
                moveTo(fx - w * 0.10f, carCenter.y + h * 0.46f)
                lineTo(fx, carCenter.y + h * 0.46f + flameLen)
                lineTo(fx + w * 0.10f, carCenter.y + h * 0.46f)
                close()
            }
            drawPath(flamePath, color = flameOuter.copy(alpha = 0.92f * blinkAlpha))
            drawCircle(color = Color.White.copy(alpha = 0.9f * blinkAlpha), radius = w * 0.08f, center = Offset(fx, carCenter.y + h * 0.48f))
        }

        val wheelExtend = 1f - alt * 0.45f
        val wheelW = w * 0.16f * wheelExtend
        val wheelH = h * 0.20f
        if (wheelW > 2f) {
            for (wx in floatArrayOf(carCenter.x - w * 0.54f, carCenter.x + w * 0.54f - wheelW)) {
                drawRoundRect(
                    color = Color(0xFF0A0D18).copy(alpha = blinkAlpha),
                    topLeft = Offset(wx, carCenter.y - h * 0.34f),
                    size = Size(wheelW, wheelH),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFF0A0D18).copy(alpha = blinkAlpha),
                    topLeft = Offset(wx, carCenter.y + h * 0.14f),
                    size = Size(wheelW, wheelH),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        drawCarBodyDetailed(
            center = carCenter,
            w = w,
            h = h,
            style = style,
            cosmetics = cosmetics,
            alpha = blinkAlpha
        )
    }

    if (state.powerUps.hasShield) {
        val shieldR = h * 0.68f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.22f), ElectricCyan.copy(alpha = 0.65f)),
                center = carCenter,
                radius = shieldR
            ),
            radius = shieldR,
            center = carCenter
        )
        drawCircle(color = ElectricCyan.copy(alpha = 0.9f), radius = shieldR, center = carCenter, style = Stroke(3.5f))
    }
}

fun DrawScope.drawCarBodyDetailed(
    center: Offset,
    w: Float,
    h: Float,
    style: CarStyle,
    cosmetics: CarCosmetics = CarCosmetics(),
    alpha: Float = 1f
) {
    // Custom Neon Underglow Halo!
    cosmetics.underglow.color?.let { glow ->
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.55f * alpha), Color.Transparent),
                center = center,
                radius = h * 0.66f
            ),
            topLeft = Offset(center.x - w * 0.82f, center.y - h * 0.64f),
            size = Size(w * 1.64f, h * 1.28f)
        )
    }

    val bodyPrimary = cosmetics.paint.primaryOverride ?: style.bodyPrimary
    val bodySecondary = cosmetics.paint.secondaryOverride ?: style.bodySecondary

    val bodyPath = Path().apply {
        moveTo(center.x, center.y - h * 0.52f)
        lineTo(center.x + w * 0.36f, center.y - h * 0.42f)
        lineTo(center.x + w * 0.50f, center.y - h * 0.14f)
        lineTo(center.x + w * 0.48f, center.y + h * 0.44f)
        lineTo(center.x + w * 0.32f, center.y + h * 0.50f)
        lineTo(center.x - w * 0.32f, center.y + h * 0.50f)
        lineTo(center.x - w * 0.48f, center.y + h * 0.44f)
        lineTo(center.x - w * 0.50f, center.y - h * 0.14f)
        lineTo(center.x - w * 0.36f, center.y - h * 0.42f)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(bodySecondary.copy(alpha = alpha), bodyPrimary.copy(alpha = alpha)),
            startY = center.y - h * 0.52f,
            endY = center.y + h * 0.50f
        )
    )

    // Custom Racing Decal Pattern
    when (cosmetics.decal) {
        DecalPattern.TWIN_STRIPES -> {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.34f * alpha),
                topLeft = Offset(center.x - w * 0.15f, center.y - h * 0.46f),
                size = Size(w * 0.10f, h * 0.92f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.34f * alpha),
                topLeft = Offset(center.x + w * 0.05f, center.y - h * 0.46f),
                size = Size(w * 0.10f, h * 0.92f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        DecalPattern.CYBER_CHEVRON -> {
            val chevron = Path().apply {
                moveTo(center.x - w * 0.34f, center.y - h * 0.24f)
                lineTo(center.x, center.y - h * 0.42f)
                lineTo(center.x + w * 0.34f, center.y - h * 0.24f)
            }
            drawPath(chevron, color = Color.White.copy(alpha = 0.65f * alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
        }
        DecalPattern.STARBURST -> {
            val starC = Offset(center.x, center.y - h * 0.34f)
            drawCircle(color = Color.White.copy(alpha = 0.72f * alpha), radius = w * 0.11f, center = starC)
        }
        DecalPattern.STEALTH_CLEAN -> Unit
    }

    val canopyPath = Path().apply {
        moveTo(center.x, center.y - h * 0.28f)
        lineTo(center.x + w * 0.30f, center.y - h * 0.10f)
        lineTo(center.x + w * 0.25f, center.y + h * 0.20f)
        lineTo(center.x - w * 0.25f, center.y + h * 0.20f)
        lineTo(center.x - w * 0.30f, center.y - h * 0.10f)
        close()
    }
    drawPath(
        path = canopyPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1F3B6D).copy(alpha = 0.95f * alpha),
                Color(0xFF0A1128).copy(alpha = 0.96f * alpha)
            )
        )
    )
    val spoilerTint = cosmetics.underglow.color ?: style.wingColor
    drawRoundRect(
        color = spoilerTint.copy(alpha = 0.95f * alpha),
        topLeft = Offset(center.x - w * 0.46f, center.y + h * 0.36f),
        size = Size(w * 0.92f, h * 0.075f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawCircle(color = Color.White.copy(alpha = 0.95f * alpha), radius = w * 0.08f, center = Offset(center.x - w * 0.28f, center.y - h * 0.38f))
    drawCircle(color = Color.White.copy(alpha = 0.95f * alpha), radius = w * 0.08f, center = Offset(center.x + w * 0.28f, center.y - h * 0.38f))
}

private fun DrawScope.drawSpeedStreaks(elapsed: Float, intensity: Float, color: Color) {
    for (i in 0 until 10) {
        val onLeft = i % 2 == 0
        val x = if (onLeft) size.width * (0.03f + (i * 0.014f)) else size.width * (0.97f - (i * 0.014f))
        val y = ((elapsed * (2.2f + i * 0.15f) + i * 0.27f) % 1.2f) * size.height - 90f
        drawLine(
            color = color.copy(alpha = 0.34f * intensity),
            start = Offset(x, y),
            end = Offset(x, y + 70f + intensity * 65f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawFloatingCallout(
    pos: Offset,
    callout: FloatingCallout,
    textMeasurer: TextMeasurer
) {
    val alpha = (1f - (callout.life / callout.maxLife)).coerceIn(0f, 1f)
    val layout = textMeasurer.measure(
        text = callout.text,
        style = TextStyle(
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = callout.color.copy(alpha = alpha)
        )
    )
    val left = (pos.x - layout.size.width / 2f).coerceIn(16f, size.width - layout.size.width - 16f)
    val top = pos.y.coerceIn(60f, size.height - 60f)

    drawRoundRect(
        color = Color(0xFF090E21).copy(alpha = 0.72f * alpha),
        topLeft = Offset(left - 10f, top - 4f),
        size = Size(layout.size.width + 20f, layout.size.height + 8f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawText(textLayoutResult = layout, topLeft = Offset(left, top))
}
