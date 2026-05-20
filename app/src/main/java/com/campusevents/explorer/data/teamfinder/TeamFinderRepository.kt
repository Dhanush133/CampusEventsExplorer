package com.campusevents.explorer.data.teamfinder

import com.campusevents.explorer.data.database.TeamPostDao
import com.campusevents.explorer.data.database.TeamPostEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class TeamPost(
    val id: Int = 0,
    val eventId: Int,
    val eventTitle: String,
    val name: String,
    val college: String,
    val skills: String,
    val lookingFor: String,
    val contact: String,
    val postedAt: Long = System.currentTimeMillis()
)

fun TeamPostEntity.toTeamPost() = TeamPost(
    id = id, eventId = eventId, eventTitle = eventTitle,
    name = name, college = college, skills = skills,
    lookingFor = lookingFor, contact = contact, postedAt = postedAt
)

fun TeamPost.toEntity() = TeamPostEntity(
    id = id, eventId = eventId, eventTitle = eventTitle,
    name = name, college = college, skills = skills,
    lookingFor = lookingFor, contact = contact, postedAt = postedAt
)

@Singleton
class TeamFinderRepository @Inject constructor(
    private val dao: TeamPostDao
) {
    fun getPostsForEvent(eventId: Int): Flow<List<TeamPost>> =
        dao.getPostsForEvent(eventId).map { list -> list.map { it.toTeamPost() } }

    fun getAllPosts(): Flow<List<TeamPost>> =
        dao.getAllPosts().map { list -> list.map { it.toTeamPost() } }

    suspend fun addPost(post: TeamPost) = dao.insertPost(post.toEntity())

    suspend fun deletePost(postId: Int) = dao.deletePost(postId)
}
