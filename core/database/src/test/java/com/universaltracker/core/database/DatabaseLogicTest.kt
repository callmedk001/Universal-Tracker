package com.universaltracker.core.database

import com.universaltracker.core.database.notifications.NotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class DatabaseLogicTest {

    @Test
    fun quietHoursBlocks10PmTo7Am() {
        assertFalse(NotificationHelper.isQuietHours(LocalTime.of(21, 59)))
        assertTrue(NotificationHelper.isQuietHours(LocalTime.of(22, 0)))
        assertTrue(NotificationHelper.isQuietHours(LocalTime.of(23, 30)))
        assertTrue(NotificationHelper.isQuietHours(LocalTime.of(0, 0)))
        assertTrue(NotificationHelper.isQuietHours(LocalTime.of(6, 59)))
        assertFalse(NotificationHelper.isQuietHours(LocalTime.of(7, 0)))
        assertFalse(NotificationHelper.isQuietHours(LocalTime.of(14, 15)))
    }

    @Test
    fun minorUnitBudgetMathAvoidsFloatingPointErrors() {
        val limitMinor = 500000L // ₹5,000.00
        val spentItems = listOf(15050L, 4000L, 19500L) // ₹150.50 + ₹40.00 + ₹195.00
        val totalSpent = spentItems.sum()
        val remaining = limitMinor - totalSpent
        assertEquals(38550L, totalSpent)
        assertEquals(461450L, remaining)
    }

    @Test
    fun consecutiveStreakCalculation() {
        val completedDays = setOf(10L, 11L, 12L, 14L, 15L, 16L, 17L, 18L)
        val today = 18L
        var streak = 0
        var cursor = today
        while (cursor in completedDays) {
            streak++
            cursor--
        }
        assertEquals(5, streak)
    }
}
