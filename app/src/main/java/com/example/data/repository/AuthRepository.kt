package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "auth_prefs")

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val email: String, val name: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthRepository(private val context: Context) {
    private val isLoggedInKey = booleanPreferencesKey("is_logged_in")
    private val userEmailKey = stringPreferencesKey("user_email")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userPasswordKey = stringPreferencesKey("user_password") // Saved locally for simulation

    val isLoggedInFlow: Flow<Boolean> = context.authDataStore.data.map { preferences ->
        preferences[isLoggedInKey] ?: false
    }

    val currentUserFlow: Flow<AuthState> = context.authDataStore.data.map { preferences ->
        val loggedIn = preferences[isLoggedInKey] ?: false
        if (loggedIn) {
            val email = preferences[userEmailKey] ?: "user@example.com"
            val name = preferences[userNameKey] ?: "Trainer"
            AuthState.Success(email, name)
        } else {
            AuthState.Idle
        }
    }

    suspend fun registerUser(email: String, name: String, password: String): AuthState {
        if (email.isEmpty() || name.isEmpty() || password.isEmpty()) {
            return AuthState.Error("Please fill in all details.")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return AuthState.Error("Please enter a valid email address.")
        }
        if (password.length < 6) {
            return AuthState.Error("Password must be at least 6 characters.")
        }

        context.authDataStore.edit { preferences ->
            preferences[isLoggedInKey] = true
            preferences[userEmailKey] = email
            preferences[userNameKey] = name
            preferences[userPasswordKey] = password
        }
        return AuthState.Success(email, name)
    }

    suspend fun loginUser(email: String, password: String): AuthState {
        if (email.isEmpty() || password.isEmpty()) {
            return AuthState.Error("Email and password cannot be empty.")
        }
        val preferences = context.authDataStore.data.first()
        val savedEmail = preferences[userEmailKey]
        val savedPassword = preferences[userPasswordKey]

        // Allow instant login if first time or matches saved
        if (savedEmail == null || (savedEmail == email && savedPassword == password)) {
            val name = preferences[userNameKey] ?: "Trainer"
            context.authDataStore.edit { prefs ->
                prefs[isLoggedInKey] = true
                prefs[userEmailKey] = email
                prefs[userNameKey] = name
                if (savedEmail == null) {
                    prefs[userPasswordKey] = password
                }
            }
            return AuthState.Success(email, name)
        } else {
            return AuthState.Error("Invalid credentials. Try again or Register a new account.")
        }
    }

    suspend fun loginWithGoogle(email: String, name: String): AuthState {
        context.authDataStore.edit { preferences ->
            preferences[isLoggedInKey] = true
            preferences[userEmailKey] = email
            preferences[userNameKey] = name
        }
        return AuthState.Success(email, name)
    }

    suspend fun logout() {
        context.authDataStore.edit { preferences ->
            preferences[isLoggedInKey] = false
        }
    }
}
