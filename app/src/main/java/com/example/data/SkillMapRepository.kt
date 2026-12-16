package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.ChallengeAttempt
import com.example.model.DailyMission
import com.example.model.GeneratedMissionSpec
import com.example.model.GoalStatus
import com.example.model.LearningGoal
import com.example.model.MissionCategory
import com.example.model.ProjectShowcase
import com.example.model.SkyLanguage
import com.example.model.SkyMood
import com.example.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SkillMapRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> safeCollectionFlow(
        uid: String,
        path: String,
        query: Query,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> = flow {
        emitAll(
            query.snapshots()
                .map { snap -> snap.documents.mapNotNull(mapper) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        StudentProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeGoals(userId: String): Flow<List<LearningGoal>> =
        safeCollectionFlow(
            uid = userId,
            path = "users/$userId/goals",
            query = db.collection("users").document(userId).collection("goals")
        ) { doc ->
            doc.toObject(LearningGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeMissions(userId: String): Flow<List<DailyMission>> =
        safeCollectionFlow(
            uid = userId,
            path = "users/$userId/missions",
            query = db.collection("users").document(userId).collection("missions")
        ) { doc ->
            doc.toObject(DailyMission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeProjects(userId: String): Flow<List<ProjectShowcase>> =
        safeCollectionFlow(
            uid = userId,
            path = "users/$userId/projects",
            query = db.collection("users").document(userId).collection("projects")
        ) { doc ->
            doc.toObject(ProjectShowcase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeChallengeAttempts(userId: String): Flow<List<ChallengeAttempt>> =
        safeCollectionFlow(
            uid = userId,
            path = "users/$userId/challenges",
            query = db.collection("users").document(userId).collection("challenges")
        ) { doc ->
            doc.toObject(ChallengeAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    suspend fun ensureStudentProfile(displayNameHint: String?): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val validUid = requireUserId()
            val userRef = db.collection("users").document(validUid)
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val safeName = displayNameHint
                    ?.trim()
                    ?.take(60)
                    ?.ifBlank { "Explorer" }
                    ?: "Explorer"
                val initialProfile = mapOf(
                    "userId" to validUid,
                    "displayName" to safeName,
                    "xp" to 50L,
                    "level" to 1L,
                    "streakDays" to 1L,
                    "weeklyXpGoal" to 500L,
                    "weeklyXpEarned" to 50L,
                    "focusTrack" to "AI & Mobile Systems",
                    "skyMood" to SkyMood.CURIOUS.name,
                    "preferredLanguage" to SkyLanguage.ENGLISH.code,
                    "unlockedAchievements" to listOf("first_spark"),
                    "dailyActivityXp" to listOf(0L, 0L, 0L, 0L, 0L, 0L, 50L),
                    "completedNodeIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(initialProfile).await()

                // Seed starter daily missions for a welcoming Day 1 experience
                val starterMissions = listOf(
                    GeneratedMissionSpec(
                        title = "Complete Your First Kotlin Challenge",
                        description = "Open Kotlin & Compose Orbit and solve StateFlow Reducer.",
                        category = MissionCategory.CODING,
                        xpReward = 100L,
                        target = 1L
                    ),
                    GeneratedMissionSpec(
                        title = "Ask SKY About Your Learning Track",
                        description = "Start a conversation with SKY in your preferred language.",
                        category = MissionCategory.VOICE_PRACTICE,
                        xpReward = 75L,
                        target = 1L
                    ),
                    GeneratedMissionSpec(
                        title = "Set a Personal Learning Goal",
                        description = "Define a target milestone in the Goals tab.",
                        category = MissionCategory.CONCEPT,
                        xpReward = 80L,
                        target = 1L
                    )
                )
                saveGeneratedMissionsInternal(validUid, starterMissions)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun awardProgress(
        currentProfile: StudentProfile,
        xpDelta: Long,
        newMood: SkyMood,
        completedNodeId: String? = null,
        unlockedAchievementIds: List<String> = emptyList()
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            check(uid == currentProfile.userId) { "User ID mismatch." }
            path = "users/$uid"
            val safeDelta = xpDelta.coerceAtLeast(0L)
            val updatedXp = (currentProfile.xp + safeDelta).coerceAtMost(10_000_000L)
            val updatedWeekly = (currentProfile.weeklyXpEarned + safeDelta).coerceAtMost(100_000L)
            val updatedLevel = StudentProfile.calculateLevel(updatedXp).coerceIn(1L, 500L)

            val updatedAchievements = (currentProfile.unlockedAchievements + unlockedAchievementIds)
                .distinct()
                .toMutableList()
            if (updatedLevel >= 5L && "level_five" !in updatedAchievements) {
                updatedAchievements.add("level_five")
            }

            val updatedNodes = if (!completedNodeId.isNullOrBlank()) {
                (currentProfile.completedNodeIds + completedNodeId).distinct().take(60)
            } else {
                currentProfile.completedNodeIds.take(60)
            }
            if (updatedNodes.size >= 3 && "world_voyager" !in updatedAchievements) {
                updatedAchievements.add("world_voyager")
            }

            val baseActivity = if (currentProfile.dailyActivityXp.size == 7) {
                currentProfile.dailyActivityXp.toMutableList()
            } else {
                mutableListOf(0L, 0L, 0L, 0L, 0L, 0L, 0L)
            }
            baseActivity[6] = baseActivity[6] + safeDelta

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to updatedXp,
                    "level" to updatedLevel,
                    "weeklyXpEarned" to updatedWeekly,
                    "skyMood" to newMood.name,
                    "unlockedAchievements" to updatedAchievements.take(30),
                    "dailyActivityXp" to baseActivity,
                    "completedNodeIds" to updatedNodes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileSettings(
        displayName: String,
        focusTrack: String,
        weeklyXpGoal: Long,
        preferredLanguage: SkyLanguage
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = displayName.trim().take(60).ifBlank { "Explorer" }
            val cleanTrack = focusTrack.trim().take(50).ifBlank { "AI & Mobile Systems" }
            val clampedGoal = weeklyXpGoal.coerceIn(50L, 10_000L)

            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "focusTrack" to cleanTrack,
                    "weeklyXpGoal" to clampedGoal,
                    "preferredLanguage" to preferredLanguage.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSkyMood(mood: SkyMood): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "skyMood" to mood.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createGoal(
        title: String,
        track: String,
        targetDays: Long,
        totalSteps: Long,
        aiRoadmapSummary: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 2) { "Goal title must be at least 2 characters." }
            val cleanTrack = track.trim().take(40).ifBlank { "General" }.let {
                if (it.length < 2) "General" else it
            }
            val docRef = db.collection("users").document(uid).collection("goals").document()
            path = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "track" to cleanTrack,
                "targetDays" to targetDays.coerceIn(1L, 365L),
                "completedSteps" to 0L,
                "totalSteps" to totalSteps.coerceIn(1L, 50L),
                "status" to GoalStatus.ACTIVE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val trimmedSummary = aiRoadmapSummary?.trim()?.take(600)
            if (!trimmedSummary.isNullOrBlank()) {
                payload["aiRoadmapSummary"] = trimmedSummary
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceGoalStep(goal: LearningGoal): Result<Boolean> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/${goal.id}"
        return try {
            val uid = requireUserId()
            require(goal.id.isNotBlank()) { "Goal ID required." }
            if (goal.resolvedStatus() == GoalStatus.COMPLETED) {
                return Result.success(false)
            }
            val nextSteps = (goal.completedSteps + 1L).coerceAtMost(goal.totalSteps)
            val completedNow = nextSteps >= goal.totalSteps
            val nextStatus = if (completedNow) GoalStatus.COMPLETED.name else GoalStatus.ACTIVE.name
            val docRef = db.collection("users").document(uid).collection("goals").document(goal.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completedSteps" to nextSteps,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(completedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            require(goalId.isNotBlank()) { "Goal ID required." }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun saveGeneratedMissionsInternal(
        uid: String,
        specs: List<GeneratedMissionSpec>
    ) {
        val dateKey = todayKey()
        val batch = db.batch()
        val missionsCol = db.collection("users").document(uid).collection("missions")
        specs.take(5).forEach { spec ->
            val docRef = missionsCol.document()
            val cleanTitle = spec.title.trim().take(80).let { if (it.length < 2) "Daily Mission" else it }
            val cleanDesc = spec.description.trim().take(200).let { if (it.length < 2) "Practice today." else it }
            batch.set(
                docRef,
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "category" to spec.category.name,
                    "xpReward" to spec.xpReward.coerceIn(10L, 500L),
                    "progress" to 0L,
                    "target" to spec.target.coerceIn(1L, 20L),
                    "missionCompleted" to false,
                    "dateKey" to dateKey,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun saveGeneratedMissions(specs: List<GeneratedMissionSpec>): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/missions"
        return try {
            val uid = requireUserId()
            saveGeneratedMissionsInternal(uid, specs)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceMission(mission: DailyMission): Result<Boolean> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/missions/${mission.id}"
        return try {
            val uid = requireUserId()
            require(mission.id.isNotBlank()) { "Mission ID required." }
            if (mission.missionCompleted) return Result.success(false)
            val nextProgress = (mission.progress + 1L).coerceAtMost(mission.target)
            val isNowDone = nextProgress >= mission.target
            val docRef = db.collection("users").document(uid).collection("missions").document(mission.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "progress" to nextProgress,
                    "missionCompleted" to isNowDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(isNowDone)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createProjectShowcase(
        title: String,
        summary: String,
        techStack: List<String>,
        worldId: String,
        aiFeedback: String?,
        featured: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            val cleanSummary = summary.trim().take(400)
            require(cleanTitle.length >= 2) { "Project title must be at least 2 characters." }
            require(cleanSummary.length >= 2) { "Project summary must be at least 2 characters." }
            val cleanStack = techStack.map { it.trim() }.filter { it.isNotEmpty() }.take(8)
            val docRef = db.collection("users").document(uid).collection("projects").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "summary" to cleanSummary,
                "techStack" to cleanStack,
                "worldId" to worldId.take(40).ifBlank { "world_kotlin" },
                "featured" to featured,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanFeedback = aiFeedback?.trim()?.take(800)
            if (!cleanFeedback.isNullOrBlank()) {
                payload["aiFeedback"] = cleanFeedback
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProjectFeedback(projectId: String, feedback: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID required." }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "aiFeedback" to feedback.trim().take(800),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID required." }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveChallengeAttempt(
        challengeId: String,
        worldId: String,
        submittedCode: String,
        passed: Boolean,
        score: Int,
        aiReview: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/challenges"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("challenges").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "challengeId" to challengeId.take(60),
                "worldId" to worldId.take(40).ifBlank { "world_kotlin" },
                "submittedCode" to submittedCode.trim().take(2000).ifBlank { "// empty" },
                "passed" to passed,
                "score" to score.coerceIn(0, 100).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanReview = aiReview.trim().take(800)
            if (cleanReview.isNotBlank()) {
                payload["aiReview"] = cleanReview
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
