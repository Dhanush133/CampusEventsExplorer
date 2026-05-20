package com.campusevents.explorer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusevents.explorer.ui.viewmodels.AddEditEventViewModel

/**
 * Add / Edit Event Screen.
 * When [editEventId] is null  → Adding a new event.
 * When [editEventId] is set   → Editing an existing user event.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEventScreen(
    editEventId: Int? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddEditEventViewModel = hiltViewModel()
) {
    // Load existing event data when editing
    LaunchedEffect(editEventId) {
        editEventId?.let { viewModel.loadEventForEdit(it) }
    }

    val title       by viewModel.title.collectAsState()
    val college     by viewModel.college.collectAsState()
    val description by viewModel.description.collectAsState()
    val date        by viewModel.date.collectAsState()
    val time        by viewModel.time.collectAsState()
    val location    by viewModel.location.collectAsState()
    val isOnline    by viewModel.isOnline.collectAsState()
    val category    by viewModel.category.collectAsState()
    val regLink     by viewModel.regLink.collectAsState()
    val organizer   by viewModel.organizer.collectAsState()
    val prize       by viewModel.prize.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val errorMsg    by viewModel.errorMessage.collectAsState()

    // Navigate back after save
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) onSaved()
    }

    // Show error snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMsg) {
        errorMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (viewModel.isEditing) "Edit Event" else "Add New Event",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // Save button fixed at bottom
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.background
            ) {
                Button(
                    onClick = { viewModel.saveEvent() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (viewModel.isEditing) "Save Changes" else "Add Event",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            SectionLabel("Basic Info")

            // Title
            EventTextField(
                value = title,
                onValueChange = viewModel::setTitle,
                label = "Event Title *",
                placeholder = "e.g. HackIndia 2025",
                icon = Icons.Outlined.Title
            )

            Spacer(modifier = Modifier.height(12.dp))

            // College / Organizer
            EventTextField(
                value = college,
                onValueChange = viewModel::setCollege,
                label = "College / Institution *",
                placeholder = "e.g. IIT Bombay",
                icon = Icons.Outlined.School
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Organizer
            EventTextField(
                value = organizer,
                onValueChange = viewModel::setOrganizer,
                label = "Organizer / Club",
                placeholder = "e.g. Tech Club",
                icon = Icons.Outlined.Groups
            )

            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel("Date & Time")

            // Date
            EventTextField(
                value = date,
                onValueChange = viewModel::setDate,
                label = "Date * (YYYY-MM-DD)",
                placeholder = "e.g. 2025-06-15",
                icon = Icons.Outlined.CalendarMonth
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Time
            EventTextField(
                value = time,
                onValueChange = viewModel::setTime,
                label = "Time",
                placeholder = "e.g. 09:00 AM",
                icon = Icons.Outlined.Schedule
            )

            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel("Category & Mode")

            // Category toggle
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Hackathon", "Workshop").forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { viewModel.setCategory(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = androidx.compose.ui.graphics.Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Online toggle
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            if (isOnline) Icons.Outlined.Wifi else Icons.Outlined.LocationOn,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isOnline) "Online Event" else "In-Person Event",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = isOnline,
                        onCheckedChange = viewModel::setIsOnline
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel("Location & Registration")

            // Location
            EventTextField(
                value = location,
                onValueChange = viewModel::setLocation,
                label = if (isOnline) "Platform / Link" else "Venue",
                placeholder = if (isOnline) "e.g. Zoom / Google Meet" else "e.g. Main Auditorium, Delhi",
                icon = if (isOnline) Icons.Outlined.Wifi else Icons.Outlined.LocationOn
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Registration link
            EventTextField(
                value = regLink,
                onValueChange = viewModel::setRegLink,
                label = "Registration Link",
                placeholder = "https://...",
                icon = Icons.Outlined.Link
            )

            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel("Details")

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = viewModel::setDescription,
                label = { Text("Description") },
                placeholder = { Text("Describe the event, tracks, eligibility...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Prize
            EventTextField(
                value = prize,
                onValueChange = viewModel::setPrize,
                label = "Prize / Reward",
                placeholder = "e.g. ₹50,000 or Certificate",
                icon = Icons.Outlined.EmojiEvents
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REUSABLE FORM SUB-COMPONENTS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun EventTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
        leadingIcon = {
            Icon(icon, null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp))
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}
