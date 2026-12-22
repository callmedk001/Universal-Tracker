package com.universaltracker.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.universaltracker.core.ui.components.BrandLogoBox
import com.universaltracker.core.ui.components.CardDivider
import com.universaltracker.core.ui.components.HeroBannerCard
import com.universaltracker.core.ui.components.IconBadge
import com.universaltracker.core.ui.components.InfoBanner
import com.universaltracker.core.ui.components.PrimaryButton
import com.universaltracker.core.ui.components.SecondaryButton
import com.universaltracker.core.ui.components.TrackerCard
import com.universaltracker.core.ui.components.TrackerCheckbox
import com.universaltracker.core.ui.components.TrackerFilterChip
import com.universaltracker.core.ui.components.TrackerSwitch
import com.universaltracker.core.ui.components.TrackerTopBar
import com.universaltracker.core.ui.theme.AppAccentColor
import com.universaltracker.core.ui.theme.AppTextSize
import com.universaltracker.core.ui.theme.AppThemeMode
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens

/** Screen 31: Settings */
@Composable
fun SettingsScreen(
    userName: String = "Friend",
    authSubtitle: String = "Local profile",
    themeLabel: String = "Light / Normal",
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit = {},
    onAppearanceClick: () -> Unit,
    onAppPreferencesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onCloudSyncClick: () -> Unit,
    onBackupClick: () -> Unit,
    onLogout: () -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    var showLogoutDialog by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Settings", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            TrackerCard(onClick = onProfileClick) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val initials = userName.trim().split(" ").filter { it.isNotBlank() }.let { parts ->
                        when {
                            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
                            parts.size == 1 -> parts[0].take(2)
                            else -> "UT"
                        }
                    }.uppercase()
                    Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(c.accentSoft), contentAlignment = Alignment.Center) {
                        Text(initials, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.accent)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userName, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                        Text(authSubtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.Palette, "Appearance", themeLabel, onAppearanceClick)
                CardDivider()
                SettingsRow(Icons.Rounded.Tune, "App preferences", "Language, currency", onAppPreferencesClick)
                CardDivider()
                SettingsRow(Icons.Rounded.Notifications, "Notifications", "Reminders & quiet hours", onNotificationsClick)
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Data & security", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.Shield, "Security & privacy", null, onSecurityClick)
                CardDivider()
                SettingsRow(Icons.Rounded.CloudQueue, "Cloud sync", "Optional", onCloudSyncClick)
                CardDivider()
                SettingsRow(Icons.Rounded.FolderOpen, "Backup & restore", null, onBackupClick)
            }
            Spacer(modifier = Modifier.height(22.dp))
            TrackerCard(onClick = { showLogoutDialog = true }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Log Out", tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Log Out", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                ) {
                    Text("Log Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

/** Screen 32: Appearance — persisted via AppPreferencesStore */
@Composable
fun AppearanceScreen(
    currentTheme: AppThemeMode,
    currentAccent: AppAccentColor,
    currentTextSize: AppTextSize,
    onThemeSelected: (AppThemeMode) -> Unit,
    onAccentSelected: (AppAccentColor) -> Unit,
    onTextSizeSelected: (AppTextSize) -> Unit,
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Appearance", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Choose your theme", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Pick a look that feels right for you.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ThemePreviewCard("Light / Normal", AppThemeMode.LIGHT, currentTheme == AppThemeMode.LIGHT, { onThemeSelected(AppThemeMode.LIGHT) }, Modifier.weight(1f))
                ThemePreviewCard("Dark", AppThemeMode.DARK, currentTheme == AppThemeMode.DARK, { onThemeSelected(AppThemeMode.DARK) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ThemePreviewCard("AMOLED Black", AppThemeMode.AMOLED, currentTheme == AppThemeMode.AMOLED, { onThemeSelected(AppThemeMode.AMOLED) }, Modifier.weight(1f))
                ThemePreviewCard("System default", AppThemeMode.SYSTEM, currentTheme == AppThemeMode.SYSTEM, { onThemeSelected(AppThemeMode.SYSTEM) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Accent color", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AppAccentColor.entries.forEach { accent ->
                    val selected = accent == currentAccent
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent.primary)
                            .then(if (selected) Modifier.border(3.dp, c.textPrimary.copy(alpha = 0.7f), CircleShape) else Modifier)
                            .clickable { onAccentSelected(accent) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Text size", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppTextSize.entries.forEach { size ->
                    TrackerFilterChip(size.label, currentTextSize == size, { onTextSizeSelected(size) })
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(label: String, mode: AppThemeMode, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = UniversalTrackerTokens.colors
    val cardBg = when (mode) {
        AppThemeMode.LIGHT, AppThemeMode.SYSTEM -> Color.White
        AppThemeMode.DARK -> Color(0xFF1A1E2A)
        AppThemeMode.AMOLED -> Color.Black
    }
    val headerColor = if (mode == AppThemeMode.DARK || mode == AppThemeMode.AMOLED) Color.White else Color(0xFF141624)
    val rowBg = if (mode == AppThemeMode.DARK || mode == AppThemeMode.AMOLED) Color(0xFF232736) else Color(0xFFF3F2F8)
    val rowText = if (mode == AppThemeMode.DARK || mode == AppThemeMode.AMOLED) Color(0xFFD0D3E2) else Color(0xFF4A4E68)
    TrackerCard(modifier = modifier, onClick = onClick, borderColor = if (selected) c.accent else c.border) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cardBg).padding(10.dp)) {
            Text("Good morning", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = headerColor)
            Spacer(modifier = Modifier.height(6.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(c.accent).padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text("Today's focus", fontSize = 8.sp, color = Color.White.copy(alpha = 0.85f))
                Text("Tasks", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(rowBg).padding(4.dp)) {
                Text("✓ Stay organized", fontSize = 8.sp, color = rowText)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Screen 33: App Preferences — English-only, real Date Format, Week Starts On & Dashboard Layout */
@Composable
fun AppPreferencesScreen(
    language: String = "English",
    currency: String = "INR (₹)",
    dateFormat: String = "DD/MM/YYYY",
    weekStartsOn: String = "Monday",
    dashboardLayout: String = "Standard",
    enabledCount: Int = 5,
    onLanguageChange: (String) -> Unit = {},
    onCurrencyChange: (String) -> Unit = {},
    onDateFormatChange: (String) -> Unit = {},
    onWeekStartsOnChange: (String) -> Unit = {},
    onDashboardLayoutChange: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onManageTrackersClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "App preferences", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("General", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.Language, "Language", "English (default)", {})
                CardDivider()
                Text("Currency", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("INR (₹)", "USD ($)", "EUR (€)").forEach { cur -> TrackerFilterChip(cur, currency == cur, { onCurrencyChange(cur) }) }
                }
                CardDivider()
                Text("Date format", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DD/MM/YYYY", "MM/DD/YYYY").forEach { f ->
                            TrackerFilterChip(f, dateFormat == f, { onDateFormatChange(f) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("YYYY-MM-DD", "DD MMM YYYY").forEach { f ->
                            TrackerFilterChip(f, dateFormat == f, { onDateFormatChange(f) })
                        }
                    }
                }
                CardDivider()
                Text("Week starts on", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Monday", "Sunday").forEach { d ->
                        TrackerFilterChip(d, weekStartsOn == d, { onWeekStartsOnChange(d) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Personalization", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.GridView, "Manage trackers", "$enabledCount enabled", onManageTrackersClick)
                CardDivider()
                Text("Dashboard layout", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Standard", "Compact", "Focus").forEach { l ->
                        TrackerFilterChip(l, dashboardLayout == l, { onDashboardLayoutChange(l) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Screen 34: Notifications — persisted */
@Composable
fun NotificationsScreen(
    taskReminders: Boolean = true,
    habitReminders: Boolean = true,
    budgetAlerts: Boolean = true,
    dailySummary: Boolean = false,
    quietHours: Boolean = true,
    notificationsPermitted: Boolean = true,
    onToggleTask: (Boolean) -> Unit = {},
    onToggleHabit: (Boolean) -> Unit = {},
    onToggleBudget: (Boolean) -> Unit = {},
    onToggleDaily: (Boolean) -> Unit = {},
    onToggleQuietHours: (Boolean) -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onTestNotification: () -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Notifications", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            if (!notificationsPermitted) {
                SecondaryButton(
                    text = "Enable Notifications",
                    leadingIcon = Icons.Rounded.Notifications,
                    onClick = onOpenNotificationSettings,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            InfoBanner("Reminders work on your device, even when you are offline.", Icons.Rounded.Notifications)
            Spacer(modifier = Modifier.height(16.dp))
            TrackerCard {
                SettingsToggleRow(Icons.Rounded.Checklist, "Task reminders", "Due dates and deadlines", taskReminders, onToggleTask)
                CardDivider()
                SettingsToggleRow(Icons.Rounded.LocalFireDepartment, "Habit reminders", "Daily habit schedule", habitReminders, onToggleHabit)
                CardDivider()
                SettingsToggleRow(Icons.Rounded.AccountBalanceWallet, "Budget alerts", "Spending limit warnings", budgetAlerts, onToggleBudget)
                CardDivider()
                SettingsToggleRow(Icons.Rounded.BarChart, "Daily summary", "Evening overview", dailySummary, onToggleDaily)
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Quiet hours", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsToggleRow(Icons.Rounded.NightlightRound, "Do not disturb", "10 PM – 7 AM", quietHours, onToggleQuietHours)
            }
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = "Test Notification",
                onClick = onTestNotification,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** Screen 35: Security & Privacy — Biometric-first setup, PIN creation/change, & auth-guarded disable */
@Composable
fun SecurityPrivacyScreen(
    appLockEnabled: Boolean = false,
    biometricEnabled: Boolean = false,
    hasPin: Boolean = false,
    biometricAvailable: Boolean = true,
    biometricUnavailableReason: String? = null,
    onVerifyCurrentPin: (String) -> Boolean = { true },
    onSetPin: (String) -> Unit = {},
    onToggleAppLock: (Boolean) -> Unit = {},
    onRequestEnableBiometric: () -> Unit = {},
    onDisableBiometric: () -> Unit = {},
    onBackClick: () -> Unit,
    onRecoveryKeyClick: () -> Unit,
    onDeleteAllConfirmed: () -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    var showWipeDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<String?>(null) } // "enable_lock", "enable_bio", "change_pin"
    var verifyAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var verifyPinInput by remember { mutableStateOf("") }
    var verifyPinError by remember { mutableStateOf<String?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinConfirm by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Require current PIN before disabling App Lock / Biometric or changing PIN
    if (verifyAction != null) {
        AlertDialog(
            onDismissRequest = { verifyAction = null; verifyPinInput = ""; verifyPinError = null },
            title = { Text("Confirm current PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your current PIN to modify security settings.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    com.universaltracker.core.ui.components.TrackerTextField(
                        value = verifyPinInput,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { verifyPinInput = it; verifyPinError = null } },
                        placeholder = "Current PIN",
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                    if (verifyPinError != null) {
                        Text(verifyPinError!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (onVerifyCurrentPin(verifyPinInput)) {
                            val act = verifyAction
                            verifyAction = null
                            verifyPinInput = ""
                            verifyPinError = null
                            act?.invoke()
                        } else {
                            verifyPinError = "Incorrect PIN."
                        }
                    },
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { verifyAction = null; verifyPinInput = ""; verifyPinError = null }) { Text("Cancel") }
            },
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; pinError = null; pinInput = ""; pinConfirm = ""; pendingAction = null },
            title = {
                Text(
                    when (pendingAction) {
                        "enable_bio" -> "Set fallback PIN first"
                        "change_pin" -> "Change PIN"
                        else -> "Create App Lock PIN"
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pendingAction == "enable_bio") {
                        Text(
                            "App Lock with a fallback PIN is required when Biometric Unlock is enabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                        )
                    }
                    com.universaltracker.core.ui.components.TrackerTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pinInput = it; pinError = null } },
                        placeholder = "Enter 4–6 digit PIN",
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                    com.universaltracker.core.ui.components.TrackerTextField(
                        value = pinConfirm,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pinConfirm = it; pinError = null } },
                        placeholder = "Confirm PIN",
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                    if (pinError != null) {
                        Text(pinError!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            pinInput.length < 4 -> pinError = "PIN must be at least 4 digits."
                            pinInput != pinConfirm -> pinError = "PINs do not match."
                            else -> {
                                onSetPin(pinInput)
                                when (pendingAction) {
                                    "enable_lock" -> onToggleAppLock(true)
                                    "enable_bio" -> {
                                        onToggleAppLock(true)
                                        onRequestEnableBiometric()
                                    }
                                }
                                showPinDialog = false
                                pendingAction = null
                                pinInput = ""; pinConfirm = ""; pinError = null
                            }
                        }
                    },
                ) { Text("Save PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; pendingAction = null; pinInput = ""; pinConfirm = ""; pinError = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("Delete all data?") },
            text = { Text("This will permanently erase all tasks, expenses, habits, goals, notes, and local settings from this device.") },
            confirmButton = {
                TextButton(onClick = { showWipeDialog = false; onDeleteAllConfirmed() }) {
                    Text("Delete", color = c.dangerFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) { Text("Cancel") }
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Security & privacy", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            HeroBannerCard(gradientColors = UniversalTrackerTokens.purpleHeroGradient) {
                Text("PRIVACY", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Your data is yours.", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Biometric-first unlock with secure PIN fallback.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
            }
            if (!localError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                InfoBanner(localError!!, Icons.Rounded.Warning)
            }
            Spacer(modifier = Modifier.height(18.dp))
            TrackerCard {
                SettingsToggleRow(
                    Icons.Rounded.Lock,
                    "App lock",
                    if (appLockEnabled) "PIN required on open" else "Require authentication",
                    appLockEnabled,
                ) { turnOn ->
                    localError = null
                    if (turnOn) {
                        if (!hasPin) {
                            pendingAction = "enable_lock"
                            showPinDialog = true
                        } else {
                            onToggleAppLock(true)
                        }
                    } else {
                        if (hasPin) verifyAction = { onToggleAppLock(false) } else onToggleAppLock(false)
                    }
                }
                CardDivider()
                SettingsToggleRow(
                    Icons.Rounded.Fingerprint,
                    "Biometric unlock",
                    if (biometricEnabled) "Fingerprint launches first on open" else biometricUnavailableReason ?: "Use fingerprint",
                    biometricEnabled,
                ) { turnOn ->
                    localError = null
                    if (turnOn) {
                        if (!biometricAvailable) {
                            localError = biometricUnavailableReason ?: "Biometric authentication is not available on this device."
                        } else if (!hasPin) {
                            pendingAction = "enable_bio"
                            showPinDialog = true
                        } else {
                            onRequestEnableBiometric()
                        }
                    } else {
                        if (hasPin) verifyAction = { onDisableBiometric() } else onDisableBiometric()
                    }
                }
                CardDivider()
                SettingsRow(
                    Icons.Rounded.Key,
                    if (hasPin) "Change PIN" else "Set PIN",
                    if (hasPin) "PBKDF2 protected" else "Not set",
                    {
                        if (hasPin) {
                            verifyAction = { pendingAction = "change_pin"; showPinDialog = true }
                        } else {
                            pendingAction = "change_pin"
                            showPinDialog = true
                        }
                    },
                )
                CardDivider()
                SettingsRow(Icons.Rounded.Shield, "Recovery key", "AES-256-GCM key", onRecoveryKeyClick)
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Data rights", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.Delete, "Delete account / data", "Erase all local records", { showWipeDialog = true }, badgeBg = c.dangerBg, badgeFg = c.dangerFg)
            }
        }
    }
}

/** Screen 36: Recovery Key — real generated key from SecurityManager */
@Composable
fun RecoveryKeyScreen(
    recoveryKey: String = "",
    onBackClick: () -> Unit,
    onConfirm: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var revealed by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Recovery key", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp)) {
            BrandLogoBox(size = 72.dp, icon = Icons.Rounded.Key)
            Spacer(modifier = Modifier.height(22.dp))
            Text("Keep your recovery key safe", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("You need this key to encrypt and restore private backups.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(22.dp))
            TrackerCard {
                Text(
                    if (revealed) recoveryKey.ifBlank { "Generating..." } else "••••-••••-••••\n••••-••••-••••",
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.sp),
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = if (revealed) "Hide recovery key" else "Show recovery key",
                    leadingIcon = Icons.Rounded.Visibility,
                    onClick = { revealed = !revealed },
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner("We cannot recover an encryption key you lose. Save a copy somewhere secure.", Icons.Rounded.Warning)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { saved = !saved }) {
                TrackerCheckbox(saved, { saved = it })
                Spacer(modifier = Modifier.width(12.dp))
                Text("I saved my recovery key", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            }
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(text = "Confirm recovery setup", enabled = saved, onClick = onConfirm)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 37: Cloud Sync — honest status */
@Composable
fun CloudSyncScreen(
    accountLabel: String = "Local-only mode",
    autoSyncEnabled: Boolean = false,
    onToggleAutoSync: (Boolean) -> Unit = {},
    onSyncNowClick: () -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Cloud sync", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            HeroBannerCard(gradientColors = UniversalTrackerTokens.deepPurpleHeroGradient) {
                Text("SYNC STATUS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Offline first", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("All data is stored locally in Room SQLite.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
            Spacer(modifier = Modifier.height(18.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.AccountCircle, "Account", accountLabel, {})
                CardDivider()
                SettingsRow(Icons.Rounded.CloudDone, "Firebase project", "universal--tracker (pending online SDK sync)", {})
                CardDivider()
                SettingsToggleRow(Icons.Rounded.CloudQueue, "Automatic sync", "When Firebase is connected", autoSyncEnabled, onToggleAutoSync)
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner("Core trackers work 100% offline with zero Firestore reads on normal use.", Icons.Rounded.VerifiedUser)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(text = "Sync now", leadingIcon = Icons.Rounded.Sync, onClick = onSyncNowClick)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 38: Backup & Restore — real SAF folder picker, pending status & atomic backup */
@Composable
fun BackupRestoreScreen(
    folderLabel: String = "Not selected",
    lastBackupLabel: String = "No backup yet",
    pendingBackup: Boolean = false,
    autoBackupEnabled: Boolean = false,
    onToggleAutoBackup: (Boolean) -> Unit = {},
    onPickFolderClick: () -> Unit = {},
    onCreateBackupClick: () -> Unit = {},
    onBackClick: () -> Unit,
    onExportClick: () -> Unit,
    onRestoreClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Backup & restore", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            TrackerCard {
                SettingsRow(Icons.Rounded.FolderOpen, "Current storage folder", folderLabel, onPickFolderClick)
                CardDivider()
                SettingsToggleRow(Icons.Rounded.Schedule, "Automatic backup", "Auto-export on every change", autoBackupEnabled, onToggleAutoBackup)
                CardDivider()
                SettingsRow(Icons.Rounded.VerifiedUser, "Last successful backup", lastBackupLabel, {})
                CardDivider()
                SettingsRow(
                    Icons.Rounded.Sync,
                    "Export status",
                    if (pendingBackup) "Pending export — tap Backup Now" else "Up to date",
                    onCreateBackupClick,
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("Your data", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                SettingsRow(Icons.Rounded.Download, "Export data", "CSV, JSON or encrypted archive", onExportClick)
                CardDivider()
                SettingsRow(Icons.Rounded.Upload, "Restore existing backup", "Choose an existing file", onRestoreClick)
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner("Ordinary CSV and JSON files in your selected folder can be read outside the app and remain after uninstall.", Icons.Rounded.Info)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(text = "Backup now", onClick = onCreateBackupClick)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 39: Export Data — wired to real BackupManager */
@Composable
fun ExportDataScreen(
    onExportClick: (encrypt: Boolean) -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var format by remember { mutableStateOf("CSV") }
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Export data", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Take your data with you", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Exports CSVs, JSON, and optional encrypted .utbak archive.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            Text("File format", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                FormatRow(Icons.Rounded.TableChart, "CSV", "Spreadsheet-ready UTF-8", format == "CSV") { format = "CSV" }
                CardDivider()
                FormatRow(Icons.Rounded.DataObject, "JSON", "Structured full backup", format == "JSON") { format = "JSON" }
                CardDivider()
                FormatRow(Icons.Rounded.Lock, "Encrypted archive", "AES-256-GCM .utbak", format == "ARCHIVE") { format = "ARCHIVE" }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(text = "Export data", leadingIcon = Icons.Rounded.Download, onClick = { onExportClick(format == "ARCHIVE") })
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 40: Restore Data — wired to real SAF OpenDocument */
@Composable
fun RestoreDataScreen(
    onBrowseFilesClick: () -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Restore data", onBackClick = onBackClick)
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp)) {
            BrandLogoBox(size = 72.dp, icon = Icons.Rounded.FolderOpen)
            Spacer(modifier = Modifier.height(22.dp))
            Text("Restore your tracker", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Select a universal_tracker_backup.json or .utbak archive.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(22.dp))
            TrackerCard {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Restore, null, tint = c.textSecondary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Choose a backup file", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("JSON or encrypted .utbak archive", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    SecondaryButton(text = "Browse files", leadingIcon = Icons.Rounded.FolderOpen, onClick = onBrowseFilesClick)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner("Your current records will merge safely with restored data.", Icons.Rounded.VerifiedUser)
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    badgeBg: Color = UniversalTrackerTokens.colors.accentSoft,
    badgeFg: Color = UniversalTrackerTokens.colors.accent,
) {
    val c = UniversalTrackerTokens.colors
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, badgeBg, badgeFg, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
    }
}

@Composable
private fun SettingsToggleRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = UniversalTrackerTokens.colors
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, c.accentSoft, c.accent, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        TrackerSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun FormatRow(icon: ImageVector, title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val c = UniversalTrackerTokens.colors
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, c.accentSoft, c.accent, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        if (selected) {
            Text("Selected", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
        } else {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    UniversalTrackerTheme { SettingsScreen(onBackClick = {}, onAppearanceClick = {}, onAppPreferencesClick = {}, onNotificationsClick = {}, onSecurityClick = {}, onCloudSyncClick = {}, onBackupClick = {}) }
}
