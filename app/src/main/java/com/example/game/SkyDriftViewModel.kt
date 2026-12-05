package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArcadeSoundEngine
import com.example.audio.SynthwaveMusicPlayer
import com.example.data.GamePreferencesRepository
import com.example.data.PlayerProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HapticEvent {
    LIGHT_TAP,
    LAUNCH_FLIGHT,
    MYSTERY_GIFT,
    IMPACT
}

class SkyDriftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val soundEngine = ArcadeSoundEngine()
    private val musicPlayer = SynthwaveMusicPlayer()
    private val engine = GameEngine()

    val profile: StateFlow<PlayerProfile> = repository.playerProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayerProfile()
    )

    private val _destination = MutableStateFlow(AppDestination.HOME)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _raceState = MutableStateFlow(engine.currentState)
    val raceState: StateFlow<RaceWorldState> = _raceState.asStateFlow()

    private val _hapticEvents = MutableSharedFlow<HapticEvent>(extraBufferCapacity = 8)
    val hapticEvents: SharedFlow<HapticEvent> = _hapticEvents.asSharedFlow()

    @Volatile
    private var latestTiltNormalized = 0f

    private var runBestBaseline = 0
    private var runRecorded = false
    private val cueScratch = ArrayList<GameCue>(10)

    init {
        viewModelScope.launch {
            profile.collect { p ->
                soundEngine.isEnabled = p.soundEnabled
                syncMusicPlayback(p.musicEnabled)
            }
        }
    }

    override fun onCleared() {
        musicPlayer.release()
        super.onCleared()
    }

    fun startNewRace() {
        viewModelScope.launch {
            val currentProfile = profile.value
            val mode = GameMode.fromId(currentProfile.selectedGameModeId)
            val difficulty = DifficultyPreset.fromId(currentProfile.selectedDifficultyId)
            val startingZone = RaceZone.fromId(currentProfile.selectedZoneId)
            val carStyle = CarStyle.fromId(currentProfile.selectedCarId)
            val carUpgrades = currentProfile.upgradesFor(carStyle.id)
            val carCosmetics = currentProfile.cosmeticsFor(carStyle.id)
            val launchBoost = repository.consumePendingLaunchBoost()

            runBestBaseline = currentProfile.bestForMode(mode)
            runRecorded = false
            _raceState.value = engine.reset(
                carStyle = carStyle,
                carUpgrades = carUpgrades,
                carCosmetics = carCosmetics,
                startingZone = startingZone,
                gameMode = mode,
                difficulty = difficulty,
                launchBoost = launchBoost
            )
            _destination.value = AppDestination.RACING
            syncMusicPlayback(currentProfile.musicEnabled)
        }
    }

    fun openGarage() {
        _destination.value = AppDestination.GARAGE
        musicPlayer.pauseLoop()
    }

    fun openMysteryVault() {
        _destination.value = AppDestination.MYSTERY_VAULT
        musicPlayer.pauseLoop()
    }

    fun openMissions() {
        _destination.value = AppDestination.MISSIONS
        musicPlayer.pauseLoop()
    }

    fun openSpinWheel() {
        _destination.value = AppDestination.SPIN_WHEEL
        musicPlayer.pauseLoop()
    }

    fun navigateHome() {
        if (_destination.value == AppDestination.RACING && _raceState.value.phase == RacePhase.PLAYING) {
            recordCurrentRunIfNeeded(_raceState.value)
        }
        _destination.value = AppDestination.HOME
        musicPlayer.pauseLoop()
    }

    fun togglePause() {
        val phase = _raceState.value.phase
        if (phase == RacePhase.PLAYING) {
            _raceState.value = engine.setPaused(true)
            musicPlayer.pauseLoop()
        } else if (phase == RacePhase.PAUSED) {
            _raceState.value = engine.setPaused(false)
            syncMusicPlayback(profile.value.musicEnabled)
        }
    }

    fun pauseIfPlaying() {
        musicPlayer.pauseLoop()
        if (_destination.value == AppDestination.RACING && _raceState.value.phase == RacePhase.PLAYING) {
            _raceState.value = engine.setPaused(true)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            repository.setSoundEnabled(!profile.value.soundEnabled)
        }
    }

    fun toggleMusic() {
        viewModelScope.launch {
            val next = !profile.value.musicEnabled
            repository.setMusicEnabled(next)
            syncMusicPlayback(next)
        }
    }

    fun toggleTiltSteering() {
        viewModelScope.launch {
            repository.setTiltSteeringEnabled(!profile.value.tiltSteeringEnabled)
            _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
        }
    }

    fun selectGameMode(mode: GameMode) {
        viewModelScope.launch {
            repository.selectGameMode(mode.id)
            _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
        }
    }

    fun selectDifficulty(preset: DifficultyPreset) {
        viewModelScope.launch {
            repository.selectDifficulty(preset.id)
            _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
        }
    }

    fun selectStartingZone(zone: RaceZone) {
        viewModelScope.launch {
            repository.selectZone(zone.id)
            _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
        }
    }

    fun selectOrUnlockCar(carStyle: CarStyle) {
        viewModelScope.launch {
            val current = profile.value
            if (carStyle.id in current.unlockedCarIds) {
                repository.selectCar(carStyle.id)
                _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
            } else if (current.totalStars >= carStyle.costStars) {
                val unlocked = repository.unlockAndSelectCar(carStyle.id, carStyle.costStars)
                if (unlocked) {
                    soundEngine.playMysteryGift(isLegendary = true)
                    _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
                }
            }
        }
    }

    fun upgradeCarStat(carId: String, stat: CarStatType) {
        viewModelScope.launch {
            val upgraded = repository.upgradeCarStat(carId, stat)
            if (upgraded) {
                soundEngine.playUpgradeOrClaim()
                _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
            }
        }
    }

    fun updateCarCosmetics(
        carId: String,
        paint: PaintFinish? = null,
        decal: DecalPattern? = null,
        underglow: UnderglowColor? = null
    ) {
        viewModelScope.launch {
            repository.updateCarCosmetics(carId, paint, decal, underglow)
            _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
        }
    }

    fun playWheelTick() {
        soundEngine.playStarPickup()
    }

    fun awardSpinWheelSlice(slice: SpinWheelSlice) {
        viewModelScope.launch {
            val awarded = repository.recordSpinWheelWin(slice)
            if (awarded) {
                soundEngine.playMysteryGift(isLegendary = slice == SpinWheelSlice.JACKPOT_150)
                _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
            }
        }
    }

    fun claimDailyMission(missionId: String) {
        viewModelScope.launch {
            val claimed = repository.claimDailyMission(missionId)
            if (claimed) {
                soundEngine.playUpgradeOrClaim()
                _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
            }
        }
    }

    fun claimAchievement(achievementId: String) {
        viewModelScope.launch {
            val claimed = repository.claimAchievement(achievementId)
            if (claimed) {
                soundEngine.playMysteryGift(isLegendary = true)
                _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
            }
        }
    }

    fun onSteerDelta(normalizedDx: Float) {
        engine.steerByDelta(normalizedDx)
    }

    fun onTiltNormalized(tiltX: Float) {
        latestTiltNormalized = tiltX
    }

    fun onDoubleTapScreen() {
        cueScratch.clear()
        _raceState.value = engine.onDoubleTapScreen(cueScratch)
        dispatchCues(cueScratch)
    }

    fun stepFrame(dtSec: Float) {
        if (_destination.value != AppDestination.RACING) return
        if (_raceState.value.phase != RacePhase.PLAYING) return

        if (profile.value.tiltSteeringEnabled) {
            engine.steerByTilt(latestTiltNormalized, dtSec)
        }

        cueScratch.clear()
        val next = engine.step(dtSec, runBestBaseline, cueScratch)
        _raceState.value = next
        dispatchCues(cueScratch)

        if ((next.phase == RacePhase.GAME_OVER || next.phase == RacePhase.VICTORY) && !runRecorded) {
            musicPlayer.pauseLoop()
            recordCurrentRunIfNeeded(next)
        }
    }

    private fun syncMusicPlayback(musicEnabled: Boolean) {
        val shouldPlay = musicEnabled &&
            _destination.value == AppDestination.RACING &&
            _raceState.value.phase == RacePhase.PLAYING
        if (shouldPlay) musicPlayer.startLoop() else musicPlayer.pauseLoop()
    }

    private fun recordCurrentRunIfNeeded(state: RaceWorldState) {
        if (runRecorded) return
        runRecorded = true
        val summary = RunTelemetrySummary(
            mode = state.gameMode,
            score = state.score,
            distanceMeters = state.distanceMeters,
            starsEarned = state.starsCollected,
            skyFlightSeconds = state.skyFlightSeconds.toInt(),
            skyRingsPassed = state.skyRingsPassed,
            nearMisses = state.nearMissCount,
            bossesDefeated = state.bossesDefeated,
            bossRushCleared = state.phase == RacePhase.VICTORY,
            overdriveCombos = state.overdriveTriggers,
            giftsByRewardId = state.giftsCollectedThisRun.groupingBy { it.id }.eachCount()
        )
        viewModelScope.launch {
            repository.recordRunResult(summary)
        }
    }

    private fun dispatchCues(cues: List<GameCue>) {
        for (cue in cues) {
            when (cue) {
                GameCue.TAKEOFF -> {
                    soundEngine.playTakeoff()
                    _hapticEvents.tryEmit(HapticEvent.LAUNCH_FLIGHT)
                }
                GameCue.LANDING -> {
                    soundEngine.playLanding()
                    _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
                }
                GameCue.MYSTERY_GIFT -> {
                    soundEngine.playMysteryGift(isLegendary = false)
                    _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
                }
                GameCue.MYSTERY_LEGENDARY -> {
                    soundEngine.playMysteryGift(isLegendary = true)
                    _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
                }
                GameCue.COMBO_OVERDRIVE -> {
                    soundEngine.playComboOverdrive()
                    _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
                }
                GameCue.BOSS_ALERT -> {
                    soundEngine.playBossAlert()
                    _hapticEvents.tryEmit(HapticEvent.IMPACT)
                }
                GameCue.BOSS_DEFEATED -> {
                    soundEngine.playBossDefeated()
                    _hapticEvents.tryEmit(HapticEvent.MYSTERY_GIFT)
                }
                GameCue.TURBULENCE -> {
                    soundEngine.playTurbulence()
                    _hapticEvents.tryEmit(HapticEvent.IMPACT)
                }
                GameCue.ZONE_SHIFT -> {
                    soundEngine.playZoneShift()
                    _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
                }
                GameCue.STAR_PICKUP -> soundEngine.playStarPickup()
                GameCue.SKY_RING -> {
                    soundEngine.playSkyRing()
                    _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
                }
                GameCue.NEAR_MISS -> {
                    soundEngine.playNearMiss()
                    _hapticEvents.tryEmit(HapticEvent.LIGHT_TAP)
                }
                GameCue.SHIELD_BOUNCE -> {
                    soundEngine.playShieldBounce()
                    _hapticEvents.tryEmit(HapticEvent.IMPACT)
                }
                GameCue.CRASH -> {
                    soundEngine.playCrash()
                    _hapticEvents.tryEmit(HapticEvent.IMPACT)
                }
            }
        }
    }
}
