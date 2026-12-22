package com.universaltracker.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.universaltracker.core.database.dao.CustomTrackerDao
import com.universaltracker.core.database.dao.ExpenseDao
import com.universaltracker.core.database.dao.GoalDao
import com.universaltracker.core.database.dao.HabitDao
import com.universaltracker.core.database.dao.NoteDao
import com.universaltracker.core.database.dao.SearchDao
import com.universaltracker.core.database.dao.TaskDao
import com.universaltracker.core.database.entity.BudgetEntity
import com.universaltracker.core.database.entity.CategoryEntity
import com.universaltracker.core.database.entity.CustomTrackerEntity
import com.universaltracker.core.database.entity.GoalEntity
import com.universaltracker.core.database.entity.GoalProgressEntity
import com.universaltracker.core.database.entity.HabitEntity
import com.universaltracker.core.database.entity.HabitLogEntity
import com.universaltracker.core.database.entity.NoteEntity
import com.universaltracker.core.database.entity.SearchItemEntity
import com.universaltracker.core.database.entity.SearchItemFts
import com.universaltracker.core.database.entity.SubtaskEntity
import com.universaltracker.core.database.entity.TaskEntity
import com.universaltracker.core.database.entity.TransactionEntity

/**
 * Core Room SQLite database for Universal Tracker.
 * `exportSchema = true` + `room.schemaLocation` in Gradle enables safe `@AutoMigration`
 * upgrades in future releases without wiping user data.
 */
@Database(
    entities = [
        TaskEntity::class,
        SubtaskEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        CategoryEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        GoalEntity::class,
        GoalProgressEntity::class,
        NoteEntity::class,
        CustomTrackerEntity::class,
        SearchItemEntity::class,
        SearchItemFts::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class UniversalTrackerDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun habitDao(): HabitDao
    abstract fun goalDao(): GoalDao
    abstract fun noteDao(): NoteDao
    abstract fun customTrackerDao(): CustomTrackerDao
    abstract fun searchDao(): SearchDao

    companion object {
        const val DATABASE_NAME = "universal_tracker.db"
    }
}
