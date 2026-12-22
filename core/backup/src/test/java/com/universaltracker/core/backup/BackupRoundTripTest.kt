package com.universaltracker.core.backup

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRoundTripTest {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun samplePayload() = BackupPayload(
        schemaVersion = 1,
        exportedAtEpochMs = 1_700_000_000_000L,
        appVersion = "1.0.0",
        tasks = listOf(
            TaskBackupDto("t1", "Buy milk, \"organic\"", "Personal", "High", 20440L, "8:00 AM", "Daily", false, false, 100L),
            TaskBackupDto("t2", "Deleted task", "Personal", "Low", null, "Optional", "Never", true, true, 101L),
        ),
        transactions = listOf(
            TransactionBackupDto("e1", "Lunch", "Food", "UPI", 15050L, false, 20440L, "College, canteen", false, 102L),
            TransactionBackupDto("e2", "Stipend", "Income", "Bank", 500000L, true, 20438L, "", false, 103L),
        ),
        habits = listOf(
            HabitBackupDto("h1", "Drink water", "count", 8, "glasses", "Every day", "9:00 AM", 28, false, 104L),
        ),
        goals = listOf(
            GoalBackupDto("g1", "Save ₹50,000", "Personal", 5_000_000L, 3_200_000L, "₹", 20500L, false, false, 105L),
        ),
        notes = listOf(
            NoteBackupDto("n1", "App ideas", "Line 1\nLine 2", "YELLOW", true, false, false, 106L),
        ),
    )

    @Test
    fun jsonRoundTripPreservesAllRecords() {
        val original = samplePayload()
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<BackupPayload>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun encryptedArchiveRoundTripRestoresExactPayload() {
        val originalJson = json.encodeToString(samplePayload()).toByteArray(Charsets.UTF_8)
        val passphrase = "ABCD-EFGH-JKLM-NPQR-STUV-WXYZ"

        val archive = BackupCrypto.encrypt(originalJson, passphrase)
        val decrypted = BackupCrypto.decrypt(archive, passphrase)

        assertEquals(originalJson.toString(Charsets.UTF_8), decrypted.toString(Charsets.UTF_8))
    }

    @Test(expected = Exception::class)
    fun encryptedArchiveRejectsWrongPassphrase() {
        val originalJson = json.encodeToString(samplePayload()).toByteArray(Charsets.UTF_8)
        val archive = BackupCrypto.encrypt(originalJson, "CORRECT-KEY-1234-5678")
        BackupCrypto.decrypt(archive, "WRONG-KEY-9999-0000")
    }

    @Test
    fun csvExporterEscapesQuotesCommasAndSkipsDeletedRows() {
        val payload = samplePayload()
        val tasksCsv = CsvExporter.tasksCsv(payload.tasks)
        assertTrue(tasksCsv.contains("\"Buy milk, \"\"organic\"\"\""))
        assertFalse(tasksCsv.contains("Deleted task"))

        val expensesCsv = CsvExporter.expensesCsv(payload.transactions)
        assertTrue(expensesCsv.contains("EXPENSE"))
        assertTrue(expensesCsv.contains("INCOME"))
        assertTrue(expensesCsv.contains("\"College, canteen\""))

        val notesCsv = CsvExporter.notesCsv(payload.notes)
        assertTrue(notesCsv.contains("\"Line 1\nLine 2\""))
    }
}
