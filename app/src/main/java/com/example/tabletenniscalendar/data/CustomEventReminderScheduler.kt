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
    const val EXTRA_TITLE = "title"
    const val EXTRA_START_TIME = "start_time"
    const val EXTRA_LOCATION = "location"
    const val EXTRA_DESCRIPTION = "description"
    private const val REQUEST_CODE_OFFSET = 1_000_000

    fun schedule(context: Context, event: CustomCalendarEvent) {
        scheduleInternal(
            context = context,
            eventId = event.id,
            title = event.title,
            date = event.date,
            startTime = event.startTime,
            location = event.location,
            description = event.description,
            minutesBefore = event.reminderMinutesBefore,
            includePayload = false
        )
    }

    fun schedule(context: Context, reminder: EventReminder) {
        if (isUndatedExampleSession(reminder.eventId) ||
            isDateOnlyTournamentSession(reminder.eventId)
        ) {
            cancel(context, reminder.eventId)
            return
        }
        scheduleInternal(
            context = context,
            eventId = reminder.eventId,
            title = reminder.title,
            date = reminder.date,
            startTime = reminder.startTime,
            location = reminder.location,
            description = reminder.description,
            minutesBefore = reminder.minutesBefore,
            includePayload = true
        )
    }

    fun cancel(context: Context, eventId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent(context, eventId))
    }

    fun scheduleAll(context: Context, events: List<CustomCalendarEvent>) {
        events.forEach { schedule(context, it) }
    }

    fun scheduleAllReminders(context: Context, reminders: List<EventReminder>) {
        reminders.forEach { schedule(context, it) }
    }

    private fun scheduleInternal(
        context: Context,
        eventId: String,
        title: String,
        date: CalendarDate,
        startTime: String,
        location: String,
        description: String,
        minutesBefore: Int?,
        includePayload: Boolean
    ) {
        cancel(context, eventId)
        val triggerAtMillis = reminderTriggerAtMillis(date, startTime, minutesBefore) ?: return
        if (triggerAtMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent(
                context = context,
                eventId = eventId,
                title = if (includePayload) title else null,
                startTime = if (includePayload) startTime else null,
                location = if (includePayload) location else null,
                description = if (includePayload) description else null
            )
        )
    }

    private fun pendingIntent(
        context: Context,
        eventId: String,
        title: String? = null,
        startTime: String? = null,
        location: String? = null,
        description: String? = null
    ): PendingIntent {
        val intent = Intent(context, CustomEventReminderReceiver::class.java)
            .setAction(ACTION_SHOW_REMINDER)
            .putExtra(EXTRA_EVENT_ID, eventId)
        title?.let { intent.putExtra(EXTRA_TITLE, it) }
        startTime?.let { intent.putExtra(EXTRA_START_TIME, it) }
        location?.let { intent.putExtra(EXTRA_LOCATION, it) }
        description?.let { intent.putExtra(EXTRA_DESCRIPTION, it) }
        return PendingIntent.getBroadcast(
            context,
            eventId.hashCode() + REQUEST_CODE_OFFSET,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun reminderTriggerAtMillis(
        date: CalendarDate,
        startTime: String,
        minutesBefore: Int?
    ): Long? {
        val timeParts = startTime.split(":")
        if (timeParts.size != 2) return null
        val hour = timeParts[0].toIntOrNull() ?: return null
        val minute = timeParts[1].toIntOrNull() ?: return null
        val reminderMinutes = minutesBefore ?: return null
        if (hour !in 0..23 || minute !in 0..59 || reminderMinutes <= 0) return null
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
        if (isUndatedExampleSession(eventId) || isDateOnlyTournamentSession(eventId)) return
        val event = CustomCalendarEventPreferences.load(context)
            .firstOrNull { it.id == eventId }
        val title = intent.getStringExtra(CustomEventReminderScheduler.EXTRA_TITLE)
        if (title != null) {
            CustomEventNotification.show(
                context = context,
                title = title,
                startTime = intent.getStringExtra(
                    CustomEventReminderScheduler.EXTRA_START_TIME
                ).orEmpty(),
                location = intent.getStringExtra(
                    CustomEventReminderScheduler.EXTRA_LOCATION
                ).orEmpty(),
                description = intent.getStringExtra(
                    CustomEventReminderScheduler.EXTRA_DESCRIPTION
                ).orEmpty(),
                notificationId = eventId.hashCode()
            )
        } else if (event != null) {
            CustomEventNotification.show(context, event)
        }
    }
}

object CustomEventNotification {
    private const val CHANNEL_ID = "custom_event_reminders"

    fun show(context: Context, event: CustomCalendarEvent) {
        show(
            context = context,
            title = event.title,
            startTime = event.startTime,
            location = event.location,
            description = event.description,
            notificationId = event.id.hashCode()
        )
    }

    fun show(
        context: Context,
        title: String,
        startTime: String,
        location: String,
        description: String,
        notificationId: Int
    ) {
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
            notificationId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar_month)
            .setContentTitle(title)
            .setContentText("$startTime • $location")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    description.ifBlank { location }
                )
            )
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}

class CustomEventBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CustomEventReminderScheduler.scheduleAll(
                context,
                CustomCalendarEventPreferences.load(context)
            )
            CustomEventReminderScheduler.scheduleAllReminders(
                context,
                EventReminderPreferences.load(context)
            )
        }
    }
}
