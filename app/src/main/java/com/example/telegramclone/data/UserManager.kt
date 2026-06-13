package com.example.telegramclone.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val bio: String = "",
    val email: String = "",
    val avatarColor: Int = 0xFF24A1DE.toInt()
)

object UserManager {
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    fun signInWithGoogle(email: String, displayName: String) {
        _currentUser.value = UserProfile(
            id = "user_${System.currentTimeMillis()}",
            name = displayName,
            email = email
        )
    }

    fun updateProfile(name: String, bio: String) {
        _currentUser.value = _currentUser.value?.copy(
            name = name,
            bio = bio
        )
    }

    fun logout() {
        _currentUser.value = null
        // Also clear chats if needed
        ChatEngine.clearAllChats()
    }
}
