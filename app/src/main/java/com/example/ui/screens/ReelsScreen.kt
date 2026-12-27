package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatDuration
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@Composable
fun ReelsScreen(
    state: YouLearnUiState,
    onToggleLike: (Int) -> Unit,
    onToggleSave: (Int) -> Unit,
    onToggleFollow: (Int) -> Unit,
    onToast: (String) -> Unit
) {
    val lang = state.lang
    val pagerState = rememberPagerState(pageCount = { state.reels.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (state.reels.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoadingFeed) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text(
                        text = "لا توجد فيديوهات متاحة حالياً",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            return@Box
        }

        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val reel = state.reels[page]
            var isPlaying by remember { mutableStateOf(true) }

            val progressAnim by rememberInfiniteTransition(label = "reel_progress").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = reel.durationSec.coerceAtLeast(15) * 250, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "progress"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1628))
                    .clickable { isPlaying = !isPlaying }
            ) {
                if (reel.thumbnailUrl.isNotBlank()) {
                    coil.compose.AsyncImage(
                        model = reel.thumbnailUrl,
                        contentDescription = reel.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (reel.coverRes != 0) {
                    Image(
                        painter = painterResource(reel.coverRes),
                        contentDescription = reel.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.3f),
                                    Color.Black.copy(alpha = 0.88f)
                                )
                            )
                        )
                )

                // Paused indicator
                if (!isPlaying) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = tr(lang, "تشغيل", "Play"),
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // Top Header Overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(lang, "شورتس تعليمية", "Edu Shorts"),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "${reel.category} · ${formatDuration(reel.durationSec)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Bottom Content + Side Actions
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Author & Caption
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserAvatar(
                                name = reel.authorName,
                                colorHex = reel.authorColorHex,
                                size = 40.dp
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = reel.authorName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (reel.isVerified) VerifiedBadge(size = 15.dp)
                                }
                                Text(
                                    text = reel.audioName,
                                    color = Color.White.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (reel.isFollowing) Color.White.copy(0.22f) else RoyalBlue,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onToggleFollow(reel.id) }
                            ) {
                                Text(
                                    text = if (reel.isFollowing) tr(lang, "متابَع", "Following") else tr(lang, "متابعة", "Follow"),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = reel.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = reel.description,
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            reel.hashtags.forEach { tag ->
                                Text(
                                    text = "#$tag",
                                    color = SkyBlueLight,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Playback bar
                        LinearProgressIndicator(
                            progress = { if (isPlaying) progressAnim else 0.4f },
                            color = SkyBlueLight,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }

                    // Side Actions Column
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReelActionBtn(
                            icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            count = formatCompactCount(reel.likesCount),
                            tint = if (reel.isLiked) RoseError else Color.White,
                            contentDesc = tr(lang, "إعجاب", "Like"),
                            onClick = { onToggleLike(reel.id) }
                        )
                        ReelActionBtn(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            count = formatCompactCount(reel.commentsCount),
                            tint = Color.White,
                            contentDesc = tr(lang, "تعليقات", "Comments"),
                            onClick = { onToast(tr(lang, "${reel.commentsCount} تعليق على هذا الفيديو", "${reel.commentsCount} comments")) }
                        )
                        ReelActionBtn(
                            icon = if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            count = formatCompactCount(reel.savesCount),
                            tint = if (reel.isSaved) AmberGold else Color.White,
                            contentDesc = tr(lang, "حفظ", "Save"),
                            onClick = { onToggleSave(reel.id) }
                        )
                        ReelActionBtn(
                            icon = Icons.Outlined.Share,
                            count = formatCompactCount(reel.sharesCount),
                            tint = Color.White,
                            contentDesc = tr(lang, "مشاركة", "Share"),
                            onClick = { onToast(tr(lang, "تم نسخ رابط الفيديو!", "Video link copied!")) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: String,
    tint: Color,
    contentDesc: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.4f))
        ) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(text = count, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
