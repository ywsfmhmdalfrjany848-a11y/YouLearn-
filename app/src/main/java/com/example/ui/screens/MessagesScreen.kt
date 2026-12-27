package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun MessagesScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onOpenThread: (String?) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onToggleReaction: (Int, String) -> Unit
) {
    val lang = state.lang
    val activeThread = state.conversations.find { it.threadKey == state.activeThreadKey }

    if (activeThread != null) {
        BackHandler { onOpenThread(null) }
        val msgs = state.messages.filter { it.threadKey == activeThread.threadKey }
        ChatThreadView(
            thread = activeThread,
            messages = msgs,
            lang = lang,
            onBack = { onOpenThread(null) },
            onSend = { onSendMessage(activeThread.threadKey, it) },
            onReact = onToggleReaction
        )
        return
    }

    var filter by remember { mutableStateOf("all") } // all | unread | groups | favorites
    val list = when (filter) {
        "unread" -> state.conversations.filter { it.unreadCount > 0 }
        "groups" -> state.conversations.filter { it.isGroup }
        "favorites" -> state.conversations.filter { it.isFavorite }
        else -> state.conversations
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                        }
                        Text(
                            text = tr(lang, "الرسائل والمحادثات", "Messages"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "all" to tr(lang, "الكل", "All"),
                            "unread" to tr(lang, "غير مقروء", "Unread"),
                            "groups" to tr(lang, "المجموعات", "Groups"),
                            "favorites" to tr(lang, "المفضلة", "Favorites")
                        ).forEach { (id, lbl) ->
                            FilterChip(selected = filter == id, onClick = { filter = id }, label = { Text(lbl) })
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list, key = { it.threadKey }) { conv ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.clickable { onOpenThread(conv.threadKey) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatar(
                            name = conv.title,
                            colorHex = conv.avatarColorHex,
                            size = 48.dp,
                            isOnline = conv.isOnline
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(conv.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (conv.isVerified) VerifiedBadge(size = 14.dp)
                                }
                                Text(conv.lastTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = conv.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (conv.unreadCount > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text(conv.unreadCount.toString(), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatThreadView(
    thread: ConversationThread,
    messages: List<MessageItem>,
    lang: AppLang,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onReact: (Int, String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                    }
                    UserAvatar(name = thread.title, colorHex = thread.avatarColorHex, size = 38.dp, isOnline = thread.isOnline)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(thread.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(thread.subtitle, style = MaterialTheme.typography.labelSmall, color = if (thread.isOnline) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("شكراً لك على الشرح! 👏", "هل يمكننا المراجعة معاً؟ 📚", "ممتاز 🚀").forEach { quick ->
                            AssistChip(onClick = { onSend(quick) }, label = { Text(quick) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text(tr(lang, "اكتب رسالة...", "Type a message...")) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        )
                        FilledIconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSend(draft)
                                    draft = ""
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = tr(lang, "إرسال", "Send"))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (!msg.isMe) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier
                            .widthIn(max = 290.dp)
                            .clickable { onReact(msg.id, "❤️") }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            if (!msg.isMe && thread.isGroup) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = SkyBlue, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = msg.content,
                                color = if (msg.isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = msg.timeLabel,
                                color = if (msg.isMe) Color.White.copy(0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    if (msg.reactions.isNotEmpty()) {
                        Text(msg.reactions.joinToString(" "), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp))
                    }
                }
            }
        }
    }
}
