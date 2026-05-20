package com.campusevents.explorer.data.repository

import android.content.Context
import com.campusevents.explorer.data.database.*
import com.campusevents.explorer.data.datasource.LocalEventDataSource
import com.campusevents.explorer.model.Event
import com.campusevents.explorer.widget.WidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

// ── Converters ────────────────────────────────────────────────────────────────

fun UserEventEntity.toEvent() = Event(
    id = id + 10000,
    title = title, college = college, description = description,
    date = date, time = time, location = location, isOnline = isOnline,
    category = category, registrationLink = registrationLink,
    organizer = organizer, prize = prize
)

fun Event.toUserEventEntity() = UserEventEntity(
    id = if (id >= 10000) id - 10000 else 0,
    title = title, college = college, description = description,
    date = date, time = time, location = location, isOnline = isOnline,
    category = category, registrationLink = registrationLink,
    organizer = organizer, prize = prize
)

@Singleton
class EventRepository @Inject constructor(
    private val localDataSource: LocalEventDataSource,
    private val bookmarkDao: BookmarkDao,
    private val userEventDao: UserEventDao,
    @ApplicationContext private val context: Context
) {

    // ── JSON events ───────────────────────────────────────────────────────────

    fun getAllEvents(): List<Event> = localDataSource.getEvents()

    fun getEventById(id: Int): Event? =
        if (id >= 10000) null else localDataSource.getEventById(id)

    fun getFilteredEvents(
        searchQuery: String = "",
        category: String = "",
        isOnline: Boolean? = null
    ): List<Event> = getAllEvents().filter { event ->
        val matchSearch = searchQuery.isEmpty() ||
            event.title.contains(searchQuery, ignoreCase = true) ||
            event.college.contains(searchQuery, ignoreCase = true)
        val matchCat = category.isEmpty() ||
            event.category.equals(category, ignoreCase = true)
        val matchMode = isOnline == null || event.isOnline == isOnline
        matchSearch && matchCat && matchMode
    }

    // ── User events ───────────────────────────────────────────────────────────

    fun getUserEvents(): Flow<List<Event>> =
        userEventDao.getAllUserEvents().map { list -> list.map { it.toEvent() } }

    suspend fun getUserEventById(id: Int): Event? {
        val realId = if (id >= 10000) id - 10000 else id
        return userEventDao.getUserEventById(realId)?.toEvent()
    }

    suspend fun addUserEvent(event: Event) {
        userEventDao.insertEvent(event.toUserEventEntity().copy(id = 0))
    }

    suspend fun updateUserEvent(event: Event) {
        userEventDao.updateEvent(event.toUserEventEntity())
    }

    suspend fun deleteUserEvent(id: Int) {
        val realId = if (id >= 10000) id - 10000 else id
        userEventDao.deleteEventById(realId)
    }

    // ── Combined stream (JSON + user events) ─────────────────────────────────

    fun getAllEventsFlow(): Flow<List<Event>> =
        userEventDao.getAllUserEvents().map { userEntities ->
            val jsonEvents = localDataSource.getEvents()
            val userEvents = userEntities.map { it.toEvent() }
            (userEvents + jsonEvents).sortedBy { it.date }
        }

    // ── Bookmarks ─────────────────────────────────────────────────────────────

    fun getBookmarkedEvents(): Flow<List<Event>> =
        bookmarkDao.getAllBookmarks().map { entities ->
            entities.mapNotNull { entity ->
                if (entity.eventId >= 10000) getUserEventById(entity.eventId)
                else localDataSource.getEventById(entity.eventId)
            }
        }

    suspend fun bookmarkEvent(event: Event) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                eventId = event.id, title = event.title, college = event.college,
                date = event.date, category = event.category, isOnline = event.isOnline
            )
        )
        // Update widget: find the soonest bookmarked event
        updateWidget()
    }

    suspend fun removeBookmark(eventId: Int) {
        bookmarkDao.deleteBookmark(eventId)
        updateWidget()
    }

    suspend fun toggleBookmark(event: Event, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) removeBookmark(event.id) else bookmarkEvent(event)
    }

    fun isEventBookmarked(eventId: Int): Flow<Boolean> =
        bookmarkDao.isBookmarked(eventId)

    // ── Widget updater ────────────────────────────────────────────────────────

    private suspend fun updateWidget() {
        // Find the soonest upcoming bookmarked event and push to widget
        val bookmarks = bookmarkDao.getAllBookmarks()
            .first()
            .sortedBy { it.date }
            .firstOrNull { it.date.compareTo(java.time.LocalDate.now().toString()) >= 0 }

        if (bookmarks != null) {
            WidgetUpdater.updateNextEvent(
                context = context,
                title = bookmarks.title,
                date = bookmarks.date,
                college = bookmarks.college
            )
        }
    }
}
