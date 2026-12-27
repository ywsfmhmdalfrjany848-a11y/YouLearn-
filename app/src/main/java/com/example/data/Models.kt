package com.example.data

import androidx.annotation.DrawableRes

enum class AppLang { AR, EN }

fun tr(lang: AppLang, ar: String, en: String): String = if (lang == AppLang.EN) en else ar

enum class PersonalityMode(val labelAr: String, val labelEn: String) {
    SOCIAL("الوضع الاجتماعي", "Social Mode"),
    CALM("الوضع الهادئ", "Calm Mode"),
    EDUCATIONAL("الوضع التعليمي", "Educational Mode")
}

enum class TabId {
    HOME,
    EXPLORE,
    STUDY_PLAN,
    QUIZZES,
    REELS,
    LIBRARY,
    COMMUNITIES,
    MESSAGES,
    NOTIFICATIONS,
    WALLET,
    AI,
    PROFILE,
    SETTINGS,
    PRIVACY,
    EDU_TEACHERS
}

enum class HomeFeedMode(val labelAr: String, val labelEn: String) {
    FOR_YOU("مقترح لك", "For You"),
    FOLLOWING("المتابَعون", "Following"),
    TRENDING("الأكثر انتشارًا", "Trending"),
    LATEST("الأحدث", "Latest"),
    EDUCATIONAL("تعليمي", "Educational"),
    VIDEOS("فيديوهات", "Videos")
}

enum class ReactionKey(val emoji: String, val labelAr: String, val labelEn: String) {
    LIKE("👍", "إعجاب", "Like"),
    LOVE("❤️", "أحببته", "Love"),
    FUNNY("😂", "مضحك", "Funny"),
    WOW("😮", "مبهر", "Wow"),
    INSIGHTFUL("💡", "مفيد", "Insightful")
}

data class UserProfile(
    val uid: String,
    val username: String,
    val displayName: String,
    val email: String = "",
    val bio: String = "",
    val city: String = "القاهرة",
    val website: String = "",
    val avatarColorHex: Long = 0xFF1D4ED8,
    val avatarUrl: String = "",
    val coverUrl: String = "",
    @DrawableRes val avatarRes: Int? = null,
    @DrawableRes val coverRes: Int? = null,
    val isVerified: Boolean = false,
    val accountType: String = "student",
    val badges: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val pointsBalance: Int = 0,
    val hasGoldFrame: Boolean = false,
    val isGuest: Boolean = false,
    val privacyProfile: String = "public",
    val privacyMessages: String = "everyone"
)

data class PollOption(
    val id: String,
    val label: String,
    val votes: Int
)

data class CommentItem(
    val id: Int,
    val postId: Int,
    val authorUid: String,
    val authorName: String,
    val authorUsername: String,
    val authorColorHex: Long,
    val content: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val createdAgo: String = "الآن"
)

data class PostItem(
    val id: Int,
    val authorUid: String,
    val authorName: String,
    val authorUsername: String,
    val authorColorHex: Long,
    val authorAvatarUrl: String = "",
    val authorVerified: Boolean,
    val authorRole: String,
    val postType: String = "educational", // text, image, video, poll, educational, question
    val category: String,
    val content: String,
    @DrawableRes val mediaRes: Int? = null,
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val isVideo: Boolean = false,
    val videoDurationSec: Int = 0,
    val eduYoutubeVideoId: String = "",
    val hashtags: List<String> = emptyList(),
    val pollOptions: List<PollOption> = emptyList(),
    val userPollVote: String? = null,
    val linkedQuizId: Int? = null,
    val linkedQuizTitle: String? = null,
    val viewsCount: Int = 0,
    val reactions: Map<ReactionKey, Int> = emptyMap(),
    val userReaction: ReactionKey? = null,
    val comments: List<CommentItem> = emptyList(),
    val serverCommentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isSaved: Boolean = false,
    val isFollowingAuthor: Boolean = false,
    val createdAgo: String = "منذ قليل",
    val reasonLabel: String = "",
    val isBoosted: Boolean = false
) {
    val totalReactions: Int get() = reactions.values.sum()
    val displayCommentsCount: Int get() = maxOf(comments.size, serverCommentsCount)
}

data class StoryItem(
    val id: Int,
    val authorName: String,
    val authorUsername: String,
    val authorColorHex: Long,
    val authorAvatarUrl: String = "",
    val authorVerified: Boolean,
    val caption: String,
    val sticker: String,
    val bgColorHex: Long,
    @DrawableRes val mediaRes: Int? = null,
    val mediaUrl: String = "",
    val hasViewed: Boolean = false,
    val isLive: Boolean = false,
    val createdAgo: String = "منذ ساعة"
)

data class ReelItem(
    val id: Int,
    val authorName: String,
    val authorUsername: String,
    val authorColorHex: Long,
    val authorAvatarUrl: String = "",
    val isVerified: Boolean,
    val title: String,
    val description: String,
    val category: String,
    @DrawableRes val coverRes: Int = 0,
    val thumbnailUrl: String = "",
    val watchUrl: String = "",
    val audioName: String,
    val hashtags: List<String>,
    val durationSec: Int,
    val viewsCount: Int,
    val likesCount: Int,
    val commentsCount: Int,
    val savesCount: Int,
    val sharesCount: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowing: Boolean = false
)

data class EduStage(
    val id: Int,
    val slug: String,
    val nameAr: String,
    val nameEn: String,
    val description: String,
    val isUniversity: Boolean = false
)

data class EduTeacher(
    val id: Int,
    val name: String,
    val handle: String,
    val subject: String,
    val stageIds: List<Int>,
    val description: String,
    val subscriberCount: Int,
    val videoCount: Int,
    val colorHex: Long,
    val avatarUrl: String = "",
    val bannerUrl: String = "",
    val isFollowing: Boolean = false,
    val isFavorite: Boolean = false,
    val youtubeUrl: String = ""
)

data class EduVideo(
    val id: Int,
    val title: String,
    val teacherName: String,
    val teacherId: Int,
    val subject: String,
    val durationSec: Int,
    val viewsCount: Int,
    @DrawableRes val thumbRes: Int = 0,
    val thumbnailUrl: String = "",
    val watchUrl: String = "",
    val youtubeVideoId: String = "",
    val isShort: Boolean = false
)

data class CommunityItem(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    @DrawableRes val coverRes: Int,
    val privacy: String = "public",
    val membersCount: Int,
    val postsCount: Int,
    val rules: List<String>,
    val isJoined: Boolean = false,
    val isRising: Boolean = false,
    val memberPoints: Int = 0
)

data class LibraryItem(
    val id: Int,
    val title: String,
    val description: String,
    val itemType: String, // summary, book, pdf, notes, mindmap, explanation, reference
    val category: String,
    val subjectLevel: String,
    val authorName: String,
    @DrawableRes val coverRes: Int,
    val pagesCount: Int = 12,
    val downloadsCount: Int = 0,
    val savesCount: Int = 0,
    val isSaved: Boolean = false
)

data class CourseItem(
    val id: Int,
    val title: String,
    val instructor: String,
    val category: String,
    val lessonsCount: Int,
    val durationHours: Int,
    val level: String,
    val progressPct: Int,
    @DrawableRes val coverRes: Int,
    val isEnrolled: Boolean = false
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: String = "medium"
)

data class QuizItem(
    val id: Int,
    val title: String,
    val description: String,
    val subject: String,
    val stage: String,
    val difficulty: String, // easy, medium, hard
    val durationMin: Int,
    val authorName: String,
    val isMine: Boolean = false,
    val questions: List<QuizQuestion>,
    val participantsCount: Int = 0,
    val sharesCount: Int = 0,
    val bestPercentage: Int? = null,
    val attemptsCount: Int = 0
)

data class ContestItem(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val pointsReward: Int,
    val questionPrompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val participantsCount: Int,
    val endsInLabel: String,
    val userSelectedIndex: Int? = null,
    val userSubmitted: Boolean = false
) {
    val isCorrect: Boolean get() = userSubmitted && userSelectedIndex == correctIndex
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val username: String,
    val role: String,
    val points: Int,
    val colorHex: Long,
    val isVerified: Boolean
)

data class MessageItem(
    val id: Int,
    val threadKey: String,
    val senderUid: String,
    val senderName: String,
    val content: String,
    val timeLabel: String,
    val isMe: Boolean,
    val replyPreview: String? = null,
    val reactions: List<String> = emptyList()
)

data class ConversationThread(
    val threadKey: String,
    val title: String,
    val subtitle: String,
    val isGroup: Boolean = false,
    val isFavorite: Boolean = false,
    val isOnline: Boolean = false,
    val unreadCount: Int = 0,
    val avatarColorHex: Long,
    val isVerified: Boolean = false,
    val lastMessage: String,
    val lastTime: String
)

data class NotificationItem(
    val id: Int,
    val category: String, // interaction, comment, follow, message, group, system
    val actorName: String,
    val actorColorHex: Long,
    val message: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val targetTab: TabId? = null
)

data class PointsTransaction(
    val id: Int,
    val isEarn: Boolean,
    val amount: Int,
    val title: String,
    val timeLabel: String
)

// ==================== SMART STUDY PLAN ====================

enum class StudyDayKey(val labelAr: String, val labelEn: String) {
    SAT("السبت", "Sat"),
    SUN("الأحد", "Sun"),
    MON("الإثنين", "Mon"),
    TUE("الثلاثاء", "Tue"),
    WED("الأربعاء", "Wed"),
    THU("الخميس", "Thu"),
    FRI("الجمعة", "Fri")
}

data class StudyTrackOption(
    val slug: String,
    val nameAr: String,
    val description: String
)

data class StudyGradeItem(
    val slug: String,
    val stageNameAr: String,
    val nameAr: String,
    val hasTracks: Boolean = false,
    val tracks: List<StudyTrackOption> = emptyList()
)

data class MindMapBranch(
    val title: String,
    val points: List<String>
)

data class StudyMindMap(
    val root: String,
    val branches: List<MindMapBranch>
)

data class StudyReviewExample(
    val title: String,
    val example: String,
    val explanation: String
)

data class StudyTask(
    val id: Int,
    val gradeSlug: String,
    val trackSlug: String,
    val subjectSlug: String,
    val subjectName: String,
    val unitTitle: String,
    val lessonNumber: Int,
    val lessonTitle: String,
    val description: String,
    val summaryText: String,
    val mindMap: StudyMindMap,
    val reviewPoints: List<String>,
    val reviewExamples: List<StudyReviewExample>,
    val primaryQuiz: List<QuizQuestion>,
    val consolidationQuiz: List<QuizQuestion>,
    val estimatedMinutes: Int,
    val scheduledDay: String,
    val teacherName: String,
    val videoDurationLabel: String,
    val videoWatched: Boolean = false,
    val quizCompleted: Boolean = false,
    val quizScore: Int = 0,
    val quizMaxScore: Int = 0,
    val reviewedSummary: Boolean = false,
    val consolidationCompleted: Boolean = false,
    val consolidationScore: Int = 0,
    val consolidationMaxScore: Int = 0,
    val badgeEarned: String = ""
) {
    val quizPercentage: Int get() = if (quizMaxScore > 0) (quizScore * 100) / quizMaxScore else 0
    val consolidationPercentage: Int get() = if (consolidationMaxScore > 0) (consolidationScore * 100) / consolidationMaxScore else 0
    val isCompleted: Boolean get() = videoWatched && quizCompleted && reviewedSummary && consolidationCompleted
    val completedStationsCount: Int get() = listOf(videoWatched, quizCompleted, reviewedSummary, consolidationCompleted).count { it }
}

data class StudyPlanConfig(
    val gradeSlug: String,
    val gradeName: String,
    val trackSlug: String,
    val trackName: String,
    val selectedSubjects: List<String>,
    val availableDays: List<StudyDayKey>,
    val dailyMinutes: Int
)

// ==================== AI ECOSYSTEM ====================

enum class AiPersonalityId(val label: String, val descAr: String, val descEn: String) {
    PRO("PRO", "إجابات تنفيذية منظمة", "Executive structured answers"),
    TEACHER("TEACHER", "شرح تدريجي بالأمثلة", "Step-by-step teacher style"),
    SIMPLE("SIMPLE", "لغة مبسطة وسريعة", "Clear & simple language"),
    CREATIVE("CREATIVE", "أفكار وزوايا مبتكرة", "Creative ideas & angles"),
    CODER("CODER", "كود نظيف وهندسي", "Clean engineering code"),
    ANALYST("ANALYST", "أرقام واستنتاجات دقيقة", "Data & key takeaways"),
    WRITER("WRITER", "صياغة أدبية وإعلانية", "Polished writing style"),
    RESEARCHER("RESEARCHER", "تعمّق ومراجعة علمية", "Deep research summary")
}

data class AiToolMeta(
    val id: String,
    val title: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val placeholderAr: String,
    val placeholderEn: String,
    val colorHex: Long
)

data class AiMessageItem(
    val id: Int,
    val role: String, // user | assistant
    val content: String,
    val toolId: String,
    val personality: AiPersonalityId,
    val timeLabel: String
)

val NUVYRA_CATEGORIES = listOf(
    "الكل",
    "التعليم المدرسي",
    "الرياضيات",
    "العلوم",
    "اللغات",
    "البرمجة",
    "الذكاء الاصطناعي",
    "التاريخ",
    "الأدب",
    "الثقافة العامة",
    "المهارات",
    "التعليم الجامعي",
    "النصائح الدراسية"
)
