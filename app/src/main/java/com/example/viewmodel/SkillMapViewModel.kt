package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumCatalog
import com.example.data.SkillMapRepository
import com.example.data.SkyAiRepository
import com.example.data.ThemeMode
import com.example.data.UiPreferences
import com.example.data.UserPreferencesRepository
import com.example.model.ChallengeAttempt
import com.example.model.ChatMessage
import com.example.model.CodeEvaluationResult
import com.example.model.CodingChallenge
import com.example.model.DailyMission
import com.example.model.LearningGoal
import com.example.model.ProjectShowcase
import com.example.model.SkyLanguage
import com.example.model.SkyMood
import com.example.model.StudentProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SkillMapViewModel"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Error(val message: String) : AiTaskState
}

sealed interface CodeEvalState {
    data object Idle : CodeEvalState
    data object Evaluating : CodeEvalState
    data class Evaluated(val result: CodeEvaluationResult) : CodeEvalState
    data class Error(val message: String) : CodeEvalState
}

data class CelebrationEvent(
    val title: String,
    val subtitle: String,
    val xpGained: Long
)

class SkillMapViewModel(
    private val repository: SkillMapRepository,
    private val aiRepository: SkyAiRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val currentUserId: String,
    private val displayNameHint: String?
) : ViewModel() {

    private fun <T> FlowErrorState(
        flow: kotlinx.coroutines.flow.Flow<T>,
        label: String
    ): StateFlow<UiState<T>> = flow
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing $label", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val profileState: StateFlow<UiState<StudentProfile?>> =
        FlowErrorState(repository.observeProfile(currentUserId), "student profile")

    val goalsState: StateFlow<UiState<List<LearningGoal>>> =
        FlowErrorState(repository.observeGoals(currentUserId), "learning goals")

    val missionsState: StateFlow<UiState<List<DailyMission>>> =
        FlowErrorState(repository.observeMissions(currentUserId), "daily missions")

    val projectsState: StateFlow<UiState<List<ProjectShowcase>>> =
        FlowErrorState(repository.observeProjects(currentUserId), "project showcases")

    val attemptsState: StateFlow<UiState<List<ChallengeAttempt>>> =
        FlowErrorState(repository.observeChallengeAttempts(currentUserId), "challenge attempts")

    val uiPreferences: StateFlow<UiPreferences> = prefsRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiPreferences()
    )

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "sky_welcome",
                isUser = false,
                text = "Hi! I'm SKY, your AI learning navigator. Pick any Skill World, ask me to explain a concept, or switch my voice language anytime."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val chatAiState: StateFlow<AiTaskState> = _chatAiState.asStateFlow()

    private val _missionAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val missionAiState: StateFlow<AiTaskState> = _missionAiState.asStateFlow()

    private val _goalAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val goalAiState: StateFlow<AiTaskState> = _goalAiState.asStateFlow()

    private val _projectAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val projectAiState: StateFlow<AiTaskState> = _projectAiState.asStateFlow()

    private val _codeEvalState = MutableStateFlow<CodeEvalState>(CodeEvalState.Idle)
    val codeEvalState: StateFlow<CodeEvalState> = _codeEvalState.asStateFlow()

    private val _celebration = MutableStateFlow<CelebrationEvent?>(null)
    val celebration: StateFlow<CelebrationEvent?> = _celebration.asStateFlow()

    private val _skySpeechBubble = MutableStateFlow<String?>(null)
    val skySpeechBubble: StateFlow<String?> = _skySpeechBubble.asStateFlow()

    private val _actionBannerError = MutableStateFlow<String?>(null)
    val actionBannerError: StateFlow<String?> = _actionBannerError.asStateFlow()

    init {
        bootstrapProfile()
    }

    fun bootstrapProfile() {
        viewModelScope.launch {
            val res = repository.ensureStudentProfile(displayNameHint)
            if (res.isFailure) {
                _actionBannerError.value =
                    res.exceptionOrNull()?.localizedMessage ?: "Unable to initialize student profile."
            }
        }
    }

    private fun currentProfileOrNull(): StudentProfile? =
        (profileState.value as? UiState.Success)?.data

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun dismissSkyBubble() {
        _skySpeechBubble.value = null
    }

    fun dismissActionError() {
        _actionBannerError.value = null
    }

    fun resetCodeEvaluation() {
        _codeEvalState.value = CodeEvalState.Idle
    }

    fun onSkyTapped() {
        val profile = currentProfileOrNull()
        val level = profile?.level ?: 1L
        val streak = profile?.streakDays ?: 1L
        val nextMood = when (profile?.resolvedMood()) {
            SkyMood.CURIOUS -> SkyMood.FOCUSED
            SkyMood.FOCUSED -> SkyMood.PROUD
            SkyMood.PROUD -> SkyMood.CELEBRATING
            else -> SkyMood.CURIOUS
        }
        val promptTip = when (nextMood) {
            SkyMood.CURIOUS -> "Curious mode! Tap any Skill World node to inspect its coding lab."
            SkyMood.FOCUSED -> "Focus lock engaged. Let's knock out one daily mission for +XP!"
            SkyMood.PROUD -> "Level $level with a $streak-day streak — steady daily reps beat cramming."
            SkyMood.CELEBRATING -> "Every challenge you complete maps new territory on your SkillMap!"
        }
        _skySpeechBubble.value = promptTip
        viewModelScope.launch {
            repository.updateSkyMood(nextMood)
        }
    }

    fun sendMentorMessage(
        text: String,
        onCompleteReply: ((String, SkyLanguage) -> Unit)? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty() || _chatAiState.value == AiTaskState.Loading) return

        val profile = currentProfileOrNull()
        val language = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
        val historySnapshot = _chatMessages.value

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean
        )
        val streamingId = "m_${System.currentTimeMillis() + 1}"
        _chatMessages.value = historySnapshot + userMsg + ChatMessage(
            id = streamingId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _chatAiState.value = AiTaskState.Loading

        viewModelScope.launch {
            try {
                var finalReply = ""
                aiRepository.streamMentorReply(
                    history = historySnapshot,
                    userMessage = clean,
                    student = profile,
                    language = language
                ).collect { accumulated ->
                    finalReply = accumulated
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == streamingId) msg.copy(text = accumulated, isStreaming = true) else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == streamingId) msg.copy(text = finalReply, isStreaming = false) else msg
                }
                _chatAiState.value = AiTaskState.Idle
                if (profile != null && language != SkyLanguage.ENGLISH &&
                    "polyglot_learner" !in profile.unlockedAchievements
                ) {
                    repository.awardProgress(
                        currentProfile = profile,
                        xpDelta = 60L,
                        newMood = SkyMood.PROUD,
                        unlockedAchievementIds = listOf("polyglot_learner")
                    )
                    _celebration.value = CelebrationEvent(
                        title = "Polyglot Explorer Unlocked!",
                        subtitle = "Practiced with SKY in ${language.displayName}.",
                        xpGained = 60L
                    )
                }
                onCompleteReply?.invoke(finalReply, language)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "SKY chat timed out", e)
                removeStreamingPlaceholder(streamingId)
                _chatAiState.value = AiTaskState.Error("SKY took too long to respond. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "SKY chat failed", e)
                removeStreamingPlaceholder(streamingId)
                _chatAiState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Unable to reach SKY right now."
                )
            }
        }
    }

    private fun removeStreamingPlaceholder(id: String) {
        _chatMessages.value = _chatMessages.value.filterNot { it.id == id && it.text.isBlank() }
            .map { if (it.id == id) it.copy(isStreaming = false) else it }
    }

    fun clearChatError() {
        if (_chatAiState.value is AiTaskState.Error) {
            _chatAiState.value = AiTaskState.Idle
        }
    }

    fun submitCodeChallenge(challenge: CodingChallenge, submittedCode: String) {
        val code = submittedCode.trim()
        if (code.isBlank()) {
            _codeEvalState.value = CodeEvalState.Error("Write or modify your code before submitting.")
            return
        }
        val profile = currentProfileOrNull()
        val language = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
        _codeEvalState.value = CodeEvalState.Evaluating

        viewModelScope.launch {
            try {
                val result = aiRepository.evaluateCodeChallenge(
                    challenge = challenge,
                    submittedCode = code,
                    language = language
                )
                repository.saveChallengeAttempt(
                    challengeId = challenge.id,
                    worldId = challenge.worldId,
                    submittedCode = code,
                    passed = result.passed,
                    score = result.score,
                    aiReview = result.feedback
                )
                if (result.passed && profile != null) {
                    val alreadyMastered = challenge.nodeId in profile.completedNodeIds
                    val earnedXp = if (alreadyMastered) 25L else challenge.xpReward
                    val newlyUnlocked = if ("code_alchemist" !in profile.unlockedAchievements) {
                        listOf("code_alchemist")
                    } else {
                        emptyList()
                    }
                    repository.awardProgress(
                        currentProfile = profile,
                        xpDelta = earnedXp,
                        newMood = SkyMood.CELEBRATING,
                        completedNodeId = challenge.nodeId,
                        unlockedAchievementIds = newlyUnlocked
                    )
                    _celebration.value = CelebrationEvent(
                        title = if (alreadyMastered) "Challenge Mastered Again!" else "Node Unlocked!",
                        subtitle = "${challenge.title} • Score ${result.score}/100",
                        xpGained = earnedXp
                    )
                }
                _codeEvalState.value = CodeEvalState.Evaluated(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Code evaluation timed out", e)
                _codeEvalState.value = CodeEvalState.Error("Evaluation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Code evaluation failed", e)
                _codeEvalState.value = CodeEvalState.Error(
                    e.localizedMessage ?: "Failed to evaluate code."
                )
            }
        }
    }

    fun advanceMission(mission: DailyMission) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            val res = repository.advanceMission(mission)
            res.onSuccess { completedNow ->
                if (completedNow) {
                    val badges = if ("mission_finisher" !in profile.unlockedAchievements) {
                        listOf("mission_finisher")
                    } else {
                        emptyList()
                    }
                    repository.awardProgress(
                        currentProfile = profile,
                        xpDelta = mission.xpReward,
                        newMood = SkyMood.CELEBRATING,
                        unlockedAchievementIds = badges
                    )
                    _celebration.value = CelebrationEvent(
                        title = "Daily Mission Complete!",
                        subtitle = mission.title,
                        xpGained = mission.xpReward
                    )
                }
            }.onFailure { err ->
                _actionBannerError.value = err.localizedMessage ?: "Could not update mission."
            }
        }
    }

    fun refreshDailyMissionsWithAi() {
        val profile = currentProfileOrNull() ?: return
        if (_missionAiState.value == AiTaskState.Loading) return
        _missionAiState.value = AiTaskState.Loading
        viewModelScope.launch {
            try {
                val generated = aiRepository.generateDailyMissions(
                    student = profile,
                    language = profile.resolvedLanguage()
                )
                val saveRes = repository.saveGeneratedMissions(generated)
                if (saveRes.isFailure) {
                    _missionAiState.value = AiTaskState.Error(
                        saveRes.exceptionOrNull()?.localizedMessage ?: "Could not save generated missions."
                    )
                } else {
                    _missionAiState.value = AiTaskState.Idle
                    _skySpeechBubble.value = "I generated ${generated.size} fresh missions tailored to ${profile.focusTrack}!"
                }
            } catch (e: TimeoutCancellationException) {
                _missionAiState.value = AiTaskState.Error("Mission generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mission generation failed", e)
                _missionAiState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Unable to generate personalized missions."
                )
            }
        }
    }

    fun createGoalWithAiRoadmap(
        title: String,
        track: String,
        targetDays: Long,
        generateRoadmap: Boolean
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 2) {
            _actionBannerError.value = "Goal title must be at least 2 characters."
            return
        }
        val profile = currentProfileOrNull()
        val language = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
        _goalAiState.value = AiTaskState.Loading

        viewModelScope.launch {
            try {
                var summary: String? = null
                var steps = 5L
                if (generateRoadmap) {
                    val roadmap = aiRepository.generateLearningRoadmap(
                        goalTitle = cleanTitle,
                        track = track,
                        targetDays = targetDays,
                        language = language
                    )
                    summary = "${roadmap.summary} First milestone: ${roadmap.firstMilestone}".take(590)
                    steps = roadmap.recommendedSteps.toLong()
                }
                val createRes = repository.createGoal(
                    title = cleanTitle,
                    track = track,
                    targetDays = targetDays,
                    totalSteps = steps,
                    aiRoadmapSummary = summary
                )
                if (createRes.isFailure) {
                    _goalAiState.value = AiTaskState.Error(
                        createRes.exceptionOrNull()?.localizedMessage ?: "Could not save goal."
                    )
                } else {
                    _goalAiState.value = AiTaskState.Idle
                    if (profile != null && "goal_architect" !in profile.unlockedAchievements) {
                        repository.awardProgress(
                            currentProfile = profile,
                            xpDelta = 75L,
                            newMood = SkyMood.PROUD,
                            unlockedAchievementIds = listOf("goal_architect")
                        )
                        _celebration.value = CelebrationEvent(
                            title = "Goal Architect Unlocked!",
                            subtitle = "Created goal: $cleanTitle",
                            xpGained = 75L
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                _goalAiState.value = AiTaskState.Error("Roadmap generation timed out. Try saving again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Goal roadmap failed", e)
                _goalAiState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Failed to create goal roadmap."
                )
            }
        }
    }

    fun advanceGoalStep(goal: LearningGoal) {
        val profile = currentProfileOrNull()
        viewModelScope.launch {
            val res = repository.advanceGoalStep(goal)
            res.onSuccess { completedNow ->
                if (profile != null) {
                    val xp = if (completedNow) 150L else 35L
                    repository.awardProgress(
                        currentProfile = profile,
                        xpDelta = xp,
                        newMood = if (completedNow) SkyMood.CELEBRATING else SkyMood.PROUD
                    )
                    if (completedNow) {
                        _celebration.value = CelebrationEvent(
                            title = "Goal Milestone Achieved!",
                            subtitle = goal.title,
                            xpGained = xp
                        )
                    }
                }
            }.onFailure { err ->
                _actionBannerError.value = err.localizedMessage ?: "Failed to advance goal."
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId).onFailure {
                _actionBannerError.value = it.localizedMessage ?: "Could not delete goal."
            }
        }
    }

    fun createProjectShowcase(
        title: String,
        summary: String,
        techStackRaw: String,
        worldId: String,
        requestAiReview: Boolean
    ) {
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        if (cleanTitle.length < 2 || cleanSummary.length < 2) {
            _actionBannerError.value = "Provide both a project title and summary."
            return
        }
        val stack = techStackRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(8)
        val profile = currentProfileOrNull()
        val language = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
        _projectAiState.value = AiTaskState.Loading

        viewModelScope.launch {
            try {
                val feedback = if (requestAiReview) {
                    aiRepository.reviewProjectShowcase(cleanTitle, cleanSummary, stack, language)
                } else {
                    null
                }
                val res = repository.createProjectShowcase(
                    title = cleanTitle,
                    summary = cleanSummary,
                    techStack = stack,
                    worldId = worldId,
                    aiFeedback = feedback,
                    featured = true
                )
                if (res.isFailure) {
                    _projectAiState.value = AiTaskState.Error(
                        res.exceptionOrNull()?.localizedMessage ?: "Could not save showcase."
                    )
                } else {
                    _projectAiState.value = AiTaskState.Idle
                    if (profile != null) {
                        val badge = if ("showcase_builder" !in profile.unlockedAchievements) {
                            listOf("showcase_builder")
                        } else {
                            emptyList()
                        }
                        repository.awardProgress(
                            currentProfile = profile,
                            xpDelta = 100L,
                            newMood = SkyMood.CELEBRATING,
                            unlockedAchievementIds = badge
                        )
                        _celebration.value = CelebrationEvent(
                            title = "Project Added to Showcase!",
                            subtitle = cleanTitle,
                            xpGained = 100L
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                _projectAiState.value = AiTaskState.Error("SKY review timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Project showcase creation failed", e)
                _projectAiState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Failed to publish showcase."
                )
            }
        }
    }

    fun requestAiReviewForExistingProject(project: ProjectShowcase) {
        val profile = currentProfileOrNull()
        val language = profile?.resolvedLanguage() ?: SkyLanguage.ENGLISH
        _projectAiState.value = AiTaskState.Loading
        viewModelScope.launch {
            try {
                val review = aiRepository.reviewProjectShowcase(
                    project.title,
                    project.summary,
                    project.techStack,
                    language
                )
                repository.updateProjectFeedback(project.id, review)
                _projectAiState.value = AiTaskState.Idle
            } catch (e: TimeoutCancellationException) {
                _projectAiState.value = AiTaskState.Error("AI review timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _projectAiState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Failed to review project."
                )
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId).onFailure {
                _actionBannerError.value = it.localizedMessage ?: "Failed to delete project."
            }
        }
    }

    fun updateStudentPreferences(
        displayName: String,
        focusTrack: String,
        weeklyXpGoal: Long,
        language: SkyLanguage
    ) {
        viewModelScope.launch {
            repository.updateProfileSettings(displayName, focusTrack, weeklyXpGoal, language)
                .onSuccess {
                    _skySpeechBubble.value = "Updated your track to $focusTrack (${language.displayName})!"
                }
                .onFailure {
                    _actionBannerError.value = it.localizedMessage ?: "Failed to save settings."
                }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun setVoiceAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setVoiceAutoSpeak(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setHapticsEnabled(enabled) }
    }

    fun clearAiTaskErrors() {
        if (_missionAiState.value is AiTaskState.Error) _missionAiState.value = AiTaskState.Idle
        if (_goalAiState.value is AiTaskState.Error) _goalAiState.value = AiTaskState.Idle
        if (_projectAiState.value is AiTaskState.Error) _projectAiState.value = AiTaskState.Idle
    }
}
