package com.campusevents.explorer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusevents.explorer.ui.components.EmptyState
import com.campusevents.explorer.ui.components.EventCard
import com.campusevents.explorer.ui.viewmodels.BookmarksViewModel

/**
 * Bookmarks Screen — shows all saved/bookmarked events.
 *
 * Uses Room's reactive Flow, so the list updates automatically
 * when events are bookmarked/unbookmarked from any screen.
 */
@Composable
fun BookmarksScreen(
    onEventClick: (Int) -> Unit,
    viewModel: BookmarksViewModel = hiltViewModel()
) {
    val bookmarkedEvents by viewModel.bookmarkedEvents.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        BookmarksHeader(count = bookmarkedEvents.size)

        // ── Content ──────────────────────────────────────────────────────────
        if (bookmarkedEvents.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "No Saved Events",
                    subtitle = "Events you bookmark will appear here.\nTap the bookmark icon on any event to save it."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = bookmarkedEvents,
                    key = { it.id }
                ) { event ->
                    // All events shown here ARE bookmarked, so isBookmarked = true
                    EventCard(
                        event = event,
                        isBookmarked = true,
                        onEventClick = { onEventClick(event.id) },
                        onBookmarkClick = {
                            // Tapping bookmark on this screen removes it
                            viewModel.removeBookmark(event.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookmarksHeader(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = "Saved Events",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (count == 0) "Nothing saved yet"
                       else "$count event${if (count == 1) "" else "s"} saved",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.Outlined.Bookmarks,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
    }
}
