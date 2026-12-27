package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun NotificationsScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onMarkRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit,
    onDelete: (Int) -> Unit,
    onOpenTarget: (TabId) -> Unit
) {
    val lang = state.lang
    var filter by remember { mutableStateOf("all") }

    val list = state.notifications.filter { n ->
        when (filter) {
            "unread" -> !n.isRead
            "all" -> true
            else -> n.category == filter
        }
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
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                        }
                        Text(
                            text = tr(lang, "الإشعارات", "Notifications"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onMarkAllRead) {
                            Text(tr(lang, "قراءة الكل", "Read All"))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "all" to tr(lang, "الكل", "All"),
                            "unread" to tr(lang, "غير مقروء", "Unread"),
                            "interaction" to tr(lang, "التفاعلات", "Reactions"),
                            "message" to tr(lang, "الرسائل", "Messages"),
                            "group" to tr(lang, "المجموعات", "Groups")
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
            if (list.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.NotificationsNone,
                        title = tr(lang, "لا توجد إشعارات", "No notifications"),
                        subtitle = tr(lang, "أنت مطّلع على كل جديد في YouLearn!", "You're all caught up!")
                    )
                }
            } else {
                items(list, key = { it.id }) { n ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (n.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, if (n.isRead) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary.copy(0.35f)),
                        modifier = Modifier.clickable {
                            onMarkRead(n.id)
                            n.targetTab?.let(onOpenTarget)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(name = n.actorName, colorHex = n.actorColorHex, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.actorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(n.message, style = MaterialTheme.typography.bodySmall)
                                Text(n.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!n.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            IconButton(onClick = { onDelete(n.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = tr(lang, "حذف", "Delete"), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
