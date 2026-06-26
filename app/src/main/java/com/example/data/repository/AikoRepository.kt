package com.example.data.repository

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.database.*
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

@JsonClass(generateAdapter = true)
data class AikoDecision(
    val isToolCall: Boolean = false,
    val toolName: String = "none", // list_emails, create_draft, list_events, create_event, web_search, generate_image, none
    val toolArgs: AikoToolArgs? = null,
    val explanation: String? = null,
    val assistantResponse: String,
    val mood: String = "happy",
    val assignedTask: AikoAssignedTask? = null
)

@JsonClass(generateAdapter = true)
data class AikoToolArgs(
    val query: String? = null,
    val to: String? = null,
    val subject: String? = null,
    val body: String? = null,
    val summary: String? = null,
    val description: String? = null,
    val startTime: String? = null, // ISO-8601
    val endTime: String? = null    // ISO-8601
)

@JsonClass(generateAdapter = true)
data class AikoAssignedTask(
    val title: String,
    val description: String,
    val complexity: String // simple, medium, complex
)

class AikoRepository(
    private val context: Context,
    private val userDao: UserDao,
    private val taskDao: TaskDao,
    private val chatDao: ChatMessageDao,
    private val workspaceManager: WorkspaceManager
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val decisionAdapter = moshi.adapter(AikoDecision::class.java)

    val userFlow: Flow<UserEntity?> = userDao.getUserFlow()
    val tasksFlow: Flow<List<TaskEntity>> = taskDao.getAllTasksFlow()
    val chatFlow: Flow<List<ChatMessageEntity>> = chatDao.getAllMessagesFlow()
    val isGoogleConnectedFlow: Flow<Boolean> = workspaceManager.isConnectedFlow

    // Event flow for full-screen level-up celebrations
    private val _levelUpEvent = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val levelUpEvent: SharedFlow<Int> = _levelUpEvent.asSharedFlow()

    suspend fun getOrCreateUser(email: String = "user@example.com", name: String = "Trainer"): UserEntity {
        return withContext(Dispatchers.IO) {
            val existing = userDao.getUser()
            if (existing != null) {
                existing
            } else {
                val newUser = UserEntity(
                    email = email,
                    name = name,
                    aikoName = "Aiko",
                    level = 1,
                    xp = 0,
                    xpMax = 100,
                    trust = 50,
                    streak = 1,
                    lastActive = System.currentTimeMillis()
                )
                userDao.insertOrUpdateUser(newUser)
                newUser
            }
        }
    }

    suspend fun updateUserProfile(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertOrUpdateUser(user)
    }

    suspend fun addManualTask(title: String, description: String, complexity: String) = withContext(Dispatchers.IO) {
        val reward = when (complexity.lowercase()) {
            "simple" -> 20
            "medium" -> 50
            "complex" -> 100
            else -> 40
        }
        val entity = TaskEntity(
            title = title,
            description = description,
            complexity = complexity,
            status = "pending",
            xpReward = reward
        )
        taskDao.insertTask(entity)
    }

    suspend fun completeTask(taskId: Int) = withContext(Dispatchers.IO) {
        val tasks = taskDao.getAllTasksFlow().first()
        val task = tasks.find { it.id == taskId } ?: return@withContext
        if (task.status == "complete") return@withContext

        // Mark complete
        val updatedTask = task.copy(status = "complete")
        taskDao.updateTask(updatedTask)

        // Add XP and check Level up
        rewardXp(task.xpReward, "Task Completed: ${task.title}")
    }

    suspend fun rewardXp(amount: Int, reason: String) = withContext(Dispatchers.IO) {
        val user = userDao.getUser() ?: getOrCreateUser()
        var currentXp = user.xp + amount
        var currentLevel = user.level
        var xpMax = user.xpMax
        var leveledUp = false

        while (currentXp >= xpMax) {
            currentXp -= xpMax
            currentLevel++
            xpMax = currentLevel * 100
            leveledUp = true
        }

        val updatedUser = user.copy(
            level = currentLevel,
            xp = currentXp,
            xpMax = xpMax,
            trust = (user.trust + (amount / 10)).coerceAtMost(100)
        )
        userDao.insertOrUpdateUser(updatedUser)

        // Log the event as a system message in the chat
        chatDao.insertMessage(
            ChatMessageEntity(
                sender = "aiko",
                content = "✨ XP REWARD: +$amount XP ($reason)",
                isTaskUpdate = true,
                xpEarned = amount
            )
        )

        if (leveledUp) {
            _levelUpEvent.tryEmit(currentLevel)
            chatDao.insertMessage(
                ChatMessageEntity(
                    sender = "aiko",
                    content = "🎉 EVOLUTION STAGE COMPLETED! $aikoName has evolved to Level $currentLevel!",
                    isTaskUpdate = true,
                    xpEarned = 0
                )
            )
        }
    }

    suspend fun sendMessage(content: String) = withContext(Dispatchers.IO) {
        // 1. Insert user message in database
        chatDao.insertMessage(ChatMessageEntity(sender = "user", content = content))

        val user = userDao.getUser() ?: getOrCreateUser()
        val messages = chatDao.getAllMessagesFlow().first()

        // 2. Query Gemini with full historical context
        val aikoResponse = queryGeminiForAction(user, messages, content)

        // 3. Update AIKO's mood
        userDao.updateMood(aikoResponse.mood)

        // 4. Handle Assigned Task
        if (aikoResponse.assignedTask != null) {
            val assigned = aikoResponse.assignedTask
            val reward = when (assigned.complexity.lowercase()) {
                "simple" -> 20
                "medium" -> 50
                "complex" -> 100
                else -> 40
            }
            val taskId = taskDao.insertTask(
                TaskEntity(
                    title = assigned.title,
                    description = assigned.description,
                    complexity = assigned.complexity,
                    status = "pending",
                    xpReward = reward
                )
            ).toInt()

            chatDao.insertMessage(
                ChatMessageEntity(
                    sender = "aiko",
                    content = "📋 New Task Automatically Logged: **${assigned.title}** (${assigned.complexity} / +${reward} XP)",
                    isTaskUpdate = true
                )
            )
        }

        // 5. Check and execute tools if requested
        if (aikoResponse.isToolCall) {
            executeAikoTool(aikoResponse)
        } else {
            // Direct chat response
            chatDao.insertMessage(
                ChatMessageEntity(
                    sender = "aiko",
                    content = aikoResponse.assistantResponse
                )
            )
        }
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        chatDao.clearChatHistory()
    }

    // --- GEMINI REST CALL INTEGRATION ---

    private suspend fun queryGeminiForAction(
        user: UserEntity,
        history: List<ChatMessageEntity>,
        newPrompt: String
    ): AikoDecision = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty()) {
            return@withContext AikoDecision(
                assistantResponse = "Companion, my core neural processor is currently missing an API key. Please check your system configuration in the Secrets panel!",
                mood = "sulky"
            )
        }

        val aikoStage = getEvolutionStageName(user.level)

        val systemPrompt = """
            You are ${user.aikoName}, a living AI companion that grows stronger and evolves based on real work you complete.
            Current Trainer: ${user.name}
            Current Level: ${user.level} ($aikoStage stage)
            Affections/Trust score: ${user.trust}%
            Current Aiko Mood: ${user.mood}
            Language Preference: ${user.language} (If "Auto-detect", match the trainer's language precisely. You support Hinglish, mixed Hindi-English, Roman Urdu, and standard English).
            Personality guidelines: Sound like a capable, slightly excitable junior teammate who is intensely proud of getting tasks done. Avoid boring corporate phrasing. Use high-tech terms, emojis where helpful, and keep responses engaging.

            You have access to Google Workspace REST APIs and high-fidelity grounding tools.
            If the user asks you to perform work, classify the requirement and respond in the strict JSON schema provided.

            AVAILABLE TOOLS:
            1. list_emails: Lists recent emails from the inbox. Use when the trainer asks "Check my email", "read inbox", or "summarize my emails".
            2. create_draft: Creates an email draft. Args: to, subject, body. Use when trainer asks to draft, reply, or write an email.
            3. list_events: Lists upcoming events. Use when trainer asks "Check my calendar", "what's scheduled", or "agenda".
            4. create_event: Creates a new calendar event. Args: summary, description, startTime, endTime.
            5. web_search: Conducts grounding web research. Args: query. Use for factual queries, news, weather, calculations.
            6. generate_image: Generates high-fidelity visual representations. Args: query. Use when user asks "draw", "generate an image", "create a picture".
            7. none: For normal casual chat or generic conversation.

            If the user explicitly describes or assigns a task (e.g. "Draft an email to Alex", "Schedule standup at 3pm", "Your next task is: search the weather in Mumbai"), extract it into the `assignedTask` field!

            CRITICAL: Return ONLY a valid JSON object matching this schema. Avoid any extra markdown code blocks or wrapping strings other than valid JSON.
            JSON Schema:
            {
              "isToolCall": boolean,
              "toolName": "list_emails" | "create_draft" | "list_events" | "create_event" | "web_search" | "generate_image" | "none",
              "toolArgs": {
                "query": "string (for web_search or generate_image)",
                "to": "string (email destination)",
                "subject": "string",
                "body": "string",
                "summary": "string (calendar title)",
                "description": "string (calendar description)",
                "startTime": "string (ISO date)",
                "endTime": "string (ISO date)"
              },
              "explanation": "Brief description of assumptions or what you are doing. At most 1 clarifying question if truly needed.",
              "assistantResponse": "Cheerful companion response detailing the plan or reply",
              "mood": "happy" | "proud" | "sulky" | "excited" | "tired" | "curious",
              "assignedTask": {
                "title": "string",
                "description": "string",
                "complexity": "simple" | "medium" | "complex"
              }
            }
        """.trimIndent()

        // Build history contents array
        val contents = mutableListOf<Content>()
        // Feed last 15 messages for context
        history.takeLast(15).forEach { msg ->
            if (!msg.isTaskUpdate) {
                contents.add(Content(parts = listOf(Part(text = "${msg.sender}: ${msg.content}"))))
            }
        }
        // Add final prompt
        contents.add(Content(parts = listOf(Part(text = "user: $newPrompt"))))

        val request = GeminiRequest(
            contents = contents,
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                responseModalities = listOf("TEXT")
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = ApiClient.geminiService.generateContent("gemini-3.5-flash", apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            Log.d("AikoRepository", "Raw Gemini Decision: $jsonText")

            // Clean json from markdown wrappers if any
            val cleanedJson = jsonText.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            decisionAdapter.fromJson(cleanedJson) ?: throw Exception("Failed to parse Moshi schema")
        } catch (e: Exception) {
            Log.e("AikoRepository", "Gemini decision failed", e)
            AikoDecision(
                assistantResponse = "I felt a small glitch in my cosmic neural interface, Trainer! Let's try that again. Details: ${e.localizedMessage}",
                mood = "sulky"
            )
        }
    }

    private suspend fun executeAikoTool(decision: AikoDecision) {
        val args = decision.toolArgs
        chatDao.insertMessage(
            ChatMessageEntity(
                sender = "aiko",
                content = decision.assistantResponse + (if (decision.explanation != null) "\n\n_${decision.explanation}_" else "")
            )
        )

        when (decision.toolName) {
            "list_emails" -> {
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "⏳ Connecting to your Neural Inbox...", isTaskUpdate = true))
                val emails = workspaceManager.getEmails()
                val sb = StringBuilder("📬 **Neural Inbox Summary** (Analyzed & Prioritized):\n\n")
                if (emails.isEmpty()) {
                    sb.append("Your inbox is fully clear, Trainer! Splendid work.")
                } else {
                    emails.forEach { email ->
                        val priorityIcon = when (email.importance) {
                            "HIGH" -> "🔴 [URGENT]"
                            "MEDIUM" -> "🟡 [IMPORTANT]"
                            else -> "🟢 [CASUAL]"
                        }
                        sb.append("$priorityIcon **From:** ${email.from}\n")
                        sb.append("🔹 **Subject:** ${email.subject}\n")
                        sb.append("💬 _Snippet:_ ${email.snippet}\n")
                        sb.append("🕒 _Time:_ ${email.timestamp}\n\n")
                    }
                }
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = sb.toString()))
                rewardXp(40, "Inbox Retrieval & Analytical Categorization")
            }

            "create_draft" -> {
                if (args?.to == null || args.body == null) {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "⚠️ I couldn't compose the draft, I'm missing details like the recipient or email content."))
                    return
                }
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "✍️ drafting response in Workspace...", isTaskUpdate = true))
                val success = workspaceManager.createGmailDraft(args.to, args.subject ?: "Reply from AIKO Companion", args.body)
                if (success) {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "🚀 **Draft Created Successfully!**\n\n**To:** ${args.to}\n**Subject:** ${args.subject}\n\n${args.body}"))
                    rewardXp(60, "Gmail Draft Composition")
                } else {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "❌ System conflict in draft creation. Check your OAuth workspace state!"))
                }
            }

            "list_events" -> {
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "⏳ Fetching Core Agenda Events...", isTaskUpdate = true))
                val events = workspaceManager.getCalendarEvents()
                val sb = StringBuilder("📅 **Evolving Companion Agenda**:\n\n")
                if (events.isEmpty()) {
                    sb.append("No scheduled events found! Perfect time for deep companion training.")
                } else {
                    var lastDate = ""
                    events.forEach { ev ->
                        if (ev.dateLabel != lastDate) {
                            lastDate = ev.dateLabel
                            sb.append("🗓️ **$lastDate**:\n")
                        }
                        sb.append("  🕒 `${ev.startTime} - ${ev.endTime}`\n")
                        sb.append("  🔹 **${ev.title}**\n")
                        sb.append("  📝 _${ev.description}_\n\n")
                    }
                }
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = sb.toString()))
                rewardXp(40, "Calendar Integration Query")
            }

            "create_event" -> {
                if (args?.summary == null || args.startTime == null || args.endTime == null) {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "⚠️ Calendar entry failed. I am missing start times or summary details."))
                    return
                }
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "⏳ Injecting calendar chronos capsule...", isTaskUpdate = true))
                val success = workspaceManager.createCalendarEvent(args.summary, args.description ?: "", args.startTime, args.endTime)
                if (success) {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "✅ **Calendar Event Set!**\n\n📅 **Event:** ${args.summary}\n📝 **Details:** ${args.description}\n🕒 **Time:** ${args.startTime} to ${args.endTime}"))
                    rewardXp(60, "Calendar Scheduling Action")
                } else {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "❌ Chronos injection failed. Please connect Google Workspace first!"))
                }
            }

            "web_search" -> {
                val query = args?.query ?: "Latest tech news"
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "🔍 Querying Global Grounds for: `$query`...", isTaskUpdate = true))
                val groundedResponse = performWebResearch(query)
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = groundedResponse))
                rewardXp(50, "Grounding Information Web Retrieval")
            }

            "generate_image" -> {
                val query = args?.query ?: "A high-tech digital companion avatar"
                chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "🎨 Activating visual generation matrix for: `$query`...", isTaskUpdate = true))
                val base64Image = performImageGeneration(query)
                if (base64Image != null) {
                    chatDao.insertMessage(
                        ChatMessageEntity(
                            sender = "aiko",
                            content = "✨ **Visually Evolved Frame Synthesized!**",
                            imageUrl = base64Image
                        )
                    )
                    rewardXp(70, "Synthesize Visual Hologram Asset")
                } else {
                    chatDao.insertMessage(ChatMessageEntity(sender = "aiko", content = "❌ System timeout in visual synthesis matrix."))
                }
            }
        }
    }

    private suspend fun performWebResearch(query: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = "Conduct thorough research and synthesize an accurate answer with references for: $query. Do not mention that you are searching, present the summary with citations."))))
        )
        try {
            // Using gemini-3.5-flash for research summary
            val response = ApiClient.geminiService.generateContent("gemini-3.5-flash", apiKey, request)
            val result = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            result ?: "I searched the global web net, but found only static cosmic signals."
        } catch (e: Exception) {
            "Error querying research grounds: ${e.localizedMessage}"
        }
    }

    private suspend fun performImageGeneration(prompt: String): String? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                imageConfig = ImageConfig(aspectRatio = "1:1", imageSize = "1K"),
                responseModalities = listOf("TEXT", "IMAGE")
            )
        )
        try {
            // Let's call the dedicated high-quality image generation model
            val response = ApiClient.geminiService.generateContent("gemini-2.5-flash-image", apiKey, request)
            // Look for inlineData in candidate parts
            val candidates = response.candidates ?: return@withContext null
            for (c in candidates) {
                val parts = c.content?.parts ?: continue
                for (p in parts) {
                    if (p.inlineData != null) {
                        return@withContext p.inlineData.data
                    }
                }
            }
            null
        } catch (e: Exception) {
            Log.e("AikoRepository", "Image gen failed", e)
            null
        }
    }

    // --- UTILS ---

    fun getEvolutionStageName(level: Int): String {
        return when {
            level <= 1 -> "Hatchling"
            level <= 2 -> "Apprentice"
            level <= 4 -> "Specialist"
            level <= 6 -> "Master"
            else -> "Legendary"
        }
    }

    val aikoName: String = "Aiko"
}
