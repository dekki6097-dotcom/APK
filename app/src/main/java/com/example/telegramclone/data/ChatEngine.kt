package com.example.telegramclone.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ChatType {
    PERSONAL, GROUP, CHANNEL
}

data class Message(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: String = "",
    val isSentByMe: Boolean = false, // We'll compute this on the client
    val isRead: Boolean = true
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", "", "", "", false, true)
}

data class Chat(
    val id: String = "",
    val name: String = "",
    val type: String = ChatType.GROUP.name, // Stored as string in Firebase
    val avatarColor: Int = 0,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val unreadCount: Int = 0,
    val members: Map<String, Boolean> = emptyMap(),
    val messages: List<Message> = emptyList()
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", ChatType.GROUP.name, 0, false, false, 0, emptyMap(), emptyList())

    val lastMessage: Message?
        get() = messages.lastOrNull()
}

object ChatEngine {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats: StateFlow<List<Chat>> = _chats.asStateFlow()

    private val database = FirebaseDatabase.getInstance().reference

    init {
        // Listen to all chats globally
        database.child("chats").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val updatedChats = mutableListOf<Chat>()
                for (chatSnapshot in snapshot.children) {
                    val chat = chatSnapshot.getValue(Chat::class.java)
                    if (chat != null) {
                        // Load messages for this chat
                        database.child("messages").child(chat.id).addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(msgSnapshot: DataSnapshot) {
                                val msgs = mutableListOf<Message>()
                                for (m in msgSnapshot.children) {
                                    val msg = m.getValue(Message::class.java)
                                    if (msg != null) {
                                        val isMe = msg.senderId == UserManager.currentUser.value?.id
                                        msgs.add(msg.copy(isSentByMe = isMe))
                                    }
                                }
                                updateChatMessages(chat.id, chat, msgs)
                            }
                            override fun onCancelled(error: DatabaseError) {}
                        })
                        updatedChats.add(chat)
                    }
                }
                
                // Merge new chats with existing messages if available
                val currentList = _chats.value.associateBy { it.id }.toMutableMap()
                updatedChats.forEach { newChat ->
                    val existing = currentList[newChat.id]
                    if (existing != null) {
                        currentList[newChat.id] = newChat.copy(messages = existing.messages)
                    } else {
                        currentList[newChat.id] = newChat
                    }
                }
                _chats.value = currentList.values.toList()
            }

            override fun onCancelled(error: DatabaseError) {
                // Failed to read value
            }
        })
    }

    private fun updateChatMessages(chatId: String, baseChat: Chat, newMessages: List<Message>) {
        val currentList = _chats.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == chatId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(messages = newMessages)
        } else {
            currentList.add(baseChat.copy(messages = newMessages))
        }
        _chats.value = currentList
    }

    fun clearAllChats() {
        // We don't delete from Firebase here, just clear local state on logout
        _chats.value = emptyList()
    }

    fun createChat(name: String, type: ChatType) {
        val user = UserManager.currentUser.value ?: return
        val membersMap = mapOf(user.id to true)
        
        val newChat = Chat(
            id = UUID.randomUUID().toString(),
            name = name,
            type = type.name,
            avatarColor = (0xFF000000..0xFFFFFFFF).random().toInt(),
            isOnline = type == ChatType.PERSONAL,
            members = membersMap
        )
        database.child("chats").child(newChat.id).setValue(newChat)
    }

    fun joinChat(chatId: String) {
        val user = UserManager.currentUser.value ?: return
        database.child("chats").child(chatId).child("members").child(user.id).setValue(true)
    }

    fun sendMessage(chatId: String, text: String) {
        if (text.isBlank()) return
        val user = UserManager.currentUser.value ?: return

        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = format.format(Date())
        
        val msgId = UUID.randomUUID().toString()
        val newMessage = Message(
            id = msgId,
            senderId = user.id,
            senderName = user.name,
            text = text,
            timestamp = timeStr,
            isSentByMe = true
        )

        database.child("messages").child(chatId).child(msgId).setValue(newMessage)
    }
}
