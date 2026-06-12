package com.example.telegramclone

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.telegramclone.ui.main.MainScreen
import com.example.telegramclone.ui.chat.ChatDetailScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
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
