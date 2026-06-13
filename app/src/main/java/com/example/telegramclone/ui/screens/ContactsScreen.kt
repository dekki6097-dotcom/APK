package com.example.telegramclone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telegramclone.data.ChatEngine
import com.example.telegramclone.data.ChatType
import com.example.telegramclone.theme.TgGray
import com.example.telegramclone.theme.TgGreen

data class Contact(
    val id: String,
    val name: String,
    val isOnline: Boolean,
    val avatarColor: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onContactClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chats by ChatEngine.chats.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    // Display all non-personal chats (groups and channels) in the search/contacts list
    val contacts = chats.filter { it.type != ChatType.PERSONAL.name }.map {
        Contact(id = it.id, name = it.name, isOnline = it.isOnline, avatarColor = it.avatarColor)
    }

    val filteredContacts = contacts.filter {
        if (searchQuery.isBlank()) true else it.name.contains(searchQuery, ignoreCase = true)
    }.sortedBy { it.name }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Поиск контактов...", color = TgGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск", tint = TgGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Очистить", tint = TgGray)
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Action buttons
            item {
                var showCreateDialog by remember { mutableStateOf(false) }
                var createChatType by remember { mutableStateOf(ChatType.GROUP) }
                var newChatName by remember { mutableStateOf("") }

                if (showCreateDialog) {
                    AlertDialog(
                        onDismissRequest = { showCreateDialog = false },
                        title = { Text("Создать ${if(createChatType == ChatType.GROUP) "группу" else if(createChatType == ChatType.CHANNEL) "канал" else "секретный чат"}") },
                        text = {
                            OutlinedTextField(
                                value = newChatName,
                                onValueChange = { newChatName = it },
                                label = { Text("Название") },
                                singleLine = true
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                if (newChatName.isNotBlank()) {
                                    ChatEngine.createChat(newChatName, createChatType)
                                    showCreateDialog = false
                                    newChatName = ""
                                }
                            }) { Text("Создать") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCreateDialog = false }) { Text("Отмена") }
                        }
                    )
                }

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    ContactActionItem(text = "Создать группу", onClick = {
                        createChatType = ChatType.GROUP
                        showCreateDialog = true
                    })
                    ContactActionItem(text = "Создать секретный чат", onClick = {
                        createChatType = ChatType.PERSONAL
                        showCreateDialog = true
                    })
                    ContactActionItem(text = "Создать канал", onClick = {
                        createChatType = ChatType.CHANNEL
                        showCreateDialog = true
                    })
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surface, thickness = 1.dp)
            }

            // Contact group headers & items
            val grouped = filteredContacts.groupBy { it.name.firstOrNull()?.uppercaseChar() ?: '#' }
            grouped.forEach { (initial, contactsForInitial) ->
                item {
                    Text(
                        text = initial.toString(),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                items(contactsForInitial, key = { it.id }) { contact ->
                    ContactRow(contact = contact, onClick = { onContactClick(contact.id) })
                }
            }
        }
    }
}

@Composable
fun ContactActionItem(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.take(1),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ContactRow(contact: Contact, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(contact.avatarColor)),
                contentAlignment = Alignment.Center
            ) {
                val initials = contact.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("")
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            if (contact.isOnline) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.BottomEnd)
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TgGreen, CircleShape)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = contact.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (contact.isOnline) "в сети" else "был(а) недавно",
                fontSize = 13.sp,
                color = if (contact.isOnline) TgGreen else TgGray
            )
        }
    }
}
