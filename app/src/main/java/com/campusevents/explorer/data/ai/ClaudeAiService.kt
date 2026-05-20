package com.campusevents.explorer.data.ai

import android.content.Context
import com.campusevents.explorer.model.Event
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

// ─── Data classes ─────────────────────────────────────────────────────────────

data class ClaudeRequest(
    val model: String = "claude-opus-4-5",
    @SerializedName("max_tokens") val maxTokens: Int = 1024,
    val messages: List<ClaudeMessage>
)

data class ClaudeMessage(val role: String, val content: String)
data class ClaudeResponse(val content: List<ClaudeContent>)
data class ClaudeContent(val type: String, val text: String?)

data class RecommendationResult(
    val recommendedEventIds: List<Int>,
    val reasoning: String,
    val personalizedMessage: String
)

/**
 * Calls the Claude API to generate personalized event recommendations.
 * API key is stored in SharedPreferences — never hardcoded.
 */
@Singleton
class ClaudeAiService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {
    companion object {
        private const val API_URL = "https://api.anthropic.com/v1/messages"
        private const val API_VERSION = "2023-06-01"
        private const val PREFS_NAME = "api_prefs"
        private const val KEY_NAME = "anthropic_key"
    }

    private fun getApiKey(): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NAME, "") ?: ""

    fun hasApiKey(): Boolean = getApiKey().isNotBlank()

    suspend fun getRecommendations(
        bookmarkedEvents: List<Event>,
        allEvents: List<Event>,
        userCollege: String = ""
    ): RecommendationResult = withContext(Dispatchers.IO) {

        val bookmarkedIds = bookmarkedEvents.map { it.id }.toSet()
        val candidates = allEvents.filter { it.id !in bookmarkedIds }

        if (bookmarkedEvents.isEmpty()) {
            return@withContext RecommendationResult(
                recommendedEventIds = candidates.take(3).map { it.id },
                reasoning = "Showing popular upcoming events",
                personalizedMessage = "Bookmark events you like and I'll personalise AI recommendations just for you! 🎯"
            )
        }

        val apiKey = getApiKey()
        if (apiKey.isBlank()) {
            return@withContext fallbackRecommendations(candidates, bookmarkedEvents)
        }

        val bookmarkSummary = bookmarkedEvents.joinToString("\n") {
            "- ${it.title} (${it.category}, ${if (it.isOnline) "Online" else "Offline"}, ${it.college})"
        }
        val candidatesSummary = candidates.joinToString("\n") {
            "[ID:${it.id}] ${it.title} | ${it.category} | ${if (it.isOnline) "Online" else "Offline"} | ${it.college} | ${it.date}"
        }

        val prompt = """
You are an AI assistant helping a student in India discover campus hackathons and workshops.

The student has bookmarked these events (their interests):
$bookmarkSummary
${if (userCollege.isNotBlank()) "Student's college: $userCollege" else ""}

From the following candidate events, recommend the TOP 3 most relevant ones.
Return ONLY a JSON object — no markdown, no explanation, just raw JSON:
{
  "recommendedEventIds": [id1, id2, id3],
  "reasoning": "Brief reason why these match their interests (1 sentence)",
  "personalizedMessage": "Friendly 1-sentence message to the student about why they'd enjoy these"
}

Candidate events:
$candidatesSummary

Choose IDs only from the candidates list. Return valid JSON only.
""".trimIndent()

        return@withContext try {
            val body = gson.toJson(
                ClaudeRequest(messages = listOf(ClaudeMessage("user", prompt)))
            )
            val request = Request.Builder()
                .url(API_URL)
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", API_VERSION)
                .addHeader("content-type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext fallbackRecommendations(candidates, bookmarkedEvents)
            }

            val claudeResponse = gson.fromJson(responseBody, ClaudeResponse::class.java)
            val text = claudeResponse.content.firstOrNull { it.type == "text" }?.text
                ?: return@withContext fallbackRecommendations(candidates, bookmarkedEvents)

            gson.fromJson(text.trim(), RecommendationResult::class.java)

        } catch (e: Exception) {
            fallbackRecommendations(candidates, bookmarkedEvents)
        }
    }

    private fun fallbackRecommendations(
        candidates: List<Event>,
        bookmarks: List<Event>
    ): RecommendationResult {
        val topCategory = bookmarks.groupBy { it.category }
            .maxByOrNull { it.value.size }?.key ?: ""
        val prefersOnline = bookmarks.count { it.isOnline } > bookmarks.size / 2

        val scored = candidates.sortedByDescending { event ->
            var score = 0
            if (event.category == topCategory) score += 3
            if (event.isOnline == prefersOnline) score += 2
            score
        }

        return RecommendationResult(
            recommendedEventIds = scored.take(3).map { it.id },
            reasoning = "Matched by your preferred category and event mode",
            personalizedMessage = "Here are events that match your interests! Add an API key in Settings for smarter Claude AI recommendations. 🤖"
        )
    }
}
