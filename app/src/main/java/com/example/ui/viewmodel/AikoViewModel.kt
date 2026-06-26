package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AikoDatabase
import com.example.data.database.TaskEntity
import com.example.data.database.UserEntity
import com.example.data.repository.*
import com.example.data.api.WorkspaceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class AikoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AikoDatabase.getDatabase(application)
    private val workspaceManager = WorkspaceManager(application)
    
    val authRepository = AuthRepository(application)
    val aikoRepository = AikoRepository(
        context = application,
        userDao = db.userDao(),
        taskDao = db.taskDao(),
        chatDao = db.chatMessageDao(),
        workspaceManager = workspaceManager
    )

    // UI States
    val authState: StateFlow<AuthState> = authRepository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthState.Idle)

    val userProfile: StateFlow<UserEntity?> = aikoRepository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tasks: StateFlow<List<TaskEntity>> = aikoRepository.tasksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages = aikoRepository.chatFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isGoogleConnected = aikoRepository.isGoogleConnectedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    val levelUpEvent = aikoRepository.levelUpEvent

    // Voice Mode State
    private val _isVoiceActive = MutableStateFlow(false)
    val isVoiceActive: StateFlow<Boolean> = _isVoiceActive.asStateFlow()

    private val _voiceWaveform = MutableStateFlow(List(12) { 0.1f })
    val voiceWaveform: StateFlow<List<Float>> = _voiceWaveform.asStateFlow()

    init {
        // Observe login success to initialize profile and mock task entries
        viewModelScope.launch {
            authState.collect { state ->
                if (state is AuthState.Success) {
                    val profile = aikoRepository.getOrCreateUser(state.email, state.name)
                    // If tasks are empty, inject a couple of beautiful starter templates
                    val currentTasks = db.taskDao().getAllTasksFlow().first()
                    if (currentTasks.isEmpty()) {
                        aikoRepository.addManualTask(
                            "Train your Companion",
                            "Greet Aiko in the main chat module and choose a nickname.",
                            "simple"
                        )
                        aikoRepository.addManualTask(
                            "Connect Neural Inbox",
                            "Use the Settings or Workspace card to link Google Workspace with AIKO.",
                            "medium"
                        )
                    }
                }
            }
        }

        // Animate voice mode wave if active
        viewModelScope.launch {
            while (true) {
                if (_isVoiceActive.value) {
                    _voiceWaveform.value = List(12) { Random.nextFloat() * 0.8f + 0.2f }
                } else {
                    _voiceWaveform.value = List(12) { 0.1f }
                }
                delay(120)
            }
        }
    }

    // --- LOGIN / REGISTER INTERACTIONS ---

    fun login(email: String, authCode: String, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            _isSending.value = true
            val res = authRepository.loginUser(email, authCode)
            _isSending.value = false
            if (res is AuthState.Error) {
                onComplete(res.message)
            } else {
                onComplete(null)
            }
        }
    }

    fun register(email: String, name: String, authCode: String, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            _isSending.value = true
            val res = authRepository.registerUser(email, name, authCode)
            _isSending.value = false
            if (res is AuthState.Error) {
                onComplete(res.message)
            } else {
                onComplete(null)
            }
        }
    }

    fun loginWithGoogle(email: String, name: String, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            _isSending.value = true
            val res = authRepository.loginWithGoogle(email, name)
            _isSending.value = false
            if (res is AuthState.Error) {
                onComplete(res.message)
            } else {
                onComplete(null)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    // --- CHAT ACTIONS ---

    fun sendMessage(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            _isSending.value = true
            try {
                aikoRepository.sendMessage(content)
            } catch (e: Exception) {
                Log.e("AikoViewModel", "Error sending message", e)
            } finally {
                _isSending.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            aikoRepository.clearHistory()
        }
    }

    // --- TASK ACTIONS ---

    fun addTask(title: String, description: String, complexity: String) {
        viewModelScope.launch {
            aikoRepository.addManualTask(title, description, complexity)
        }
    }

    fun completeTask(taskId: Int) {
        viewModelScope.launch {
            aikoRepository.completeTask(taskId)
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            db.taskDao().deleteTask(taskId)
        }
    }

    // --- WORKSPACE OAUTH ---

    fun connectWorkspace(token: String) {
        viewModelScope.launch {
            workspaceManager.saveToken(token)
        }
    }

    fun disconnectWorkspace() {
        viewModelScope.launch {
            workspaceManager.disconnect()
        }
    }

    // --- PROFILE AND CONFIGURATION SETTINGS ---

    fun updateSettings(name: String, aikoName: String, language: String, voiceTone: Float, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            val updated = current.copy(
                name = name,
                aikoName = aikoName,
                language = language,
                voiceTone = voiceTone,
                notificationsEnabled = notificationsEnabled
            )
            aikoRepository.updateUserProfile(updated)
        }
    }

    // --- VOICE MODE ACTIONS ---

    fun toggleVoiceMode(active: Boolean) {
        _isVoiceActive.value = active
        if (active) {
            sendMessage("Hello! Let's talk in voice mode.")
        }
    }

    // --- SIMULATE EVOLUTION/TESTING SYSTEM ---

    fun simulateTaskCompletionAndLevelUp() {
        viewModelScope.launch {
            aikoRepository.rewardXp(100, "Forced Training Sync Module")
        }
    }
}
