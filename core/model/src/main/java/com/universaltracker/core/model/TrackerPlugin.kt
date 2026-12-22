package com.universaltracker.core.model

import kotlinx.coroutines.flow.Flow

/**
 * Built-in and extensible tracker types.
 * New trackers can be added as separate Gradle feature modules without modifying existing ones.
 */
enum class TrackerType(val id: String, val displayName: String) {
    TASKS("tasks", "Tasks"),
    EXPENSES("expenses", "Expenses"),
    HABITS("habits", "Habits"),
    GOALS("goals", "Goals"),
    NOTES("notes", "Notes"),
    CUSTOM("custom", "Custom"),
}

/**
 * Summary card data rendered on the Home Dashboard and All Trackers screen.
 */
data class TrackerSummary(
    val type: TrackerType,
    val title: String,
    val headlineValue: String,
    val subtitle: String,
    val progressFraction: Float? = null,
)

/**
 * Unified search result for Global Search across all trackers.
 */
data class GlobalSearchResult(
    val id: String,
    val trackerType: TrackerType,
    val title: String,
    val subtitle: String,
    val updatedAtEpochMs: Long,
)

/**
 * Unified calendar event item for the Calendar screen.
 */
data class CalendarEventItem(
    val id: String,
    val trackerType: TrackerType,
    val title: String,
    val timeLabel: String,
    val dateEpochDay: Long,
    val isCompleted: Boolean = false,
)

/**
 * Plugin contract implemented by every tracker feature module and bound via Hilt @IntoSet.
 * Adding a new tracker in a future version only requires implementing this interface.
 */
interface TrackerPlugin {
    val type: TrackerType
    val route: String
    val defaultEnabled: Boolean get() = true

    fun observeSummary(): Flow<TrackerSummary>
    fun search(query: String): Flow<List<GlobalSearchResult>>
    fun observeEventsForDay(epochDay: Long): Flow<List<CalendarEventItem>>
}
