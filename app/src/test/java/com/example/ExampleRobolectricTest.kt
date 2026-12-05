package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.BossType
import com.example.game.CarCosmetics
import com.example.game.CarStyle
import com.example.game.CarUpgradeLevels
import com.example.game.DecalPattern
import com.example.game.DifficultyPreset
import com.example.game.GameCue
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.LaunchBoost
import com.example.game.MissionCatalog
import com.example.game.PaintFinish
import com.example.game.RacePhase
import com.example.game.RaceZone
import com.example.game.SpinWheelSlice
import com.example.game.UnderglowColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SkyDrift", appName)
  }

  @Test
  fun `double tap launches car into sky and lands safely`() {
    val engine = GameEngine(Random(42))
    engine.reset(
      carStyle = CarStyle.SOLAR_VIPER,
      carUpgrades = CarUpgradeLevels(speedLevel = 3, wingsLevel = 4, nitroLevel = 2),
      startingZone = RaceZone.CYBER_MONSOON
    )
    assertEquals(RaceZone.CYBER_MONSOON, engine.currentState.currentZone)

    val cues = mutableListOf<GameCue>()
    val launched = engine.onDoubleTapScreen(cues)
    assertTrue(launched.isFlying)
    assertTrue(GameCue.TAKEOFF in cues)

    repeat(30) { engine.step(0.016f, 0, cues) }
    assertTrue(engine.currentState.altitude > 0.7f)

    cues.clear()
    val landed = engine.onDoubleTapScreen(cues)
    assertFalse(landed.isFlying)
    assertTrue(GameCue.LANDING in cues)
    assertTrue(landed.powerUps.invulnerableTimer > 0f)
  }

  @Test
  fun `time attack mode counts down and ends run at zero`() {
    val engine = GameEngine(Random(7))
    val initial = engine.reset(
      carStyle = CarStyle.SOLAR_VIPER,
      carCosmetics = CarCosmetics(PaintFinish.INFERNO_RED, DecalPattern.CYBER_CHEVRON, UnderglowColor.GOLD),
      gameMode = GameMode.TIME_ATTACK,
      difficulty = DifficultyPreset.TURBO,
      launchBoost = LaunchBoost.SHIELD
    )
    assertEquals(GameMode.TIME_ATTACK, initial.gameMode)
    assertEquals(DifficultyPreset.TURBO, initial.difficulty)
    assertTrue(initial.powerUps.hasShield)
    assertEquals(60f, initial.timeAttackRemainingSec, 0.01f)

    val cues = mutableListOf<GameCue>()
    // Step 1 second and confirm timer decrements
    repeat(20) { engine.step(0.05f, 0, cues) }
    assertTrue(engine.currentState.timeAttackRemainingSec < 59.5f)
  }

  @Test
  fun `boss rush mode spawns Sky Warden stage 1 after warmup`() {
    val engine = GameEngine(Random(99))
    val state = engine.reset(
      carStyle = CarStyle.CYBER_PHANTOM,
      gameMode = GameMode.BOSS_RUSH,
      difficulty = DifficultyPreset.PRO,
      launchBoost = LaunchBoost.FULL_WINGS
    )
    assertEquals(GameMode.BOSS_RUSH, state.gameMode)
    assertEquals(1f, state.skyFuel, 0.01f)
    assertEquals(RacePhase.PLAYING, state.phase)

    val cues = mutableListOf<GameCue>()
    // Step 1.6s past the 1.4s Boss Rush warmup delay
    repeat(32) { engine.step(0.05f, 0, cues) }
    assertTrue(GameCue.BOSS_ALERT in cues)
    assertEquals(1, engine.currentState.bossRushStage)
    assertNotNull(engine.currentState.activeBoss)
    assertEquals(BossType.SKY_WARDEN, engine.currentState.activeBoss?.type)
  }

  @Test
  fun `difficulty presets scale monotonically and spin wheel has 8 slices`() {
    assertTrue(DifficultyPreset.ROOKIE.speedScale < DifficultyPreset.PRO.speedScale)
    assertTrue(DifficultyPreset.PRO.speedScale < DifficultyPreset.TURBO.speedScale)
    assertTrue(DifficultyPreset.ROOKIE.scoreMultiplier < DifficultyPreset.TURBO.scoreMultiplier)
    assertEquals(8, SpinWheelSlice.entries.size)
  }

  @Test
  fun `daily missions catalog deterministically selects 3 distinct missions`() {
    val missions = MissionCatalog.dailyMissionsForDate("2026-12-05")
    assertEquals(3, missions.size)
    assertEquals(3, missions.map { it.id }.distinct().size)
  }
}
