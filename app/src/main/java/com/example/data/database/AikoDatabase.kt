package com.example.data.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ROOM ENTITIES ---

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "current_user",
    val email: String = "user@example.com",
    val name: String = "Traveler",
    val aikoName: String = "Aiko",
    val level: Int = 1,
    val xp: Int = 0,
    val xpMax: Int = 100,
    val trust: Int = 50,
    val streak: Int = 1,
    val lastActive: Long = System.currentTimeMillis(),
    val language: String = "Auto-detect",
    val voiceTone: Float = 0.5f, // 0.0 (Playful) to 1.0 (Professional)
    val notificationsEnabled: Boolean = true,
    val mood: String = "happy", // happy, proud, sulky, excited, tired, curious
    val unlockedSkillsJson: String = "[]",
    val skillPointsJson: String = "{\"research\":0,\"productivity\":0,\"creative\":0,\"study\":0,\"tech\":0}",
    val unlockedFormsJson: String = "[\"Form 1\"]",
    val currentFormId: String = "Form 1",
    val completedAchievementsJson: String = "[]",
    val dailyQuestsJson: String = "[]",
    val accessoriesJson: String = "[\"classic_hat\"]",
    val selectedOutfit: String = "none",
    val selectedAura: String = "none",
    val selectedTheme: String = "default",
    val personalitySlidersJson: String = "{\"playfulness\":0.5,\"detail\":0.5,\"formality\":0.5}",
    val customWakeWord: String = "Aiko",
    val learnedFactsJson: String = "[]",
    val goalsJson: String = "[]",
    val crmContactsJson: String = "[]",
    val invoicesJson: String = "[]",
    val codeSnippetsJson: String = "[]",
    val kanbanTasksJson: String = "[]",
    val pomodoroSessionsCount: Int = 0,
    val timelineMilestonesJson: String = "[]"
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val status: String = "pending", // pending, in_progress, complete
    val complexity: String = "medium", // simple, medium, complex
    val xpReward: Int = 20,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // user, aiko
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val voiceUrl: String? = null,
    val isTaskUpdate: Boolean = false,
    val xpEarned: Int? = null
)

// --- ROOM DAOS ---

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserFlow(id: String = "current_user"): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUser(id: String = "current_user"): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("UPDATE users SET mood = :mood WHERE id = :id")
    suspend fun updateMood(mood: String, id: String = "current_user")
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY timestamp DESC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY timestamp DESC")
    fun getTasksByStatusFlow(status: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Int)

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'complete'")
    fun getCompletedTasksCountFlow(): Flow<Int>
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}

// --- DATABASE DEFINITION ---

@Database(
    entities = [UserEntity::class, TaskEntity::class, ChatMessageEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AikoDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AikoDatabase? = null

        fun getDatabase(context: Context): AikoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AikoDatabase::class.java,
                    "aiko_companion_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
