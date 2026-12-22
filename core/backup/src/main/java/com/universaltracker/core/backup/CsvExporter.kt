package com.universaltracker.core.backup

/**
 * RFC-4180 compliant UTF-8 CSV generator for spreadsheet-ready tracker exports.
 */
object CsvExporter {
    fun escape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    fun tasksCsv(tasks: List<TaskBackupDto>): String = buildString {
        appendLine("id,title,list,priority,due_date_epoch_day,reminder,repeat,completed,updated_at")
        tasks.filterNot { it.isDeleted }.forEach { t ->
            appendLine(
                listOf(
                    t.id, t.title, t.listName, t.priority,
                    t.dueDateEpochDay?.toString().orEmpty(),
                    t.reminderTimeLabel, t.repeatRule,
                    t.isCompleted.toString(), t.updatedAtEpochMs.toString(),
                ).joinToString(",") { escape(it) },
            )
        }
    }

    fun subtasksCsv(subtasks: List<SubtaskBackupDto>): String = buildString {
        appendLine("id,task_id,title,completed,sort_order,updated_at")
        subtasks.filterNot { it.isDeleted }.forEach { s ->
            appendLine(
                listOf(s.id, s.taskId, s.title, s.isCompleted.toString(), s.sortOrder.toString(), s.updatedAtEpochMs.toString())
                    .joinToString(",") { escape(it) },
            )
        }
    }

    fun expensesCsv(transactions: List<TransactionBackupDto>): String = buildString {
        appendLine("id,title,type,category,payment_method,amount_minor,date_epoch_day,note,updated_at")
        transactions.filterNot { it.isDeleted }.forEach { tx ->
            appendLine(
                listOf(
                    tx.id, tx.title, if (tx.isIncome) "INCOME" else "EXPENSE",
                    tx.categoryName, tx.paymentMethod, tx.amountMinor.toString(),
                    tx.dateEpochDay.toString(), tx.note, tx.updatedAtEpochMs.toString(),
                ).joinToString(",") { escape(it) },
            )
        }
    }

    fun categoriesCsv(categories: List<CategoryBackupDto>): String = buildString {
        appendLine("id,name,is_income,icon_key,updated_at")
        categories.filterNot { it.isDeleted }.forEach { c ->
            appendLine(
                listOf(c.id, c.name, c.isIncome.toString(), c.iconKey, c.updatedAtEpochMs.toString())
                    .joinToString(",") { escape(it) },
            )
        }
    }

    fun budgetsCsv(budgets: List<BudgetBackupDto>): String = buildString {
        appendLine("id,category,year_month,limit_minor,updated_at")
        budgets.filterNot { it.isDeleted }.forEach { b ->
            appendLine(
                listOf(b.id, b.categoryName, b.yearMonth, b.limitMinor.toString(), b.updatedAtEpochMs.toString())
                    .joinToString(",") { escape(it) },
            )
        }
    }

    fun habitsCsv(habits: List<HabitBackupDto>): String = buildString {
        appendLine("id,title,tracking_type,target,unit,frequency,reminder,longest_streak,updated_at")
        habits.filterNot { it.isDeleted }.forEach { h ->
            appendLine(
                listOf(
                    h.id, h.title, h.trackingType, h.targetValue.toString(),
                    h.unit, h.frequency, h.reminderTimeLabel,
                    h.longestStreakDays.toString(), h.updatedAtEpochMs.toString(),
                ).joinToString(",") { escape(it) },
            )
        }
    }

    fun habitHistoryCsv(logs: List<HabitLogBackupDto>): String = buildString {
        appendLine("id,habit_id,date_epoch_day,value,completed,updated_at")
        logs.forEach { l ->
            appendLine(
                listOf(l.id, l.habitId, l.dateEpochDay.toString(), l.value.toString(), l.isCompleted.toString(), l.updatedAtEpochMs.toString())
                    .joinToString(",") { escape(it) },
            )
        }
    }

    fun goalsCsv(goals: List<GoalBackupDto>): String = buildString {
        appendLine("id,title,category,target_minor,current_minor,unit,target_date_epoch_day,completed,updated_at")
        goals.filterNot { it.isDeleted }.forEach { g ->
            appendLine(
                listOf(
                    g.id, g.title, g.category, g.targetValueMinor.toString(),
                    g.currentValueMinor.toString(), g.unitLabel,
                    g.targetDateEpochDay.toString(), g.isCompleted.toString(),
                    g.updatedAtEpochMs.toString(),
                ).joinToString(",") { escape(it) },
            )
        }
    }

    fun goalHistoryCsv(progress: List<GoalProgressBackupDto>): String = buildString {
        appendLine("id,goal_id,label,delta_minor,timestamp_epoch_ms")
        progress.filterNot { it.isDeleted }.forEach { p ->
            appendLine(
                listOf(p.id, p.goalId, p.label, p.deltaMinor.toString(), p.timestampEpochMs.toString())
                    .joinToString(",") { escape(it) },
            )
        }
    }

    fun notesCsv(notes: List<NoteBackupDto>): String = buildString {
        appendLine("id,title,body,tone,pinned,archived,updated_at")
        notes.filterNot { it.isDeleted }.forEach { n ->
            appendLine(
                listOf(
                    n.id, n.title, n.body, n.tone,
                    n.isPinned.toString(), n.isArchived.toString(),
                    n.updatedAtEpochMs.toString(),
                ).joinToString(",") { escape(it) },
            )
        }
    }
}
