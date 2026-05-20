package com.campusevents.explorer.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─────────────────────────────────────────────────────────────────────────────
// BOOKMARK ENTITY + DAO
// ─────────────────────────────────────────────────────────────────────────────

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val eventId: Int,
    val title: String,
    val college: String,
    val date: String,
    val category: String,
    val isOnline: Boolean,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Dao
interface BookmarkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE eventId = :eventId")
    suspend fun deleteBookmark(eventId: Int)

    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE eventId = :eventId)")
    fun isBookmarked(eventId: Int): Flow<Boolean>

    @Query("SELECT eventId FROM bookmarks")
    suspend fun getAllBookmarkedIds(): List<Int>
}

// ─────────────────────────────────────────────────────────────────────────────
// USER EVENT ENTITY + DAO
// ─────────────────────────────────────────────────────────────────────────────

@Entity(tableName = "user_events")
data class UserEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val college: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val isOnline: Boolean,
    val category: String,
    val registrationLink: String,
    val organizer: String = "",
    val prize: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface UserEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: UserEventEntity): Long

    @Update
    suspend fun updateEvent(event: UserEventEntity)

    @Delete
    suspend fun deleteEvent(event: UserEventEntity)

    @Query("DELETE FROM user_events WHERE id = :id")
    suspend fun deleteEventById(id: Int)

    @Query("SELECT * FROM user_events ORDER BY date ASC")
    fun getAllUserEvents(): Flow<List<UserEventEntity>>

    @Query("SELECT * FROM user_events WHERE id = :id")
    suspend fun getUserEventById(id: Int): UserEventEntity?
}
