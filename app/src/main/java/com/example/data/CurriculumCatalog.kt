package com.example.data

import com.example.model.AchievementBadge
import com.example.model.CodingChallenge
import com.example.model.SkillNode
import com.example.model.SkillWorld

object CurriculumCatalog {

    val worlds: List<SkillWorld> = listOf(
        SkillWorld(
            id = "world_kotlin",
            title = "Kotlin & Compose Orbit",
            tagline = "Master reactive UI state, coroutines, and clean Android architecture.",
            track = "Mobile Engineering",
            difficultyLabel = "Core Track",
            nodes = listOf(
                SkillNode(
                    id = "kt_state_flow",
                    worldId = "world_kotlin",
                    title = "StateFlow & Unidirectional Flow",
                    subtitle = "Model predictable UI states with sealed interfaces.",
                    xpReward = 100L,
                    estimatedMinutes = 12,
                    prerequisiteId = null,
                    keyConcepts = listOf("MutableStateFlow", "asStateFlow()", "Sealed UI State"),
                    challengeId = "chal_kt_state"
                ),
                SkillNode(
                    id = "kt_coroutines",
                    worldId = "world_kotlin",
                    title = "Structured Concurrency",
                    subtitle = "Compose async pipelines with cancellation safety.",
                    xpReward = 120L,
                    estimatedMinutes = 15,
                    prerequisiteId = "kt_state_flow",
                    keyConcepts = listOf("coroutineScope", "withTimeout", "CancellationException"),
                    challengeId = "chal_kt_coroutines"
                ),
                SkillNode(
                    id = "kt_compose_canvas",
                    worldId = "world_kotlin",
                    title = "Custom Canvas & Motion",
                    subtitle = "Draw responsive data charts and animated companions.",
                    xpReward = 140L,
                    estimatedMinutes = 18,
                    prerequisiteId = "kt_coroutines",
                    keyConcepts = listOf("DrawScope", "animateFloatAsState", "Spring Physics"),
                    challengeId = "chal_kt_canvas"
                ),
                SkillNode(
                    id = "kt_architecture",
                    worldId = "world_kotlin",
                    title = "Modular Clean MVVM",
                    subtitle = "Separate repositories, domain models, and ViewModels.",
                    xpReward = 160L,
                    estimatedMinutes = 20,
                    prerequisiteId = "kt_compose_canvas",
                    keyConcepts = listOf("Dependency Injection", "Result<T>", "Repository Pattern"),
                    challengeId = "chal_kt_mvvm"
                )
            )
        ),
        SkillWorld(
            id = "world_ai",
            title = "AI & Prompt Nebula",
            tagline = "Design structured outputs, streaming mentors, and evaluation loops.",
            track = "Applied AI",
            difficultyLabel = "Intermediate",
            nodes = listOf(
                SkillNode(
                    id = "ai_structured_json",
                    worldId = "world_ai",
                    title = "Schema-Constrained JSON",
                    subtitle = "Enforce deterministic schemas for reliable UI rendering.",
                    xpReward = 110L,
                    estimatedMinutes = 14,
                    prerequisiteId = null,
                    keyConcepts = listOf("responseSchema", "Schema.obj", "Type Validation"),
                    challengeId = "chal_ai_schema"
                ),
                SkillNode(
                    id = "ai_streaming_ux",
                    worldId = "world_ai",
                    title = "Low-Latency Streaming UX",
                    subtitle = "Reduce perceived wait with progressive token accumulation.",
                    xpReward = 130L,
                    estimatedMinutes = 15,
                    prerequisiteId = "ai_structured_json",
                    keyConcepts = listOf("generateContentStream", "Split Timeouts", "Failover"),
                    challengeId = "chal_ai_stream"
                ),
                SkillNode(
                    id = "ai_eval_rubrics",
                    worldId = "world_ai",
                    title = "Rubric-Based Evaluation",
                    subtitle = "Score student answers fairly with grounded criteria.",
                    xpReward = 150L,
                    estimatedMinutes = 20,
                    prerequisiteId = "ai_streaming_ux",
                    keyConcepts = listOf("System Instructions", "Scoring Bounds", "Hint Generation"),
                    challengeId = "chal_ai_eval"
                )
            )
        ),
        SkillWorld(
            id = "world_algo",
            title = "Algorithms & Graph Spire",
            tagline = "Sharpen problem-solving speed with real-world graph and array patterns.",
            track = "CS Fundamentals",
            difficultyLabel = "Challenge Track",
            nodes = listOf(
                SkillNode(
                    id = "algo_hashmap",
                    worldId = "world_algo",
                    title = "Hash Maps & Frequency",
                    subtitle = "Turn O(n^2) nested loops into clean O(n) lookups.",
                    xpReward = 100L,
                    estimatedMinutes = 12,
                    prerequisiteId = null,
                    keyConcepts = listOf("MutableMap", "Complement Search", "Time Complexity"),
                    challengeId = "chal_algo_twosum"
                ),
                SkillNode(
                    id = "algo_sliding_window",
                    worldId = "world_algo",
                    title = "Sliding Window Mastery",
                    subtitle = "Track contiguous subarrays and substrings dynamically.",
                    xpReward = 130L,
                    estimatedMinutes = 16,
                    prerequisiteId = "algo_hashmap",
                    keyConcepts = listOf("Two Pointers", "Window Invariant", "O(n) Sweep"),
                    challengeId = "chal_algo_window"
                ),
                SkillNode(
                    id = "algo_bfs",
                    worldId = "world_algo",
                    title = "Breadth-First Skill Graphs",
                    subtitle = "Find shortest prerequisite paths across learning trees.",
                    xpReward = 160L,
                    estimatedMinutes = 20,
                    prerequisiteId = "algo_sliding_window",
                    keyConcepts = listOf("ArrayDeque", "Visited Set", "Shortest Path"),
                    challengeId = "chal_algo_bfs"
                )
            )
        ),
        SkillWorld(
            id = "world_systems",
            title = "Cloud & Security Citadel",
            tagline = "Architect zero-trust data flows, security rules, and resilient sync.",
            track = "Cloud Systems",
            difficultyLabel = "Advanced",
            nodes = listOf(
                SkillNode(
                    id = "sys_zero_trust",
                    worldId = "world_systems",
                    title = "Zero-Trust Security Rules",
                    subtitle = "Enforce ownership, field types, and immutable timestamps.",
                    xpReward = 120L,
                    estimatedMinutes = 15,
                    prerequisiteId = null,
                    keyConcepts = listOf("request.auth.uid", "affectedKeys", "Schema Guards"),
                    challengeId = "chal_sys_rules"
                ),
                SkillNode(
                    id = "sys_realtime_sync",
                    worldId = "world_systems",
                    title = "Realtime Snapshot Streams",
                    subtitle = "Bridge snapshot listeners safely into lifecycle Flows.",
                    xpReward = 140L,
                    estimatedMinutes = 18,
                    prerequisiteId = "sys_zero_trust",
                    keyConcepts = listOf("snapshots()", "ServerTimestampBehavior", "Flow Unwrapping"),
                    challengeId = "chal_sys_flow"
                )
            )
        )
    )

    val challenges: List<CodingChallenge> = listOf(
        CodingChallenge(
            id = "chal_kt_state",
            worldId = "world_kotlin",
            nodeId = "kt_state_flow",
            title = "Build an Immutable Progress Reducer",
            language = "Kotlin",
            difficulty = "Starter",
            xpReward = 100L,
            prompt = "Write a pure Kotlin function `awardXp(currentXp: Int, bonus: Int): Pair<Int, Int>` that returns the updated total XP (ignoring negative bonuses) and the new level where every 250 XP equals 1 level starting at Level 1.",
            starterCode = "fun awardXp(currentXp: Int, bonus: Int): Pair<Int, Int> {\n    // TODO: Clamp negative bonus to 0 and compute (newXp, newLevel)\n    val safeBonus = 0\n    val newXp = currentXp + safeBonus\n    val newLevel = 1\n    return newXp to newLevel\n}",
            expectedConcept = "Pure state reduction with maxOf(0, bonus) and integer division (newXp / 250) + 1."
        ),
        CodingChallenge(
            id = "chal_kt_coroutines",
            worldId = "world_kotlin",
            nodeId = "kt_coroutines",
            title = "Cancellation-Safe Retry Wrapper",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 120L,
            prompt = "Implement `suspend fun <T> runSafe(block: suspend () -> T): Result<T>` that catches runtime exceptions into `Result.failure`, but always rethrows `CancellationException` so structured concurrency is preserved.",
            starterCode = "import kotlinx.coroutines.CancellationException\n\nsuspend fun <T> runSafe(block: suspend () -> T): Result<T> {\n    // TODO: Execute block(), rethrow CancellationException, wrap other exceptions\n    return Result.success(block())\n}",
            expectedConcept = "Explicitly catch CancellationException before Exception and rethrow it."
        ),
        CodingChallenge(
            id = "chal_kt_canvas",
            worldId = "world_kotlin",
            nodeId = "kt_compose_canvas",
            title = "Normalized Bar Chart Height",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 140L,
            prompt = "Write `fun barHeights(values: List<Int>, maxPx: Float): List<Float>` that scales each non-negative XP value proportionally to `maxPx` based on the largest value in the list, safely handling an all-zero or empty list without dividing by zero.",
            starterCode = "fun barHeights(values: List<Int>, maxPx: Float): List<Float> {\n    // TODO: Find max value safely (at least 1) and scale each entry to Float\n    return emptyList()\n}",
            expectedConcept = "Guard against empty lists and zero max values using coerceAtLeast(1) before normalizing."
        ),
        CodingChallenge(
            id = "chal_kt_mvvm",
            worldId = "world_kotlin",
            nodeId = "kt_architecture",
            title = "Map Stream Errors Without Crashing",
            language = "Kotlin",
            difficulty = "Advanced",
            xpReward = 160L,
            prompt = "Write a Kotlin extension `fun <T> Flow<T>.toUiState(): Flow<Result<T>>` that maps emissions to `Result.success`, catches exceptions, rethrows `CancellationException`, and emits `Result.failure(e)` for real failures.",
            starterCode = "import kotlinx.coroutines.CancellationException\nimport kotlinx.coroutines.flow.*\n\nfun <T> Flow<T>.toUiState(): Flow<Result<T>> =\n    map { Result.success(it) }\n        // TODO: Add .catch { ... } handling CancellationException cleanly",
            expectedConcept = "Transform to Result before .catch and rethrow CancellationException if not wrapping a domain error."
        ),
        CodingChallenge(
            id = "chal_ai_schema",
            worldId = "world_ai",
            nodeId = "ai_structured_json",
            title = "Validate Mission JSON Payload",
            language = "Kotlin",
            difficulty = "Starter",
            xpReward = 110L,
            prompt = "Write `fun parseMissionXp(rawScore: Int): Int` that clamps an AI-returned XP score safely between 10 and 500 so malformed or extreme numbers never violate database bounds.",
            starterCode = "fun parseMissionXp(rawScore: Int): Int {\n    // TODO: Clamp rawScore into [10, 500]\n    return rawScore\n}",
            expectedConcept = "Use coerceIn(10, 500) to guarantee database invariant parity."
        ),
        CodingChallenge(
            id = "chal_ai_stream",
            worldId = "world_ai",
            nodeId = "ai_streaming_ux",
            title = "Accumulate Non-Empty Stream Chunks",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 130L,
            prompt = "Given `chunks: List<String?>`, write `fun accumulateTokens(chunks: List<String?>): List<String>` that skips null or empty thought-only chunks and emits progressive accumulated snapshots.",
            starterCode = "fun accumulateTokens(chunks: List<String?>): List<String> {\n    val buffer = StringBuilder()\n    val snapshots = mutableListOf<String>()\n    // TODO: Append non-null, non-empty chunks and record snapshots\n    return snapshots\n}",
            expectedConcept = "Filter out null/empty chunks and build cumulative strings with StringBuilder."
        ),
        CodingChallenge(
            id = "chal_ai_eval",
            worldId = "world_ai",
            nodeId = "ai_eval_rubrics",
            title = "Compute Weighted Rubric Score",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 150L,
            prompt = "Write `fun weightedScore(correctness: Int, clarity: Int, edgeCases: Int): Int` where correctness is 50%, clarity is 20%, and edgeCases is 30%, clamping inputs to 0..100.",
            starterCode = "fun weightedScore(correctness: Int, clarity: Int, edgeCases: Int): Int {\n    // TODO: Clamp inputs to 0..100 and compute rounded weighted score\n    return 0\n}",
            expectedConcept = "Clamp each metric to 0..100 and apply 0.5, 0.2, 0.3 weights cleanly."
        ),
        CodingChallenge(
            id = "chal_algo_twosum",
            worldId = "world_algo",
            nodeId = "algo_hashmap",
            title = "Skill Pair Target (Two Sum)",
            language = "Kotlin",
            difficulty = "Starter",
            xpReward = 100L,
            prompt = "Given an array of module XP values `nums` and a `target` XP goal, return the indices `Pair<Int, Int>?` of two distinct modules whose XP sums to `target` in O(n) time.",
            starterCode = "fun findModulePair(nums: IntArray, target: Int): Pair<Int, Int>? {\n    val seen = mutableMapOf<Int, Int>()\n    // TODO: Single pass lookup using complement = target - value\n    return null\n}",
            expectedConcept = "Single-pass HashMap storing value -> index and checking target - num."
        ),
        CodingChallenge(
            id = "chal_algo_window",
            worldId = "world_algo",
            nodeId = "algo_sliding_window",
            title = "Best 3-Day Study Streak",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 130L,
            prompt = "Write `fun maxStreakWindow(dailyXp: IntArray, k: Int): Int` returning the maximum total XP across any `k` consecutive days using an O(n) sliding window.",
            starterCode = "fun maxStreakWindow(dailyXp: IntArray, k: Int): Int {\n    if (k <= 0 || dailyXp.size < k) return 0\n    // TODO: Compute initial window sum, then slide across dailyXp\n    return 0\n}",
            expectedConcept = "Maintain running sum by adding incoming element and subtracting outgoing element."
        ),
        CodingChallenge(
            id = "chal_algo_bfs",
            worldId = "world_algo",
            nodeId = "algo_bfs",
            title = "Shortest Prerequisite Path",
            language = "Kotlin",
            difficulty = "Advanced",
            xpReward = 160L,
            prompt = "Write `fun minStepsToSkill(graph: Map<String, List<String>>, start: String, goal: String): Int` using Breadth-First Search (`ArrayDeque`), returning `-1` if unreachable.",
            starterCode = "fun minStepsToSkill(\n    graph: Map<String, List<String>>,\n    start: String,\n    goal: String\n): Int {\n    if (start == goal) return 0\n    // TODO: BFS with ArrayDeque and visited MutableSet\n    return -1\n}",
            expectedConcept = "Track visited nodes on enqueue and count BFS layers until goal is found."
        ),
        CodingChallenge(
            id = "chal_sys_rules",
            worldId = "world_systems",
            nodeId = "sys_zero_trust",
            title = "Sanitize Optional Firestore Map",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 120L,
            prompt = "Write `fun buildSafePayload(title: String, note: String?): Map<String, Any>` that trims `title`, omits `note` if null or blank, and prevents explicit null entries from reaching Firestore rules.",
            starterCode = "fun buildSafePayload(title: String, note: String?): Map<String, Any> {\n    // TODO: Return non-null map entries only\n    return mapOf(\"title\" to title)\n}",
            expectedConcept = "Trim strings and conditionally add optional keys only when non-null/non-blank."
        ),
        CodingChallenge(
            id = "chal_sys_flow",
            worldId = "world_systems",
            nodeId = "sys_realtime_sync",
            title = "Coerce Numeric Snapshot Values",
            language = "Kotlin",
            difficulty = "Intermediate",
            xpReward = 140L,
            prompt = "Firestore returns integers as `Long` in raw maps. Write `fun readXpSafely(data: Map<String, Any?>): Int` that safely extracts `\"xp\"` via `Number` coercion without throwing `ClassCastException`.",
            starterCode = "fun readXpSafely(data: Map<String, Any?>): Int {\n    // TODO: Safely cast via Number?.toInt() with 0 fallback\n    return 0\n}",
            expectedConcept = "(data[\"xp\"] as? Number)?.toInt() ?: 0"
        )
    )

    val achievements: List<AchievementBadge> = listOf(
        AchievementBadge(
            id = "first_spark",
            title = "First Spark",
            description = "Started your personalized SkillMap AI journey.",
            xpBonus = 50L,
            category = "Onboarding"
        ),
        AchievementBadge(
            id = "code_alchemist",
            title = "Code Alchemist",
            description = "Passed your first AI-evaluated coding challenge.",
            xpBonus = 100L,
            category = "Challenges"
        ),
        AchievementBadge(
            id = "mission_finisher",
            title = "Mission Finisher",
            description = "Completed a daily personalized mission.",
            xpBonus = 75L,
            category = "Missions"
        ),
        AchievementBadge(
            id = "goal_architect",
            title = "Goal Architect",
            description = "Created a custom learning goal with SKY's roadmap.",
            xpBonus = 75L,
            category = "Goals"
        ),
        AchievementBadge(
            id = "polyglot_learner",
            title = "Polyglot Explorer",
            description = "Practiced with SKY in a new language.",
            xpBonus = 60L,
            category = "Voice & AI"
        ),
        AchievementBadge(
            id = "showcase_builder",
            title = "Showcase Creator",
            description = "Published a project to your student showcase.",
            xpBonus = 100L,
            category = "Portfolio"
        ),
        AchievementBadge(
            id = "world_voyager",
            title = "World Voyager",
            description = "Mastered 3 or more nodes across Skill Worlds.",
            xpBonus = 150L,
            category = "Exploration"
        ),
        AchievementBadge(
            id = "level_five",
            title = "Level 5 Pathfinder",
            description = "Reached Level 5 with consistent learning momentum.",
            xpBonus = 200L,
            category = "Milestone"
        )
    )

    fun findChallenge(challengeId: String): CodingChallenge? =
        challenges.firstOrNull { it.id == challengeId }

    fun findWorld(worldId: String): SkillWorld? =
        worlds.firstOrNull { it.id == worldId }
}
