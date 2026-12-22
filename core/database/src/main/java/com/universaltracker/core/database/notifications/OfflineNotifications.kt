package com.universaltracker.core.database.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.universaltracker.core.database.R
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_REMINDERS = "ut_reminders"
    const val CHANNEL_BUDGETS = "ut_budgets"
    const val CHANNEL_SUMMARY = "ut_summary"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_CHANNEL = "extra_channel"
    const val ACTION_SNOOZE = "com.universaltracker.ACTION_SNOOZE"
    const val ACTION_DISMISS = "com.universaltracker.ACTION_DISMISS"

    /** Default Quiet Hours: 10:00 PM – 7:00 AM */
    fun isQuietHours(
        now: LocalTime = LocalTime.now(),
        startHour: Int = 22,
        endHour: Int = 7,
    ): Boolean {
        val hour = now.hour
        return if (startHour > endHour) {
            hour >= startHour || hour < endHour
        } else {
            hour in startHour until endHour
        }
    }

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, "Task & Habit Reminders", NotificationManager.IMPORTANCE_HIGH),
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_BUDGETS, "Budget Alerts", NotificationManager.IMPORTANCE_DEFAULT),
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_SUMMARY, "Daily Summary", NotificationManager.IMPORTANCE_LOW),
        )
    }

    fun postNotification(
        context: Context,
        id: Int,
        title: String,
        body: String,
        channelId: String = CHANNEL_REMINDERS,
        respectQuietHours: Boolean = true,
    ) {
        val prefs = context.getSharedPreferences("ut_user_prefs", Context.MODE_PRIVATE)
        val quietEnabled = prefs.getBoolean("quiet_hours", true)
        if (respectQuietHours && quietEnabled && isQuietHours()) return
        if (channelId == CHANNEL_REMINDERS && !prefs.getBoolean("task_reminders", true) && !prefs.getBoolean("habit_reminders", true)) return
        if (channelId == CHANNEL_BUDGETS && !prefs.getBoolean("budget_alerts", true)) return
        if (channelId == CHANNEL_SUMMARY && !prefs.getBoolean("daily_summary", false)) return
        ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = launchIntent?.let {
            PendingIntent.getActivity(context, id, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_NOTIFICATION_ID, id)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL, channelId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            id + 10_000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .apply { if (contentPending != null) setContentIntent(contentPending) }
            .addAction(0, "Snooze 10m", snoozePending)
            .build()
        manager.notify(id, notification)
    }
}

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 1001)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(id)
        if (intent.action == NotificationHelper.ACTION_SNOOZE) {
            val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Universal Tracker"
            val body = intent.getStringExtra(NotificationHelper.EXTRA_BODY) ?: "Snoozed reminder"
            val channel = intent.getStringExtra(NotificationHelper.EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_REMINDERS
            ReminderScheduler.scheduleReminder(
                context = context,
                notificationId = id,
                title = title,
                body = body,
                triggerAtEpochMs = System.currentTimeMillis() + 10 * 60_000L,
                channelId = channel,
            )
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("ut_user_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("daily_summary", false)) {
            ReminderScheduler.scheduleDailySummary(context)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Universal Tracker"
        val body = intent.getStringExtra(NotificationHelper.EXTRA_BODY) ?: "You have a scheduled reminder."
        val id = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 1001)
        val channel = intent.getStringExtra(NotificationHelper.EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_REMINDERS
        NotificationHelper.postNotification(context, id, title, body, channelId = channel)
    }
}

class ReminderFallbackWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(NotificationHelper.EXTRA_TITLE) ?: "Universal Tracker"
        val body = inputData.getString(NotificationHelper.EXTRA_BODY) ?: "You have a scheduled reminder."
        val id = inputData.getInt(NotificationHelper.EXTRA_NOTIFICATION_ID, 1002)
        NotificationHelper.postNotification(applicationContext, id, title, body)
        return Result.success()
    }
}

class DailySummaryWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.postNotification(
            context = applicationContext,
            id = 2001,
            title = "Daily summary",
            body = "Check your completed tasks, habits, and today's spending.",
            channelId = NotificationHelper.CHANNEL_SUMMARY,
        )
        return Result.success()
    }
}

/**
 * Schedules offline reminders using AlarmManager (exact when allowed on Android 12+),
 * falling back cleanly to WorkManager if exact alarm permission is unavailable.
 */
object ReminderScheduler {
    fun scheduleReminder(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        triggerAtEpochMs: Long,
        channelId: String = NotificationHelper.CHANNEL_REMINDERS,
    ) {
        val delayMs = (triggerAtEpochMs - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationHelper.EXTRA_TITLE, title)
            putExtra(NotificationHelper.EXTRA_BODY, body)
            putExtra(NotificationHelper.EXTRA_CHANNEL, channelId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pendingIntent)
        } else {
            val request = OneTimeWorkRequestBuilder<ReminderFallbackWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        NotificationHelper.EXTRA_NOTIFICATION_ID to notificationId,
                        NotificationHelper.EXTRA_TITLE to title,
                        NotificationHelper.EXTRA_BODY to body,
                    ),
                )
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }

    fun cancelReminder(context: Context, notificationId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleDailySummary(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailySummaryWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ut_daily_summary",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
