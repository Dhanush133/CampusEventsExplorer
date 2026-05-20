package com.campusevents.explorer.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campusevents.explorer.data.ai.ClaudeAiService
import com.campusevents.explorer.model.Event
import com.campusevents.explorer.ui.components.EventCard
import com.campusevents.explorer.ui.viewmodels.RecommendationState
import com.campusevents.explorer.ui.viewmodels.RecommendationsViewModel

@Composable
fun RecommendationsScreen(
    onEventClick: (Int) -> Unit,
    viewModel: RecommendationsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val bookmarks by viewModel.bookmarkedEvents.collectAsState()
    var showApiKeyDialog by remember { mutableStateOf(false) }
    val hasApiKey = remember { mutableStateOf(getSavedApiKey(context).isNotBlank()) }

    LaunchedEffect(Unit) { viewModel.loadRecommendations() }

    if (showApiKeyDialog) {
        ApiKeyDialog(
            onDismiss = { showApiKeyDialog = false },
            onSaved = {
                showApiKeyDialog = false
                hasApiKey.value = true
                viewModel.loadRecommendations()
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {

        // ── Gradient Header ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(
                    listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                ))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, null,
                            tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Column {
                        Text("AI Picks", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            if (hasApiKey.value) "Powered by Claude AI"
                            else "Smart local recommendations",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // API Key setup button
                IconButton(onClick = { showApiKeyDialog = true }) {
                    Icon(
                        if (hasApiKey.value) Icons.Outlined.CheckCircle else Icons.Outlined.Key,
                        contentDescription = "Setup API Key",
                        tint = if (hasApiKey.value) Color(0xFF86EFAC) else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        when (val s = state) {
            is RecommendationState.Idle,
            is RecommendationState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (hasApiKey.value) "Claude is analysing your interests..."
                            else "Finding best matches for you...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is RecommendationState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp,
                        top = 8.dp, bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // AI message card
                    item {
                        AiMessageCard(
                            message = s.result.personalizedMessage,
                            bookmarkCount = bookmarks.size,
                            hasApiKey = hasApiKey.value,
                            onSetupApiKey = { showApiKeyDialog = true }
                        )
                    }

                    if (s.recommendations.isEmpty()) {
                        item { EmptyRecommendations() }
                    } else {
                        item {
                            Text("Recommended for You",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
                        }
                        items(s.recommendations, key = { it.id }) { event ->
                            EventCard(
                                event = event,
                                isBookmarked = bookmarks.any { it.id == event.id },
                                onEventClick = { onEventClick(event.id) },
                                onBookmarkClick = {}
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.loadRecommendations() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Refresh Recommendations")
                        }
                    }
                }
            }

            is RecommendationState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)) {
                        Icon(Icons.Outlined.ErrorOutline, null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Text(s.message, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadRecommendations() }) {
                            Text("Try Again")
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AiMessageCard(
    message: String,
    bookmarkCount: Int,
    hasApiKey: Boolean,
    onSetupApiKey: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Psychology, null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text("Claude says:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            Text(message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer)

            if (bookmarkCount > 0) {
                Spacer(Modifier.height(6.dp))
                Text("📚 Analysed $bookmarkCount bookmarked event${if (bookmarkCount > 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
            }

            // Prompt to add API key if not set
            if (!hasApiKey) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Enable smarter AI picks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium)
                    TextButton(onClick = onSetupApiKey,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("Add API Key →",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRecommendations() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.BookmarkBorder, null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(12.dp))
            Text("Bookmark some events first!",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Bookmark events in Explore, then come back for personalised AI recommendations.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
    }
}
