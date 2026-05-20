package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.repository.EventRepository
import com.campusevents.explorer.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Bookmarks screen.
 * Observes the Room database reactively — UI updates automatically when
 * bookmarks are added or removed from any screen.
 */
@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    /**
     * Flow of all bookmarked events.
     * Backed by Room's Flow — emits a new list whenever the database changes.
     */
    val bookmarkedEvents: StateFlow<List<Event>> = repository
        .getBookmarkedEvents()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Remove a bookmark. Triggers a Room update, which propagates back
     * to [bookmarkedEvents] automatically.
     */
    fun removeBookmark(eventId: Int) {
        viewModelScope.launch {
            repository.removeBookmark(eventId)
        }
    }
}
