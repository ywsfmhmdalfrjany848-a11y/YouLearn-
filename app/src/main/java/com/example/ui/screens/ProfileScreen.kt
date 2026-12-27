package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun ProfileScreen(
    state: YouLearnUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit
) {
    val lang = state.lang
    val user = state.currentUser
    var tab by remember { mutableStateOf("saved") } // saved | posts | badges
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        var name by remember { mutableStateOf(user.displayName) }
        var bio by remember { mutableStateOf(user.bio) }
        var city by remember { mutableStateOf(user.city) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(tr(lang, "تعديل الملف الشخصي", "Edit Profile")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr(lang, "الاسم الكامل", "Full Name")) }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(tr(lang, "النبذة", "Bio")) }, minLines = 2)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(tr(lang, "المدينة", "City")) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, bio, city)
                    showEditDialog = false
                }) { Text(tr(lang, "حفظ", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(tr(lang, "إلغاء", "Cancel")) }
            }
        )
    }

    val savedPosts = state.posts.filter { it.isSaved }
    val myPosts = state.posts.filter { it.authorUid == user.uid }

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
                    Text(
                        text = tr(lang, "الملف الشخصي", "Profile"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = tr(lang, "الإعدادات", "Settings"))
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
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            if (user.coverUrl.isNotBlank()) {
                                coil.compose.AsyncImage(
                                    model = user.coverUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(user.coverRes ?: R.drawable.studio_banner),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset(y = (-24).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                UserAvatar(
                                    name = user.displayName,
                                    colorHex = user.avatarColorHex,
                                    avatarUrl = user.avatarUrl,
                                    size = 76.dp,
                                    hasGoldFrame = user.hasGoldFrame
                                )
                                OutlinedButton(
                                    onClick = { showEditDialog = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "تعديل", "Edit"))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                if (user.isVerified) VerifiedBadge(size = 18.dp)
                            }
                            Text("@${user.username} · ${user.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(user.bio, style = MaterialTheme.typography.bodyMedium)

                            // Stats Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ProfileStat(formatCompactCount(user.followersCount), tr(lang, "متابِع", "Followers"))
                                ProfileStat(formatCompactCount(user.followingCount), tr(lang, "متابَع", "Following"))
                                ProfileStat(state.completedStudyTasksCount.toString(), tr(lang, "دروس", "Lessons"))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmberGold.copy(0.14f),
                                    onClick = onOpenWallet
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(user.pointsBalance.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309))
                                        Text(tr(lang, "نقطة", "Points"), style = MaterialTheme.typography.labelSmall, color = Color(0xFFB45309))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Badges Strip
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    user.badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary.copy(0.1f)
                        ) {
                            Text(
                                text = "🏅 $badge",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Tabs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tab == "saved", onClick = { tab = "saved" }, label = { Text(tr(lang, "المحفوظات (${savedPosts.size})", "Saved (${savedPosts.size})")) })
                    FilterChip(selected = tab == "posts", onClick = { tab = "posts" }, label = { Text(tr(lang, "منشوراتي (${myPosts.size})", "Posts (${myPosts.size})")) })
                }
            }

            val itemsList = if (tab == "saved") savedPosts else myPosts
            if (itemsList.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = if (tab == "saved") Icons.Outlined.BookmarkBorder else Icons.Outlined.PostAdd,
                        title = if (tab == "saved") tr(lang, "لا توجد منشورات محفوظة", "No saved posts") else tr(lang, "لم تنشر بعد", "No posts yet"),
                        subtitle = if (tab == "saved") tr(lang, "اضغط أيقونة الحفظ على أي درس للرجوع إليه هنا.", "Bookmark any lesson to find it here.") else tr(lang, "شارك أول منشور لك من الصفحة الرئيسية!", "Share your first post from Home!")
                    )
                }
            } else {
                items(itemsList, key = { it.id }) { post ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${post.authorName} · ${post.category}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(post.content, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
