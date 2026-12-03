package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MiqyasRepository
import com.example.data.local.AyahEntity
import com.example.data.local.MiqyasDatabase
import com.example.data.prefs.AppSettings
import com.example.data.prefs.SettingsRepository
import com.example.data.sync.QuranSyncService
import com.example.domain.ActiveExam
import com.example.domain.DistributionMode
import com.example.domain.ExamGenerator
import com.example.domain.MiqyasFormatting
import com.example.domain.SavedExamRecord
import com.example.ui.theme.AppColorTheme
import com.example.util.SoundEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab {
    SETUP,
    ACTIVE_EXAM,
    HISTORY,
    SETTINGS
}

sealed interface BootstrapState {
    data object CheckingLocal : BootstrapState
    data class Syncing(val progress: Float, val detailText: String) : BootstrapState
    data class Error(val message: String) : BootstrapState
    data object Ready : BootstrapState
}

data class SetupUiState(
    val selectedJuz: Set<Int> = setOf(30),
    val questionCount: Int = 5,
    val linesPerQuestion: Int = 5,
    val distributionMode: DistributionMode = DistributionMode.BALANCED,
    val durationMinutes: Int = 20,
    val studentName: String = ""
)

data class ExamTimerState(
    val totalSeconds: Int = 20 * 60,
    val remainingSeconds: Int = 20 * 60,
    val isRunning: Boolean = false
) {
    val isFinished: Boolean get() = remainingSeconds <= 0
    val elapsedSeconds: Int get() = (totalSeconds - remainingSeconds).coerceAtLeast(0)
    val progress: Float get() = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
}

data class ManualSyncState(
    val isSyncing: Boolean = false,
    val progress: Float = 0f,
    val detailText: String = "",
    val errorMessage: String? = null
)

class MiqyasViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MiqyasDatabase.getInstance(application)
    private val repository = MiqyasRepository(
        ayahDao = database.ayahDao(),
        examRecordDao = database.examRecordDao(),
        syncService = QuranSyncService(database.ayahDao()),
        settingsRepository = SettingsRepository(application)
    )
    private val examGenerator = ExamGenerator()
    private val soundEngine = SoundEngine()

    private var cachedAyahs: List<AyahEntity> = emptyList()
    private val recentlyUsedStartGlobals = LinkedHashSet<Int>()
    private var timerJob: Job? = null

    private val _bootstrapState = MutableStateFlow<BootstrapState>(BootstrapState.CheckingLocal)
    val bootstrapState: StateFlow<BootstrapState> = _bootstrapState.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.SETUP)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _setupState = MutableStateFlow(SetupUiState())
    val setupState: StateFlow<SetupUiState> = _setupState.asStateFlow()

    private val _activeExam = MutableStateFlow<ActiveExam?>(null)
    val activeExam: StateFlow<ActiveExam?> = _activeExam.asStateFlow()

    private val _timerState = MutableStateFlow(ExamTimerState())
    val timerState: StateFlow<ExamTimerState> = _timerState.asStateFlow()

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    private val _selectedHistoryRecord = MutableStateFlow<SavedExamRecord?>(null)
    val selectedHistoryRecord: StateFlow<SavedExamRecord?> = _selectedHistoryRecord.asStateFlow()

    private val _manualSyncState = MutableStateFlow(ManualSyncState())
    val manualSyncState: StateFlow<ManualSyncState> = _manualSyncState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val settings: StateFlow<AppSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppSettings()
    )

    val storedAyahCount: StateFlow<Int> = repository.ayahCountFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val savedExams: StateFlow<List<SavedExamRecord>> = repository.savedExamsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredHistory: StateFlow<List<SavedExamRecord>> = combine(
        savedExams,
        _historySearchQuery
    ) { records, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            records
        } else {
            records.filter { record ->
                record.studentName.contains(trimmed, ignoreCase = true) ||
                    record.modelLabel.contains(trimmed, ignoreCase = true) ||
                    MiqyasFormatting.formatJuzSelectionSummary(record.selectedJuz)
                        .contains(trimmed, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        checkLocalDatabaseAndBootstrap()
    }

    private fun checkLocalDatabaseAndBootstrap() {
        viewModelScope.launch {
            _bootstrapState.value = BootstrapState.CheckingLocal
            val count = withContext(Dispatchers.IO) { repository.getStoredAyahCount() }
            if (count >= QuranSyncService.EXPECTED_TOTAL_AYAHS) {
                cachedAyahs = withContext(Dispatchers.IO) { repository.loadAllAyahsFromLocalDb() }
                _bootstrapState.value = BootstrapState.Ready
            } else {
                startInitialQuranSync()
            }
        }
    }

    fun startInitialQuranSync() {
        viewModelScope.launch {
            _bootstrapState.value = BootstrapState.Syncing(
                progress = 0.02f,
                detailText = "جاري تحميل المصحف الشريف للعمل بدون إنترنت..."
            )
            repository.syncFullQuran()
                .catch { error ->
                    _bootstrapState.value = BootstrapState.Error(
                        message = error.localizedMessage?.takeIf { it.isNotBlank() }
                            ?: "تعذر الاتصال بالإنترنت لتحميل المصحف الشريف"
                    )
                }
                .collect { progress ->
                    if (progress.savedCount >= 6000) {
                        cachedAyahs = withContext(Dispatchers.IO) {
                            repository.loadAllAyahsFromLocalDb()
                        }
                        _bootstrapState.value = BootstrapState.Ready
                    } else {
                        _bootstrapState.value = BootstrapState.Syncing(
                            progress = progress.progress,
                            detailText = progress.detailText
                        )
                    }
                }
        }
    }

    fun refreshQuranDataManually() {
        if (_manualSyncState.value.isSyncing) return
        viewModelScope.launch {
            _manualSyncState.value = ManualSyncState(
                isSyncing = true,
                progress = 0.05f,
                detailText = "جاري تحديث بيانات المصحف..."
            )
            repository.syncFullQuran()
                .catch { error ->
                    _manualSyncState.value = ManualSyncState(
                        isSyncing = false,
                        errorMessage = error.localizedMessage ?: "تعذر التحديث، تأكد من الاتصال بالإنترنت"
                    )
                    _snackbarEvents.tryEmit("تعذر التحديث، النسخة المحلية محفوظة كما هي")
                }
                .collect { progress ->
                    if (progress.savedCount >= 6000) {
                        cachedAyahs = withContext(Dispatchers.IO) {
                            repository.loadAllAyahsFromLocalDb()
                        }
                        _manualSyncState.value = ManualSyncState(isSyncing = false)
                        _snackbarEvents.tryEmit("تم تحديث المصحف الكامل (${progress.savedCount} آية)")
                    } else {
                        _manualSyncState.value = ManualSyncState(
                            isSyncing = true,
                            progress = progress.progress,
                            detailText = progress.detailText
                        )
                    }
                }
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    // --- Setup Actions ---

    fun setSelectedJuz(juzSet: Set<Int>) {
        _setupState.update { it.copy(selectedJuz = juzSet) }
    }

    fun setQuestionCount(count: Int) {
        _setupState.update { it.copy(questionCount = count.coerceIn(1, 20)) }
    }

    fun setLinesPerQuestion(lines: Int) {
        _setupState.update { it.copy(linesPerQuestion = lines.coerceIn(1, 25)) }
    }

    fun setDistributionMode(mode: DistributionMode) {
        _setupState.update { it.copy(distributionMode = mode) }
    }

    fun setDurationMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 90)
        _setupState.update { it.copy(durationMinutes = clamped) }
        viewModelScope.launch { repository.setDefaultTimerMinutes(clamped) }
    }

    fun setStudentName(name: String) {
        _setupState.update { it.copy(studentName = name) }
    }

    fun startNewExam() {
        val state = _setupState.value
        if (state.selectedJuz.isEmpty()) {
            _snackbarEvents.tryEmit("يرجى اختيار جزء واحد على الأقل")
            return
        }
        viewModelScope.launch {
            ensureAyahCacheLoaded()
            val result = withContext(Dispatchers.Default) {
                examGenerator.generateExamQuestions(
                    allAyahs = cachedAyahs,
                    selectedJuz = state.selectedJuz,
                    questionCount = state.questionCount,
                    linesPerQuestion = state.linesPerQuestion,
                    distributionMode = state.distributionMode,
                    recentlyUsedStartGlobals = recentlyUsedStartGlobals
                )
            }
            trackRecentlyUsed(result.newlyUsedStartGlobals)
            _activeExam.value = ActiveExam(
                studentName = state.studentName.trim(),
                selectedJuz = state.selectedJuz.sorted(),
                linesPerQuestion = state.linesPerQuestion,
                distributionMode = state.distributionMode,
                durationMinutes = state.durationMinutes,
                modelNumber = 1,
                modelLabel = MiqyasFormatting.modelLabelFor(1),
                questions = result.questions,
                currentQuestionIndex = 0,
                navigationDirection = 1,
                isFinished = false,
                isSaved = false
            )
            startCountdownFrom(state.durationMinutes)
            _currentTab.value = MainTab.ACTIVE_EXAM
        }
    }

    // --- Timer Engine ---

    private fun startCountdownFrom(durationMinutes: Int) {
        timerJob?.cancel()
        val totalSecs = durationMinutes * 60
        _timerState.value = ExamTimerState(
            totalSeconds = totalSecs,
            remainingSeconds = totalSecs,
            isRunning = true
        )
        launchTicker()
    }

    fun toggleTimerPauseResume() {
        val current = _timerState.value
        if (current.isFinished) {
            resetTimer()
            return
        }
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.update { it.copy(isRunning = false) }
        } else {
            _timerState.update { it.copy(isRunning = true) }
            launchTicker()
        }
    }

    fun resetTimer() {
        val durationMins = _activeExam.value?.durationMinutes ?: _setupState.value.durationMinutes
        startCountdownFrom(durationMins)
    }

    private fun pauseTimerForCompletion() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
    }

    private fun launchTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                var finished = false
                _timerState.update { state ->
                    if (!state.isRunning) {
                        state
                    } else if (state.remainingSeconds <= 1) {
                        finished = true
                        state.copy(remainingSeconds = 0, isRunning = false)
                    } else {
                        state.copy(remainingSeconds = state.remainingSeconds - 1)
                    }
                }
                if (finished) {
                    soundEngine.playTimerEnd(settings.value.soundEnabled)
                    break
                }
            }
        }
    }

    // --- Step-by-Step Focus Mode Actions ---

    fun nextQuestionOrFinish() {
        val current = _activeExam.value ?: return
        if (current.questions.isEmpty()) return
        val idx = current.currentQuestionIndex.coerceIn(0, current.questions.lastIndex)
        val updatedQuestions = current.questions.mapIndexed { i, q ->
            if (i == idx) q.copy(isCompleted = true) else q
        }

        if (idx < current.questions.lastIndex) {
            soundEngine.playStepNext(settings.value.soundEnabled)
            _activeExam.value = current.copy(
                questions = updatedQuestions,
                currentQuestionIndex = idx + 1,
                navigationDirection = 1,
                isFinished = false,
                isSaved = false
            )
        } else {
            // Final question -> Exam Complete!
            pauseTimerForCompletion()
            soundEngine.playExamComplete(settings.value.soundEnabled)
            _activeExam.value = current.copy(
                questions = updatedQuestions,
                navigationDirection = 1,
                isFinished = true,
                isSaved = false
            )
        }
    }

    fun previousQuestion() {
        val current = _activeExam.value ?: return
        if (current.isFinished) {
            _activeExam.value = current.copy(
                isFinished = false,
                navigationDirection = -1
            )
            return
        }
        if (current.currentQuestionIndex > 0) {
            _activeExam.value = current.copy(
                currentQuestionIndex = current.currentQuestionIndex - 1,
                navigationDirection = -1
            )
        }
    }

    fun jumpToQuestion(targetIndex: Int) {
        val current = _activeExam.value ?: return
        if (targetIndex !in current.questions.indices) return
        val dir = if (targetIndex >= current.currentQuestionIndex) 1 else -1
        _activeExam.value = current.copy(
            currentQuestionIndex = targetIndex,
            navigationDirection = dir,
            isFinished = false
        )
    }

    fun switchToNextModel() {
        val current = _activeExam.value ?: return
        viewModelScope.launch {
            ensureAyahCacheLoaded()
            val nextNumber = current.modelNumber + 1
            val nextLabel = MiqyasFormatting.modelLabelFor(nextNumber)
            val result = withContext(Dispatchers.Default) {
                examGenerator.generateExamQuestions(
                    allAyahs = cachedAyahs,
                    selectedJuz = current.selectedJuz.toSet(),
                    questionCount = current.questions.size,
                    linesPerQuestion = current.linesPerQuestion,
                    distributionMode = current.distributionMode,
                    recentlyUsedStartGlobals = recentlyUsedStartGlobals
                )
            }
            trackRecentlyUsed(result.newlyUsedStartGlobals)
            _activeExam.value = current.copy(
                modelNumber = nextNumber,
                modelLabel = nextLabel,
                questions = result.questions,
                currentQuestionIndex = 0,
                navigationDirection = 1,
                isFinished = false,
                isSaved = false
            )
            _snackbarEvents.tryEmit("تم التبديل إلى $nextLabel")
        }
    }

    fun swapCurrentQuestion() {
        val current = _activeExam.value ?: return
        val target = current.currentQuestion ?: return
        viewModelScope.launch {
            ensureAyahCacheLoaded()
            val swapped = withContext(Dispatchers.Default) {
                examGenerator.swapSingleQuestion(
                    allAyahs = cachedAyahs,
                    currentQuestions = current.questions,
                    questionToReplaceId = target.id,
                    selectedJuz = current.selectedJuz.toSet(),
                    linesPerQuestion = current.linesPerQuestion,
                    recentlyUsedStartGlobals = recentlyUsedStartGlobals
                )
            }
            if (swapped != null) {
                val (newQuestion, startGlobal) = swapped
                trackRecentlyUsed(setOf(startGlobal))
                _activeExam.update { exam ->
                    exam?.copy(
                        questions = exam.questions.map { q ->
                            if (q.id == target.id) newQuestion else q
                        },
                        isSaved = false
                    )
                }
                _snackbarEvents.tryEmit("تم تبديل السؤال ${newQuestion.questionNumber} من الجزء ${newQuestion.assignedJuz}")
            }
        }
    }

    fun toggleCurrentQuestionPassage() {
        val current = _activeExam.value ?: return
        val target = current.currentQuestion ?: return
        _activeExam.update { exam ->
            exam?.copy(
                questions = exam.questions.map { q ->
                    if (q.id == target.id) q.copy(isPassageExpanded = !q.isPassageExpanded) else q
                }
            )
        }
    }

    fun saveCurrentExamToHistory() {
        val exam = _activeExam.value ?: return
        val elapsed = _timerState.value.elapsedSeconds
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveExamAttempt(exam = exam, elapsedSeconds = elapsed)
            }
            _activeExam.update { it?.copy(isSaved = true) }
            _snackbarEvents.tryEmit("تم حفظ الاختبار في السجل المحلي")
        }
    }

    // --- History Actions ---

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun openHistoryDetail(record: SavedExamRecord) {
        _selectedHistoryRecord.value = record
    }

    fun closeHistoryDetail() {
        _selectedHistoryRecord.value = null
    }

    fun deleteHistoryRecord(id: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteExamRecord(id)
            }
            if (_selectedHistoryRecord.value?.id == id) {
                _selectedHistoryRecord.value = null
            }
            _snackbarEvents.tryEmit("تم حذف السجل")
        }
    }

    // --- Settings & Audio Actions ---

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setColorTheme(theme: AppColorTheme) {
        viewModelScope.launch { repository.setColorTheme(theme) }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
        if (enabled) {
            soundEngine.playStepNext(enabled = true)
        }
    }

    fun previewCompletionSound() {
        soundEngine.playExamComplete(enabled = true)
    }

    fun updateQuranFontSize(sp: Float) {
        viewModelScope.launch { repository.setQuranFontSizeSp(sp) }
    }

    private suspend fun ensureAyahCacheLoaded() {
        if (cachedAyahs.isEmpty()) {
            cachedAyahs = withContext(Dispatchers.IO) { repository.loadAllAyahsFromLocalDb() }
        }
    }

    private fun trackRecentlyUsed(newGlobals: Set<Int>) {
        recentlyUsedStartGlobals.addAll(newGlobals)
        while (recentlyUsedStartGlobals.size > 200) {
            val first = recentlyUsedStartGlobals.firstOrNull() ?: break
            recentlyUsedStartGlobals.remove(first)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
