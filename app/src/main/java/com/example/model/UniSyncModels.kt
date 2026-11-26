package com.example.model

enum class UserRole {
    STUDENT,
    INSTRUCTOR
}

enum class CourseStatus {
    COMPLETED,
    IN_PROGRESS,
    PLANNED,
    REMAINING
}

enum class CourseCategory {
    UNIVERSITY_CORE,
    FACULTY_REQ,
    MAJOR_CORE,
    ELECTIVE
}

/**
 * SIS GPA Scale from A to F.
 * Top grade is A = 4.0 (explicitly NO A+ grade).
 */
enum class SisGrade(val label: String, val points: Double) {
    A("A", 4.00),
    A_MINUS("A-", 3.67),
    B_PLUS("B+", 3.33),
    B("B", 3.00),
    B_MINUS("B-", 2.67),
    C_PLUS("C+", 2.33),
    C("C", 2.00),
    C_MINUS("C-", 1.67),
    D_PLUS("D+", 1.33),
    D("D", 1.00),
    F("F", 0.00);

    companion object {
        fun fromLabelSafe(value: String?): SisGrade {
            return entries.firstOrNull { it.label.equals(value?.trim(), ignoreCase = true) } ?: B
        }
    }
}

enum class DeadlineType {
    ASSIGNMENT,
    EXAM,
    QUIZ,
    OFFICE_HOURS
}

enum class PomodoroPhase(val defaultSeconds: Int) {
    FOCUS(25 * 60),
    SHORT_BREAK(5 * 60),
    LONG_BREAK(15 * 60)
}

data class AuthSession(
    val isSignedIn: Boolean = false,
    val displayName: String = "Academic Guest",
    val email: String = "",
    val isEntraConnected: Boolean = false,
    val clientId: String = ENTRA_CLIENT_ID,
    val statusMessage: String? = null
) {
    companion object {
        const val ENTRA_CLIENT_ID = "8326f723-eb8a-4288-b346-9614eb8608c3"
    }
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val citedBookTitle: String? = null
)

sealed interface AiStudyUiState {
    data object Idle : AiStudyUiState
    data object Loading : AiStudyUiState
    data class Streaming(val partialText: String) : AiStudyUiState
    data class Success(val text: String) : AiStudyUiState
    data class Error(val message: String) : AiStudyUiState
}
