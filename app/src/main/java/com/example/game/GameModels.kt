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

enum class AppDestination {
    HOME,
    RACING,
    GARAGE,
    MYSTERY_VAULT,
    MISSIONS,
    SPIN_WHEEL
}

enum class RacePhase {
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY
}

enum class GameMode(
    val id: String,
    val label: String,
    val subtitle: String,
    val accentColor: Color
) {
    ENDLESS("endless", "Endless", "Infinite zones & bosses", ElectricCyan),
    TIME_ATTACK("time_attack", "Time Attack", "60s blitz + ring time!", MysteryGold),
    BOSS_RUSH("boss_rush", "Boss Rush", "3-Boss aerial gauntlet", DangerCrimson);

    companion object {
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: ENDLESS
    }
}

enum class DifficultyPreset(
    val id: String,
    val label: String,
    val speedScale: Float,
    val spawnScale: Float,
    val fuelDrainScale: Float,
    val scoreMultiplier: Float,
    val accentColor: Color
) {
    ROOKIE("rookie", "Rookie", 0.84f, 0.85f, 0.85f, 1.0f, EmeraldBoost),
    PRO("pro", "Pro", 1.0f, 1.0f, 1.0f, 1.25f, ElectricCyan),
    TURBO("turbo", "Turbo", 1.22f, 1.25f, 1.12f, 1.60f, CoralTurbo);

    companion object {
        fun fromId(id: String): DifficultyPreset = entries.firstOrNull { it.id == id } ?: PRO
    }
}

enum class WeatherType {
    CLEAR_SPARKS,
    HEAT_DUST,
    NEON_RAIN,
    AURORA_RIBBONS
}

enum class RaceZone(
    val id: String,
    val displayName: String,
    val weatherLabel: String,
    val weatherType: WeatherType,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val roadGlowLeft: Color,
    val roadGlowRight: Color,
    val accentColor: Color,
    val stormRateMultiplier: Float,
    val ringRateMultiplier: Float
) {
    NEON_COAST(
        id = "neon_coast",
        displayName = "Neon Coast",
        weatherLabel = "Twilight Clear",
        weatherType = WeatherType.CLEAR_SPARKS,
        skyTop = Color(0xFF0B1230),
        skyMid = Color(0xFF28174A),
        skyHorizon = Color(0xFF6B245B),
        roadGlowLeft = ElectricCyan,
        roadGlowRight = CoralTurbo,
        accentColor = ElectricCyan,
        stormRateMultiplier = 1.0f,
        ringRateMultiplier = 1.0f
    ),
    SOLAR_CANYON(
        id = "solar_canyon",
        displayName = "Solar Canyon",
        weatherLabel = "Heat Shimmer",
        weatherType = WeatherType.HEAT_DUST,
        skyTop = Color(0xFF241023),
        skyMid = Color(0xFF6A241E),
        skyHorizon = Color(0xFFD96B27),
        roadGlowLeft = MysteryGold,
        roadGlowRight = CoralTurbo,
        accentColor = MysteryAmber,
        stormRateMultiplier = 0.85f,
        ringRateMultiplier = 1.1f
    ),
    CYBER_MONSOON(
        id = "cyber_monsoon",
        displayName = "Cyber Monsoon",
        weatherLabel = "Electric Storm",
        weatherType = WeatherType.NEON_RAIN,
        skyTop = Color(0xFF061626),
        skyMid = Color(0xFF0C2E4A),
        skyHorizon = Color(0xFF1B4F72),
        roadGlowLeft = Color(0xFF00B4D8),
        roadGlowRight = VividViolet,
        accentColor = Color(0xFF00B4D8),
        stormRateMultiplier = 1.45f,
        ringRateMultiplier = 1.05f
    ),
    AURORA_SKYWAY(
        id = "aurora_skyway",
        displayName = "Aurora Skyway",
        weatherLabel = "Polar Aurora",
        weatherType = WeatherType.AURORA_RIBBONS,
        skyTop = Color(0xFF071A24),
        skyMid = Color(0xFF14274E),
        skyHorizon = Color(0xFF2F1B59),
        roadGlowLeft = EmeraldBoost,
        roadGlowRight = PrismaticMagenta,
        accentColor = EmeraldBoost,
        stormRateMultiplier = 0.95f,
        ringRateMultiplier = 1.35f
    );

    fun nextZone(): RaceZone {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromId(id: String): RaceZone = entries.firstOrNull { it.id == id } ?: NEON_COAST
    }
}

enum class MysteryRarity(val label: String, val badgeColor: Color) {
    COMMON("COMMON", ElectricCyan),
    RARE("RARE", PrismaticMagenta),
    LEGENDARY("LEGENDARY", MysteryGold)
}

enum class GiftBoxTier(val label: String) {
    ROAD_GOLD("ROAD MYSTERY GIFT"),
    SKY_PRISMATIC("SKY VAULT GIFT"),
    BOSS_CORE("BOSS MYSTERY CORE")
}

enum class MysteryRewardType(
    val id: String,
    val title: String,
    val shortLabel: String,
    val description: String,
    val rarity: MysteryRarity,
    val accentColor: Color
) {
    SKY_WINGS_OVERDRIVE(
        id = "sky_wings_overdrive",
        title = "SKY WINGS OVERDRIVE",
        shortLabel = "SKY OVERDRIVE",
        description = "Instant 100% Sky Fuel & automatic supersonic launch above traffic!",
        rarity = MysteryRarity.RARE,
        accentColor = ElectricCyan
    ),
    PLASMA_SHIELD(
        id = "plasma_shield",
        title = "PLASMA SHIELD",
        shortLabel = "SHIELD",
        description = "Surrounds your car with an energy barrier that absorbs a crash or drone hit.",
        rarity = MysteryRarity.COMMON,
        accentColor = ElectricCyan
    ),
    MEGA_NITRO(
        id = "mega_nitro",
        title = "MEGA NITRO TURBO",
        shortLabel = "MEGA NITRO",
        description = "Blazing invincible hyperspeed surge that smashes traffic & sky drones!",
        rarity = MysteryRarity.RARE,
        accentColor = CoralTurbo
    ),
    STAR_MAGNET(
        id = "star_magnet",
        title = "MAGNET VORTEX",
        shortLabel = "MAGNET",
        description = "Pulls nearby stars, gift boxes, and boss cores straight to your car.",
        rarity = MysteryRarity.COMMON,
        accentColor = PrismaticMagenta
    ),
    DOUBLE_SCORE(
        id = "double_score",
        title = "2× SCORE SURGE",
        shortLabel = "2× SCORE",
        description = "Doubles all distance points, near-misses, and sky ring bonuses!",
        rarity = MysteryRarity.COMMON,
        accentColor = EmeraldBoost
    ),
    CHRONOS_SLOW(
        id = "chronos_slow",
        title = "CHRONOS SLOW-MO",
        shortLabel = "SLOW-MO",
        description = "Slows rival cars, EMP mines, and sky drones by 50% for precision dodging.",
        rarity = MysteryRarity.RARE,
        accentColor = VividViolet
    ),
    CELESTIAL_JACKPOT(
        id = "celestial_jackpot",
        title = "CELESTIAL JACKPOT",
        shortLabel = "JACKPOT!",
        description = "Massive +1,200 score explosion, +15 Garage Stars & full Sky Fuel!",
        rarity = MysteryRarity.LEGENDARY,
        accentColor = MysteryGold
    )
}

// Car Tuning + Visual Cosmetics
enum class CarStatType(val key: String) {
    SPEED("speed"),
    WINGS("wings"),
    NITRO("nitro")
}

data class CarUpgradeLevels(
    val speedLevel: Int = 1,
    val wingsLevel: Int = 1,
    val nitroLevel: Int = 1
) {
    companion object {
        const val MAX_LEVEL = 5
        fun upgradeCostForNextLevel(currentLevel: Int): Int = when (currentLevel) {
            1 -> 15
            2 -> 30
            3 -> 50
            4 -> 80
            else -> 0
        }
    }

    val speedBonusMultiplier: Float get() = 1f + (speedLevel - 1) * 0.06f
    val wingsDrainMultiplier: Float get() = (1f - (wingsLevel - 1) * 0.10f).coerceAtLeast(0.55f)
    val wingsRechargeMultiplier: Float get() = 1f + (wingsLevel - 1) * 0.14f
    val nitroDurationMultiplier: Float get() = 1f + (nitroLevel - 1) * 0.14f
}

enum class PaintFinish(
    val id: String,
    val label: String,
    val primaryOverride: Color?,
    val secondaryOverride: Color?
) {
    STOCK("stock", "Stock", null, null),
    INFERNO_RED("inferno", "Inferno", Color(0xFFFF2A54), Color(0xFFFF8800)),
    MIDNIGHT_COBALT("cobalt", "Cobalt", Color(0xFF2563EB), Color(0xFF38BDF8)),
    TOXIC_LIME("lime", "Pulse", Color(0xFF10B981), Color(0xFFBEF264)),
    ROYAL_AMETHYST("amethyst", "Amethyst", Color(0xFF7C3AED), Color(0xFFF472B6)),
    SOLAR_GOLD("gold", "Gilded", Color(0xFFF59E0B), Color(0xFFFEF08A));

    companion object {
        fun fromId(id: String): PaintFinish = entries.firstOrNull { it.id == id } ?: STOCK
    }
}

enum class DecalPattern(val id: String, val label: String) {
    TWIN_STRIPES("twin", "Twin Stripe"),
    CYBER_CHEVRON("chevron", "Chevron"),
    STARBURST("star", "Starburst"),
    STEALTH_CLEAN("clean", "Clean");

    companion object {
        fun fromId(id: String): DecalPattern = entries.firstOrNull { it.id == id } ?: TWIN_STRIPES
    }
}

enum class UnderglowColor(val id: String, val label: String, val color: Color?) {
    CYAN("cyan", "Cyan", ElectricCyan),
    CORAL("coral", "Coral", CoralTurbo),
    GOLD("gold", "Gold", MysteryGold),
    MAGENTA("magenta", "Magenta", PrismaticMagenta),
    EMERALD("emerald", "Emerald", EmeraldBoost),
    OFF("off", "Off", null);

    companion object {
        fun fromId(id: String): UnderglowColor = entries.firstOrNull { it.id == id } ?: CYAN
    }
}

data class CarCosmetics(
    val paint: PaintFinish = PaintFinish.STOCK,
    val decal: DecalPattern = DecalPattern.TWIN_STRIPES,
    val underglow: UnderglowColor = UnderglowColor.CYAN
)

enum class CarStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val costStars: Int,
    val bodyPrimary: Color,
    val bodySecondary: Color,
    val wingColor: Color,
    val trailColor: Color
) {
    SOLAR_VIPER(
        id = "solar_viper",
        displayName = "Solar Viper",
        subtitle = "Balanced sunset intercept coupe",
        costStars = 0,
        bodyPrimary = CoralTurbo,
        bodySecondary = Color(0xFFFFB703),
        wingColor = ElectricCyan,
        trailColor = CoralTurbo
    ),
    CYBER_PHANTOM(
        id = "cyber_phantom",
        displayName = "Cyber Phantom",
        subtitle = "Neon twilight stealth hypercar",
        costStars = 25,
        bodyPrimary = Color(0xFF3A86FF),
        bodySecondary = ElectricCyan,
        wingColor = PrismaticMagenta,
        trailColor = ElectricCyan
    ),
    EMERALD_NOVA(
        id = "emerald_nova",
        displayName = "Emerald Nova",
        subtitle = "Aero-wing pulse racer",
        costStars = 60,
        bodyPrimary = EmeraldBoost,
        bodySecondary = Color(0xFFB5FFFC),
        wingColor = MysteryGold,
        trailColor = EmeraldBoost
    ),
    AETHER_SOVEREIGN(
        id = "aether_sovereign",
        displayName = "Aether Sovereign",
        subtitle = "Legendary gilded sky interceptor",
        costStars = 120,
        bodyPrimary = MysteryGold,
        bodySecondary = MysteryAmber,
        wingColor = Color(0xFFFFFFFF),
        trailColor = PrismaticMagenta
    );

    companion object {
        fun fromId(id: String): CarStyle = entries.firstOrNull { it.id == id } ?: SOLAR_VIPER
    }
}

// Multi-Boss Archetypes & Laser Sweeps
enum class BossType(
    val displayName: String,
    val subtitle: String,
    val maxCores: Int,
    val durationSec: Float,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    SKY_WARDEN(
        displayName = "SKY WARDEN",
        subtitle = "EMP Mine Gunship",
        maxCores = 3,
        durationSec = 18f,
        primaryColor = DangerCrimson,
        secondaryColor = MysteryGold
    ),
    STORM_TITAN(
        displayName = "STORM TITAN",
        subtitle = "Thunder Dreadnought",
        maxCores = 3,
        durationSec = 19f,
        primaryColor = VividViolet,
        secondaryColor = ElectricCyan
    ),
    SOLAR_HYDRA(
        displayName = "SOLAR HYDRA",
        subtitle = "Twin-Laser Apex Cruiser",
        maxCores = 4,
        durationSec = 22f,
        primaryColor = MysteryAmber,
        secondaryColor = CoralTurbo
    )
}

data class BossLaserBeam(
    val id: Long,
    val laneX: Float,
    val elapsedSec: Float,
    val telegraphSec: Float = 0.90f,
    val fireDurationSec: Float = 0.65f,
    val hitPlayer: Boolean = false
) {
    val isFiring: Boolean get() = elapsedSec >= telegraphSec
    val isExpired: Boolean get() = elapsedSec >= telegraphSec + fireDurationSec
}

data class BossInterceptorState(
    val type: BossType = BossType.SKY_WARDEN,
    val rushStage: Int = 0, // 1..3 in Boss Rush, 0 in Endless
    val x: Float = 0f,
    val y: Float = 0.14f,
    val maxCores: Int = type.maxCores,
    val coresRemaining: Int = type.maxCores,
    val remainingSec: Float = type.durationSec,
    val hitFlashSec: Float = 0f,
    val attackTimerSec: Float = 1.2f,
    val coreDropTimerSec: Float = 1.6f
)

// Spin Wheel Prizes & Launch Boosts
enum class LaunchBoost(val id: String, val label: String, val accentColor: Color) {
    NONE("none", "None", Color.Transparent),
    SHIELD("shield", "Start Shield", ElectricCyan),
    MEGA_NITRO("nitro", "Start Mega Nitro", CoralTurbo),
    FULL_WINGS("wings", "Overcharged Wings", MysteryGold);

    companion object {
        fun fromId(id: String): LaunchBoost = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class SpinWheelSlice(
    val label: String,
    val detail: String,
    val starsAwarded: Int,
    val boostAwarded: LaunchBoost,
    val sliceColor: Color
) {
    STARS_20("+20 ★", "20 Garage Stars", 20, LaunchBoost.NONE, Color(0xFF1E3A8A)),
    START_SHIELD("SHIELD", "Start Next Race With Shield", 10, LaunchBoost.SHIELD, Color(0xFF0E7490)),
    STARS_45("+45 ★", "45 Garage Stars", 45, LaunchBoost.NONE, Color(0xFF6D28D9)),
    START_NITRO("NITRO", "Start Next Race With Nitro", 10, LaunchBoost.MEGA_NITRO, Color(0xFFC2410C)),
    STARS_80("+80 ★", "80 Garage Stars", 80, LaunchBoost.NONE, Color(0xFF047857)),
    FULL_WINGS("WINGS", "Overcharged Sky Wings Start", 15, LaunchBoost.FULL_WINGS, Color(0xFF4338CA)),
    MYSTERY_CRATE("+35 ★", "Mystery Bonus Crate", 35, LaunchBoost.NONE, Color(0xFFBE185D)),
    JACKPOT_150("150 ★", "LEGENDARY JACKPOT!", 150, LaunchBoost.MEGA_NITRO, Color(0xFFB45309))
}

enum class RivalKind {
    SEDAN,
    SPORT,
    TRUCK
}

data class RivalCar(
    val id: Long,
    val x: Float,
    val y: Float,
    val speedFactor: Float,
    val kind: RivalKind,
    val bodyColor: Color,
    val accentColor: Color,
    val nearMissed: Boolean = false
)

data class SkyDrone(
    val id: Long,
    val x: Float,
    val y: Float,
    val baseLaneX: Float,
    val patrolPhase: Float,
    val patrolWidth: Float,
    val nearMissed: Boolean = false
)

data class StormCloud(
    val id: Long,
    val x: Float,
    val y: Float,
    val radiusNorm: Float,
    val lightningPhase: Float,
    val zappedPlayer: Boolean = false
)

data class EmpMine(
    val id: Long,
    val x: Float,
    val y: Float,
    val pulsePhase: Float
)

data class MysteryGiftBox(
    val id: Long,
    val x: Float,
    val y: Float,
    val tier: GiftBoxTier,
    val bobPhase: Float
)

data class SkyRing(
    val id: Long,
    val x: Float,
    val y: Float,
    val passed: Boolean = false
)

data class StarCoin(
    val id: Long,
    val x: Float,
    val y: Float,
    val isSkyStar: Boolean,
    val spinPhase: Float
)

data class CloudPuff(
    val x: Float,
    val y: Float,
    val radiusFactor: Float,
    val alpha: Float,
    val speedFactor: Float
)

data class GameParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val life: Float,
    val maxLife: Float
)

data class FloatingCallout(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class MysteryRevealBanner(
    val reward: MysteryRewardType,
    val tier: GiftBoxTier,
    val elapsedSec: Float,
    val durationSec: Float = 2.65f
) {
    val isShuffling: Boolean get() = elapsedSec < 0.42f
}

data class ZoneTransitionBanner(
    val zone: RaceZone,
    val elapsedSec: Float,
    val durationSec: Float = 2.8f
)

data class ActivePowerUps(
    val hasShield: Boolean = false,
    val nitroTimer: Float = 0f,
    val magnetTimer: Float = 0f,
    val doubleScoreTimer: Float = 0f,
    val slowMoTimer: Float = 0f,
    val invulnerableTimer: Float = 0f
)

enum class GameCue {
    TAKEOFF,
    LANDING,
    MYSTERY_GIFT,
    MYSTERY_LEGENDARY,
    COMBO_OVERDRIVE,
    BOSS_ALERT,
    BOSS_DEFEATED,
    TURBULENCE,
    ZONE_SHIFT,
    STAR_PICKUP,
    SKY_RING,
    NEAR_MISS,
    SHIELD_BOUNCE,
    CRASH
}

// Daily Missions & Achievements
enum class MissionMetric {
    GIFTS_OPENED,
    SKY_SECONDS,
    SKY_RINGS,
    NEAR_MISSES,
    DISTANCE_METERS,
    BOSSES_DEFEATED,
    STARS_COLLECTED,
    OVERDRIVE_COMBOS
}

data class DailyMissionDefinition(
    val id: String,
    val title: String,
    val metric: MissionMetric,
    val target: Int,
    val rewardStars: Int
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardStars: Int,
    val accentColor: Color
)

object MissionCatalog {
    val dailyPool: List<DailyMissionDefinition> = listOf(
        DailyMissionDefinition("daily_gifts_4", "Open 4 Mystery Gifts", MissionMetric.GIFTS_OPENED, 4, 20),
        DailyMissionDefinition("daily_sky_18", "Fly in the Sky for 18s", MissionMetric.SKY_SECONDS, 18, 25),
        DailyMissionDefinition("daily_rings_5", "Pass 5 Golden Sky Rings", MissionMetric.SKY_RINGS, 5, 25),
        DailyMissionDefinition("daily_nearmiss_8", "Score 8 Near Misses", MissionMetric.NEAR_MISSES, 8, 20),
        DailyMissionDefinition("daily_dist_1500", "Race 1,500 Meters Total", MissionMetric.DISTANCE_METERS, 1500, 25),
        DailyMissionDefinition("daily_boss_1", "Defeat 1 Sky Boss", MissionMetric.BOSSES_DEFEATED, 1, 40),
        DailyMissionDefinition("daily_stars_25", "Collect 25 Stars in Races", MissionMetric.STARS_COLLECTED, 25, 20),
        DailyMissionDefinition("daily_overdrive_1", "Trigger Mystery 3× Overdrive", MissionMetric.OVERDRIVE_COMBOS, 1, 35)
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_gift_hunter", "Mystery Collector", "Open 25 floating Mystery Gift boxes", 25, 40, MysteryGold),
        AchievementDefinition("ach_sky_ace", "Sky Ace", "Log 90 seconds of airborne sky flight", 90, 45, ElectricCyan),
        AchievementDefinition("ach_boss_slayer", "Boss Slayer", "Defeat 3 Sky Bosses across modes", 3, 75, DangerCrimson),
        AchievementDefinition("ach_combo_master", "Overdrive Master", "Trigger Mystery 3× Overdrive 3 times", 3, 50, PrismaticMagenta),
        AchievementDefinition("ach_master_tuner", "Master Tuner", "Purchase 5 Garage Car Upgrades", 5, 50, EmeraldBoost),
        AchievementDefinition("ach_zone_explorer", "Horizon Explorer", "Travel 8,000 lifetime meters across zones", 8000, 60, MysteryAmber)
    )

    fun dailyMissionsForDate(dateKey: String): List<DailyMissionDefinition> {
        val hash = dateKey.hashCode() and 0x7fffffff
        val count = dailyPool.size
        val i0 = hash % count
        val i1 = (hash / 3 + 2) % count
        val i2 = (hash / 7 + 5) % count
        val picked = linkedSetOf(dailyPool[i0], dailyPool[i1], dailyPool[i2])
        for (item in dailyPool) {
            if (picked.size >= 3) break
            picked.add(item)
        }
        return picked.toList()
    }
}

data class RunTelemetrySummary(
    val mode: GameMode,
    val score: Int,
    val distanceMeters: Int,
    val starsEarned: Int,
    val skyFlightSeconds: Int,
    val skyRingsPassed: Int,
    val nearMisses: Int,
    val bossesDefeated: Int,
    val bossRushCleared: Boolean,
    val overdriveCombos: Int,
    val giftsByRewardId: Map<String, Int>
)

data class RaceWorldState(
    val phase: RacePhase = RacePhase.PLAYING,
    val gameMode: GameMode = GameMode.ENDLESS,
    val difficulty: DifficultyPreset = DifficultyPreset.PRO,
    val timeAttackRemainingSec: Float = 60f,
    val bossRushStage: Int = 0, // 1..3 in Boss Rush
    val currentZone: RaceZone = RaceZone.NEON_COAST,
    val previousZone: RaceZone = RaceZone.NEON_COAST,
    val zoneBlend: Float = 1f,
    val zoneBanner: ZoneTransitionBanner? = null,
    val playerX: Float = 0f,
    val playerY: Float = 0.78f,
    val steerTilt: Float = 0f,
    val isFlying: Boolean = false,
    val altitude: Float = 0f,
    val skyFuel: Float = 0.78f,
    val speedKmh: Int = 155,
    val roadScrollOffset: Float = 0f,
    val distanceMeters: Int = 0,
    val score: Int = 0,
    val starsCollected: Int = 0,
    val skyFlightSeconds: Float = 0f,
    val skyRingsPassed: Int = 0,
    val nearMissCount: Int = 0,
    val bossesDefeated: Int = 0,
    val mysteryComboCount: Int = 0,
    val mysteryComboTimer: Float = 0f,
    val maxComboThisRun: Int = 0,
    val overdriveTriggers: Int = 0,
    val giftsCollectedThisRun: List<MysteryRewardType> = emptyList(),
    val powerUps: ActivePowerUps = ActivePowerUps(),
    val rivals: List<RivalCar> = emptyList(),
    val skyDrones: List<SkyDrone> = emptyList(),
    val stormClouds: List<StormCloud> = emptyList(),
    val empMines: List<EmpMine> = emptyList(),
    val bossLasers: List<BossLaserBeam> = emptyList(),
    val activeBoss: BossInterceptorState? = null,
    val mysteryBoxes: List<MysteryGiftBox> = emptyList(),
    val skyRings: List<SkyRing> = emptyList(),
    val starCoins: List<StarCoin> = emptyList(),
    val clouds: List<CloudPuff> = emptyList(),
    val particles: List<GameParticle> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val activeRevealBanner: MysteryRevealBanner? = null,
    val screenShake: Float = 0f,
    val elapsedSec: Float = 0f,
    val carStyle: CarStyle = CarStyle.SOLAR_VIPER,
    val carUpgrades: CarUpgradeLevels = CarUpgradeLevels(),
    val carCosmetics: CarCosmetics = CarCosmetics(),
    val isNewBest: Boolean = false
)
