package com.example.weather.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.AuthState
import com.example.weather.data.User
import com.example.weather.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthViewModel(context: Context) : ViewModel() {
    
    private val userPreferences = UserPreferences(context)
    
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    init {
        // Check if user is already logged in
        viewModelScope.launch {
            userPreferences.isLoggedIn.collect { isLoggedIn ->
                if (isLoggedIn) {
                    userPreferences.currentUser.collect { user ->
                        _authState.value = _authState.value.copy(
                            isLoggedIn = true,
                            currentUser = user,
                            isLoading = false
                        )
                    }
                } else {
                    _authState.value = _authState.value.copy(
                        isLoggedIn = false,
                        currentUser = null,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)

            try {
                val savedUser = userPreferences.currentUser.first()
                if (savedUser == null) {
                    // No registered user
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = "User not registered, please register first"
                    )
                } else if (savedUser.username == username && savedUser.password == password) {
                    // Login successful
                    userPreferences.setLoggedIn(true)
                    _authState.value = _authState.value.copy(
                        isLoggedIn = true,
                        currentUser = savedUser,
                        isLoading = false,
                        error = null
                    )
                } else {
                    // Login failed
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = "Invalid username or password"
                    )
                }
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = "Login failed: ${e.message}"
                )
            }
        }
    }
    
    fun register(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            try {
                // Check if username already exists (get only once)
                val existingUser = userPreferences.currentUser.first()
                if (existingUser != null && existingUser.username == username) {
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = "Username already exists"
                    )
                } else {
                    // Create new user
                    val newUser = User(username, password)
                    userPreferences.saveUser(newUser)
                    
                    _authState.value = _authState.value.copy(
                        isLoggedIn = true,
                        currentUser = newUser,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = "Registration failed: ${e.message}"
                )
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            userPreferences.clearUser()
            _authState.value = AuthState()
        }
    }
    
    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}

