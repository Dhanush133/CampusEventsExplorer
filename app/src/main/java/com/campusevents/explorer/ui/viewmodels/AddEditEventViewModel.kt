package com.campusevents.explorer.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusevents.explorer.data.repository.EventRepository
import com.campusevents.explorer.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Add / Edit Event screen.
 * Pre-populates fields when editing an existing user event.
 */
@HiltViewModel
class AddEditEventViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    // Form fields as individual StateFlows for two-way binding
    private val _title       = MutableStateFlow("")
    private val _college     = MutableStateFlow("")
    private val _description = MutableStateFlow("")
    private val _date        = MutableStateFlow("")
    private val _time        = MutableStateFlow("")
    private val _location    = MutableStateFlow("")
    private val _isOnline    = MutableStateFlow(false)
    private val _category    = MutableStateFlow("Hackathon")
    private val _regLink     = MutableStateFlow("")
    private val _organizer   = MutableStateFlow("")
    private val _prize       = MutableStateFlow("")

    val title:       StateFlow<String>  = _title.asStateFlow()
    val college:     StateFlow<String>  = _college.asStateFlow()
    val description: StateFlow<String>  = _description.asStateFlow()
    val date:        StateFlow<String>  = _date.asStateFlow()
    val time:        StateFlow<String>  = _time.asStateFlow()
    val location:    StateFlow<String>  = _location.asStateFlow()
    val isOnline:    StateFlow<Boolean> = _isOnline.asStateFlow()
    val category:    StateFlow<String>  = _category.asStateFlow()
    val regLink:     StateFlow<String>  = _regLink.asStateFlow()
    val organizer:   StateFlow<String>  = _organizer.asStateFlow()
    val prize:       StateFlow<String>  = _prize.asStateFlow()

    // Holds the ID of the event being edited (null = adding new)
    private var editingEventId: Int? = null

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val isEditing get() = editingEventId != null

    /** Load an existing user event into form fields for editing */
    fun loadEventForEdit(eventId: Int) {
        viewModelScope.launch {
            val event = repository.getUserEventById(eventId) ?: return@launch
            editingEventId = eventId
            _title.value       = event.title
            _college.value     = event.college
            _description.value = event.description
            _date.value        = event.date
            _time.value        = event.time
            _location.value    = event.location
            _isOnline.value    = event.isOnline
            _category.value    = event.category
            _regLink.value     = event.registrationLink
            _organizer.value   = event.organizer
            _prize.value       = event.prize
        }
    }

    // Setters for each field
    fun setTitle(v: String)       { _title.value = v }
    fun setCollege(v: String)     { _college.value = v }
    fun setDescription(v: String) { _description.value = v }
    fun setDate(v: String)        { _date.value = v }
    fun setTime(v: String)        { _time.value = v }
    fun setLocation(v: String)    { _location.value = v }
    fun setIsOnline(v: Boolean)   { _isOnline.value = v }
    fun setCategory(v: String)    { _category.value = v }
    fun setRegLink(v: String)     { _regLink.value = v }
    fun setOrganizer(v: String)   { _organizer.value = v }
    fun setPrize(v: String)       { _prize.value = v }

    /** Validate and save the event (add or update) */
    fun saveEvent() {
        // Basic validation
        if (_title.value.isBlank()) { _errorMessage.value = "Title is required"; return }
        if (_college.value.isBlank()) { _errorMessage.value = "College / Organiser is required"; return }
        if (_date.value.isBlank()) { _errorMessage.value = "Date is required (YYYY-MM-DD)"; return }

        val event = Event(
            id = editingEventId ?: 0,
            title = _title.value.trim(),
            college = _college.value.trim(),
            description = _description.value.trim(),
            date = _date.value.trim(),
            time = _time.value.trim().ifBlank { "TBA" },
            location = _location.value.trim().ifBlank { if (_isOnline.value) "Online" else "TBA" },
            isOnline = _isOnline.value,
            category = _category.value,
            registrationLink = _regLink.value.trim(),
            organizer = _organizer.value.trim(),
            prize = _prize.value.trim()
        )

        viewModelScope.launch {
            if (isEditing) repository.updateUserEvent(event)
            else           repository.addUserEvent(event)
            _saveSuccess.value = true
        }
    }

    fun clearError() { _errorMessage.value = null }
}
