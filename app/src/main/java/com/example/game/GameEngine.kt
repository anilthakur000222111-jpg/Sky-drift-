package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralTurbo
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBoost
import com.example.ui.theme.MysteryAmber
import com.example.ui.theme.MysteryGold
import com.example.ui.theme.PrismaticMagenta
import com.example.ui.theme.VividViolet
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin real-time 60fps arcade racing engine supporting:
 *  - Endless Skyway, Time Attack (60s blitz + sky ring/gift time bonuses), and Boss Rush (3-boss gauntlet)
 *  - Rookie / Pro / Turbo difficulty scaling
 *  - 3 unique Sky Bosses (Sky Warden, Storm Titan, Solar Hydra + telegraphed Laser Beams)
 *  - Double-tap Sky Flight, Sky Drones, Storm Clouds, Mystery Gift Combos, and Tilt Steering
 */
class GameEngine(
    private val random: Random = Random.Default
) {
    companion object {
        val LANE_CENTERS = floatArrayOf(-0.60f, -0.20f, 0.20f, 0.60f)
        private const val MIN_PLAYER_X = -0.78f
        private const val MAX_PLAYER_X = 0.78f
        private const val PLAYER_Y = 0.78f
        private const val MIN_FUEL_TO_LAUNCH = 0.18f
        private const val ZONE_SHIFT_INTERVAL_METERS = 1200
        private const val FIRST_BOSS_METERS = 820
        private const val BOSS_INTERVAL_METERS = 1150
        private const val COMBO_WINDOW_SEC = 12f
        private const val TIME_ATTACK_START_SEC = 60f
    }

    private var nextEntityId = 1L
    private var targetPlayerX = 0f
    private var rivalSpawnTimer = 0.9f
    private var roadGiftSpawnTimer = 2.0f
    private var skyGiftSpawnTimer = 1.4f
    private var skyRingSpawnTimer = 1.0f
    private var skyDroneSpawnTimer = 1.6f
    private var stormCloudSpawnTimer = 2.4f
    private var starSpawnTimer = 0.7f
    private var scoreAccumulator = 0f
    private var distanceAccumulator = 0f
    private var nextZoneShiftMeters = ZONE_SHIFT_INTERVAL_METERS
    private var nextBossMeters = FIRST_BOSS_METERS
    private var endlessBossIndex = 0
    private var bossRushNextStageTimer = 0f

    private var world = createInitialState(
        carStyle = CarStyle.SOLAR_VIPER,
        carUpgrades = CarUpgradeLevels(),
        carCosmetics = CarCosmetics(),
        startingZone = RaceZone.NEON_COAST,
        gameMode = GameMode.ENDLESS,
        difficulty = DifficultyPreset.PRO,
        launchBoost = LaunchBoost.NONE
    )

    val currentState: RaceWorldState get() = world

    fun reset(
        carStyle: CarStyle,
        carUpgrades: CarUpgradeLevels = CarUpgradeLevels(),
        carCosmetics: CarCosmetics = CarCosmetics(),
        startingZone: RaceZone = RaceZone.NEON_COAST,
        gameMode: GameMode = GameMode.ENDLESS,
        difficulty: DifficultyPreset = DifficultyPreset.PRO,
        launchBoost: LaunchBoost = LaunchBoost.NONE
    ): RaceWorldState {
        nextEntityId = 1L
        targetPlayerX = 0f
        rivalSpawnTimer = 0.85f
        roadGiftSpawnTimer = 1.7f
        skyGiftSpawnTimer = 1.1f
        skyRingSpawnTimer = 0.85f
        skyDroneSpawnTimer = 1.45f
        stormCloudSpawnTimer = 2.2f
        starSpawnTimer = 0.55f
        scoreAccumulator = 0f
        distanceAccumulator = 0f
        nextZoneShiftMeters = ZONE_SHIFT_INTERVAL_METERS
        nextBossMeters = FIRST_BOSS_METERS
        endlessBossIndex = 0
        bossRushNextStageTimer = if (gameMode == GameMode.BOSS_RUSH) 1.4f else 0f
        world = createInitialState(
            carStyle = carStyle,
            carUpgrades = carUpgrades,
            carCosmetics = carCosmetics,
            startingZone = startingZone,
            gameMode = gameMode,
            difficulty = difficulty,
            launchBoost = launchBoost
        )
        return world
    }

    fun setPaused(paused: Boolean): RaceWorldState {
        if (world.phase == RacePhase.GAME_OVER || world.phase == RacePhase.VICTORY) return world
        world = world.copy(phase = if (paused) RacePhase.PAUSED else RacePhase.PLAYING)
        return world
    }

    fun steerByDelta(normalizedDx: Float) {
        if (world.phase != RacePhase.PLAYING) return
        targetPlayerX = (targetPlayerX + normalizedDx).coerceIn(MIN_PLAYER_X, MAX_PLAYER_X)
    }

    fun steerByTilt(tiltNormalized: Float, dtSec: Float) {
        if (world.phase != RacePhase.PLAYING) return
        if (abs(tiltNormalized) < 0.01f) return
        targetPlayerX = (targetPlayerX + tiltNormalized * 2.15f * dtSec).coerceIn(MIN_PLAYER_X, MAX_PLAYER_X)
    }

    fun onDoubleTapScreen(cuesOut: MutableList<GameCue>): RaceWorldState {
        if (world.phase != RacePhase.PLAYING) return world

        if (!world.isFlying) {
            if (world.skyFuel >= MIN_FUEL_TO_LAUNCH) {
                val burst = spawnBurstParticles(
                    x = world.playerX,
                    y = PLAYER_Y,
                    count = 24,
                    primary = ElectricCyan,
                    secondary = MysteryGold
                )
                val callout = FloatingCallout(
                    id = nextEntityId++,
                    x = world.playerX,
                    y = PLAYER_Y - 0.10f,
                    text = "SKY FLIGHT!",
                    color = ElectricCyan,
                    life = 0f,
                    maxLife = 1.15f
                )
                world = world.copy(
                    isFlying = true,
                    particles = world.particles + burst,
                    callouts = world.callouts + callout,
                    screenShake = 0.35f
                )
                cuesOut.add(GameCue.TAKEOFF)
                skyRingSpawnTimer = skyRingSpawnTimer.coerceAtMost(0.45f)
                skyGiftSpawnTimer = skyGiftSpawnTimer.coerceAtMost(0.95f)
                skyDroneSpawnTimer = skyDroneSpawnTimer.coerceAtMost(1.35f)
            } else {
                val callout = FloatingCallout(
                    id = nextEntityId++,
                    x = world.playerX,
                    y = PLAYER_Y - 0.08f,
                    text = "CHARGING WINGS...",
                    color = MysteryGold,
                    life = 0f,
                    maxLife = 0.85f
                )
                world = world.copy(callouts = world.callouts + callout)
            }
        } else {
            val burst = spawnBurstParticles(
                x = world.playerX,
                y = PLAYER_Y + 0.02f,
                count = 16,
                primary = CoralTurbo,
                secondary = Color.White
            )
            world = world.copy(
                isFlying = false,
                powerUps = world.powerUps.copy(
                    invulnerableTimer = world.powerUps.invulnerableTimer.coerceAtLeast(1.15f)
                ),
                particles = world.particles + burst,
                screenShake = 0.25f
            )
            cuesOut.add(GameCue.LANDING)
        }
        return world
    }

    fun step(dtSecRaw: Float, bestScoreBeforeRun: Int, cuesOut: MutableList<GameCue>): RaceWorldState {
        if (world.phase != RacePhase.PLAYING) return world
        val dt = dtSecRaw.coerceIn(0.001f, 0.05f)
        val upgrades = world.carUpgrades
        val diff = world.difficulty
        val mode = world.gameMode

        var powerUps = world.powerUps.copy(
            nitroTimer = (world.powerUps.nitroTimer - dt).coerceAtLeast(0f),
            magnetTimer = (world.powerUps.magnetTimer - dt).coerceAtLeast(0f),
            doubleScoreTimer = (world.powerUps.doubleScoreTimer - dt).coerceAtLeast(0f),
            slowMoTimer = (world.powerUps.slowMoTimer - dt).coerceAtLeast(0f),
            invulnerableTimer = (world.powerUps.invulnerableTimer - dt).coerceAtLeast(0f)
        )

        val elapsed = world.elapsedSec + dt
        val isNitro = powerUps.nitroTimer > 0f
        val isSlowMo = powerUps.slowMoTimer > 0f
        val scoreMultiplier = ((if (powerUps.doubleScoreTimer > 0f) 2f else 1f) * diff.scoreMultiplier)

        // Time Attack countdown
        var timeAttackRemaining = world.timeAttackRemainingSec
        if (mode == GameMode.TIME_ATTACK) {
            timeAttackRemaining = (timeAttackRemaining - dt).coerceAtLeast(0f)
            if (timeAttackRemaining <= 0f) {
                world = world.copy(
                    phase = RacePhase.GAME_OVER,
                    timeAttackRemainingSec = 0f,
                    isNewBest = world.score > bestScoreBeforeRun && world.score > 0
                )
                cuesOut.add(GameCue.ZONE_SHIFT)
                return world
            }
        }

        var comboCount = world.mysteryComboCount
        var comboTimer = (world.mysteryComboTimer - dt).coerceAtLeast(0f)
        if (comboTimer <= 0f) comboCount = 0
        var maxCombo = world.maxComboThisRun
        var overdriveTriggers = world.overdriveTriggers

        val steerDiff = targetPlayerX - world.playerX
        val nextPlayerX = (world.playerX + steerDiff * (16f * dt).coerceAtMost(1f))
            .coerceIn(MIN_PLAYER_X, MAX_PLAYER_X)
        val desiredTilt = (steerDiff * 3.8f).coerceIn(-1f, 1f)
        val nextTilt = world.steerTilt + (desiredTilt - world.steerTilt) * (12f * dt).coerceAtMost(1f)

        var isFlying = world.isFlying
        var skyFuel = world.skyFuel
        var skyFlightSeconds = world.skyFlightSeconds

        if (isFlying) {
            skyFlightSeconds += dt
            val baseDrain = if (isNitro) 0.072f else 0.130f
            skyFuel = (skyFuel - baseDrain * upgrades.wingsDrainMultiplier * diff.fuelDrainScale * dt).coerceAtLeast(0f)
            if (skyFuel <= 0f) {
                isFlying = false
                powerUps = powerUps.copy(invulnerableTimer = powerUps.invulnerableTimer.coerceAtLeast(1.35f))
                cuesOut.add(GameCue.LANDING)
            }
        } else {
            skyFuel = (skyFuel + 0.095f * upgrades.wingsRechargeMultiplier * dt).coerceAtMost(1f)
        }

        val targetAltitude = if (isFlying) 1f else 0f
        val nextAltitude = world.altitude + (targetAltitude - world.altitude) * (6.8f * dt).coerceAtMost(1f)

        val difficultyRamp = (elapsed * 0.011f).coerceAtMost(0.85f)
        val baseWorldSpeed = (0.62f + difficultyRamp) * upgrades.speedBonusMultiplier * diff.speedScale
        val flightSpeedBoost = if (nextAltitude > 0.35f) 1.22f else 1f
        val nitroSpeedBoost = if (isNitro) 1.65f else 1f
        val worldSpeed = baseWorldSpeed * flightSpeedBoost * nitroSpeedBoost
        val speedKmh = (worldSpeed * 225f).toInt().coerceIn(135, 480)

        val roadScroll = (world.roadScrollOffset + worldSpeed * dt * 2.15f) % 1f

        distanceAccumulator += worldSpeed * dt * 42f
        val addedMeters = distanceAccumulator.toInt()
        distanceAccumulator -= addedMeters

        scoreAccumulator += worldSpeed * dt * 58f * scoreMultiplier * (if (isFlying) 1.35f else 1f)
        val addedScore = scoreAccumulator.toInt()
        scoreAccumulator -= addedScore

        var score = world.score + addedScore
        val distanceMeters = world.distanceMeters + addedMeters
        var starsCollected = world.starsCollected
        var skyRingsPassed = world.skyRingsPassed
        var nearMissCount = world.nearMissCount
        var bossesDefeated = world.bossesDefeated
        var bossRushStage = world.bossRushStage
        var bossRushWon = false
        var screenShake = (world.screenShake - dt * 1.8f).coerceAtLeast(0f)

        // Dynamic Weather Zone Shifting
        var currentZone = world.currentZone
        var previousZone = world.previousZone
        var zoneBlend = (world.zoneBlend + dt * 0.75f).coerceAtMost(1f)
        var zoneBanner = world.zoneBanner?.let { zb ->
            val nextT = zb.elapsedSec + dt
            if (nextT >= zb.durationSec) null else zb.copy(elapsedSec = nextT)
        }

        if (distanceMeters >= nextZoneShiftMeters) {
            nextZoneShiftMeters += ZONE_SHIFT_INTERVAL_METERS
            previousZone = currentZone
            currentZone = currentZone.nextZone()
            zoneBlend = 0f
            zoneBanner = ZoneTransitionBanner(zone = currentZone, elapsedSec = 0f)
            cuesOut.add(GameCue.ZONE_SHIFT)
        }

        val particles = world.particles.mapNotNull { p ->
            val nextLife = p.life + dt
            if (nextLife >= p.maxLife) null
            else p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, life = nextLife)
        }.toMutableList()

        if (random.nextFloat() < (if (isNitro || isFlying) 0.92f else 0.55f)) {
            val trailColor = when {
                isNitro -> MysteryGold
                isFlying -> world.carStyle.wingColor
                else -> world.carCosmetics.underglow.color ?: world.carStyle.trailColor
            }
            particles.add(
                GameParticle(
                    x = nextPlayerX + (random.nextFloat() - 0.5f) * 0.07f,
                    y = PLAYER_Y + 0.065f - nextAltitude * 0.03f,
                    vx = (random.nextFloat() - 0.5f) * 0.14f,
                    vy = worldSpeed * 0.72f + 0.15f,
                    color = trailColor,
                    size = if (isNitro) 9f else 6f,
                    life = 0f,
                    maxLife = 0.28f
                )
            )
            if (isFlying && nextAltitude > 0.4f) {
                for (side in floatArrayOf(-0.18f, 0.18f)) {
                    particles.add(
                        GameParticle(
                            x = nextPlayerX + side,
                            y = PLAYER_Y + 0.01f - nextAltitude * 0.04f,
                            vx = side * 0.08f,
                            vy = worldSpeed * 0.85f,
                            color = ElectricCyan,
                            size = 4.5f,
                            life = 0f,
                            maxLife = 0.34f
                        )
                    )
                }
            }
        }

        val callouts = world.callouts.mapNotNull { c ->
            val nextLife = c.life + dt
            if (nextLife >= c.maxLife) null
            else c.copy(y = c.y - dt * 0.14f, life = nextLife)
        }.toMutableList()

        var activeBanner = world.activeRevealBanner?.let { banner ->
            val nextElapsed = banner.elapsedSec + dt
            if (nextElapsed >= banner.durationSec) null else banner.copy(elapsedSec = nextElapsed)
        }

        val cloudSpeedMultiplier = 0.24f + nextAltitude * 1.05f
        val clouds = world.clouds.map { cloud ->
            val nextY = cloud.y + worldSpeed * cloud.speedFactor * cloudSpeedMultiplier * dt
            if (nextY > 1.25f) {
                cloud.copy(
                    x = random.nextFloat() * 2.2f - 1.1f,
                    y = -0.28f - random.nextFloat() * 0.25f,
                    radiusFactor = 0.12f + random.nextFloat() * 0.16f
                )
            } else {
                cloud.copy(y = nextY)
            }
        }

        val rivals = world.rivals.toMutableList()
        val mysteryBoxes = world.mysteryBoxes.toMutableList()
        val skyRings = world.skyRings.toMutableList()
        val skyDrones = world.skyDrones.toMutableList()
        val stormClouds = world.stormClouds.toMutableList()
        val empMines = world.empMines.toMutableList()
        val bossLasers = world.bossLasers.toMutableList()
        val starCoins = world.starCoins.toMutableList()

        // Multi-Boss Lifecycle (Endless rotating bosses + Boss Rush 3-stage gauntlet)
        var activeBoss = world.activeBoss
        if (activeBoss == null) {
            if (mode == GameMode.BOSS_RUSH) {
                bossRushNextStageTimer -= dt
                if (bossRushNextStageTimer <= 0f && bossRushStage < 3) {
                    bossRushStage += 1
                    val nextType = BossType.entries[bossRushStage - 1]
                    activeBoss = BossInterceptorState(
                        type = nextType,
                        rushStage = bossRushStage,
                        maxCores = nextType.maxCores,
                        coresRemaining = nextType.maxCores,
                        remainingSec = nextType.durationSec
                    )
                    cuesOut.add(GameCue.BOSS_ALERT)
                    callouts.add(
                        FloatingCallout(
                            id = nextEntityId++,
                            x = 0f,
                            y = 0.36f,
                            text = "STAGE $bossRushStage: ${nextType.displayName}!",
                            color = nextType.primaryColor,
                            life = 0f,
                            maxLife = 1.65f
                        )
                    )
                    screenShake = 0.45f
                }
            } else if (mode == GameMode.ENDLESS && distanceMeters >= nextBossMeters) {
                nextBossMeters += BOSS_INTERVAL_METERS
                val nextType = BossType.entries[endlessBossIndex % BossType.entries.size]
                endlessBossIndex += 1
                activeBoss = BossInterceptorState(
                    type = nextType,
                    rushStage = 0,
                    maxCores = nextType.maxCores,
                    coresRemaining = nextType.maxCores,
                    remainingSec = nextType.durationSec
                )
                cuesOut.add(GameCue.BOSS_ALERT)
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = 0f,
                        y = 0.36f,
                        text = "${nextType.displayName} INCOMING!",
                        color = nextType.primaryColor,
                        life = 0f,
                        maxLife = 1.65f
                    )
                )
                screenShake = 0.45f
            }
        }

        if (activeBoss != null) {
            val bossX = sin(elapsed * (1.45f * diff.speedScale)) * 0.58f
            val nextRemaining = activeBoss.remainingSec - dt
            var nextAttackTimer = activeBoss.attackTimerSec - dt
            var nextCoreTimer = activeBoss.coreDropTimerSec - dt
            val nextFlash = (activeBoss.hitFlashSec - dt).coerceAtLeast(0f)

            if (nextAttackTimer <= 0f) {
                when (activeBoss.type) {
                    BossType.SKY_WARDEN -> {
                        val dropLane = LANE_CENTERS.minByOrNull { abs(it - bossX) } ?: 0f
                        empMines.add(EmpMine(id = nextEntityId++, x = dropLane, y = activeBoss.y + 0.06f, pulsePhase = 0f))
                        nextAttackTimer = (1.35f / diff.spawnScale) + random.nextFloat() * 0.45f
                    }
                    BossType.STORM_TITAN -> {
                        // Summons twin crackling storm cloud thunderheads + a road EMP strike!
                        val laneA = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
                        stormClouds.add(
                            StormCloud(
                                id = nextEntityId++,
                                x = laneA,
                                y = activeBoss.y + 0.04f,
                                radiusNorm = 0.24f,
                                lightningPhase = 0f
                            )
                        )
                        val laneB = LANE_CENTERS.minByOrNull { abs(it - bossX) } ?: 0f
                        bossLasers.add(BossLaserBeam(id = nextEntityId++, laneX = laneB, elapsedSec = 0f))
                        nextAttackTimer = (1.65f / diff.spawnScale) + random.nextFloat() * 0.45f
                    }
                    BossType.SOLAR_HYDRA -> {
                        // Fires twin sweeping solar laser beams + deploys a Sky Drone escort!
                        val idx = random.nextInt(LANE_CENTERS.size)
                        val lane1 = LANE_CENTERS[idx]
                        val lane2 = LANE_CENTERS[(idx + 2) % LANE_CENTERS.size]
                        bossLasers.add(BossLaserBeam(id = nextEntityId++, laneX = lane1, elapsedSec = 0f))
                        bossLasers.add(BossLaserBeam(id = nextEntityId++, laneX = lane2, elapsedSec = 0f))
                        if (random.nextFloat() < 0.65f) {
                            skyDrones.add(
                                SkyDrone(
                                    id = nextEntityId++,
                                    x = bossX,
                                    y = activeBoss.y + 0.05f,
                                    baseLaneX = bossX.coerceIn(-0.6f, 0.6f),
                                    patrolPhase = 0f,
                                    patrolWidth = 0.22f
                                )
                            )
                        }
                        nextAttackTimer = (1.85f / diff.spawnScale) + random.nextFloat() * 0.50f
                    }
                }
            }

            if (nextCoreTimer <= 0f) {
                val laneX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
                mysteryBoxes.add(
                    MysteryGiftBox(
                        id = nextEntityId++,
                        x = laneX,
                        y = activeBoss.y + 0.05f,
                        tier = GiftBoxTier.BOSS_CORE,
                        bobPhase = 0f
                    )
                )
                nextCoreTimer = if (mode == GameMode.BOSS_RUSH) 2.7f else 3.2f
            }

            if (nextRemaining <= 0f) {
                bossesDefeated += 1
                val bounty = (2000 * scoreMultiplier).toInt()
                score += bounty
                starsCollected += 20
                particles.addAll(
                    spawnBurstParticles(bossX, activeBoss.y, 40, MysteryGold, activeBoss.type.primaryColor)
                )
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = 0f,
                        y = 0.30f,
                        text = "${activeBoss.type.displayName} CLEARED!",
                        color = MysteryGold,
                        life = 0f,
                        maxLife = 1.5f
                    )
                )
                cuesOut.add(GameCue.BOSS_DEFEATED)
                activeBoss = null
                if (mode == GameMode.BOSS_RUSH) {
                    if (bossRushStage >= 3) {
                        bossRushWon = true
                        score += (3000 * scoreMultiplier).toInt()
                        starsCollected += 100
                    } else {
                        bossRushNextStageTimer = 2.0f
                    }
                }
            } else {
                activeBoss = activeBoss.copy(
                    x = bossX,
                    remainingSec = nextRemaining,
                    attackTimerSec = nextAttackTimer,
                    coreDropTimerSec = nextCoreTimer,
                    hitFlashSec = nextFlash
                )
            }
        }

        // Spawn Highway Rival Traffic
        rivalSpawnTimer -= dt
        if (rivalSpawnTimer <= 0f) {
            spawnRival(rivals, difficultyRamp)
            rivalSpawnTimer = ((1.12f - difficultyRamp * 0.48f) / diff.spawnScale).coerceAtLeast(0.42f) +
                random.nextFloat() * 0.30f
        }

        // Spawn Floating Road Mystery Gift Boxes
        roadGiftSpawnTimer -= dt
        if (roadGiftSpawnTimer <= 0f) {
            val laneX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            mysteryBoxes.add(
                MysteryGiftBox(
                    id = nextEntityId++,
                    x = laneX,
                    y = -0.14f,
                    tier = GiftBoxTier.ROAD_GOLD,
                    bobPhase = random.nextFloat() * 6.28f
                )
            )
            roadGiftSpawnTimer = if (mode == GameMode.TIME_ATTACK) 2.7f + random.nextFloat() * 1.4f
            else 3.4f + random.nextFloat() * 2.1f
        }

        // Spawn Rare Sky Vault Prismatic Mystery Gift Boxes
        skyGiftSpawnTimer -= dt
        if (skyGiftSpawnTimer <= 0f && (isFlying || random.nextFloat() < 0.35f)) {
            val laneX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            mysteryBoxes.add(
                MysteryGiftBox(
                    id = nextEntityId++,
                    x = laneX,
                    y = -0.16f,
                    tier = GiftBoxTier.SKY_PRISMATIC,
                    bobPhase = random.nextFloat() * 6.28f
                )
            )
            skyGiftSpawnTimer = if (isFlying) 2.0f + random.nextFloat() * 1.2f else 4.6f
        }

        // Spawn Golden Sky Boost Rings
        skyRingSpawnTimer -= dt
        if (isFlying && skyRingSpawnTimer <= 0f) {
            val ringX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            skyRings.add(SkyRing(id = nextEntityId++, x = ringX, y = -0.14f))
            val timeAttackBoost = if (mode == GameMode.TIME_ATTACK) 1.25f else 1f
            skyRingSpawnTimer = (1.35f / (currentZone.ringRateMultiplier * timeAttackBoost)) + random.nextFloat() * 0.55f
        }

        // Spawn Patrolling Sky Drones
        skyDroneSpawnTimer -= dt
        if (isFlying && skyDroneSpawnTimer <= 0f) {
            val baseLane = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            skyDrones.add(
                SkyDrone(
                    id = nextEntityId++,
                    x = baseLane,
                    y = -0.15f,
                    baseLaneX = baseLane,
                    patrolPhase = random.nextFloat() * 6.28f,
                    patrolWidth = 0.16f + random.nextFloat() * 0.12f
                )
            )
            skyDroneSpawnTimer = ((1.95f - difficultyRamp * 0.45f) / diff.spawnScale).coerceAtLeast(1.0f) +
                random.nextFloat() * 0.65f
        }

        // Spawn Lightning Storm Clouds
        stormCloudSpawnTimer -= dt
        if (isFlying && stormCloudSpawnTimer <= 0f) {
            val laneX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            stormClouds.add(
                StormCloud(
                    id = nextEntityId++,
                    x = laneX,
                    y = -0.18f,
                    radiusNorm = 0.20f + random.nextFloat() * 0.06f,
                    lightningPhase = random.nextFloat() * 6.28f
                )
            )
            stormCloudSpawnTimer = (2.8f / (currentZone.stormRateMultiplier * diff.spawnScale)) + random.nextFloat() * 1.0f
        }

        // Spawn Star Coins
        starSpawnTimer -= dt
        if (starSpawnTimer <= 0f) {
            val laneX = LANE_CENTERS[random.nextInt(LANE_CENTERS.size)]
            val spawnInSky = isFlying || (random.nextFloat() < 0.25f)
            for (i in 0..2) {
                starCoins.add(
                    StarCoin(
                        id = nextEntityId++,
                        x = laneX,
                        y = -0.12f - i * 0.095f,
                        isSkyStar = spawnInSky,
                        spinPhase = i * 0.7f
                    )
                )
            }
            starSpawnTimer = 1.65f + random.nextFloat() * 0.9f
        }

        val giftsCollectedThisRun = world.giftsCollectedThisRun.toMutableList()
        val isMagnet = powerUps.magnetTimer > 0f
        val durationBoost = upgrades.nitroDurationMultiplier

        // Move & collect Floating Mystery Gift Boxes
        val updatedBoxes = mutableListOf<MysteryGiftBox>()
        for (box in mysteryBoxes) {
            var bx = box.x
            val by = box.y + worldSpeed * (if (box.tier == GiftBoxTier.ROAD_GOLD) 0.78f else 0.90f) * dt
            val reachableAtAltitude = when (box.tier) {
                GiftBoxTier.ROAD_GOLD -> nextAltitude < 0.55f
                GiftBoxTier.SKY_PRISMATIC -> nextAltitude > 0.35f
                GiftBoxTier.BOSS_CORE -> true
            }

            if (isMagnet && reachableAtAltitude && abs(by - PLAYER_Y) < 0.38f) {
                bx += (nextPlayerX - bx) * (7.8f * dt).coerceAtMost(1f)
            }

            val hit = reachableAtAltitude && abs(bx - nextPlayerX) < 0.195f && abs(by - PLAYER_Y) < 0.105f
            if (hit) {
                comboCount += 1
                comboTimer = COMBO_WINDOW_SEC
                if (comboCount > maxCombo) maxCombo = comboCount

                if (mode == GameMode.TIME_ATTACK) {
                    timeAttackRemaining = (timeAttackRemaining + 2f).coerceAtMost(99f)
                }

                val reward = rollMysteryReward(box.tier, comboCount)
                giftsCollectedThisRun.add(reward)
                activeBanner = MysteryRevealBanner(reward = reward, tier = box.tier, elapsedSec = 0f)

                when (reward) {
                    MysteryRewardType.SKY_WINGS_OVERDRIVE -> {
                        skyFuel = 1f
                        if (!isFlying) {
                            isFlying = true
                            cuesOut.add(GameCue.TAKEOFF)
                        }
                        score += (250 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.PLASMA_SHIELD -> {
                        powerUps = powerUps.copy(hasShield = true)
                        score += (200 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.MEGA_NITRO -> {
                        powerUps = powerUps.copy(nitroTimer = powerUps.nitroTimer.coerceAtLeast(5.5f * durationBoost))
                        score += (250 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.STAR_MAGNET -> {
                        powerUps = powerUps.copy(magnetTimer = powerUps.magnetTimer.coerceAtLeast(8.0f * durationBoost))
                        score += (180 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.DOUBLE_SCORE -> {
                        powerUps = powerUps.copy(doubleScoreTimer = powerUps.doubleScoreTimer.coerceAtLeast(10.0f * durationBoost))
                        score += (200 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.CHRONOS_SLOW -> {
                        powerUps = powerUps.copy(slowMoTimer = powerUps.slowMoTimer.coerceAtLeast(6.0f * durationBoost))
                        score += (200 * scoreMultiplier).toInt()
                    }
                    MysteryRewardType.CELESTIAL_JACKPOT -> {
                        score += (1200 * scoreMultiplier).toInt()
                        starsCollected += 15
                        skyFuel = 1f
                    }
                }

                if (comboCount > 0 && comboCount % 3 == 0) {
                    overdriveTriggers += 1
                    score += (500 * scoreMultiplier).toInt()
                    starsCollected += 5
                    powerUps = powerUps.copy(
                        nitroTimer = powerUps.nitroTimer.coerceAtLeast(4.5f * durationBoost),
                        magnetTimer = powerUps.magnetTimer.coerceAtLeast(6.5f * durationBoost),
                        doubleScoreTimer = powerUps.doubleScoreTimer.coerceAtLeast(7.5f * durationBoost)
                    )
                    callouts.add(
                        FloatingCallout(
                            id = nextEntityId++,
                            x = nextPlayerX,
                            y = PLAYER_Y - 0.14f,
                            text = "MYSTERY ${comboCount}× OVERDRIVE!",
                            color = MysteryGold,
                            life = 0f,
                            maxLife = 1.45f
                        )
                    )
                    cuesOut.add(GameCue.COMBO_OVERDRIVE)
                }

                // Damage active Boss on Boss Mystery Core collection
                if (box.tier == GiftBoxTier.BOSS_CORE && activeBoss != null) {
                    val leftCores = activeBoss.coresRemaining - 1
                    if (leftCores <= 0) {
                        bossesDefeated += 1
                        val bounty = (2500 * scoreMultiplier).toInt()
                        score += bounty
                        starsCollected += 25
                        particles.addAll(
                            spawnBurstParticles(activeBoss.x, activeBoss.y, 44, MysteryGold, activeBoss.type.primaryColor)
                        )
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = 0f,
                                y = 0.30f,
                                text = "${activeBoss.type.displayName} DEFEATED!",
                                color = MysteryGold,
                                life = 0f,
                                maxLife = 1.65f
                            )
                        )
                        screenShake = 0.65f
                        cuesOut.add(GameCue.BOSS_DEFEATED)
                        activeBoss = null
                        if (mode == GameMode.BOSS_RUSH) {
                            if (bossRushStage >= 3) {
                                bossRushWon = true
                                score += (3000 * scoreMultiplier).toInt()
                                starsCollected += 100
                            } else {
                                bossRushNextStageTimer = 2.0f
                            }
                        }
                    } else {
                        activeBoss = activeBoss.copy(coresRemaining = leftCores, hitFlashSec = 0.35f)
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = activeBoss.x,
                                y = activeBoss.y + 0.08f,
                                text = "BOSS HIT! ($leftCores LEFT)",
                                color = activeBoss.type.primaryColor,
                                life = 0f,
                                maxLife = 1.15f
                            )
                        )
                    }
                }

                particles.addAll(
                    spawnBurstParticles(
                        x = bx,
                        y = by,
                        count = if (reward.rarity == MysteryRarity.LEGENDARY) 34 else 22,
                        primary = reward.accentColor,
                        secondary = MysteryGold
                    )
                )
                val label = if (mode == GameMode.TIME_ATTACK) "${reward.shortLabel} +2s" else reward.shortLabel
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = bx,
                        y = by - 0.06f,
                        text = label,
                        color = reward.accentColor,
                        life = 0f,
                        maxLife = 1.25f
                    )
                )
                screenShake = if (reward.rarity == MysteryRarity.LEGENDARY) 0.45f else 0.22f
                cuesOut.add(
                    if (reward.rarity == MysteryRarity.LEGENDARY) GameCue.MYSTERY_LEGENDARY
                    else GameCue.MYSTERY_GIFT
                )
            } else if (by < 1.22f) {
                updatedBoxes.add(box.copy(x = bx, y = by, bobPhase = box.bobPhase + dt * 4.5f))
            }
        }

        // Move & collect Golden Sky Boost Rings (+3s in Time Attack!)
        val updatedRings = mutableListOf<SkyRing>()
        for (ring in skyRings) {
            val ry = ring.y + worldSpeed * 0.98f * dt
            var passed = ring.passed
            if (!passed && nextAltitude > 0.42f && abs(ring.x - nextPlayerX) < 0.24f && abs(ry - PLAYER_Y) < 0.085f) {
                passed = true
                skyRingsPassed += 1
                val pts = (300 * scoreMultiplier).toInt()
                score += pts
                skyFuel = (skyFuel + 0.22f).coerceAtMost(1f)
                starsCollected += 2
                if (mode == GameMode.TIME_ATTACK) {
                    timeAttackRemaining = (timeAttackRemaining + 3f).coerceAtMost(99f)
                }
                particles.addAll(spawnBurstParticles(ring.x, ry, 18, MysteryGold, ElectricCyan))
                val text = if (mode == GameMode.TIME_ATTACK) "SKY RING +3s!" else "SKY RING +$pts"
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = ring.x,
                        y = ry - 0.06f,
                        text = text,
                        color = MysteryGold,
                        life = 0f,
                        maxLife = 1.0f
                    )
                )
                cuesOut.add(GameCue.SKY_RING)
            }
            if (ry < 1.22f) updatedRings.add(ring.copy(y = ry, passed = passed))
        }

        val slowFactor = if (isSlowMo) 0.50f else 1.0f
        var crashed = false

        // Update Telegraphed Boss Laser Beams (Storm Titan & Solar Hydra!)
        val updatedLasers = mutableListOf<BossLaserBeam>()
        for (laser in bossLasers) {
            val nextLaser = laser.copy(elapsedSec = laser.elapsedSec + dt)
            if (nextLaser.isFiring && !nextLaser.hitPlayer && abs(nextLaser.laneX - nextPlayerX) < 0.16f) {
                val marked = nextLaser.copy(hitPlayer = true)
                when {
                    isNitro || powerUps.invulnerableTimer > 0f -> {
                        particles.addAll(spawnBurstParticles(nextPlayerX, PLAYER_Y, 16, MysteryAmber, Color.White))
                    }
                    powerUps.hasShield -> {
                        powerUps = powerUps.copy(hasShield = false, invulnerableTimer = 1.15f)
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "SHIELD BLOCKED BEAM!",
                                color = ElectricCyan,
                                life = 0f,
                                maxLife = 1.1f
                            )
                        )
                        screenShake = 0.42f
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                    }
                    nextAltitude > 0.45f -> {
                        // Flying in sky: beam knocks car down with turbulence instead of instant KO
                        isFlying = false
                        skyFuel = (skyFuel - 0.35f).coerceAtLeast(0f)
                        powerUps = powerUps.copy(invulnerableTimer = 1.15f)
                        screenShake = 0.50f
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "LASER HIT! DIVE!",
                                color = MysteryAmber,
                                life = 0f,
                                maxLife = 1.1f
                            )
                        )
                        cuesOut.add(GameCue.TURBULENCE)
                    }
                    else -> {
                        crashed = true
                        particles.addAll(spawnBurstParticles(nextPlayerX, PLAYER_Y, 34, MysteryAmber, DangerCrimson))
                        screenShake = 0.85f
                        cuesOut.add(GameCue.CRASH)
                    }
                }
                if (!marked.isExpired) updatedLasers.add(marked)
            } else if (!nextLaser.isExpired) {
                updatedLasers.add(nextLaser)
            }
        }

        // Move & handle Sky Patrol Drones
        val updatedDrones = mutableListOf<SkyDrone>()
        for (drone in skyDrones) {
            val nextPhase = drone.patrolPhase + dt * 2.7f * slowFactor
            val dx = (drone.baseLaneX + sin(nextPhase) * drone.patrolWidth).coerceIn(-0.76f, 0.76f)
            val dy = drone.y + worldSpeed * 0.86f * slowFactor * dt
            var nearMissed = drone.nearMissed
            val airborne = nextAltitude > 0.40f

            if (airborne && abs(dx - nextPlayerX) < 0.16f && abs(dy - PLAYER_Y) < 0.085f) {
                when {
                    isNitro || powerUps.invulnerableTimer > 0f -> {
                        val pts = (300 * scoreMultiplier).toInt()
                        score += pts
                        particles.addAll(spawnBurstParticles(dx, dy, 22, CoralTurbo, ElectricCyan))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = dx,
                                y = dy - 0.05f,
                                text = "DRONE SMASH +$pts",
                                color = CoralTurbo,
                                life = 0f,
                                maxLife = 0.95f
                            )
                        )
                        screenShake = 0.30f
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    powerUps.hasShield -> {
                        powerUps = powerUps.copy(hasShield = false, invulnerableTimer = 1.15f)
                        particles.addAll(spawnBurstParticles(dx, dy, 24, ElectricCyan, Color.White))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "SHIELD BLOCKED DRONE!",
                                color = ElectricCyan,
                                life = 0f,
                                maxLife = 1.1f
                            )
                        )
                        screenShake = 0.40f
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    else -> {
                        isFlying = false
                        skyFuel = (skyFuel - 0.38f).coerceAtLeast(0f)
                        powerUps = powerUps.copy(invulnerableTimer = 1.2f)
                        particles.addAll(spawnBurstParticles(dx, dy, 26, DangerCrimson, MysteryGold))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "DRONE HIT! DIVE LANDING",
                                color = DangerCrimson,
                                life = 0f,
                                maxLife = 1.15f
                            )
                        )
                        screenShake = 0.55f
                        cuesOut.add(GameCue.TURBULENCE)
                        continue
                    }
                }
            } else if (airborne && !nearMissed && dy > PLAYER_Y + 0.03f && abs(dx - nextPlayerX) < 0.34f) {
                nearMissed = true
                nearMissCount += 1
                val pts = (180 * scoreMultiplier).toInt()
                score += pts
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = nextPlayerX,
                        y = PLAYER_Y - 0.08f,
                        text = "SKY DODGE +$pts",
                        color = ElectricCyan,
                        life = 0f,
                        maxLife = 0.9f
                    )
                )
                cuesOut.add(GameCue.NEAR_MISS)
            }

            if (dy < 1.24f) {
                updatedDrones.add(drone.copy(x = dx, y = dy, patrolPhase = nextPhase, nearMissed = nearMissed))
            }
        }

        // Move & handle Storm Clouds
        val updatedStorms = mutableListOf<StormCloud>()
        for (storm in stormClouds) {
            val sy = storm.y + worldSpeed * 0.72f * dt
            var zapped = storm.zappedPlayer
            val airborne = nextAltitude > 0.42f

            if (airborne && !zapped && abs(storm.x - nextPlayerX) < storm.radiusNorm * 0.85f && abs(sy - PLAYER_Y) < 0.095f) {
                zapped = true
                if (!isNitro && !powerUps.hasShield && powerUps.invulnerableTimer <= 0f) {
                    skyFuel = (skyFuel - 0.22f).coerceAtLeast(0f)
                    screenShake = 0.42f
                    particles.addAll(spawnBurstParticles(nextPlayerX, PLAYER_Y, 16, VividViolet, Color.White))
                    callouts.add(
                        FloatingCallout(
                            id = nextEntityId++,
                            x = nextPlayerX,
                            y = PLAYER_Y - 0.09f,
                            text = "STORM TURBULENCE!",
                            color = VividViolet,
                            life = 0f,
                            maxLife = 1.0f
                        )
                    )
                    cuesOut.add(GameCue.TURBULENCE)
                }
            }
            if (sy < 1.26f) {
                updatedStorms.add(storm.copy(y = sy, lightningPhase = storm.lightningPhase + dt * 9f, zappedPlayer = zapped))
            }
        }

        // Move & collect Star Coins
        val updatedStars = mutableListOf<StarCoin>()
        for (star in starCoins) {
            var sx = star.x
            val sy = star.y + worldSpeed * (if (star.isSkyStar) 0.90f else 0.78f) * dt
            val reachable = if (star.isSkyStar) nextAltitude > 0.35f else nextAltitude < 0.55f

            if (isMagnet && reachable && abs(sy - PLAYER_Y) < 0.40f) {
                sx += (nextPlayerX - sx) * (9.5f * dt).coerceAtMost(1f)
            }

            if (reachable && abs(sx - nextPlayerX) < 0.16f && abs(sy - PLAYER_Y) < 0.09f) {
                starsCollected += if (diff == DifficultyPreset.TURBO) 2 else 1
                score += (60 * scoreMultiplier).toInt()
                particles.addAll(spawnBurstParticles(sx, sy, 8, MysteryGold, Color.White))
                cuesOut.add(GameCue.STAR_PICKUP)
            } else if (sy < 1.22f) {
                updatedStars.add(star.copy(x = sx, y = sy, spinPhase = star.spinPhase + dt * 5.2f))
            }
        }

        // Move Boss EMP Mines on Highway
        val onGround = nextAltitude < 0.38f
        val updatedMines = mutableListOf<EmpMine>()
        for (mine in empMines) {
            val my = mine.y + worldSpeed * 0.80f * slowFactor * dt
            if (onGround && abs(mine.x - nextPlayerX) < 0.15f && abs(my - PLAYER_Y) < 0.08f) {
                when {
                    isNitro || powerUps.invulnerableTimer > 0f -> {
                        particles.addAll(spawnBurstParticles(mine.x, my, 18, DangerCrimson, MysteryGold))
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    powerUps.hasShield -> {
                        powerUps = powerUps.copy(hasShield = false, invulnerableTimer = 1.2f)
                        particles.addAll(spawnBurstParticles(mine.x, my, 24, ElectricCyan, Color.White))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "SHIELD BLOCKED EMP!",
                                color = ElectricCyan,
                                life = 0f,
                                maxLife = 1.1f
                            )
                        )
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    else -> {
                        crashed = true
                        particles.addAll(spawnBurstParticles(nextPlayerX, PLAYER_Y, 36, DangerCrimson, MysteryGold))
                        screenShake = 0.85f
                        cuesOut.add(GameCue.CRASH)
                    }
                }
            }
            if (my < 1.22f) updatedMines.add(mine.copy(y = my, pulsePhase = mine.pulsePhase + dt * 8f))
        }

        // Move Rival Traffic
        val updatedRivals = mutableListOf<RivalCar>()
        for (rival in rivals) {
            val ry = rival.y + worldSpeed * rival.speedFactor * slowFactor * dt
            var nearMissed = rival.nearMissed

            val hitX = abs(rival.x - nextPlayerX) < 0.165f
            val hitY = abs(ry - PLAYER_Y) < (if (rival.kind == RivalKind.TRUCK) 0.125f else 0.098f)

            if (onGround && hitX && hitY) {
                when {
                    isNitro || powerUps.invulnerableTimer > 0f -> {
                        val pts = (200 * scoreMultiplier).toInt()
                        score += pts
                        particles.addAll(spawnBurstParticles(rival.x, ry, 20, CoralTurbo, MysteryGold))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = rival.x,
                                y = ry - 0.05f,
                                text = "SMASH +$pts",
                                color = CoralTurbo,
                                life = 0f,
                                maxLife = 0.9f
                            )
                        )
                        screenShake = 0.30f
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    powerUps.hasShield -> {
                        powerUps = powerUps.copy(hasShield = false, invulnerableTimer = 1.2f)
                        particles.addAll(spawnBurstParticles(rival.x, ry, 26, ElectricCyan, Color.White))
                        callouts.add(
                            FloatingCallout(
                                id = nextEntityId++,
                                x = nextPlayerX,
                                y = PLAYER_Y - 0.10f,
                                text = "SHIELD SAVED!",
                                color = ElectricCyan,
                                life = 0f,
                                maxLife = 1.15f
                            )
                        )
                        screenShake = 0.45f
                        cuesOut.add(GameCue.SHIELD_BOUNCE)
                        continue
                    }
                    else -> {
                        crashed = true
                        particles.addAll(spawnBurstParticles(nextPlayerX, PLAYER_Y, 36, CoralTurbo, MysteryGold))
                        screenShake = 0.85f
                        cuesOut.add(GameCue.CRASH)
                    }
                }
            } else if (onGround && !nearMissed && ry > PLAYER_Y + 0.03f && abs(rival.x - nextPlayerX) < 0.34f) {
                nearMissed = true
                nearMissCount += 1
                val bonus = (150 * scoreMultiplier).toInt()
                score += bonus
                skyFuel = (skyFuel + 0.08f).coerceAtMost(1f)
                callouts.add(
                    FloatingCallout(
                        id = nextEntityId++,
                        x = nextPlayerX,
                        y = PLAYER_Y - 0.09f,
                        text = "NEAR MISS +$bonus",
                        color = EmeraldBoost,
                        life = 0f,
                        maxLife = 0.9f
                    )
                )
                cuesOut.add(GameCue.NEAR_MISS)
            }

            if (ry < 1.26f) updatedRivals.add(rival.copy(y = ry, nearMissed = nearMissed))
        }

        val nextPhase = when {
            bossRushWon -> RacePhase.VICTORY
            crashed -> RacePhase.GAME_OVER
            else -> RacePhase.PLAYING
        }

        world = world.copy(
            phase = nextPhase,
            timeAttackRemainingSec = timeAttackRemaining,
            bossRushStage = bossRushStage,
            currentZone = currentZone,
            previousZone = previousZone,
            zoneBlend = zoneBlend,
            zoneBanner = zoneBanner,
            playerX = nextPlayerX,
            steerTilt = nextTilt,
            isFlying = isFlying,
            altitude = nextAltitude,
            skyFuel = skyFuel,
            speedKmh = speedKmh,
            roadScrollOffset = roadScroll,
            distanceMeters = distanceMeters,
            score = score,
            starsCollected = starsCollected,
            skyFlightSeconds = skyFlightSeconds,
            skyRingsPassed = skyRingsPassed,
            nearMissCount = nearMissCount,
            bossesDefeated = bossesDefeated,
            mysteryComboCount = comboCount,
            mysteryComboTimer = comboTimer,
            maxComboThisRun = maxCombo,
            overdriveTriggers = overdriveTriggers,
            giftsCollectedThisRun = giftsCollectedThisRun,
            powerUps = powerUps,
            rivals = updatedRivals,
            skyDrones = updatedDrones,
            stormClouds = updatedStorms,
            empMines = updatedMines,
            bossLasers = updatedLasers,
            activeBoss = activeBoss,
            mysteryBoxes = updatedBoxes,
            skyRings = updatedRings,
            starCoins = updatedStars,
            clouds = clouds,
            particles = particles.takeLast(120),
            callouts = callouts,
            activeRevealBanner = activeBanner,
            screenShake = screenShake,
            elapsedSec = elapsed,
            isNewBest = score > bestScoreBeforeRun && score > 0
        )
        return world
    }

    private fun rollMysteryReward(tier: GiftBoxTier, comboCount: Int): MysteryRewardType {
        val roll = random.nextFloat()
        val comboBoost = (comboCount >= 2)
        return if (tier == GiftBoxTier.SKY_PRISMATIC || tier == GiftBoxTier.BOSS_CORE || comboBoost) {
            when {
                roll < 0.26f -> MysteryRewardType.CELESTIAL_JACKPOT
                roll < 0.48f -> MysteryRewardType.MEGA_NITRO
                roll < 0.66f -> MysteryRewardType.SKY_WINGS_OVERDRIVE
                roll < 0.80f -> MysteryRewardType.DOUBLE_SCORE
                roll < 0.90f -> MysteryRewardType.STAR_MAGNET
                roll < 0.95f -> MysteryRewardType.CHRONOS_SLOW
                else -> MysteryRewardType.PLASMA_SHIELD
            }
        } else {
            when {
                roll < 0.11f -> MysteryRewardType.CELESTIAL_JACKPOT
                roll < 0.29f -> MysteryRewardType.SKY_WINGS_OVERDRIVE
                roll < 0.45f -> MysteryRewardType.PLASMA_SHIELD
                roll < 0.61f -> MysteryRewardType.MEGA_NITRO
                roll < 0.76f -> MysteryRewardType.STAR_MAGNET
                roll < 0.89f -> MysteryRewardType.DOUBLE_SCORE
                else -> MysteryRewardType.CHRONOS_SLOW
            }
        }
    }

    private fun spawnRival(rivals: MutableList<RivalCar>, difficultyRamp: Float) {
        val occupiedNearTop = rivals.filter { it.y < 0.24f }.map { it.x }
        val openLanes = LANE_CENTERS.filter { lane ->
            occupiedNearTop.none { abs(it - lane) < 0.18f }
        }
        if (openLanes.size <= 1) return

        val laneX = openLanes[random.nextInt(openLanes.size)]
        val kindRoll = random.nextFloat()
        val kind = when {
            kindRoll < 0.24f -> RivalKind.TRUCK
            kindRoll < 0.60f -> RivalKind.SPORT
            else -> RivalKind.SEDAN
        }
        val palette = listOf(
            Color(0xFF4CC9F0) to Color(0xFFB8F2FF),
            Color(0xFF9D4EDD) to Color(0xFFE0AAFF),
            Color(0xFFF72585) to Color(0xFFFF9EBB),
            Color(0xFF3A86FF) to Color(0xFF90E0EF),
            Color(0xFFFFBE0B) to Color(0xFFFFF3B0)
        )
        val (body, accent) = palette[random.nextInt(palette.size)]
        val speedFactor = when (kind) {
            RivalKind.TRUCK -> 0.52f + random.nextFloat() * 0.10f
            RivalKind.SEDAN -> 0.64f + random.nextFloat() * 0.14f
            RivalKind.SPORT -> 0.74f + difficultyRamp * 0.16f + random.nextFloat() * 0.14f
        }
        rivals.add(
            RivalCar(
                id = nextEntityId++,
                x = laneX,
                y = -0.18f,
                speedFactor = speedFactor,
                kind = kind,
                bodyColor = body,
                accentColor = accent
            )
        )
    }

    private fun spawnBurstParticles(
        x: Float,
        y: Float,
        count: Int,
        primary: Color,
        secondary: Color
    ): List<GameParticle> = List(count) { i ->
        val angle = (i.toFloat() / count) * 6.28318f + random.nextFloat() * 0.35f
        val speed = 0.22f + random.nextFloat() * 0.55f
        GameParticle(
            x = x,
            y = y,
            vx = cos(angle) * speed,
            vy = sin(angle) * speed,
            color = if (i % 2 == 0) primary else secondary,
            size = 5f + random.nextFloat() * 6f,
            life = 0f,
            maxLife = 0.38f + random.nextFloat() * 0.28f
        )
    }

    private fun createInitialState(
        carStyle: CarStyle,
        carUpgrades: CarUpgradeLevels,
        carCosmetics: CarCosmetics,
        startingZone: RaceZone,
        gameMode: GameMode,
        difficulty: DifficultyPreset,
        launchBoost: LaunchBoost
    ): RaceWorldState {
        val initialClouds = List(9) { idx ->
            CloudPuff(
                x = random.nextFloat() * 2.2f - 1.1f,
                y = idx * 0.16f - 0.2f,
                radiusFactor = 0.12f + random.nextFloat() * 0.16f,
                alpha = 0.16f + random.nextFloat() * 0.20f,
                speedFactor = 0.45f + random.nextFloat() * 0.45f
            )
        }
        val initialPowerUps = ActivePowerUps(
            hasShield = launchBoost == LaunchBoost.SHIELD,
            nitroTimer = if (launchBoost == LaunchBoost.MEGA_NITRO) 5.5f * carUpgrades.nitroDurationMultiplier else 0f
        )
        val initialFuel = if (launchBoost == LaunchBoost.FULL_WINGS) 1.0f else 0.78f
        val initialCallouts = if (launchBoost != LaunchBoost.NONE) {
            listOf(
                FloatingCallout(
                    id = nextEntityId++,
                    x = 0f,
                    y = 0.62f,
                    text = "WHEEL BOOST: ${launchBoost.label.uppercase()}!",
                    color = launchBoost.accentColor,
                    life = 0f,
                    maxLife = 1.6f
                )
            )
        } else {
            emptyList()
        }

        return RaceWorldState(
            phase = RacePhase.PLAYING,
            gameMode = gameMode,
            difficulty = difficulty,
            timeAttackRemainingSec = TIME_ATTACK_START_SEC,
            bossRushStage = 0,
            currentZone = startingZone,
            previousZone = startingZone,
            zoneBlend = 1f,
            zoneBanner = ZoneTransitionBanner(zone = startingZone, elapsedSec = 0f, durationSec = 2.2f),
            skyFuel = initialFuel,
            powerUps = initialPowerUps,
            clouds = initialClouds,
            callouts = initialCallouts,
            carStyle = carStyle,
            carUpgrades = carUpgrades,
            carCosmetics = carCosmetics
        )
    }
}
