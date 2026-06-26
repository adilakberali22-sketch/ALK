package com.example.data.api

import android.content.Context
import android.util.Log
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

// --- GEMINI API DATA STRUCTURES ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "topK") val topK: Int? = null,
    @Json(name = "responseModalities") val responseModalities: List<String>? = null,
    @Json(name = "imageConfig") val imageConfig: ImageConfig? = null,
    @Json(name = "speechConfig") val speechConfig: SpeechConfig? = null
)

@JsonClass(generateAdapter = true)
data class ImageConfig(
    @Json(name = "aspectRatio") val aspectRatio: String? = "1:1",
    @Json(name = "imageSize") val imageSize: String? = "1K"
)

@JsonClass(generateAdapter = true)
data class SpeechConfig(
    @Json(name = "voiceConfig") val voiceConfig: VoiceConfig
)

@JsonClass(generateAdapter = true)
data class VoiceConfig(
    @Json(name = "prebuiltVoiceConfig") val prebuiltVoiceConfig: PrebuiltVoiceConfig
)

@JsonClass(generateAdapter = true)
data class PrebuiltVoiceConfig(
    @Json(name = "voiceName") val voiceName: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null,
    @Json(name = "finishReason") val finishReason: String? = null
)

// --- GOOGLE WORKSPACE API DATA STRUCTURES ---

@JsonClass(generateAdapter = true)
data class GmailListResponse(
    @Json(name = "messages") val messages: List<GmailMessageHeader>? = null
)

@JsonClass(generateAdapter = true)
data class GmailMessageHeader(
    @Json(name = "id") val id: String,
    @Json(name = "threadId") val threadId: String
)

@JsonClass(generateAdapter = true)
data class GmailMessage(
    @Json(name = "id") val id: String,
    @Json(name = "snippet") val snippet: String,
    @Json(name = "payload") val payload: GmailPayload? = null
)

@JsonClass(generateAdapter = true)
data class GmailPayload(
    @Json(name = "headers") val headers: List<GmailHeader>? = null
)

@JsonClass(generateAdapter = true)
data class GmailHeader(
    @Json(name = "name") val name: String,
    @Json(name = "value") val value: String
)

@JsonClass(generateAdapter = true)
data class GmailDraftRequest(
    @Json(name = "message") val message: GmailDraftMessage
)

@JsonClass(generateAdapter = true)
data class GmailDraftMessage(
    @Json(name = "raw") val raw: String // Base64url encoded MIME message
)

@JsonClass(generateAdapter = true)
data class CalendarListResponse(
    @Json(name = "items") val items: List<CalendarEvent>? = null
)

@JsonClass(generateAdapter = true)
data class CalendarEvent(
    @Json(name = "id") val id: String? = null,
    @Json(name = "summary") val summary: String,
    @Json(name = "description") val description: String? = null,
    @Json(name = "start") val start: EventTime,
    @Json(name = "end") val end: EventTime
)

@JsonClass(generateAdapter = true)
data class EventTime(
    @Json(name = "dateTime") val dateTime: String? = null,
    @Json(name = "date") val date: String? = null
)

// --- RETROFIT INTERFACES ---

interface GeminiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

interface GoogleWorkspaceService {
    @GET("gmail/v1/users/me/messages")
    suspend fun listMessages(
        @Header("Authorization") authHeader: String,
        @Query("maxResults") maxResults: Int = 10
    ): GmailListResponse

    @GET("gmail/v1/users/me/messages/{id}")
    suspend fun getMessage(
        @Header("Authorization") authHeader: String,
        @Path("id") id: String
    ): GmailMessage

    @POST("gmail/v1/users/me/drafts")
    suspend fun createDraft(
        @Header("Authorization") authHeader: String,
        @Body request: GmailDraftRequest
    ): ResponseBody

    @GET("calendar/v3/calendars/primary/events")
    suspend fun listEvents(
        @Header("Authorization") authHeader: String,
        @Query("timeMin") timeMin: String,
        @Query("maxResults") maxResults: Int = 15
    ): CalendarListResponse

    @POST("calendar/v3/calendars/primary/events")
    suspend fun createEvent(
        @Header("Authorization") authHeader: String,
        @Body event: CalendarEvent
    ): CalendarEvent
}

// --- RETROFIT CLIENT OBJECT ---

object ApiClient {
    private const val GOOGLE_BASE_URL = "https://www.googleapis.com/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val geminiService: GeminiService by lazy {
        Retrofit.Builder()
            .baseUrl(GEMINI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiService::class.java)
    }

    val workspaceService: GoogleWorkspaceService by lazy {
        Retrofit.Builder()
            .baseUrl(GOOGLE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GoogleWorkspaceService::class.java)
    }
}
