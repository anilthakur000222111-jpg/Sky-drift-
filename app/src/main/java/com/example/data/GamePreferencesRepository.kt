package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.CarCosmetics
import com.example.game.CarStatType
import com.example.game.CarStyle
import com.example.game.CarUpgradeLevels
import com.example.game.DecalPattern
import com.example.game.DifficultyPreset
import com.example.game.GameMode
import com.example.game.LaunchBoost
import com.example.game.MissionCatalog
import com.example.game.MissionMetric
import com.example.game.PaintFinish
import com.example.game.RaceZone
import com.example.game.RunTelemetrySummary
import com.example.game.SpinWheelSlice
import com.example.game.UnderglowColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.skyDriftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skydrift_preferences"
)

data class PlayerProfile(
    val bestScore: Int = 0,
    val bestTimeAttackScore: Int = 0,
    val bossRushWins: Int = 0,
    val totalStars: Int = 0,
    val totalGiftsOpened: Int = 0,
    val totalSkySeconds: Int = 0,
    val totalBossesDefeated: Int = 0,
    val totalOverdrives: Int = 0,
    val totalUpgradesPurchased: Int = 0,
    val totalDistanceMeters: Int = 0,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val tiltSteeringEnabled: Boolean = false,
    val selectedGameModeId: String = GameMode.ENDLESS.id,
    val selectedDifficultyId: String = DifficultyPreset.PRO.id,
    val selectedZoneId: String = RaceZone.NEON_COAST.id,
    val selectedCarId: String = CarStyle.SOLAR_VIPER.id,
    val unlockedCarIds: Set<String> = setOf(CarStyle.SOLAR_VIPER.id),
    val carUpgrades: Map<String, CarUpgradeLevels> = emptyMap(),
    val carCosmetics: Map<String, CarCosmetics> = emptyMap(),
    val giftDiscoveryCounts: Map<String, Int> = emptyMap(),
    val dailyDateKey: String = todayDateKey(),
    val dailyMetricProgress: Map<MissionMetric, Int> = emptyMap(),
    val dailyClaimedIds: Set<String> = emptySet(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val lastFreeSpinDate: String = "",
    val bonusSpinTokens: Int = 0,
    val pendingLaunchBoostId: String = LaunchBoost.NONE.id
) {
    fun upgradesFor(carId: String): CarUpgradeLevels = carUpgrades[carId] ?: CarUpgradeLevels()
    fun cosmeticsFor(carId: String): CarCosmetics = carCosmetics[carId] ?: CarCosmetics()

    val isFreeDailySpinReady: Boolean get() = lastFreeSpinDate != dailyDateKey
    val canSpinWheel: Boolean get() = isFreeDailySpinReady || bonusSpinTokens > 0
    val pendingLaunchBoost: LaunchBoost get() = LaunchBoost.fromId(pendingLaunchBoostId)

    fun bestForMode(mode: GameMode): Int = when (mode) {
        GameMode.ENDLESS -> bestScore
        GameMode.TIME_ATTACK -> bestTimeAttackScore
        GameMode.BOSS_RUSH -> bossRushWins
    }

    fun achievementProgress(achievementId: String): Int = when (achievementId) {
        "ach_gift_hunter" -> totalGiftsOpened
        "ach_sky_ace" -> totalSkySeconds
        "ach_boss_slayer" -> totalBossesDefeated
        "ach_combo_master" -> totalOverdrives
        "ach_master_tuner" -> totalUpgradesPurchased
        "ach_zone_explorer" -> totalDistanceMeters
        else -> 0
    }

    val claimableRewardCount: Int
        get() {
            val dailyReady = MissionCatalog.dailyMissionsForDate(dailyDateKey).count { mission ->
                val progress = dailyMetricProgress[mission.metric] ?: 0
                progress >= mission.target && mission.id !in dailyClaimedIds
            }
            val achReady = MissionCatalog.achievements.count { ach ->
                achievementProgress(ach.id) >= ach.target && ach.id !in claimedAchievementIds
            }
            return dailyReady + achReady
        }
}

fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_TIME_ATTACK = intPreferencesKey("best_time_attack")
        val BOSS_RUSH_WINS = intPreferencesKey("boss_rush_wins")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val TOTAL_GIFTS_OPENED = intPreferencesKey("total_gifts_opened")
        val TOTAL_SKY_SECONDS = intPreferencesKey("total_sky_seconds")
        val TOTAL_BOSSES_DEFEATED = intPreferencesKey("total_bosses_defeated")
        val TOTAL_OVERDRIVES = intPreferencesKey("total_overdrives")
        val TOTAL_UPGRADES_PURCHASED = intPreferencesKey("total_upgrades_purchased")
        val TOTAL_DISTANCE_METERS = intPreferencesKey("total_distance_meters")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val TILT_STEERING_ENABLED = booleanPreferencesKey("tilt_steering_enabled")
        val SELECTED_MODE_ID = stringPreferencesKey("selected_mode_id")
        val SELECTED_DIFFICULTY_ID = stringPreferencesKey("selected_difficulty_id")
        val SELECTED_ZONE_ID = stringPreferencesKey("selected_zone_id")
        val SELECTED_CAR_ID = stringPreferencesKey("selected_car_id")
        val UNLOCKED_CAR_IDS = stringSetPreferencesKey("unlocked_car_ids")
        val DAILY_DATE_KEY = stringPreferencesKey("daily_date_key")
        val DAILY_CLAIMED_IDS = stringSetPreferencesKey("daily_claimed_ids")
        val CLAIMED_ACHIEVEMENT_IDS = stringSetPreferencesKey("claimed_achievement_ids")
        val LAST_FREE_SPIN_DATE = stringPreferencesKey("last_free_spin_date")
        val BONUS_SPIN_TOKENS = intPreferencesKey("bonus_spin_tokens")
        val PENDING_LAUNCH_BOOST_ID = stringPreferencesKey("pending_launch_boost_id")

        fun giftCountKey(rewardId: String) = intPreferencesKey("gift_count_$rewardId")
        fun carStatKey(carId: String, stat: CarStatType) = intPreferencesKey("car_stat_${carId}_${stat.key}")
        fun carPaintKey(carId: String) = stringPreferencesKey("car_paint_$carId")
        fun carDecalKey(carId: String) = stringPreferencesKey("car_decal_$carId")
        fun carGlowKey(carId: String) = stringPreferencesKey("car_glow_$carId")
        fun dailyMetricKey(metric: MissionMetric) = intPreferencesKey("daily_metric_${metric.name}")
    }

    val playerProfileFlow: Flow<PlayerProfile> = context.skyDriftDataStore.data.map { prefs ->
        val counts = mutableMapOf<String, Int>()
        prefs.asMap().forEach { (key, value) ->
            if (key.name.startsWith("gift_count_") && value is Int) {
                counts[key.name.removePrefix("gift_count_")] = value
            }
        }

        val upgradesMap = CarStyle.entries.associate { car ->
            car.id to CarUpgradeLevels(
                speedLevel = (prefs[Keys.carStatKey(car.id, CarStatType.SPEED)] ?: 1)
                    .coerceIn(1, CarUpgradeLevels.MAX_LEVEL),
                wingsLevel = (prefs[Keys.carStatKey(car.id, CarStatType.WINGS)] ?: 1)
                    .coerceIn(1, CarUpgradeLevels.MAX_LEVEL),
                nitroLevel = (prefs[Keys.carStatKey(car.id, CarStatType.NITRO)] ?: 1)
                    .coerceIn(1, CarUpgradeLevels.MAX_LEVEL)
            )
        }

        val cosmeticsMap = CarStyle.entries.associate { car ->
            car.id to CarCosmetics(
                paint = PaintFinish.fromId(prefs[Keys.carPaintKey(car.id)] ?: PaintFinish.STOCK.id),
                decal = DecalPattern.fromId(prefs[Keys.carDecalKey(car.id)] ?: DecalPattern.TWIN_STRIPES.id),
                underglow = UnderglowColor.fromId(prefs[Keys.carGlowKey(car.id)] ?: UnderglowColor.CYAN.id)
            )
        }

        val today = todayDateKey()
        val isSameDay = prefs[Keys.DAILY_DATE_KEY] == today
        val dailyProgress = if (isSameDay) {
            MissionMetric.entries.associateWith { metric ->
                prefs[Keys.dailyMetricKey(metric)] ?: 0
            }
        } else {
            emptyMap()
        }

        PlayerProfile(
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            bestTimeAttackScore = prefs[Keys.BEST_TIME_ATTACK] ?: 0,
            bossRushWins = prefs[Keys.BOSS_RUSH_WINS] ?: 0,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            totalGiftsOpened = prefs[Keys.TOTAL_GIFTS_OPENED] ?: 0,
            totalSkySeconds = prefs[Keys.TOTAL_SKY_SECONDS] ?: 0,
            totalBossesDefeated = prefs[Keys.TOTAL_BOSSES_DEFEATED] ?: 0,
            totalOverdrives = prefs[Keys.TOTAL_OVERDRIVES] ?: 0,
            totalUpgradesPurchased = prefs[Keys.TOTAL_UPGRADES_PURCHASED] ?: 0,
            totalDistanceMeters = prefs[Keys.TOTAL_DISTANCE_METERS] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            tiltSteeringEnabled = prefs[Keys.TILT_STEERING_ENABLED] ?: false,
            selectedGameModeId = prefs[Keys.SELECTED_MODE_ID] ?: GameMode.ENDLESS.id,
            selectedDifficultyId = prefs[Keys.SELECTED_DIFFICULTY_ID] ?: DifficultyPreset.PRO.id,
            selectedZoneId = prefs[Keys.SELECTED_ZONE_ID] ?: RaceZone.NEON_COAST.id,
            selectedCarId = prefs[Keys.SELECTED_CAR_ID] ?: CarStyle.SOLAR_VIPER.id,
            unlockedCarIds = prefs[Keys.UNLOCKED_CAR_IDS] ?: setOf(CarStyle.SOLAR_VIPER.id),
            carUpgrades = upgradesMap,
            carCosmetics = cosmeticsMap,
            giftDiscoveryCounts = counts,
            dailyDateKey = today,
            dailyMetricProgress = dailyProgress,
            dailyClaimedIds = if (isSameDay) (prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet()) else emptySet(),
            claimedAchievementIds = prefs[Keys.CLAIMED_ACHIEVEMENT_IDS] ?: emptySet(),
            lastFreeSpinDate = prefs[Keys.LAST_FREE_SPIN_DATE] ?: "",
            bonusSpinTokens = prefs[Keys.BONUS_SPIN_TOKENS] ?: 0,
            pendingLaunchBoostId = prefs[Keys.PENDING_LAUNCH_BOOST_ID] ?: LaunchBoost.NONE.id
        )
    }

    suspend fun recordRunResult(summary: RunTelemetrySummary) {
        val today = todayDateKey()
        context.skyDriftDataStore.edit { prefs ->
            when (summary.mode) {
                GameMode.ENDLESS -> {
                    val currentBest = prefs[Keys.BEST_SCORE] ?: 0
                    if (summary.score > currentBest) prefs[Keys.BEST_SCORE] = summary.score
                }
                GameMode.TIME_ATTACK -> {
                    val currentBest = prefs[Keys.BEST_TIME_ATTACK] ?: 0
                    if (summary.score > currentBest) prefs[Keys.BEST_TIME_ATTACK] = summary.score
                }
                GameMode.BOSS_RUSH -> {
                    val currentBest = prefs[Keys.BEST_SCORE] ?: 0
                    if (summary.score > currentBest) prefs[Keys.BEST_SCORE] = summary.score
                    if (summary.bossRushCleared) {
                        prefs[Keys.BOSS_RUSH_WINS] = (prefs[Keys.BOSS_RUSH_WINS] ?: 0) + 1
                    }
                }
            }

            // Award +1 Bonus Spin Token when defeating at least 1 boss or clearing Boss Rush!
            if (summary.bossesDefeated > 0 || summary.bossRushCleared) {
                val earnedTokens = if (summary.bossRushCleared) 2 else 1
                prefs[Keys.BONUS_SPIN_TOKENS] = (prefs[Keys.BONUS_SPIN_TOKENS] ?: 0) + earnedTokens
            }

            prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + summary.starsEarned
            val totalRunGifts = summary.giftsByRewardId.values.sum()
            prefs[Keys.TOTAL_GIFTS_OPENED] = (prefs[Keys.TOTAL_GIFTS_OPENED] ?: 0) + totalRunGifts
            prefs[Keys.TOTAL_SKY_SECONDS] = (prefs[Keys.TOTAL_SKY_SECONDS] ?: 0) + summary.skyFlightSeconds
            prefs[Keys.TOTAL_BOSSES_DEFEATED] = (prefs[Keys.TOTAL_BOSSES_DEFEATED] ?: 0) + summary.bossesDefeated
            prefs[Keys.TOTAL_OVERDRIVES] = (prefs[Keys.TOTAL_OVERDRIVES] ?: 0) + summary.overdriveCombos
            prefs[Keys.TOTAL_DISTANCE_METERS] = (prefs[Keys.TOTAL_DISTANCE_METERS] ?: 0) + summary.distanceMeters

            summary.giftsByRewardId.forEach { (rewardId, count) ->
                val key = Keys.giftCountKey(rewardId)
                prefs[key] = (prefs[key] ?: 0) + count
            }

            if (prefs[Keys.DAILY_DATE_KEY] != today) {
                prefs[Keys.DAILY_DATE_KEY] = today
                prefs[Keys.DAILY_CLAIMED_IDS] = emptySet()
                MissionMetric.entries.forEach { metric ->
                    prefs[Keys.dailyMetricKey(metric)] = 0
                }
            }

            fun addDaily(metric: MissionMetric, delta: Int) {
                if (delta <= 0) return
                val k = Keys.dailyMetricKey(metric)
                prefs[k] = (prefs[k] ?: 0) + delta
            }

            addDaily(MissionMetric.GIFTS_OPENED, totalRunGifts)
            addDaily(MissionMetric.SKY_SECONDS, summary.skyFlightSeconds)
            addDaily(MissionMetric.SKY_RINGS, summary.skyRingsPassed)
            addDaily(MissionMetric.NEAR_MISSES, summary.nearMisses)
            addDaily(MissionMetric.DISTANCE_METERS, summary.distanceMeters)
            addDaily(MissionMetric.BOSSES_DEFEATED, summary.bossesDefeated)
            addDaily(MissionMetric.STARS_COLLECTED, summary.starsEarned)
            addDaily(MissionMetric.OVERDRIVE_COMBOS, summary.overdriveCombos)
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.skyDriftDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.skyDriftDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setTiltSteeringEnabled(enabled: Boolean) {
        context.skyDriftDataStore.edit { it[Keys.TILT_STEERING_ENABLED] = enabled }
    }

    suspend fun selectGameMode(modeId: String) {
        context.skyDriftDataStore.edit { it[Keys.SELECTED_MODE_ID] = modeId }
    }

    suspend fun selectDifficulty(difficultyId: String) {
        context.skyDriftDataStore.edit { it[Keys.SELECTED_DIFFICULTY_ID] = difficultyId }
    }

    suspend fun selectZone(zoneId: String) {
        context.skyDriftDataStore.edit { it[Keys.SELECTED_ZONE_ID] = zoneId }
    }

    suspend fun selectCar(carId: String) {
        context.skyDriftDataStore.edit { it[Keys.SELECTED_CAR_ID] = carId }
    }

    suspend fun unlockAndSelectCar(carId: String, costStars: Int): Boolean {
        var unlocked = false
        context.skyDriftDataStore.edit { prefs ->
            val currentStars = prefs[Keys.TOTAL_STARS] ?: 0
            val currentUnlocked = prefs[Keys.UNLOCKED_CAR_IDS] ?: setOf(CarStyle.SOLAR_VIPER.id)
            if (carId in currentUnlocked) {
                prefs[Keys.SELECTED_CAR_ID] = carId
                unlocked = true
            } else if (currentStars >= costStars) {
                prefs[Keys.TOTAL_STARS] = currentStars - costStars
                prefs[Keys.UNLOCKED_CAR_IDS] = currentUnlocked + carId
                prefs[Keys.SELECTED_CAR_ID] = carId
                unlocked = true
            }
        }
        return unlocked
    }

    suspend fun upgradeCarStat(carId: String, stat: CarStatType): Boolean {
        var upgraded = false
        context.skyDriftDataStore.edit { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_CAR_IDS] ?: setOf(CarStyle.SOLAR_VIPER.id)
            if (carId !in unlocked) return@edit
            val statKey = Keys.carStatKey(carId, stat)
            val currentLevel = (prefs[statKey] ?: 1).coerceIn(1, CarUpgradeLevels.MAX_LEVEL)
            if (currentLevel >= CarUpgradeLevels.MAX_LEVEL) return@edit
            val cost = CarUpgradeLevels.upgradeCostForNextLevel(currentLevel)
            val currentStars = prefs[Keys.TOTAL_STARS] ?: 0
            if (currentStars >= cost) {
                prefs[Keys.TOTAL_STARS] = currentStars - cost
                prefs[statKey] = currentLevel + 1
                prefs[Keys.TOTAL_UPGRADES_PURCHASED] = (prefs[Keys.TOTAL_UPGRADES_PURCHASED] ?: 0) + 1
                upgraded = true
            }
        }
        return upgraded
    }

    suspend fun updateCarCosmetics(
        carId: String,
        paint: PaintFinish? = null,
        decal: DecalPattern? = null,
        underglow: UnderglowColor? = null
    ) {
        context.skyDriftDataStore.edit { prefs ->
            paint?.let { prefs[Keys.carPaintKey(carId)] = it.id }
            decal?.let { prefs[Keys.carDecalKey(carId)] = it.id }
            underglow?.let { prefs[Keys.carGlowKey(carId)] = it.id }
        }
    }

    suspend fun recordSpinWheelWin(slice: SpinWheelSlice): Boolean {
        val today = todayDateKey()
        var consumed = false
        context.skyDriftDataStore.edit { prefs ->
            val isFreeReady = (prefs[Keys.LAST_FREE_SPIN_DATE] ?: "") != today
            val bonusTokens = prefs[Keys.BONUS_SPIN_TOKENS] ?: 0
            when {
                isFreeReady -> {
                    prefs[Keys.LAST_FREE_SPIN_DATE] = today
                    consumed = true
                }
                bonusTokens > 0 -> {
                    prefs[Keys.BONUS_SPIN_TOKENS] = bonusTokens - 1
                    consumed = true
                }
                else -> return@edit
            }
            if (slice.starsAwarded > 0) {
                prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + slice.starsAwarded
            }
            if (slice.boostAwarded != LaunchBoost.NONE) {
                prefs[Keys.PENDING_LAUNCH_BOOST_ID] = slice.boostAwarded.id
            }
        }
        return consumed
    }

    suspend fun consumePendingLaunchBoost(): LaunchBoost {
        var boost = LaunchBoost.NONE
        context.skyDriftDataStore.edit { prefs ->
            boost = LaunchBoost.fromId(prefs[Keys.PENDING_LAUNCH_BOOST_ID] ?: LaunchBoost.NONE.id)
            prefs[Keys.PENDING_LAUNCH_BOOST_ID] = LaunchBoost.NONE.id
        }
        return boost
    }

    suspend fun claimDailyMission(missionId: String): Boolean {
        val today = todayDateKey()
        val mission = MissionCatalog.dailyMissionsForDate(today).firstOrNull { it.id == missionId }
            ?: return false
        var claimed = false
        context.skyDriftDataStore.edit { prefs ->
            if (prefs[Keys.DAILY_DATE_KEY] != today) return@edit
            val alreadyClaimed = prefs[Keys.DAILY_CLAIMED_IDS] ?: emptySet()
            if (missionId in alreadyClaimed) return@edit
            val progress = prefs[Keys.dailyMetricKey(mission.metric)] ?: 0
            if (progress >= mission.target) {
                prefs[Keys.DAILY_CLAIMED_IDS] = alreadyClaimed + missionId
                prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + mission.rewardStars
                claimed = true
            }
        }
        return claimed
    }

    suspend fun claimAchievement(achievementId: String): Boolean {
        val ach = MissionCatalog.achievements.firstOrNull { it.id == achievementId } ?: return false
        var claimed = false
        context.skyDriftDataStore.edit { prefs ->
            val alreadyClaimed = prefs[Keys.CLAIMED_ACHIEVEMENT_IDS] ?: emptySet()
            if (achievementId in alreadyClaimed) return@edit
            val progress = when (achievementId) {
                "ach_gift_hunter" -> prefs[Keys.TOTAL_GIFTS_OPENED] ?: 0
                "ach_sky_ace" -> prefs[Keys.TOTAL_SKY_SECONDS] ?: 0
                "ach_boss_slayer" -> prefs[Keys.TOTAL_BOSSES_DEFEATED] ?: 0
                "ach_combo_master" -> prefs[Keys.TOTAL_OVERDRIVES] ?: 0
                "ach_master_tuner" -> prefs[Keys.TOTAL_UPGRADES_PURCHASED] ?: 0
                "ach_zone_explorer" -> prefs[Keys.TOTAL_DISTANCE_METERS] ?: 0
                else -> 0
            }
            if (progress >= ach.target) {
                prefs[Keys.CLAIMED_ACHIEVEMENT_IDS] = alreadyClaimed + achievementId
                prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + ach.rewardStars
                claimed = true
            }
        }
        return claimed
    }
}
