package com.campusevents.explorer.data.datasource

import android.content.Context
import com.campusevents.explorer.model.Event
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local data source that reads events from the bundled JSON file in res/raw/events.json.
 *
 * In a production app, this could be replaced with a Retrofit/Firebase implementation
 * while keeping the Repository interface unchanged (Clean Architecture benefit).
 */
@Singleton
class LocalEventDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {

    /**
     * Cache the parsed events in memory so we don't re-parse on every call.
     */
    private var cachedEvents: List<Event>? = null

    /**
     * Reads and parses the events.json file from raw resources.
     * Results are cached after the first load.
     *
     * @return List of [Event] objects sorted by date (soonest first — Smart Feature).
     */
    fun getEvents(): List<Event> {
        // Return cached events if available
        cachedEvents?.let { return it }

        return try {
            // Read raw JSON from res/raw/events.json
            val inputStream = context.resources.openRawResource(
                context.resources.getIdentifier("events", "raw", context.packageName)
            )
            val jsonString = inputStream.bufferedReader().use { it.readText() }

            // Parse JSON into List<Event> using Gson
            val type = object : TypeToken<List<Event>>() {}.type
            val events: List<Event> = gson.fromJson(jsonString, type)

            // SMART FEATURE: Sort events by date so upcoming events appear first.
            // Events with dates closest to today are shown at the top.
            val sortedEvents = events.sortedBy { it.date }

            // Cache and return
            cachedEvents = sortedEvents
            sortedEvents
        } catch (e: Exception) {
            // Return empty list gracefully if parsing fails
            emptyList()
        }
    }

    /**
     * Find a specific event by ID.
     */
    fun getEventById(id: Int): Event? {
        return getEvents().find { it.id == id }
    }
}
