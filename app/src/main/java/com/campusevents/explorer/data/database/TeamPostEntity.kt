package com.campusevents.explorer.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "team_posts")
data class TeamPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: Int,
    val eventTitle: String,
    val name: String,
    val college: String,
    val skills: String,           // comma-separated: "Flutter, Firebase, UI/UX"
    val lookingFor: String,       // what skills they need in teammates
    val contact: String,          // email / Instagram / phone
    val postedAt: Long = System.currentTimeMillis()
)

@Dao
interface TeamPostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: TeamPostEntity)

    @Query("SELECT * FROM team_posts WHERE eventId = :eventId ORDER BY postedAt DESC")
    fun getPostsForEvent(eventId: Int): Flow<List<TeamPostEntity>>

    @Query("SELECT * FROM team_posts ORDER BY postedAt DESC")
    fun getAllPosts(): Flow<List<TeamPostEntity>>

    @Query("DELETE FROM team_posts WHERE id = :id")
    suspend fun deletePost(id: Int)
}
