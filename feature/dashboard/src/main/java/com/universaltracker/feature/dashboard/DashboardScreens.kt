package com.universaltracker.feature.dashboard

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.universaltracker.core.ui.data.CalendarEventUi
import com.universaltracker.core.ui.data.DashboardStatsUi
import com.universaltracker.core.ui.data.InsightsStatsUi
import com.universaltracker.core.ui.data.MockTask
import com.universaltracker.core.ui.data.SearchResultUi
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun greetingPrefix(): String {
    val hour = LocalTime.now().hour
    return when {
        hour < 12 -> "Morning"
        hour < 17 -> "Afternoon"
        else -> "Evening"
    }
}

private fun formatMinor(minor: Long, sym: String): String {
    val fmt = DecimalFormat("#,##0.##")
    return "$sym${fmt.format(minor / 100.0)}"
}

/** Screen 9: Home Dashboard — 100% live Room-computed values */
@Composable
fun HomeDashboardScreen(
    userName: String = "Friend",
    currencySymbol: String = "₹",
    stats: DashboardStatsUi = DashboardStatsUi(),
    todayTasks: List<MockTask> = emptyList(),
    enabledTrackers: Set<String> = setOf("tasks", "expenses", "habits", "goals", "notes"),
    dashboardLayout: String = "Standard",
    onToggleTask: (String, Boolean) -> Unit = { _, _ -> },
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTasksClick: () -> Unit,
    onExpensesClick: () -> Unit,
    onHabitsClick: () -> Unit,
    onGoalsClick: () -> Unit,
    onNotesClick: () -> Unit,
    onTaskClick: (String) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    val todayLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).uppercase()
    }
    val progress = if (stats.tasksTotal > 0) stats.tasksDone.toFloat() / stats.tasksTotal.toFloat() else 0f
    val remaining = (stats.tasksTotal - stats.tasksDone).coerceAtLeast(0)

    Scaffold(
        containerColor = c.background,
        bottomBar = {
            TrackerBottomBar(
                activeTab = BottomNavTab.HOME,
                onTabSelected = onTabSelected,
                onQuickAddClick = onQuickAddClick,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(todayLabel, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${greetingPrefix()}, $userName 👋", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(c.accentSoft)
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center,
                ) {
                    val initials = userName.trim()
                        .split(" ")
                        .filter { it.isNotEmpty() }
                        .let { parts ->
                            when {
                                parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
                                parts.size == 1 -> parts[0].take(2)
                                else -> "UT"
                            }
                        }
                        .uppercase()
                    Text(initials, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.accent)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))

            if ("tasks" in enabledTrackers) {
                HeroBannerCard(
                    gradientColors = UniversalTrackerTokens.purpleHeroGradient,
                    modifier = Modifier.clickable(onClick = onTasksClick),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("YOUR DAILY FOCUS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${stats.tasksDone} / ${stats.tasksTotal} tasks", style = MaterialTheme.typography.displaySmall, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                when {
                                    stats.tasksTotal == 0 -> "Add your first task with +"
                                    remaining == 0 -> "All tasks completed!"
                                    else -> "$remaining more to go!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                        Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFFFD84D), modifier = Modifier.size(46.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TrackerProgressBar(progress = progress)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Summary cards (respect enabledTrackers & dashboardLayout)
            if (dashboardLayout != "Focus") {
            if ("expenses" in enabledTrackers || "habits" in enabledTrackers) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if ("expenses" in enabledTrackers) {
                        SummaryMiniCard(
                            Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg,
                            formatMinor(stats.spentTodayMinor, currencySymbol), "Spent today",
                            onExpensesClick, Modifier.weight(1f),
                        )
                    }
                    if ("habits" in enabledTrackers) {
                        SummaryMiniCard(
                            Icons.Rounded.LocalFireDepartment, c.habitBg, c.habitFg,
                            "${stats.habitsDoneToday} / ${stats.habitsTotal}", "Habits today",
                            onHabitsClick, Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            if ("goals" in enabledTrackers || "notes" in enabledTrackers) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if ("goals" in enabledTrackers) {
                        SummaryMiniCard(
                            Icons.Rounded.TrackChanges, c.goalBg, c.goalFg,
                            "${stats.activeGoalsCount}", "Active goals",
                            onGoalsClick, Modifier.weight(1f),
                        )
                    }
                    if ("notes" in enabledTrackers) {
                        SummaryMiniCard(
                            Icons.Rounded.Description, c.noteBg, c.noteFg,
                            "${stats.notesCount}", "Notes",
                            onNotesClick, Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
            } // end if dashboardLayout != "Focus"

            if ("tasks" in enabledTrackers) {
                SectionHeader(title = "Today's tasks", actionLabel = "View all", onActionClick = onTasksClick)
                Spacer(modifier = Modifier.height(12.dp))
                TrackerCard {
                    if (todayTasks.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("No tasks yet", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tap + to add your first task.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    } else {
                        todayTasks.take(4).forEachIndexed { idx, task ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onTaskClick(task.id) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TrackerCheckbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { onToggleTask(task.id, it) },
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text(task.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Icon(Icons.Rounded.MoreHoriz, null, tint = c.textSecondary)
                            }
                            if (idx != todayTasks.take(4).lastIndex) CardDivider()
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeBg: Color,
    badgeFg: Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = UniversalTrackerTokens.colors
    TrackerCard(modifier = modifier, onClick = onClick) {
        IconBadge(icon, badgeBg, badgeFg, size = 38.dp, iconSize = 19.dp)
        Spacer(modifier = Modifier.height(14.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
    }
}

/** Screen 10: All Trackers Grid — live Room counts */
@Composable
fun AllTrackersScreen(
    currencySymbol: String = "₹",
    stats: DashboardStatsUi = DashboardStatsUi(),
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onSearchClick: () -> Unit,
    onTasksClick: () -> Unit,
    onExpensesClick: () -> Unit,
    onHabitsClick: () -> Unit,
    onGoalsClick: () -> Unit,
    onNotesClick: () -> Unit,
    onManageTrackersClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Scaffold(
        containerColor = c.background,
        bottomBar = {
            TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick)
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(
                title = "All trackers",
                onBackClick = { onTabSelected(BottomNavTab.HOME) },
                trailingIcon = Icons.Rounded.Search,
                onTrailingClick = onSearchClick,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Text("Your trackers", style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Everything in one place.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TrackerGridTile(Icons.Rounded.Checklist, c.accentSoft, c.accent, "Tasks", "${stats.tasksDone} of ${stats.tasksTotal} completed", onTasksClick, Modifier.weight(1f))
                    TrackerGridTile(Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg, "Expenses", "${formatMinor(stats.spentTodayMinor, currencySymbol)} today", onExpensesClick, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TrackerGridTile(Icons.Rounded.LocalFireDepartment, c.habitBg, c.habitFg, "Habits", "${stats.habitsDoneToday} of ${stats.habitsTotal} done", onHabitsClick, Modifier.weight(1f))
                    TrackerGridTile(Icons.Rounded.TrackChanges, c.goalBg, c.goalFg, "Goals", "${stats.activeGoalsCount} active", onGoalsClick, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                TrackerCard(onClick = onNotesClick) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Description, c.noteBg, c.noteFg, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notes", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text("${stats.notesCount} saved notes", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                SecondaryButton(text = "Manage trackers", leadingIcon = Icons.Rounded.Tune, onClick = onManageTrackersClick)
            }
        }
    }
}

@Composable
private fun TrackerGridTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeBg: Color,
    badgeFg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = UniversalTrackerTokens.colors
    TrackerCard(modifier = modifier, onClick = onClick) {
        IconBadge(icon, badgeBg, badgeFg, size = 46.dp, iconSize = 22.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
    }
}

/** Screen 11: Calendar — live month switching, Monday/Sunday week start & real Room events */
@Composable
fun CalendarScreen(
    events: List<CalendarEventUi> = emptyList(),
    weekStartsOn: String = "Monday",
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var monthOffset by remember { mutableIntStateOf(0) }
    val currentMonth = YearMonth.now().plusMonths(monthOffset.toLong())
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedFilter by remember { mutableStateOf("All") }

    val startSunday = weekStartsOn.equals("Sunday", ignoreCase = true)
    val weekdayLabels = if (startSunday) listOf("S", "M", "T", "W", "T", "F", "S") else listOf("M", "T", "W", "T", "F", "S", "S")
    val firstDay = currentMonth.atDay(1)
    val leadingBlanks = if (startSunday) (firstDay.dayOfWeek.value % 7) else (firstDay.dayOfWeek.value - 1).coerceAtLeast(0)
    val totalDays = currentMonth.lengthOfMonth()
    val cells = buildList<Int?> {
        repeat(leadingBlanks) { add(null) }
        for (d in 1..totalDays) add(d)
        while (size % 7 != 0) add(null)
    }
    val weeks = cells.chunked(7)
    val eventDays = events.map { it.epochDay }.toSet()
    val dayEvents = events.filter {
        it.epochDay == selectedDate.toEpochDay() &&
            (selectedFilter == "All" || it.trackerType.equals(selectedFilter.removeSuffix("s"), ignoreCase = true))
    }

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.CALENDAR, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Calendar", onBackClick = { onTabSelected(BottomNavTab.HOME) })
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("<", style = MaterialTheme.typography.titleMedium, color = c.accent, modifier = Modifier.clickable { monthOffset-- }.padding(horizontal = 6.dp))
                        Text(">", style = MaterialTheme.typography.titleMedium, color = c.accent, modifier = Modifier.clickable { monthOffset++ }.padding(horizontal = 6.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                TrackerCard {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdayLabels.forEach { d ->
                            Text(d, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    weeks.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                } else {
                                    val date = currentMonth.atDay(day)
                                    val isSelected = date == selectedDate
                                    val hasEvent = date.toEpochDay() in eventDays
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> c.accent
                                                    hasEvent -> c.accentSoft
                                                    else -> Color.Transparent
                                                },
                                            )
                                            .clickable { selectedDate = date },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "$day",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected || hasEvent) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = when {
                                                isSelected -> Color.White
                                                hasEvent -> c.accent
                                                else -> c.textPrimary
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Tasks", "Habits").forEach { f ->
                        TrackerFilterChip(f, selectedFilter == f, { selectedFilter = f })
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                SectionHeader(
                    title = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                    actionLabel = "${dayEvents.size} events",
                    onActionClick = {},
                )
                Spacer(modifier = Modifier.height(10.dp))
                TrackerCard {
                    if (dayEvents.isEmpty()) {
                        Text(
                            "No events scheduled for this day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    } else {
                        dayEvents.forEachIndexed { idx, ev ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isHabit = ev.trackerType.equals("Habit", ignoreCase = true)
                                IconBadge(
                                    if (isHabit) Icons.AutoMirrored.Rounded.MenuBook else Icons.Rounded.Schedule,
                                    if (isHabit) c.habitBg else c.accentSoft,
                                    if (isHabit) c.habitFg else c.accent,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text(ev.timeLabel, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Text(ev.trackerType, style = MaterialTheme.typography.labelMedium, color = c.textPrimary)
                            }
                            if (idx != dayEvents.lastIndex) CardDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Screen 12: Insights — live Room calculations */
@Composable
fun InsightsScreen(
    currencySymbol: String = "₹",
    stats: InsightsStatsUi = InsightsStatsUi(),
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var period by remember { mutableStateOf("Week") }
    val dayLabels = remember {
        val today = LocalDate.now()
        (6 downTo 0).map { today.minusDays(it.toLong()).dayOfWeek.name.take(1) }
    }

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.INSIGHTS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Insights", onBackClick = { onTabSelected(BottomNavTab.HOME) })
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Week", "Month", "Year").forEach { p -> TrackerFilterChip(p, period == p, { period = p }) }
                }
                Spacer(modifier = Modifier.height(18.dp))
                SectionHeader(title = "Your activity", actionLabel = "This ${period.lowercase()}", onActionClick = {})
                Spacer(modifier = Modifier.height(10.dp))

                TrackerCard {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        val accent = c.accent
                        val track = c.accentSoft
                        val sweep = 360f * (stats.taskCompletionPercent / 100f)
                        Canvas(modifier = Modifier.size(164.dp)) {
                            drawArc(track, 0f, 360f, false, style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Butt))
                            if (sweep > 0f) {
                                drawArc(accent, -90f, sweep, false, style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Butt))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${stats.taskCompletionPercent}%", style = MaterialTheme.typography.displaySmall, color = c.textPrimary)
                            Text("Tasks done", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                    }
                    Text(
                        "${stats.tasksDone} of ${stats.tasksTotal} tasks completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))

                TrackerCard {
                    SectionHeader(title = "Spending", actionLabel = formatMinor(stats.totalSpendingMinor, currencySymbol), onActionClick = {})
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(124.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        val bars = if (stats.dailySpendingBars.size == 7) stats.dailySpendingBars else List(7) { 0f }
                        val maxIdx = bars.indices.maxByOrNull { bars[it] } ?: -1
                        bars.forEachIndexed { idx, frac ->
                            val isPeak = idx == maxIdx && frac > 0f
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f),
                            ) {
                                val barH = if (frac > 0f) (96 * frac).coerceAtLeast(8f).dp else 4.dp
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(barH)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(
                                            when {
                                                isPeak -> c.accent
                                                frac > 0f -> c.accent.copy(alpha = 0.35f)
                                                else -> c.border
                                            },
                                        ),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(dayLabels.getOrElse(idx) { "" }, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryMiniCard(Icons.Rounded.LocalFireDepartment, c.habitBg, c.habitFg, "${stats.habitConsistencyPercent}%", "Habit consistency", {}, Modifier.weight(1f))
                    SummaryMiniCard(Icons.Rounded.TrackChanges, c.goalBg, c.goalFg, "${stats.goalsInProgress}", "Goals in progress", {}, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Screen 13: Global Search — live Room FTS4 results */
@Composable
fun GlobalSearchScreen(
    query: String = "",
    results: List<SearchResultUi> = emptyList(),
    onQueryChange: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onResultClick: (SearchResultUi) -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    var filter by remember { mutableStateOf("All") }
    val filtered = results.filter {
        filter == "All" || it.trackerType.equals(filter, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().background(c.background)) {
        TrackerTopBar(title = "Global search", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
        ) {
            TrackerTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Search tasks, expenses, notes...",
                trailingIcon = { Icon(Icons.Rounded.Search, null, tint = c.textSecondary) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Tasks", "Expenses", "Habits", "Goals", "Notes").forEach { f ->
                    TrackerFilterChip(f, filter == f, { filter = f })
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text("${filtered.size} results", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                if (filtered.isEmpty()) {
                    Text(
                        if (query.isBlank()) "Start typing to search your saved records." else "No matching records found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    filtered.forEachIndexed { idx, item ->
                        val (icon, bg, fg) = when (item.trackerType) {
                            "EXPENSES" -> Triple(Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg)
                            "HABITS" -> Triple(Icons.Rounded.LocalFireDepartment, c.habitBg, c.habitFg)
                            "GOALS" -> Triple(Icons.Rounded.TrackChanges, c.goalBg, c.goalFg)
                            "NOTES" -> Triple(Icons.Rounded.Description, c.noteBg, c.noteFg)
                            else -> Triple(Icons.Rounded.Checklist, c.accentSoft, c.accent)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onResultClick(item) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconBadge(icon, bg, fg)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                        }
                        if (idx != filtered.lastIndex) CardDivider()
                    }
                }
            }
        }
    }
}

/** Screen 17: Universal + Quick Add Bottom Sheet — saves actual user text! */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddBottomSheet(
    onDismiss: () -> Unit,
    onMoreOptions: (String) -> Unit,
    onSave: (type: String, title: String, dueEpochDay: Long?) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf("Task") }
    var text by remember { mutableStateOf("") }
    var selectedWhen by remember { mutableStateOf("Today") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("Quick add", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Task", "Expense", "Habit", "Goal", "Note").forEach { t ->
                    TrackerFilterChip(t, selectedType == t, { selectedType = t; errorMsg = null })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrackerTextField(
                value = text,
                onValueChange = { text = it; errorMsg = null },
                label = when (selectedType) {
                    "Expense" -> "Amount & title"
                    "Habit" -> "Habit name"
                    "Goal" -> "Goal title"
                    "Note" -> "Note title"
                    else -> "What needs doing?"
                },
                placeholder = when (selectedType) {
                    "Expense" -> "e.g. 150 Lunch"
                    "Habit" -> "e.g. Read 10 pages"
                    "Goal" -> "e.g. Save 50000"
                    "Note" -> "e.g. App ideas"
                    else -> "e.g. Finish assignment"
                },
            )
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Today", "Tomorrow", "No date").forEach { w ->
                    TrackerFilterChip(w, selectedWhen == w, { selectedWhen = w })
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            TrackerCard(onClick = { onMoreOptions(selectedType) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Tune, c.accentSoft, c.accent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("More options", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("Open full form for all fields", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            PrimaryButton(
                text = "Save ${selectedType.lowercase()}",
                onClick = {
                    if (text.isBlank()) {
                        errorMsg = "Please enter a title first."
                    } else {
                        val today = LocalDate.now().toEpochDay()
                        val due = when (selectedWhen) {
                            "Tomorrow" -> today + 1
                            "No date" -> null
                            else -> today
                        }
                        onSave(selectedType, text.trim(), due)
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    UniversalTrackerTheme {
        HomeDashboardScreen("Friend", "₹", DashboardStatsUi(), emptyList(), onTabSelected = {}, onQuickAddClick = {}, onProfileClick = {}, onTasksClick = {}, onExpensesClick = {}, onHabitsClick = {}, onGoalsClick = {}, onNotesClick = {}, onTaskClick = {})
    }
}
