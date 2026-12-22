package com.universaltracker.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Soft-delete + updatedAt metadata on every synced table supports Phase 4 delta sync
 * (updatedAt > lastSyncedAt) without losing deletions across devices.
 */

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val listName: String = "Personal",
    val priority: String = "Medium", // None, Low, Medium, High
    val dueDateEpochDay: Long? = null,
    val reminderTimeLabel: String = "Optional",
    val reminderEpochMs: Long? = null,
    val repeatRule: String = "Never", // Never, Daily, Weekly, Monthly
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("taskId")],
)
data class SubtaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val categoryName: String,
    val paymentMethod: String = "UPI", // UPI, Cash, Bank
    val amountMinor: Long, // stored in paise / cents to avoid floating-point errors
    val isIncome: Boolean = false,
    val dateEpochDay: Long,
    val note: String = "",
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val categoryName: String,
    val yearMonth: String, // e.g. "2026-12"
    val limitMinor: Long,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isIncome: Boolean = false,
    val iconKey: String = "other",
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val trackingType: String = "check", // check, count, duration
    val targetValue: Int = 1,
    val unit: String = "times",
    val frequency: String = "Every day",
    val reminderTimeLabel: String = "8:00 PM",
    val reminderHour: Int? = 20,
    val reminderMinute: Int? = 0,
    val longestStreakDays: Int = 0,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["habitId", "dateEpochDay"], unique = true)],
)
data class HabitLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val dateEpochDay: Long,
    val value: Int = 0,
    val isCompleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "Personal",
    val targetValueMinor: Long,
    val currentValueMinor: Long = 0L,
    val unitLabel: String = "₹", // "₹", "chapters", "books", etc.
    val targetDateEpochDay: Long,
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "goal_progress",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("goalId")],
)
data class GoalProgressEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val goalId: String,
    val label: String,
    val deltaMinor: Long,
    val timestampEpochMs: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val tone: String = "YELLOW", // YELLOW, LAVENDER, MINT, BLUSH
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isDeleted: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_trackers")
data class CustomTrackerEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val trackerTypeKey: String,
    val isEnabled: Boolean = true,
    val configJson: String = "{}",
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

/**
 * Backing table + FTS4 virtual table for fast offline Global Search across all trackers.
 */
@Entity(tableName = "search_items")
data class SearchItemEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Int = 0,
    val itemId: String,
    val trackerType: String, // TASKS, EXPENSES, HABITS, GOALS, NOTES
    val title: String,
    val subtitle: String,
    val updatedAtEpochMs: Long,
)

@Fts4(contentEntity = SearchItemEntity::class)
@Entity(tableName = "search_items_fts")
data class SearchItemFts(
    val title: String,
    val subtitle: String,
    val trackerType: String,
)
