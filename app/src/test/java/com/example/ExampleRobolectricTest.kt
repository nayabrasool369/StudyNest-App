package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.model.DailyMission
import com.example.model.LearningGoal
import com.example.model.MissionCategory
import com.example.model.SkyMood
import com.example.model.StudentProfile
import com.example.ui.screens.ChallengeLabScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WorldsScreen
import com.example.ui.theme.SkillMapTheme
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.CodeEvalState
import com.example.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app metadata and firebase database config resolve`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SkillMap AI", context.getString(R.string.app_name))
        assertTrue(context.getString(R.string.firestore_database_id).isNotBlank())
    }

    @Test
    fun `journey screen displays profile, sky avatar, and handles mission tap`() {
        val sampleProfile = StudentProfile(
            userId = "test_uid",
            displayName = "Aria",
            xp = 300L,
            level = 2L,
            streakDays = 4L,
            skyMood = SkyMood.CURIOUS.name,
            dailyActivityXp = listOf(20L, 40L, 50L, 30L, 60L, 50L, 50L)
        )
        val sampleMission = DailyMission(
            id = "m1",
            userId = "test_uid",
            title = "Master StateFlow",
            description = "Solve the immutable reducer lab.",
            category = MissionCategory.CODING.name,
            xpReward = 100L,
            progress = 0L,
            target = 1L,
            missionCompleted = false
        )
        var skyTapped = false
        var advancedId = ""

        composeTestRule.setContent {
            SkillMapTheme {
                JourneyScreen(
                    profileState = UiState.Success(sampleProfile),
                    missionsState = UiState.Success(listOf(sampleMission)),
                    missionAiState = AiTaskState.Idle,
                    skySpeechBubble = null,
                    onSkyTap = { skyTapped = true },
                    onDismissBubble = {},
                    onAdvanceMission = { advancedId = it.id },
                    onRefreshMissionsAi = {},
                    onOpenAskSky = {},
                    onOpenWorlds = {},
                    onOpenProfileSettings = {},
                    onRetryBootstrap = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Welcome back, Aria").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sky_hero_avatar").performClick()
        composeTestRule.onNodeWithTag("journey_screen").performScrollToNode(hasTestTag("mission_card_m1"))
        composeTestRule.onNodeWithText("Master StateFlow").assertIsDisplayed()
        composeTestRule.onNodeWithTag("advance_mission_m1").performClick()
        composeTestRule.waitForIdle()

        assertTrue(skyTapped)
        assertEquals("m1", advancedId)
    }

    @Test
    fun `worlds screen switches tracks and opens unlocked challenge`() {
        var openedChallengeId = ""
        composeTestRule.setContent {
            SkillMapTheme {
                WorldsScreen(
                    profile = StudentProfile(userId = "u1", completedNodeIds = emptyList()),
                    onOpenChallenge = { openedChallengeId = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("world_tab_world_ai").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skill_node_ai_structured_json").performClick()
        composeTestRule.waitForIdle()

        assertEquals("chal_ai_schema", openedChallengeId)
    }

    @Test
    fun `challenge lab screen renders prompt and triggers submit callback`() {
        var submitted = false
        composeTestRule.setContent {
            SkillMapTheme {
                ChallengeLabScreen(
                    challengeId = "chal_kt_state",
                    evalState = CodeEvalState.Idle,
                    onSubmitCode = { _, _ -> submitted = true },
                    onResetEvaluation = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("challenge_code_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("submit_challenge_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(submitted)
    }

    @Test
    fun `studio screen switches between goals, showcase, and badges`() {
        val sampleGoal = LearningGoal(
            id = "g1",
            userId = "u1",
            title = "Ship Compose App",
            track = "Mobile Engineering",
            targetDays = 14L,
            completedSteps = 2L,
            totalSteps = 5L
        )
        composeTestRule.setContent {
            SkillMapTheme {
                StudioScreen(
                    profile = StudentProfile(userId = "u1", unlockedAchievements = listOf("first_spark")),
                    goalsState = UiState.Success(listOf(sampleGoal)),
                    projectsState = UiState.Success(emptyList()),
                    goalAiState = AiTaskState.Idle,
                    projectAiState = AiTaskState.Idle,
                    onCreateGoal = { _, _, _, _ -> },
                    onAdvanceGoal = {},
                    onDeleteGoal = {},
                    onCreateProject = { _, _, _, _, _ -> },
                    onRequestProjectReview = {},
                    onDeleteProject = {},
                    onRetry = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Ship Compose App").assertIsDisplayed()
        composeTestRule.onNodeWithTag("studio_segment_2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("First Spark").assertIsDisplayed()
    }
}
