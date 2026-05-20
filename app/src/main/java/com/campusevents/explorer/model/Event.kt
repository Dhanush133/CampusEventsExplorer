package com.campusevents.explorer.model

import com.google.gson.annotations.SerializedName

/**
 * Core domain model representing a campus event or hackathon.
 * This is the single source of truth used across the entire app.
 */
data class Event(
    val id: Int,
    val title: String,
    val college: String,
    val description: String,
    val date: String,           // ISO format: "YYYY-MM-DD"
    val time: String,           // Human-readable: "09:00 AM"
    val location: String,
    val isOnline: Boolean,
    val category: String,       // "Hackathon" or "Workshop"
    val registrationLink: String,
    val organizer: String = "",
    val prize: String = ""
)

/**
 * Sealed class representing filters that can be applied to the event list.
 */
sealed class EventFilter {
    object All : EventFilter()
    data class ByCategory(val category: String) : EventFilter()
    data class ByMode(val isOnline: Boolean) : EventFilter()
}

/**
 * Enum for event categories used in UI filter chips.
 */
enum class EventCategory(val displayName: String) {
    ALL("All"),
    HACKATHON("Hackathon"),
    WORKSHOP("Workshop")
}

/**
 * Enum for event mode filter.
 */
enum class EventMode(val displayName: String) {
    ALL("All"),
    ONLINE("Online"),
    OFFLINE("Offline")
}
