package com.universaltracker.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.activity.compose.BackHandler
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import com.universaltracker.core.database.notifications.NotificationHelper
import com.universaltracker.core.security.BiometricStatus
import com.universaltracker.core.security.PinVerifyResult
import com.universaltracker.core.ui.components.BottomNavTab
import com.universaltracker.core.ui.components.BrandLogoBox
import com.universaltracker.core.ui.components.PrimaryButton
import com.universaltracker.core.ui.components.SecondaryButton
import com.universaltracker.core.ui.components.TrackerTextField
import com.universaltracker.core.ui.theme.AppThemeMode
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import com.universaltracker.feature.auth.AuthChoiceScreen
import com.universaltracker.feature.auth.ChooseTrackersScreen
import com.universaltracker.feature.auth.EmailSignInScreen
import com.universaltracker.feature.auth.EmailVerificationScreen
import com.universaltracker.feature.auth.OnboardingScreen
import com.universaltracker.feature.auth.ProfileSetupScreen
import com.universaltracker.feature.auth.SplashScreen
import com.universaltracker.feature.auth.StorageSetupScreen
import com.universaltracker.feature.dashboard.AllTrackersScreen
import com.universaltracker.feature.dashboard.CalendarScreen
import com.universaltracker.feature.dashboard.GlobalSearchScreen
import com.universaltracker.feature.dashboard.HomeDashboardScreen
import com.universaltracker.feature.dashboard.InsightsScreen
import com.universaltracker.feature.dashboard.QuickAddBottomSheet
import com.universaltracker.feature.expenses.AddTransactionScreen
import com.universaltracker.feature.expenses.BudgetsScreen
import com.universaltracker.feature.expenses.CategoriesManagerScreen
import com.universaltracker.feature.expenses.ExpensesScreen
import com.universaltracker.feature.expenses.TransactionDetailsScreen
import com.universaltracker.feature.goals.AddEditGoalScreen
import com.universaltracker.feature.goals.GoalDetailsScreen
import com.universaltracker.feature.goals.GoalsScreen
import com.universaltracker.feature.habits.AddHabitScreen
import com.universaltracker.feature.habits.HabitDetailsScreen
import com.universaltracker.feature.habits.HabitsScreen
import com.universaltracker.feature.notes.NoteEditorScreen
import com.universaltracker.feature.notes.NotesScreen
import com.universaltracker.feature.settings.AppPreferencesScreen
import com.universaltracker.feature.settings.AppearanceScreen
import com.universaltracker.feature.settings.BackupRestoreScreen
import com.universaltracker.feature.settings.CloudSyncScreen
import com.universaltracker.feature.settings.ExportDataScreen
import com.universaltracker.feature.settings.NotificationsScreen
import com.universaltracker.feature.settings.RecoveryKeyScreen
import com.universaltracker.feature.settings.RestoreDataScreen
import com.universaltracker.feature.settings.SecurityPrivacyScreen
import com.universaltracker.feature.settings.SettingsScreen
import com.universaltracker.feature.tasks.AddTaskScreen
import com.universaltracker.feature.tasks.TaskDetailsScreen
import com.universaltracker.feature.tasks.TasksScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = hiltViewModel()
            val context = LocalContext.current

            val notifLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { _ -> }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permPrefs = context.getSharedPreferences("ut_user_prefs", Context.MODE_PRIVATE)
                    val asked = permPrefs.getBoolean("notif_perm_asked", false)
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!asked && !granted) {
                        permPrefs.edit().putBoolean("notif_perm_asked", true).apply()
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            val prefs by vm.prefs.collectAsStateWithLifecycle()
            val tasks by vm.tasksUi.collectAsStateWithLifecycle()
            val transactions by vm.transactionsUi.collectAsStateWithLifecycle()
            val budgets by vm.budgetsUi.collectAsStateWithLifecycle()
            val categories by vm.categoriesUi.collectAsStateWithLifecycle()
            val slices by vm.expenseSlices.collectAsStateWithLifecycle()
            val habits by vm.habitsUi.collectAsStateWithLifecycle()
            val goals by vm.goalsUi.collectAsStateWithLifecycle()
            val notes by vm.notesUi.collectAsStateWithLifecycle()
            val dashboardStats by vm.dashboardStats.collectAsStateWithLifecycle()
            val insightsStats by vm.insightsStats.collectAsStateWithLifecycle()
            val calendarEvents by vm.calendarEvents.collectAsStateWithLifecycle()
            val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
            val searchResults by vm.searchResults.collectAsStateWithLifecycle()
            val backupFolderLabel by vm.backupFolderLabel.collectAsStateWithLifecycle()
            val lastBackupLabel by vm.lastBackupLabel.collectAsStateWithLifecycle()
            val pendingBackup by vm.pendingBackup.collectAsStateWithLifecycle()
            val isStorageReady by vm.isStorageReady.collectAsStateWithLifecycle()
            val isStorageInitializing by vm.isStorageInitializing.collectAsStateWithLifecycle()
            val storageError by vm.storageError.collectAsStateWithLifecycle()
            val existingBackupUri by vm.existingBackupUri.collectAsStateWithLifecycle()
            val appLockEnabled by vm.appLockEnabled.collectAsStateWithLifecycle()
            val biometricEnabled by vm.biometricEnabled.collectAsStateWithLifecycle()
            val hasPin by vm.hasPinState.collectAsStateWithLifecycle()
            val isLocked by vm.isLocked.collectAsStateWithLifecycle()
            val biometricPromptInFlight by vm.biometricPromptInFlight.collectAsStateWithLifecycle()
            val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
            val authError by vm.authError.collectAsStateWithLifecycle()
            val authBusy by vm.authBusy.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            var showQuickAdd by remember { mutableStateOf(false) }
            var showPinFallback by remember { mutableStateOf(false) }
            var lockPinInput by remember { mutableStateOf("") }
            var lockError by remember { mutableStateOf<String?>(null) }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, appLockEnabled, biometricEnabled) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP && !isChangingConfigurations) {
                        vm.lockIfRequired()
                        showPinFallback = false
                        lockPinInput = ""
                        lockError = null
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
                if (uri != null) {
                    vm.onBackupFolderSelected(uri)
                } else if (!isStorageReady) {
                    vm.showMessage("Folder selection cancelled. Please choose a storage folder.")
                }
            }
            val launchDocumentsPicker: () -> Unit = {
                val initialDocumentsUri = Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADocuments")
                folderPicker.launch(initialDocumentsUri)
            }
            val restorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) vm.restoreFromFile(uri)
            }

            LaunchedEffect(statusMessage) {
                if (statusMessage != null) {
                    Toast.makeText(context, statusMessage, Toast.LENGTH_LONG).show()
                    vm.clearStatusMessage()
                }
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (prefs.themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK, AppThemeMode.AMOLED -> true
                AppThemeMode.SYSTEM -> systemDark
            }
            SideEffect {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            UniversalTrackerTheme(
                themeMode = prefs.themeMode,
                accentColor = prefs.accentColor,
                textSize = prefs.textSize,
            ) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route.orEmpty()
                val isSensitiveRoute = isLocked ||
                    currentRoute.startsWith("security_privacy") ||
                    currentRoute.startsWith("recovery_key") ||
                    currentRoute.startsWith("expenses") ||
                    currentRoute.startsWith("add_transaction") ||
                    currentRoute.startsWith("transaction_details") ||
                    currentRoute.startsWith("budgets") ||
                    currentRoute.startsWith("notes") ||
                    currentRoute.startsWith("note_editor")
                LaunchedEffect(isSensitiveRoute) {
                    if (isSensitiveRoute) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                if (isLocked) {
                    BackHandler(enabled = true) { /* Block Back from bypassing App Lock */ }
                    val canUseBio = biometricEnabled && vm.canAuthenticateBiometric()
                    val triggerBiometric: () -> Unit = {
                        if (!biometricPromptInFlight) {
                            vm.setBiometricPromptInFlight(true)
                            vm.securityManager.showBiometricPrompt(
                                activity = this@MainActivity,
                                onSuccess = {
                                    vm.unlockSession()
                                    showPinFallback = false
                                    lockPinInput = ""
                                    lockError = null
                                },
                                onFallbackToPin = { reason ->
                                    vm.setBiometricPromptInFlight(false)
                                    showPinFallback = true
                                    if (!reason.isNullOrBlank()) lockError = reason
                                },
                            )
                        }
                    }

                    // Scenario A & C: Auto-launch native BiometricPrompt immediately before showing PIN
                    LaunchedEffect(isLocked, canUseBio, showPinFallback) {
                        if (isLocked && canUseBio && !showPinFallback && !biometricPromptInFlight) {
                            triggerBiometric()
                        } else if (isLocked && !canUseBio) {
                            showPinFallback = true
                        }
                    }

                    val c = UniversalTrackerTokens.colors
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(c.background)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BrandLogoBox(size = 80.dp, icon = if (canUseBio && !showPinFallback) Icons.Rounded.Fingerprint else Icons.Rounded.Lock)
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Universal Tracker Locked", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (canUseBio && !showPinFallback) {
                            Text("Verify with fingerprint to continue.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                            Spacer(modifier = Modifier.height(20.dp))
                            SecondaryButton(
                                text = "Use PIN instead",
                                leadingIcon = Icons.Rounded.Lock,
                                onClick = { showPinFallback = true },
                            )
                        } else {
                            Text("Enter your PIN to continue.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                            Spacer(modifier = Modifier.height(20.dp))
                            TrackerTextField(
                                value = lockPinInput,
                                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { lockPinInput = it; lockError = null } },
                                placeholder = "PIN",
                                visualTransformation = PasswordVisualTransformation(),
                            )
                            if (lockError != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(lockError!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            PrimaryButton(
                                text = "Unlock",
                                onClick = {
                                    when (val res = vm.verifyPinWithRateLimit(lockPinInput)) {
                                        is PinVerifyResult.Success -> {
                                            vm.unlockSession()
                                            showPinFallback = false
                                            lockPinInput = ""
                                            lockError = null
                                        }
                                        is PinVerifyResult.Incorrect -> {
                                            lockPinInput = ""
                                            lockError = "Incorrect PIN. ${res.attemptsRemaining} attempts remaining."
                                        }
                                        is PinVerifyResult.LockedOut -> {
                                            lockPinInput = ""
                                            lockError = "Too many attempts. Try again in ${res.secondsRemaining}s."
                                        }
                                    }
                                },
                            )
                            if (canUseBio) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SecondaryButton(
                                    text = "Retry Biometric",
                                    leadingIcon = Icons.Rounded.Fingerprint,
                                    onClick = {
                                        lockError = null
                                        showPinFallback = false
                                        triggerBiometric()
                                    },
                                )
                            }
                        }
                    }
                    return@UniversalTrackerTheme
                }

                // BUG-005 fix: explicit clean pop back to Home from Expenses & every module
                val navigateTab: (BottomNavTab) -> Unit = { tab ->
                    if (tab == BottomNavTab.HOME) {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(tab.route) {
                            popUpTo("home") { saveState = false }
                            launchSingleTop = true
                        }
                    }
                }

                NavHost(navController = navController, startDestination = "splash") {
                    // :feature:auth
                    composable("splash") {
                        SplashScreen {
                            val target = when {
                                prefs.onboardingCompleted && vm.hasValidStorageFolder() -> "home"
                                prefs.onboardingCompleted -> "storage_setup"
                                else -> "onboarding"
                            }
                            navController.navigate(target) {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    }
                    composable("onboarding") {
                        OnboardingScreen(
                            onGetStarted = { navController.navigate("auth_choice") },
                            onRestoreExisting = { navController.navigate("restore_data") },
                        )
                    }
                    composable("auth_choice") {
                        AuthChoiceScreen(
                            authErrorMessage = authError,
                            onGoogleClick = {
                                vm.clearAuthError()
                                scope.launch {
                                    runCatching {
                                        val credentialManager = CredentialManager.create(context)
                                        val googleIdOption = GetGoogleIdOption.Builder()
                                            .setFilterByAuthorizedAccounts(false)
                                            .setServerClientId(context.getString(R.string.default_web_client_id))
                                            .setAutoSelectEnabled(false)
                                            .build()
                                        val request = GetCredentialRequest.Builder()
                                            .addCredentialOption(googleIdOption)
                                            .build()
                                        val result = credentialManager.getCredential(
                                            request = request,
                                            context = this@MainActivity,
                                        )
                                        val cred = result.credential
                                        if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                            val tokenCred = GoogleIdTokenCredential.createFrom(cred.data)
                                            vm.signInWithGoogleIdToken(tokenCred.idToken) {
                                                val dest = if (prefs.onboardingCompleted) "home" else "profile_setup"
                                                navController.navigate(dest) {
                                                    popUpTo("auth_choice") { inclusive = true }
                                                }
                                            }
                                        } else {
                                            vm.setAuthError("Unexpected credential type returned by Google.")
                                        }
                                    }.onFailure { ex ->
                                        when (ex) {
                                            is GetCredentialCancellationException ->
                                                vm.setAuthError("Google Sign-In was cancelled.")
                                            is GetCredentialException ->
                                                vm.setAuthError(ex.message ?: "Google Sign-In failed. Ensure a Google account is added on this device.")
                                            else ->
                                                vm.setAuthError(ex.localizedMessage ?: "Google Sign-In error.")
                                        }
                                    }
                                }
                            },
                            onEmailClick = {
                                vm.clearAuthError()
                                navController.navigate("email_sign_in")
                            },
                            onContinueWithoutAccount = {
                                vm.clearAuthError()
                                vm.completeLocalAuth()
                                navController.navigate("profile_setup")
                            },
                        )
                    }
                    composable("email_sign_in") {
                        EmailSignInScreen(
                            isLoading = authBusy,
                            authStatusMessage = authError,
                            onBackClick = { navController.popBackStack() },
                            onSignIn = { email, password ->
                                vm.signInWithEmail(email, password) { user ->
                                    val dest = when {
                                        !user.isEmailVerified -> "email_verification"
                                        prefs.onboardingCompleted && vm.hasValidStorageFolder() -> "home"
                                        prefs.onboardingCompleted -> "storage_setup"
                                        else -> "profile_setup"
                                    }
                                    navController.navigate(dest)
                                }
                            },
                            onForgotPassword = vm::sendPasswordReset,
                        )
                    }
                    composable("email_verification") {
                        EmailVerificationScreen(
                            email = prefs.userEmail,
                            statusMessage = authError,
                            onBackClick = { navController.popBackStack() },
                            onResendClick = vm::resendVerificationEmail,
                            onVerified = {
                                vm.checkEmailVerified {
                                    val dest = if (prefs.onboardingCompleted) "home" else "profile_setup"
                                    navController.navigate(dest)
                                }
                            },
                        )
                    }
                    composable("profile_setup") {
                        ProfileSetupScreen(
                            initialName = prefs.userName,
                            initialCurrency = prefs.currency,
                            initialLanguage = "English",
                            onBackClick = { navController.popBackStack() },
                            onContinue = { name, currency, language ->
                                vm.completeProfile(name, currency, language)
                                if (prefs.onboardingCompleted) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate("storage_setup")
                                }
                            },
                        )
                    }
                    composable("choose_trackers") {
                        ChooseTrackersScreen(
                            initialEnabled = prefs.enabledTrackers,
                            onBackClick = { navController.popBackStack() },
                            onContinue = { selected ->
                                vm.setEnabledTrackers(selected)
                                navController.popBackStack()
                            },
                        )
                    }
                    composable("storage_setup") {
                        StorageSetupScreen(
                            selectedFolderLabel = backupFolderLabel,
                            isFolderReady = isStorageReady,
                            isInitializing = isStorageInitializing,
                            errorMessage = storageError,
                            existingBackupDetected = existingBackupUri != null,
                            onBackClick = { navController.popBackStack() },
                            onChooseFolderClick = launchDocumentsPicker,
                            onRestoreExistingBackup = vm::restoreDetectedBackup,
                            onDismissExistingBackupPrompt = vm::dismissDetectedBackup,
                            onContinueToHome = {
                                vm.finishOnboarding("local")
                                navController.navigate("home") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                        )
                    }

                    // :feature:dashboard
                    composable("home") {
                        HomeDashboardScreen(
                            userName = prefs.displayName,
                            currencySymbol = prefs.currencySymbol,
                            stats = dashboardStats,
                            todayTasks = tasks,
                            enabledTrackers = prefs.enabledTrackers,
                            dashboardLayout = prefs.dashboardLayout,
                            onToggleTask = vm::toggleTask,
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onProfileClick = { navController.navigate("settings") },
                            onTasksClick = { navController.navigate("tasks") },
                            onExpensesClick = { navController.navigate("expenses") },
                            onHabitsClick = { navController.navigate("habits") },
                            onGoalsClick = { navController.navigate("goals") },
                            onNotesClick = { navController.navigate("notes") },
                            onTaskClick = { navController.navigate("task_details/$it") },
                        )
                    }
                    composable("all_trackers") {
                        AllTrackersScreen(
                            currencySymbol = prefs.currencySymbol,
                            stats = dashboardStats,
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onSearchClick = { navController.navigate("global_search") },
                            onTasksClick = { navController.navigate("tasks") },
                            onExpensesClick = { navController.navigate("expenses") },
                            onHabitsClick = { navController.navigate("habits") },
                            onGoalsClick = { navController.navigate("goals") },
                            onNotesClick = { navController.navigate("notes") },
                            onManageTrackersClick = { navController.navigate("choose_trackers") },
                        )
                    }
                    composable("calendar") {
                        CalendarScreen(
                            events = calendarEvents,
                            weekStartsOn = prefs.weekStartsOn,
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                        )
                    }
                    composable("insights") {
                        InsightsScreen(
                            currencySymbol = prefs.currencySymbol,
                            stats = insightsStats,
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                        )
                    }
                    composable("global_search") {
                        GlobalSearchScreen(
                            query = searchQuery,
                            results = searchResults,
                            onQueryChange = vm::setSearchQuery,
                            onBackClick = { navController.popBackStack() },
                            onResultClick = { item ->
                                when (item.trackerType) {
                                    "TASKS" -> navController.navigate("task_details/${item.id}")
                                    "EXPENSES" -> navController.navigate("transaction_details/${item.id}")
                                    "HABITS" -> navController.navigate("habit_details/${item.id}")
                                    "GOALS" -> navController.navigate("goal_details/${item.id}")
                                    "NOTES" -> navController.navigate("note_editor/${item.id}")
                                }
                            },
                        )
                    }

                    // :feature:tasks
                    composable("tasks") {
                        TasksScreen(
                            tasks = tasks,
                            onToggleTask = vm::toggleTask,
                            onBackClick = { navController.popBackStack() },
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onTaskClick = { navController.navigate("task_details/$it") },
                            onAddTaskClick = { navController.navigate("add_task") },
                        )
                    }
                    composable("task_details/{taskId}") { entry ->
                        val id = entry.arguments?.getString("taskId")
                        val task = tasks.find { it.id == id }
                        TaskDetailsScreen(
                            task = task,
                            onBackClick = { navController.popBackStack() },
                            onToggleComplete = vm::toggleTask,
                            onUpdateDueDate = vm::updateTaskDueDate,
                            onUpdateReminder = vm::updateTaskReminder,
                            onUpdateRepeat = vm::updateTaskRepeat,
                            onAddSubtask = vm::addSubtask,
                            onToggleSubtask = vm::toggleSubtask,
                            onDeleteSubtask = vm::deleteSubtask,
                            onDeleteTask = {
                                vm.deleteTask(it)
                                navController.popBackStack()
                            },
                        )
                    }
                    composable("add_task") {
                        AddTaskScreen(
                            onBackClick = { navController.popBackStack() },
                            onSave = { title, list, priority, due, reminder, repeat, reminderEpochMs ->
                                vm.addTask(title, list, priority, due, reminder, repeat, reminderEpochMs)
                                navController.popBackStack()
                            },
                        )
                    }

                    // :feature:expenses
                    composable("expenses") {
                        ExpensesScreen(
                            currencySymbol = prefs.currencySymbol,
                            transactions = transactions,
                            slices = slices,
                            onBackClick = { navController.popBackStack() },
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onTransactionClick = { navController.navigate("transaction_details/$it") },
                            onBudgetsClick = { navController.navigate("budgets") },
                            onAddTransactionClick = { navController.navigate("add_transaction") },
                        )
                    }
                    composable("add_transaction") {
                        AddTransactionScreen(
                            currencySymbol = prefs.currencySymbol,
                            onBackClick = { navController.popBackStack() },
                            onSave = { title, amount, isIncome, category, payment, note ->
                                vm.addTransaction(title, amount, isIncome, category, payment, note)
                                navController.popBackStack()
                            },
                        )
                    }
                    composable("transaction_details/{txId}") { entry ->
                        val id = entry.arguments?.getString("txId")
                        val tx = transactions.find { it.id == id }
                        TransactionDetailsScreen(
                            currencySymbol = prefs.currencySymbol,
                            tx = tx,
                            onBackClick = { navController.popBackStack() },
                            onEdit = { navController.navigate("add_transaction") },
                            onDelete = {
                                vm.deleteTransaction(it)
                                navController.popBackStack()
                            },
                        )
                    }
                    composable("budgets") {
                        BudgetsScreen(
                            currencySymbol = prefs.currencySymbol,
                            budgets = budgets,
                            onAddBudget = vm::addBudget,
                            onBackClick = { navController.popBackStack() },
                            onManageCategoriesClick = { navController.navigate("categories") },
                        )
                    }
                    composable("categories") {
                        CategoriesManagerScreen(
                            categories = categories,
                            onAddCategory = vm::addCategory,
                            onDeleteCategory = vm::deleteCategory,
                            onBackClick = { navController.popBackStack() },
                        )
                    }

                    // :feature:habits
                    composable("habits") {
                        HabitsScreen(
                            habits = habits,
                            onToggleHabit = vm::toggleHabit,
                            onBackClick = { navController.popBackStack() },
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onHabitClick = { navController.navigate("habit_details/$it") },
                            onAddHabitClick = { navController.navigate("add_habit") },
                        )
                    }
                    composable("habit_details/{habitId}") { entry ->
                        val id = entry.arguments?.getString("habitId")
                        val habit = habits.find { it.id == id }
                        HabitDetailsScreen(
                            habit = habit,
                            onAdjustCount = vm::adjustHabitCount,
                            onToggleToday = vm::toggleHabit,
                            onDeleteHabit = {
                                vm.deleteHabit(it)
                                navController.popBackStack()
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("add_habit") {
                        AddHabitScreen(
                            onBackClick = { navController.popBackStack() },
                            onCreate = { title, type, target, unit, freq, reminder, hour, minute ->
                                vm.addHabit(title, type, target, unit, freq, reminder, hour, minute)
                                navController.popBackStack()
                            },
                        )
                    }

                    // :feature:goals
                    composable("goals") {
                        GoalsScreen(
                            goals = goals,
                            onBackClick = { navController.popBackStack() },
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onGoalClick = { navController.navigate("goal_details/$it") },
                            onAddGoalClick = { navController.navigate("add_goal") },
                        )
                    }
                    composable("goal_details/{goalId}") { entry ->
                        val id = entry.arguments?.getString("goalId")
                        val goal = goals.find { it.id == id }
                        GoalDetailsScreen(
                            goal = goal,
                            onAddProgress = vm::updateGoalProgress,
                            onDeleteGoal = {
                                vm.deleteGoal(it)
                                navController.popBackStack()
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("add_goal") {
                        AddEditGoalScreen(
                            currencySymbol = prefs.currencySymbol,
                            onBackClick = { navController.popBackStack() },
                            onSave = { title, target, starting, category, unit ->
                                vm.addGoal(title, target, starting, category, unit)
                                navController.popBackStack()
                            },
                        )
                    }

                    // :feature:notes
                    composable("notes") {
                        NotesScreen(
                            notes = notes,
                            onTogglePin = vm::toggleNotePinned,
                            onBackClick = { navController.popBackStack() },
                            onTabSelected = navigateTab,
                            onQuickAddClick = { showQuickAdd = true },
                            onNoteClick = { navController.navigate("note_editor/$it") },
                            onNewNoteClick = { navController.navigate("note_editor/new") },
                        )
                    }
                    composable("note_editor/{noteId}") { entry ->
                        val id = entry.arguments?.getString("noteId")
                        val note = if (id == "new") null else notes.find { it.id == id }
                        NoteEditorScreen(
                            note = note,
                            onBackClick = { navController.popBackStack() },
                            onSave = vm::saveNote,
                            onToggleArchive = vm::toggleNoteArchived,
                            onDelete = vm::deleteNote,
                        )
                    }

                    // :feature:settings
                    composable("settings") {
                        SettingsScreen(
                            userName = prefs.displayName,
                            authSubtitle = if (prefs.userEmail.isNotBlank()) prefs.userEmail else "Local profile",
                            themeLabel = prefs.themeMode.label,
                            onBackClick = { navController.popBackStack() },
                            onProfileClick = { navController.navigate("profile_setup") },
                            onAppearanceClick = { navController.navigate("appearance") },
                            onAppPreferencesClick = { navController.navigate("app_preferences") },
                            onNotificationsClick = { navController.navigate("notifications") },
                            onSecurityClick = { navController.navigate("security_privacy") },
                            onCloudSyncClick = { navController.navigate("cloud_sync") },
                            onBackupClick = { navController.navigate("backup_restore") },
                            onLogout = {
                                scope.launch {
                                    runCatching {
                                        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                                    }
                                    vm.logout()
                                    navController.navigate("auth_choice") {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            },
                        )
                    }
                    composable("appearance") {
                        AppearanceScreen(
                            currentTheme = prefs.themeMode,
                            currentAccent = prefs.accentColor,
                            currentTextSize = prefs.textSize,
                            onThemeSelected = vm::setThemeMode,
                            onAccentSelected = vm::setAccentColor,
                            onTextSizeSelected = vm::setTextSize,
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("app_preferences") {
                        AppPreferencesScreen(
                            language = "English",
                            currency = prefs.currency,
                            dateFormat = prefs.dateFormat,
                            weekStartsOn = prefs.weekStartsOn,
                            dashboardLayout = prefs.dashboardLayout,
                            enabledCount = prefs.enabledTrackers.size,
                            onLanguageChange = vm::setLanguage,
                            onCurrencyChange = vm::setCurrency,
                            onDateFormatChange = vm::setDateFormat,
                            onWeekStartsOnChange = vm::setWeekStartsOn,
                            onDashboardLayoutChange = vm::setDashboardLayout,
                            onBackClick = { navController.popBackStack() },
                            onManageTrackersClick = { navController.navigate("choose_trackers") },
                        )
                    }
                    composable("notifications") {
                        val notifPermitted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) == PackageManager.PERMISSION_GRANTED
                        } else {
                            true
                        }
                        NotificationsScreen(
                            taskReminders = prefs.taskReminders,
                            habitReminders = prefs.habitReminders,
                            budgetAlerts = prefs.budgetAlerts,
                            dailySummary = prefs.dailySummary,
                            quietHours = prefs.quietHoursEnabled,
                            notificationsPermitted = notifPermitted,
                            onToggleTask = { vm.updateNotificationPrefs(taskReminders = it) },
                            onToggleHabit = { vm.updateNotificationPrefs(habitReminders = it) },
                            onToggleBudget = { vm.updateNotificationPrefs(budgetAlerts = it) },
                            onToggleDaily = { vm.updateNotificationPrefs(dailySummary = it) },
                            onToggleQuietHours = { vm.updateNotificationPrefs(quietHours = it) },
                            onOpenNotificationSettings = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            },
                            onTestNotification = {
                                NotificationHelper.postNotification(
                                    context = context,
                                    id = 9999,
                                    title = "Universal Tracker",
                                    body = "Test notification delivered successfully!",
                                    respectQuietHours = false,
                                )
                                Toast.makeText(context, "Test notification sent.", Toast.LENGTH_SHORT).show()
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("security_privacy") {
                        val bioStatus = vm.biometricStatus()
                        val bioReason = when (bioStatus) {
                            BiometricStatus.AVAILABLE -> null
                            BiometricStatus.NONE_ENROLLED -> "No fingerprint or biometric enrolled in device settings."
                            BiometricStatus.NO_HARDWARE -> "This device does not have biometric hardware."
                            BiometricStatus.UNAVAILABLE -> "Biometric hardware is currently unavailable."
                        }
                        SecurityPrivacyScreen(
                            appLockEnabled = appLockEnabled,
                            biometricEnabled = biometricEnabled,
                            hasPin = hasPin,
                            biometricAvailable = bioStatus == BiometricStatus.AVAILABLE,
                            biometricUnavailableReason = bioReason,
                            onVerifyCurrentPin = { pin -> vm.verifyPinWithRateLimit(pin) is PinVerifyResult.Success },
                            onSetPin = vm::setPin,
                            onToggleAppLock = vm::setAppLockEnabled,
                            onRequestEnableBiometric = {
                                vm.securityManager.showBiometricPrompt(
                                    activity = this@MainActivity,
                                    title = "Verify fingerprint",
                                    subtitle = "Confirm your biometric to enable Biometric Unlock",
                                    negativeButtonText = "Cancel",
                                    onSuccess = { vm.enableBiometricAfterVerification() },
                                    onFallbackToPin = { reason ->
                                        vm.showMessage(reason ?: "Biometric verification cancelled.")
                                    },
                                )
                            },
                            onDisableBiometric = vm::disableBiometric,
                            onBackClick = { navController.popBackStack() },
                            onRecoveryKeyClick = { navController.navigate("recovery_key") },
                            onDeleteAllConfirmed = {
                                vm.wipeAllAccountData {
                                    navController.navigate("onboarding") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                        )
                    }
                    composable("recovery_key") {
                        RecoveryKeyScreen(
                            recoveryKey = remember { vm.getRecoveryKey() },
                            onBackClick = { navController.popBackStack() },
                            onConfirm = {
                                vm.confirmRecoveryKeySaved()
                                navController.popBackStack()
                            },
                        )
                    }
                    composable("cloud_sync") {
                        CloudSyncScreen(
                            accountLabel = if (prefs.userEmail.isNotBlank()) prefs.userEmail else "Local-only mode",
                            autoSyncEnabled = prefs.autoSyncEnabled,
                            onToggleAutoSync = vm::setAutoSyncEnabled,
                            onSyncNowClick = {
                                vm.showMessage("Cloud sync activates once Firebase Firestore dependencies are synced online.")
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("backup_restore") {
                        BackupRestoreScreen(
                            folderLabel = backupFolderLabel,
                            lastBackupLabel = lastBackupLabel,
                            pendingBackup = pendingBackup,
                            autoBackupEnabled = prefs.autoBackupEnabled,
                            onToggleAutoBackup = vm::setAutoBackupEnabled,
                            onPickFolderClick = launchDocumentsPicker,
                            onCreateBackupClick = { vm.createBackupNow(encrypt = false) },
                            onBackClick = { navController.popBackStack() },
                            onExportClick = { navController.navigate("export_data") },
                            onRestoreClick = { navController.navigate("restore_data") },
                        )
                    }
                    composable("export_data") {
                        ExportDataScreen(
                            onExportClick = { encrypt -> vm.createBackupNow(encrypt = encrypt) },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable("restore_data") {
                        RestoreDataScreen(
                            onBrowseFilesClick = { restorePicker.launch(arrayOf("*/*")) },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                }

                if (showQuickAdd) {
                    QuickAddBottomSheet(
                        onDismiss = { showQuickAdd = false },
                        onMoreOptions = { type ->
                            showQuickAdd = false
                            when (type) {
                                "Expense" -> navController.navigate("add_transaction")
                                "Habit" -> navController.navigate("add_habit")
                                "Goal" -> navController.navigate("add_goal")
                                "Note" -> navController.navigate("note_editor/new")
                                else -> navController.navigate("add_task")
                            }
                        },
                        onSave = { type, title, dueEpochDay ->
                            vm.saveQuickItem(type, title, dueEpochDay)
                            showQuickAdd = false
                        },
                    )
                }
            }
        }
    }
}
