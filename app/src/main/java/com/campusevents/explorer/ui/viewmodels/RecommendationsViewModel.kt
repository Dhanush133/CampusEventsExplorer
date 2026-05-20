package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.ai.ClaudeAiService
import com.campusevents.explorer.data.ai.RecommendationResult
import com.campusevents.explorer.data.repository.EventRepository
import com.campusevents.explorer.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RecommendationState {
    object Idle : RecommendationState()
    object Loading : RecommendationState()
    data class Success(val recommendations: List<Event>, val result: RecommendationResult) : RecommendationState()
    data class Error(val message: String) : RecommendationState()
}

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    private val repository: EventRepository,
    private val aiService: ClaudeAiService
) : ViewModel() {

    private val _state = MutableStateFlow<RecommendationState>(RecommendationState.Idle)
    val state: StateFlow<RecommendationState> = _state.asStateFlow()

    val bookmarkedEvents: StateFlow<List<Event>> = repository.getBookmarkedEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun loadRecommendations(userCollege: String = "") {
        viewModelScope.launch {
            _state.value = RecommendationState.Loading
            try {
                val bookmarks = bookmarkedEvents.value
                val allEvents = repository.getAllEventsFlow().first()
                val result = aiService.getRecommendations(bookmarks, allEvents, userCollege)
                val recommended = result.recommendedEventIds.mapNotNull { id ->
                    allEvents.find { it.id == id }
                }
                _state.value = RecommendationState.Success(recommended, result)
            } catch (e: Exception) {
                _state.value = RecommendationState.Error(
                    e.message ?: "Could not load recommendations"
                )
            }
        }
    }
}
