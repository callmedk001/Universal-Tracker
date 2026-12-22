package com.universaltracker.feature.habits

import android.app.TimePickerDialog
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import com.universaltracker.core.ui.components.BottomNavTab
import com.universaltracker.core.ui.components.CardDivider
import com.universaltracker.core.ui.components.HeroBannerCard
import com.universaltracker.core.ui.components.IconBadge
import com.universaltracker.core.ui.components.PrimaryButton
import com.universaltracker.core.ui.components.SecondaryButton
import com.universaltracker.core.ui.components.SectionHeader
import com.universaltracker.core.ui.components.TrackerBottomBar
import com.universaltracker.core.ui.components.TrackerCard
import com.universaltracker.core.ui.components.TrackerCheckbox
import com.universaltracker.core.ui.components.TrackerFilterChip
import com.universaltracker.core.ui.components.TrackerProgressBar
import com.universaltracker.core.ui.components.TrackerTextField
import com.universaltracker.core.ui.components.TrackerTopBar
import com.universaltracker.core.ui.data.MockHabit
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Screen 23: Habits — live Room logs & streaks */
@Composable
fun HabitsScreen(
    habits: List<MockHabit> = emptyList(),
    onToggleHabit: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onHabitClick: (String) -> Unit,
    onAddHabitClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    val done = habits.count { it.isCompletedToday }
    val total = habits.size
    val progress = if (total > 0) done.toFloat() / total.toFloat() else 0f

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Habits", onBackClick = onBackClick, trailingIcon = Icons.Rounded.Add, onTrailingClick = onAddHabitClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                HeroBannerCard(gradientColors = UniversalTrackerTokens.habitHeroGradient) {
                    Text("TODAY", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$done of $total", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Good habits, good days.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                    Spacer(modifier = Modifier.height(14.dp))
                    TrackerProgressBar(progress = progress)
                }
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader(title = "Today's habits", actionLabel = "+ Add", onActionClick = onAddHabitClick)
                Spacer(modifier = Modifier.height(10.dp))
                TrackerCard {
                    if (habits.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No habits yet", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text("Tap + to build your first daily habit.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    } else {
                        habits.forEachIndexed { idx, habit ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onHabitClick(habit.id) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (habit.type == "count" || habit.type == "duration") {
                                    IconBadge(Icons.Rounded.WaterDrop, c.blueBg, c.blueFg)
                                } else {
                                    TrackerCheckbox(habit.isCompletedToday, { onToggleHabit(habit.id) })
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(habit.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text(habit.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                if (habit.type == "count" || habit.type == "duration") {
                                    Text("${habit.currentValue}/${habit.targetValue}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                                } else {
                                    Icon(Icons.Rounded.MoreHoriz, null, tint = c.textSecondary)
                                }
                            }
                            if (idx != habits.lastIndex) CardDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Screen 24: Habit Details — live count & real monthly history */
@Composable
fun HabitDetailsScreen(
    habit: MockHabit?,
    onAdjustCount: (String, Int) -> Unit = { _, _ -> },
    onToggleToday: (String) -> Unit = {},
    onDeleteHabit: (String) -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        val menu = if (habit != null) {
            listOf(
                (if (habit.isCompletedToday) "Reset today" else "Mark done today") to { onToggleToday(habit.id) },
                "Delete habit" to { onDeleteHabit(habit.id) },
            )
        } else emptyList()
        TrackerTopBar(title = "Habit details", onBackClick = onBackClick, menuActions = menu)
        if (habit == null) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Habit not found", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton("Go back", onClick = onBackClick)
            }
            return
        }
        val today = LocalDate.now()
        val month = YearMonth.now()
        val blanks = (month.atDay(1).dayOfWeek.value - 1).coerceAtLeast(0)
        val cells = buildList<Int?> {
            repeat(blanks) { add(null) }
            for (d in 1..month.lengthOfMonth()) add(d)
            while (size % 7 != 0) add(null)
        }.chunked(7)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(habit.title, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${habit.frequency} · ${habit.targetValue} ${habit.unit}", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(modifier = Modifier.height(16.dp))
            HeroBannerCard(gradientColors = UniversalTrackerTokens.habitHeroGradient) {
                Text("CURRENT STREAK 🔥", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("${habit.streakDays} days", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Longest streak: ${habit.longestStreakDays} days", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
            Spacer(modifier = Modifier.height(18.dp))
            SectionHeader(title = "Today", actionLabel = "${habit.currentValue} / ${habit.targetValue} ${habit.unit}", onActionClick = {})
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                TrackerProgressBar(
                    progress = (habit.currentValue.toFloat() / habit.targetValue.coerceAtLeast(1).toFloat()),
                    trackColor = c.accentSoft,
                    fillColor = c.accent,
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (habit.type == "check") {
                    PrimaryButton(
                        text = if (habit.isCompletedToday) "Completed today ✓" else "Mark done today",
                        onClick = { onToggleToday(habit.id) },
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SecondaryButton("−", onClick = { onAdjustCount(habit.id, -1) }, modifier = Modifier.weight(1f))
                        PrimaryButton("+ 1 ${habit.unit}", onClick = { onAdjustCount(habit.id, 1) }, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())))
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                cells.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(modifier = Modifier.weight(1f).height(36.dp))
                            } else {
                                val d = month.atDay(day)
                                val isToday = d == today
                                val isDone = d.toEpochDay() in habit.completedEpochDays
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            when {
                                                isToday -> c.accent
                                                isDone -> c.accentSoft
                                                else -> Color.Transparent
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "$day",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isToday || isDone) FontWeight.SemiBold else FontWeight.Normal),
                                        color = when {
                                            isToday -> Color.White
                                            isDone -> c.accent
                                            else -> c.textPrimary
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton("Delete habit", leadingIcon = Icons.Rounded.Delete, textColor = c.dangerFg, onClick = { onDeleteHabit(habit.id) })
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Screen 25: Add Habit — real TimePickerDialog reminder & validation */
@Composable
fun AddHabitScreen(
    onBackClick: () -> Unit,
    onCreate: (title: String, type: String, target: Int, unit: String, frequency: String, reminder: String, reminderHour: Int?, reminderMinute: Int?) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var trackingType by remember { mutableStateOf("Check off") }
    var targetText by remember { mutableStateOf("1") }
    var unitText by remember { mutableStateOf("times") }
    var reminderLabel by remember { mutableStateOf("Optional") }
    var reminderHour by remember { mutableStateOf<Int?>(null) }
    var reminderMinute by remember { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Add habit", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("Build a new habit", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Start small and stay consistent.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            TrackerTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = "Habit name", placeholder = "e.g. Drink water")
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Tracking type", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Check off", "Count", "Duration").forEach { t ->
                    TrackerFilterChip(t, trackingType == t, {
                        trackingType = t
                        if (t == "Count") { targetText = "8"; unitText = "glasses" }
                        else if (t == "Duration") { targetText = "10"; unitText = "mins" }
                        else { targetText = "1"; unitText = "times" }
                    })
                }
            }
            if (trackingType != "Check off") {
                Spacer(modifier = Modifier.height(14.dp))
                TrackerTextField(
                    value = targetText,
                    onValueChange = { if (it.all(Char::isDigit)) targetText = it },
                    label = "Daily target",
                    placeholder = "e.g. 8",
                )
                Spacer(modifier = Modifier.height(12.dp))
                TrackerTextField(value = unitText, onValueChange = { unitText = it }, label = "Unit", placeholder = "e.g. glasses, mins")
            }
            Spacer(modifier = Modifier.height(14.dp))
            TrackerCard(
                onClick = {
                    val now = LocalTime.now()
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            reminderHour = hour
                            reminderMinute = minute
                            reminderLabel = LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                        },
                        reminderHour ?: now.hour, reminderMinute ?: now.minute, false,
                    ).show()
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Notifications, c.accentSoft, c.accent, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily reminder", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text(reminderLabel, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    if (reminderHour != null) {
                        Text("Clear", color = c.dangerFg, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clickable { reminderHour = null; reminderMinute = null; reminderLabel = "Optional" })
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = "Create habit",
                onClick = {
                    val target = targetText.toIntOrNull() ?: 1
                    if (name.isBlank()) errorMsg = "Habit name is required."
                    else if (target <= 0) errorMsg = "Target must be at least 1."
                    else onCreate(name.trim(), trackingType, target, unitText.trim().ifBlank { "times" }, "Every day", reminderLabel, reminderHour, reminderMinute)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HabitsPreview() {
    UniversalTrackerTheme { HabitsScreen(emptyList(), {}, {}, {}, {}, {}, {}) }
}
