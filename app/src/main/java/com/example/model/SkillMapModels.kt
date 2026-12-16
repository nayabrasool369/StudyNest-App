package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SkyMood(val label: String) {
    CURIOUS("Curious & Ready"),
    PROUD("Proud of You"),
    FOCUSED("Deep Focus"),
    CELEBRATING("Celebrating!")
}

enum class SkyLanguage(
    val code: String,
    val displayName: String,
    val bcp47: String
) {
    ENGLISH("en", "English", "en-US"),
    SPANISH("es", "Español", "es-ES"),
    FRENCH("fr", "Français", "fr-FR"),
    HINDI("hi", "हिन्दी", "hi-IN"),
    JAPANESE("ja", "日本語", "ja-JP"),
    GERMAN("de", "Deutsch", "de-DE");

    companion object {
        fun fromCode(code: String): SkyLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class MissionCategory(val label: String) {
    CODING("Coding"),
    CONCEPT("Concept"),
    VOICE_PRACTICE("Voice Lab"),
    PROJECT("Build")
}

enum class GoalStatus {
    ACTIVE,
    COMPLETED
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    val userId: String = "",
    val displayName: String = "Explorer",
    val xp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 1L,
    val weeklyXpGoal: Long = 500L,
    val weeklyXpEarned: Long = 0L,
    val focusTrack: String = "AI & Mobile Systems",
    val skyMood: String = SkyMood.CURIOUS.name,
    val preferredLanguage: String = SkyLanguage.ENGLISH.code,
    val unlockedAchievements: List<String> = emptyList(),
    val dailyActivityXp: List<Long> = listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L),
    val completedNodeIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedMood(): SkyMood =
        SkyMood.entries.firstOrNull { it.name == skyMood } ?: SkyMood.CURIOUS

    fun resolvedLanguage(): SkyLanguage = SkyLanguage.fromCode(preferredLanguage)

    fun xpIntoCurrentLevel(): Long = xp % XP_PER_LEVEL

    fun xpProgressFraction(): Float =
        (xpIntoCurrentLevel().toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)

    companion object {
        const val XP_PER_LEVEL = 250L

        fun calculateLevel(totalXp: Long): Long = (totalXp / XP_PER_LEVEL) + 1L
    }
}

@Keep
@IgnoreExtraProperties
data class LearningGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val track: String = "",
    val targetDays: Long = 14L,
    val completedSteps: Long = 0L,
    val totalSteps: Long = 5L,
    val aiRoadmapSummary: String = "",
    val status: String = GoalStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): GoalStatus =
        GoalStatus.entries.firstOrNull { it.name == status } ?: GoalStatus.ACTIVE

    fun progressFraction(): Float =
        if (totalSteps <= 0L) 0f else (completedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class DailyMission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = MissionCategory.CODING.name,
    val xpReward: Long = 80L,
    val progress: Long = 0L,
    val target: Long = 1L,
    val missionCompleted: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): MissionCategory =
        MissionCategory.entries.firstOrNull { it.name == category } ?: MissionCategory.CODING

    fun progressFraction(): Float =
        if (target <= 0L) 0f else (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class ProjectShowcase(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val summary: String = "",
    val techStack: List<String> = emptyList(),
    val worldId: String = "",
    val aiFeedback: String = "",
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val challengeId: String = "",
    val worldId: String = "",
    val submittedCode: String = "",
    val passed: Boolean = false,
    val score: Long = 0L,
    val aiReview: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Curriculum & Interactive Skill World Domain Definitions

data class SkillNode(
    val id: String,
    val worldId: String,
    val title: String,
    val subtitle: String,
    val xpReward: Long,
    val estimatedMinutes: Int,
    val prerequisiteId: String? = null,
    val keyConcepts: List<String>,
    val challengeId: String
)

data class SkillWorld(
    val id: String,
    val title: String,
    val tagline: String,
    val track: String,
    val difficultyLabel: String,
    val nodes: List<SkillNode>
)

data class CodingChallenge(
    val id: String,
    val worldId: String,
    val nodeId: String,
    val title: String,
    val language: String,
    val difficulty: String,
    val xpReward: Long,
    val prompt: String,
    val starterCode: String,
    val expectedConcept: String
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val xpBonus: Long,
    val category: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class CodeEvaluationResult(
    val passed: Boolean,
    val score: Int,
    val feedback: String,
    val hint: String,
    val improvedSnippet: String
)

data class GeneratedGoalRoadmap(
    val summary: String,
    val recommendedSteps: Int,
    val firstMilestone: String
)

data class GeneratedMissionSpec(
    val title: String,
    val description: String,
    val category: MissionCategory,
    val xpReward: Long,
    val target: Long
)
