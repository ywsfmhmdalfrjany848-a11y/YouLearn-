package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun CommunitiesScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onOpenCommunity: (Int?) -> Unit,
    onToggleJoin: (Int) -> Unit,
    onCreateCommunity: (String, String, String) -> Unit
) {
    val lang = state.lang
    var section by remember { mutableStateOf("all") } // all | mine | rising
    var showCreateDialog by remember { mutableStateOf(false) }

    val selected = state.communities.find { it.id == state.selectedCommunityId }
    if (selected != null) {
        BackHandler { onOpenCommunity(null) }
        CommunityDetailView(
            group = selected,
            lang = lang,
            onBack = { onOpenCommunity(null) },
            onToggleJoin = { onToggleJoin(selected.id) }
        )
        return
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("التعليم المدرسي") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(tr(lang, "إنشاء مجتمع دراسي جديد", "Create Study Community")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr(lang, "اسم المجموعة", "Group Name")) }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(tr(lang, "وصف الهدف من المجموعة", "Description")) })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("التعليم المدرسي", "الرياضيات", "العلوم", "البرمجة", "الأدب").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onCreateCommunity(name, category, desc)
                        showCreateDialog = false
                    }
                ) { Text(tr(lang, "إنشاء", "Create")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(tr(lang, "إلغاء", "Cancel")) }
            }
        )
    }

    val list = when (section) {
        "mine" -> state.communities.filter { it.isJoined }
        "rising" -> state.communities.filter { it.isRising }
        else -> state.communities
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
                            text = tr(lang, "المجتمعات الدراسية", "Study Communities"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalIconButton(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Filled.Add, contentDescription = tr(lang, "إنشاء", "Create"))
                        }
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = section == "all", onClick = { section = "all" }, label = { Text(tr(lang, "الكل", "All")) })
                        FilterChip(selected = section == "mine", onClick = { section = "mine" }, label = { Text(tr(lang, "مجموعاتي", "My Groups")) })
                        FilterChip(selected = section == "rising", onClick = { section = "rising" }, label = { Text(tr(lang, "النشطة", "Active")) })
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (list.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Groups,
                        title = tr(lang, "لا توجد مجموعات هنا", "No groups here"),
                        subtitle = tr(lang, "انضم لمجتمع تعليمي أو أنشئ مجموعتك الخاصة.", "Join a community or create your own.")
                    )
                }
            } else {
                items(list, key = { it.id }) { group ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.clickable { onOpenCommunity(group.id) }
                    ) {
                        Column {
                            Image(
                                painter = painterResource(group.coverRes),
                                contentDescription = group.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            )
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        group.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (group.isRising) {
                                        Text(
                                            tr(lang, "🔥 متصاعدة", "🔥 Rising"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OrangeChallenge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    group.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${formatCompactCount(group.membersCount)} ${tr(lang, "عضو", "members")} · ${group.postsCount} ${tr(lang, "منشور", "posts")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { onToggleJoin(group.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (group.isJoined) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                            contentColor = if (group.isJoined) MaterialTheme.colorScheme.onSurface else Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(if (group.isJoined) tr(lang, "منضم ✓", "Joined ✓") else tr(lang, "انضمام", "Join"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityDetailView(
    group: CommunityItem,
    lang: AppLang,
    onBack: () -> Unit,
    onToggleJoin: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "رجوع", "Back"))
                    }
                    Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Image(
                    painter = painterResource(group.coverRes),
                    contentDescription = group.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(22.dp))
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(group.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(group.description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${formatCompactCount(group.membersCount)} ${tr(lang, "عضو", "members")} · ${group.postsCount} ${tr(lang, "مشاركة", "posts")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = onToggleJoin,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(if (group.isJoined) tr(lang, "مغادرة المجموعة", "Leave Group") else tr(lang, "انضمام إلى المجموعة", "Join Group"))
                        }
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(tr(lang, "قواعد المجتمع", "Community Rules"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        group.rules.forEachIndexed { idx, rule ->
                            Text("${idx + 1}. $rule", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
