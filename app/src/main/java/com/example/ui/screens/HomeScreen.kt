package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.YouLearnUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: YouLearnUiState,
    onOpenComposer: () -> Unit,
    onOpenCreateMenu: () -> Unit,
    onSelectStory: (StoryItem) -> Unit,
    onOpenCreateStory: () -> Unit,
    onClaimDailyCheckIn: () -> Unit,
    onOpenStudyPlan: () -> Unit,
    onOpenExploreWithQuery: (String) -> Unit,
    onSelectFeedMode: (HomeFeedMode) -> Unit,
    onSelectCategory: (String) -> Unit,
    onReactPost: (Int, ReactionKey) -> Unit,
    onVotePoll: (Int, String) -> Unit,
    onAddComment: (Int, String) -> Unit,
    onToggleSavePost: (Int) -> Unit,
    onToggleFollowAuthor: (String) -> Unit,
    onToggleTeacherFollow: (Int) -> Unit,
    onToggleReelLike: (Int) -> Unit,
    onToggleReelSave: (Int) -> Unit,
    onHidePost: (Int) -> Unit,
    onSharePost: (Int) -> Unit,
    onOpenQuiz: (Int) -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (TabId) -> Unit,
    onOpenMore: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToast: (String) -> Unit
) {
    val lang = state.lang
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val filteredPosts = remember(state.posts, state.trendingPosts, state.latestPosts, state.feedMode, state.selectedCategory, state.hiddenPostIds) {
        val base = when (state.feedMode) {
            HomeFeedMode.TRENDING -> state.trendingPosts.ifEmpty { state.posts.sortedByDescending { it.viewsCount } }
            HomeFeedMode.LATEST -> state.latestPosts.ifEmpty { state.posts }
            HomeFeedMode.FOLLOWING -> state.posts.filter { it.isFollowingAuthor }
            else -> state.posts
        }
        val byCat = if (state.selectedCategory == "الكل") base else base.filter { it.category == state.selectedCategory }
        byCat.filterNot { it.id in state.hiddenPostIds }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeScreenshotTopBar(
                user = state.currentUser,
                unreadNotificationsCount = state.unreadNotificationsCount,
                unreadMessagesCount = state.unreadMessagesCount,
                onScrollToTop = {
                    scope.launch { listState.animateScrollToItem(0) }
                },
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 12.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.isOffline) {
                        item(key = "home_offline_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmberGold.copy(alpha = 0.16f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WifiOff,
                                        contentDescription = "دون اتصال",
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "وضع عدم الاتصال — يتم عرض آخر بيانات محفوظة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF92400E),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // 1. Composer Card (Screenshot 2)
                    item(key = "home_composer_card") {
                        HomeComposerWhiteCard(
                            onOpenComposer = onOpenComposer,
                            onOpenMedia = onOpenCreateMenu
                        )
                    }

                    // 2. Stories Card (Screenshot 2)
                    item(key = "home_stories_card") {
                        StoriesSectionCard(
                            stories = state.stories,
                            onOpenCreateStory = onOpenCreateStory,
                            onSelectStory = onSelectStory
                        )
                    }

                    // 3. Educational Shorts Card (Screenshot 2)
                    item(key = "home_shorts_card") {
                        ShortsSectionCard(
                            reels = state.reels,
                            onOpenReels = { onNavigate(TabId.REELS) },
                            onOpenCreate = onOpenCreateMenu,
                            onToggleLike = onToggleReelLike,
                            onToggleSave = onToggleReelSave,
                            onShare = { onToast("تم تجهيز رابط الفيديو للمشاركة") }
                        )
                    }

                    // 4. Trending Highlights Card (Screenshot 3)
                    item(key = "home_trending_card") {
                        HighlightsSectionCard(
                            title = "الأكثر انتشاراً",
                            subtitle = "أعلى الفيديوهات والمنشورات مشاهدةً وتفاعلاً",
                            icon = Icons.Outlined.TrendingUp,
                            iconBg = Color(0xFFFFF7ED),
                            iconTint = OrangeChallenge,
                            posts = state.trendingPosts.ifEmpty { state.posts.sortedByDescending { it.viewsCount } },
                            isTrending = true,
                            onSeeAll = {
                                onSelectFeedMode(HomeFeedMode.TRENDING)
                                scope.launch { listState.animateScrollToItem(8) }
                            }
                        )
                    }

                    // 5. Latest Posts Highlights Card (Screenshot 3)
                    item(key = "home_latest_card") {
                        HighlightsSectionCard(
                            title = "أحدث المنشورات",
                            subtitle = "أجدد الدروس والفيديوهات المنشورة الآن",
                            icon = Icons.Rounded.AutoAwesome,
                            iconBg = Color(0xFFF5F3FF),
                            iconTint = VioletPurple,
                            posts = state.latestPosts.ifEmpty { state.posts },
                            isTrending = false,
                            onSeeAll = {
                                onSelectFeedMode(HomeFeedMode.LATEST)
                                scope.launch { listState.animateScrollToItem(8) }
                            }
                        )
                    }

                    // 6. Curricula & YouTube Teachers Card (Screenshot 3)
                    item(key = "home_curricula_teachers_card") {
                        CurriculaAndTeachersCard(
                            stages = state.eduStages,
                            teachers = state.eduTeachers,
                            teachersCount = if (state.eduTeachersCount > 0) state.eduTeachersCount else state.eduTeachers.size,
                            videosCount = if (state.eduVideosCount > 0) state.eduVideosCount else state.eduVideos.size,
                            shortsCount = state.eduShortsCount,
                            onExploreAll = { onNavigate(TabId.EXPLORE) },
                            onOpenStage = onOpenExploreWithQuery,
                            onOpenTeacher = onOpenExploreWithQuery,
                            onToggleTeacherFollow = onToggleTeacherFollow
                        )
                    }

                    // 7. White Daily Learning Streak Card (Screenshot 1)
                    item(key = "home_daily_streak_card") {
                        DailyStreakWhiteCard(
                            streakDays = state.streakDays,
                            longestStreak = state.longestStreak,
                            checkedInToday = state.checkedInToday,
                            onClaimCheckIn = onClaimDailyCheckIn
                        )
                    }

                    // 8. Live Classes & Reviews Schedule Card (Screenshot 1)
                    item(key = "home_live_classes_card") {
                        LiveClassesCard(
                            liveClassesCount = state.liveClassesCount,
                            onScheduleClick = onOpenCreateMenu
                        )
                    }

                    // 9. Feed Filter Card (Screenshot 1 & 4)
                    item(key = "home_feed_filter_card") {
                        HomeFeedFilterCard(
                            activeMode = state.feedMode,
                            selectedCategory = state.selectedCategory,
                            onSelectMode = onSelectFeedMode,
                            onSelectCategory = onSelectCategory,
                            onRefresh = onRefresh
                        )
                    }

                    // 10. Posts Feed (Screenshot 4)
                    if (state.isLoadingFeed && filteredPosts.isEmpty()) {
                        item(key = "home_loading_feed") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = YLBlue)
                            }
                        }
                    } else if (filteredPosts.isEmpty()) {
                        item(key = "home_empty_feed") {
                            EmptyStateCard(
                                icon = Icons.Outlined.Feed,
                                title = "لا توجد منشورات مطابقة",
                                subtitle = "جرّب تغيير التصنيف أو متابعة المزيد من المدرسين.",
                                actionText = "عرض الكل",
                                onAction = {
                                    onSelectFeedMode(HomeFeedMode.FOR_YOU)
                                    onSelectCategory("الكل")
                                }
                            )
                        }
                    } else {
                        items(
                            items = filteredPosts,
                            key = { "home_post_${it.id}" }
                        ) { post ->
                            PostCard(
                                post = post,
                                lang = lang,
                                onReact = { rk -> onReactPost(post.id, rk) },
                                onVotePoll = { optId -> onVotePoll(post.id, optId) },
                                onAddComment = { txt -> onAddComment(post.id, txt) },
                                onToggleSave = { onToggleSavePost(post.id) },
                                onToggleFollow = { onToggleFollowAuthor(post.authorUid) },
                                onShare = { onSharePost(post.id) },
                                onOpenQuiz = onOpenQuiz,
                                onClickHashtag = onOpenExploreWithQuery,
                                onHide = { onHidePost(post.id) },
                                onCopyLink = { onToast("تم نسخ الرابط") }
                            )
                        }
                    }
                }
            }

            // Floating bright blue rounded-square AI button anchored bottom-left (End in RTL)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .size(52.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = YLBlue.copy(alpha = 0.4f),
                        spotColor = YLBlue.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
                        )
                    )
                    .border(2.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .testTag("home_floating_ai_button")
                    .clickable { onNavigate(TabId.AI) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "مساعد الذكاء الاصطناعي",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeScreenshotTopBar(
    user: UserProfile,
    unreadNotificationsCount: Int,
    unreadMessagesCount: Int,
    onScrollToTop: () -> Unit,
    onNavigate: (TabId) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Start (Right in RTL): Circular YouLearn logo + "YouLearn" text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("top_logo_button")
                        .clickable(onClick = onScrollToTop)
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                ) {
                    YouLearnCircularLogo(size = 30.dp)
                    Text(
                        text = "YouLearn",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                // Middle scrollable row of 8 compact icon tiles (exact screenshot order, right → left)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TopIconTile(
                        icon = Icons.Rounded.Search,
                        desc = "البحث",
                        testTag = "top_search_button",
                        onClick = { onNavigate(TabId.EXPLORE) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.MenuBook,
                        desc = "المكتبة",
                        testTag = "top_library_button",
                        onClick = { onNavigate(TabId.LIBRARY) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.School,
                        desc = "المدرسون",
                        testTag = "top_edu_button",
                        onClick = { onNavigate(TabId.EDU_TEACHERS) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.EventAvailable,
                        desc = "خطة الدراسة",
                        testTag = "top_study_button",
                        onClick = { onNavigate(TabId.STUDY_PLAN) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.EmojiEvents,
                        desc = "الاختبارات",
                        testTag = "top_quizzes_button",
                        onClick = { onNavigate(TabId.QUIZZES) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.Groups,
                        desc = "المجتمعات",
                        testTag = "top_communities_button",
                        highlighted = true,
                        onClick = { onNavigate(TabId.COMMUNITIES) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        desc = "الرسائل",
                        testTag = "top_messages_button",
                        dotColor = if (unreadMessagesCount > 0) YLBlue else null,
                        onClick = { onNavigate(TabId.MESSAGES) }
                    )
                    TopIconTile(
                        icon = Icons.Outlined.Notifications,
                        desc = "الإشعارات",
                        testTag = "top_notifications_button",
                        dotColor = if (unreadNotificationsCount > 0) RoseError else null,
                        onClick = { onNavigate(TabId.NOTIFICATIONS) }
                    )
                }

                // End (Leftmost in RTL): Avatar / YouLearn logo
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .testTag("top_profile_avatar")
                        .clickable { onNavigate(TabId.PROFILE) }
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!user.isGuest && user.avatarUrl.isNotBlank()) {
                        UserAvatar(
                            name = user.displayName,
                            colorHex = user.avatarColorHex,
                            avatarUrl = user.avatarUrl,
                            size = 30.dp
                        )
                    } else {
                        YouLearnCircularLogo(size = 30.dp)
                    }
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TopIconTile(
    icon: ImageVector,
    desc: String,
    testTag: String,
    highlighted: Boolean = false,
    dotColor: Color? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) YLBlueSoft else Color(0xFFF3F4F6))
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (highlighted) YLBlueDark else Color(0xFF334155),
            modifier = Modifier.size(18.dp)
        )
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun HomeComposerWhiteCard(
    onOpenComposer: () -> Unit,
    onOpenMedia: () -> Unit
) {
    HomeWhiteCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YouLearnCircularLogo(size = 34.dp)
            Text(
                text = "YouLearn",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF3F4F6),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .testTag("home_composer_box")
                    .clickable(onClick = onOpenComposer)
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "شارك درسًا، ملخصًا، أو سؤالًا علميًا...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0FDF4))
                    .border(1.dp, Color(0xFFDCFCE7), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenMedia),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = "إضافة صورة",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F9FF))
                    .border(1.dp, Color(0xFFE0F2FE), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenMedia),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Videocam,
                    contentDescription = "إضافة فيديو",
                    tint = YLBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeFeedFilterCard(
    activeMode: HomeFeedMode,
    selectedCategory: String,
    onSelectMode: (HomeFeedMode) -> Unit,
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit
) {
    var categoryExpanded by remember { mutableStateOf(false) }

    HomeWhiteCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                HomeFeedMode.FOR_YOU to "مقترح لك",
                HomeFeedMode.TRENDING to "الأكثر انتشاراً",
                HomeFeedMode.LATEST to "أحدث المنشورات",
                HomeFeedMode.FOLLOWING to "المتابعون"
            ).forEach { (mode, label) ->
                val selected = activeMode == mode
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) YLBlue else Color(0xFFF1F5F9),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectMode(mode) }
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .widthIn(min = 120.dp)
                        .heightIn(min = 44.dp)
                        .clickable { categoryExpanded = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedCategory,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "اختر التصنيف",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    NUVYRA_CATEGORIES.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                onSelectCategory(cat)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .testTag("home_feed_refresh_button")
                    .clickable(onClick = onRefresh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "تحديث المنشورات",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
