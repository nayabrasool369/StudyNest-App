package com.example

import com.example.data.CurriculumCatalog
import com.example.model.DailyMission
import com.example.model.GoalStatus
import com.example.model.LearningGoal
import com.example.model.SkyLanguage
import com.example.model.SkyMood
import com.example.model.StudentProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `student level calculation scales every 250 XP`() {
        assertEquals(1L, StudentProfile.calculateLevel(0L))
        assertEquals(1L, StudentProfile.calculateLevel(249L))
        assertEquals(2L, StudentProfile.calculateLevel(250L))
        assertEquals(5L, StudentProfile.calculateLevel(1000L))
    }

    @Test
    fun `student profile progress fraction and mood resolution are safe`() {
        val profile = StudentProfile(
            userId = "u1",
            xp = 375L,
            level = 2L,
            skyMood = "CELEBRATING",
            preferredLanguage = "ja"
        )
        assertEquals(125L, profile.xpIntoCurrentLevel())
        assertEquals(0.5f, profile.xpProgressFraction(), 0.001f)
        assertEquals(SkyMood.CELEBRATING, profile.resolvedMood())
        assertEquals(SkyLanguage.JAPANESE, profile.resolvedLanguage())
    }

    @Test
    fun `unknown mood or language falls back gracefully`() {
        val profile = StudentProfile(skyMood = "UNKNOWN", preferredLanguage = "xx")
        assertEquals(SkyMood.CURIOUS, profile.resolvedMood())
        assertEquals(SkyLanguage.ENGLISH, profile.resolvedLanguage())
    }

    @Test
    fun `curriculum catalog nodes all resolve to valid challenges`() {
        assertTrue(CurriculumCatalog.worlds.isNotEmpty())
        CurriculumCatalog.worlds.forEach { world ->
            assertTrue(world.nodes.isNotEmpty())
            world.nodes.forEach { node ->
                val challenge = CurriculumCatalog.findChallenge(node.challengeId)
                assertNotNull("Missing challenge ${node.challengeId}", challenge)
                assertEquals(world.id, challenge?.worldId)
            }
        }
    }

    @Test
    fun `learning goal and daily mission progress clamp safely`() {
        val goal = LearningGoal(completedSteps = 3, totalSteps = 6, status = GoalStatus.ACTIVE.name)
        assertEquals(0.5f, goal.progressFraction(), 0.001f)

        val mission = DailyMission(progress = 4, target = 2)
        assertEquals(1.0f, mission.progressFraction(), 0.001f)
    }
}
