package com.campusevents.explorer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookmarkEntity::class,
        UserEventEntity::class,
        TeamPostEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CampusEventsDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun userEventDao(): UserEventDao
    abstract fun teamPostDao(): TeamPostDao

    companion object {
        const val DATABASE_NAME = "campus_events_db"
    }
}
