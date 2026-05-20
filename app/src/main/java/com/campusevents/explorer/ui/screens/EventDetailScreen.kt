package com.campusevents.explorer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusevents.explorer.model.Event
import com.campusevents.explorer.ui.components.CategoryBadge
import com.campusevents.explorer.ui.components.DetailInfoRow
import com.campusevents.explorer.ui.components.ModeBadge
import com.campusevents.explorer.ui.components.formatDate
import com.campusevents.explorer.ui.theme.OfflineAmber
import com.campusevents.explorer.ui.theme.OnlineBlue
import com.campusevents.explorer.ui.viewmodels.EventDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: Int,
    onBack: () -> Unit,
    onEditEvent: (Int) -> Unit = {},
    onFindTeammates: (Int, String) -> Unit = { _, _ -> },
    viewModel: EventDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val event by viewModel.event.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val isUserEvent by viewModel.isUserEvent.collectAsState()
    val deleted by viewModel.deleted.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(eventId) { viewModel.loadEvent(eventId) }
    LaunchedEffect(deleted) { if (deleted) onBack() }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(Icons.Outlined.DeleteOutline, null,
                    tint = MaterialTheme.colorScheme.error)
            },
            title = { Text("Delete Event?", fontWeight = FontWeight.SemiBold) },
            text = { Text("This will permanently delete \"${event?.title}\". Cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; viewModel.deleteEvent() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    event?.let { currentEvent ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        if (isUserEvent) {
                            IconButton(onClick = { onEditEvent(eventId) }) {
                                Icon(Icons.Outlined.Edit, "Edit",
                                    tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Outlined.DeleteOutline, "Delete",
                                    tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        IconButton(onClick = { viewModel.toggleBookmark() }) {
                            Icon(
                                if (isBookmarked) Icons.Filled.Bookmark
                                else Icons.Filled.BookmarkBorder,
                                "Bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.background
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Find Teammates button
                        OutlinedButton(
                            onClick = { onFindTeammates(currentEvent.id, currentEvent.title) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Groups, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Find Team", fontWeight = FontWeight.SemiBold)
                        }
                        // Register button
                        if (currentEvent.registrationLink.isNotBlank()) {
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(currentEvent.registrationLink)
                                    )
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.weight(1.5f).height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Outlined.OpenInNew, null,
                                    modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Register Now", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
            ) {
                // "Added by you" badge for user events
                if (isUserEvent) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.PersonAdd, null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.secondary)
                            Text("Added by you",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryBadge(category = currentEvent.category)
                    ModeBadge(isOnline = currentEvent.isOnline)
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = currentEvent.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Groups, null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "By ${currentEvent.organizer.ifBlank { currentEvent.college }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Info card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DetailInfoRow(Icons.Outlined.CalendarMonth, "Date",
                            formatDate(currentEvent.date))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        DetailInfoRow(Icons.Outlined.Schedule, "Time",
                            currentEvent.time.ifBlank { "TBA" })
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        DetailInfoRow(
                            icon = if (currentEvent.isOnline) Icons.Outlined.Wifi
                                   else Icons.Outlined.LocationOn,
                            label = if (currentEvent.isOnline) "Platform" else "Venue",
                            value = currentEvent.location.ifBlank { "TBA" },
                            tint = if (currentEvent.isOnline) OnlineBlue else OfflineAmber
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        DetailInfoRow(Icons.Outlined.School, "Hosted by", currentEvent.college)
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text("About This Event",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = currentEvent.description.ifBlank { "No description provided." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Prize card
                if (currentEvent.prize.isNotBlank()) {
                    Spacer(Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3)),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.EmojiEvents, "Prize",
                                tint = Color(0xFFD97706), modifier = Modifier.size(28.dp))
                            Column {
                                Text("Prize Pool",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF92400E))
                                Text(currentEvent.prize,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF78350F))
                            }
                        }
                    }
                }

                // Bookmark reminder card
                Spacer(Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBookmarked)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isBookmarked) "Event saved!" else "Save this event",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (isBookmarked) "You'll be reminded a day before."
                                else "Bookmark to get a reminder before the event.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isBookmarked) {
                            TextButton(onClick = { viewModel.toggleBookmark() }) {
                                Text("Save", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
