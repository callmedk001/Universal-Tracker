package com.universaltracker.core.ui.data

import androidx.compose.runtime.Immutable

@Immutable
data class MockTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val listName: String,
    val priority: String,
    val dueDate: String,
    val reminder: String,
    val repeat: String,
    val isCompleted: Boolean,
    val dueDateEpochDay: Long? = null,
    val subtasks: List<MockSubtask> = emptyList(),
)

@Immutable
data class MockSubtask(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
)

@Immutable
data class MockTransaction(
    val id: String,
    val title: String,
    val category: String,
    val paymentMethod: String,
    val amountMinor: Long,
    val isIncome: Boolean,
    val date: String,
    val dateEpochDay: Long = 0L,
    val note: String = "",
)

@Immutable
data class MockBudget(
    val id: String,
    val category: String,
    val spentRupees: Double,
    val limitRupees: Double,
)

@Immutable
data class MockCategory(
    val id: String,
    val name: String,
    val transactionCount: Int,
    val isIncome: Boolean = false,
)

@Immutable
data class MockHabit(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String, // "check", "count", "duration"
    val currentValue: Int,
    val targetValue: Int,
    val unit: String,
    val frequency: String = "Every day",
    val reminderTimeLabel: String = "Optional",
    val streakDays: Int,
    val longestStreakDays: Int,
    val isCompletedToday: Boolean,
    val completedEpochDays: Set<Long> = emptySet(),
)

@Immutable
data class MockGoalProgress(
    val id: String,
    val label: String,
    val date: String,
    val deltaText: String,
)

@Immutable
data class MockGoal(
    val id: String,
    val title: String,
    val progressLabel: String,
    val progressFraction: Float,
    val targetDate: String,
    val category: String,
    val savedAmountText: String,
    val remainingText: String,
    val targetValueMinor: Long = 0L,
    val currentValueMinor: Long = 0L,
    val unitLabel: String = "₹",
    val isCompleted: Boolean = false,
    val history: List<MockGoalProgress> = emptyList(),
)

enum class NoteCardTone { YELLOW, LAVENDER, MINT, BLUSH }

@Immutable
data class MockNote(
    val id: String,
    val title: String,
    val preview: String,
    val date: String,
    val tone: NoteCardTone,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val checklist: List<MockSubtask> = emptyList(),
)

@Immutable
data class SearchResultUi(
    val id: String,
    val trackerType: String, // TASKS, EXPENSES, HABITS, GOALS, NOTES
    val title: String,
    val subtitle: String,
)

@Immutable
data class CalendarEventUi(
    val id: String,
    val trackerType: String, // Task, Habit, Goal
    val title: String,
    val timeLabel: String,
    val epochDay: Long,
)

@Immutable
data class CategorySliceUi(
    val label: String,
    val amountMinor: Long,
    val percentage: Int,
)

@Immutable
data class DashboardStatsUi(
    val tasksDone: Int = 0,
    val tasksTotal: Int = 0,
    val spentTodayMinor: Long = 0L,
    val habitsDoneToday: Int = 0,
    val habitsTotal: Int = 0,
    val activeGoalsCount: Int = 0,
    val notesCount: Int = 0,
)

@Immutable
data class InsightsStatsUi(
    val taskCompletionPercent: Int = 0,
    val tasksDone: Int = 0,
    val tasksTotal: Int = 0,
    val totalSpendingMinor: Long = 0L,
    val dailySpendingBars: List<Float> = List(7) { 0f },
    val habitConsistencyPercent: Int = 0,
    val goalsInProgress: Int = 0,
)

/**
 * Production data starts empty. These empty collections prevent any static/demo
 * sample records from ever appearing in a normal user account.
 */
object MockData {
    val tasks: List<MockTask> = emptyList()
    val transactions: List<MockTransaction> = emptyList()
    val budgets: List<MockBudget> = emptyList()
    val categories: List<MockCategory> = emptyList()
    val habits: List<MockHabit> = emptyList()
    val goals: List<MockGoal> = emptyList()
    val notes: List<MockNote> = emptyList()
}
