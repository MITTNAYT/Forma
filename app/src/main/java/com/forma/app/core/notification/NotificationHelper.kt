package com.forma.app.core.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.forma.app.MainActivity
import com.forma.app.R
import com.forma.app.core.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

data class NotificationDeliveryStatus(
    val areNotificationsEnabled: Boolean,
    val canScheduleExactAlarms: Boolean,
    val isBatteryOptimizationIgnored: Boolean
) {
    val isFullyOptimal: Boolean
        get() = areNotificationsEnabled && canScheduleExactAlarms && isBatteryOptimizationIgnored

    val blockerMessage: String?
        get() = when {
            !areNotificationsEnabled -> "Notifications are disabled in Android Settings."
            !canScheduleExactAlarms -> "Exact alarms are disabled. Reminders may be delayed."
            !isBatteryOptimizationIgnored -> "Battery saver may pause notifications in the background."
            else -> null
        }
}

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val habitsChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_HABITS_ID,
                Constants.NOTIFICATION_CHANNEL_HABITS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders for building and breaking habits"
                enableVibration(true)
            }

            val tasksChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_TASKS_ID,
                Constants.NOTIFICATION_CHANNEL_TASKS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Structured timeline task reminders"
                enableVibration(true)
            }

            val focusChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_FOCUS_ID,
                Constants.NOTIFICATION_CHANNEL_FOCUS_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing timer countdowns and active focus sessions"
                setShowBadge(false)
            }

            val nudgesChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_NUDGES_ID,
                Constants.NOTIFICATION_CHANNEL_NUDGES_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle morning intention and evening reflection prompts"
            }

            notificationManager.createNotificationChannel(habitsChannel)
            notificationManager.createNotificationChannel(tasksChannel)
            notificationManager.createNotificationChannel(focusChannel)
            notificationManager.createNotificationChannel(nudgesChannel)
        }
    }

    // ── Diagnostic / Delivery Status Checks ─────────────────────────

    fun areNotificationsEnabled(): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun isBatteryOptimizationIgnored(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }
    }

    fun getDeliveryStatus(): NotificationDeliveryStatus {
        return NotificationDeliveryStatus(
            areNotificationsEnabled = areNotificationsEnabled(),
            canScheduleExactAlarms = canScheduleExactAlarms(),
            isBatteryOptimizationIgnored = isBatteryOptimizationIgnored()
        )
    }

    fun getAppNotificationSettingsIntent(): Intent {
        return Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    fun getExactAlarmSettingIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    fun getBatteryOptimizationIntent(): Intent {
        return Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    private fun getAppLogoBitmap(): android.graphics.Bitmap? {
        return try {
            val drawable = androidx.core.content.ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                ?: androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
                ?: return null

            val sizePx = (64 * context.resources.displayMetrics.density).toInt().coerceAtLeast(96)
            val bitmap = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    // ── Habit & Task Notifications ──────────────────────────────────

    fun showHabitNotification(
        habitId: String,
        habitName: String,
        habitIcon: String,
        isNegative: Boolean = false
    ) {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            habitId.hashCode(),
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = getAppLogoBitmap()

        val builder = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_HABITS_ID)
            .setSmallIcon(R.drawable.ic_stat_forma)
            .setColor(0xFF4D6A42.toInt())
            .setSubText("Forma")
            .setContentTitle(habitName)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)

        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }

        val snoozeIntent = Intent(context, HabitNotificationActionReceiver::class.java).apply {
            action = HabitNotificationActionReceiver.ACTION_SNOOZE
            putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_NAME, habitName)
            putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ICON, habitIcon)
            putExtra(HabitNotificationActionReceiver.EXTRA_IS_NEGATIVE, isNegative)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (habitId + "_snooze").hashCode(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!isNegative) {
            // Build Habit
            val body = "Time for your daily practice. Mindful consistency builds momentum."
            builder.setContentText(body)
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(body)
                    .setSummaryText("Ritual Reminder")
            )

            val completeIntent = Intent(context, HabitNotificationActionReceiver::class.java).apply {
                action = HabitNotificationActionReceiver.ACTION_COMPLETE
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ID, habitId)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_NAME, habitName)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ICON, habitIcon)
                putExtra(HabitNotificationActionReceiver.EXTRA_IS_NEGATIVE, false)
            }
            val completePendingIntent = PendingIntent.getBroadcast(
                context,
                (habitId + "_complete").hashCode(),
                completeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(R.drawable.ic_stat_forma, "Done", completePendingIntent)
            builder.addAction(R.drawable.ic_stat_forma, "Snooze 10m", snoozePendingIntent)
        } else {
            // Break Habit
            val body = "Daily check-in: staying clean and present. Each clean day is a milestone."
            builder.setContentText(body)
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(body)
                    .setSummaryText("Break Habit Check-in")
            )

            val cleanIntent = Intent(context, HabitNotificationActionReceiver::class.java).apply {
                action = HabitNotificationActionReceiver.ACTION_STAYED_CLEAN
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ID, habitId)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_NAME, habitName)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ICON, habitIcon)
                putExtra(HabitNotificationActionReceiver.EXTRA_IS_NEGATIVE, true)
            }
            val cleanPendingIntent = PendingIntent.getBroadcast(
                context,
                (habitId + "_clean").hashCode(),
                cleanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val slippedIntent = Intent(context, HabitNotificationActionReceiver::class.java).apply {
                action = HabitNotificationActionReceiver.ACTION_SLIPPED
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ID, habitId)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_NAME, habitName)
                putExtra(HabitNotificationActionReceiver.EXTRA_HABIT_ICON, habitIcon)
                putExtra(HabitNotificationActionReceiver.EXTRA_IS_NEGATIVE, true)
            }
            val slippedPendingIntent = PendingIntent.getBroadcast(
                context,
                (habitId + "_slipped").hashCode(),
                slippedIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(R.drawable.ic_stat_forma, "Stayed clean", cleanPendingIntent)
            builder.addAction(R.drawable.ic_stat_forma, "I slipped", slippedPendingIntent)
            builder.addAction(R.drawable.ic_stat_forma, "Snooze 10m", snoozePendingIntent)
        }

        try {
            NotificationManagerCompat.from(context).notify(habitId.hashCode(), builder.build())
        } catch (_: SecurityException) {
            // Notification permission revoked
        }
    }

    fun showTestNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = getAppLogoBitmap()

        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_HABITS_ID)
            .setSmallIcon(R.drawable.ic_stat_forma)
            .setColor(0xFF4D6A42.toInt())
            .setSubText("Forma")
            .setContentTitle("Forma • Sanctuary Reminder")
            .setContentText("Notifications and exact alarm delivery are functioning cleanly.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Notifications, soundscapes, and exact alarm cues are tuned and active. Your daily rituals are safely scheduled.")
                    .setSummaryText("System Check")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .apply {
                if (largeIcon != null) setLargeIcon(largeIcon)
            }
            .build()

        try {
            NotificationManagerCompat.from(context).notify(999, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showTaskNotification(taskId: String, taskTitle: String, timeText: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = getAppLogoBitmap()

        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_TASKS_ID)
            .setSmallIcon(R.drawable.ic_stat_forma)
            .setColor(0xFF4D6A42.toInt())
            .setSubText("Forma")
            .setContentTitle("Upcoming: $taskTitle")
            .setContentText("Starts at $timeText")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Timeline task scheduled for $timeText. Take a mindful breath before beginning.")
                    .setSummaryText("Timeline Task")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .apply {
                if (largeIcon != null) setLargeIcon(largeIcon)
            }
            .build()

        try {
            NotificationManagerCompat.from(context).notify(taskId.hashCode(), notification)
        } catch (_: SecurityException) {
        }
    }

    // ── Alarm Scheduling & Cancellation ─────────────────────────────

    fun scheduleHabitAlarm(
        habitId: String,
        habitName: String,
        habitIcon: String,
        minutesFromMidnight: Int,
        isNegative: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, HabitAlarmReceiver::class.java).apply {
            putExtra("HABIT_ID", habitId)
            putExtra("HABIT_NAME", habitName)
            putExtra("HABIT_ICON", habitIcon)
            putExtra("IS_NEGATIVE", isNegative)
            putExtra("MINUTES_FROM_MIDNIGHT", minutesFromMidnight)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minutesFromMidnight / 60)
            set(Calendar.MINUTE, minutesFromMidnight % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    fun scheduleHabitAlarmExactMillis(
        habitId: String,
        habitName: String,
        habitIcon: String,
        triggerAtMillis: Long,
        isNegative: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, HabitAlarmReceiver::class.java).apply {
            putExtra("HABIT_ID", habitId)
            putExtra("HABIT_NAME", habitName)
            putExtra("HABIT_ICON", habitIcon)
            putExtra("IS_NEGATIVE", isNegative)
            putExtra("MINUTES_FROM_MIDNIGHT", -1) // One-shot snooze
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (habitId + "_snooze").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancelHabitAlarm(habitId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, HabitAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
