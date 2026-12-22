package com.universaltracker.app

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.universaltracker.core.backup.BackupManager
import com.universaltracker.core.backup.BackupResult
import com.universaltracker.core.backup.ProfileSnapshot
import com.universaltracker.core.backup.RestoreResult
import com.universaltracker.core.backup.SettingsSnapshot
import com.universaltracker.core.database.entity.BudgetEntity
import com.universaltracker.core.database.entity.CategoryEntity
import com.universaltracker.core.database.entity.GoalEntity
import com.universaltracker.core.database.entity.HabitEntity
import com.universaltracker.core.database.entity.NoteEntity
import com.universaltracker.core.database.entity.SubtaskEntity
import com.universaltracker.core.database.entity.TaskEntity
import com.universaltracker.core.database.entity.TransactionEntity
import com.universaltracker.core.database.notifications.NotificationHelper
import com.universaltracker.core.database.notifications.ReminderScheduler
import com.universaltracker.core.database.repository.TrackerRepository
import com.universaltracker.core.network.AuthDataSource
import com.universaltracker.core.network.AuthResult
import com.universaltracker.core.network.AuthUser
import com.universaltracker.core.security.BiometricStatus
import com.universaltracker.core.security.PinVerifyResult
import com.universaltracker.core.security.SecurityManager
import com.universaltracker.core.ui.data.CalendarEventUi
import com.universaltracker.core.ui.data.CategorySliceUi
import com.universaltracker.core.ui.data.DashboardStatsUi
import com.universaltracker.core.ui.data.InsightsStatsUi
import com.universaltracker.core.ui.data.MockBudget
import com.universaltracker.core.ui.data.MockCategory
import com.universaltracker.core.ui.data.MockGoal
import com.universaltracker.core.ui.data.MockGoalProgress
import com.universaltracker.core.ui.data.MockHabit
import com.universaltracker.core.ui.data.MockNote
import com.universaltracker.core.ui.data.MockSubtask
import com.universaltracker.core.ui.data.MockTask
import com.universaltracker.core.ui.data.MockTransaction
import com.universaltracker.core.ui.data.NoteCardTone
import com.universaltracker.core.ui.data.SearchResultUi
import com.universaltracker.core.ui.theme.AppAccentColor
import com.universaltracker.core.ui.theme.AppTextSize
import com.universaltracker.core.ui.theme.AppThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val repository: TrackerRepository,
    val preferencesStore: AppPreferencesStore,
    val securityManager: SecurityManager,
    val backupManager: BackupManager,
    private val authDataSource: AuthDataSource,
) : AndroidViewModel(application) {

    private val dateFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
    private val shortDateFmt = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

    val prefs: StateFlow<UserPrefsState> = preferencesStore.state

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _backupFolderLabel = MutableStateFlow(
        backupManager.getSavedFolderUri()?.lastPathSegment ?: "Not selected",
    )
    val backupFolderLabel: StateFlow<String> = _backupFolderLabel.asStateFlow()

    private val _lastBackupLabel = MutableStateFlow(formatBackupTime(backupManager.getLastBackupTimestamp()))
    val lastBackupLabel: StateFlow<String> = _lastBackupLabel.asStateFlow()

    private val _pendingBackup = MutableStateFlow(backupManager.isPendingBackup())
    val pendingBackup: StateFlow<Boolean> = _pendingBackup.asStateFlow()

    private val _isStorageReady = MutableStateFlow(backupManager.hasValidFolderAccess())
    val isStorageReady: StateFlow<Boolean> = _isStorageReady.asStateFlow()

    private val _isStorageInitializing = MutableStateFlow(false)
    val isStorageInitializing: StateFlow<Boolean> = _isStorageInitializing.asStateFlow()

    private val _storageError = MutableStateFlow<String?>(null)
    val storageError: StateFlow<String?> = _storageError.asStateFlow()

    private val _existingBackupUri = MutableStateFlow<Uri?>(null)
    val existingBackupUri: StateFlow<Uri?> = _existingBackupUri.asStateFlow()

    private val _appLockEnabled = MutableStateFlow(securityManager.isAppLockEnabled())
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(securityManager.isBiometricEnabled())
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _hasPin = MutableStateFlow(securityManager.hasPin())
    val hasPinState: StateFlow<Boolean> = _hasPin.asStateFlow()

    /** Session-scoped unlock state survives configuration changes / screen rotation. */
    private val _isLocked = MutableStateFlow(
        (securityManager.isAppLockEnabled() || securityManager.isBiometricEnabled()) && securityManager.hasPin(),
    )
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _biometricPromptInFlight = MutableStateFlow(false)
    val biometricPromptInFlight: StateFlow<Boolean> = _biometricPromptInFlight.asStateFlow()

    // ---- Reactive Room-backed UI models ----

    val tasksUi: StateFlow<List<MockTask>> = combine(
        repository.tasks,
        repository.allSubtasks,
    ) { tasks, subtasks ->
        val grouped = subtasks.groupBy { it.taskId }
        tasks.map { t ->
            val dueLabel = t.dueDateEpochDay?.let { formatEpochDay(it) } ?: "No date"
            MockTask(
                id = t.id,
                title = t.title,
                subtitle = "$dueLabel · ${t.priority}",
                listName = t.listName,
                priority = t.priority,
                dueDate = dueLabel,
                reminder = t.reminderTimeLabel,
                repeat = t.repeatRule,
                isCompleted = t.isCompleted,
                dueDateEpochDay = t.dueDateEpochDay,
                subtasks = grouped[t.id].orEmpty().map {
                    MockSubtask(it.id, it.title, it.isCompleted)
                },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val transactionsUi: StateFlow<List<MockTransaction>> = repository.transactions.map { list ->
        list.map { tx ->
            MockTransaction(
                id = tx.id,
                title = tx.title,
                category = tx.categoryName,
                paymentMethod = tx.paymentMethod,
                amountMinor = tx.amountMinor,
                isIncome = tx.isIncome,
                date = formatEpochDay(tx.dateEpochDay),
                dateEpochDay = tx.dateEpochDay,
                note = tx.note,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val budgetsUi: StateFlow<List<MockBudget>> = combine(
        repository.allBudgets,
        repository.transactions,
    ) { budgets, txs ->
        val currentMonth = YearMonth.now().toString()
        val spentByCat = txs
            .filter { !it.isIncome && YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)).toString() == currentMonth }
            .groupBy { it.categoryName }
            .mapValues { (_, items) -> items.sumOf { it.amountMinor } / 100.0 }
        budgets.map { b ->
            MockBudget(
                id = b.id,
                category = b.categoryName,
                spentRupees = spentByCat[b.categoryName] ?: 0.0,
                limitRupees = b.limitMinor / 100.0,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categoriesUi: StateFlow<List<MockCategory>> = combine(
        repository.categories,
        repository.transactions,
    ) { cats, txs ->
        val countByCat = txs.groupBy { it.categoryName }.mapValues { it.value.size }
        cats.map { c ->
            MockCategory(c.id, c.name, countByCat[c.name] ?: 0, c.isIncome)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val habitsUi: StateFlow<List<MockHabit>> = combine(
        repository.habits,
        repository.allHabitLogs,
    ) { habits, logs ->
        val today = LocalDate.now().toEpochDay()
        val logsByHabit = logs.groupBy { it.habitId }
        habits.map { h ->
            val hLogs = logsByHabit[h.id].orEmpty()
            val todayLog = hLogs.find { it.dateEpochDay == today }
            val completedDays = hLogs.filter { it.isCompleted }.map { it.dateEpochDay }.toSet()
            val currentVal = todayLog?.value ?: 0
            val isDoneToday = todayLog?.isCompleted ?: false
            val streak = computeCurrentStreak(completedDays, today)
            val best = maxOf(h.longestStreakDays, streak)
            val subtitle = when (h.trackingType) {
                "count", "duration" -> "$currentVal of ${h.targetValue} ${h.unit}"
                else -> if (streak > 0) "$streak-day streak" else h.frequency
            }
            MockHabit(
                id = h.id,
                title = h.title,
                subtitle = subtitle,
                type = h.trackingType,
                currentValue = currentVal,
                targetValue = h.targetValue.coerceAtLeast(1),
                unit = h.unit,
                frequency = h.frequency,
                reminderTimeLabel = h.reminderTimeLabel,
                streakDays = streak,
                longestStreakDays = best,
                isCompletedToday = isDoneToday,
                completedEpochDays = completedDays,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val goalsUi: StateFlow<List<MockGoal>> = combine(
        repository.goals,
        repository.allGoalProgress,
        prefs,
    ) { goals, progressList, p ->
        val byGoal = progressList.groupBy { it.goalId }
        val sym = p.currencySymbol
        goals.map { g ->
            val fraction = if (g.targetValueMinor > 0L) {
                (g.currentValueMinor.toFloat() / g.targetValueMinor.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val remaining = (g.targetValueMinor - g.currentValueMinor).coerceAtLeast(0L)
            val savedText = formatGoalValue(g.currentValueMinor, g.unitLabel, sym)
            val remText = formatGoalValue(remaining, g.unitLabel, sym)
            val history = byGoal[g.id].orEmpty().map { entry ->
                val sign = if (entry.deltaMinor >= 0) "+" else "−"
                val deltaStr = formatGoalValue(kotlin.math.abs(entry.deltaMinor), g.unitLabel, sym)
                MockGoalProgress(
                    id = entry.id,
                    label = entry.label,
                    date = Instant.ofEpochMilli(entry.timestampEpochMs).atZone(ZoneId.systemDefault()).toLocalDate().format(shortDateFmt),
                    deltaText = "$sign$deltaStr",
                )
            }
            MockGoal(
                id = g.id,
                title = g.title,
                progressLabel = "$savedText saved",
                progressFraction = fraction,
                targetDate = formatEpochDay(g.targetDateEpochDay),
                category = g.category,
                savedAmountText = "$savedText done",
                remainingText = "$remText remaining",
                targetValueMinor = g.targetValueMinor,
                currentValueMinor = g.currentValueMinor,
                unitLabel = g.unitLabel,
                isCompleted = g.isCompleted || fraction >= 1f,
                history = history,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notesUi: StateFlow<List<MockNote>> = repository.notes.map { list ->
        list.map { n ->
            val tone = runCatching { NoteCardTone.valueOf(n.tone) }.getOrDefault(NoteCardTone.YELLOW)
            val date = Instant.ofEpochMilli(n.updatedAtEpochMs).atZone(ZoneId.systemDefault()).toLocalDate().format(shortDateFmt)
            MockNote(
                id = n.id,
                title = n.title,
                preview = n.body,
                date = date,
                tone = tone,
                isPinned = n.isPinned,
                isArchived = n.isArchived,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboardStats: StateFlow<DashboardStatsUi> = combine(
        tasksUi,
        transactionsUi,
        habitsUi,
        goalsUi,
        notesUi,
    ) { tasks, txs, habits, goals, notes ->
        val today = LocalDate.now().toEpochDay()
        val spentToday = txs.filter { !it.isIncome && it.dateEpochDay == today }.sumOf { it.amountMinor }
        DashboardStatsUi(
            tasksDone = tasks.count { it.isCompleted },
            tasksTotal = tasks.size,
            spentTodayMinor = spentToday,
            habitsDoneToday = habits.count { it.isCompletedToday },
            habitsTotal = habits.size,
            activeGoalsCount = goals.count { !it.isCompleted },
            notesCount = notes.count { !it.isArchived },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardStatsUi())

    val expenseSlices: StateFlow<List<CategorySliceUi>> = transactionsUi.map { txs ->
        val expenses = txs.filter { !it.isIncome }
        val total = expenses.sumOf { it.amountMinor }
        if (total <= 0L) {
            emptyList()
        } else {
            expenses.groupBy { it.category }
                .map { (cat, items) ->
                    val sum = items.sumOf { it.amountMinor }
                    CategorySliceUi(
                        label = cat,
                        amountMinor = sum,
                        percentage = ((sum * 100.0) / total).toInt().coerceIn(0, 100),
                    )
                }
                .sortedByDescending { it.amountMinor }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val insightsStats: StateFlow<InsightsStatsUi> = combine(
        tasksUi,
        transactionsUi,
        habitsUi,
        goalsUi,
    ) { tasks, txs, habits, goals ->
        val done = tasks.count { it.isCompleted }
        val total = tasks.size
        val pct = if (total > 0) ((done * 100.0) / total).toInt() else 0
        val today = LocalDate.now()
        val last7 = (6 downTo 0).map { offset -> today.minusDays(offset.toLong()).toEpochDay() }
        val spendingByDay = last7.map { d ->
            txs.filter { !it.isIncome && it.dateEpochDay == d }.sumOf { it.amountMinor }
        }
        val maxSpend = spendingByDay.maxOrNull()?.takeIf { it > 0L } ?: 1L
        val bars = spendingByDay.map { it.toFloat() / maxSpend.toFloat() }
        val totalSpend = txs.filter { !it.isIncome }.sumOf { it.amountMinor }
        val habitPct = if (habits.isNotEmpty()) {
            (habits.count { it.isCompletedToday } * 100) / habits.size
        } else {
            0
        }
        InsightsStatsUi(
            taskCompletionPercent = pct,
            tasksDone = done,
            tasksTotal = total,
            totalSpendingMinor = totalSpend,
            dailySpendingBars = bars,
            habitConsistencyPercent = habitPct,
            goalsInProgress = goals.count { !it.isCompleted },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsStatsUi())

    val calendarEvents: StateFlow<List<CalendarEventUi>> = combine(
        tasksUi,
        habitsUi,
        goalsUi,
    ) { tasks, habits, _ ->
        val today = LocalDate.now().toEpochDay()
        val taskEvents = tasks.map { t ->
            CalendarEventUi(
                id = t.id,
                trackerType = "Task",
                title = t.title,
                timeLabel = t.reminder.takeIf { it != "Optional" } ?: t.priority,
                epochDay = t.dueDateEpochDay ?: today,
            )
        }
        val habitEvents = habits.map { h ->
            CalendarEventUi(
                id = h.id,
                trackerType = "Habit",
                title = h.title,
                timeLabel = h.reminderTimeLabel,
                epochDay = today,
            )
        }
        taskEvents + habitEvents
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchResults: StateFlow<List<SearchResultUi>> = _searchQuery
        .flatMapLatest { q -> repository.searchGlobal(q) }
        .map { items ->
            items.map { SearchResultUi(it.itemId, it.trackerType, it.title, it.subtitle) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        NotificationHelper.ensureChannels(application)
        if (prefs.value.dailySummary) {
            ReminderScheduler.scheduleDailySummary(application)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // ---- Preferences / Live Firebase Auth ----

    val currentAuthUser: StateFlow<AuthUser?> = authDataSource.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    fun signInWithGoogleIdToken(idToken: String, onSuccess: (AuthUser) -> Unit) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            when (val res = authDataSource.signInWithGoogleIdToken(idToken)) {
                is AuthResult.Success -> {
                    val user = res.user
                    preferencesStore.update {
                        it.copy(
                            userName = user.displayName.orEmpty().ifBlank { it.userName },
                            userEmail = user.email.orEmpty(),
                            authMode = "google",
                        )
                    }
                    _authBusy.value = false
                    onSuccess(user)
                }
                is AuthResult.Error -> {
                    _authBusy.value = false
                    _authError.value = res.message
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String, onSuccess: (AuthUser) -> Unit) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            when (val res = authDataSource.signInWithEmail(email, password)) {
                is AuthResult.Success -> {
                    val user = res.user
                    preferencesStore.update {
                        it.copy(
                            userEmail = user.email.orEmpty(),
                            userName = user.displayName.orEmpty().ifBlank { it.userName },
                            authMode = "email",
                        )
                    }
                    _authBusy.value = false
                    onSuccess(user)
                }
                is AuthResult.Error -> {
                    _authBusy.value = false
                    _authError.value = res.message
                }
            }
        }
    }

    fun createAccountWithEmail(email: String, password: String, onSuccess: (AuthUser) -> Unit) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            when (val res = authDataSource.createAccountWithEmail(email, password)) {
                is AuthResult.Success -> {
                    val user = res.user
                    preferencesStore.update {
                        it.copy(
                            userEmail = user.email.orEmpty(),
                            authMode = "email",
                        )
                    }
                    _authBusy.value = false
                    _statusMessage.value = "Verification email sent to ${user.email}."
                    onSuccess(user)
                }
                is AuthResult.Error -> {
                    _authBusy.value = false
                    _authError.value = res.message
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (!email.contains("@") || !email.contains(".")) {
            _authError.value = "Enter your email address first."
            return
        }
        viewModelScope.launch {
            authDataSource.sendPasswordResetEmail(email)
                .onSuccess { _statusMessage.value = "Password reset link sent to $email." }
                .onFailure { _authError.value = it.localizedMessage ?: "Failed to send reset email." }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            authDataSource.sendEmailVerification()
                .onSuccess { _statusMessage.value = "Verification email resent." }
                .onFailure { _authError.value = it.localizedMessage ?: "Could not resend email." }
        }
    }

    fun checkEmailVerified(onVerified: () -> Unit) {
        viewModelScope.launch {
            when (val res = authDataSource.reloadCurrentUser()) {
                is AuthResult.Success -> {
                    if (res.user.isEmailVerified) {
                        onVerified()
                    } else {
                        _authError.value = "Email not verified yet. Click the link in your inbox and try again."
                    }
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun setAuthError(message: String) {
        _authError.value = message
    }

    fun completeLocalAuth() {
        preferencesStore.update { it.copy(authMode = "local") }
    }

    fun completeProfile(name: String, currency: String, language: String) {
        preferencesStore.update {
            it.copy(
                userName = name.trim(),
                currency = currency,
                language = language,
            )
        }
    }

    fun setEnabledTrackers(trackers: Set<String>) {
        preferencesStore.update { it.copy(enabledTrackers = trackers) }
    }

    fun finishOnboarding(storageMode: String) {
        preferencesStore.update {
            it.copy(
                storageMode = storageMode,
                onboardingCompleted = true,
            )
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        preferencesStore.update { it.copy(themeMode = mode) }
    }

    fun setAccentColor(color: AppAccentColor) {
        preferencesStore.update { it.copy(accentColor = color) }
    }

    fun setTextSize(size: AppTextSize) {
        preferencesStore.update { it.copy(textSize = size) }
    }

    fun updateNotificationPrefs(
        taskReminders: Boolean? = null,
        habitReminders: Boolean? = null,
        budgetAlerts: Boolean? = null,
        dailySummary: Boolean? = null,
        quietHours: Boolean? = null,
    ) {
        preferencesStore.update {
            it.copy(
                taskReminders = taskReminders ?: it.taskReminders,
                habitReminders = habitReminders ?: it.habitReminders,
                budgetAlerts = budgetAlerts ?: it.budgetAlerts,
                dailySummary = dailySummary ?: it.dailySummary,
                quietHoursEnabled = quietHours ?: it.quietHoursEnabled,
            )
        }
    }

    fun setCurrency(currency: String) = preferencesStore.update { it.copy(currency = currency) }
    fun setLanguage(language: String) = preferencesStore.update { it.copy(language = language) }
    fun setDateFormat(fmt: String) = preferencesStore.update { it.copy(dateFormat = fmt) }
    fun setWeekStartsOn(day: String) = preferencesStore.update { it.copy(weekStartsOn = day) }
    fun setDashboardLayout(layout: String) = preferencesStore.update { it.copy(dashboardLayout = layout) }
    fun setAutoBackupEnabled(enabled: Boolean) {
        preferencesStore.update { it.copy(autoBackupEnabled = enabled) }
        if (enabled) backupManager.scheduleDailyAutoBackup()
    }
    fun setAutoSyncEnabled(enabled: Boolean) = preferencesStore.update { it.copy(autoSyncEnabled = enabled) }

    fun logout() {
        viewModelScope.launch {
            authDataSource.signOut()
            preferencesStore.update {
                it.copy(
                    onboardingCompleted = false,
                    authMode = "none",
                    userEmail = "",
                )
            }
        }
    }

    // ---- Tasks CRUD ----

    fun addTask(title: String, listName: String, priority: String, dueEpochDay: Long?, reminder: String, repeat: String, reminderEpochMs: Long? = null) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = TaskEntity(
                title = title.trim(),
                listName = listName.ifBlank { "Personal" },
                priority = priority,
                dueDateEpochDay = dueEpochDay ?: LocalDate.now().toEpochDay(),
                reminderTimeLabel = reminder.ifBlank { "Optional" },
                reminderEpochMs = reminderEpochMs,
                repeatRule = repeat.ifBlank { "Never" },
            )
            repository.saveTask(entity)
            if (reminderEpochMs != null && prefs.value.taskReminders) {
                ReminderScheduler.scheduleReminder(
                    context = getApplication(),
                    notificationId = entity.id.hashCode(),
                    title = "Task reminder: ${entity.title}",
                    body = "${entity.listName} · ${entity.priority} priority",
                    triggerAtEpochMs = reminderEpochMs,
                )
            }
            triggerAutoExport()
        }
    }

    fun updateTaskDueDate(taskId: String, epochDay: Long?) {
        viewModelScope.launch {
            repository.updateTaskSchedule(taskId, dueDateEpochDay = epochDay, updateDue = true)
            _statusMessage.value = if (epochDay != null) "Due date updated." else "Due date removed."
            triggerAutoExport()
        }
    }

    fun updateTaskReminder(taskId: String, label: String, triggerEpochMs: Long?) {
        viewModelScope.launch {
            val task = tasksUi.value.find { it.id == taskId }
            repository.updateTaskSchedule(
                taskId = taskId,
                dueDateEpochDay = null,
                updateDue = false,
                reminderTimeLabel = label,
                reminderEpochMs = triggerEpochMs,
            )
            if (triggerEpochMs != null && prefs.value.taskReminders) {
                ReminderScheduler.scheduleReminder(
                    context = getApplication(),
                    notificationId = taskId.hashCode(),
                    title = "Task reminder: ${task?.title ?: "Task"}",
                    body = label,
                    triggerAtEpochMs = triggerEpochMs,
                )
                _statusMessage.value = "Reminder scheduled for $label."
            } else {
                _statusMessage.value = "Reminder cleared."
            }
            triggerAutoExport()
        }
    }

    fun updateTaskRepeat(taskId: String, repeatRule: String) {
        viewModelScope.launch {
            repository.updateTaskSchedule(taskId, dueDateEpochDay = null, updateDue = false, repeatRule = repeatRule)
            _statusMessage.value = "Repeat set to $repeatRule."
            triggerAutoExport()
        }
    }

    fun deleteSubtask(subtaskId: String) {
        viewModelScope.launch { repository.deleteSubtask(subtaskId); triggerAutoExport() }
    }

    fun toggleTask(taskId: String, completed: Boolean) {
        viewModelScope.launch { repository.setTaskCompleted(taskId, completed); triggerAutoExport() }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch { repository.deleteTask(taskId); triggerAutoExport() }
    }

    fun addSubtask(taskId: String, title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveSubtask(SubtaskEntity(taskId = taskId, title = title.trim()))
            triggerAutoExport()
        }
    }

    fun toggleSubtask(subtaskId: String, completed: Boolean) {
        viewModelScope.launch { repository.setSubtaskCompleted(subtaskId, completed); triggerAutoExport() }
    }

    // ---- Expenses / Budgets / Categories CRUD ----

    fun addTransaction(
        title: String,
        amountRupees: Double,
        isIncome: Boolean,
        category: String,
        paymentMethod: String,
        note: String,
        dateEpochDay: Long = LocalDate.now().toEpochDay(),
    ) {
        val minor = kotlin.math.round(amountRupees * 100.0).toLong()
        if (minor <= 0L) return
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    title = title.trim().ifBlank { category },
                    categoryName = category.ifBlank { "Other" },
                    paymentMethod = paymentMethod,
                    amountMinor = minor,
                    isIncome = isIncome,
                    dateEpochDay = dateEpochDay,
                    note = note.trim(),
                ),
            )
            triggerAutoExport()
        }
    }

    fun deleteTransaction(txId: String) {
        viewModelScope.launch { repository.deleteTransaction(txId); triggerAutoExport() }
    }

    fun addBudget(category: String, limitRupees: Double) {
        val minor = kotlin.math.round(limitRupees * 100.0).toLong()
        if (category.isBlank() || minor <= 0L) return
        viewModelScope.launch {
            repository.saveBudget(
                BudgetEntity(
                    categoryName = category.trim(),
                    yearMonth = YearMonth.now().toString(),
                    limitMinor = minor,
                ),
            )
            triggerAutoExport()
        }
    }

    fun addCategory(name: String, isIncome: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveCategory(CategoryEntity(name = name.trim(), isIncome = isIncome))
            triggerAutoExport()
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch { repository.deleteCategory(id); triggerAutoExport() }
    }

    // ---- Habits CRUD ----

    fun addHabit(title: String, trackingType: String, targetValue: Int, unit: String, frequency: String, reminder: String, reminderHour: Int? = null, reminderMinute: Int? = null) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = HabitEntity(
                title = title.trim(),
                trackingType = trackingType.lowercase().let {
                    when {
                        it.contains("count") -> "count"
                        it.contains("duration") -> "duration"
                        else -> "check"
                    }
                },
                targetValue = targetValue.coerceAtLeast(1),
                unit = unit.ifBlank { "times" },
                frequency = frequency.ifBlank { "Every day" },
                reminderTimeLabel = reminder.ifBlank { "Optional" },
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
            )
            repository.saveHabit(entity)
            if (reminderHour != null && reminderMinute != null && prefs.value.habitReminders) {
                val now = java.time.ZonedDateTime.now()
                var next = now.withHour(reminderHour).withMinute(reminderMinute).withSecond(0).withNano(0)
                if (!next.isAfter(now)) next = next.plusDays(1)
                ReminderScheduler.scheduleReminder(
                    context = getApplication(),
                    notificationId = entity.id.hashCode(),
                    title = "Habit reminder: ${entity.title}",
                    body = "Time for ${entity.targetValue} ${entity.unit}",
                    triggerAtEpochMs = next.toInstant().toEpochMilli(),
                )
            }
            triggerAutoExport()
        }
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch { repository.toggleHabitForDay(habitId); triggerAutoExport() }
    }

    fun adjustHabitCount(habitId: String, delta: Int) {
        viewModelScope.launch { repository.adjustHabitCount(habitId, delta); triggerAutoExport() }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch { repository.deleteHabit(habitId); triggerAutoExport() }
    }

    // ---- Goals CRUD ----

    fun addGoal(title: String, targetValue: Long, startingValue: Long, category: String, unitLabel: String) {
        if (title.isBlank() || targetValue <= 0L) return
        val isCurrency = unitLabel == "₹" || unitLabel == "$" || unitLabel == "€" || unitLabel == "£"
        val mult = if (isCurrency) 100L else 1L
        viewModelScope.launch {
            repository.saveGoal(
                GoalEntity(
                    title = title.trim(),
                    category = category.ifBlank { "Personal" },
                    targetValueMinor = targetValue * mult,
                    currentValueMinor = startingValue.coerceAtLeast(0L) * mult,
                    unitLabel = unitLabel.ifBlank { "₹" },
                    targetDateEpochDay = LocalDate.now().plusDays(90).toEpochDay(),
                ),
            )
            triggerAutoExport()
        }
    }

    fun updateGoalProgress(goalId: String, deltaValue: Long, label: String) {
        if (deltaValue == 0L) return
        viewModelScope.launch {
            val goal = goalsUi.value.find { it.id == goalId }
            val isCurrency = goal?.unitLabel in setOf("₹", "$", "€", "£")
            val mult = if (isCurrency) 100L else 1L
            repository.addGoalProgress(goalId, deltaValue * mult, label)
            triggerAutoExport()
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch { repository.deleteGoal(goalId); triggerAutoExport() }
    }

    // ---- Notes CRUD ----

    fun saveNote(id: String?, title: String, body: String, tone: String = "YELLOW", isPinned: Boolean = false) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    id = id ?: java.util.UUID.randomUUID().toString(),
                    title = title.trim().ifBlank { "Untitled note" },
                    body = body,
                    tone = tone,
                    isPinned = isPinned,
                ),
            )
            triggerAutoExport()
        }
    }

    fun toggleNotePinned(noteId: String) {
        viewModelScope.launch { repository.toggleNotePinned(noteId); triggerAutoExport() }
    }

    fun toggleNoteArchived(noteId: String) {
        viewModelScope.launch { repository.toggleNoteArchived(noteId); triggerAutoExport() }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch { repository.deleteNote(noteId); triggerAutoExport() }
    }

    // ---- Quick Add ----

    fun saveQuickItem(type: String, title: String, dueEpochDay: Long? = LocalDate.now().toEpochDay()) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        when (type) {
            "Expense" -> {
                val num = Regex("""\d+(\.\d{1,2})?""").find(clean)?.value?.toDoubleOrNull() ?: 0.0
                val label = clean.replace(Regex("""[₹$€£]?\s*\d+(\.\d{1,2})?"""), "").trim().ifBlank { "Expense" }
                if (num > 0.0) {
                    addTransaction(label, num, false, "Other", "UPI", "")
                } else {
                    _statusMessage.value = "Include an amount (e.g. \"150 Lunch\") to save an expense."
                }
            }
            "Habit" -> addHabit(clean, "check", 1, "times", "Every day", "Optional")
            "Goal" -> addGoal(clean, 100L, 0L, "Personal", "units")
            "Note" -> saveNote(null, clean, "")
            else -> addTask(clean, "Personal", "Medium", dueEpochDay, "Optional", "Never")
        }
    }

    // ---- Security ----

    // ---- Security (Biometric-First Priority + Rate-Limited PIN) ----

    fun hasPin(): Boolean = securityManager.hasPin()

    fun setPin(pin: String) {
        securityManager.setPin(pin)
        _hasPin.value = true
        _statusMessage.value = "PIN updated."
    }

    fun verifyPinWithRateLimit(pin: String): PinVerifyResult = securityManager.verifyPinWithRateLimit(pin)

    fun biometricStatus(): BiometricStatus = securityManager.getBiometricStatus()

    fun canAuthenticateBiometric(): Boolean = securityManager.canAuthenticateBiometric()

    fun lockIfRequired() {
        val needsLock = (_appLockEnabled.value || _biometricEnabled.value) && securityManager.hasPin()
        if (needsLock && !_biometricPromptInFlight.value) {
            _isLocked.value = true
        }
    }

    fun unlockSession() {
        _isLocked.value = false
        _biometricPromptInFlight.value = false
    }

    fun setBiometricPromptInFlight(inFlight: Boolean) {
        _biometricPromptInFlight.value = inFlight
    }

    fun setAppLockEnabled(enabled: Boolean) {
        securityManager.setAppLockEnabled(enabled)
        _appLockEnabled.value = enabled
        if (!enabled && _biometricEnabled.value) {
            // Keep fallback App Lock aligned if biometric is disabled separately, or disable biometric too
            securityManager.setBiometricEnabled(false)
            _biometricEnabled.value = false
        }
    }

    fun enableBiometricAfterVerification() {
        // Scenario C: ensure App Lock + PIN fallback is active whenever Biometric is enabled
        if (!_appLockEnabled.value) {
            securityManager.setAppLockEnabled(true)
            _appLockEnabled.value = true
        }
        securityManager.setBiometricEnabled(true)
        _biometricEnabled.value = true
        _statusMessage.value = "Biometric unlock enabled."
    }

    fun disableBiometric() {
        securityManager.setBiometricEnabled(false)
        _biometricEnabled.value = false
        _statusMessage.value = "Biometric unlock disabled."
    }

    fun getRecoveryKey(): String = securityManager.getOrCreateRecoveryKey()

    fun confirmRecoveryKeySaved() {
        preferencesStore.update { it.copy(recoveryKeyConfirmed = true) }
    }

    fun wipeAllAccountData(onDone: () -> Unit) {
        viewModelScope.launch {
            authDataSource.deleteAccount()
            repository.wipeAllData()
            securityManager.wipeAllSecurityData()
            preferencesStore.clearAll()
            _appLockEnabled.value = false
            _biometricEnabled.value = false
            _statusMessage.value = "All data and account session erased."
            onDone()
        }
    }

    // ---- Backup & Restore (SAF) ----

    fun hasValidStorageFolder(): Boolean = backupManager.hasValidFolderAccess()

    private fun currentProfileSnapshot(): ProfileSnapshot {
        val p = prefs.value
        val profileId = currentAuthUser.value?.uid ?: "local_${p.displayName.lowercase().replace(" ", "_")}"
        return ProfileSnapshot(
            profileId = profileId,
            displayName = p.displayName,
            authMode = p.authMode,
            currency = p.currency,
        )
    }

    private fun currentSettingsSnapshot(): SettingsSnapshot {
        val p = prefs.value
        return SettingsSnapshot(
            themeMode = p.themeMode.name,
            accentColor = p.accentColor.name,
            textSize = p.textSize.name,
            dateFormat = p.dateFormat,
            weekStartsOn = p.weekStartsOn,
            dashboardLayout = p.dashboardLayout,
            enabledTrackers = p.enabledTrackers.toList(),
        )
    }

    private fun triggerAutoExport() {
        if (!backupManager.hasValidFolderAccess()) {
            backupManager.markPendingBackup(true)
            _pendingBackup.value = true
            return
        }
        viewModelScope.launch {
            when (val res = backupManager.exportAllToFolder(profile = currentProfileSnapshot(), settings = currentSettingsSnapshot())) {
                is BackupResult.Success -> {
                    _lastBackupLabel.value = formatBackupTime(res.timestampEpochMs)
                    _pendingBackup.value = false
                }
                is BackupResult.Failure -> {
                    _pendingBackup.value = true
                }
            }
        }
    }

    fun onBackupFolderSelected(uri: Uri) {
        viewModelScope.launch {
            _isStorageInitializing.value = true
            _storageError.value = null
            runCatching {
                backupManager.persistFolderPermission(uri)
                _backupFolderLabel.value = uri.lastPathSegment ?: "Selected folder"
                val profile = currentProfileSnapshot()
                val existing = backupManager.detectExistingBackupUri(uri, profile.profileId)
                if (existing != null) {
                    _existingBackupUri.value = existing
                }
                when (val res = backupManager.exportAllToFolder(folderUri = uri, profile = profile, settings = currentSettingsSnapshot())) {
                    is BackupResult.Success -> {
                        _lastBackupLabel.value = formatBackupTime(res.timestampEpochMs)
                        _pendingBackup.value = false
                        _isStorageReady.value = true
                        _statusMessage.value = "Storage initialized (${res.filesWritten.size} files)."
                    }
                    is BackupResult.Failure -> {
                        _isStorageReady.value = false
                        _storageError.value = res.message
                    }
                }
            }.onFailure { ex ->
                _isStorageReady.value = false
                _storageError.value = ex.localizedMessage ?: "Could not access selected folder."
            }
            _isStorageInitializing.value = false
        }
    }

    fun restoreDetectedBackup() {
        val uri = _existingBackupUri.value ?: return
        _existingBackupUri.value = null
        restoreFromFile(uri)
    }

    fun dismissDetectedBackup() {
        _existingBackupUri.value = null
    }

    fun createBackupNow(encrypt: Boolean = false) {
        viewModelScope.launch {
            val passphrase = if (encrypt) securityManager.getOrCreateRecoveryKey() else null
            when (val res = backupManager.exportAllToFolder(profile = currentProfileSnapshot(), settings = currentSettingsSnapshot(), passphrase = passphrase)) {
                is BackupResult.Success -> {
                    _lastBackupLabel.value = formatBackupTime(res.timestampEpochMs)
                    _pendingBackup.value = false
                    _statusMessage.value = "Backup saved (${res.filesWritten.size} files)."
                }
                is BackupResult.Failure -> {
                    _pendingBackup.value = true
                    _statusMessage.value = res.message
                }
            }
        }
    }

    fun restoreFromFile(uri: Uri) {
        viewModelScope.launch {
            when (val res = backupManager.restoreFromUri(uri, securityManager.getOrCreateRecoveryKey())) {
                is RestoreResult.Success -> {
                    _statusMessage.value = "Restored ${res.recordCount} records."
                    triggerAutoExport()
                }
                is RestoreResult.Failure -> {
                    _statusMessage.value = res.message
                }
            }
        }
    }

    // ---- Helpers ----

    private fun computeCurrentStreak(completedDays: Set<Long>, today: Long): Int {
        var streak = 0
        var cursor = if (today in completedDays) today else today - 1
        while (cursor in completedDays) {
            streak++
            cursor--
        }
        return streak
    }

    private fun formatEpochDay(epochDay: Long): String {
        val pattern = when (prefs.value.dateFormat) {
            "MM/DD/YYYY" -> "MM/dd/yyyy"
            "YYYY-MM-DD" -> "yyyy-MM-dd"
            "DD MMM YYYY" -> "dd MMM yyyy"
            else -> "dd/MM/yyyy"
        }
        return LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    private fun formatBackupTime(epochMs: Long): String =
        if (epochMs <= 0L) "No backup yet"
        else Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(
            DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.getDefault()),
        )

    private fun formatGoalValue(minor: Long, unitLabel: String, currencySym: String): String {
        val isCurrency = unitLabel in setOf("₹", "$", "€", "£")
        return if (isCurrency) {
            val major = minor / 100.0
            val fmt = DecimalFormat("#,##0.##")
            "$currencySym${fmt.format(major)}"
        } else {
            "$minor $unitLabel".trim()
        }
    }
}
