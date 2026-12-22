package com.universaltracker.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.universaltracker.core.ui.components.BrandLogoBox
import com.universaltracker.core.ui.components.CardDivider
import com.universaltracker.core.ui.components.IconBadge
import com.universaltracker.core.ui.components.InfoBanner
import com.universaltracker.core.ui.components.PrimaryButton
import com.universaltracker.core.ui.components.SecondaryButton
import com.universaltracker.core.ui.components.TrackerCard
import com.universaltracker.core.ui.components.TrackerFilterChip
import com.universaltracker.core.ui.components.TrackerSwitch
import com.universaltracker.core.ui.components.TrackerTextField
import com.universaltracker.core.ui.components.TrackerTopBar
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import kotlinx.coroutines.delay

/** Screen 1: Splash */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val c = UniversalTrackerTokens.colors
    LaunchedEffect(Unit) {
        delay(900)
        onFinished()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        BrandLogoBox(size = 96.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Universal\nTracker",
            style = MaterialTheme.typography.displaySmall,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 36.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text("Everything in its place.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
        Spacer(modifier = Modifier.weight(1f))
        Text("Your day. Your data.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

/** Screen 2: Onboarding */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onRestoreExisting: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(c.accentSoft, c.habitBg.copy(alpha = 0.6f), c.successBg.copy(alpha = 0.55f)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg, size = 60.dp, iconSize = 28.dp, cornerRadius = 18.dp)
                IconBadge(Icons.Rounded.Checklist, c.accent, Color.White, size = 78.dp, iconSize = 36.dp, cornerRadius = 22.dp)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(Icons.Rounded.TrackChanges, c.goalBg, c.goalFg, size = 54.dp, iconSize = 26.dp, cornerRadius = 16.dp)
                    IconBadge(Icons.Rounded.LocalFireDepartment, c.habitBg, c.habitFg, size = 50.dp, iconSize = 24.dp, cornerRadius = 16.dp)
                }
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Text("Make room for\nwhat matters.", style = MaterialTheme.typography.displaySmall, color = c.textPrimary, lineHeight = 36.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Tasks, expenses, habits and goals. All in one calm, private space.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
        Spacer(modifier = Modifier.weight(1f))
        PrimaryButton(text = "Get started", onClick = onGetStarted)
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryButton(text = "Restore existing data", leadingIcon = Icons.Rounded.FolderOpen, onClick = onRestoreExisting)
    }
}

/** Screen 3: Auth Choice */
@Composable
fun AuthChoiceScreen(
    onGoogleClick: () -> Unit,
    onEmailClick: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
    authErrorMessage: String? = null,
) {
    val c = UniversalTrackerTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        BrandLogoBox(size = 76.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Make it yours.", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Choose how you want to access your tracker.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onGoogleClick),
            shape = RoundedCornerShape(50),
            color = c.surface,
            border = BorderStroke(1.dp, c.textPrimary.copy(alpha = 0.65f)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Continue with Google", style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryButton(text = "Continue with email", leadingIcon = Icons.Rounded.Email, onClick = onEmailClick)
        Spacer(modifier = Modifier.height(22.dp))
        PrimaryButton(text = "Continue without account", leadingIcon = Icons.Rounded.Smartphone, onClick = onContinueWithoutAccount)
        if (!authErrorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            InfoBanner(text = authErrorMessage, icon = Icons.Rounded.Lock)
        }
        Spacer(modifier = Modifier.height(14.dp))
        InfoBanner(
            text = "Your personal data stays on this device unless you enable cloud sync.",
            icon = Icons.Rounded.VerifiedUser,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "By continuing, you agree to the Terms and Privacy Policy.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Screen 4: Email Sign-In (Existing Users Only + Forgot Password) */
@Composable
fun EmailSignInScreen(
    onBackClick: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit = {},
    isLoading: Boolean = false,
    authStatusMessage: String? = null,
) {
    val c = UniversalTrackerTokens.colors
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .navigationBarsPadding(),
    ) {
        TrackerTopBar(title = "Email sign in", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text("Sign in to your account", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("For existing registered Universal Tracker email users.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(24.dp))
            TrackerTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null },
                label = "Email address",
                placeholder = "you@example.com",
                trailingIcon = { Icon(Icons.Rounded.Email, null, tint = c.textSecondary) },
            )
            Spacer(modifier = Modifier.height(16.dp))
            TrackerTextField(
                value = password,
                onValueChange = { password = it; errorMsg = null },
                label = "Password",
                placeholder = "Enter password",
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = c.textSecondary,
                        )
                    }
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Forgot password?",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.accent,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onForgotPassword(email.trim()) },
            )
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            if (!authStatusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                InfoBanner(text = authStatusMessage, icon = Icons.Rounded.Lock)
            }
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(
                text = if (isLoading) "Signing in..." else "Sign in",
                enabled = !isLoading,
                onClick = {
                    val trimmed = email.trim()
                    when {
                        !trimmed.contains("@") || !trimmed.contains(".") ->
                            errorMsg = "Please enter a valid email address."
                        password.length < 6 ->
                            errorMsg = "Password must be at least 6 characters."
                        else -> onSignIn(trimmed, password)
                    }
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 5: Email Verification (Firebase built-in verification link) */
@Composable
fun EmailVerificationScreen(
    email: String = "",
    onBackClick: () -> Unit,
    onResendClick: () -> Unit = {},
    onVerified: () -> Unit,
    statusMessage: String? = null,
) {
    val c = UniversalTrackerTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .navigationBarsPadding(),
    ) {
        TrackerTopBar(title = "Email verification", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            BrandLogoBox(size = 84.dp, icon = Icons.Rounded.Email)
            Spacer(modifier = Modifier.height(28.dp))
            Text("Check your inbox", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (email.isNotBlank()) "We sent a verification link to $email. Open it and then tap the button below." else "Open the verification link in your inbox and tap below.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
            if (!statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                InfoBanner(text = statusMessage, icon = Icons.Rounded.Lock)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row {
                Text("Did not receive an email? ", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                Text(
                    "Resend",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.accent,
                    modifier = Modifier.clickable(onClick = onResendClick),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(text = "I verified my email", onClick = onVerified)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 6: Profile Setup */
@Composable
fun ProfileSetupScreen(
    initialName: String = "",
    initialCurrency: String = "INR (₹)",
    initialLanguage: String = "English",
    onBackClick: () -> Unit,
    onContinue: (name: String, currency: String, language: String) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var name by remember { mutableStateOf(initialName) }
    var currency by remember { mutableStateOf(initialCurrency) }
    var language by remember { mutableStateOf(initialLanguage) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .navigationBarsPadding(),
    ) {
        TrackerTopBar(title = "Profile setup", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text("Make it yours", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("A few preferences to personalize your space. ✨", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(c.accentSoft),
                contentAlignment = Alignment.Center,
            ) {
                val parts = name.trim().split(" ").filter { it.isNotBlank() }
                val initials = when {
                    parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
                    parts.size == 1 -> parts[0].take(2)
                    else -> "UT"
                }.uppercase()
                Text(initials, style = MaterialTheme.typography.titleLarge, color = c.accent)
            }
            Spacer(modifier = Modifier.height(20.dp))
            TrackerTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = "Your name",
                placeholder = "Enter your name",
            )
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Currency", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("INR (₹)", "USD ($)", "EUR (€)").forEach { cur ->
                    TrackerFilterChip(cur, currency == cur, { currency = cur })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Language", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerFilterChip("English", true, {})
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = "Continue",
                onClick = {
                    if (name.isBlank()) errorMsg = "Please enter your name."
                    else onContinue(name.trim(), currency, language)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 7: Choose Trackers */
@Composable
fun ChooseTrackersScreen(
    initialEnabled: Set<String> = setOf("tasks", "expenses", "habits", "goals", "notes"),
    onBackClick: () -> Unit,
    onContinue: (Set<String>) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    data class TrackerOption(val key: String, val title: String, val subtitle: String, val icon: ImageVector)
    val options = listOf(
        TrackerOption("tasks", "Tasks", "Organize the day", Icons.Rounded.Checklist),
        TrackerOption("expenses", "Expenses", "Track everyday spending", Icons.Rounded.AccountBalanceWallet),
        TrackerOption("habits", "Habits", "Build consistency", Icons.Rounded.LocalFireDepartment),
        TrackerOption("goals", "Goals", "Make small steps count", Icons.Rounded.TrackChanges),
        TrackerOption("notes", "Notes", "Capture ideas", Icons.Rounded.Description),
    )
    val states = remember {
        mutableStateMapOf<String, Boolean>().apply {
            options.forEach { put(it.key, it.key in initialEnabled) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Choose trackers", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 10.dp),
        ) {
            Text("Choose what matters", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Enable the trackers you want to see on your dashboard.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            TrackerCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                options.forEachIndexed { idx, opt ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBadge(opt.icon, c.accentSoft, c.accent, size = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(opt.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text(opt.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        TrackerSwitch(checked = states[opt.key] == true, onCheckedChange = { states[opt.key] = it })
                    }
                    if (idx != options.lastIndex) CardDivider()
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner(text = "You can change this anytime in Settings.", icon = Icons.Rounded.Tune)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = "Continue",
                onClick = {
                    val selected = states.filterValues { it }.keys.toSet()
                    onContinue(if (selected.isEmpty()) setOf("tasks") else selected)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 8: Mandatory Local Storage Folder Setup */
@Composable
fun StorageSetupScreen(
    selectedFolderLabel: String = "Not selected",
    isFolderReady: Boolean = false,
    isInitializing: Boolean = false,
    errorMessage: String? = null,
    existingBackupDetected: Boolean = false,
    onBackClick: () -> Unit,
    onChooseFolderClick: () -> Unit,
    onRestoreExistingBackup: () -> Unit = {},
    onDismissExistingBackupPrompt: () -> Unit = {},
    onContinueToHome: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors

    if (existingBackupDetected) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissExistingBackupPrompt,
            title = { Text("Existing backup found") },
            text = { Text("This folder already contains a Universal Tracker backup. Would you like to restore your previous records instead of starting empty?") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = onRestoreExistingBackup) {
                    Text("Restore backup")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = onDismissExistingBackupPrompt) {
                    Text("Keep current")
                }
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Storage setup", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 10.dp),
        ) {
            BrandLogoBox(size = 76.dp, icon = Icons.Rounded.FolderOpen)
            Spacer(modifier = Modifier.height(20.dp))
            Text("Your data, your storage.", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Choose a folder (such as Documents/UniversalTracker) to store automatic CSV exports and JSON backups outside the app.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.textSecondary,
            )
            Spacer(modifier = Modifier.height(18.dp))

            TrackerCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Description, c.accentSoft, c.accent, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CSV data exports", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("Spreadsheet-ready UTF-8 CSVs in data/", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
                CardDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Shield, c.successBg, c.successFg, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("JSON full backup", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("Complete recoverable snapshot in backup/", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
                CardDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        Icons.Rounded.FolderOpen,
                        if (isFolderReady) c.successBg else c.accentSoft,
                        if (isFolderReady) c.successFg else c.accent,
                        size = 40.dp,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Selected folder", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text(
                            when {
                                isInitializing -> "Initializing storage..."
                                isFolderReady -> "$selectedFolderLabel (Ready)"
                                else -> selectedFolderLabel
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isFolderReady) c.successFg else c.textSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            InfoBanner(
                text = "Ordinary CSV and JSON files can be read outside this app. Use encrypted .utbak exports for sensitive backups.",
                icon = Icons.Rounded.Lock,
            )

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(20.dp))
            SecondaryButton(
                text = if (isInitializing) "Initializing..." else if (isFolderReady) "Change Storage Folder" else "Choose Storage Folder",
                leadingIcon = Icons.Rounded.FolderOpen,
                onClick = onChooseFolderClick,
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = "Continue to Home",
                enabled = isFolderReady && !isInitializing,
                onClick = onContinueToHome,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() {
    UniversalTrackerTheme { SplashScreen(onFinished = {}) }
}
