package com.universaltracker.core.database.repository

import com.universaltracker.core.database.dao.CustomTrackerDao
import com.universaltracker.core.database.dao.ExpenseDao
import com.universaltracker.core.database.dao.GoalDao
import com.universaltracker.core.database.dao.HabitDao
import com.universaltracker.core.database.dao.NoteDao
import com.universaltracker.core.database.dao.SearchDao
import com.universaltracker.core.database.dao.TaskDao
import com.universaltracker.core.database.entity.BudgetEntity
import com.universaltracker.core.database.entity.CategoryEntity
import com.universaltracker.core.database.entity.GoalEntity
import com.universaltracker.core.database.entity.GoalProgressEntity
import com.universaltracker.core.database.entity.HabitEntity
import com.universaltracker.core.database.entity.HabitLogEntity
import com.universaltracker.core.database.entity.NoteEntity
import com.universaltracker.core.database.entity.SearchItemEntity
import com.universaltracker.core.database.entity.SubtaskEntity
import com.universaltracker.core.database.entity.TaskEntity
import com.universaltracker.core.database.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for all Universal Tracker local data (Room SQLite + FTS4).
 * Production accounts start completely empty (0 tasks, ₹0 expenses, 0 habits, 0 goals, 0 notes).
 */
@Singleton
class TrackerRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val expenseDao: ExpenseDao,
    private val habitDao: HabitDao,
    private val goalDao: GoalDao,
    private val noteDao: NoteDao,
    private val customTrackerDao: CustomTrackerDao,
    private val searchDao: SearchDao,
) {
    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()
    val allSubtasks: Flow<List<SubtaskEntity>> = taskDao.observeAllSubtasks()
    val transactions: Flow<List<TransactionEntity>> = expenseDao.observeAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = expenseDao.observeAllBudgets()
    val categories: Flow<List<CategoryEntity>> = expenseDao.observeCategories()
    val habits: Flow<List<HabitEntity>> = habitDao.observeAll()
    val allHabitLogs: Flow<List<HabitLogEntity>> = habitDao.observeAllLogs()
    val goals: Flow<List<GoalEntity>> = goalDao.observeAll()
    val allGoalProgress: Flow<List<GoalProgressEntity>> = goalDao.observeAllProgress()
    val notes: Flow<List<NoteEntity>> = noteDao.observeAll()

    fun observeBudgets(yearMonth: String): Flow<List<BudgetEntity>> =
        expenseDao.observeBudgets(yearMonth)

    fun observeGoalProgress(goalId: String): Flow<List<GoalProgressEntity>> =
        goalDao.observeProgress(goalId)

    fun observeHabitLogs(habitId: String): Flow<List<HabitLogEntity>> =
        habitDao.observeLogsForHabit(habitId)

    fun observeSubtasks(taskId: String): Flow<List<SubtaskEntity>> =
        taskDao.observeSubtasks(taskId)

    fun searchGlobal(rawQuery: String): Flow<List<SearchItemEntity>> {
        val sanitized = rawQuery.trim()
            .replace("\"", "")
            .replace("*", "")
            .replace("'", "")
        return if (sanitized.isEmpty()) {
            searchDao.observeRecent()
        } else {
            searchDao.search("$sanitized*")
        }
    }

    // ---- TASKS & SUBTASKS ----

    suspend fun saveTask(task: TaskEntity) {
        val updated = task.copy(updatedAtEpochMs = System.currentTimeMillis())
        taskDao.upsert(updated)
        searchDao.deleteItem(updated.id, "TASKS")
        if (!updated.isDeleted) {
            searchDao.upsert(
                SearchItemEntity(
                    itemId = updated.id,
                    trackerType = "TASKS",
                    title = updated.title,
                    subtitle = "${updated.listName} · ${updated.priority}",
                    updatedAtEpochMs = updated.updatedAtEpochMs,
                ),
            )
        }
    }

    suspend fun setTaskCompleted(taskId: String, completed: Boolean) {
        val existing = taskDao.getById(taskId) ?: return
        taskDao.setCompleted(taskId, completed)
        // Auto-generate next occurrence for recurring tasks when marked complete
        if (completed && existing.repeatRule != "Never" && existing.dueDateEpochDay != null) {
            val baseDate = LocalDate.ofEpochDay(existing.dueDateEpochDay)
            val nextDate = when (existing.repeatRule) {
                "Daily" -> baseDate.plusDays(1)
                "Weekly" -> baseDate.plusWeeks(1)
                "Monthly" -> baseDate.plusMonths(1)
                "Yearly" -> baseDate.plusYears(1)
                else -> null
            }
            if (nextDate != null) {
                saveTask(
                    existing.copy(
                        id = java.util.UUID.randomUUID().toString(),
                        dueDateEpochDay = nextDate.toEpochDay(),
                        isCompleted = false,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    suspend fun updateTaskSchedule(
        taskId: String,
        dueDateEpochDay: Long?,
        updateDue: Boolean = false,
        reminderTimeLabel: String? = null,
        reminderEpochMs: Long? = null,
        repeatRule: String? = null,
    ) {
        val existing = taskDao.getById(taskId) ?: return
        saveTask(
            existing.copy(
                dueDateEpochDay = if (updateDue) dueDateEpochDay else existing.dueDateEpochDay,
                reminderTimeLabel = reminderTimeLabel ?: existing.reminderTimeLabel,
                reminderEpochMs = reminderEpochMs ?: existing.reminderEpochMs,
                repeatRule = repeatRule ?: existing.repeatRule,
            ),
        )
    }

    suspend fun deleteTask(taskId: String) {
        taskDao.softDelete(taskId)
        searchDao.deleteItem(taskId, "TASKS")
    }

    suspend fun saveSubtask(subtask: SubtaskEntity) {
        taskDao.upsertSubtask(subtask.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun setSubtaskCompleted(subtaskId: String, completed: Boolean) {
        taskDao.setSubtaskCompleted(subtaskId, completed)
    }

    suspend fun deleteSubtask(subtaskId: String) {
        taskDao.softDeleteSubtask(subtaskId)
    }

    // ---- EXPENSES, INCOME, BUDGETS, CATEGORIES ----

    suspend fun saveTransaction(tx: TransactionEntity) {
        val updated = tx.copy(updatedAtEpochMs = System.currentTimeMillis())
        expenseDao.upsertTransaction(updated)
        searchDao.deleteItem(updated.id, "EXPENSES")
        if (!updated.isDeleted) {
            searchDao.upsert(
                SearchItemEntity(
                    itemId = updated.id,
                    trackerType = "EXPENSES",
                    title = updated.title,
                    subtitle = "${updated.categoryName} · ${updated.paymentMethod}",
                    updatedAtEpochMs = updated.updatedAtEpochMs,
                ),
            )
        }
    }

    suspend fun deleteTransaction(txId: String) {
        expenseDao.softDeleteTransaction(txId)
        searchDao.deleteItem(txId, "EXPENSES")
    }

    suspend fun saveBudget(budget: BudgetEntity) {
        expenseDao.upsertBudget(budget.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteBudget(budgetId: String) {
        expenseDao.softDeleteBudget(budgetId)
    }

    suspend fun saveCategory(category: CategoryEntity) {
        expenseDao.upsertCategory(category.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteCategory(categoryId: String) {
        expenseDao.softDeleteCategory(categoryId)
    }

    // ---- HABITS & LOGS ----

    suspend fun saveHabit(habit: HabitEntity) {
        val updated = habit.copy(updatedAtEpochMs = System.currentTimeMillis())
        habitDao.upsert(updated)
        searchDao.deleteItem(updated.id, "HABITS")
        if (!updated.isDeleted) {
            searchDao.upsert(
                SearchItemEntity(
                    itemId = updated.id,
                    trackerType = "HABITS",
                    title = updated.title,
                    subtitle = "Habit · ${updated.frequency}",
                    updatedAtEpochMs = updated.updatedAtEpochMs,
                ),
            )
        }
    }

    suspend fun deleteHabit(habitId: String) {
        habitDao.softDelete(habitId)
        searchDao.deleteItem(habitId, "HABITS")
    }

    suspend fun toggleHabitForDay(habitId: String, epochDay: Long = LocalDate.now().toEpochDay()) {
        val habit = habitDao.getById(habitId) ?: return
        val existing = habitDao.getLogForDay(habitId, epochDay)
        val newCompleted = !(existing?.isCompleted ?: false)
        val newValue = if (newCompleted) habit.targetValue.coerceAtLeast(1) else 0
        habitDao.upsertLog(
            (existing ?: HabitLogEntity(habitId = habitId, dateEpochDay = epochDay)).copy(
                value = newValue,
                isCompleted = newCompleted,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun adjustHabitCount(
        habitId: String,
        delta: Int,
        epochDay: Long = LocalDate.now().toEpochDay(),
    ) {
        val habit = habitDao.getById(habitId) ?: return
        val existing = habitDao.getLogForDay(habitId, epochDay)
        val target = habit.targetValue.coerceAtLeast(1)
        val newValue = ((existing?.value ?: 0) + delta).coerceAtLeast(0)
        habitDao.upsertLog(
            (existing ?: HabitLogEntity(habitId = habitId, dateEpochDay = epochDay)).copy(
                value = newValue,
                isCompleted = newValue >= target,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    // ---- GOALS & PROGRESS ----

    suspend fun saveGoal(goal: GoalEntity) {
        val isDone = goal.targetValueMinor > 0 && goal.currentValueMinor >= goal.targetValueMinor
        val updated = goal.copy(isCompleted = isDone, updatedAtEpochMs = System.currentTimeMillis())
        goalDao.upsert(updated)
        searchDao.deleteItem(updated.id, "GOALS")
        if (!updated.isDeleted) {
            searchDao.upsert(
                SearchItemEntity(
                    itemId = updated.id,
                    trackerType = "GOALS",
                    title = updated.title,
                    subtitle = "Goal · ${updated.category}",
                    updatedAtEpochMs = updated.updatedAtEpochMs,
                ),
            )
        }
    }

    suspend fun addGoalProgress(goalId: String, deltaMinor: Long, label: String) {
        val goal = goalDao.getById(goalId) ?: return
        val newValue = (goal.currentValueMinor + deltaMinor).coerceAtLeast(0L)
        saveGoal(goal.copy(currentValueMinor = newValue))
        goalDao.upsertProgress(
            GoalProgressEntity(
                goalId = goalId,
                label = label.ifBlank { "Updated progress" },
                deltaMinor = deltaMinor,
                timestampEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteGoal(goalId: String) {
        goalDao.softDelete(goalId)
        searchDao.deleteItem(goalId, "GOALS")
    }

    // ---- NOTES ----

    suspend fun saveNote(note: NoteEntity) {
        val updated = note.copy(updatedAtEpochMs = System.currentTimeMillis())
        noteDao.upsert(updated)
        searchDao.deleteItem(updated.id, "NOTES")
        if (!updated.isDeleted) {
            searchDao.upsert(
                SearchItemEntity(
                    itemId = updated.id,
                    trackerType = "NOTES",
                    title = updated.title.ifBlank { "Untitled note" },
                    subtitle = updated.body.lineSequence().firstOrNull().orEmpty().take(60),
                    updatedAtEpochMs = updated.updatedAtEpochMs,
                ),
            )
        }
    }

    suspend fun toggleNotePinned(noteId: String) {
        val existing = noteDao.getById(noteId) ?: return
        saveNote(existing.copy(isPinned = !existing.isPinned))
    }

    suspend fun toggleNoteArchived(noteId: String) {
        val existing = noteDao.getById(noteId) ?: return
        saveNote(existing.copy(isArchived = !existing.isArchived))
    }

    suspend fun deleteNote(noteId: String) {
        noteDao.softDelete(noteId)
        searchDao.deleteItem(noteId, "NOTES")
    }

    // ---- FULL ACCOUNT / DATA WIPE ----

    suspend fun wipeAllData() {
        searchDao.clearAll()
        taskDao.clearSubtasks()
        taskDao.clearAll()
        expenseDao.clearTransactions()
        expenseDao.clearBudgets()
        expenseDao.clearCategories()
        habitDao.clearLogs()
        habitDao.clearAll()
        goalDao.clearProgress()
        goalDao.clearAll()
        noteDao.clearAll()
        customTrackerDao.clearAll()
    }
}
