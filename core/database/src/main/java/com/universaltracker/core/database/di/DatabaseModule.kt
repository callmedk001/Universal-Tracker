package com.universaltracker.core.database.di

import android.content.Context
import androidx.room.Room
import com.universaltracker.core.database.UniversalTrackerDatabase
import com.universaltracker.core.database.dao.CustomTrackerDao
import com.universaltracker.core.database.dao.ExpenseDao
import com.universaltracker.core.database.dao.GoalDao
import com.universaltracker.core.database.dao.HabitDao
import com.universaltracker.core.database.dao.NoteDao
import com.universaltracker.core.database.dao.SearchDao
import com.universaltracker.core.database.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): UniversalTrackerDatabase {
        return Room.databaseBuilder(
            context,
            UniversalTrackerDatabase::class.java,
            UniversalTrackerDatabase.DATABASE_NAME,
        ).build()
    }

    @Provides fun provideTaskDao(db: UniversalTrackerDatabase): TaskDao = db.taskDao()
    @Provides fun provideExpenseDao(db: UniversalTrackerDatabase): ExpenseDao = db.expenseDao()
    @Provides fun provideHabitDao(db: UniversalTrackerDatabase): HabitDao = db.habitDao()
    @Provides fun provideGoalDao(db: UniversalTrackerDatabase): GoalDao = db.goalDao()
    @Provides fun provideNoteDao(db: UniversalTrackerDatabase): NoteDao = db.noteDao()
    @Provides fun provideCustomTrackerDao(db: UniversalTrackerDatabase): CustomTrackerDao = db.customTrackerDao()
    @Provides fun provideSearchDao(db: UniversalTrackerDatabase): SearchDao = db.searchDao()
}
