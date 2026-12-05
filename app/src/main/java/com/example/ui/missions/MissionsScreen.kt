package com.example.ui.missions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.game.MissionCatalog
import com.example.ui.theme.SkyDriftPalette

@Composable
fun MissionsScreen(
    profile: PlayerProfile,
    onClaimDailyMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = SkyDriftPalette.extended
    val dailyMissions = MissionCatalog.dailyMissionsForDate(profile.dailyDateKey)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1426), Color(0xFF131B38), Color(0xFF090E21))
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
                        .testTag("missions_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_missions),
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
                text = stringResource(R.string.label_missions_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderRow(
                        icon = Icons.Filled.MilitaryTech,
                        title = "${stringResource(R.string.label_daily_missions)} (${profile.dailyDateKey})",
                        accent = ext.emerald
                    )
                }

                items(dailyMissions, key = { it.id }) { mission ->
                    val current = (profile.dailyMetricProgress[mission.metric] ?: 0)
                        .coerceAtMost(mission.target)
                    val claimed = mission.id in profile.dailyClaimedIds
                    MissionProgressCard(
                        title = mission.title,
                        subtitle = "Daily Target • ${mission.rewardStars} ★",
                        current = current,
                        target = mission.target,
                        rewardStars = mission.rewardStars,
                        claimed = claimed,
                        accent = ext.emerald,
                        onClaim = { onClaimDailyMission(mission.id) },
                        testTag = "claim_daily_${mission.id}"
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeaderRow(
                        icon = Icons.Filled.EmojiEvents,
                        title = stringResource(R.string.label_achievements),
                        accent = ext.gold
                    )
                }

                items(MissionCatalog.achievements, key = { it.id }) { ach ->
                    val current = profile.achievementProgress(ach.id).coerceAtMost(ach.target)
                    val claimed = ach.id in profile.claimedAchievementIds
                    MissionProgressCard(
                        title = ach.title,
                        subtitle = ach.description,
                        current = current,
                        target = ach.target,
                        rewardStars = ach.rewardStars,
                        claimed = claimed,
                        accent = ach.accentColor,
                        onClaim = { onClaimAchievement(ach.id) },
                        testTag = "claim_ach_${ach.id}"
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}

@Composable
private fun MissionProgressCard(
    title: String,
    subtitle: String,
    current: Int,
    target: Int,
    rewardStars: Int,
    claimed: Boolean,
    accent: Color,
    onClaim: () -> Unit,
    testTag: String
) {
    val ext = SkyDriftPalette.extended
    val completed = current >= target
    val ratio = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (completed && !claimed) 1.5.dp else 1.dp,
            color = if (completed && !claimed) ext.gold else ext.surfaceBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$current / $target",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1F2B52))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onClaim,
                enabled = completed && !claimed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag(testTag),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        claimed -> ext.emerald.copy(alpha = 0.16f)
                        completed -> ext.gold
                        else -> Color(0xFF202A4B)
                    },
                    contentColor = when {
                        claimed -> ext.emerald
                        completed -> Color(0xFF2B1900)
                        else -> ext.textMuted
                    }
                )
            ) {
                if (claimed) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.label_claimed), style = MaterialTheme.typography.labelMedium)
                } else if (completed) {
                    Text(
                        stringResource(R.string.label_claim_stars, rewardStars),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Text(
                        "${stringResource(R.string.label_in_progress)} • +$rewardStars ★",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
