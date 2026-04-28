package com.example.giroracing.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.giroracing.data.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var currentUser by mutableStateOf(authRepository.currentUser)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val isLoggedIn: Boolean get() = currentUser != null

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            isLoading = false
            result.fold(
                onSuccess = { user ->
                    currentUser = user
                    onSuccess()
                },
                onFailure = { e ->
                    errorMessage = e.localizedMessage ?: "Login failed"
                }
            )
        }
    }

    fun register(email: String, password: String, displayName: String, onSuccess: (FirebaseUser) -> Unit) {
        if (email.isBlank() || password.isBlank() || displayName.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = authRepository.register(email, password, displayName)
            isLoading = false
            result.fold(
                onSuccess = { user ->
                    currentUser = user
                    onSuccess(user)
                },
                onFailure = { e ->
                    errorMessage = e.localizedMessage ?: "Registration failed"
                }
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        authRepository.logout()
        currentUser = null
        onDone()
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            errorMessage = "Please enter your email"
            return
        }
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = authRepository.resetPassword(email)
            isLoading = false
            result.fold(
                onSuccess = { errorMessage = "Password reset email sent" },
                onFailure = { e -> errorMessage = e.localizedMessage ?: "Failed to send reset email" }
            )
        }
    }

    fun clearError() {
        errorMessage = null
    }
}
