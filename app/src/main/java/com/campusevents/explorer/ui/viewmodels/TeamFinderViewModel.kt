package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.teamfinder.TeamFinderRepository
import com.campusevents.explorer.data.teamfinder.TeamPost
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeamFinderViewModel @Inject constructor(
    private val repository: TeamFinderRepository
) : ViewModel() {

    private val _posts = MutableStateFlow<List<TeamPost>>(emptyList())
    val posts: StateFlow<List<TeamPost>> = _posts.asStateFlow()

    fun loadPosts(eventId: Int) {
        viewModelScope.launch {
            if (eventId == -1) {
                repository.getAllPosts().collect { _posts.value = it }
            } else {
                repository.getPostsForEvent(eventId).collect { _posts.value = it }
            }
        }
    }

    fun addPost(post: TeamPost) {
        viewModelScope.launch { repository.addPost(post) }
    }

    fun deletePost(postId: Int) {
        viewModelScope.launch { repository.deletePost(postId) }
    }
}
