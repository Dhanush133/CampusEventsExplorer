package com.campusevents.explorer.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.campusevents.explorer.model.Event
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Helper object for scheduling and cancelling event reminder notifications.
 * Schedules a notification 1 day before the event.
 */
object NotificationScheduler {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    /**
     * Schedule a reminder notification 1 day before the event.
     * If the event is in the past or the reminder time has already passed, does nothing.
     */
    fun scheduleEventReminder(context: Context, event: Event) {
        try {
            val eventDate = LocalDate.parse(event.date, dateFormatter)
            val reminderDate = eventDate.minusDays(1) // Remind 1 day before
            val reminderDateTime = LocalDateTime.of(reminderDate, LocalTime.of(9, 0)) // 9 AM

            val reminderMillis = reminderDateTime
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            // Don't schedule if reminder time is in the past
            if (reminderMillis <= System.currentTimeMillis()) return

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            val intent = Intent(context, EventNotificationReceiver::class.java).apply {
                putExtra(EventNotificationReceiver.EXTRA_EVENT_ID, event.id)
                putExtra(EventNotificationReceiver.EXTRA_EVENT_TITLE, event.title)
                putExtra(EventNotificationReceiver.EXTRA_EVENT_DATE, event.date)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                event.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Use setAndAllowWhileIdle for reliable delivery even in doze mode
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminderMillis,
                pendingIntent
            )
        } catch (e: Exception) {
            // Silently fail — notification is a nice-to-have, not critical
        }
    }

    /**
     * Cancel a previously scheduled event reminder.
     */
    fun cancelEventReminder(context: Context, eventId: Int) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, EventNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                eventId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        } catch (e: Exception) {
            // Ignore errors when cancelling
        }
    }
}
