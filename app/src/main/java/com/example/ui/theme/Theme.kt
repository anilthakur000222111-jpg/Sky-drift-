package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SkyDriftExtendedColors(
    val gold: Color = MysteryGold,
    val amber: Color = MysteryAmber,
    val cyan: Color = ElectricCyan,
    val magenta: Color = PrismaticMagenta,
    val violet: Color = VividViolet,
    val emerald: Color = EmeraldBoost,
    val coral: Color = CoralTurbo,
    val surfaceGlass: Color = Color(0xCC111833),
    val surfaceBorder: Color = BorderGlow,
    val textMuted: Color = MistSilver
)

val LocalSkyDriftColors = staticCompositionLocalOf { SkyDriftExtendedColors() }

private val SkyDriftDarkColorScheme = darkColorScheme(
    primary = CoralTurbo,
    onPrimary = CloudWhite,
    primaryContainer = Color(0xFF4F1A0F),
    onPrimaryContainer = CoralGlow,
    secondary = ElectricCyan,
    onSecondary = OnCyan,
    secondaryContainer = CyanDeep,
    onSecondaryContainer = ElectricCyan,
    tertiary = MysteryGold,
    onTertiary = OnGold,
    tertiaryContainer = Color(0xFF473100),
    onTertiaryContainer = MysteryGold,
    background = MidnightIndigo,
    onBackground = CloudWhite,
    surface = DeepCockpit,
    onSurface = CloudWhite,
    surfaceVariant = TwilightCard,
    onSurfaceVariant = MistSilver,
    surfaceContainerHighest = ElevatedTrack,
    outline = BorderGlow,
    outlineVariant = Color(0xFF243059),
    error = DangerCrimson,
    onError = OnDanger
)

val SkyDriftShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SkyDriftTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = SkyDriftExtendedColors()
    CompositionLocalProvider(LocalSkyDriftColors provides extendedColors) {
        MaterialTheme(
            colorScheme = SkyDriftDarkColorScheme,
            typography = SkyDriftTypography,
            shapes = SkyDriftShapes,
            content = content
        )
    }
}

object SkyDriftPalette {
    val extended: SkyDriftExtendedColors
        @Composable
        get() = LocalSkyDriftColors.current
}
