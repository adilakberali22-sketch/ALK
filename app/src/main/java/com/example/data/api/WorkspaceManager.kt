package com.example.data.api

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

private val Context.dataStore by preferencesDataStore(name = "workspace_prefs")

data class SimplifiedEmail(
    val id: String,
    val from: String,
    val subject: String,
    val snippet: String,
    val timestamp: String,
    val importance: String // HIGH, MEDIUM, LOW
)

data class SimplifiedEvent(
    val id: String,
    val title: String,
    val description: String,
    val startTime: String,
    val endTime: String,
    val dateLabel: String
)

class WorkspaceManager(private val context: Context) {
    private val tokenKey = stringPreferencesKey("oauth_token")

    val oauthTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[tokenKey]
    }

    val isConnectedFlow: Flow<Boolean> = oauthTokenFlow.map { token ->
        !token.isNullOrEmpty()
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }

    suspend fun disconnect() {
        context.dataStore.edit { preferences ->
            preferences.remove(tokenKey)
        }
    }

    suspend fun getEmails(): List<SimplifiedEmail> {
        val token = oauthTokenFlow.first()
        if (token.isNullOrEmpty()) {
            return getSimulatedEmails()
        }

        return try {
            val response = ApiClient.workspaceService.listMessages("Bearer $token")
            val list = response.messages ?: emptyList()
            list.take(8).map { header ->
                val detail = ApiClient.workspaceService.getMessage("Bearer $token", header.id)
                val headers = detail.payload?.headers ?: emptyList()
                val from = headers.find { it.name.lowercase() == "from" }?.value ?: "Unknown Sender"
                val subject = headers.find { it.name.lowercase() == "subject" }?.value ?: "No Subject"
                val dateStr = headers.find { it.name.lowercase() == "date" }?.value ?: ""

                // Simple importance heuristic
                val importance = when {
                    subject.lowercase().contains("urgent") || (detail.snippet?.lowercase()?.contains("asap") ?: false) -> "HIGH"
                    subject.lowercase().contains("meeting") || subject.lowercase().contains("review") -> "MEDIUM"
                    else -> "LOW"
                }

                SimplifiedEmail(
                    id = detail.id,
                    from = from,
                    subject = subject,
                    snippet = detail.snippet,
                    timestamp = parseGoogleDate(dateStr),
                    importance = importance
                )
            }
        } catch (e: Exception) {
            Log.e("WorkspaceManager", "Gmail live call failed, falling back to simulated", e)
            getSimulatedEmails()
        }
    }

    suspend fun createGmailDraft(to: String, subject: String, body: String): Boolean {
        val token = oauthTokenFlow.first()
        if (token.isNullOrEmpty()) {
            Log.i("WorkspaceManager", "Mock Draft created for $to with subject: $subject")
            return true
        }

        return try {
            // Construct basic MIME structure
            val rawMessage = "To: $to\r\nSubject: $subject\r\n\r\n$body"
            val encodedRaw = Base64.encodeToString(rawMessage.toByteArray(), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val request = GmailDraftRequest(message = GmailDraftMessage(raw = encodedRaw))
            ApiClient.workspaceService.createDraft("Bearer $token", request)
            true
        } catch (e: Exception) {
            Log.e("WorkspaceManager", "Gmail create draft failed", e)
            false
        }
    }

    suspend fun getCalendarEvents(): List<SimplifiedEvent> {
        val token = oauthTokenFlow.first()
        if (token.isNullOrEmpty()) {
            return getSimulatedEvents()
        }

        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val nowStr = sdf.format(Date())

            val response = ApiClient.workspaceService.listEvents("Bearer $token", nowStr)
            val list = response.items ?: emptyList()

            list.map { event ->
                val start = event.start.dateTime ?: event.start.date ?: ""
                val end = event.end.dateTime ?: event.end.date ?: ""
                SimplifiedEvent(
                    id = event.id ?: UUID.randomUUID().toString(),
                    title = event.summary,
                    description = event.description ?: "No description provided.",
                    startTime = formatEventTime(start),
                    endTime = formatEventTime(end),
                    dateLabel = formatDateLabel(start)
                )
            }
        } catch (e: Exception) {
            Log.e("WorkspaceManager", "Calendar live call failed, falling back to simulated", e)
            getSimulatedEvents()
        }
    }

    suspend fun createCalendarEvent(summary: String, description: String, startIso: String, endIso: String): Boolean {
        val token = oauthTokenFlow.first()
        if (token.isNullOrEmpty()) {
            Log.i("WorkspaceManager", "Mock Calendar Event created: $summary")
            return true
        }

        return try {
            val event = CalendarEvent(
                summary = summary,
                description = description,
                start = EventTime(dateTime = startIso),
                end = EventTime(dateTime = endIso)
            )
            ApiClient.workspaceService.createEvent("Bearer $token", event)
            true
        } catch (e: Exception) {
            Log.e("WorkspaceManager", "Calendar create event failed", e)
            false
        }
    }

    // --- HELPER PARSERS ---

    private fun parseGoogleDate(raw: String): String {
        return try {
            val formats = listOf(
                "EEE, d MMM yyyy HH:mm:ss Z",
                "d MMM yyyy HH:mm:ss Z",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
            )
            for (fmt in formats) {
                try {
                    val date = SimpleDateFormat(fmt, Locale.US).parse(raw)
                    if (date != null) {
                        return SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(date)
                    }
                } catch (e: Exception) { /* continue */ }
            }
            raw
        } catch (e: Exception) {
            raw
        }
    }

    private fun formatEventTime(iso: String): String {
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(iso) ?: return iso
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(parsed)
        } catch (e: Exception) {
            iso
        }
    }

    private fun formatDateLabel(iso: String): String {
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso) ?: return iso
            SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(parsed)
        } catch (e: Exception) {
            iso
        }
    }

    // --- SIMULATED/SANDBOX WORKSPACE DATA ---

    private fun getSimulatedEmails(): List<SimplifiedEmail> {
        return listOf(
            SimplifiedEmail(
                "1",
                "Sarah Vance <sarah.v@titaniumtech.io>",
                "🚨 URGENT: Q3 Product Roadmap Alignment",
                "Team, we need to finalize the roadmap by tonight. The client demo is tomorrow morning and we have two critical gaps in the UI layout. Please review and coordinate.",
                "Today, 9:15 AM",
                "HIGH"
            ),
            SimplifiedEmail(
                "2",
                "Alex Rivera <alex.dev@titaniumtech.io>",
                "Code Review Needed: Glassmorphic rendering engine",
                "Hey! I submitted the PR for the dynamic background glow. It leverages native RenderEffect shaders. Let me know if there is any frame drop on target devices.",
                "Today, 8:30 AM",
                "MEDIUM"
            ),
            SimplifiedEmail(
                "3",
                "Google Workspace team",
                "Security Check & Integration Key approved",
                "Your sandbox developer environment for project AIKO has been verified. OAuth scopes for Calendar, Gmail, and Google Grounding are fully active.",
                "Yesterday, 4:10 PM",
                "LOW"
            ),
            SimplifiedEmail(
                "4",
                "Aiko AI Support",
                "Your Companion is ready to evolve!",
                "Hello Companion Trainer! Complete real-world tasks like email summaries, scheduling calendar invites, or conducting web research to earn XP.",
                "Yesterday, 10:00 AM",
                "LOW"
            )
        )
    }

    private fun getSimulatedEvents(): List<SimplifiedEvent> {
        val sdf = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val today = sdf.format(Date())
        val tomorrow = sdf.format(Date(System.currentTimeMillis() + 86400000))

        return listOf(
            SimplifiedEvent(
                "e1",
                "Standup & Daily Alignment",
                "Review daily task logs, unblock development, and sync with the UI design crew.",
                "10:00 AM",
                "10:30 AM",
                today
            ),
            SimplifiedEvent(
                "e2",
                "Deep Work: Refactoring AIKO Core",
                "Focus on implementing the persistent Gemini function calling loop and database listeners.",
                "11:00 AM",
                "1:00 PM",
                today
            ),
            SimplifiedEvent(
                "e3",
                "Client Presentation & Live Review",
                "Present the titanium glassmorphic app prototype. Ensure the evolution animations are smooth.",
                "3:00 PM",
                "4:00 PM",
                today
            ),
            SimplifiedEvent(
                "e4",
                "Brainstorming: Evolving the Emotional Engine",
                "Plan stage 3 evolution: adding voice modulation and customizable character states.",
                "2:00 PM",
                "3:00 PM",
                tomorrow
            )
        )
    }
}
