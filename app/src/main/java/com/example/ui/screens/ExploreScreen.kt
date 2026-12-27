package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun ExploreScreen(
    state: YouLearnUiState,
    onQueryChange: (String) -> Unit,
    onCommitQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onToggleTeacherFollow: (Int) -> Unit,
    onToggleJoinCommunity: (Int) -> Unit,
    onOpenCommunity: (Int) -> Unit,
    onOpenStudyPlan: () -> Unit,
    onToast: (String) -> Unit
) {
    val lang = state.lang
    var activeTab by remember { mutableStateOf("ALL") }
    val tabs = listOf(
        "ALL" to tr(lang, "الكل", "All"),
        "TEACHERS" to tr(lang, "المدرسون", "Teachers"),
        "VIDEOS" to tr(lang, "الدروس", "Lessons"),
        "POSTS" to tr(lang, "المنشورات", "Posts"),
        "GROUPS" to tr(lang, "المجتمعات", "Groups")
    )

    val q = state.searchQuery.trim().lowercase()
    val teachers = state.eduTeachers.filter {
        q.isEmpty() || q in it.name.lowercase() || q in it.subject.lowercase() || q in it.description.lowercase()
    }
    val videos = state.eduVideos.filter {
        q.isEmpty() || q in it.title.lowercase() || q in it.teacherName.lowercase() || q in it.subject.lowercase()
    }
    val posts = state.posts.filter {
        q.isEmpty() || q in it.content.lowercase() || q in it.category.lowercase() || q in it.authorName.lowercase()
    }
    val groups = state.communities.filter {
        q.isEmpty() || q in it.name.lowercase() || q in it.category.lowercase() || q in it.description.lowercase()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr(lang, "البحث الذكي والمناهج", "Smart Search & Curricula"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text(tr(lang, "ابحث عن درس، مدرس، مادة، أو مجتمع...", "Search lessons, teachers, subjects...")) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = tr(lang, "مسح", "Clear"))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_search_input")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        tabs.forEach { (id, lbl) ->
                            FilterChip(
                                selected = activeTab == id,
                                onClick = { activeTab = id },
                                label = { Text(lbl) }
                            )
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Search History Chips
            if (q.isEmpty() && state.searchHistory.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(lang, "عمليات بحث شائعة وأخيرة", "Recent & Popular"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onClearHistory) {
                                Text(tr(lang, "مسح", "Clear"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            state.searchHistory.forEach { item ->
                                AssistChip(
                                    onClick = { onCommitQuery(item) },
                                    label = { Text(item) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(15.dp))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Teachers Section
            if ((activeTab == "ALL" || activeTab == "TEACHERS") && teachers.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = tr(lang, "المدرسون والقنوات التعليمية", "Teachers & Channels"),
                        icon = Icons.Filled.School
                    )
                }
                items(teachers, key = { "t_${it.id}" }) { teacher ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatar(
                                name = teacher.name,
                                colorHex = teacher.colorHex,
                                avatarUrl = teacher.avatarUrl,
                                size = 48.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(teacher.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    VerifiedBadge(size = 15.dp)
                                }
                                Text(
                                    text = "${teacher.subject} · ${formatCompactCount(teacher.subscriberCount)} ${tr(lang, "مشترك", "subs")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = teacher.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onToggleTeacherFollow(teacher.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (teacher.isFollowing) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                    contentColor = if (teacher.isFollowing) MaterialTheme.colorScheme.onSurface else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    if (teacher.isFollowing) tr(lang, "متابَع", "Following") else tr(lang, "متابعة", "Follow"),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Lessons / Videos Section
            if ((activeTab == "ALL" || activeTab == "VIDEOS") && videos.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = tr(lang, "شروحات ودروس مرئية", "Video Lessons"),
                        icon = Icons.Filled.PlayCircle
                    )
                }
                items(videos, key = { "v_${it.id}" }) { video ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.clickable {
                            onOpenStudyPlan()
                            onToast(tr(lang, "تم فتح الدرس داخل خطة الدراسة", "Opened lesson in Study Plan"))
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (video.thumbnailUrl.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = video.thumbnailUrl,
                                        contentDescription = video.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (video.thumbRes != 0) {
                                    Image(
                                        painter = painterResource(video.thumbRes),
                                        contentDescription = video.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Surface(
                                    color = Color.Black.copy(0.75f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = formatDuration(video.durationSec),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${video.teacherName} · ${video.subject}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${formatCompactCount(video.viewsCount)} ${tr(lang, "مشاهدة", "views")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyBlue
                                )
                            }
                        }
                    }
                }
            }

            // Groups Section
            if ((activeTab == "ALL" || activeTab == "GROUPS") && groups.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = tr(lang, "المجتمعات الدراسية", "Study Communities"),
                        icon = Icons.Filled.Groups
                    )
                }
                items(groups, key = { "g_${it.id}" }) { group ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.clickable { onOpenCommunity(group.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(group.coverRes),
                                contentDescription = group.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(group.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${group.category} · ${formatCompactCount(group.membersCount)} ${tr(lang, "عضو", "members")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onToggleJoinCommunity(group.id) }) {
                                Text(
                                    if (group.isJoined) tr(lang, "منضم", "Joined") else tr(lang, "انضمام", "Join"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Matching Posts
            if ((activeTab == "ALL" || activeTab == "POSTS") && posts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = tr(lang, "المنشورات المطابقة", "Matching Posts"),
                        icon = Icons.Filled.Article
                    )
                }
                items(posts, key = { "p_${it.id}" }) { post ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "${post.authorName} · ${post.category}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = post.content,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (teachers.isEmpty() && videos.isEmpty() && posts.isEmpty() && groups.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.SearchOff,
                        title = tr(lang, "لا توجد نتائج مطابقة", "No matching results"),
                        subtitle = tr(lang, "جرّب كلمة بحث أخرى مثل: الفيزياء، النحو، أو البرمجة.", "Try searching for Physics, Grammar, or Coding.")
                    )
                }
            }
        }
    }
}
