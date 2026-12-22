package com.universaltracker.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.universaltracker.core.database.entity.BudgetEntity
import com.universaltracker.core.database.entity.CategoryEntity
import com.universaltracker.core.database.entity.CustomTrackerEntity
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

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY isCompleted ASC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE isDeleted = 0 AND dueDateEpochDay = :epochDay ORDER BY isCompleted ASC")
    fun observeForDay(epochDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM subtasks WHERE isDeleted = 0 ORDER BY sortOrder ASC")
    fun observeAllSubtasks(): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId AND isDeleted = 0 ORDER BY sortOrder ASC")
    fun observeSubtasks(taskId: String): Flow<List<SubtaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tasks: List<TaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubtask(subtask: SubtaskEntity)

    @Query("UPDATE subtasks SET isCompleted = :completed, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun setSubtaskCompleted(id: String, completed: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE subtasks SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDeleteSubtask(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET isCompleted = :completed, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM tasks WHERE updatedAtEpochMs > :sinceEpochMs")
    suspend fun getChangesSince(sinceEpochMs: Long): List<TaskEntity>

    @Query("DELETE FROM subtasks")
    suspend fun clearSubtasks()

    @Query("DELETE FROM tasks")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY dateEpochDay DESC, updatedAtEpochMs DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    fun observeTransaction(id: String): Flow<TransactionEntity?>

    @Query("SELECT * FROM budgets WHERE isDeleted = 0 AND yearMonth = :yearMonth ORDER BY categoryName ASC")
    fun observeBudgets(yearMonth: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE isDeleted = 0 ORDER BY yearMonth DESC, categoryName ASC")
    fun observeAllBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM categories WHERE isDeleted = 0 ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(txs: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("UPDATE transactions SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDeleteTransaction(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE budgets SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDeleteBudget(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE categories SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDeleteCategory(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countTransactions(): Int
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isDeleted = 0 ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HabitEntity?>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HabitEntity?

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    fun observeAllLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun observeLogsForHabit(habitId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay LIMIT 1")
    suspend fun getLogForDay(habitId: String, epochDay: Long): HabitLogEntity?

    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(habits: List<HabitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)

    @Query("UPDATE habits SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM habit_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM habits")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun count(): Int
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isDeleted = 0 ORDER BY isCompleted ASC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<GoalEntity?>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): GoalEntity?

    @Query("SELECT * FROM goal_progress WHERE isDeleted = 0 ORDER BY timestampEpochMs DESC")
    fun observeAllProgress(): Flow<List<GoalProgressEntity>>

    @Query("SELECT * FROM goal_progress WHERE goalId = :goalId AND isDeleted = 0 ORDER BY timestampEpochMs DESC")
    fun observeProgress(goalId: String): Flow<List<GoalProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(goals: List<GoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entry: GoalProgressEntity)

    @Query("UPDATE goals SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM goal_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM goals")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun count(): Int
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY isPinned DESC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notes: List<NoteEntity>)

    @Query("UPDATE notes SET isDeleted = 1, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM notes")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int
}

@Dao
interface CustomTrackerDao {
    @Query("SELECT * FROM custom_trackers ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomTrackerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tracker: CustomTrackerEntity)

    @Update
    suspend fun update(tracker: CustomTrackerEntity)

    @Query("DELETE FROM custom_trackers")
    suspend fun clearAll()
}

@Dao
interface SearchDao {
    @Query(
        """
        SELECT s.* FROM search_items s
        JOIN search_items_fts fts ON s.rowId = fts.rowid
        WHERE search_items_fts MATCH :ftsQuery
        ORDER BY s.updatedAtEpochMs DESC
        LIMIT 50
        """,
    )
    fun search(ftsQuery: String): Flow<List<SearchItemEntity>>

    @Query("SELECT * FROM search_items ORDER BY updatedAtEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<SearchItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SearchItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SearchItemEntity>)

    @Query("DELETE FROM search_items WHERE itemId = :itemId AND trackerType = :trackerType")
    suspend fun deleteItem(itemId: String, trackerType: String)

    @Query("DELETE FROM search_items")
    suspend fun clearAll()
}
