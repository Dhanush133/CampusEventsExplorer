package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.repository.EventRepository
import com.campusevents.explorer.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _event = MutableStateFlow<Event?>(null)
    val event: StateFlow<Event?> = _event.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    // True if this event was created by the user (can be edited/deleted)
    val isUserEvent: StateFlow<Boolean> = _event.map { it != null && it.id >= 10000 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    fun loadEvent(eventId: Int) {
        viewModelScope.launch {
            val loaded = if (eventId >= 10000) repository.getUserEventById(eventId)
                         else repository.getEventById(eventId)
            _event.value = loaded

            loaded?.let {
                repository.isEventBookmarked(eventId).collect { bookmarked ->
                    _isBookmarked.value = bookmarked
                }
            }
        }
    }

    fun toggleBookmark() {
        val current = _event.value ?: return
        viewModelScope.launch { repository.toggleBookmark(current, _isBookmarked.value) }
    }

    fun deleteEvent() {
        val current = _event.value ?: return
        viewModelScope.launch {
            repository.deleteUserEvent(current.id)
            _deleted.value = true
        }
    }
}
