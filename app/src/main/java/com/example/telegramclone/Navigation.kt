package com.example.telegramclone

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.telegramclone.ui.main.MainScreen
import com.example.telegramclone.ui.chat.ChatDetailScreen

import com.example.telegramclone.ui.screens.LoginScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Login)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Login> {
                LoginScreen(
                    onLoginSuccess = { 
                        backStack.removeLastOrNull()
                        backStack.add(Main)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<Main> {
                MainScreen(
                    onChatClick = { chatId -> backStack.add(ChatDetail(chatId)) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<ChatDetail> { key ->
                ChatDetailScreen(
                    chatId = key.chatId,
                    onBackClick = { backStack.removeLastOrNull() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    )
}
