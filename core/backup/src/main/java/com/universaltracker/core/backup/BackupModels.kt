package com.universaltracker.core.backup

import com.universaltracker.core.database.entity.BudgetEntity
import com.universaltracker.core.database.entity.CategoryEntity
import com.universaltracker.core.database.entity.GoalEntity
import com.universaltracker.core.database.entity.GoalProgressEntity
import com.universaltracker.core.database.entity.HabitEntity
import com.universaltracker.core.database.entity.HabitLogEntity
import com.universaltracker.core.database.entity.NoteEntity
import com.universaltracker.core.database.entity.SubtaskEntity
import com.universaltracker.core.database.entity.TaskEntity
import com.universaltracker.core.database.entity.TransactionEntity
import kotlinx.serialization.Serializable

/** Non-secret profile metadata exported to `profile.json`. Never contains PINs, tokens, or keys. */
@Serializable
data class ProfileSnapshot(
    val profileId: String,
    val displayName: String,
    val authMode: String,
    val currency: String,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

/** Non-secret settings exported to `settings.json`. */
@Serializable
data class SettingsSnapshot(
    val themeMode: String = "SYSTEM",
    val accentColor: String = "PURPLE",
    val textSize: String = "NORMAL",
    val dateFormat: String = "DD/MM/YYYY",
    val weekStartsOn: String = "Monday",
    val dashboardLayout: String = "Standard",
    val enabledTrackers: List<String> = listOf("tasks", "expenses", "habits", "goals", "notes"),
)

@Serializable
data class BackupManifest(
    val schemaVersion: Int = BackupPayload.CURRENT_SCHEMA_VERSION,
    val appVersion: String = "1.0.0",
    val profileId: String,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val taskCount: Int = 0,
    val transactionCount: Int = 0,
    val habitCount: Int = 0,
    val goalCount: Int = 0,
    val noteCount: Int = 0,
)

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0.0",
    val profile: ProfileSnapshot? = null,
    val settings: SettingsSnapshot? = null,
    val tasks: List<TaskBackupDto> = emptyList(),
    val subtasks: List<SubtaskBackupDto> = emptyList(),
    val transactions: List<TransactionBackupDto> = emptyList(),
    val budgets: List<BudgetBackupDto> = emptyList(),
    val categories: List<CategoryBackupDto> = emptyList(),
    val habits: List<HabitBackupDto> = emptyList(),
    val habitLogs: List<HabitLogBackupDto> = emptyList(),
    val goals: List<GoalBackupDto> = emptyList(),
    val goalProgress: List<GoalProgressBackupDto> = emptyList(),
    val notes: List<NoteBackupDto> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val JSON_FILE_NAME = "universal_tracker_backup.json"
        const val ENCRYPTED_FILE_NAME = "universal_tracker_backup.utbak"
    }
}

@Serializable
data class TaskBackupDto(
    val id: String,
    val title: String,
    val listName: String,
    val priority: String,
    val dueDateEpochDay: Long? = null,
    val reminderTimeLabel: String,
    val repeatRule: String,
    val isCompleted: Boolean,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = TaskEntity(
        id = id, title = title, listName = listName, priority = priority,
        dueDateEpochDay = dueDateEpochDay, reminderTimeLabel = reminderTimeLabel,
        repeatRule = repeatRule, isCompleted = isCompleted, isDeleted = isDeleted,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun TaskEntity.toBackupDto() = TaskBackupDto(
    id, title, listName, priority, dueDateEpochDay, reminderTimeLabel,
    repeatRule, isCompleted, isDeleted, updatedAtEpochMs,
)

@Serializable
data class SubtaskBackupDto(
    val id: String,
    val taskId: String,
    val title: String,
    val isCompleted: Boolean,
    val sortOrder: Int,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = SubtaskEntity(id, taskId, title, isCompleted, sortOrder, isDeleted, updatedAtEpochMs)
}

fun SubtaskEntity.toBackupDto() = SubtaskBackupDto(id, taskId, title, isCompleted, sortOrder, isDeleted, updatedAtEpochMs)

@Serializable
data class TransactionBackupDto(
    val id: String,
    val title: String,
    val categoryName: String,
    val paymentMethod: String,
    val amountMinor: Long,
    val isIncome: Boolean,
    val dateEpochDay: Long,
    val note: String,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = TransactionEntity(
        id = id, title = title, categoryName = categoryName, paymentMethod = paymentMethod,
        amountMinor = amountMinor, isIncome = isIncome, dateEpochDay = dateEpochDay,
        note = note, isDeleted = isDeleted, updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun TransactionEntity.toBackupDto() = TransactionBackupDto(
    id, title, categoryName, paymentMethod, amountMinor, isIncome,
    dateEpochDay, note, isDeleted, updatedAtEpochMs,
)

@Serializable
data class BudgetBackupDto(
    val id: String,
    val categoryName: String,
    val yearMonth: String,
    val limitMinor: Long,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = BudgetEntity(id, categoryName, yearMonth, limitMinor, isDeleted, updatedAtEpochMs)
}

fun BudgetEntity.toBackupDto() = BudgetBackupDto(id, categoryName, yearMonth, limitMinor, isDeleted, updatedAtEpochMs)

@Serializable
data class CategoryBackupDto(
    val id: String,
    val name: String,
    val isIncome: Boolean,
    val iconKey: String,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = CategoryEntity(id, name, isIncome, iconKey, isDeleted, updatedAtEpochMs)
}

fun CategoryEntity.toBackupDto() = CategoryBackupDto(id, name, isIncome, iconKey, isDeleted, updatedAtEpochMs)

@Serializable
data class HabitBackupDto(
    val id: String,
    val title: String,
    val trackingType: String,
    val targetValue: Int,
    val unit: String,
    val frequency: String,
    val reminderTimeLabel: String,
    val longestStreakDays: Int,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = HabitEntity(
        id = id, title = title, trackingType = trackingType, targetValue = targetValue,
        unit = unit, frequency = frequency, reminderTimeLabel = reminderTimeLabel,
        longestStreakDays = longestStreakDays, isDeleted = isDeleted, updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun HabitEntity.toBackupDto() = HabitBackupDto(
    id, title, trackingType, targetValue, unit, frequency,
    reminderTimeLabel, longestStreakDays, isDeleted, updatedAtEpochMs,
)

@Serializable
data class HabitLogBackupDto(
    val id: String,
    val habitId: String,
    val dateEpochDay: Long,
    val value: Int,
    val isCompleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = HabitLogEntity(id, habitId, dateEpochDay, value, isCompleted, updatedAtEpochMs)
}

fun HabitLogEntity.toBackupDto() = HabitLogBackupDto(id, habitId, dateEpochDay, value, isCompleted, updatedAtEpochMs)

@Serializable
data class GoalBackupDto(
    val id: String,
    val title: String,
    val category: String,
    val targetValueMinor: Long,
    val currentValueMinor: Long,
    val unitLabel: String,
    val targetDateEpochDay: Long,
    val isCompleted: Boolean,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = GoalEntity(
        id, title, category, targetValueMinor, currentValueMinor, unitLabel,
        targetDateEpochDay, isCompleted, isDeleted, updatedAtEpochMs,
    )
}

fun GoalEntity.toBackupDto() = GoalBackupDto(
    id, title, category, targetValueMinor, currentValueMinor, unitLabel,
    targetDateEpochDay, isCompleted, isDeleted, updatedAtEpochMs,
)

@Serializable
data class GoalProgressBackupDto(
    val id: String,
    val goalId: String,
    val label: String,
    val deltaMinor: Long,
    val timestampEpochMs: Long,
    val isDeleted: Boolean,
) {
    fun toEntity() = GoalProgressEntity(id, goalId, label, deltaMinor, timestampEpochMs, isDeleted)
}

fun GoalProgressEntity.toBackupDto() = GoalProgressBackupDto(id, goalId, label, deltaMinor, timestampEpochMs, isDeleted)

@Serializable
data class NoteBackupDto(
    val id: String,
    val title: String,
    val body: String,
    val tone: String,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val isDeleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toEntity() = NoteEntity(id, title, body, tone, isPinned, isArchived, isDeleted, updatedAtEpochMs)
}

fun NoteEntity.toBackupDto() = NoteBackupDto(
    id, title, body, tone, isPinned, isArchived, isDeleted, updatedAtEpochMs,
)

sealed interface BackupResult {
    data class Success(val filesWritten: List<String>, val timestampEpochMs: Long) : BackupResult
    data class Failure(val message: String, val cause: Throwable? = null) : BackupResult
}

sealed interface RestoreResult {
    data class Success(val recordCount: Int, val schemaVersion: Int) : RestoreResult
    data class Failure(val message: String, val cause: Throwable? = null) : RestoreResult
}
