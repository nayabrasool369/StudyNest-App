package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.model.GoalStatus
import com.example.model.LearningGoal
import com.example.model.ProjectShowcase
import com.example.model.StudentProfile
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.LocalSkillMapTokens
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.UiState

@Composable
fun StudioScreen(
    profile: StudentProfile?,
    goalsState: UiState<List<LearningGoal>>,
    projectsState: UiState<List<ProjectShowcase>>,
    goalAiState: AiTaskState,
    projectAiState: AiTaskState,
    onCreateGoal: (title: String, track: String, days: Long, generateAi: Boolean) -> Unit,
    onAdvanceGoal: (LearningGoal) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onCreateProject: (title: String, summary: String, techStack: String, worldId: String, requestReview: Boolean) -> Unit,
    onRequestProjectReview: (ProjectShowcase) -> Unit,
    onDeleteProject: (String) -> Unit,
    onRetry: () -> Unit
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }
    var showAddGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showAddProjectDialog by rememberSaveable { mutableStateOf(false) }

    val sectionTitles = listOf("Goals", "Showcase", "Badges")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("studio_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Learning Studio", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Goals, portfolio showcases, and badges",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (selectedSection == 0) {
                    FilledTonalButton(
                        onClick = { showAddGoalDialog = true },
                        modifier = Modifier.testTag("add_goal_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Goal")
                    }
                } else if (selectedSection == 1) {
                    FilledTonalButton(
                        onClick = { showAddProjectDialog = true },
                        modifier = Modifier.testTag("add_project_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Publish")
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                sectionTitles.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = sectionTitles.size),
                        modifier = Modifier.testTag("studio_segment_$index")
                    ) {
                        Text(label)
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> GoalsTabContent(
                goalsState = goalsState,
                goalAiState = goalAiState,
                onAdvanceGoal = onAdvanceGoal,
                onDeleteGoal = onDeleteGoal,
                onOpenCreate = { showAddGoalDialog = true },
                onRetry = onRetry
            )
            1 -> ProjectsTabContent(
                projectsState = projectsState,
                projectAiState = projectAiState,
                onRequestReview = onRequestProjectReview,
                onDeleteProject = onDeleteProject,
                onOpenCreate = { showAddProjectDialog = true },
                onRetry = onRetry
            )
            else -> AchievementsTabContent(profile = profile)
        }
    }

    if (showAddGoalDialog) {
        AddGoalDialog(
            defaultTrack = profile?.focusTrack ?: "AI & Mobile Systems",
            onDismiss = { showAddGoalDialog = false },
            onConfirm = { title, track, days, withAi ->
                showAddGoalDialog = false
                onCreateGoal(title, track, days, withAi)
            }
        )
    }

    if (showAddProjectDialog) {
        AddProjectDialog(
            onDismiss = { showAddProjectDialog = false },
            onConfirm = { title, summary, stack, worldId, withAi ->
                showAddProjectDialog = false
                onCreateProject(title, summary, stack, worldId, withAi)
            }
        )
    }
}

@Composable
private fun GoalsTabContent(
    goalsState: UiState<List<LearningGoal>>,
    goalAiState: AiTaskState,
    onAdvanceGoal: (LearningGoal) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onRetry: () -> Unit
) {
    val tokens = LocalSkillMapTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (goalAiState == AiTaskState.Loading) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("SKY is crafting your personalized learning roadmap...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (goalAiState is AiTaskState.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = goalAiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        when (goalsState) {
            is UiState.Loading -> items(2) { SkeletonCard(height = 120.dp) }
            is UiState.Error -> item { ErrorStateCard(goalsState.message, onRetry) }
            is UiState.Success -> {
                val goals = goalsState.data
                if (goals.isEmpty()) {
                    item {
                        EmptyStudioCard(
                            icon = Icons.Rounded.Flag,
                            title = "Set Your First Learning Goal",
                            subtitle = "Define what you want to master next and let SKY build a milestone roadmap.",
                            buttonLabel = "Create Learning Goal",
                            onClick = onOpenCreate
                        )
                    }
                } else {
                    items(goals, key = { it.id }) { goal ->
                        val isDone = goal.resolvedStatus() == GoalStatus.COMPLETED
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isDone) tokens.successContainer else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (isDone) "COMPLETED" else "${goal.track} • ${goal.targetDays}d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDone) tokens.success else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete goal"
                                        )
                                    }
                                }

                                Text(goal.title, style = MaterialTheme.typography.titleMedium)

                                if (goal.aiRoadmapSummary.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = goal.aiRoadmapSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { goal.progressFraction() },
                                        color = if (isDone) tokens.success else tokens.electricBlue,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "${goal.completedSteps}/${goal.totalSteps}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }

                                if (!isDone) {
                                    OutlinedButton(
                                        onClick = { onAdvanceGoal(goal) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Complete Next Milestone (+35 XP)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectsTabContent(
    projectsState: UiState<List<ProjectShowcase>>,
    projectAiState: AiTaskState,
    onRequestReview: (ProjectShowcase) -> Unit,
    onDeleteProject: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onRetry: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (projectAiState == AiTaskState.Loading) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("SKY is reviewing your project architecture...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (projectAiState is AiTaskState.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = projectAiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        when (projectsState) {
            is UiState.Loading -> items(2) { SkeletonCard(height = 130.dp) }
            is UiState.Error -> item { ErrorStateCard(projectsState.message, onRetry) }
            is UiState.Success -> {
                val projects = projectsState.data
                if (projects.isEmpty()) {
                    item {
                        EmptyStudioCard(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "Showcase Your Builds",
                            subtitle = "Document apps, scripts, or models you've built and get portfolio feedback from SKY.",
                            buttonLabel = "Add Project Showcase",
                            onClick = onOpenCreate
                        )
                    }
                } else {
                    items(projects, key = { it.id }) { project ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteProject(project.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete project"
                                        )
                                    }
                                }
                                Text(
                                    text = project.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (project.techStack.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        project.techStack.forEach { tech ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = tech,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (project.aiFeedback.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "SKY Portfolio Review",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Text(
                                                text = project.aiFeedback,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onRequestReview(project) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ask SKY for Feedback")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsTabContent(profile: StudentProfile?) {
    val unlocked = profile?.unlockedAchievements.orEmpty().toSet()
    val tokens = LocalSkillMapTokens.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_achievement_showcase),
                        contentDescription = stringResource(R.string.cd_achievement_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        item {
            Text(
                text = "${unlocked.size} of ${CurriculumCatalog.achievements.size} Achievements Unlocked",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(CurriculumCatalog.achievements, key = { it.id }) { badge ->
            val isUnlocked = badge.id in unlocked
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isUnlocked) tokens.success.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isUnlocked) tokens.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) tokens.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isUnlocked) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Unlocked",
                            tint = tokens.success
                        )
                    } else {
                        Text(
                            text = "+${badge.xpBonus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStudioCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(36.dp)
            )
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onClick) {
                Text(buttonLabel)
            }
        }
    }
}

@Composable
private fun AddGoalDialog(
    defaultTrack: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var track by rememberSaveable { mutableStateOf(defaultTrack) }
    var daysText by rememberSaveable { mutableStateOf("14") }
    var generateAi by rememberSaveable { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Learning Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal title") },
                    placeholder = { Text("e.g. Ship an AI Compose App") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = track,
                    onValueChange = { track = it },
                    label = { Text("Track") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Target days") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = generateAi, onCheckedChange = { generateAi = it })
                    Text("Generate SKY AI roadmap", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = daysText.toLongOrNull()?.coerceIn(1L, 365L) ?: 14L
                    onConfirm(title, track, days, generateAi)
                },
                enabled = title.trim().length >= 2
            ) {
                Text("Save Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var summary by rememberSaveable { mutableStateOf("") }
    var techStack by rememberSaveable { mutableStateOf("Kotlin, Compose, Firebase") }
    var requestReview by rememberSaveable { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Project Showcase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("What did you build?") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = { Text("Tech stack (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = requestReview, onCheckedChange = { requestReview = it })
                    Text("Include SKY AI feedback", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(title, summary, techStack, "world_kotlin", requestReview)
                },
                enabled = title.trim().length >= 2 && summary.trim().length >= 2
            ) {
                Text("Publish (+100 XP)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
