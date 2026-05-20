package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.repository.EventRepository
import com.campusevents.explorer.model.Event
import com.campusevents.explorer.model.EventCategory
import com.campusevents.explorer.model.EventMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val events: List<Event>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(EventCategory.ALL)
    val selectedCategory: StateFlow<EventCategory> = _selectedCategory.asStateFlow()

    private val _selectedMode = MutableStateFlow(EventMode.ALL)
    val selectedMode: StateFlow<EventMode> = _selectedMode.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)

    // Observe ALL events (JSON + user-created) reactively
    private val _allEvents: StateFlow<List<Event>> = repository.getAllEventsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<HomeUiState> = combine(
        _allEvents, _searchQuery, _selectedCategory, _selectedMode, _refreshTrigger
    ) { events, query, category, mode, _ ->
        val categoryFilter = if (category == EventCategory.ALL) "" else category.displayName
        val modeFilter = when (mode) {
            EventMode.ALL -> null; EventMode.ONLINE -> true; EventMode.OFFLINE -> false
        }
        val filtered = events.filter { event ->
            val matchSearch = query.isEmpty() ||
                event.title.contains(query, ignoreCase = true) ||
                event.college.contains(query, ignoreCase = true)
            val matchCat = categoryFilter.isEmpty() ||
                event.category.equals(categoryFilter, ignoreCase = true)
            val matchMode = modeFilter == null || event.isOnline == modeFilter
            matchSearch && matchCat && matchMode
        }
        HomeUiState.Success(filtered) as HomeUiState
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun onSearchQueryChanged(q: String) { _searchQuery.value = q }
    fun onCategorySelected(c: EventCategory) { _selectedCategory.value = c }
    fun onModeSelected(m: EventMode) { _selectedMode.value = m }
    fun refresh() { _refreshTrigger.value++ }

    fun toggleBookmark(event: Event, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch { repository.toggleBookmark(event, isCurrentlyBookmarked) }
    }

    fun isEventBookmarked(eventId: Int): Flow<Boolean> = repository.isEventBookmarked(eventId)

    // ── Add / Edit / Delete ───────────────────────────────────────────────────

    fun addEvent(event: Event) {
        viewModelScope.launch { repository.addUserEvent(event) }
    }

    fun deleteEvent(eventId: Int) {
        viewModelScope.launch { repository.deleteUserEvent(eventId) }
    }
}
