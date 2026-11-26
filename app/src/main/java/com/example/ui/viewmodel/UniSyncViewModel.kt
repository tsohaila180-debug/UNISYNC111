package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.BookOnlyAiRepository
import com.example.data.auth.EntraAuthManager
import com.example.data.local.BookSectionEntity
import com.example.data.local.CourseEntity
import com.example.data.local.DeadlineEntity
import com.example.data.local.GpaCourseEntity
import com.example.data.local.UniSyncDatabase
import com.example.data.prefs.UserPreferencesRepository
import com.example.data.prefs.UserPrefsSnapshot
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalizationProvider
import com.example.localization.SupportedLanguages
import com.example.model.AiStudyUiState
import com.example.model.AuthSession
import com.example.model.ChatMessage
import com.example.model.CourseStatus
import com.example.model.DeadlineType
import com.example.model.PomodoroPhase
import com.example.model.SisGrade
import com.example.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "UniSyncViewModel"

data class UniSyncUiState(
    val prefs: UserPrefsSnapshot = UserPrefsSnapshot(),
    val language: AppLanguage = SupportedLanguages.all.first(),
    val strings: AppStrings = LocalizationProvider.stringsFor("en"),
    val courses: List<CourseEntity> = emptyList(),
    val gpaCourses: List<GpaCourseEntity> = emptyList(),
    val deadlines: List<DeadlineEntity> = emptyList(),
    val bookSections: List<BookSectionEntity> = emptyList(),
    val selectedBookId: Long? = null,
    val semesterGpa: Double = 0.0,
    val cumulativeGpa: Double = 0.0,
    val semesterCredits: Int = 0,
    val chatMessages: List<ChatMessage> = emptyList(),
    val aiUiState: AiStudyUiState = AiStudyUiState.Idle,
    val pomodoroPhase: PomodoroPhase = PomodoroPhase.FOCUS,
    val pomodoroSecondsLeft: Int = PomodoroPhase.FOCUS.defaultSeconds,
    val isPomodoroRunning: Boolean = false,
    val authFeedback: String? = null
)

class UniSyncViewModel(application: Application) : AndroidViewModel(application) {

    private val db = UniSyncDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val entraAuthManager = EntraAuthManager()
    private val aiRepository = BookOnlyAiRepository()

    private val _selectedBookId = MutableStateFlow<Long?>(null)
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    private val _aiUiState = MutableStateFlow<AiStudyUiState>(AiStudyUiState.Idle)
    private val _pomodoroPhase = MutableStateFlow(PomodoroPhase.FOCUS)
    private val _pomodoroSeconds = MutableStateFlow(PomodoroPhase.FOCUS.defaultSeconds)
    private val _pomodoroRunning = MutableStateFlow(false)
    private val _authFeedback = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching { UniSyncDatabase.ensureSeeded(db) }
                .onFailure { Log.e(TAG, "Failed to seed database safely", it) }
        }
    }

    private data class StudyHubRuntime(
        val selectedBookId: Long?,
        val chatMessages: List<ChatMessage>,
        val aiUiState: AiStudyUiState,
        val phase: PomodoroPhase,
        val secondsLeft: Int,
        val running: Boolean,
        val authFeedback: String?
    )

    private val runtimeFlow = combine(
        _selectedBookId,
        _chatMessages,
        _aiUiState,
        _pomodoroPhase,
        _pomodoroSeconds,
        _pomodoroRunning,
        _authFeedback
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        StudyHubRuntime(
            selectedBookId = arr[0] as Long?,
            chatMessages = arr[1] as List<ChatMessage>,
            aiUiState = arr[2] as AiStudyUiState,
            phase = arr[3] as PomodoroPhase,
            secondsLeft = arr[4] as Int,
            running = arr[5] as Boolean,
            authFeedback = arr[6] as String?
        )
    }

    val uiState: StateFlow<UniSyncUiState> = combine(
        prefsRepo.prefsFlow,
        db.courseDao().observeAll(),
        db.gpaCourseDao().observeAll(),
        db.deadlineDao().observeAll(),
        db.bookSectionDao().observeAll(),
        runtimeFlow
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val prefs = arr[0] as UserPrefsSnapshot
        @Suppress("UNCHECKED_CAST")
        val courses = arr[1] as List<CourseEntity>
        @Suppress("UNCHECKED_CAST")
        val gpaCourses = arr[2] as List<GpaCourseEntity>
        @Suppress("UNCHECKED_CAST")
        val deadlines = arr[3] as List<DeadlineEntity>
        @Suppress("UNCHECKED_CAST")
        val books = arr[4] as List<BookSectionEntity>
        val runtime = arr[5] as StudyHubRuntime

        val semCredits = gpaCourses.sumOf { it.credits.coerceAtLeast(0) }
        val semQualityPoints = gpaCourses.sumOf { it.credits.coerceAtLeast(0) * it.grade.points }
        val semGpa = if (semCredits > 0) semQualityPoints / semCredits else 0.0

        val totalCredits = prefs.priorCredits + semCredits
        val totalQuality = (prefs.priorCredits * prefs.priorGpa) + semQualityPoints
        val cumGpa = if (totalCredits > 0) totalQuality / totalCredits else 0.0

        val lang = SupportedLanguages.resolve(prefs.languageCode)
        val strings = LocalizationProvider.stringsFor(lang.code)
        val resolvedBookId = runtime.selectedBookId
            ?.takeIf { id -> books.any { it.id == id } }
            ?: books.firstOrNull()?.id

        UniSyncUiState(
            prefs = prefs,
            language = lang,
            strings = strings,
            courses = courses,
            gpaCourses = gpaCourses,
            deadlines = deadlines,
            bookSections = books,
            selectedBookId = resolvedBookId,
            semesterGpa = semGpa,
            cumulativeGpa = cumGpa,
            semesterCredits = semCredits,
            chatMessages = runtime.chatMessages,
            aiUiState = runtime.aiUiState,
            pomodoroPhase = runtime.phase,
            pomodoroSecondsLeft = runtime.secondsLeft,
            isPomodoroRunning = runtime.running,
            authFeedback = runtime.authFeedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UniSyncUiState()
    )

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setRole(role: UserRole) {
        viewModelScope.launch { prefsRepo.setRole(role) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun enterWorkspace() {
        viewModelScope.launch { prefsRepo.setEnteredWorkspace(true) }
    }

    fun returnToEntry() {
        viewModelScope.launch { prefsRepo.setEnteredWorkspace(false) }
    }

    fun launchMicrosoftEntraSignIn(context: Context) {
        val result = entraAuthManager.launchEntraSignIn(context)
        result.onSuccess {
            _authFeedback.value = "Opening Microsoft Entra ID login (Client ID ${AuthSession.ENTRA_CLIENT_ID})..."
        }.onFailure { err ->
            _authFeedback.value = err.localizedMessage ?: "Browser launch unavailable; enter Preview Workspace below."
        }
    }

    fun handleIncomingUri(uri: Uri?) {
        if (uri == null) return
        val langParam = uri.getQueryParameter("lang")
        if (!langParam.isNullOrBlank()) {
            setLanguage(langParam)
        }

        if (uri.scheme == "unisync" && uri.host == "auth") {
            viewModelScope.launch {
                val res = entraAuthManager.handleAuthRedirect(uri)
                res.onSuccess { session ->
                    prefsRepo.saveAuthSession(session)
                    prefsRepo.setEnteredWorkspace(true)
                    _authFeedback.value = "Signed in as ${session.displayName}"
                }.onFailure { err ->
                    _authFeedback.value = err.localizedMessage ?: "Microsoft Entra ID callback could not be verified."
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            prefsRepo.clearAuthSession()
            _authFeedback.value = null
        }
    }

    fun clearAuthFeedback() {
        _authFeedback.value = null
    }

    fun updateCourseStatus(code: String, status: CourseStatus) {
        viewModelScope.launch {
            db.courseDao().updateStatus(code, status.name)
        }
    }

    fun updateCourseNote(code: String, note: String) {
        viewModelScope.launch {
            db.courseDao().updateNote(code, note.trim())
        }
    }

    fun addGpaCourse(name: String, credits: Int, grade: SisGrade) {
        if (name.isBlank()) return
        viewModelScope.launch {
            db.gpaCourseDao().insert(
                GpaCourseEntity(
                    courseName = name.trim(),
                    credits = credits.coerceIn(1, 6),
                    gradeLabel = grade.label
                )
            )
        }
    }

    fun updateGpaCourse(id: Long, grade: SisGrade, credits: Int) {
        viewModelScope.launch {
            db.gpaCourseDao().updateCourse(id, grade.label, credits.coerceIn(1, 6))
        }
    }

    fun deleteGpaCourse(id: Long) {
        viewModelScope.launch {
            db.gpaCourseDao().deleteById(id)
        }
    }

    fun updatePriorAcademic(credits: Int, gpa: Double) {
        viewModelScope.launch {
            prefsRepo.setPriorAcademic(credits, gpa)
        }
    }

    fun syncGpaFromRoadmap() {
        viewModelScope.launch {
            val activeCourses = uiState.value.courses.filter {
                it.status == CourseStatus.IN_PROGRESS || it.status == CourseStatus.COMPLETED
            }
            val existingNames = uiState.value.gpaCourses.map { it.courseName }.toSet()
            val toInsert = activeCourses
                .map { "${it.code} • ${it.title}" }
                .filter { it !in existingNames }
                .mapIndexed { idx, label ->
                    val source = activeCourses.first { "${it.code} • ${it.title}" == label }
                    GpaCourseEntity(
                        courseName = label,
                        credits = source.credits.coerceIn(1, 6),
                        gradeLabel = if (idx % 2 == 0) SisGrade.A.label else SisGrade.B_PLUS.label
                    )
                }
            if (toInsert.isNotEmpty()) {
                db.gpaCourseDao().insertAll(toInsert)
            }
        }
    }

    fun addDeadline(title: String, courseCode: String, dueText: String, type: DeadlineType) {
        if (title.isBlank()) return
        viewModelScope.launch {
            db.deadlineDao().insert(
                DeadlineEntity(
                    title = title.trim(),
                    courseCode = courseCode.ifBlank { "GEN" }.trim().uppercase(),
                    dueText = dueText.ifBlank { "Upcoming" }.trim(),
                    typeName = type.name,
                    isCompleted = false
                )
            )
        }
    }

    fun toggleDeadline(id: Long, completed: Boolean) {
        viewModelScope.launch {
            db.deadlineDao().setCompleted(id, completed)
        }
    }

    fun deleteDeadline(id: Long) {
        viewModelScope.launch {
            db.deadlineDao().deleteById(id)
        }
    }

    fun selectBook(id: Long) {
        _selectedBookId.value = id
    }

    fun addBookSection(title: String, courseCode: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            db.bookSectionDao().insert(
                BookSectionEntity(
                    title = title.trim(),
                    courseCode = courseCode.ifBlank { "BOOK" }.trim().uppercase(),
                    content = content.trim()
                )
            )
        }
    }

    fun askBookOnlyAssistant(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        val snapshot = uiState.value
        val activeBook = snapshot.bookSections.firstOrNull { it.id == snapshot.selectedBookId }
            ?: snapshot.bookSections.firstOrNull()
        if (activeBook == null) {
            _aiUiState.value = AiStudyUiState.Error("Add or select a book excerpt first.")
            return
        }

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed,
            citedBookTitle = activeBook.title
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _aiUiState.value = AiStudyUiState.Loading

        viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiRepository.askBookStream(
                        bookTitle = activeBook.title,
                        bookContent = activeBook.content,
                        question = trimmed
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        _aiUiState.value = AiStudyUiState.Streaming(accumulated.toString())
                    }
                }
                val finalAnswer = accumulated.toString().trim()
                if (finalAnswer.isNotEmpty()) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = finalAnswer,
                        citedBookTitle = activeBook.title
                    )
                    _aiUiState.value = AiStudyUiState.Success(finalAnswer)
                } else {
                    _aiUiState.value = AiStudyUiState.Error("Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Book-Only AI request timed out", e)
                _aiUiState.value = AiStudyUiState.Error("Request timed out after 60 seconds. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Book-Only AI generation failed", e)
                _aiUiState.value = AiStudyUiState.Error(
                    e.localizedMessage ?: "Unable to reach Book-Only AI assistant."
                )
            }
        }
    }

    fun selectPomodoroPhase(phase: PomodoroPhase) {
        timerJob?.cancel()
        _pomodoroRunning.value = false
        _pomodoroPhase.value = phase
        _pomodoroSeconds.value = phase.defaultSeconds
    }

    fun togglePomodoro() {
        if (_pomodoroRunning.value) {
            timerJob?.cancel()
            _pomodoroRunning.value = false
        } else {
            _pomodoroRunning.value = true
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_pomodoroRunning.value && _pomodoroSeconds.value > 0) {
                    delay(1000L)
                    _pomodoroSeconds.value = (_pomodoroSeconds.value - 1).coerceAtLeast(0)
                }
                if (_pomodoroSeconds.value == 0) {
                    _pomodoroRunning.value = false
                    if (_pomodoroPhase.value == PomodoroPhase.FOCUS) {
                        prefsRepo.incrementPomodoros()
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        _pomodoroRunning.value = false
        _pomodoroSeconds.value = _pomodoroPhase.value.defaultSeconds
    }
}
