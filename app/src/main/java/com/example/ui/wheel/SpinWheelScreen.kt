package com.example.ui.wheel

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerProfile
import com.example.game.LaunchBoost
import com.example.game.SpinWheelSlice
import com.example.ui.theme.SkyDriftPalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SpinWheelScreen(
    profile: PlayerProfile,
    onWheelTick: () -> Unit,
    onPrizeWon: (SpinWheelSlice) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(enabled = true) { onBack() }

    val ext = SkyDriftPalette.extended
    val scope = rememberCoroutineScope()
    val slices = remember { SpinWheelSlice.entries }
    val sweepAngle = 360f / slices.size
    val rotationAnim = remember { Animatable(0f) }

    var isSpinning by remember { mutableStateOf(false) }
    var lastWonSlice by remember { mutableStateOf<SpinWheelSlice?>(null) }
    var lastTickBucket by remember { mutableIntStateOf(0) }

    LaunchedEffect(rotationAnim.value, isSpinning) {
        if (isSpinning) {
            val bucket = floor(rotationAnim.value / sweepAngle).toInt()
            if (bucket != lastTickBucket) {
                lastTickBucket = bucket
                onWheelTick()
            }
        }
    }

    fun triggerSpin() {
        if (isSpinning || !profile.canSpinWheel) return
        isSpinning = true
        lastWonSlice = null

        val targetIndex = Random.nextInt(slices.size)
        val targetSlice = slices[targetIndex]
        val jitter = (Random.nextFloat() * 2f - 1f) * (sweepAngle * 0.28f)
        val currentMod = ((rotationAnim.value % 360f) + 360f) % 360f
        val desiredMod = (((-(targetIndex * sweepAngle + sweepAngle / 2f) + jitter) % 360f) + 360f) % 360f
        val delta = ((desiredMod - currentMod) + 360f) % 360f
        val extraTurns = (5 + Random.nextInt(2)) * 360f
        val finalAngle = rotationAnim.value + extraTurns + delta

        scope.launch {
            rotationAnim.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(
                    durationMillis = 4200,
                    easing = CubicBezierEasing(0.12f, 0.85f, 0.22f, 1.0f)
                )
            )
            isSpinning = false
            lastWonSlice = targetSlice
            onPrizeWon(targetSlice)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A112A), Color(0xFF1A133B), Color(0xFF090E21))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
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
                        .testTag("wheel_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.label_wheel_title),
                    style = MaterialTheme.typography.titleLarge,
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

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.label_wheel_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status badges (Free spin / Bonus tokens / Pending Boost)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusColor = when {
                        profile.isFreeDailySpinReady -> ext.emerald
                        profile.bonusSpinTokens > 0 -> ext.gold
                        else -> ext.textMuted
                    }
                    val statusText = when {
                        profile.isFreeDailySpinReady -> stringResource(R.string.label_free_spin_ready)
                        profile.bonusSpinTokens > 0 -> stringResource(R.string.label_bonus_tokens, profile.bonusSpinTokens)
                        else -> stringResource(R.string.label_come_back_tomorrow)
                    }
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                if (profile.pendingLaunchBoost != LaunchBoost.NONE) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = profile.pendingLaunchBoost.accentColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, profile.pendingLaunchBoost.accentColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = profile.pendingLaunchBoost.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "QUEUED NEXT RACE: ${profile.pendingLaunchBoost.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Animated Prize Wheel Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .widthIn(max = 340.dp)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    MysteryWheelCanvas(
                        slices = slices,
                        rotationDeg = rotationAnim.value,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Winning Prize Reveal Card
                AnimatedVisibility(
                    visible = lastWonSlice != null && !isSpinning,
                    enter = fadeIn() + scaleIn(initialScale = 0.9f)
                ) {
                    lastWonSlice?.let { won ->
                        Surface(
                            color = Color(0xEE121B3A),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(2.dp, ext.gold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .testTag("wheel_prize_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = ext.gold,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WON: ${won.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.gold
                                    )
                                    Text(
                                        text = won.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Spin CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val enabled = !isSpinning && profile.canSpinWheel
                Button(
                    onClick = { triggerSpin() },
                    enabled = enabled,
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color(0xFF1F2A4D)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("spin_wheel_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = if (enabled) {
                                    Brush.horizontalGradient(listOf(ext.gold, ext.coral, ext.magenta))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xFF232C4E), Color(0xFF232C4E)))
                                },
                                shape = RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                tint = if (enabled) Color.White else ext.textMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = when {
                                    isSpinning -> "SPINNING..."
                                    profile.isFreeDailySpinReady -> "FREE DAILY SPIN!"
                                    profile.bonusSpinTokens > 0 -> "USE BONUS TOKEN (${profile.bonusSpinTokens})"
                                    else -> stringResource(R.string.action_spin_now)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (enabled) Color.White else ext.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MysteryWheelCanvas(
    slices: List<SpinWheelSlice>,
    rotationDeg: Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = remember {
        TextStyle(
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp
        )
    }

    Canvas(modifier = modifier) {
        val diameter = size.minDimension * 0.88f
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f + size.minDimension * 0.03f)
        val topLeft = Offset(center.x - radius, center.y - radius)
        val sweep = 360f / slices.size

        // Ambient glow behind wheel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFD166), Color(0x2200E5FF), Color.Transparent),
                center = center,
                radius = radius * 1.18f
            ),
            radius = radius * 1.18f,
            center = center
        )

        // Outer metallic bezel
        drawCircle(
            color = Color(0xFF141C3A),
            radius = radius + 14.dp.toPx(),
            center = center
        )
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF00E5FF), Color(0xFFFFD166), Color(0xFFF72585), Color(0xFF00E5FF)),
                center = center
            ),
            radius = radius + 12.dp.toPx(),
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )

        // Wheel slices + labels
        slices.forEachIndexed { index, slice ->
            val startAngle = rotationDeg + index * sweep - 90f
            drawArc(
                color = slice.sliceColor,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter)
            )
            // Subtle inner highlight wedge border
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = 1.8.dp.toPx())
            )

            // Draw readable radial label
            val midAngleDeg = startAngle + sweep / 2f
            val measured = textMeasurer.measure(slice.label, style = labelStyle)
            rotate(degrees = midAngleDeg, pivot = center) {
                val textX = center.x + radius * 0.42f
                val textY = center.y - measured.size.height / 2f
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(textX, textY)
                )
            }
        }

        // Rim LED lights (16 alternating dots around bezel)
        val ledRadius = radius + 6.dp.toPx()
        val blinkShift = (floor(rotationDeg / 22.5f).toInt()) and 1
        for (i in 0 until 16) {
            val angleRad = (i * 22.5) * PI / 180.0
            val dotX = center.x + (cos(angleRad) * ledRadius).toFloat()
            val dotY = center.y + (sin(angleRad) * ledRadius).toFloat()
            val lit = ((i + blinkShift) % 2 == 0)
            drawCircle(
                color = if (lit) Color(0xFFFFD166) else Color(0xFF00E5FF).copy(alpha = 0.55f),
                radius = if (lit) 3.4.dp.toPx() else 2.2.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }

        // Center hub cap
        drawCircle(
            color = Color(0xFF0B122A),
            radius = radius * 0.20f,
            center = center
        )
        drawCircle(
            color = Color(0xFFFFD166),
            radius = radius * 0.20f,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = radius * 0.08f,
            center = center
        )

        // Top 12-o'clock pointer triangle
        val pointerTipY = center.y - radius + 6.dp.toPx()
        val pointerBaseY = center.y - radius - 18.dp.toPx()
        val pointerHalfW = 14.dp.toPx()
        val pointerPath = Path().apply {
            moveTo(center.x, pointerTipY)
            lineTo(center.x - pointerHalfW, pointerBaseY)
            lineTo(center.x + pointerHalfW, pointerBaseY)
            close()
        }
        drawPath(pointerPath, color = Color(0xFFFFD166))
        drawPath(pointerPath, color = Color.White, style = Stroke(width = 2.dp.toPx()))
    }
}
