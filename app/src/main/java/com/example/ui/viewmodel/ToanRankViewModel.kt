package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MathRepository
import com.example.data.model.GameMode
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRecord
import com.example.data.model.MatchResultSummary
import com.example.data.model.MathQuestion
import com.example.data.model.MathTopic
import com.example.data.model.PlayerProfile
import com.example.data.model.RankTier
import com.example.data.questions.MathQuestionBank
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class MatchUiState(
    val active: Boolean = false,
    val mode: GameMode = GameMode.RANKED,
    val topic: MathTopic = MathTopic.ALL,
    val gradeFilter: Int = 0,
    val questions: List<MathQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val eliminatedOptions: Set<Int> = emptySet(),
    val answered: Boolean = false,
    val timedOut: Boolean = false,
    val remainingSeconds: Int = 45,
    val maxSecondsForQuestion: Int = 45,
    val livesRemaining: Int = 3,
    val maxLives: Int = 3,
    val correctCount: Int = 0,
    val currentCombo: Int = 0,
    val bestCombo: Int = 0,
    val usedFiftyFifty: Boolean = false,
    val usedExtraTime: Boolean = false,
    val usedSkip: Boolean = false,
    val elapsedSeconds: Int = 0,
    val earnedBonusLp: Int = 0,
    val lastAnswerBonus: Int = 0,
    val finishing: Boolean = false,
) {
    val currentQuestion: MathQuestion? get() = questions.getOrNull(currentIndex)
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
}

class ToanRankViewModel(
    private val repository: MathRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?,
) : ViewModel() {

    private val _profileEnsured = MutableStateFlow(false)
    private val _profileInitError = MutableStateFlow<String?>(null)
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _leaderboardGradeFilter = MutableStateFlow(0)
    val leaderboardGradeFilter: StateFlow<Int> = _leaderboardGradeFilter.asStateFlow()

    private val _matchState = MutableStateFlow(MatchUiState())
    val matchState: StateFlow<MatchUiState> = _matchState.asStateFlow()

    private val _resultSummary = MutableStateFlow<MatchResultSummary?>(null)
    val resultSummary: StateFlow<MatchResultSummary?> = _resultSummary.asStateFlow()

    private var timerJob: Job? = null
    private var questionStartedAtMs: Long = 0L
    private val seenQuestionIds = mutableSetOf<String>()

    private val rawProfileFlow = repository.observeProfile(currentUserId)
        .map<PlayerProfile?, UiState<PlayerProfile>> { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Không thể tải hồ sơ người chơi."))
        }

    val profileState: StateFlow<UiState<PlayerProfile>> =
        combine(rawProfileFlow, _profileInitError) { remoteState, initError ->
            when {
                remoteState is UiState.Success -> remoteState
                remoteState is UiState.Error -> remoteState
                initError != null -> UiState.Error(initError)
                else -> UiState.Loading
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId)
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing leaderboard", rootError)
                emit(UiState.Error(rootError.message ?: "Không thể tải bảng xếp hạng."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val historyState: StateFlow<UiState<List<MatchRecord>>> =
        repository.observeMatchHistory(currentUserId)
            .map<List<MatchRecord>, UiState<List<MatchRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing history", rootError)
                emit(UiState.Error(rootError.message ?: "Không thể tải lịch sử đấu."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    init {
        ensureProfileInitialized(force = false)
    }

    fun ensureProfileInitialized(force: Boolean = true) {
        if (!force && _profileEnsured.value) return
        _profileInitError.value = null
        viewModelScope.launch {
            val result = repository.ensureProfileExists(currentUserId, initialDisplayName)
            result.onSuccess {
                _profileEnsured.value = true
                _profileInitError.value = null
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Lỗi khởi tạo hồ sơ. Vui lòng thử lại."
                _profileInitError.value = msg
                _toastMessage.value = msg
            }
        }
    }

    fun setLeaderboardGradeFilter(grade: Int) {
        _leaderboardGradeFilter.value = grade
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun saveProfilePreferences(
        displayName: String,
        gradeLevel: Int,
        avatarKey: String,
        showOnBoard: Boolean,
    ) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) {
            _toastMessage.value = "Tên hiển thị không được để trống."
            return
        }
        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = repository.updateProfilePreferences(
                userId = currentUserId,
                displayName = trimmed.take(50),
                gradeLevel = gradeLevel,
                avatarKey = avatarKey,
                showOnBoard = showOnBoard,
                currentProfile = current,
            )
            _isSavingProfile.value = false
            _toastMessage.value = if (result.isSuccess) {
                "Đã lưu hồ sơ thành công!"
            } else {
                "Lưu thất bại: ${result.exceptionOrNull()?.localizedMessage ?: "Vui lòng thử lại."}"
            }
        }
    }

    fun deleteMatchRecord(matchId: String) {
        viewModelScope.launch {
            val result = repository.deleteMatchRecord(currentUserId, matchId)
            if (result.isFailure) {
                _toastMessage.value = "Không thể xóa lịch sử trận đấu."
            }
        }
    }

    fun startMatch(
        mode: GameMode,
        topic: MathTopic = MathTopic.ALL,
        gradeFilter: Int = 0,
    ) {
        stopTimer()
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val playerLp = currentProfile?.lp?.toInt() ?: 0
        val effectiveTopic = if (mode == GameMode.TOPIC) topic else MathTopic.ALL
        val questions = MathQuestionBank.buildMatchQuestions(
            mode = mode,
            topic = effectiveTopic,
            gradeFilter = gradeFilter,
            playerLp = playerLp,
        )
        seenQuestionIds.clear()
        seenQuestionIds.addAll(questions.map { it.id })

        _resultSummary.value = null
        _matchState.value = MatchUiState(
            active = true,
            mode = mode,
            topic = effectiveTopic,
            gradeFilter = gradeFilter,
            questions = questions,
            currentIndex = 0,
            remainingSeconds = mode.secondsPerQuestion,
            maxSecondsForQuestion = mode.secondsPerQuestion,
            livesRemaining = mode.maxLives,
            maxLives = mode.maxLives,
        )
        startQuestionTimer()
    }

    fun submitAnswer(optionIndex: Int) {
        val state = _matchState.value
        val question = state.currentQuestion ?: return
        if (!state.active || state.answered || state.finishing) return
        if (optionIndex in state.eliminatedOptions) return

        stopTimer()
        val spentNow = ((System.currentTimeMillis() - questionStartedAtMs) / 1000L)
            .toInt()
            .coerceIn(0, state.maxSecondsForQuestion)

        val isCorrect = optionIndex == question.correctIndex
        val newCombo = if (isCorrect) state.currentCombo + 1 else 0
        val newBestCombo = maxOf(state.bestCombo, newCombo)
        val speedBonus = if (isCorrect && state.remainingSeconds >= (state.maxSecondsForQuestion * 0.55f).toInt()) {
            2
        } else {
            0
        }
        val comboBonus = if (isCorrect && newCombo >= 3) 2 else 0
        val totalBonusThisAnswer = speedBonus + comboBonus
        val newLives = if (!isCorrect && state.mode != GameMode.TOPIC) {
            (state.livesRemaining - 1).coerceAtLeast(0)
        } else {
            state.livesRemaining
        }

        _matchState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                answered = true,
                timedOut = false,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                currentCombo = newCombo,
                bestCombo = newBestCombo,
                livesRemaining = newLives,
                elapsedSeconds = it.elapsedSeconds + spentNow,
                earnedBonusLp = it.earnedBonusLp + totalBonusThisAnswer,
                lastAnswerBonus = totalBonusThisAnswer,
            )
        }
    }

    fun useFiftyFifty() {
        val state = _matchState.value
        val question = state.currentQuestion ?: return
        if (!state.active || state.answered || state.usedFiftyFifty) return

        val wrongIndices = question.options.indices
            .filter { it != question.correctIndex }
            .shuffled()
            .take(2)
            .toSet()

        _matchState.update {
            it.copy(
                usedFiftyFifty = true,
                eliminatedOptions = wrongIndices,
            )
        }
    }

    fun useExtraTime() {
        val state = _matchState.value
        if (!state.active || state.answered || state.usedExtraTime) return
        val added = 15
        _matchState.update {
            it.copy(
                usedExtraTime = true,
                remainingSeconds = it.remainingSeconds + added,
                maxSecondsForQuestion = maxOf(it.maxSecondsForQuestion, it.remainingSeconds + added),
            )
        }
    }

    fun useSkip() {
        val state = _matchState.value
        if (!state.active || state.answered || state.usedSkip) return

        stopTimer()
        val replacement = MathQuestionBank.pickReplacementQuestion(
            topic = state.topic,
            gradeFilter = state.gradeFilter,
            excludedIds = seenQuestionIds,
        )
        seenQuestionIds.add(replacement.id)
        val updatedQuestions = state.questions.toMutableList().apply {
            this[state.currentIndex] = replacement
        }
        _matchState.update {
            it.copy(
                usedSkip = true,
                questions = updatedQuestions,
                eliminatedOptions = emptySet(),
                selectedOptionIndex = null,
                remainingSeconds = it.mode.secondsPerQuestion,
                maxSecondsForQuestion = it.mode.secondsPerQuestion,
            )
        }
        startQuestionTimer()
    }

    fun advanceOrFinish() {
        val state = _matchState.value
        if (!state.active || !state.answered || state.finishing) return

        val outOfLives = state.mode != GameMode.TOPIC && state.livesRemaining <= 0
        if (state.isLastQuestion || outOfLives) {
            finishMatch()
        } else {
            _matchState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionIndex = null,
                    eliminatedOptions = emptySet(),
                    answered = false,
                    timedOut = false,
                    lastAnswerBonus = 0,
                    remainingSeconds = it.mode.secondsPerQuestion,
                    maxSecondsForQuestion = it.mode.secondsPerQuestion,
                )
            }
            startQuestionTimer()
        }
    }

    fun abandonMatch() {
        stopTimer()
        _matchState.value = MatchUiState()
    }

    fun clearResultSummary() {
        _resultSummary.value = null
    }

    private fun startQuestionTimer() {
        stopTimer()
        questionStartedAtMs = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _matchState.value
                if (!current.active || current.answered || current.finishing) break

                val nextRemaining = current.remainingSeconds - 1
                if (nextRemaining <= 0) {
                    val spentNow = ((System.currentTimeMillis() - questionStartedAtMs) / 1000L)
                        .toInt()
                        .coerceIn(1, current.maxSecondsForQuestion)
                    val newLives = if (current.mode != GameMode.TOPIC) {
                        (current.livesRemaining - 1).coerceAtLeast(0)
                    } else {
                        current.livesRemaining
                    }
                    _matchState.update {
                        it.copy(
                            remainingSeconds = 0,
                            elapsedSeconds = it.elapsedSeconds + spentNow,
                            answered = true,
                            timedOut = true,
                            selectedOptionIndex = null,
                            currentCombo = 0,
                            lastAnswerBonus = 0,
                            livesRemaining = newLives,
                        )
                    }
                    break
                } else {
                    _matchState.update {
                        it.copy(remainingSeconds = nextRemaining)
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun finishMatch() {
        val state = _matchState.value
        val total = state.questions.size.coerceAtLeast(1)
        val answeredCount = state.correctCount.coerceIn(0, total)
        val accuracy = answeredCount.toFloat() / total.toFloat()
        val survivedLives = state.mode == GameMode.TOPIC || state.livesRemaining > 0
        val victory = survivedLives && accuracy >= 0.5f

        val currentProfile = (profileState.value as? UiState.Success)?.data
            ?: PlayerProfile(
                id = currentUserId,
                userId = currentUserId,
                displayName = initialDisplayName?.trim()?.takeIf { it.isNotEmpty() }?.take(50)
                    ?: "Thí sinh THPT",
            )
        val lpBefore = currentProfile.lp.toInt().coerceIn(0, 99999)
        val tierBefore = RankTier.fromLp(lpBefore)

        val rawDelta = computeLpDelta(
            mode = state.mode,
            correctCount = answeredCount,
            totalQuestions = total,
            bestCombo = state.bestCombo,
            bonusLp = state.earnedBonusLp,
            victory = victory,
            currentLp = lpBefore,
        )
        val lpAfterPredicted = (lpBefore + rawDelta).coerceIn(0, 99999)

        _matchState.update { it.copy(finishing = true) }

        viewModelScope.launch {
            val saveResult = repository.recordMatchResult(
                userId = currentUserId,
                currentProfile = currentProfile,
                mode = state.mode,
                topic = state.topic,
                gradeFilter = state.gradeFilter,
                totalQuestions = total,
                correctCount = answeredCount,
                bestCombo = state.bestCombo,
                lpDelta = rawDelta,
                durationSeconds = state.elapsedSeconds.coerceIn(1, 1800),
                victory = victory,
            )

            val savedLpAfter = saveResult.getOrNull() ?: lpAfterPredicted
            val finalTierAfter = RankTier.fromLp(savedLpAfter)
            val promoted = RankTier.entries.indexOf(finalTierAfter) > RankTier.entries.indexOf(tierBefore)

            _resultSummary.value = MatchResultSummary(
                mode = state.mode,
                topic = state.topic,
                gradeFilter = state.gradeFilter,
                totalQuestions = total,
                correctCount = answeredCount,
                bestCombo = state.bestCombo,
                lpBefore = lpBefore,
                lpDelta = rawDelta,
                lpAfter = savedLpAfter,
                tierBefore = tierBefore,
                tierAfter = finalTierAfter,
                durationSeconds = state.elapsedSeconds.coerceIn(1, 1800),
                victory = victory,
                promoted = promoted,
                savedRemotely = saveResult.isSuccess,
                saveError = saveResult.exceptionOrNull()?.localizedMessage,
            )
            _matchState.value = MatchUiState()
        }
    }

    private fun computeLpDelta(
        mode: GameMode,
        correctCount: Int,
        totalQuestions: Int,
        bestCombo: Int,
        bonusLp: Int,
        victory: Boolean,
        currentLp: Int,
    ): Int {
        return when (mode) {
            GameMode.RANKED -> {
                if (victory) {
                    (24 + correctCount * 3 + bestCombo * 2 + bonusLp).coerceIn(20, 80)
                } else {
                    val penaltyBase = if (currentLp < 300) -8 else if (currentLp < 1000) -14 else -20
                    (penaltyBase + correctCount * 2).coerceIn(-30, -4)
                }
            }
            GameMode.SPEED -> {
                if (victory) {
                    (18 + correctCount * 2 + bestCombo * 2 + bonusLp / 2).coerceIn(14, 52)
                } else {
                    (-8 + correctCount).coerceIn(-12, -2)
                }
            }
            GameMode.TOPIC -> {
                (correctCount * 2 + if (correctCount == totalQuestions) 6 else 0).coerceIn(0, 22)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }

    private companion object {
        const val TAG = "ToanRankVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
