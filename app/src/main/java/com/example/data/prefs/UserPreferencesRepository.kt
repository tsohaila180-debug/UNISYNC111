package com.example.data.prefs

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.SupportedLanguages
import com.example.model.AuthSession
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.uniSyncDataStore: DataStore<Preferences> by preferencesDataStore(name = "unisync_prefs")

data class UserPrefsSnapshot(
    val languageCode: String = "en",
    val role: UserRole = UserRole.STUDENT,
    val isDarkMode: Boolean = false,
    val hasEnteredWorkspace: Boolean = false,
    val priorCredits: Int = 60,
    val priorGpa: Double = 3.45,
    val completedPomodoros: Int = 2,
    val authSession: AuthSession = AuthSession()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val ROLE = stringPreferencesKey("user_role")
        val DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val ENTERED_WORKSPACE = booleanPreferencesKey("has_entered_workspace")
        val PRIOR_CREDITS = intPreferencesKey("prior_credits")
        val PRIOR_GPA = doublePreferencesKey("prior_gpa")
        val POMODOROS = intPreferencesKey("completed_pomodoros")
        val AUTH_SIGNED_IN = booleanPreferencesKey("auth_signed_in")
        val AUTH_NAME = stringPreferencesKey("auth_name")
        val AUTH_EMAIL = stringPreferencesKey("auth_email")
        val AUTH_ENTRA = booleanPreferencesKey("auth_entra")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = context.uniSyncDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e("UserPrefs", "Corrupted or unreadable preferences; using defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            // Strictly sanitize stored values on boot so invalid data never causes a crash
            val safeLang = SupportedLanguages.resolve(prefs[Keys.LANGUAGE]).code
            val safeRole = runCatching {
                UserRole.valueOf(prefs[Keys.ROLE] ?: UserRole.STUDENT.name)
            }.getOrDefault(UserRole.STUDENT)
            val safeCredits = (prefs[Keys.PRIOR_CREDITS] ?: 60).coerceIn(0, 300)
            val safeGpa = (prefs[Keys.PRIOR_GPA] ?: 3.45).coerceIn(0.0, 4.0)
            val safePomodoros = (prefs[Keys.POMODOROS] ?: 2).coerceIn(0, 10000)

            UserPrefsSnapshot(
                languageCode = safeLang,
                role = safeRole,
                isDarkMode = prefs[Keys.DARK_MODE] ?: false,
                hasEnteredWorkspace = prefs[Keys.ENTERED_WORKSPACE] ?: false,
                priorCredits = safeCredits,
                priorGpa = safeGpa,
                completedPomodoros = safePomodoros,
                authSession = AuthSession(
                    isSignedIn = prefs[Keys.AUTH_SIGNED_IN] ?: false,
                    displayName = prefs[Keys.AUTH_NAME]?.takeIf { it.isNotBlank() } ?: "Academic Guest",
                    email = prefs[Keys.AUTH_EMAIL].orEmpty(),
                    isEntraConnected = prefs[Keys.AUTH_ENTRA] ?: false
                )
            )
        }

    suspend fun setLanguage(code: String) {
        val valid = SupportedLanguages.resolve(code).code
        context.uniSyncDataStore.edit { it[Keys.LANGUAGE] = valid }
    }

    suspend fun setRole(role: UserRole) {
        context.uniSyncDataStore.edit { it[Keys.ROLE] = role.name }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.uniSyncDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setEnteredWorkspace(entered: Boolean) {
        context.uniSyncDataStore.edit { it[Keys.ENTERED_WORKSPACE] = entered }
    }

    suspend fun setPriorAcademic(credits: Int, gpa: Double) {
        context.uniSyncDataStore.edit {
            it[Keys.PRIOR_CREDITS] = credits.coerceIn(0, 300)
            it[Keys.PRIOR_GPA] = gpa.coerceIn(0.0, 4.0)
        }
    }

    suspend fun incrementPomodoros() {
        context.uniSyncDataStore.edit {
            val current = it[Keys.POMODOROS] ?: 2
            it[Keys.POMODOROS] = (current + 1).coerceAtMost(10000)
        }
    }

    suspend fun saveAuthSession(session: AuthSession) {
        context.uniSyncDataStore.edit {
            it[Keys.AUTH_SIGNED_IN] = session.isSignedIn
            it[Keys.AUTH_NAME] = session.displayName
            it[Keys.AUTH_EMAIL] = session.email
            it[Keys.AUTH_ENTRA] = session.isEntraConnected
        }
    }

    suspend fun clearAuthSession() {
        context.uniSyncDataStore.edit {
            it[Keys.AUTH_SIGNED_IN] = false
            it[Keys.AUTH_NAME] = "Academic Guest"
            it[Keys.AUTH_EMAIL] = ""
            it[Keys.AUTH_ENTRA] = false
        }
    }
}
