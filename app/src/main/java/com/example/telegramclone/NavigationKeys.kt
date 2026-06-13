package com.example.telegramclone

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Login : NavKey
@Serializable data object Main : NavKey
@Serializable data class ChatDetail(val chatId: String) : NavKey
