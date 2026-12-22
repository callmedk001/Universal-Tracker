package com.universaltracker.core.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.universaltracker.core.database.dao.ExpenseDao
import com.universaltracker.core.database.dao.GoalDao
import com.universaltracker.core.database.dao.HabitDao
import com.universaltracker.core.database.dao.NoteDao
import com.universaltracker.core.database.dao.TaskDao
import com.universaltracker.core.database.repository.TrackerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Storage Access Framework (SAF) backup manager for user-selected external storage.
 * Writes an organized profile-isolated directory:
 * - profile.json, manifest.json, settings.json
 * - data/ (tasks, subtasks, expenses, categories, budgets, habits, habit_history, goals, goal_history, notes .csv)
 * - backup/universal_tracker_backup.json (and optional .utbak)
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskDao: TaskDao,
    private val expenseDao: ExpenseDao,
    private val habitDao: HabitDao,
    private val goalDao: GoalDao,
    private val noteDao: NoteDao,
    private val repository: TrackerRepository,
) {
    private val writeMutex = Mutex()

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getSavedFolderUri(): Uri? =
        prefs.getString(KEY_TREE_URI, null)?.let(Uri::parse)

    fun hasValidFolderAccess(): Boolean {
        val uri = getSavedFolderUri() ?: return false
        val persisted = context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isWritePermission && it.isReadPermission
        }
        if (!persisted) return false
        val dir = DocumentFile.fromTreeUri(context, uri)
        return dir != null && dir.exists() && dir.canWrite()
    }

    fun persistFolderPermission(treeUri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(treeUri, flags)
        prefs.edit().putString(KEY_TREE_URI, treeUri.toString()).apply()
    }

    fun getLastBackupTimestamp(): Long = prefs.getLong(KEY_LAST_BACKUP_MS, 0L)

    fun isPendingBackup(): Boolean = prefs.getBoolean(KEY_PENDING_BACKUP, false)

    fun markPendingBackup(pending: Boolean) {
        prefs.edit().putBoolean(KEY_PENDING_BACKUP, pending).apply()
    }

    fun clearBackupPrefs() {
        prefs.edit().clear().apply()
    }

    /** Checks whether the selected folder (or profile subdir) already contains a backup JSON file. */
    suspend fun detectExistingBackupUri(folderUri: Uri, profileId: String): Uri? = withContext(Dispatchers.IO) {
        val root = DocumentFile.fromTreeUri(context, folderUri) ?: return@withContext null
        val profileDir = findAccountDir(root, profileId, createIfMissing = false)
        profileDir?.findFile("backup")?.findFile(BackupPayload.JSON_FILE_NAME)?.uri
            ?: root.findFile("backup")?.findFile(BackupPayload.JSON_FILE_NAME)?.uri
            ?: root.findFile(BackupPayload.JSON_FILE_NAME)?.uri
    }

    suspend fun buildPayload(
        profile: ProfileSnapshot? = null,
        settings: SettingsSnapshot? = null,
    ): BackupPayload = withContext(Dispatchers.IO) {
        BackupPayload(
            profile = profile,
            settings = settings,
            tasks = taskDao.observeAll().first().map { it.toBackupDto() },
            subtasks = taskDao.observeAllSubtasks().first().map { it.toBackupDto() },
            transactions = expenseDao.observeAllTransactions().first().map { it.toBackupDto() },
            budgets = expenseDao.observeAllBudgets().first().map { it.toBackupDto() },
            categories = expenseDao.observeCategories().first().map { it.toBackupDto() },
            habits = habitDao.observeAll().first().map { it.toBackupDto() },
            habitLogs = habitDao.observeAllLogs().first().map { it.toBackupDto() },
            goals = goalDao.observeAll().first().map { it.toBackupDto() },
            goalProgress = goalDao.observeAllProgress().first().map { it.toBackupDto() },
            notes = noteDao.observeAll().first().map { it.toBackupDto() },
        )
    }

    suspend fun exportAllToFolder(
        folderUri: Uri? = getSavedFolderUri(),
        profile: ProfileSnapshot? = null,
        settings: SettingsSnapshot? = null,
        passphrase: String? = null,
    ): BackupResult = writeMutex.withLock {
        withContext(Dispatchers.IO) {
            val targetUri = folderUri
                ?: return@withContext BackupResult.Failure("No storage folder selected.")
            runCatching {
                val root = DocumentFile.fromTreeUri(context, targetUri)
                    ?: error("Unable to access selected storage folder.")
                if (!root.canWrite()) error("Write permission was revoked for the selected folder.")

                val safeProfileId = sanitizeId(profile?.profileId ?: "local_default")
                val accountDir = findAccountDir(root, safeProfileId, createIfMissing = true)
                    ?: error("Could not create profile directory in selected folder.")
                val dataDir = ensureSubdir(accountDir, "data")
                val backupDir = ensureSubdir(accountDir, "backup")

                val payload = buildPayload(profile, settings)
                val manifest = BackupManifest(
                    profileId = safeProfileId,
                    taskCount = payload.tasks.size,
                    transactionCount = payload.transactions.size,
                    habitCount = payload.habits.size,
                    goalCount = payload.goals.size,
                    noteCount = payload.notes.size,
                )

                val written = mutableListOf<String>()

                if (profile != null) {
                    writeAtomic(accountDir, "profile.json", "application/json", json.encodeToString(profile).toByteArray(Charsets.UTF_8))
                    written += "profile.json"
                }
                if (settings != null) {
                    writeAtomic(accountDir, "settings.json", "application/json", json.encodeToString(settings).toByteArray(Charsets.UTF_8))
                    written += "settings.json"
                }
                writeAtomic(accountDir, "manifest.json", "application/json", json.encodeToString(manifest).toByteArray(Charsets.UTF_8))
                written += "manifest.json"

                val csvExports = mapOf(
                    "tasks.csv" to CsvExporter.tasksCsv(payload.tasks),
                    "subtasks.csv" to CsvExporter.subtasksCsv(payload.subtasks),
                    "expenses.csv" to CsvExporter.expensesCsv(payload.transactions),
                    "categories.csv" to CsvExporter.categoriesCsv(payload.categories),
                    "budgets.csv" to CsvExporter.budgetsCsv(payload.budgets),
                    "habits.csv" to CsvExporter.habitsCsv(payload.habits),
                    "habit_history.csv" to CsvExporter.habitHistoryCsv(payload.habitLogs),
                    "goals.csv" to CsvExporter.goalsCsv(payload.goals),
                    "goal_history.csv" to CsvExporter.goalHistoryCsv(payload.goalProgress),
                    "notes.csv" to CsvExporter.notesCsv(payload.notes),
                )
                csvExports.forEach { (fileName, content) ->
                    writeAtomic(dataDir, fileName, "text/csv", content.toByteArray(Charsets.UTF_8))
                    written += "data/$fileName"
                }

                val jsonBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
                writeAtomic(backupDir, BackupPayload.JSON_FILE_NAME, "application/json", jsonBytes)
                written += "backup/${BackupPayload.JSON_FILE_NAME}"

                if (!passphrase.isNullOrBlank()) {
                    val encrypted = BackupCrypto.encrypt(jsonBytes, passphrase)
                    writeAtomic(backupDir, BackupPayload.ENCRYPTED_FILE_NAME, "application/octet-stream", encrypted)
                    written += "backup/${BackupPayload.ENCRYPTED_FILE_NAME}"
                }

                val now = System.currentTimeMillis()
                prefs.edit()
                    .putLong(KEY_LAST_BACKUP_MS, now)
                    .putBoolean(KEY_PENDING_BACKUP, false)
                    .apply()
                BackupResult.Success(filesWritten = written, timestampEpochMs = now)
            }.getOrElse { ex ->
                markPendingBackup(true)
                BackupResult.Failure(ex.message ?: "Backup failed", ex)
            }
        }
    }

    suspend fun restoreFromUri(
        fileUri: Uri,
        passphrase: String? = null,
    ): RestoreResult = writeMutex.withLock {
        withContext(Dispatchers.IO) {
            runCatching {
                val rawBytes = context.contentResolver.openInputStream(fileUri)?.use { it.readBytes() }
                    ?: error("Could not open selected backup file.")

                val isEncrypted = rawBytes.size >= 5 &&
                    rawBytes.copyOfRange(0, 5).contentEquals("UTBAK".toByteArray(Charsets.US_ASCII))
                val jsonBytes = if (isEncrypted) {
                    require(!passphrase.isNullOrBlank()) { "Passphrase / Recovery Key is required for encrypted backups." }
                    BackupCrypto.decrypt(rawBytes, passphrase)
                } else {
                    rawBytes
                }

                val payload = json.decodeFromString<BackupPayload>(jsonBytes.toString(Charsets.UTF_8))
                payload.tasks.forEach { repository.saveTask(it.toEntity()) }
                payload.subtasks.forEach { repository.saveSubtask(it.toEntity()) }
                payload.transactions.forEach { repository.saveTransaction(it.toEntity()) }
                expenseDao.upsertBudgets(payload.budgets.map { it.toEntity() })
                expenseDao.upsertCategories(payload.categories.map { it.toEntity() })
                payload.habits.forEach { repository.saveHabit(it.toEntity()) }
                payload.habitLogs.forEach { habitDao.upsertLog(it.toEntity()) }
                payload.goals.forEach { repository.saveGoal(it.toEntity()) }
                payload.goalProgress.forEach { goalDao.upsertProgress(it.toEntity()) }
                payload.notes.forEach { repository.saveNote(it.toEntity()) }

                val total = payload.tasks.size + payload.transactions.size + payload.budgets.size +
                    payload.categories.size + payload.habits.size + payload.goals.size + payload.notes.size
                RestoreResult.Success(recordCount = total, schemaVersion = payload.schemaVersion)
            }.getOrElse { ex ->
                RestoreResult.Failure(ex.message ?: "Restore failed", ex)
            }
        }
    }

    private fun findAccountDir(root: DocumentFile, profileId: String, createIfMissing: Boolean): DocumentFile? {
        val base = root.findFile("UniversalTracker")
            ?: if (createIfMissing) root.createDirectory("UniversalTracker") else null
        return base?.let { utDir ->
            utDir.findFile(profileId) ?: if (createIfMissing) utDir.createDirectory(profileId) else null
        }
    }

    private fun ensureSubdir(parent: DocumentFile, name: String): DocumentFile =
        parent.findFile(name) ?: parent.createDirectory(name)
            ?: error("Could not create directory $name")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "local_default" }

    private fun writeAtomic(dir: DocumentFile, fileName: String, mimeType: String, bytes: ByteArray) {
        val tmpName = "$fileName.tmp"
        dir.findFile(tmpName)?.delete()
        val tmpFile = dir.createFile(mimeType, tmpName)
            ?: error("Could not create temporary file $tmpName")

        context.contentResolver.openOutputStream(tmpFile.uri, "wt")?.use { out ->
            out.write(bytes)
            out.flush()
        } ?: error("Could not write to temporary file $tmpName")

        if (tmpFile.length() != bytes.size.toLong()) {
            tmpFile.delete()
            error("Verification failed for $fileName (size mismatch).")
        }

        dir.findFile(fileName)?.delete()
        val renamed = tmpFile.renameTo(fileName)
        if (!renamed) {
            val finalFile = dir.createFile(mimeType, fileName)
                ?: error("Could not create final file $fileName")
            context.contentResolver.openOutputStream(finalFile.uri, "wt")?.use { out ->
                out.write(bytes)
                out.flush()
            }
            tmpFile.delete()
        }
    }

    fun scheduleDailyAutoBackup() {
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ut_daily_auto_backup",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    companion object {
        private const val PREFS_NAME = "ut_backup_prefs"
        private const val KEY_TREE_URI = "saf_tree_uri"
        private const val KEY_LAST_BACKUP_MS = "last_backup_ms"
        private const val KEY_PENDING_BACKUP = "pending_backup"
    }
}

class AutoBackupWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}
