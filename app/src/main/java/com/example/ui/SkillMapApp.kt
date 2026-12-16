package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.auth.authStateFlow
import com.example.data.SkillMapRepository
import com.example.data.SkyAiRepository
import com.example.data.ThemeMode
import com.example.data.UserPreferencesRepository
import com.example.ui.components.CelebrationOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChallengeLabScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SkyMentorScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WorldsScreen
import com.example.ui.theme.SkillMapTheme
import com.example.viewmodel.SkillMapViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.serialization.Serializable

@Serializable
object JourneyRoute

@Serializable
object WorldsRoute

@Serializable
object SkyMentorRoute

@Serializable
object StudioRoute

@Serializable
data class ChallengeRoute(val challengeId: String)

@Serializable
object ProfileRoute

private data class TopLevelNavItem(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SkillMapApp(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var authRefreshTick by remember { mutableStateOf(0) }
    val activeUser = currentUser

    if (activeUser == null) {
        SkillMapTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AuthScreen(onAuthSuccess = { authRefreshTick++ })
            }
        }
    } else {
        val uid = activeUser.uid
        key(uid) {
            val viewModel: SkillMapViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SkillMapViewModel(
                            repository = SkillMapRepository(db),
                            aiRepository = SkyAiRepository(),
                            prefsRepository = UserPreferencesRepository(app),
                            currentUserId = uid,
                            displayNameHint = activeUser.displayName
                        )
                    }
                }
            )
            AuthenticatedSkillMapShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun AuthenticatedSkillMapShell(viewModel: SkillMapViewModel) {
    val uiPrefs by viewModel.uiPreferences.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (uiPrefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    SkillMapTheme(darkTheme = useDarkTheme) {
        val profileState by viewModel.profileState.collectAsStateWithLifecycle()
        val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
        val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
        val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
        val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
        val chatAiState by viewModel.chatAiState.collectAsStateWithLifecycle()
        val missionAiState by viewModel.missionAiState.collectAsStateWithLifecycle()
        val goalAiState by viewModel.goalAiState.collectAsStateWithLifecycle()
        val projectAiState by viewModel.projectAiState.collectAsStateWithLifecycle()
        val codeEvalState by viewModel.codeEvalState.collectAsStateWithLifecycle()
        val celebration by viewModel.celebration.collectAsStateWithLifecycle()
        val skySpeechBubble by viewModel.skySpeechBubble.collectAsStateWithLifecycle()
        val actionBannerError by viewModel.actionBannerError.collectAsStateWithLifecycle()

        val profile = (profileState as? UiState.Success)?.data
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val snackbarHostState = remember { SnackbarHostState() }
        val haptics = LocalHapticFeedback.current

        LaunchedEffect(actionBannerError) {
            val msg = actionBannerError ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissActionError()
        }

        LaunchedEffect(celebration) {
            if (celebration != null && uiPrefs.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }

        val topLevelItems = remember {
            listOf(
                TopLevelNavItem(
                    route = JourneyRoute,
                    labelRes = R.string.nav_journey,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_journey"
                ),
                TopLevelNavItem(
                    route = WorldsRoute,
                    labelRes = R.string.nav_worlds,
                    selectedIcon = Icons.Rounded.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    testTag = "nav_worlds"
                ),
                TopLevelNavItem(
                    route = SkyMentorRoute,
                    labelRes = R.string.nav_sky,
                    selectedIcon = Icons.Rounded.AutoAwesome,
                    unselectedIcon = Icons.Outlined.AutoAwesome,
                    testTag = "nav_sky"
                ),
                TopLevelNavItem(
                    route = StudioRoute,
                    labelRes = R.string.nav_studio,
                    selectedIcon = Icons.Rounded.Workspaces,
                    unselectedIcon = Icons.Outlined.Workspaces,
                    testTag = "nav_studio"
                )
            )
        }

        val showTopLevelChrome = currentDestination?.let { dest ->
            dest.hasRoute<JourneyRoute>() ||
                dest.hasRoute<WorldsRoute>() ||
                dest.hasRoute<SkyMentorRoute>() ||
                dest.hasRoute<StudioRoute>()
        } ?: true

        fun navigateTopLevel(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showTopLevelChrome && !useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topLevelItems.forEach { item ->
                                val selected = when (item.route) {
                                    is JourneyRoute -> currentDestination?.hasRoute<JourneyRoute>() == true
                                    is WorldsRoute -> currentDestination?.hasRoute<WorldsRoute>() == true
                                    is SkyMentorRoute -> currentDestination?.hasRoute<SkyMentorRoute>() == true
                                    is StudioRoute -> currentDestination?.hasRoute<StudioRoute>() == true
                                    else -> false
                                }
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelChrome && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            topLevelItems.forEach { item ->
                                val selected = when (item.route) {
                                    is JourneyRoute -> currentDestination?.hasRoute<JourneyRoute>() == true
                                    is WorldsRoute -> currentDestination?.hasRoute<WorldsRoute>() == true
                                    is SkyMentorRoute -> currentDestination?.hasRoute<SkyMentorRoute>() == true
                                    is StudioRoute -> currentDestination?.hasRoute<StudioRoute>() == true
                                    else -> false
                                }
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = JourneyRoute,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() },
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            composable<JourneyRoute> {
                                JourneyScreen(
                                    profileState = profileState,
                                    missionsState = missionsState,
                                    missionAiState = missionAiState,
                                    skySpeechBubble = skySpeechBubble,
                                    onSkyTap = { viewModel.onSkyTapped() },
                                    onDismissBubble = { viewModel.dismissSkyBubble() },
                                    onAdvanceMission = { viewModel.advanceMission(it) },
                                    onRefreshMissionsAi = { viewModel.refreshDailyMissionsWithAi() },
                                    onOpenAskSky = { navigateTopLevel(SkyMentorRoute) },
                                    onOpenWorlds = { navigateTopLevel(WorldsRoute) },
                                    onOpenProfileSettings = { navController.navigate(ProfileRoute) },
                                    onRetryBootstrap = { viewModel.bootstrapProfile() }
                                )
                            }

                            composable<WorldsRoute> {
                                WorldsScreen(
                                    profile = profile,
                                    onOpenChallenge = { challengeId ->
                                        viewModel.resetCodeEvaluation()
                                        navController.navigate(ChallengeRoute(challengeId))
                                    }
                                )
                            }

                            composable<SkyMentorRoute> {
                                SkyMentorScreen(
                                    profile = profile,
                                    messages = chatMessages,
                                    aiState = chatAiState,
                                    voiceAutoSpeak = uiPrefs.voiceAutoSpeak,
                                    onSendMessage = { text, onReply ->
                                        viewModel.sendMentorMessage(text, onReply)
                                    },
                                    onLanguageSelected = { lang ->
                                        val p = profile ?: return@SkyMentorScreen
                                        viewModel.updateStudentPreferences(
                                            displayName = p.displayName,
                                            focusTrack = p.focusTrack,
                                            weeklyXpGoal = p.weeklyXpGoal,
                                            language = lang
                                        )
                                    },
                                    onClearError = { viewModel.clearChatError() }
                                )
                            }

                            composable<StudioRoute> {
                                StudioScreen(
                                    profile = profile,
                                    goalsState = goalsState,
                                    projectsState = projectsState,
                                    goalAiState = goalAiState,
                                    projectAiState = projectAiState,
                                    onCreateGoal = { title, track, days, withAi ->
                                        viewModel.createGoalWithAiRoadmap(title, track, days, withAi)
                                    },
                                    onAdvanceGoal = { viewModel.advanceGoalStep(it) },
                                    onDeleteGoal = { viewModel.deleteGoal(it) },
                                    onCreateProject = { title, summary, stack, worldId, review ->
                                        viewModel.createProjectShowcase(title, summary, stack, worldId, review)
                                    },
                                    onRequestProjectReview = { viewModel.requestAiReviewForExistingProject(it) },
                                    onDeleteProject = { viewModel.deleteProject(it) },
                                    onRetry = { viewModel.bootstrapProfile() }
                                )
                            }

                            composable<ChallengeRoute> { backStackEntry ->
                                val route = backStackEntry.toRoute<ChallengeRoute>()
                                ChallengeLabScreen(
                                    challengeId = route.challengeId,
                                    evalState = codeEvalState,
                                    onSubmitCode = { challenge, code ->
                                        viewModel.submitCodeChallenge(challenge, code)
                                    },
                                    onResetEvaluation = { viewModel.resetCodeEvaluation() },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ProfileRoute> {
                                ProfileSettingsScreen(
                                    profile = profile,
                                    uiPreferences = uiPrefs,
                                    onSaveProfile = { name, track, goal, lang ->
                                        viewModel.updateStudentPreferences(name, track, goal, lang)
                                    },
                                    onThemeModeChange = { viewModel.setThemeMode(it) },
                                    onVoiceAutoSpeakChange = { viewModel.setVoiceAutoSpeak(it) },
                                    onHapticsChange = { viewModel.setHapticsEnabled(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }

            CelebrationOverlay(
                event = celebration,
                onDismiss = { viewModel.dismissCelebration() }
            )
        }
    }
}
