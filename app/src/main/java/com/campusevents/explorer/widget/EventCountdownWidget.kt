package com.campusevents.explorer.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.campusevents.explorer.MainActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Home screen widget showing countdown to the next bookmarked event.
 */
class EventCountdownWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val eventTitle   = prefs.getString("next_event_title", null)
        val eventDate    = prefs.getString("next_event_date", null)
        val eventCollege = prefs.getString("next_event_college", "") ?: ""

        provideContent {
            WidgetContent(
                eventTitle   = eventTitle,
                eventDate    = eventDate,
                eventCollege = eventCollege,
                context      = context
            )
        }
    }
}

@Composable
private fun WidgetContent(
    eventTitle: String?,
    eventDate: String?,
    eventCollege: String,
    context: Context
) {
    val daysUntil: Long? = if (eventDate == null) null else {
        try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(eventDate, formatter))
        } catch (e: Exception) { null }
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF4F46E5))
            .cornerRadius(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (eventTitle == null || daysUntil == null) {
                Text(
                    text = "📅 Campus Events",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    text = "Bookmark an event to see countdown",
                    style = TextStyle(
                        color = ColorProvider(Color.White.copy(alpha = 0.8f)),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                )
            } else {
                val countdownText = when {
                    daysUntil < 0  -> "Ended"
                    daysUntil == 0L -> "TODAY! 🔥"
                    daysUntil == 1L -> "TOMORROW!"
                    else            -> "$daysUntil days left"
                }

                Text(
                    text = countdownText,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontWeight = FontWeight.Bold,
                        fontSize = if (daysUntil <= 1) 18.sp else 24.sp
                    )
                )

                Spacer(GlanceModifier.height(6.dp))

                Text(
                    text = eventTitle,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 2
                )

                if (eventCollege.isNotBlank()) {
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = eventCollege,
                        style = TextStyle(
                            color = ColorProvider(Color.White.copy(alpha = 0.7f)),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class EventCountdownWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = EventCountdownWidget()
}

object WidgetUpdater {
    fun updateNextEvent(
        context: Context,
        title: String,
        date: String,
        college: String
    ) {
        context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("next_event_title", title)
            .putString("next_event_date", date)
            .putString("next_event_college", college)
            .apply()
    }
}
