package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DailyMission
import com.example.model.StudentProfile
import com.example.ui.components.SkeletonCard
import com.example.ui.components.SkyAvatarView
import com.example.ui.components.SkySpeechBubble
import com.example.ui.components.WeeklyXpChart
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalSkillMapTokens
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MidnightNavyLight
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.UiState

@Composable
fun JourneyScreen(
    profileState: UiState<StudentProfile?>,
    missionsState: UiState<List<DailyMission>>,
    missionAiState: AiTaskState,
    skySpeechBubble: String?,
    onSkyTap: () -> Unit,
    onDismissBubble: () -> Unit,
    onAdvanceMission: (DailyMission) -> Unit,
    onRefreshMissionsAi: () -> Unit,
    onOpenAskSky: () -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onRetryBootstrap: () -> Unit
) {
    var showTimer by remember { mutableStateOf(false) }
    var showResume by remember { mutableStateOf(false) }

    if (showTimer) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { showTimer = false }) { Text("← Back") }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Study Timer", style = MaterialTheme.typography.titleLarge)
            }
            StudyTimerScreen(onTimerComplete = { })
        }
        return
    }
    if (showResume) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { showResume = false }) { Text("← Back") }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Resume Maker", style = MaterialTheme.typography.titleLarge)
            }
            ResumeMakerScreen()
        }
        return
    }

    val tokens = LocalSkillMapTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("journey_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val profile = (profileState as? UiState.Success)?.data
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = if (profile != null) "Welcome back, ${profile.displayName}" else "SkillMap AI", style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = profile?.focusTrack ?: "Charting your skill constellation", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (profile != null) {
                        Surface(shape = RoundedCornerShape(16.dp), color = tokens.warningContainer) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Rounded.LocalFireDepartment, contentDescription = "Streak", tint = AmberWarning, modifier = Modifier.size(16.dp))
                                Text(text = "${profile.streakDays}d", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    IconButton(onClick = onOpenProfileSettings, modifier = Modifier.testTag("profile_settings_button")) {
                        Icon(imageVector = Icons.Rounded.Settings, contentDescription = "Profile and settings")
                    }
                }
            }
        }
        item {
            when (profileState) {
                is UiState.Loading -> SkeletonCard(height = 196.dp)
                is UiState.Error -> ErrorStateCard(message = profileState.message, onRetry = onRetryBootstrap)
                is UiState.Success -> {
                    val profile = profileState.data
                    if (profile == null) SkeletonCard(height = 196.dp)
                    else HeroSkyCard(profile = profile, onSkyTap = onSkyTap, onOpenAskSky = onOpenAskSky, onOpenWorlds = onOpenWorlds)
                }
            }
        }
        item {
            AnimatedVisibility(visible = !skySpeechBubble.isNullOrBlank()) {
                SkySpeechBubble(message = skySpeechBubble.orEmpty(), onDismiss = onDismissBubble)
            }
        }
        // STUDY TIMER CARD
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth().clickable { showTimer = true }) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "⏱️", style = MaterialTheme.typography.headlineMedium)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Study Timer", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Focus • 25 min = +20 XP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = "Start →", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        // RESUME MAKER CARD - KOTHA
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer), modifier = Modifier.fillMaxWidth().clickable { showResume = true }) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "📄", style = MaterialTheme.typography.headlineMedium)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Resume Maker + ATS Check", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Role ki tagga resume • ATS Score", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = "Create →", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(text = "Daily Missions", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = "Personalized quests for steady mastery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(onClick = onRefreshMissionsAi, enabled = missionAiState != AiTaskState.Loading, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp), modifier = Modifier.testTag("generate_missions_button")) {
                    if (missionAiState == AiTaskState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crafting...", maxLines = 1, softWrap = false)
                    } else {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refresh", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        if (missionAiState is AiTaskState.Error) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(text = missionAiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }
        }
        when (missionsState) {
            is UiState.Loading -> { items(2) { SkeletonCard(height = 96.dp) } }
            is UiState.Error -> { item { ErrorStateCard(message = missionsState.message, onRetry = onRetryBootstrap) } }
            is UiState.Success -> {
                val missions = missionsState.data.sortedBy { it.missionCompleted }
                if (missions.isEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Ready for today's quests?", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Ask SKY to generate 3 custom missions for your track.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = onRefreshMissionsAi) { Text("Generate Missions") }
                            }
                        }
                    }
                } else {
                    items(missions.take(6), key = { it.id }) { mission -> MissionCard(mission = mission, onAdvance = { onAdvanceMission(mission) }) }
                }
            }
        }
        item {
            val profile = (profileState as? UiState.Success)?.data
            if (profile != null) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) { WeeklyXpChart(dailyXp = profile.dailyActivityXp, weeklyGoal = profile.weeklyXpGoal) }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroSkyCard(profile: StudentProfile, onSkyTap: () -> Unit, onOpenAskSky: () -> Unit, onOpenWorlds: () -> Unit) {
    val xpProgress by animateFloatAsState(targetValue = profile.xpProgressFraction(), animationSpec = tween(durationMillis = 700), label = "xp_progress")
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MidnightNavy), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(colors = listOf(MidnightNavy, MidnightNavyLight))).padding(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SkyAvatarView(mood = profile.resolvedMood(), size = 96.dp, onClick = onSkyTap, modifier = Modifier.testTag("sky_hero_avatar"))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = ElectricBlue.copy(alpha = 0.28f)) {
                                Text(text = "LVL ${profile.level}", style = MaterialTheme.typography.labelLarge, color = CyanAccent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Text(text = "${profile.xp} XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "SKY • ${profile.resolvedMood().label}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Text(text = "Tap SKY for a tip or jump into ${profile.completedNodeIds.size} mastered nodes.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Next Level Progress", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                        Text(text = "${profile.xpIntoCurrentLevel()} / ${StudentProfile.XP_PER_LEVEL} XP", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                    }
                    LinearProgressIndicator(progress = { xpProgress }, color = CyanAccent, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenAskSky, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MaterialTheme.colorScheme.onPrimary), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("hero_ask_sky_button")) { Text("Talk to SKY") }
                    OutlinedButton(onClick = onOpenWorlds, border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("hero_explore_worlds_button")) { Text("Skill Worlds") }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(mission: DailyMission, onAdvance: () -> Unit) {
    val tokens = LocalSkillMapTokens.current
    val progress by animateFloatAsState(targetValue = mission.progressFraction(), animationSpec = tween(durationMillis = 500), label = "mission_progress")
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(width = 1.dp, color = if (mission.missionCompleted) tokens.success.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth().testTag("mission_card_${mission.id}")) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(text = mission.resolvedCategory().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null, tint = tokens.electricBlue, modifier = Modifier.size(14.dp))
                        Text(text = "+${mission.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = tokens.electricBlue)
                    }
                }
                Text(text = mission.title, style = MaterialTheme.typography.titleMedium)
                Text(text = mission.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinearProgressIndicator(progress = { progress }, color = if (mission.missionCompleted) tokens.success else tokens.electricBlue, trackColor = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
            }
            if (mission.missionCompleted) {
                Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = "Mission completed", tint = tokens.success, modifier = Modifier.size(30.dp))
            } else {
                IconButton(onClick = onAdvance, modifier = Modifier.testTag("advance_mission_${mission.id}")) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondary) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = "Complete mission step", tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.padding(6.dp).size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorStateCard(message: String, onRetry: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Sync Attention Needed", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
            OutlinedButton(onClick = onRetry) { Text("Retry") }
        }
    }
}