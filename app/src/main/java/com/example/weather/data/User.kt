package com.example.weather.data

data class User(
    val username: String,
    val password: String
)

data class AuthState(
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
