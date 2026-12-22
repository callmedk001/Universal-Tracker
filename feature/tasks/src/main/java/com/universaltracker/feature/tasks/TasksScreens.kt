package com.universaltracker.feature.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.ZonedDateTime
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
import com.universaltracker.core.ui.data.MockTask
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Screen 14: Tasks — live Room CRUD */
@Composable
fun TasksScreen(
    tasks: List<MockTask> = emptyList(),
    onToggleTask: (String, Boolean) -> Unit = { _, _ -> },
    onBackClick: () -> Unit,
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onAddTaskClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var filter by remember { mutableStateOf("All") }
    val today = LocalDate.now().toEpochDay()
    val filtered = when (filter) {
        "Today" -> tasks.filter { it.dueDateEpochDay == today }
        "Upcoming" -> tasks.filter { val due = it.dueDateEpochDay; !it.isCompleted && (due == null || due > today) }
        "Done" -> tasks.filter { it.isCompleted }
        else -> tasks
    }
    val doneCount = tasks.count { it.isCompleted }
    val totalCount = tasks.size
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
    val listCounts = tasks.groupBy { it.listName }.mapValues { it.value.size }

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Tasks", onBackClick = onBackClick, trailingIcon = Icons.Rounded.Add, onTrailingClick = onAddTaskClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Today", "Upcoming", "Done").forEach { f ->
                        TrackerFilterChip(f, filter == f, { filter = f })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                HeroBannerCard(gradientColors = UniversalTrackerTokens.purpleHeroGradient) {
                    Text(
                        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$doneCount / $totalCount", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tasks completed", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                    Spacer(modifier = Modifier.height(14.dp))
                    TrackerProgressBar(progress = progress)
                }
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader(title = filter, actionLabel = "+ Add", onActionClick = onAddTaskClick)
                Spacer(modifier = Modifier.height(10.dp))
                TrackerCard {
                    if (filtered.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No tasks here", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text("Tap + to create a new task.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    } else {
                        filtered.forEachIndexed { idx, task ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onTaskClick(task.id) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TrackerCheckbox(checked = task.isCompleted, onCheckedChange = { onToggleTask(task.id, it) })
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text(task.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Icon(Icons.Rounded.MoreHoriz, null, tint = c.textSecondary)
                            }
                            if (idx != filtered.lastIndex) CardDivider()
                        }
                    }
                }
                if (listCounts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    SectionHeader(title = "Lists")
                    Spacer(modifier = Modifier.height(10.dp))
                    TrackerCard {
                        listCounts.entries.forEachIndexed { idx, (listName, count) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.Folder, c.accentSoft, c.accent)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(listName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("$count tasks", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                            }
                            if (idx != listCounts.size - 1) CardDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Screen 15: Task Details — real Due Date picker, Time picker Reminder, Repeat menu, Subtasks CRUD & 3-dot menu */
@Composable
fun TaskDetailsScreen(
    task: MockTask?,
    onBackClick: () -> Unit,
    onToggleComplete: (String, Boolean) -> Unit = { _, _ -> },
    onUpdateDueDate: (String, Long?) -> Unit = { _, _ -> },
    onUpdateReminder: (String, String, Long?) -> Unit = { _, _, _ -> },
    onUpdateRepeat: (String, String) -> Unit = { _, _ -> },
    onAddSubtask: (String, String) -> Unit = { _, _ -> },
    onToggleSubtask: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteSubtask: (String) -> Unit = {},
    onDeleteTask: (String) -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    val context = LocalContext.current
    var newSubtask by remember { mutableStateOf("") }
    var repeatMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        val topMenu = if (task != null) {
            listOf(
                (if (task.isCompleted) "Reopen task" else "Mark complete") to { onToggleComplete(task.id, !task.isCompleted) },
                "Clear due date" to { onUpdateDueDate(task.id, null) },
                "Clear reminder" to { onUpdateReminder(task.id, "Optional", null) },
                "Delete task" to { onDeleteTask(task.id) },
            )
        } else emptyList()
        TrackerTopBar(title = "Task details", onBackClick = onBackClick, menuActions = topMenu)
        if (task == null) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Task not found", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton("Go back", onClick = onBackClick)
            }
            return
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(task.title, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${task.listName} · ${task.dueDate}", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerFilterChip("${task.priority} priority", true, {})
                TrackerFilterChip(if (task.isCompleted) "Completed" else "In progress", false, {})
            }
            Spacer(modifier = Modifier.height(18.dp))
            TrackerCard {
                DetailRow(Icons.Rounded.CalendarMonth, c.accentSoft, c.accent, "Due date", task.dueDate) {
                    val base = task.dueDateEpochDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            onUpdateDueDate(task.id, LocalDate.of(year, month + 1, day).toEpochDay())
                        },
                        base.year, base.monthValue - 1, base.dayOfMonth,
                    ).show()
                }
                CardDivider()
                DetailRow(Icons.Rounded.Notifications, c.accentSoft, c.accent, "Reminder", task.reminder) {
                    val now = ZonedDateTime.now()
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
                            if (!next.isAfter(now)) next = next.plusDays(1)
                            val label = LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                            onUpdateReminder(task.id, label, next.toInstant().toEpochMilli())
                        },
                        now.hour, now.minute, false,
                    ).show()
                }
                CardDivider()
                Box {
                    DetailRow(Icons.Rounded.Repeat, c.accentSoft, c.accent, "Repeat", task.repeat) {
                        repeatMenuExpanded = true
                    }
                    DropdownMenu(expanded = repeatMenuExpanded, onDismissRequest = { repeatMenuExpanded = false }) {
                        listOf("Never", "Daily", "Weekly", "Monthly", "Yearly").forEach { rule ->
                            DropdownMenuItem(
                                text = { Text(rule) },
                                onClick = {
                                    repeatMenuExpanded = false
                                    onUpdateRepeat(task.id, rule)
                                },
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Subtasks", actionLabel = "${task.subtasks.count { it.isCompleted }} of ${task.subtasks.size}", onActionClick = {})
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                task.subtasks.forEach { sub ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TrackerCheckbox(sub.isCompleted, { onToggleSubtask(sub.id, it) })
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(sub.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDeleteSubtask(sub.id) }) {
                            Icon(Icons.Rounded.Delete, "Delete subtask", tint = c.dangerFg)
                        }
                    }
                    CardDivider()
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackerTextField(value = newSubtask, onValueChange = { newSubtask = it }, placeholder = "Add subtask...", modifier = Modifier.weight(1f))
                    IconBadge(
                        Icons.Rounded.Add, c.accent, Color.White, size = 48.dp,
                        modifier = Modifier.clickable {
                            val clean = newSubtask.trim()
                            if (clean.isNotEmpty()) {
                                onAddSubtask(task.id, clean)
                                newSubtask = ""
                            }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = if (task.isCompleted) "Reopen task" else "Mark complete",
                leadingIcon = Icons.Rounded.Check,
                onClick = { onToggleComplete(task.id, !task.isCompleted) },
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = "Delete task",
                leadingIcon = Icons.Rounded.Delete,
                textColor = c.dangerFg,
                onClick = { onDeleteTask(task.id) },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Screen 16: Add Task — real Date/Time pickers & validation */
@Composable
fun AddTaskScreen(
    onBackClick: () -> Unit,
    onSave: (title: String, listName: String, priority: String, dueEpochDay: Long?, reminder: String, repeat: String, reminderEpochMs: Long?) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var listName by remember { mutableStateOf("Personal") }
    var dueOption by remember { mutableStateOf("Today") }
    var priority by remember { mutableStateOf("Medium") }
    var repeat by remember { mutableStateOf("Never") }
    var reminderLabel by remember { mutableStateOf("Optional") }
    var reminderEpochMs by remember { mutableStateOf<Long?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Add task", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("New task", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Capture it now, organize it later.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(modifier = Modifier.height(20.dp))
            TrackerTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = "Task name",
                placeholder = "e.g. Finish assignment",
            )
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("List", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Personal", "Work", "College").forEach { l -> TrackerFilterChip(l, listName == l, { listName = l }) }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Due date", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Today", "Tomorrow", "No date").forEach { d -> TrackerFilterChip(d, dueOption == d, { dueOption = d }) }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Priority", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("None", "Low", "Medium", "High").forEach { p -> TrackerFilterChip(p, priority == p, { priority = p }) }
            }
            Spacer(modifier = Modifier.height(14.dp))
            TrackerCard(
                onClick = {
                    val now = ZonedDateTime.now()
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
                            if (!next.isAfter(now)) next = next.plusDays(1)
                            reminderLabel = LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                            reminderEpochMs = next.toInstant().toEpochMilli()
                        },
                        now.hour, now.minute, false,
                    ).show()
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Notifications, c.accentSoft, c.accent, size = 40.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reminder", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text(reminderLabel, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    if (reminderEpochMs != null) {
                        Text("Clear", color = c.dangerFg, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clickable { reminderLabel = "Optional"; reminderEpochMs = null })
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Repeat", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Never", "Daily", "Weekly", "Monthly", "Yearly").forEach { r -> TrackerFilterChip(r, repeat == r, { repeat = r }) }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = "Save task",
                onClick = {
                    if (name.isBlank()) {
                        errorMsg = "Task name is required."
                    } else {
                        val today = LocalDate.now().toEpochDay()
                        val dueDay = when (dueOption) {
                            "Tomorrow" -> today + 1
                            "No date" -> null
                            else -> today
                        }
                        onSave(name.trim(), listName, priority, dueDay, reminderLabel, repeat, reminderEpochMs)
                    }
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeBg: Color,
    badgeFg: Color,
    title: String,
    value: String,
    onClick: () -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, badgeBg, badgeFg, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(value, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
    }
}

@Preview(showBackground = true)
@Composable
private fun TasksPreview() {
    UniversalTrackerTheme { TasksScreen(emptyList(), { _, _ -> }, {}, {}, {}, {}, {}) }
}
