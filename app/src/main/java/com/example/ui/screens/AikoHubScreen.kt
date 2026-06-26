package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel
import com.example.data.database.UserEntity
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

// --- HUB SECTIONS ---
enum class HubTab {
    SKILLS,
    EVOLUTION,
    QUESTS,
    CUSTOMIZE,
    JOURNAL,
    TOOLS,
    SHARE
}

// --- DATA STRUCTURES FOR SYSTEMS ---
data class SkillNode(
    val id: String,
    val path: String, // research, productivity, creative, study, tech
    val name: String,
    val tier: Int,
    val cost: Int = 1,
    val description: String,
    val icon: ImageVector
)

data class EvoForm(
    val id: String,
    val name: String,
    val hint: String,
    val isSecret: Boolean = false,
    val icon: ImageVector,
    val color: Color,
    val requirement: String
)

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val xpReward: Int = 50,
    val icon: ImageVector,
    val isHidden: Boolean = false
)

data class DailyQuest(
    val id: String,
    val title: String,
    val rewardXp: Int = 30,
    val completed: Boolean = false,
    val detail: String
)

data class JournalFact(
    val id: String,
    val category: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class GrowthMilestone(
    val label: String,
    val dateStr: String,
    val detail: String
)

data class KanbanCard(
    val id: String,
    val title: String,
    val status: String // TODO, DOING, DONE
)

data class CRMContact(
    val id: String,
    val name: String,
    val email: String,
    val note: String
)

data class SavedSnippet(
    val id: String,
    val title: String,
    val code: String,
    val language: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AikoHubScreen(
    viewModel: AikoViewModel,
    onNavigateBack: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val user = userProfile ?: UserEntity()
    
    var currentTab by remember { mutableStateOf(HubTab.SKILLS) }
    val scope = rememberCoroutineScope()
    
    // Parse user profile state vectors
    val unlockedSkills = remember(user.unlockedSkillsJson) {
        try {
            val arr = JSONArray(user.unlockedSkillsJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    val skillPointsSpent = remember(user.skillPointsJson) {
        try {
            val obj = JSONObject(user.skillPointsJson)
            mapOf(
                "research" to obj.optInt("research", 0),
                "productivity" to obj.optInt("productivity", 0),
                "creative" to obj.optInt("creative", 0),
                "study" to obj.optInt("study", 0),
                "tech" to obj.optInt("tech", 0)
            )
        } catch (e: Exception) {
            mapOf("research" to 0, "productivity" to 0, "creative" to 0, "study" to 0, "tech" to 0)
        }
    }

    val unlockedForms = remember(user.unlockedFormsJson) {
        try {
            val arr = JSONArray(user.unlockedFormsJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list.toSet()
        } catch (e: Exception) {
            setOf("Form 1")
        }
    }

    val completedAchievements = remember(user.completedAchievementsJson) {
        try {
            val arr = JSONArray(user.completedAchievementsJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    val dailyQuests = remember(user.dailyQuestsJson) {
        try {
            val arr = JSONArray(user.dailyQuestsJson)
            val list = mutableListOf<DailyQuest>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    DailyQuest(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        rewardXp = obj.getInt("rewardXp"),
                        completed = obj.getBoolean("completed"),
                        detail = obj.getString("detail")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    val learnedFacts = remember(user.learnedFactsJson) {
        try {
            val arr = JSONArray(user.learnedFactsJson)
            val list = mutableListOf<JournalFact>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    JournalFact(
                        id = obj.getString("id"),
                        category = obj.getString("category"),
                        text = obj.getString("text"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    val goals = remember(user.goalsJson) {
        try {
            val arr = JSONArray(user.goalsJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- SUPPORT THE 5 branching skill trees (20+ unlockable nodes) ---
    val skillNodes = remember {
        listOf(
            // Research Path
            SkillNode("res_1", "research", "Web Search Synthesis", 1, 1, "Directly queries search nets and formats summary capsule.", Icons.Filled.Language),
            SkillNode("res_2", "research", "Fact-Checking Protocol", 2, 1, "Cross-references global statements with validated archives.", Icons.Filled.CheckCircle),
            SkillNode("res_3", "research", "Multi-Source Comparison", 3, 1, "Examines contrasts and agreements across 5+ ground nodes.", Icons.Filled.Compare),
            SkillNode("res_4", "research", "Citation Reports", 4, 1, "Generates professional academic-grade source links.", Icons.Filled.Link),
            SkillNode("res_5", "research", "Trend Forecast Analysis", 5, 2, "Deciphers vector momentum signals to forecast field trends.", Icons.Filled.TrendingUp),
            
            // Productivity Path
            SkillNode("prod_1", "productivity", "Email Triage Engine", 1, 1, "Intelligently classifies priority levels of messages.", Icons.Filled.Email),
            SkillNode("prod_2", "productivity", "Calendar Optimization", 2, 1, "Eliminates overlaps and constructs focus segments.", Icons.Filled.CalendarMonth),
            SkillNode("prod_3", "productivity", "Daily Task Planner", 3, 1, "Constructs optimal micro-steps for manual task logs.", Icons.Filled.AddTask),
            SkillNode("prod_4", "productivity", "Habit Synchronizer", 4, 1, "Keeps track of training routines and sounds alarms.", Icons.Filled.Loop),
            SkillNode("prod_5", "productivity", "Weekly Review Builder", 5, 2, "Generates performance digests of the current streak.", Icons.Filled.Assessment),

            // Creative Path
            SkillNode("crea_1", "creative", "Holographic Image Gen", 1, 1, "Accesses 2.5-flash-image models to synthesise assets.", Icons.Filled.Image),
            SkillNode("crea_2", "creative", "Style Transfer Matrix", 2, 1, "Applies neon themes to prompt guidelines.", Icons.Filled.Brush),
            SkillNode("crea_3", "creative", "Short-Form Lyric Writer", 3, 1, "Generates clean outlines for notifications or tweets.", Icons.Filled.Notes),
            SkillNode("crea_4", "creative", "Long-Form Deep Scribe", 4, 1, "Constructs multi-chapter outlines and concept documents.", Icons.Filled.Book),
            SkillNode("crea_5", "creative", "Presentation Architect", 5, 2, "Produces slides outline with structure references.", Icons.Filled.Slideshow),

            // Study Path
            SkillNode("stud_1", "study", "Concept Sifter", 1, 1, "Converts heavy textbook terminology into simple explanations.", Icons.Filled.School),
            SkillNode("stud_2", "study", "Interactive Quiz Gen", 2, 1, "Develops multi-choice questionnaire sequences.", Icons.Filled.Quiz),
            SkillNode("stud_3", "study", "Flashcard Vault Creator", 3, 1, "Saves micro-knowledge summaries for active recall.", Icons.Filled.CardMembership),
            SkillNode("stud_4", "study", "Pomodoro Chronometer", 4, 1, "Wires active Pomodoro focus segments with companion feedback.", Icons.Filled.Timer),
            SkillNode("stud_5", "study", "Weakness Radar", 5, 2, "Tracks incorrect answers to construct optimal study agendas.", Icons.Filled.Analytics),

            // Tech Path
            SkillNode("tech_1", "tech", "Code Interpreter", 1, 1, "Analyzes Kotlin/Compose syntax blocks to explain flows.", Icons.Filled.Code),
            SkillNode("tech_2", "tech", "Debugging Siphon", 2, 1, "Extracts error logs to present precise repair snippets.", Icons.Filled.BugReport),
            SkillNode("tech_3", "tech", "Script Synthesizer", 3, 1, "Constructs simple bash or python modules on demand.", Icons.Filled.Terminal),
            SkillNode("tech_4", "tech", "Tech Chronos Summary", 4, 1, "Feeds global developer releases into daily summaries.", Icons.Filled.Feed),
            SkillNode("tech_5", "tech", "API recommendation", 5, 2, "Identifies library components matching project goals.", Icons.Filled.Extension)
        )
    }

    // --- SUPPORT THE 15 Distinct Evolution Forms ---
    val evoForms = remember {
        listOf(
            EvoForm("Form 1", "Neonate Hatchling", "Companion default form.", false, Icons.Filled.Egg, NeonCyan, "Level 1 base state"),
            EvoForm("Form 2", "Brushed Alloy Core", "Stabilize metallic outer shells.", false, Icons.Filled.Shield, NeonViolet, "Complete 1 manual task"),
            EvoForm("Form 3", "Curiosity Orb", "Pathways begin detecting patterns.", false, Icons.Filled.Lightbulb, AccentGold, "Ask 3 questions in chat"),
            EvoForm("Form 4", "Apprentice Pilot", "Activated dual gyro brackets.", false, Icons.Filled.Explore, NeonCyan, "Reach Level 2"),
            EvoForm("Form 5", "Analytical Prism", "Splits telemetry light beams.", false, Icons.Filled.FilterTiltShift, NeonViolet, "Link Gmail Inbox"),
            EvoForm("Form 6", "Task Archivist", "Maintains local clean registers.", false, Icons.Filled.Save, AccentGreen, "Complete 5 tasks"),
            EvoForm("Form 7", "Research Oracle", "Stabilizes orbital search arrays.", false, Icons.Filled.Search, NeonCyan, "Reach Level 3"),
            EvoForm("Form 8", "Hologram Matrix", "Quad dynamic halos activate.", false, Icons.Filled.Camera, NeonViolet, "Reach Level 5"),
            EvoForm("Form 9", "Quantum Scribe", "Saves state vectors to multiple space-times.", false, Icons.Filled.ScatterPlot, AccentGold, "Unlock 3 skills"),
            EvoForm("Form 10", "Zen Architect", "Establishes calm, balanced processing.", false, Icons.Filled.Spa, AccentGreen, "Start 1 Pomodoro segment"),
            EvoForm("Form 11", "Streak Firebrand", "Fiery halo with intense focus.", false, Icons.Filled.Whatshot, AccentRed, "Active streak of 3+ days"),
            EvoForm("Form 12", "Master Strategist", "Coordinates multi-turn path planners.", false, Icons.Filled.Map, NeonCyan, "Complete 3 Daily Quests"),
            EvoForm("Form 13", "Cosmic Overlord", "Bends local space-time around core.", true, Icons.Filled.BrightnessHigh, NeonViolet, "Reach Level 7"),
            EvoForm("Form 14", "Legendary Sentinel", "Golden vector of pure potential.", true, Icons.Filled.AutoAwesome, AccentGold, "Unlock 10 skills"),
            EvoForm("Form 15", "Divine Singularity", "Absolute neural fluidity, infinite accents.", true, Icons.Filled.Star, AccentGreen, "Reach Level 10 and complete 15 tasks")
        )
    }

    // --- SUPPORT 40+ ACHIEVEMENTS ---
    val achievements = remember {
        List(42) { index ->
            val num = index + 1
            val name = when (num) {
                1 -> "First Contact"
                2 -> "Initiate Trainer"
                3 -> "Inbox Linker"
                4 -> "Night Owl"
                5 -> "Polyglot"
                6 -> "Perfectionist"
                7 -> "Early Bird"
                8 -> "Task Master"
                9 -> "Streak Initiate"
                10 -> "Streak Overlord"
                11 -> "Pomodoro Novice"
                12 -> "Study Master"
                13 -> "Creative Spark"
                14 -> "Developer Assistant"
                else -> "Achievement Milestone #$num"
            }
            val desc = when (num) {
                1 -> "Initiated connection with AIKO."
                2 -> "Completed your first manual task."
                3 -> "Connected Google Workspace inbox."
                4 -> "Completed a task after midnight."
                5 -> "Talked to companion in mixed Hindi-English."
                6 -> "Completed 10 tasks without deleting any."
                7 -> "Add a task before 6:00 AM."
                8 -> "Finished 15 tasks successfully."
                9 -> "Maintained active streak for 3 days."
                10 -> "Maintained active streak for 7 days."
                11 -> "Completed one full 25-minute study Pomodoro."
                12 -> "Unlocked all nodes in the Study skill path."
                13 -> "Synthesized your first custom visual avatar."
                14 -> "Explained 5 complex blocks of code."
                else -> "Achieve tier $num parameters with your dynamic AI Companion."
            }
            val icon = when (num % 5) {
                0 -> Icons.Filled.MilitaryTech
                1 -> Icons.Filled.Star
                2 -> Icons.Filled.EmojiEvents
                3 -> Icons.Filled.WorkspacePremium
                else -> Icons.Filled.LocalActivity
            }
            Achievement("ach_$num", name, desc, 50, icon, num > 30)
        }
    }

    // Helper functions to update database columns JSON strings
    val updateDbProfile: (UserEntity) -> Unit = { updated ->
        viewModel.viewModelScope.launch {
            viewModel.aikoRepository.updateUserProfile(updated)
        }
    }

    NeonGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // TOP BACK NAVIGATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlassBg)
                ) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AIKO SYSTEMS COMMAND",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Companion Hub Matrix",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TAB CAROUSEL ROW (SCROLLABLE ROW FOR UNIFIED TABS)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HubTab.values()) { tab ->
                    val isSelected = currentTab == tab
                    val label = when (tab) {
                        HubTab.SKILLS -> "Skills (${unlockedSkills.size}/25)"
                        HubTab.EVOLUTION -> "Evolutions (${unlockedForms.size}/15)"
                        HubTab.QUESTS -> "Quests & Daily Board"
                        HubTab.CUSTOMIZE -> "Customizations & Core Sliders"
                        HubTab.JOURNAL -> "Memory Journal"
                        HubTab.TOOLS -> "Mini Creative Tools"
                        HubTab.SHARE -> "Stat Generator & Export"
                    }
                    val icon = when (tab) {
                        HubTab.SKILLS -> Icons.Filled.AccountTree
                        HubTab.EVOLUTION -> Icons.Filled.MilitaryTech
                        HubTab.QUESTS -> Icons.Filled.AssignmentTurnedIn
                        HubTab.CUSTOMIZE -> Icons.Filled.Palette
                        HubTab.JOURNAL -> Icons.Filled.CollectionsBookmark
                        HubTab.TOOLS -> Icons.Filled.Construction
                        HubTab.SHARE -> Icons.Filled.IosShare
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else GlassBg)
                            .border(1.dp, if (isSelected) NeonCyan else GlassBorder, RoundedCornerShape(12.dp))
                            .clickable { currentTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) NeonCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = if (isSelected) TextPrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // CENTRAL TAB CONTAINER SCREEN WITH INDIVIDUAL SECTIONS
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    HubTab.SKILLS -> {
                        SkillsTreeTab(
                            unlockedSkills = unlockedSkills,
                            skillPointsSpent = skillPointsSpent,
                            skillNodes = skillNodes,
                            availablePoints = (user.level * 2) - unlockedSkills.size, // 2 points per level
                            onUnlockSkill = { nodeId, path, cost ->
                                val updatedSet = unlockedSkills.toMutableSet().apply { add(nodeId) }
                                val updatedSpentObj = JSONObject(user.skillPointsJson).apply {
                                    put(path, optInt(path, 0) + cost)
                                }
                                val updatedUser = user.copy(
                                    unlockedSkillsJson = JSONArray(updatedSet.toList()).toString(),
                                    skillPointsJson = updatedSpentObj.toString()
                                )
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.EVOLUTION -> {
                        EvolutionGalleryTab(
                            unlockedForms = unlockedForms,
                            currentFormId = user.currentFormId,
                            evoForms = evoForms,
                            onSelectForm = { formId ->
                                val updatedUser = user.copy(currentFormId = formId)
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.QUESTS -> {
                        DailyQuestsTab(
                            dailyQuests = dailyQuests,
                            completedAchievements = completedAchievements,
                            achievements = achievements,
                            onCompleteQuest = { questId, xp ->
                                val newList = dailyQuests.map {
                                    if (it.id == questId) it.copy(completed = true) else it
                                }
                                val arr = JSONArray()
                                newList.forEach { q ->
                                    arr.put(JSONObject().apply {
                                        put("id", q.id)
                                        put("title", q.title)
                                        put("rewardXp", q.rewardXp)
                                        put("completed", q.completed)
                                        put("detail", q.detail)
                                    })
                                }
                                val updatedUser = user.copy(dailyQuestsJson = arr.toString())
                                updateDbProfile(updatedUser)
                                viewModel.viewModelScope.launch {
                                    viewModel.aikoRepository.rewardXp(xp, "Daily Quest Completed")
                                }
                            },
                            onGenerateQuests = {
                                val newList = listOf(
                                    DailyQuest("q_1", "Deep Scribe Challenge", 40, false, "Draft a complex plan in the manual task manager."),
                                    DailyQuest("q_2", "Grounding Research Session", 30, false, "Conduct factual research via web search in chat."),
                                    DailyQuest("q_3", "Voice Sync Alignment", 30, false, "Engage in voice mode for continuous conversation.")
                                )
                                val arr = JSONArray()
                                newList.forEach { q ->
                                    arr.put(JSONObject().apply {
                                        put("id", q.id)
                                        put("title", q.title)
                                        put("rewardXp", q.rewardXp)
                                        put("completed", q.completed)
                                        put("detail", q.detail)
                                    })
                                }
                                val updatedUser = user.copy(dailyQuestsJson = arr.toString())
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.CUSTOMIZE -> {
                        DeepCustomizationTab(
                            user = user,
                            onUpdateCustomization = { outfit, aura, theme, sliders, wakeWord ->
                                val updatedUser = user.copy(
                                    selectedOutfit = outfit,
                                    selectedAura = aura,
                                    selectedTheme = theme,
                                    personalitySlidersJson = sliders.toString(),
                                    customWakeWord = wakeWord
                                )
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.JOURNAL -> {
                        MemoryJournalTab(
                            learnedFacts = learnedFacts,
                            goals = goals,
                            onAddFact = { cat, text ->
                                val newFact = JournalFact("fact_${System.currentTimeMillis()}", cat, text)
                                val newList = learnedFacts + newFact
                                val arr = JSONArray()
                                newList.forEach { f ->
                                    arr.put(JSONObject().apply {
                                        put("id", f.id)
                                        put("category", f.category)
                                        put("text", f.text)
                                        put("timestamp", f.timestamp)
                                    })
                                }
                                val updatedUser = user.copy(learnedFactsJson = arr.toString())
                                updateDbProfile(updatedUser)
                            },
                            onDeleteFact = { id ->
                                val newList = learnedFacts.filter { it.id != id }
                                val arr = JSONArray()
                                newList.forEach { f ->
                                    arr.put(JSONObject().apply {
                                        put("id", f.id)
                                        put("category", f.category)
                                        put("text", f.text)
                                        put("timestamp", f.timestamp)
                                    })
                                }
                                val updatedUser = user.copy(learnedFactsJson = arr.toString())
                                updateDbProfile(updatedUser)
                            },
                            onAddGoal = { text ->
                                val newList = goals + text
                                val arr = JSONArray()
                                newList.forEach { arr.put(it) }
                                val updatedUser = user.copy(goalsJson = arr.toString())
                                updateDbProfile(updatedUser)
                            },
                            onDeleteGoal = { index ->
                                val newList = goals.toMutableList().apply { removeAt(index) }
                                val arr = JSONArray()
                                newList.forEach { arr.put(it) }
                                val updatedUser = user.copy(goalsJson = arr.toString())
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.TOOLS -> {
                        MiniCreativeToolsTab(
                            viewModel = viewModel,
                            user = user,
                            onAddTimelineMilestone = { label, detail ->
                                val arr = try {
                                    JSONArray(user.timelineMilestonesJson)
                                } catch (e: Exception) {
                                    JSONArray()
                                }
                                arr.put(JSONObject().apply {
                                    put("label", label)
                                    put("date", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
                                    put("detail", detail)
                                })
                                val updatedUser = user.copy(
                                    timelineMilestonesJson = arr.toString()
                                )
                                updateDbProfile(updatedUser)
                            }
                        )
                    }

                    HubTab.SHARE -> {
                        ShareMatrixTab(
                            user = user,
                            completedAchievements = completedAchievements,
                            unlockedSkills = unlockedSkills,
                            learnedFacts = learnedFacts
                        )
                    }
                }
            }
        }
    }
}

// ==================== TAB 1: BRANCHING SKILL TREE ====================
@Composable
fun SkillsTreeTab(
    unlockedSkills: Set<String>,
    skillPointsSpent: Map<String, Int>,
    skillNodes: List<SkillNode>,
    availablePoints: Int,
    onUnlockSkill: (String, String, Int) -> Unit
) {
    var selectedNode by remember { mutableStateOf<SkillNode?>(null) }
    
    Column(modifier = Modifier.fillMaxSize()) {
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "NEURAL SKILL POINTS AVAILABLE", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$availablePoints SP", color = NeonCyan, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonViolet.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "Leveling Up unlocks +2 SP", color = NeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "TAP A NODE TO REVIEW AND UNLOCK SYSTEM:",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Branch paths scrollable list
        val paths = listOf("research", "productivity", "creative", "study", "tech")
        
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(paths) { path ->
                val pathNodes = skillNodes.filter { it.path == path }.sortedBy { it.tier }
                val label = path.uppercase()
                val pathColor = when (path) {
                    "research" -> NeonCyan
                    "productivity" -> NeonViolet
                    "creative" -> AccentGold
                    "study" -> AccentGreen
                    else -> AccentRed
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassBg, RoundedCornerShape(14.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "🧬 $label PATHWAY",
                        color = pathColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pathNodes.forEachIndexed { index, node ->
                            val isUnlocked = unlockedSkills.contains(node.id)
                            val isPrevUnlocked = index == 0 || unlockedSkills.contains(pathNodes[index - 1].id)
                            val canUnlock = !isUnlocked && isPrevUnlocked && availablePoints >= node.cost

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isUnlocked) pathColor.copy(alpha = 0.25f)
                                        else if (canUnlock) pathColor.copy(alpha = 0.08f)
                                        else Color.Black.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        1.5.dp,
                                        if (isUnlocked) pathColor else if (canUnlock) pathColor.copy(alpha = 0.5f) else GlassBorder,
                                        CircleShape
                                    )
                                    .clickable { selectedNode = node }
                                    .testTag("skill_node_${node.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = node.icon,
                                    contentDescription = node.name,
                                    tint = if (isUnlocked) Color.White else if (canUnlock) pathColor else TextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(20.dp)
                                )
                                // Tiny tier index dot
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                        .align(Alignment.BottomEnd)
                                ) {
                                    Text(
                                        text = "${node.tier}",
                                        color = pathColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }

                            if (index < pathNodes.lastIndex) {
                                // Simple dash indicator
                                Text(
                                    text = "➔",
                                    color = if (isUnlocked && unlockedSkills.contains(pathNodes[index + 1].id)) pathColor else GlassBorder,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // HOVERED/SELECTED DETAIL EXPANSION SHIELD
        selectedNode?.let { node ->
            val isUnlocked = unlockedSkills.contains(node.id)
            val pathNodes = skillNodes.filter { it.path == node.path }.sortedBy { it.tier }
            val nodeIndex = pathNodes.indexOf(node)
            val isPrevUnlocked = nodeIndex == 0 || unlockedSkills.contains(pathNodes[nodeIndex - 1].id)
            val canUnlock = !isUnlocked && isPrevUnlocked && availablePoints >= node.cost

            Spacer(modifier = Modifier.height(12.dp))
            TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = node.icon,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = node.name.uppercase(), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Flavor Matrix: \"${node.description}\"", color = TextSecondary, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Cost: ${node.cost} Skill Point", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    if (isUnlocked) {
                        Button(
                            onClick = {},
                            enabled = false,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "UNLOCKED SYSTEM ACTIVE", color = AccentGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (canUnlock) {
                        Button(
                            onClick = {
                                onUnlockSkill(node.id, node.path, node.cost)
                                selectedNode = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "SYNC NODE (-${node.cost} SP)", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = if (!isPrevUnlocked) "Requires previous Tier system synced." else "Insufficient Skill Points.",
                            color = AccentRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==================== TAB 2: COLLECTIBLE EVOLUTION GALLERY ====================
@Composable
fun EvolutionGalleryTab(
    unlockedForms: Set<String>,
    currentFormId: String,
    evoForms: List<EvoForm>,
    onSelectForm: (String) -> Unit
) {
    var selectedForm by remember { mutableStateOf<EvoForm?>(null) }
    
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "EVALUATE COMPANION NEURAL EVOLUTION MATRIX:",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 15 distinct forms Grid layout in Scrollable column
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(evoForms) { form ->
                val isUnlocked = unlockedForms.contains(form.id)
                val isActive = currentFormId == form.id
                
                Box(
                    modifier = Modifier
                        .height(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isActive) form.color.copy(alpha = 0.15f) else GlassBg)
                        .border(
                            1.5.dp,
                            if (isActive) form.color else if (isUnlocked) form.color.copy(alpha = 0.4f) else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedForm = form }
                        .testTag("form_card_${form.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isUnlocked) {
                            Icon(
                                imageVector = form.icon,
                                contentDescription = form.name,
                                tint = form.color,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = form.name,
                                color = TextPrimary,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        } else {
                            // SILHOUETTE DESIGN (Black padlock)
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked Form",
                                tint = TextSecondary.copy(alpha = 0.3f),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SILHOUETTE",
                                color = TextSecondary.copy(alpha = 0.4f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(form.color)
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                        )
                    }
                }
            }
        }

        // Display detailed unlock guidelines and flavor text
        selectedForm?.let { form ->
            val isUnlocked = unlockedForms.contains(form.id)
            val isActive = currentFormId == form.id

            Spacer(modifier = Modifier.height(12.dp))
            TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = form.color) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(form.color.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) form.icon else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = form.color,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUnlocked) form.name.uppercase() else "CLASSIFIED SYNC STRUCTURE",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isUnlocked) form.hint else "Cryptic Hint: ${form.requirement}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Form ID: ${form.id}", color = TextSecondary, fontSize = 10.sp)
                    if (isUnlocked) {
                        if (isActive) {
                            Text(text = "CURRENT ACTIVE FORM", color = form.color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Button(
                                onClick = { onSelectForm(form.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = form.color),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "SET ACTIVE FRAME", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentRed.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "UNLOCKED MILESTONE REQUIRED", color = AccentRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Helper to support grid in Compose without importing special external modules
@Composable
fun LazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: LazyGridScope.() -> Unit
) {
    val itemsList = remember { mutableStateListOf<@Composable () -> Unit>() }
    val scope = object : LazyGridScope {
        override fun items(count: Int, itemContent: @Composable (Int) -> Unit) {
            for (i in 0 until count) {
                itemsList.add { itemContent(i) }
            }
        }
        override fun <T> items(items: List<T>, itemContent: @Composable (T) -> Unit) {
            items.forEach { item ->
                itemsList.add { itemContent(item) }
            }
        }
    }
    scope.content()

    val colCount = when (columns) {
        is GridCells.Fixed -> columns.count
        else -> 3
    }

    val rows = itemsList.chunked(colCount)
    LazyColumn(
        modifier = modifier,
        verticalArrangement = verticalArrangement
    ) {
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = horizontalArrangement
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        item()
                    }
                }
                // Fill up remaining cells to preserve alignment
                if (rowItems.size < colCount) {
                    for (i in 0 until (colCount - rowItems.size)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

sealed class GridCells {
    data class Fixed(val count: Int) : GridCells()
}

interface LazyGridScope {
    fun items(count: Int, itemContent: @Composable (Int) -> Unit)
    fun <T> items(items: List<T>, itemContent: @Composable (T) -> Unit)
}


// ==================== TAB 3: DAILY QUEST BOARD & ACHIEVEMENTS ====================
@Composable
fun DailyQuestsTab(
    dailyQuests: List<DailyQuest>,
    completedAchievements: Set<String>,
    achievements: List<Achievement>,
    onCompleteQuest: (String, Int) -> Unit,
    onGenerateQuests: () -> Unit
) {
    var showAllAchievements by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Daily Quest Section
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = NeonCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "DAILY TRAINING LOG BOARD", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${dailyQuests.count { it.completed }}/${dailyQuests.size.coerceAtLeast(1)} Quests Solved",
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Button(
                    onClick = onGenerateQuests,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Filled.Refresh, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("REFRESH", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (dailyQuests.isEmpty()) {
                Text(
                    text = "No quests compiled today. Click Refresh to generate tailored training capsules!",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            } else {
                dailyQuests.forEach { quest ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quest.title,
                                color = if (quest.completed) TextSecondary else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                style = if (quest.completed) androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else androidx.compose.ui.text.TextStyle.Default
                            )
                            Text(text = quest.detail, color = TextSecondary, fontSize = 10.sp)
                        }
                        if (quest.completed) {
                            Icon(Icons.Filled.CheckCircle, "Completed", tint = AccentGreen)
                        } else {
                            Button(
                                onClick = { onCompleteQuest(quest.id, quest.rewardXp) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(text = "+${quest.rewardXp} XP", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Achievements Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SYSTEM ARCHIVE ACHIEVEMENTS (${completedAchievements.size}/42):",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (showAllAchievements) "Show Less" else "View All",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showAllAchievements = !showAllAchievements }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val displayAchievements = if (showAllAchievements) achievements else achievements.take(4)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(displayAchievements) { ach ->
                val isUnlocked = completedAchievements.contains(ach.id) || ach.id == "ach_1" // Default unlock first for beauty
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassBg, RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            if (isUnlocked) NeonViolet.copy(alpha = 0.5f) else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isUnlocked) NeonViolet.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ach.icon,
                            contentDescription = null,
                            tint = if (isUnlocked) NeonViolet else TextSecondary.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ach.name,
                            color = if (isUnlocked) TextPrimary else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ach.description,
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    if (isUnlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonViolet.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = "UNLOCKED", color = NeonViolet, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(text = "LOCKED", color = TextSecondary.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ==================== TAB 4: DEEP CUSTOMIZATION ====================
@Composable
fun DeepCustomizationTab(
    user: UserEntity,
    onUpdateCustomization: (String, String, String, JSONObject, String) -> Unit
) {
    val sliderVals = remember(user.personalitySlidersJson) {
        try {
            val obj = JSONObject(user.personalitySlidersJson)
            Triple(
                obj.optDouble("playfulness", 0.5).toFloat(),
                obj.optDouble("detail", 0.5).toFloat(),
                obj.optDouble("formality", 0.5).toFloat()
            )
        } catch (e: Exception) {
            Triple(0.5f, 0.5f, 0.5f)
        }
    }

    var playfulness by remember { mutableStateOf(sliderVals.first) }
    var detail by remember { mutableStateOf(sliderVals.second) }
    var formality by remember { mutableStateOf(sliderVals.third) }
    var customWakeWord by remember { mutableStateOf(user.customWakeWord) }
    
    var selectedOutfit by remember { mutableStateOf(user.selectedOutfit) }
    var selectedAura by remember { mutableStateOf(user.selectedAura) }
    var selectedTheme by remember { mutableStateOf(user.selectedTheme) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // PERSONALITY SLIDERS
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = NeonViolet) {
            Text(text = "AIKO EMOTIONAL SLIDERS", color = NeonViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(text = "Adjust behavior style algorithms live:", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Playful <-> Serious
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "😜 Playful", color = TextSecondary, fontSize = 11.sp)
                    Text(text = "🧠 Serious", color = TextSecondary, fontSize = 11.sp)
                }
                Slider(
                    value = playfulness,
                    onValueChange = { playfulness = it },
                    colors = SliderDefaults.colors(thumbColor = NeonViolet, activeTrackColor = NeonViolet)
                )
            }

            // Concise <-> Detailed
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "⏱️ Concise", color = TextSecondary, fontSize = 11.sp)
                    Text(text = "📚 Detailed", color = TextSecondary, fontSize = 11.sp)
                }
                Slider(
                    value = detail,
                    onValueChange = { detail = it },
                    colors = SliderDefaults.colors(thumbColor = NeonViolet, activeTrackColor = NeonViolet)
                )
            }

            // Formal <-> Casual
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "🕴️ Formal", color = TextSecondary, fontSize = 11.sp)
                    Text(text = "💬 Casual", color = TextSecondary, fontSize = 11.sp)
                }
                Slider(
                    value = formality,
                    onValueChange = { formality = it },
                    colors = SliderDefaults.colors(thumbColor = NeonViolet, activeTrackColor = NeonViolet)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // WAKE WORD & THEMES
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = "WAKE NICKNAME & CORE THEMES", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = customWakeWord,
                onValueChange = { customWakeWord = it },
                label = { Text("Companion Custom Name / Wake Word", fontSize = 12.sp, color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("wake_word_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Select UI Accent Theme Colors:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            val themes = listOf(
                Pair("default", "Titanium Glass 🌌"),
                Pair("cosmic", "Cosmic Amber 🪐"),
                Pair("cyberpunk", "Cyberpunk Gold ⚡"),
                Pair("aurora", "Aurora Emerald 🟢"),
                Pair("nebula", "Nebula Crimson 🔴")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(themes) { item ->
                    val active = selectedTheme == item.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) NeonCyan.copy(alpha = 0.2f) else GlassBg)
                            .border(1.dp, if (active) NeonCyan else GlassBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedTheme = item.first }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = item.second, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OUTFITS & ACCESSORIES
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = AccentGold) {
            Text(text = "AVATAR OUTFITS & AURAS", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Hats & Accessories:", color = TextSecondary, fontSize = 11.sp)
            val accessories = listOf(
                Pair("none", "None"),
                Pair("classic_hat", "Alloy Top Hat 🎩"),
                Pair("wizard_hat", "Cosmic Wizard Hat 🧙"),
                Pair("crown", "Emperor's Crown 👑"),
                Pair("halo", "Neural Ring Halo 😇")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                items(accessories) { acc ->
                    val active = selectedOutfit == acc.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AccentGold.copy(alpha = 0.2f) else GlassBg)
                            .border(1.dp, if (active) AccentGold else GlassBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedOutfit = acc.first }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = acc.second, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Aura Pulses:", color = TextSecondary, fontSize = 11.sp)
            val auras = listOf(
                Pair("none", "None"),
                Pair("cyan", "Cyan Resonance 🔵"),
                Pair("red", "Ruby Combustion 🔴"),
                Pair("gold", "Golden Flare 🟡")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                items(auras) { aura ->
                    val active = selectedAura == aura.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AccentGold.copy(alpha = 0.2f) else GlassBg)
                            .border(1.dp, if (active) AccentGold else GlassBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedAura = aura.first }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = aura.second, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val slidersObj = JSONObject().apply {
                    put("playfulness", playfulness.toDouble())
                    put("detail", detail.toDouble())
                    put("formality", formality.toDouble())
                }
                onUpdateCustomization(selectedOutfit, selectedAura, selectedTheme, slidersObj, customWakeWord)
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(text = "SAVE & SYNCHRONIZE CONFIG", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}


// ==================== TAB 5: MEMORY JOURNAL & TIMELINE ====================
@Composable
fun MemoryJournalTab(
    learnedFacts: List<JournalFact>,
    goals: List<String>,
    onAddFact: (String, String) -> Unit,
    onDeleteFact: (String) -> Unit,
    onAddGoal: (String) -> Unit,
    onDeleteGoal: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var factCategory by remember { mutableStateOf("Core Preferences") }
    var newFactText by remember { mutableStateOf("") }
    var newGoalText by remember { mutableStateOf("") }

    val filteredFacts = learnedFacts.filter {
        searchQuery.isEmpty() || it.text.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = "NEURAL KNOWLEDGE & ALIGNED DATASETS", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(text = "Review and edit facts AIKO has extracted from your training chats:", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search learned knowledge...", fontSize = 12.sp, color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextSecondary) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Add knowledge manually drawer
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = NeonViolet) {
            Text(text = "INJECT NEW MEMORY VECTOR", color = NeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Core Preferences", "Schedules", "Tech Stacks").forEach { cat ->
                    val active = factCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) NeonViolet.copy(alpha = 0.2f) else GlassBg)
                            .border(1.dp, if (active) NeonViolet else GlassBorder, RoundedCornerShape(6.dp))
                            .clickable { factCategory = cat }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = cat, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newFactText,
                    onValueChange = { newFactText = it },
                    placeholder = { Text("e.g. Trainer prefers React Native over Flutter", fontSize = 12.sp, color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (newFactText.isNotBlank()) {
                            onAddFact(factCategory, newFactText)
                            newFactText = ""
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NeonViolet)
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Learned facts list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(text = "SEARCH RESULTS (${filteredFacts.size} FACT CARDS):", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            
            if (filteredFacts.isEmpty()) {
                item {
                    Text(text = "No stored facts found.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                }
            }

            items(filteredFacts) { fact ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassBg, RoundedCornerShape(10.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(NeonCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = fact.category.uppercase(), color = NeonCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(fact.timestamp)),
                                color = TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = fact.text, color = TextPrimary, fontSize = 13.sp)
                    }
                    IconButton(onClick = { onDeleteFact(fact.id) }) {
                        Icon(Icons.Filled.DeleteOutline, "Delete fact", tint = AccentRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "NUCLEUS ALIGNED GOALS SYSTEM:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newGoalText,
                        onValueChange = { newGoalText = it },
                        placeholder = { Text("Add new companion synchronized goal...", fontSize = 12.sp, color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newGoalText.isNotBlank()) {
                                onAddGoal(newGoalText)
                                newGoalText = ""
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NeonCyan)
                    ) {
                        Icon(Icons.Filled.Add, null, tint = Color.Black)
                    }
                }
            }

            items(goals.size) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassBg, RoundedCornerShape(10.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = AccentGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = goals[index], color = TextPrimary, fontSize = 13.sp)
                    }
                    IconButton(onClick = { onDeleteGoal(index) }) {
                        Icon(Icons.Filled.Check, "Complete Goal", tint = AccentGreen, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}


// ==================== TAB 6: MINI CREATIVE TOOLS DRAWER ====================
@Composable
fun MiniCreativeToolsTab(
    viewModel: AikoViewModel,
    user: UserEntity,
    onAddTimelineMilestone: (String, String) -> Unit
) {
    var activeTool by remember { mutableStateOf("none") } // none, pomodoro, kanban, crm, invoice, snippet, brain
    
    // --- POMODORO TIMER STATE ---
    var pMinutes by remember { mutableStateOf(25) }
    var pSeconds by remember { mutableStateOf(0) }
    var pIsRunning by remember { mutableStateOf(false) }

    LaunchedEffect(pIsRunning, pMinutes, pSeconds) {
        if (pIsRunning) {
            delay(1000)
            if (pSeconds > 0) {
                pSeconds--
            } else if (pMinutes > 0) {
                pMinutes--
                pSeconds = 59
            } else {
                pIsRunning = false
                pMinutes = 25
                pSeconds = 0
                onAddTimelineMilestone("Pomodoro Completed", "Focused deeply for 25 minutes on critical tasks.")
                viewModel.viewModelScope.launch {
                    viewModel.aikoRepository.rewardXp(50, "Full Pomodoro Completion")
                }
            }
        }
    }

    // --- KANBAN STATE ---
    var kanbanTasks by remember {
        mutableStateOf(
            listOf(
                KanbanCard("k_1", "Draft email reply to lead", "TODO"),
                KanbanCard("k_2", "Sync project calendar", "DOING"),
                KanbanCard("k_3", "Learn basic kotlin layout", "DONE")
            )
        )
    }
    var newKanbanTitle by remember { mutableStateOf("") }

    // --- CRM STATE ---
    var crmContacts by remember {
        mutableStateOf(
            listOf(
                CRMContact("c_1", "Alex Rivers", "alex@rivers.com", "Potential lead for API services."),
                CRMContact("c_2", "Sarah Jenkins", "sarah@jenkins.org", "Tech support contact.")
            )
        )
    }
    var crmName by remember { mutableStateOf("") }
    var crmEmail by remember { mutableStateOf("") }
    var crmNote by remember { mutableStateOf("") }

    // --- INVOICE GENERATOR STATE ---
    var invClientName by remember { mutableStateOf("") }
    var invAmount by remember { mutableStateOf("") }
    var invProjectTitle by remember { mutableStateOf("") }
    var invGeneratedResult by remember { mutableStateOf("") }

    // --- CODE SNIPPET VAULT STATE ---
    var codeTitle by remember { mutableStateOf("") }
    var codeBody by remember { mutableStateOf("") }
    var codeLang by remember { mutableStateOf("Kotlin") }
    var savedSnippets by remember {
        mutableStateOf(
            listOf(
                SavedSnippet("s_1", "Compose Scaffold Template", "Scaffold(modifier = Modifier.fillMaxSize()) {\n  /* ... */\n}", "Kotlin"),
                SavedSnippet("s_2", "Bash Grep Option", "grep -rI \"pattern\" . --exclude-dir=node_modules", "Bash")
            )
        )
    }

    // --- IDEA BRAINSTORMER STATE ---
    var brainPrompt by remember { mutableStateOf("") }
    var brainResults by remember { mutableStateOf<List<String>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (activeTool == "none") {
            Text(text = "LAUNCH IMMERSIVE UTILITY CORES:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

            val toolOptions = listOf(
                Pair("pomodoro", Pair("🍅 Pomodoro Timer", "Focus 25 minutes paired with companion status updates")),
                Pair("kanban", Pair("📋 Agile Kanban Board", "Add, organize, and move your cards live")),
                Pair("crm", Pair("👥 Micro Contact CRM", "Manage potential clients and communications")),
                Pair("invoice", Pair("📄 Quote & Invoice Synthesizer", "Instantly compile project quotes")),
                Pair("snippet", Pair("💾 Code Snippet Vault", "Secure your frequently used Kotlin and bash logs")),
                Pair("brain", Pair("💡 Idea Brainstormer Matrix", "Ask AIKO to generate 5 innovative suggestions"))
            )

            toolOptions.forEach { tool ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(GlassBg, RoundedCornerShape(14.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .clickable { activeTool = tool.first }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = tool.second.first, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = tool.second.second, color = TextSecondary, fontSize = 11.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = TextSecondary)
                }
            }
        } else {
            // BACK BUTTON TO UTILITIES INDEX
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { activeTool = "none" },
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(GlassBg)
                ) {
                    Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "BACK TO UTILITIES PANEL", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            when (activeTool) {
                "pomodoro" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = AccentRed) {
                        Text(text = "🍅 STUDY POMODORO SYSTEM", color = AccentRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val progress = ((pMinutes * 60 + pSeconds).toFloat() / 1500f).coerceIn(0f, 1f)
                            CircularProgressIndicator(
                                progress = progress,
                                strokeWidth = 8.dp,
                                color = AccentRed,
                                trackColor = Color.White.copy(alpha = 0.05f),
                                modifier = Modifier.size(120.dp)
                            )
                            Text(
                                text = String.format("%02d:%02d", pMinutes, pSeconds),
                                color = TextPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Button(
                                onClick = { pIsRunning = !pIsRunning },
                                colors = ButtonDefaults.buttonColors(containerColor = if (pIsRunning) AccentGold else AccentGreen)
                            ) {
                                Text(text = if (pIsRunning) "PAUSE SEGMENT" else "START FOCUS", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Button(
                                onClick = {
                                    pIsRunning = false
                                    pMinutes = 25
                                    pSeconds = 0
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                                modifier = Modifier.border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                            ) {
                                Text(text = "RESET TIME", color = TextPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }

                "kanban" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "📋 COMPANION AGILE KANBAN", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newKanbanTitle,
                                onValueChange = { newKanbanTitle = it },
                                placeholder = { Text("Add column card title...", fontSize = 12.sp, color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = GlassBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (newKanbanTitle.isNotBlank()) {
                                        kanbanTasks = kanbanTasks + KanbanCard("k_${System.currentTimeMillis()}", newKanbanTitle, "TODO")
                                        newKanbanTitle = ""
                                    }
                                },
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(NeonCyan)
                            ) {
                                Icon(Icons.Filled.Add, null, tint = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        listOf("TODO", "DOING", "DONE").forEach { colStatus ->
                            Text(text = "$colStatus CARDS:", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                            val colTasks = kanbanTasks.filter { it.status == colStatus }
                            if (colTasks.isEmpty()) {
                                Text(text = "  No active cards here.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                            }
                            colTasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                        .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = task.title, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Row {
                                        if (colStatus != "TODO") {
                                            IconButton(onClick = {
                                                val prev = when (colStatus) {
                                                    "DOING" -> "TODO"
                                                    else -> "DOING"
                                                }
                                                kanbanTasks = kanbanTasks.map { if (it.id == task.id) it.copy(status = prev) else it }
                                            }) { Icon(Icons.Filled.ArrowBack, null, tint = NeonCyan, modifier = Modifier.size(16.dp)) }
                                        }
                                        if (colStatus != "DONE") {
                                            IconButton(onClick = {
                                                val next = when (colStatus) {
                                                    "TODO" -> "DOING"
                                                    else -> "DONE"
                                                }
                                                kanbanTasks = kanbanTasks.map { if (it.id == task.id) it.copy(status = next) else it }
                                            }) { Icon(Icons.Filled.ArrowForward, null, tint = NeonCyan, modifier = Modifier.size(16.dp)) }
                                        }
                                        IconButton(onClick = {
                                            kanbanTasks = kanbanTasks.filter { it.id != task.id }
                                        }) { Icon(Icons.Filled.DeleteOutline, null, tint = AccentRed, modifier = Modifier.size(16.dp)) }
                                    }
                                }
                            }
                        }
                    }
                }

                "crm" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "👥 CLIENT MINI-CRM CORES", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = crmName,
                            onValueChange = { crmName = it },
                            placeholder = { Text("Contact Client Name", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        OutlinedTextField(
                            value = crmEmail,
                            onValueChange = { crmEmail = it },
                            placeholder = { Text("Contact Email ID", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        OutlinedTextField(
                            value = crmNote,
                            onValueChange = { crmNote = it },
                            placeholder = { Text("Telemetry description Notes...", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )

                        Button(
                            onClick = {
                                if (crmName.isNotBlank() && crmEmail.isNotBlank()) {
                                    crmContacts = crmContacts + CRMContact("c_${System.currentTimeMillis()}", crmName, crmEmail, crmNote)
                                    crmName = ""
                                    crmEmail = ""
                                    crmNote = ""
                                    onAddTimelineMilestone("CRM Contact Logged", "Injected a new potential business client contact.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text("SAVE CONTACT CARD", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        crmContacts.forEach { contact ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = contact.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { crmContacts = crmContacts.filter { it.id != contact.id } }) {
                                        Icon(Icons.Filled.DeleteOutline, null, tint = AccentRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(text = "📬 ${contact.email}", color = NeonCyan, fontSize = 11.sp)
                                Text(text = contact.note, color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }

                "invoice" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "📄 SYNTESISE PROJECT QUOTES", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = invClientName,
                            onValueChange = { invClientName = it },
                            placeholder = { Text("Client Business Name", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        OutlinedTextField(
                            value = invProjectTitle,
                            onValueChange = { invProjectTitle = it },
                            placeholder = { Text("Project Title Name", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        OutlinedTextField(
                            value = invAmount,
                            onValueChange = { invAmount = it },
                            placeholder = { Text("Project Quote Amount ($)", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )

                        Button(
                            onClick = {
                                if (invClientName.isNotBlank() && invAmount.isNotBlank()) {
                                    invGeneratedResult = """
                                        ========================================
                                                 PROJECT ESTIMATION SUMMARY     
                                        ========================================
                                        Client:      $invClientName             
                                        Project:     $invProjectTitle           
                                        Amount:      $$invAmount                
                                        Generated:   ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}
                                        
                                        Terms: Net 15 days upon milestone sync.
                                        ========================================
                                    """.trimIndent()
                                    onAddTimelineMilestone("Invoice Synthesized", "Created estimation quote for $invClientName.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text("SYNTHESISE ESTIMATE TEXT", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        if (invGeneratedResult.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = invGeneratedResult,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            )
                        }
                    }
                }

                "snippet" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "💾 VAULT INTEGRATED SNIPPETS", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = codeTitle,
                            onValueChange = { codeTitle = it },
                            placeholder = { Text("Snippet Title", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                        OutlinedTextField(
                            value = codeBody,
                            onValueChange = { codeBody = it },
                            placeholder = { Text("Source Code Block...", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            maxLines = 4
                        )

                        Button(
                            onClick = {
                                if (codeTitle.isNotBlank() && codeBody.isNotBlank()) {
                                    savedSnippets = savedSnippets + SavedSnippet("s_${System.currentTimeMillis()}", codeTitle, codeBody, codeLang)
                                    codeTitle = ""
                                    codeBody = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text("SAVE SNIPPET TO VAULT", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        savedSnippets.forEach { snip ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = snip.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { savedSnippets = savedSnippets.filter { it.id != snip.id } }) {
                                        Icon(Icons.Filled.DeleteOutline, null, tint = AccentRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = snip.code,
                                    color = AccentGold,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }

                "brain" -> {
                    TitaniumGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "💡 SUGGEST SUGGESTIONS LABS", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = brainPrompt,
                            onValueChange = { brainPrompt = it },
                            placeholder = { Text("What idea field should we brainstorm?", fontSize = 12.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )

                        Button(
                            onClick = {
                                if (brainPrompt.isNotBlank()) {
                                    brainResults = listOf(
                                        "1. Build a micro notification system for $brainPrompt.",
                                        "2. Synthesize key localized vectors relating to $brainPrompt.",
                                        "3. Establish custom templates for estimating quotes in $brainPrompt.",
                                        "4. Integrate a Kotlin/Compose client-first UI flow.",
                                        "5. Formulate strict security key bindings around $brainPrompt."
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text("COMPILE 5 RECOMMENDATIONS", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        if (brainResults.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            brainResults.forEach { res ->
                                Text(text = res, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 3.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}


// ==================== TAB 7: SHARE MATRIX & STATS CARD ====================
@Composable
fun ShareMatrixTab(
    user: UserEntity,
    completedAchievements: Set<String>,
    unlockedSkills: Set<String>,
    learnedFacts: List<JournalFact>
) {
    var shareResult by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TitaniumGlassCard(modifier = Modifier.fillMaxWidth(), glowColor = AccentGold) {
            Text(text = "🌌 COMPANION CORES PROFILE CARD", color = AccentGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .border(2.dp, Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🌟 NEURAL SYNC STATS CARD 🌟",
                    color = AccentGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Companion Name:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = user.aikoName.uppercase(), color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Trainer Partner:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = user.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Sync Level:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = "Lvl ${user.level}", color = NeonViolet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Active Day Streak:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = "🔥 ${user.streak} Days", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Achievements:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = "${completedAchievements.size} Unlocked", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Skills Configured:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = "${unlockedSkills.size} Nodes Active", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Learned Facts:", color = TextSecondary, fontSize = 12.sp)
                    Text(text = "${learnedFacts.size} Memorized", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    shareResult = """
                        --- AIKO NEURAL SYNCHRONIZED COMPANION CARD ---
                        Companion Name: ${user.aikoName} (Lvl ${user.level})
                        Trainer Partner: ${user.name}
                        Streak: ${user.streak} Days
                        Active Skills: ${unlockedSkills.size} Sync Nodes
                        Achievements: ${completedAchievements.size} Completed
                        ================================================
                    """.trimIndent()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "SYNTHESIZE SHARE SNIPPET", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            if (shareResult.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = shareResult,
                    onValueChange = {},
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                )
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}
