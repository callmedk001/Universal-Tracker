package com.universaltracker.feature.expenses

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.universaltracker.core.ui.data.CategorySliceUi
import com.universaltracker.core.ui.data.MockBudget
import com.universaltracker.core.ui.data.MockCategory
import com.universaltracker.core.ui.data.MockTransaction
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.YearMonth

private fun formatMoney(minor: Long, sym: String): String =
    "$sym${DecimalFormat("#,##0.##").format(minor / 100.0)}"

/** Screen 18: Expenses & Income — live Room totals & donut */
@Composable
fun ExpensesScreen(
    currencySymbol: String = "₹",
    transactions: List<MockTransaction> = emptyList(),
    slices: List<CategorySliceUi> = emptyList(),
    onBackClick: () -> Unit,
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onBudgetsClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var period by remember { mutableStateOf("This month") }
    val today = LocalDate.now().toEpochDay()
    val filtered = when (period) {
        "Today" -> transactions.filter { it.dateEpochDay == today }
        "This week" -> transactions.filter { it.dateEpochDay >= today - 6 }
        else -> transactions.filter {
            it.dateEpochDay == 0L || YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) == YearMonth.now()
        }
    }
    val incomeMinor = filtered.filter { it.isIncome }.sumOf { it.amountMinor }
    val expenseMinor = filtered.filter { !it.isIncome }.sumOf { it.amountMinor }
    val balanceMinor = incomeMinor - expenseMinor
    val sliceColors = listOf(Color(0xFF7B65F0), Color(0xFF42B883), Color(0xFFE09F5A), Color(0xFF6B6593), Color(0xFF3B7CE2))

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Expenses", onBackClick = onBackClick, trailingIcon = Icons.Rounded.Add, onTrailingClick = onAddTransactionClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("This month", "This week", "Today").forEach { p ->
                        TrackerFilterChip(p, period == p, { period = p })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                HeroBannerCard(gradientColors = UniversalTrackerTokens.expenseHeroGradient) {
                    Text("${period.uppercase()} BALANCE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Spacer(modifier = Modifier.height(4.dp))
                    val balSign = if (balanceMinor < 0) "−" else ""
                    Text("$balSign${formatMoney(kotlin.math.abs(balanceMinor), currencySymbol)}", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Income", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text(formatMoney(incomeMinor, currencySymbol), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Expenses", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text(formatMoney(expenseMinor, currencySymbol), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                TrackerCard(onClick = onBudgetsClick) {
                    SectionHeader(title = "Spending by category", actionLabel = "Budgets", onActionClick = onBudgetsClick)
                    Spacer(modifier = Modifier.height(14.dp))
                    if (slices.isEmpty()) {
                        Text("Add an expense to see category breakdown.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
                                Canvas(modifier = Modifier.size(100.dp)) {
                                    val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                                    var start = -90f
                                    slices.take(5).forEachIndexed { idx, s ->
                                        val sweep = 360f * (s.percentage / 100f)
                                        drawArc(sliceColors[idx % sliceColors.size], start, sweep.coerceAtLeast(2f), false, style = stroke)
                                        start += sweep
                                    }
                                }
                                Text(formatMoney(expenseMinor, currencySymbol), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                            }
                            Spacer(modifier = Modifier.width(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                slices.take(5).forEachIndexed { idx, s ->
                                    LegendItem(sliceColors[idx % sliceColors.size], "${s.label} · ${s.percentage}%")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader(title = "Transactions", actionLabel = "+ Add", onActionClick = onAddTransactionClick)
                Spacer(modifier = Modifier.height(10.dp))
                TrackerCard {
                    if (filtered.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No transactions yet", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text("Tap + to log income or an expense.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    } else {
                        filtered.forEachIndexed { idx, tx ->
                            val (icon, bg, fg) = categoryVisuals(tx.category, c)
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onTransactionClick(tx.id) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconBadge(icon, bg, fg)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("${tx.category} · ${tx.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                val sign = if (tx.isIncome) "+" else "−"
                                Text(
                                    "$sign${formatMoney(tx.amountMinor, currencySymbol)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (tx.isIncome) c.successFg else c.textPrimary,
                                )
                            }
                            if (idx != filtered.lastIndex) CardDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun categoryVisuals(name: String, c: com.universaltracker.core.ui.theme.UniversalTrackerColors) = when (name) {
    "Food" -> Triple(Icons.Rounded.Restaurant, c.habitBg, c.habitFg)
    "Travel" -> Triple(Icons.Rounded.DirectionsBus, c.blueBg, c.blueFg)
    "Shopping" -> Triple(Icons.Rounded.ShoppingBag, c.goalBg, c.goalFg)
    "Education" -> Triple(Icons.Rounded.School, c.successBg, c.successFg)
    "Bills" -> Triple(Icons.Rounded.ReceiptLong, c.noteBg, c.noteFg)
    "Salary", "Income", "Freelance" -> Triple(Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg)
    else -> Triple(Icons.Rounded.Lightbulb, c.accentSoft, c.accent)
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = UniversalTrackerTokens.colors.textSecondary)
    }
}

/** Screen 19: Add Transaction — real editable numeric amount + validation */
@Composable
fun AddTransactionScreen(
    currencySymbol: String = "₹",
    onBackClick: () -> Unit,
    onSave: (title: String, amount: Double, isIncome: Boolean, category: String, payment: String, note: String) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var txType by remember { mutableStateOf("Expense") }
    var amountText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var payment by remember { mutableStateOf("UPI") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Add transaction", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerFilterChip("Expense", txType == "Expense", { txType = "Expense"; if (category == "Salary") category = "Food" })
                TrackerFilterChip("Income", txType == "Income", { txType = "Income"; category = "Salary" })
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrackerTextField(
                value = amountText,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("""\d*\.?\d{0,2}"""))) { amountText = it; errorMsg = null } },
                label = "Amount ($currencySymbol)",
                placeholder = "e.g. 150.00",
            )
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TrackerTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title",
                placeholder = if (txType == "Income") "e.g. Salary" else "e.g. Lunch",
            )
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "Category")
            Spacer(modifier = Modifier.height(10.dp))
            if (txType == "Expense") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryPickCard("Food", Icons.Rounded.Restaurant, c.habitBg, c.habitFg, category == "Food", { category = "Food" }, Modifier.weight(1f))
                    CategoryPickCard("Travel", Icons.Rounded.DirectionsBus, c.blueBg, c.blueFg, category == "Travel", { category = "Travel" }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryPickCard("Shopping", Icons.Rounded.ShoppingBag, c.goalBg, c.goalFg, category == "Shopping", { category = "Shopping" }, Modifier.weight(1f))
                    CategoryPickCard("Other", Icons.Rounded.Lightbulb, c.noteBg, c.noteFg, category == "Other", { category = "Other" }, Modifier.weight(1f))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryPickCard("Salary", Icons.Rounded.AccountBalanceWallet, c.successBg, c.successFg, category == "Salary", { category = "Salary" }, Modifier.weight(1f))
                    CategoryPickCard("Freelance", Icons.Rounded.Lightbulb, c.accentSoft, c.accent, category == "Freelance", { category = "Freelance" }, Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("UPI", "Cash", "Bank").forEach { p -> TrackerFilterChip(p, payment == p, { payment = p }) }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TrackerTextField(value = note, onValueChange = { note = it }, label = "Note (optional)", placeholder = "Add details...")
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(
                text = "Save ${txType.lowercase()}",
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount <= 0.0) {
                        errorMsg = "Enter a valid amount greater than 0."
                    } else {
                        onSave(title.trim().ifBlank { category }, amount, txType == "Income", category, payment, note.trim())
                    }
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CategoryPickCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    fg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = UniversalTrackerTokens.colors
    TrackerCard(modifier = modifier, onClick = onClick, borderColor = if (selected) c.accent else c.border) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, bg, fg, size = 38.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
        }
    }
}

/** Screen 20: Transaction Details */
@Composable
fun TransactionDetailsScreen(
    currencySymbol: String = "₹",
    tx: MockTransaction?,
    onBackClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (String) -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        val menu = if (tx != null) {
            listOf(
                "Add transaction" to onEdit,
                "Delete transaction" to { onDelete(tx.id) },
            )
        } else emptyList()
        TrackerTopBar(title = "Transaction details", onBackClick = onBackClick, menuActions = menu)
        if (tx == null) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Transaction not found", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton("Go back", onClick = onBackClick)
            }
            return
        }
        val (icon, bg, fg) = categoryVisuals(tx.category, c)
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            IconBadge(icon, bg, fg, size = 76.dp, iconSize = 36.dp, cornerRadius = 38.dp)
            Spacer(modifier = Modifier.height(16.dp))
            val sign = if (tx.isIncome) "+" else "−"
            Text("$sign${formatMoney(tx.amountMinor, currencySymbol)}", style = MaterialTheme.typography.displaySmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("${tx.title} · ${if (tx.isIncome) "Income" else "Expense"}", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(modifier = Modifier.height(24.dp))
            TrackerCard {
                TxMetaRow(Icons.Rounded.Label, "Category", tx.category)
                CardDivider()
                TxMetaRow(Icons.Rounded.CreditCard, "Payment", tx.paymentMethod)
                CardDivider()
                TxMetaRow(Icons.Rounded.CalendarMonth, "Date", tx.date)
                CardDivider()
                TxMetaRow(Icons.Rounded.Description, "Note", tx.note.ifEmpty { "—" })
            }
            Spacer(modifier = Modifier.weight(1f))
            PrimaryButton(text = "Add another transaction", leadingIcon = Icons.Rounded.Edit, onClick = onEdit)
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(text = "Delete transaction", leadingIcon = Icons.Rounded.Delete, textColor = c.dangerFg, onClick = { onDelete(tx.id) })
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TxMetaRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    val c = UniversalTrackerTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, c.accentSoft, c.accent, size = 40.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(value, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}

/** Screen 21: Budgets — live spent vs limit */
@Composable
fun BudgetsScreen(
    currencySymbol: String = "₹",
    budgets: List<MockBudget> = emptyList(),
    onAddBudget: (category: String, limit: Double) -> Unit = { _, _ -> },
    onBackClick: () -> Unit,
    onManageCategoriesClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var newCat by remember { mutableStateOf("Food") }
    var newLimit by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val totalLimit = budgets.sumOf { it.limitRupees }
    val totalSpent = budgets.sumOf { it.spentRupees }
    val remaining = (totalLimit - totalSpent).coerceAtLeast(0.0)
    val fmt = DecimalFormat("#,##0.##")

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Budgets", onBackClick = onBackClick, onTrailingClick = onManageCategoriesClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            HeroBannerCard(gradientColors = UniversalTrackerTokens.expenseHeroGradient) {
                Text("MONTHLY BUDGET", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$currencySymbol${fmt.format(totalSpent)} / $currencySymbol${fmt.format(totalLimit)}", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("$currencySymbol${fmt.format(remaining)} remaining", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                Spacer(modifier = Modifier.height(14.dp))
                TrackerProgressBar(progress = if (totalLimit > 0) (totalSpent / totalLimit).toFloat() else 0f)
            }
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Category limits", actionLabel = "Categories", onActionClick = onManageCategoriesClick)
            Spacer(modifier = Modifier.height(10.dp))
            if (budgets.isEmpty()) {
                TrackerCard {
                    Text("No budgets set yet. Add a monthly limit below.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                }
            } else {
                budgets.forEach { b ->
                    val (icon, bg, fg) = categoryVisuals(b.category, c)
                    val pct = if (b.limitRupees > 0) ((b.spentRupees * 100) / b.limitRupees).toInt() else 0
                    TrackerCard(modifier = Modifier.padding(bottom = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(icon, bg, fg)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.category, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text("$currencySymbol${fmt.format(b.spentRupees)} / $currencySymbol${fmt.format(b.limitRupees)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                            Text("$pct%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (pct >= 100) c.dangerFg else c.textPrimary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        TrackerProgressBar(
                            progress = if (b.limitRupees > 0) (b.spentRupees / b.limitRupees).toFloat() else 0f,
                            trackColor = c.accentSoft,
                            fillColor = if (pct >= 100) c.dangerFg else c.accent,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TrackerCard {
                Text("Add / update budget", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Food", "Travel", "Shopping", "Other").forEach { cat ->
                        TrackerFilterChip(cat, newCat == cat, { newCat = cat })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                TrackerTextField(
                    value = newLimit,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("""\d*\.?\d{0,2}"""))) { newLimit = it; errorMsg = null } },
                    placeholder = "Monthly limit ($currencySymbol)",
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.dangerFg)
                }
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryButton(
                    text = "Save budget",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = {
                        val v = newLimit.toDoubleOrNull() ?: 0.0
                        if (v <= 0.0) errorMsg = "Enter a valid limit."
                        else { onAddBudget(newCat, v); newLimit = "" }
                    },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Screen 22: Categories Manager — live add/delete */
@Composable
fun CategoriesManagerScreen(
    categories: List<MockCategory> = emptyList(),
    onAddCategory: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteCategory: (String) -> Unit = {},
    onBackClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var tab by remember { mutableStateOf("Expenses") }
    var newName by remember { mutableStateOf("") }
    val filtered = categories.filter { if (tab == "Income") it.isIncome else !it.isIncome }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        TrackerTopBar(title = "Categories", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerFilterChip("Expenses", tab == "Expenses", { tab = "Expenses" })
                TrackerFilterChip("Income", tab == "Income", { tab = "Income" })
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrackerCard {
                if (filtered.isEmpty()) {
                    Text("No custom categories yet.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                } else {
                    filtered.forEachIndexed { idx, cat ->
                        val (icon, bg, fg) = categoryVisuals(cat.name, c)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(icon, bg, fg)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text("${cat.transactionCount} transactions", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                            IconBadge(Icons.Rounded.Delete, c.dangerBg, c.dangerFg, size = 34.dp, iconSize = 18.dp, modifier = Modifier.clickable { onDeleteCategory(cat.id) })
                        }
                        if (idx != filtered.lastIndex) CardDivider()
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrackerCard {
                TrackerTextField(value = newName, onValueChange = { newName = it }, label = "New category", placeholder = "e.g. Subscriptions")
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryButton(
                    text = "Add category",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddCategory(newName.trim(), tab == "Income")
                            newName = ""
                        }
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpensesPreview() {
    UniversalTrackerTheme { ExpensesScreen(onBackClick = {}, onTabSelected = {}, onQuickAddClick = {}, onTransactionClick = {}, onBudgetsClick = {}, onAddTransactionClick = {}) }
}
