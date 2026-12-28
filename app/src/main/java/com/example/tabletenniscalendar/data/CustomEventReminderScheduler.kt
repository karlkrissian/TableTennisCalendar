package com.example.tabletenniscalendar.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.tabletenniscalendar.MainActivity
import com.example.tabletenniscalendar.R
import java.util.Calendar

object CustomEventReminderScheduler {
    const val ACTION_SHOW_REMINDER =
        "com.example.tabletenniscalendar.action.SHOW_EVENT_REMINDER"
    const val EXTRA_EVENT_ID = "event_id"
    private const val REQUEST_CODE_OFFSET = 1_000_000

    fun schedule(context: Context, event: CustomCalendarEvent) {
        cancel(context, event.id)
        val triggerAtMillis = event.reminderTriggerAtMillis() ?: return
        if (triggerAtMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent(context, event.id)
        )
    }

    fun cancel(context: Context, eventId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent(context, eventId))
    }

    fun scheduleAll(context: Context, events: List<CustomCalendarEvent>) {
        events.forEach { schedule(context, it) }
    }

    private fun pendingIntent(context: Context, eventId: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            eventId.hashCode() + REQUEST_CODE_OFFSET,
            Intent(context, CustomEventReminderReceiver::class.java)
                .setAction(ACTION_SHOW_REMINDER)
                .putExtra(EXTRA_EVENT_ID, eventId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun CustomCalendarEvent.reminderTriggerAtMillis(): Long? {
        val timeParts = startTime.split(":")
        if (timeParts.size != 2) return null
        val hour = timeParts[0].toIntOrNull() ?: return null
        val minute = timeParts[1].toIntOrNull() ?: return null
        val reminderMinutes = reminderMinutesBefore ?: return null
        return Calendar.getInstance().apply {
            clear()
            set(date.year, date.month - 1, date.day, hour, minute, 0)
            add(Calendar.MINUTE, -reminderMinutes)
        }.timeInMillis
    }
}

class CustomEventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != CustomEventReminderScheduler.ACTION_SHOW_REMINDER) return
        val eventId = intent.getStringExtra(CustomEventReminderScheduler.EXTRA_EVENT_ID)
            ?: return
        val event = CustomCalendarEventPreferences.load(context)
            .firstOrNull { it.id == eventId }
            ?: return
        CustomEventNotification.show(context, event)
    }
}

object CustomEventNotification {
    private const val CHANNEL_ID = "custom_event_reminders"

    fun show(context: Context, event: CustomCalendarEvent) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager = context.getSystemService(
            android.app.NotificationManager::class.java
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                android.app.NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.reminder_channel_name),
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val openAppIntent = PendingIntent.getActivity(
            context,
            event.id.hashCode(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar_month)
            .setContentTitle(event.title)
            .setContentText("${event.startTime} • ${event.location}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    event.description.ifBlank { event.location }
                )
            )
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(event.id.hashCode(), notification)
    }
}

class CustomEventBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CustomEventReminderScheduler.scheduleAll(
                context,
                CustomCalendarEventPreferences.load(context)
            )
        }
    }
}
