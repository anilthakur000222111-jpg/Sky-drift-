package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppDestination
import com.example.game.HapticEvent
import com.example.game.RacePhase
import com.example.game.SkyDriftViewModel
import com.example.game.TiltSensorController
import com.example.ui.game.RaceScreen
import com.example.ui.garage.GarageScreen
import com.example.ui.home.HomeScreen
import com.example.ui.missions.MissionsScreen
import com.example.ui.theme.SkyDriftTheme
import com.example.ui.vault.MysteryVaultScreen
import com.example.ui.wheel.SpinWheelScreen

class MainActivity : ComponentActivity() {

    private val viewModel: SkyDriftViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            SkyDriftTheme {
                SkyDriftApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SkyDriftApp(viewModel: SkyDriftViewModel) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val raceState by viewModel.raceState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val tiltController = remember(context) {
        TiltSensorController(context) { normalizedX ->
            viewModel.onTiltNormalized(normalizedX)
        }
    }

    // Bind accelerometer strictly when actively racing with Tilt Steering enabled
    val shouldTrackTilt = destination == AppDestination.RACING &&
        raceState.phase == RacePhase.PLAYING &&
        profile.tiltSteeringEnabled

    DisposableEffect(shouldTrackTilt, tiltController) {
        if (shouldTrackTilt) {
            tiltController.start()
        } else {
            tiltController.stop()
            viewModel.onTiltNormalized(0f)
        }
        onDispose {
            tiltController.stop()
        }
    }

    DisposableEffect(lifecycleOwner, tiltController) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                tiltController.stop()
                viewModel.pauseIfPlaying()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            tiltController.stop()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.hapticEvents.collect { event ->
            val type = when (event) {
                HapticEvent.LIGHT_TAP -> HapticFeedbackType.TextHandleMove
                HapticEvent.LAUNCH_FLIGHT,
                HapticEvent.MYSTERY_GIFT,
                HapticEvent.IMPACT -> HapticFeedbackType.LongPress
            }
            haptic.performHapticFeedback(type)
        }
    }

    Crossfade(
        targetState = destination,
        animationSpec = tween(220),
        label = "skydrift_destination"
    ) { screen ->
        when (screen) {
            AppDestination.HOME -> HomeScreen(
                profile = profile,
                onStartRace = viewModel::startNewRace,
                onSelectGameMode = viewModel::selectGameMode,
                onSelectDifficulty = viewModel::selectDifficulty,
                onSelectZone = viewModel::selectStartingZone,
                onOpenGarage = viewModel::openGarage,
                onOpenMysteryVault = viewModel::openMysteryVault,
                onOpenMissions = viewModel::openMissions,
                onOpenSpinWheel = viewModel::openSpinWheel,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleTilt = viewModel::toggleTiltSteering
            )

            AppDestination.RACING -> RaceScreen(
                state = raceState,
                soundEnabled = profile.soundEnabled,
                musicEnabled = profile.musicEnabled,
                tiltEnabled = profile.tiltSteeringEnabled,
                onStepFrame = viewModel::stepFrame,
                onSteerDelta = viewModel::onSteerDelta,
                onDoubleTapScreen = viewModel::onDoubleTapScreen,
                onTogglePause = viewModel::togglePause,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleTilt = viewModel::toggleTiltSteering,
                onRestart = viewModel::startNewRace,
                onNavigateHome = viewModel::navigateHome
            )

            AppDestination.GARAGE -> GarageScreen(
                profile = profile,
                onSelectOrUnlockCar = viewModel::selectOrUnlockCar,
                onUpgradeCarStat = viewModel::upgradeCarStat,
                onUpdateCarCosmetics = viewModel::updateCarCosmetics,
                onBack = viewModel::navigateHome
            )

            AppDestination.MYSTERY_VAULT -> MysteryVaultScreen(
                profile = profile,
                onBack = viewModel::navigateHome
            )

            AppDestination.MISSIONS -> MissionsScreen(
                profile = profile,
                onClaimDailyMission = viewModel::claimDailyMission,
                onClaimAchievement = viewModel::claimAchievement,
                onBack = viewModel::navigateHome
            )

            AppDestination.SPIN_WHEEL -> SpinWheelScreen(
                profile = profile,
                onWheelTick = viewModel::playWheelTick,
                onPrizeWon = viewModel::awardSpinWheelSlice,
                onBack = viewModel::navigateHome
            )
        }
    }
}
