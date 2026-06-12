package com.example.telegramclone.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ChatType {
    PERSONAL, GROUP, CHANNEL
}

data class Message(
    val id: String = UUID.randomUUID().toString(),
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isSentByMe: Boolean,
    val isRead: Boolean = true
)

data class Chat(
    val id: String,
    val name: String,
    val type: ChatType,
    val avatarColor: Int, // Hex color for avatar background
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val unreadCount: Int = 0,
    val messages: List<Message> = emptyList()
) {
    val lastMessage: Message?
        get() = messages.lastOrNull()
}

object ChatEngine {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats: StateFlow<List<Chat>> = _chats.asStateFlow()

    init {
        // Load initial mock data
        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        val now = format.format(Date())

        _chats.value = listOf(
            Chat(
                id = "durov",
                name = "Павел Дуров",
                type = ChatType.PERSONAL,
                avatarColor = 0xFF24A1DE.toInt(), // Telegram Blue
                isOnline = true,
                messages = listOf(
                    Message("m1", "durov", "Павел Дуров", "Привет! Как тебе дизайн мессенджера?", now, false)
                )
            ),
            Chat(
                id = "mom",
                name = "Мама",
                type = ChatType.PERSONAL,
                avatarColor = 0xFFE57373.toInt(), // Light Red
                isOnline = false,
                messages = listOf(
                    Message("m2", "mom", "Мама", "Сынок, ты покушал? Надень шапку, на улице прохладно.", now, false)
                )
            ),
            Chat(
                id = "dev_team",
                name = "Antigravity Devs",
                type = ChatType.GROUP,
                avatarColor = 0xFF4CAF50.toInt(), // Green
                messages = listOf(
                    Message("m3", "bob", "Боб", "Ребята, Jetpack Compose просто пушка!", now, false),
                    Message("m4", "alice", "Алиса", "Согласна, анимации работают очень плавно.", now, false)
                )
            ),
            Chat(
                id = "deepmind_channel",
                name = "DeepMind News",
                type = ChatType.CHANNEL,
                avatarColor = 0xFF9C27B0.toInt(), // Purple
                messages = listOf(
                    Message("m5", "channel", "DeepMind", "Мы обучили новую модель Gemini 3.5. Она пишет полноценный код без ошибок!", now, false)
                )
            ),
            Chat(
                id = "support",
                name = "Telegram Support",
                type = ChatType.PERSONAL,
                avatarColor = 0xFFFFB74D.toInt(), // Orange
                isOnline = true,
                messages = listOf(
                    Message("m6", "support", "Telegram Support", "Здравствуйте! Чем я могу вам помочь?", now, false)
                )
            )
        )
    }

    fun sendMessage(chatId: String, text: String) {
        if (text.isBlank()) return

        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = format.format(Date())
        val newMessage = Message(
            senderId = "me",
            senderName = "Вы",
            text = text,
            timestamp = timeStr,
            isSentByMe = true
        )

        updateChat(chatId) { chat ->
            chat.copy(messages = chat.messages + newMessage)
        }

        // Trigger simulation reply
        simulateReply(chatId, text)
    }

    private fun updateChat(chatId: String, transform: (Chat) -> Chat) {
        _chats.value = _chats.value.map { chat ->
            if (chat.id == chatId) transform(chat) else chat
        }
    }

    private fun simulateReply(chatId: String, userMessage: String) {
        scope.launch {
            delay(1000)
            // Show typing...
            updateChat(chatId) { chat ->
                chat.copy(isTyping = true)
            }

            // Typing duration
            delay(1500)

            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            val timeStr = format.format(Date())

            val replyText = getMockReply(chatId, userMessage)
            val replyMessage = Message(
                senderId = chatId,
                senderName = _chats.value.firstOrNull { it.id == chatId }?.name ?: "Собеседник",
                text = replyText,
                timestamp = timeStr,
                isSentByMe = false
            )

            updateChat(chatId) { chat ->
                chat.copy(
                    isTyping = false,
                    messages = chat.messages + replyMessage,
                    isOnline = if (chat.type == ChatType.PERSONAL) true else chat.isOnline
                )
            }
        }
    }

    private fun getMockReply(chatId: String, userMessage: String): String {
        return when (chatId) {
            "durov" -> {
                val replies = listOf(
                    "Интересная мысль. Помните, что конфиденциальность — это не привилегия, это фундаментальное право.",
                    "Мы в Telegram верим в абсолютную свободу слова. Никакой цензуры.",
                    "Я как раз сегодня тренировался на льду и медитировал. А как проходит твой день?",
                    "TON растет, свобода торжествует! Спасибо, что пользуешься моим приложением.",
                    "Отличный отзыв! Мы постоянно улучшаем приложение."
                )
                replies.random()
            }
            "mom" -> {
                val replies = listOf(
                    "Хорошо, дорогой! Не задерживайся допоздна.",
                    "Я приготовила твои любимые пирожки. Когда приедешь в гости?",
                    "Обязательно поешь горячего! Обнимаю.",
                    "Умница моя! Горжусь тобой.",
                    "Береги себя, сынок!"
                )
                replies.random()
            }
            "dev_team" -> {
                val names = listOf("Боб", "Алиса", "Джон")
                val replies = listOf(
                    "Давайте смержим этот PR, тесты вроде прошли.",
                    "У кого-то падает билд на релизной сборке?",
                    "Ребята, я пошел пить кофе. Буду через 10 минут.",
                    "Нам нужно переписать UI на Compose-анимациях, так будет выглядеть еще круче!",
                    "Отличная работа!"
                )
                "${names.random()}: ${replies.random()}"
            }
            "support" -> {
                "Ваш запрос передан техническим специалистам. Мы свяжемся с вами в ближайшее время."
            }
            else -> "Спасибо за сообщение!"
        }
    }

    fun triggerSystemNotification(chatId: String, text: String) {
        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = format.format(Date())
        val message = Message(
            senderId = chatId,
            senderName = _chats.value.firstOrNull { it.id == chatId }?.name ?: "Система",
            text = text,
            timestamp = timeStr,
            isSentByMe = false
        )
        updateChat(chatId) { chat ->
            chat.copy(messages = chat.messages + message, unreadCount = chat.unreadCount + 1)
        }
    }
}
