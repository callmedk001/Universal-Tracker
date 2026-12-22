package com.universaltracker.app

import android.content.Context
import com.universaltracker.core.security.SecurityManager
import com.universaltracker.core.ui.theme.AppAccentColor
import com.universaltracker.core.ui.theme.AppTextSize
import com.universaltracker.core.ui.theme.AppThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class UserPrefsState(
    val onboardingCompleted: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val authMode: String = "none", // none, local, email, google
    val currency: String = "INR (₹)",
    val language: String = "English",
    val dateFormat: String = "DD/MM/YYYY",
    val weekStartsOn: String = "Monday",
    val dashboardLayout: String = "Standard", // Standard, Compact, Focus only
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val accentColor: AppAccentColor = AppAccentColor.PURPLE,
    val textSize: AppTextSize = AppTextSize.NORMAL,
    val enabledTrackers: Set<String> = setOf("tasks", "expenses", "habits", "goals", "notes"),
    val storageMode: String = "local",
    val taskReminders: Boolean = true,
    val habitReminders: Boolean = true,
    val budgetAlerts: Boolean = true,
    val dailySummary: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val autoBackupEnabled: Boolean = false,
    val autoSyncEnabled: Boolean = false,
    val recoveryKeyConfirmed: Boolean = false,
) {
    val currencySymbol: String
        get() = when {
            currency.contains("$") -> "$"
            currency.contains("€") -> "€"
            currency.contains("£") -> "£"
            else -> "₹"
        }

    val displayName: String
        get() = userName.trim().ifBlank { "Friend" }

    val initials: String
        get() {
            val parts = displayName.split(" ").filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
                parts.size == 1 -> parts[0].take(2)
                else -> "UT"
            }.uppercase()
        }
}

/**
 * Persistent preference store backed by private SharedPreferences so theme, profile,
 * enabled trackers, notification toggles, and onboarding completion survive app restarts.
 */
@Singleton
class AppPreferencesStore @Inject constructor(
    @ApplicationContext context: Context,
    private val securityManager: SecurityManager,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<UserPrefsState> = _state.asStateFlow()

    private fun load(): UserPrefsState {
        val defaultTrackers = setOf("tasks", "expenses", "habits", "goals", "notes")
        // Migrate legacy plaintext user_email into EncryptedSharedPreferences
        val legacyEmail = prefs.getString("user_email", "").orEmpty()
        val encryptedEmail = securityManager.getProfileEmail().ifBlank { legacyEmail }
        if (legacyEmail.isNotBlank()) {
            securityManager.setProfileEmail(encryptedEmail)
            prefs.edit().remove("user_email").apply()
        }
        return UserPrefsState(
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            userName = prefs.getString("user_name", "").orEmpty(),
            userEmail = encryptedEmail,
            authMode = prefs.getString("auth_mode", "none") ?: "none",
            currency = prefs.getString("currency", "INR (₹)") ?: "INR (₹)",
            language = "English", // BUG-008: English-only interface (auto-migrates older values)
            dateFormat = prefs.getString("date_format", "DD/MM/YYYY") ?: "DD/MM/YYYY",
            weekStartsOn = prefs.getString("week_starts_on", "Monday") ?: "Monday",
            dashboardLayout = prefs.getString("dashboard_layout", "Standard") ?: "Standard",
            themeMode = runCatching {
                AppThemeMode.valueOf(prefs.getString("theme_mode", AppThemeMode.LIGHT.name)!!)
            }.getOrDefault(AppThemeMode.LIGHT),
            accentColor = runCatching {
                AppAccentColor.valueOf(prefs.getString("accent_color", AppAccentColor.PURPLE.name)!!)
            }.getOrDefault(AppAccentColor.PURPLE),
            textSize = runCatching {
                AppTextSize.valueOf(prefs.getString("text_size", AppTextSize.NORMAL.name)!!)
            }.getOrDefault(AppTextSize.NORMAL),
            enabledTrackers = prefs.getStringSet("enabled_trackers", defaultTrackers)?.toSet() ?: defaultTrackers,
            storageMode = prefs.getString("storage_mode", "local") ?: "local",
            taskReminders = prefs.getBoolean("task_reminders", true),
            habitReminders = prefs.getBoolean("habit_reminders", true),
            budgetAlerts = prefs.getBoolean("budget_alerts", true),
            dailySummary = prefs.getBoolean("daily_summary", false),
            quietHoursEnabled = prefs.getBoolean("quiet_hours", true),
            autoBackupEnabled = prefs.getBoolean("auto_backup", false),
            autoSyncEnabled = prefs.getBoolean("auto_sync", false),
            recoveryKeyConfirmed = prefs.getBoolean("recovery_key_confirmed", false),
        )
    }

    fun update(transform: (UserPrefsState) -> UserPrefsState) {
        val next = transform(_state.value)
        _state.value = next
        securityManager.setProfileEmail(next.userEmail)
        prefs.edit()
            .putBoolean("onboarding_completed", next.onboardingCompleted)
            .putString("user_name", next.userName)
            .remove("user_email")
            .putString("auth_mode", next.authMode)
            .putString("currency", next.currency)
            .putString("language", "English")
            .putString("date_format", next.dateFormat)
            .putString("week_starts_on", next.weekStartsOn)
            .putString("dashboard_layout", next.dashboardLayout)
            .putString("theme_mode", next.themeMode.name)
            .putString("accent_color", next.accentColor.name)
            .putString("text_size", next.textSize.name)
            .putStringSet("enabled_trackers", next.enabledTrackers)
            .putString("storage_mode", next.storageMode)
            .putBoolean("task_reminders", next.taskReminders)
            .putBoolean("habit_reminders", next.habitReminders)
            .putBoolean("budget_alerts", next.budgetAlerts)
            .putBoolean("daily_summary", next.dailySummary)
            .putBoolean("quiet_hours", next.quietHoursEnabled)
            .putBoolean("auto_backup", next.autoBackupEnabled)
            .putBoolean("auto_sync", next.autoSyncEnabled)
            .putBoolean("recovery_key_confirmed", next.recoveryKeyConfirmed)
            .apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        securityManager.setProfileEmail("")
        _state.value = UserPrefsState()
    }

    companion object {
        private const val PREFS_NAME = "ut_user_prefs"
    }
}
