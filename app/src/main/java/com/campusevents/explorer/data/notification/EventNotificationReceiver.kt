package com.campusevents.explorer.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.campusevents.explorer.MainActivity

/**
 * BroadcastReceiver that fires event reminder notifications.
 * Scheduled via AlarmManager when a user bookmarks an event.
 */
class EventNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        val eventTitle = intent.getStringExtra(EXTRA_EVENT_TITLE) ?: "Upcoming Event"
        val eventDate = intent.getStringExtra(EXTRA_EVENT_DATE) ?: ""

        showNotification(context, eventId, eventTitle, eventDate)
    }

    private fun showNotification(
        context: Context,
        eventId: Int,
        title: String,
        date: String
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel (required for Android 8.0+)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Event Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for upcoming campus events"
        }
        notificationManager.createNotificationChannel(channel)

        // Intent to open the app when notification is tapped
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_event_id", eventId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, eventId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("📅 Event Tomorrow: $title")
            .setContentText("Don't forget! The event is on $date. Tap to view details.")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Don't forget! \"$title\" is happening tomorrow on $date. Tap to open registration details."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(eventId, notification)
    }

    companion object {
        const val CHANNEL_ID = "campus_events_reminders"
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_EVENT_DATE = "extra_event_date"
    }
}
