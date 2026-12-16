package com.example.data

import android.util.Log
import com.example.model.ChatMessage
import com.example.model.CodeEvaluationResult
import com.example.model.CodingChallenge
import com.example.model.GeneratedGoalRoadmap
import com.example.model.GeneratedMissionSpec
import com.example.model.MissionCategory
import com.example.model.SkyLanguage
import com.example.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SkyAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SkyAiRepository {

    private fun buildSystemPrompt(
        student: StudentProfile?,
        language: SkyLanguage
    ): Content = content {
        text(
            """
            You are SKY, an encouraging, concise, highly knowledgeable 3D AI learning companion inside SkillMap AI.
            Student context:
            - Name: ${student?.displayName ?: "Explorer"}
            - Level: ${student?.level ?: 1} (${student?.xp ?: 0} XP)
            - Focus Track: ${student?.focusTrack ?: "AI & Mobile Systems"}
            - Mastered Nodes: ${student?.completedNodeIds?.joinToString(", ").orEmpty().ifBlank { "Just starting" }}

            Guidelines:
            1. Respond strictly in ${language.displayName} (${language.bcp47}).
            2. Keep explanations crystal-clear, motivating, and practical for students (2-4 concise paragraphs or bullet steps).
            3. Use concrete code or architectural examples when relevant. Never fabricate progress or pretend to be human.
            """.trimIndent()
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun chatModel(
        modelName: String,
        level: ThinkingLevel,
        student: StudentProfile?,
        language: SkyLanguage
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = buildSystemPrompt(student, language),
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    fun streamMentorReply(
        history: List<ChatMessage>,
        userMessage: String,
        student: StudentProfile?,
        language: SkyLanguage
    ): Flow<String> = flow {
        val primary = chatModel(PRIMARY_MODEL, ThinkingLevel.LOW, student, language)
        val fallback = chatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, student, language)

        val contentHistory = history
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(12)
            .map { msg ->
                content(if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primary.startChat(history = contentHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
                if (acc.isEmpty()) {
                    throw IllegalStateException("SKY returned an empty response.")
                }
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Chat primary timed out; failing over to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallback.startChat(history = contentHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
                if (acc.isEmpty()) {
                    throw IllegalStateException("SKY returned an empty response.")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Mentor chat failed", e)
                throw e
            }
            Log.w(TAG, "Chat primary hit transient error; failing over to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallback.startChat(history = contentHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
                if (acc.isEmpty()) {
                    throw IllegalStateException("SKY returned an empty response.")
                }
            }
        }
    }

    // Structured JSON: Code Challenge Evaluator
    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "passed" to Schema.boolean(description = "True if the student's code satisfies the prompt requirements cleanly"),
            "score" to Schema.integer(description = "Score from 0 to 100"),
            "feedback" to Schema.string(description = "Concise, encouraging review explaining correctness and edge cases"),
            "hint" to Schema.string(description = "One actionable next hint if not 100%, or an advanced tip if passed"),
            "improvedSnippet" to Schema.string(description = "A clean reference solution or improvement snippet")
        )
    )

    private fun evaluationModel(modelName: String, level: ThinkingLevel) =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryEvalModel by lazy { evaluationModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackEvalModel by lazy { evaluationModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    suspend fun evaluateCodeChallenge(
        challenge: CodingChallenge,
        submittedCode: String,
        language: SkyLanguage
    ): CodeEvaluationResult {
        val prompt = """
            Evaluate this student solution for a coding challenge.
            Respond with feedback and hint text in ${language.displayName}.
            Challenge Title: ${challenge.title}
            Language: ${challenge.language}
            Prompt: ${challenge.prompt}
            Expected Concept: ${challenge.expectedConcept}

            Student Code:
            $submittedCode

            Pass threshold: score >= 75 and core logic satisfies the prompt without leaving TODO placeholders unsolved.
        """.trimIndent()

        val jsonText = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("Evaluation returned empty output.")

        val json = JSONObject(jsonText)
        return CodeEvaluationResult(
            passed = json.optBoolean("passed", false),
            score = json.optInt("score", 0).coerceIn(0, 100),
            feedback = json.optString("feedback", "Evaluation complete.").take(780),
            hint = json.optString("hint", ""),
            improvedSnippet = json.optString("improvedSnippet", "")
        )
    }

    // Structured JSON: Learning Goal Roadmap Generator
    private val roadmapSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Concise 2-3 sentence personalized roadmap summary under 500 chars"),
            "recommendedSteps" to Schema.integer(description = "Recommended number of milestone steps between 3 and 12"),
            "firstMilestone" to Schema.string(description = "Concrete first milestone to start today")
        )
    )

    private fun roadmapModel(modelName: String, level: ThinkingLevel) =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = roadmapSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryRoadmapModel by lazy { roadmapModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackRoadmapModel by lazy { roadmapModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    suspend fun generateLearningRoadmap(
        goalTitle: String,
        track: String,
        targetDays: Long,
        language: SkyLanguage
    ): GeneratedGoalRoadmap {
        val prompt = """
            Design a practical student learning roadmap in ${language.displayName}.
            Goal: $goalTitle
            Track: $track
            Target Days: $targetDays
            Keep summary under 450 characters.
        """.trimIndent()

        val jsonText = runWithFallback(primaryRoadmapModel, fallbackRoadmapModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("Roadmap generation returned empty output.")

        val json = JSONObject(jsonText)
        return GeneratedGoalRoadmap(
            summary = json.optString("summary", "Structured weekly milestones tailored to your track.").take(580),
            recommendedSteps = json.optInt("recommendedSteps", 5).coerceIn(3, 12),
            firstMilestone = json.optString("firstMilestone", "Complete the foundational concept module.")
        )
    }

    // Structured JSON: Personalized Daily Missions Generator
    private val missionsSchema = Schema.obj(
        properties = mapOf(
            "missions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short action-oriented mission title (max 60 chars)"),
                        "description" to Schema.string(description = "Clear 1-sentence student objective (max 160 chars)"),
                        "category" to Schema.enumeration(
                            values = listOf("CODING", "CONCEPT", "VOICE_PRACTICE", "PROJECT"),
                            description = "Mission category"
                        ),
                        "xpReward" to Schema.integer(description = "XP reward between 50 and 200"),
                        "target" to Schema.integer(description = "Step count target between 1 and 3")
                    )
                ),
                description = "Exactly 3 personalized daily missions"
            )
        )
    )

    private fun missionsModel(modelName: String, level: ThinkingLevel) =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = missionsSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryMissionsModel by lazy { missionsModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackMissionsModel by lazy { missionsModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    suspend fun generateDailyMissions(
        student: StudentProfile,
        language: SkyLanguage
    ): List<GeneratedMissionSpec> {
        val prompt = """
            Create 3 fresh, motivating daily missions for a student in ${language.displayName}.
            Focus Track: ${student.focusTrack}
            Current Level: ${student.level}
            Completed Nodes: ${student.completedNodeIds.joinToString(", ").ifBlank { "None yet" }}
            Ensure variety across CODING, CONCEPT, VOICE_PRACTICE, or PROJECT.
        """.trimIndent()

        val jsonText = runWithFallback(primaryMissionsModel, fallbackMissionsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("Mission generation returned empty output.")

        val json = JSONObject(jsonText)
        val arr = json.getJSONArray("missions")
        return (0 until arr.length()).map { idx ->
            val obj = arr.getJSONObject(idx)
            val category = MissionCategory.entries.firstOrNull {
                it.name == obj.optString("category")
            } ?: MissionCategory.CODING
            GeneratedMissionSpec(
                title = obj.optString("title", "Daily Skill Practice").take(75).ifBlank { "Daily Skill Practice" },
                description = obj.optString("description", "Practice a core skill with SKY.").take(190).ifBlank { "Practice a core skill with SKY." },
                category = category,
                xpReward = obj.optInt("xpReward", 100).coerceIn(50, 200).toLong(),
                target = obj.optInt("target", 1).coerceIn(1, 3).toLong()
            )
        }
    }

    // Streaming Project Showcase Review
    private fun reviewModel(modelName: String, level: ThinkingLevel, language: SkyLanguage) =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text("You are SKY, an encouraging tech mentor. Provide concise, actionable portfolio feedback in ${language.displayName} under 600 characters.")
            }
        )

    suspend fun reviewProjectShowcase(
        title: String,
        summary: String,
        techStack: List<String>,
        language: SkyLanguage
    ): String {
        val primary = reviewModel(PRIMARY_MODEL, ThinkingLevel.LOW, language)
        val fallback = reviewModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, language)
        val prompt = """
            Review this student project showcase:
            Title: $title
            Tech Stack: ${techStack.joinToString(", ")}
            Summary: $summary
            Give 1 praise point and 2 concrete next-step engineering improvements.
        """.trimIndent()

        val response = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (response.isBlank()) throw IllegalStateException("Project review returned empty output.")
        return response.trim().take(780)
    }
}
