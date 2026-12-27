package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.*

internal val YLBlue = Color(0xFF0EA5E9)
internal val YLBlueDark = Color(0xFF0284C7)
internal val YLBlueSoft = Color(0xFFE0F2FE)

@Composable
internal fun HomeWhiteCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
internal fun StoriesSectionCard(
    stories: List<StoryItem>,
    onOpenCreateStory: () -> Unit,
    onSelectStory: (StoryItem) -> Unit
) {
    var activeFilter by remember { mutableStateOf("all") }
    val filteredStories = remember(stories, activeFilter) {
        when (activeFilter) {
            "new" -> stories.filter { !it.hasViewed }
            "following" -> stories.filter { it.isLive || !it.hasViewed }
            else -> stories
        }
    }

    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "قصص YouLearn",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = YLBlueSoft
                ) {
                    Text(
                        text = filteredStories.size.toString(),
                        color = YLBlueDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("all" to "الكل", "following" to "المتابعون", "new" to "جديدة").forEach { (id, label) ->
                    val selected = activeFilter == id
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) YLBlue else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { activeFilter = id }
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dashed rounded square "+" labeled "قصتي"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .width(72.dp)
                    .testTag("home_add_story_circle")
                    .clickable(onClick = onOpenCreateStory)
            ) {
                Box(
                    modifier = Modifier.size(66.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = Color(0xFFF0F9FF),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0xFF93C5FD),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                            style = Stroke(
                                width = 1.8.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "إضافة قصة",
                        tint = YLBlueDark,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = "قصتي",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            if (filteredStories.isEmpty()) {
                Text(
                    text = "لا توجد قصص نشطة الآن. شارك لحظتك الأولى لتظهر هنا!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .widthIn(max = 220.dp)
                        .padding(horizontal = 6.dp)
                )
            } else {
                filteredStories.forEach { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .width(72.dp)
                            .testTag("home_story_${story.id}")
                            .clickable { onSelectStory(story) }
                    ) {
                        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                            val ringModifier = when {
                                story.isLive -> Modifier.border(2.5.dp, RoseError, RoundedCornerShape(20.dp))
                                story.hasViewed -> Modifier.border(2.dp, Color.Gray.copy(0.35f), RoundedCornerShape(20.dp))
                                else -> Modifier.border(
                                    2.5.dp,
                                    Brush.linearGradient(listOf(YLBlue, VioletPurple)),
                                    RoundedCornerShape(20.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(ringModifier)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(17.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    name = story.authorName,
                                    colorHex = story.authorColorHex,
                                    avatarUrl = story.authorAvatarUrl,
                                    size = 56.dp
                                )
                            }
                            if (story.isLive) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = RoseError,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = story.authorName.split(" ").take(2).joinToString(" "),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ShortsSectionCard(
    reels: List<ReelItem>,
    onOpenReels: () -> Unit,
    onOpenCreate: () -> Unit,
    onToggleLike: (Int) -> Unit,
    onToggleSave: (Int) -> Unit,
    onShare: (String) -> Unit
) {
    var activeFilter by remember { mutableStateOf("recommended") }
    val displayReels = remember(reels, activeFilter) {
        when (activeFilter) {
            "trending" -> reels.sortedByDescending { it.viewsCount }
            "following" -> reels.filter { it.isFollowing }.ifEmpty { reels }
            else -> reels
        }.take(12)
    }

    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(YLBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Movie,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فيديوهات YouLearn التعليمية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "شروحات ومقاطع تعليمية قصيرة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = YLBlueSoft,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenCreate)
            ) {
                Text(
                    text = "+ نشر",
                    color = YLBlueDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = YLBlue,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_shorts_all_button")
                    .clickable(onClick = onOpenReels)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Movie,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "الفيديوهات",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "recommended" to "مقترحة لك",
                "trending" to "رائجة الآن",
                "following" to "المتابعون"
            ).forEach { (id, label) ->
                val selected = activeFilter == id
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) YLBlueSoft else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { activeFilter = id }
                ) {
                    Text(
                        text = label,
                        color = if (selected) YLBlueDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (displayReels.isEmpty()) {
            Text(
                text = "جاري تحميل الفيديوهات التعليمية القصيرة...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 14.dp)
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(displayReels, key = { "home_short_${it.id}" }) { reel ->
                    ShortPreviewCard(
                        reel = reel,
                        onOpen = onOpenReels,
                        onToggleLike = { onToggleLike(reel.id) },
                        onToggleSave = { onToggleSave(reel.id) },
                        onShare = { onShare(reel.watchUrl.ifBlank { reel.title }) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortPreviewCard(
    reel: ReelItem,
    onOpen: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .width(168.dp)
            .height(268.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0F172A))
            .clickable {
                if (reel.watchUrl.isNotBlank()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reel.watchUrl)))
                    }
                } else {
                    onOpen()
                }
            }
    ) {
        if (reel.thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = reel.thumbnailUrl,
                contentDescription = reel.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        // Top-left (End in RTL) play button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.48f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "تشغيل",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        // Left floating action stack (End edge in RTL)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp, top = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ReelOverlayCircleBtn(
                icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (reel.isLiked) RoseError else Color.White,
                desc = "إعجاب",
                onClick = onToggleLike
            )
            ReelOverlayCircleBtn(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = Color.White,
                desc = "تعليق",
                onClick = onOpen
            )
            ReelOverlayCircleBtn(
                icon = Icons.Outlined.Share,
                tint = Color.White,
                desc = "مشاركة",
                onClick = onShare
            )
            ReelOverlayCircleBtn(
                icon = if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = if (reel.isSaved) AmberGold else Color.White,
                desc = "حفظ",
                onClick = onToggleSave
            )
        }

        // Bottom author pill + 2-line white title
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    UserAvatar(
                        name = reel.authorName,
                        colorHex = reel.authorColorHex,
                        avatarUrl = reel.authorAvatarUrl,
                        size = 20.dp
                    )
                    Text(
                        text = reel.authorName,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 88.dp)
                    )
                }
            }
            Text(
                text = reel.title,
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReelOverlayCircleBtn(
    icon: ImageVector,
    tint: Color,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
internal fun HighlightsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    posts: List<PostItem>,
    isTrending: Boolean,
    onSeeAll: () -> Unit
) {
    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onSeeAll)
            ) {
                Text(
                    text = "عرض الكل",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (posts.isEmpty()) {
            Text(
                text = "لا توجد عناصر متاحة حالياً.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(posts.take(8), key = { "${if (isTrending) "trend" else "latest"}_${it.id}" }) { post ->
                    HighlightPostCard(post = post, isTrending = isTrending)
                }
            }
        }
    }
}

@Composable
private fun HighlightPostCard(
    post: PostItem,
    isTrending: Boolean
) {
    val context = LocalContext.current
    val watchUrl = when {
        post.isVideo && post.mediaUrl.isNotBlank() -> post.mediaUrl
        post.eduYoutubeVideoId.isNotBlank() -> "https://www.youtube.com/watch?v=${post.eduYoutubeVideoId}"
        else -> ""
    }
    val thumbUrl = post.thumbnailUrl.ifBlank { if (!post.isVideo) post.mediaUrl else "" }

    Surface(
        modifier = Modifier
            .width(248.dp)
            .clickable(enabled = watchUrl.isNotBlank()) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl)))
                }
            },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .background(Color(0xFF0F172A))
            ) {
                if (thumbUrl.isNotBlank()) {
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = post.content,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(0.18f), Color.Transparent, Color.Black.copy(0.65f))
                            )
                        )
                )

                // Top badge (right in RTL): red "رائج 🔥" or blue time pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isTrending) Color(0xFFEF4444) else YLBlue,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (isTrending) "رائج 🔥" else post.createdAgo.ifBlank { "جديد" },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Centered translucent play circle
                if (post.isVideo || watchUrl.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.88f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "تشغيل",
                            tint = RoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Bottom row: category (right) & views (left)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = post.category.ifBlank { "التعليم المدرسي" },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = formatCompactCount(post.viewsCount),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                    modifier = Modifier.heightIn(min = 36.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        UserAvatar(
                            name = post.authorName,
                            colorHex = post.authorColorHex,
                            avatarUrl = post.authorAvatarUrl,
                            size = 24.dp
                        )
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (post.authorVerified) VerifiedBadge(size = 13.dp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Outlined.FavoriteBorder, null, tint = RoseError, modifier = Modifier.size(13.dp))
                            Text(post.totalReactions.toString(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Outlined.ChatBubbleOutline, null, tint = YLBlue, modifier = Modifier.size(13.dp))
                            Text(post.displayCommentsCount.toString(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CurriculaAndTeachersCard(
    stages: List<EduStage>,
    teachers: List<EduTeacher>,
    teachersCount: Int,
    videosCount: Int,
    shortsCount: Int,
    onExploreAll: () -> Unit,
    onOpenStage: (String) -> Unit,
    onOpenTeacher: (String) -> Unit,
    onToggleTeacherFollow: (Int) -> Unit
) {
    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(YLBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "المناهج ومدرسو YouTube",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$teachersCount مدرس · $videosCount درس · Short $shortsCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            TextButton(
                onClick = onExploreAll,
                modifier = Modifier.testTag("home_edu_see_all")
            ) {
                Text(
                    text = "استكشف الكل",
                    color = YLBlueDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (stages.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            val stageRows = stages.take(4).chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stageRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { stage ->
                            val (icon, tint, bg) = when (stage.slug) {
                                "primary" -> Triple(Icons.Outlined.MenuBook, YLBlueDark, Color(0xFFE0F2FE))
                                "prep" -> Triple(Icons.Outlined.Science, VioletPurple, Color(0xFFF3E8FF))
                                "secondary" -> Triple(Icons.Outlined.School, OrangeChallenge, Color(0xFFFFF7ED))
                                else -> Triple(Icons.Outlined.AccountBalance, Color(0xFFDB2777), Color(0xFFFCE7F3))
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenStage(stage.nameAr) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, stage.nameAr, tint = tint, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = stage.nameAr,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (teachers.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                teachers.take(5).forEach { teacher ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTeacher(teacher.name) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(
                                name = teacher.name,
                                colorHex = teacher.colorHex,
                                avatarUrl = teacher.avatarUrl,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = teacher.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${teacher.subject} · ${formatCompactCount(teacher.subscriberCount)} متابع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onToggleTeacherFollow(teacher.id) },
                                modifier = Modifier.testTag("home_teacher_follow_${teacher.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (teacher.isFollowing) YLBlueSoft else YLBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (teacher.isFollowing) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = if (teacher.isFollowing) "متابَع" else "متابعة",
                                        tint = if (teacher.isFollowing) YLBlueDark else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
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
internal fun DailyStreakWhiteCard(
    streakDays: Int,
    longestStreak: Int,
    checkedInToday: Boolean,
    onClaimCheckIn: () -> Unit
) {
    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(OrangeBright),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = "سلسلة التعلم",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "سلسلة التعلم اليومية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$streakDays يوم متتالي · الأطول $longestStreak",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (checkedInToday) EmeraldDark else YLBlue,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_checkin_button")
                    .clickable(onClick = onClaimCheckIn)
            ) {
                Text(
                    text = if (checkedInToday) "تم التسجيل ✓" else "تسجيل اليوم +20",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 7-day orange/gray horizontal progress segments (matching screenshot 1)
        val activeSegments = maxOf(streakDays, if (longestStreak > 0) minOf(longestStreak, 2) else 0).coerceIn(0, 7)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(7) { idx ->
                val isLit = idx < activeSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isLit) OrangeBright else Color(0xFFE5E7EB))
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StreakRewardRow(title = "تسجيل الحضور اليومي", reward = "+20 نقطة")
            StreakRewardRow(title = "مشاركة منشور أو تعليق مفيد", reward = "+5 إلى +15 نقطة")
            StreakRewardRow(title = "حل اختبار أو تحدٍ تعليمي", reward = "نقاط الخبرة")
        }
    }
}

@Composable
private fun StreakRewardRow(title: String, reward: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = reward,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
internal fun LiveClassesCard(
    liveClassesCount: Int,
    onScheduleClick: () -> Unit
) {
    HomeWhiteCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFDF2F8)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Podcasts,
                    contentDescription = "الحصص المباشرة",
                    tint = RoseError,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "جدول الحصص المباشرة والمراجعات",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "احجز مقعدك وفعّل التذكير بالبث المباشر",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = YLBlue,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_schedule_live_button")
                    .clickable(onClick = onScheduleClick)
            ) {
                Text(
                    text = "+ جدولة حصة",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (liveClassesCount == 0) {
                        "لا توجد حصص مباشرة مجدولة حالياً"
                    } else {
                        "يوجد $liveClassesCount حصص مباشرة قادمة"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "يمكن للمعلمين جدولة حصة مراجعة أو بث تعليمي لإشعار الطلاب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}
