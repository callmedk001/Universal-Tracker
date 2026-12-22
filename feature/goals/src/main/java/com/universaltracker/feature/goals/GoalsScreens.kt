package com.universaltracker.feature.goals

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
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
import com.universaltracker.core.ui.components.TrackerFilterChip
import com.universaltracker.core.ui.components.TrackerProgressBar
import com.universaltracker.core.ui.components.TrackerTextField
import com.universaltracker.core.ui.components.TrackerTopBar
import com.universaltracker.core.ui.data.MockGoal
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens

/** Screen 26: Goals — live Room state */
@Composable
fun GoalsScreen(
    goals: List<MockGoal> = emptyList(),
    onBackClick: () -> Unit,
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onGoalClick: (String) -> Unit,
    onAddGoalClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var filter by remember { mutableStateOf("Active") }
    val filtered = if (filter == "Completed") goals.filter { it.isCompleted } else goals.filter { !it.isCompleted }
    val activeCount = goals.count { !it.isCompleted }

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Goals", onBackClick = onBackClick, trailingIcon = Icons.Rounded.Add, onTrailingClick = onAddGoalClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                HeroBannerCard(gradientColors = UniversalTrackerTokens.goalHeroGradient) {
                    Text("YOUR PROGRESS 🎯", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$activeCount active goals", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Small steps make a big difference.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackerFilterChip("Active", filter == "Active", { filter = "Active" })
                    TrackerFilterChip("Completed", filter == "Completed", { filter = "Completed" })
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (filtered.isEmpty()) {
                    TrackerCard {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No ${filter.lowercase()} goals", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text("Tap Add goal to set your first target.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    filtered.forEach { goal ->
                        TrackerCard(onClick = { onGoalClick(goal.id) }, modifier = Modifier.padding(bottom = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text(goal.progressLabel, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Text("${(goal.progressFraction * 100).toInt()}%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            TrackerProgressBar(progress = goal.progressFraction, trackColor = c.accentSoft, fillColor = c.accent)
                        }
                    }
                }
                SecondaryButton(text = "Add goal", leadingIcon = Icons.Rounded.Add, onClick = onAddGoalClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Screen 27: Goal Details — live progress update & delete */
@Composable
fun GoalDetailsScreen(
    goal: MockGoal?,
    onAddProgress: (goalId: String, delta: Long, label: String) -> Unit = { _, _, _ -> },
    onDeleteGoal: (String) -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var addAmount by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        val menu = if (goal != null) listOf("Delete goal" to { onDeleteGoal(goal.id) }) else emptyList()
        TrackerTopBar(title = "Goal details", onBackClick = onBackClick, menuActions = menu)
        if (goal == null) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Goal not found", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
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
            Text(goal.title, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${goal.category} · ${goal.targetDate}", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(modifier = Modifier.height(16.dp))
            TrackerCard {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val accent = c.accent
                    val track = c.accentSoft
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(164.dp)) {
                        Canvas(modifier = Modifier.size(152.dp)) {
                            drawArc(track, 0f, 360f, false, style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt))
                            drawArc(accent, -90f, 360f * goal.progressFraction, false, style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(goal.progressFraction * 100).toInt()}%", style = MaterialTheme.typography.displaySmall, color = c.textPrimary)
                            Text("of target", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(goal.savedAmountText, style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(goal.remainingText, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrackerCard {
                TrackerTextField(
                    value = addAmount,
                    onValueChange = { if (it.all(Char::isDigit)) { addAmount = it; errorMsg = null } },
                    label = "Add progress (${goal.unitLabel})",
                    placeholder = "e.g. 2000",
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
                }
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryButton(
                    text = "Update progress",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = {
                        val delta = addAmount.toLongOrNull() ?: 0L
                        if (delta <= 0L) errorMsg = "Enter a value greater than 0."
                        else { onAddProgress(goal.id, delta, "Added progress"); addAmount = "" }
                    },
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Progress history")
            Spacer(modifier = Modifier.height(10.dp))
            TrackerCard {
                if (goal.history.isEmpty()) {
                    Text("No progress updates yet.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                } else {
                    goal.history.forEachIndexed { idx, entry ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.AutoMirrored.Rounded.TrendingUp, c.successBg, c.successFg)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text(entry.date, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                            Text(entry.deltaText, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                        }
                        if (idx != goal.history.lastIndex) CardDivider()
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton("Delete goal", leadingIcon = Icons.Rounded.Delete, textColor = c.dangerFg, onClick = { onDeleteGoal(goal.id) })
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Screen 28: Add Goal — real state & validation */
@Composable
fun AddEditGoalScreen(
    currencySymbol: String = "₹",
    onBackClick: () -> Unit,
    onSave: (title: String, target: Long, starting: Long, category: String, unitLabel: String) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var starting by remember { mutableStateOf("0") }
    var category by remember { mutableStateOf("Personal") }
    var unitLabel by remember { mutableStateOf(currencySymbol) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Add goal", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            TrackerTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = "Goal name", placeholder = "e.g. Save for laptop")
            Spacer(modifier = Modifier.height(14.dp))
            TrackerTextField(value = target, onValueChange = { if (it.all(Char::isDigit)) { target = it; errorMsg = null } }, label = "Target value", placeholder = "e.g. 50000")
            Spacer(modifier = Modifier.height(14.dp))
            TrackerTextField(value = starting, onValueChange = { if (it.all(Char::isDigit)) starting = it }, label = "Starting progress", placeholder = "0")
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Unit", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(currencySymbol, "books", "chapters", "days").forEach { u ->
                    TrackerFilterChip(u, unitLabel == u, { unitLabel = u })
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Category", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Personal", "Finance", "Learning", "Health").forEach { cat ->
                    TrackerFilterChip(cat, category == cat, { category = cat })
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(
                text = "Save goal",
                onClick = {
                    val t = target.toLongOrNull() ?: 0L
                    val s = starting.toLongOrNull() ?: 0L
                    when {
                        name.isBlank() -> errorMsg = "Goal name is required."
                        t <= 0L -> errorMsg = "Target value must be greater than 0."
                        else -> onSave(name.trim(), t, s, category, unitLabel)
                    }
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalsPreview() {
    UniversalTrackerTheme { GoalsScreen(emptyList(), {}, {}, {}, {}, {}) }
}
