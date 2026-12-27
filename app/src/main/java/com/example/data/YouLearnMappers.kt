package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure JSON -> domain model mappers matching the exact schemas served by https://you-learn.ai.studio.
 */
object YouLearnMappers {

    private val paletteHexes = listOf(
        0xFF1877F2L, 0xFF059669L, 0xFF7C3AEDL, 0xFFEA580CL, 0xFF0EA5E9L, 0xFFD4AF37L, 0xFFDC2626L
    )

    fun parseColorHex(raw: String?, fallbackSeed: String = ""): Long {
        val clean = raw?.trim().orEmpty()
        if (clean.startsWith("#") && (clean.length == 7 || clean.length == 9)) {
            val parsed = runCatching {
                val hex = clean.removePrefix("#")
                val value = hex.toLong(16)
                if (hex.length == 6) 0xFF000000L or value else value
            }.getOrNull()
            if (parsed != null) return parsed
        }
        val idx = kotlin.math.abs(fallbackSeed.hashCode()) % paletteHexes.size
        return paletteHexes[idx]
    }

    fun parseUser(obj: JSONObject?): UserProfile? {
        if (obj == null) return null
        val uid = obj.optString("uid").ifBlank { obj.optString("id") }
        if (uid.isBlank()) return null
        val badges = parseStringList(obj.optJSONArray("badges"))
        val interests = parseStringList(obj.optJSONArray("interests"))
        return UserProfile(
            uid = uid,
            username = obj.optString("username", "student"),
            displayName = obj.optString("displayName").ifBlank { obj.optString("fullName", "طالب YouLearn") },
            email = obj.optString("email", ""),
            bio = obj.optString("bio", ""),
            city = obj.optString("city", ""),
            website = obj.optString("website", ""),
            avatarColorHex = parseColorHex(obj.optString("avatarColor"), uid),
            avatarUrl = YouLearnApiClient.resolveMediaUrl(obj.optString("avatarUrl")),
            coverUrl = YouLearnApiClient.resolveMediaUrl(obj.optString("coverUrl")),
            isVerified = obj.optBoolean("isVerified", false),
            accountType = obj.optString("accountType", "student"),
            badges = badges,
            interests = interests,
            followersCount = obj.optInt("followersCount", 0),
            followingCount = obj.optInt("followingCount", 0),
            pointsBalance = obj.optInt("pointsBalance", obj.optInt("points", 0)),
            hasGoldFrame = obj.optBoolean("hasGoldFrame", false),
            isGuest = false
        )
    }

    fun parsePosts(rawJson: String): List<PostItem> = runCatching {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("posts") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val author = p.optJSONObject("author")
                val authorUid = p.optString("authorUid").ifBlank { author?.optString("uid").orEmpty() }
                val authorName = author?.optString("displayName").orEmpty().ifBlank { "عضو YouLearn" }
                val reactionsObj = p.optJSONObject("reactionsSummary")
                val reactions = buildMap {
                    ReactionKey.entries.forEach { rk ->
                        val count = reactionsObj?.optInt(rk.name.lowercase(), 0) ?: 0
                        if (count > 0) put(rk, count)
                    }
                }
                val userReactStr = p.optString("userReaction").uppercase()
                val userReaction = ReactionKey.entries.find { it.name == userReactStr }
                val mediaUrlsArr = p.optJSONArray("mediaUrls")
                val thumb = YouLearnApiClient.resolveMediaUrl(
                    p.optString("thumbnailUrl").ifBlank {
                        if (mediaUrlsArr != null && mediaUrlsArr.length() > 0) mediaUrlsArr.optString(0) else ""
                    }
                )
                val mediaUrl = YouLearnApiClient.resolveMediaUrl(p.optString("mediaUrl"))
                val ytId = p.optString("eduYoutubeVideoId")
                val pollArr = p.optJSONArray("pollOptions")
                val pollOpts = buildList {
                    if (pollArr != null) {
                        for (j in 0 until pollArr.length()) {
                            val opt = pollArr.optJSONObject(j) ?: continue
                            add(
                                PollOption(
                                    id = opt.optString("id", "opt_$j"),
                                    label = opt.optString("label").ifBlank { opt.optString("text") },
                                    votes = opt.optInt("votes", 0)
                                )
                            )
                        }
                    }
                }
                val quizSummary = p.optJSONObject("quizSummary")
                add(
                    PostItem(
                        id = p.optInt("id"),
                        authorUid = authorUid,
                        authorName = authorName,
                        authorUsername = author?.optString("username").orEmpty(),
                        authorColorHex = parseColorHex(author?.optString("avatarColor"), authorName),
                        authorAvatarUrl = YouLearnApiClient.resolveMediaUrl(author?.optString("avatarUrl")),
                        authorVerified = author?.optBoolean("isVerified", false) ?: false,
                        authorRole = when (author?.optString("accountType")) {
                            "teacher" -> "مدرس"
                            "creator" -> "صانع محتوى"
                            "official" -> "حساب رسمي"
                            else -> "طالب"
                        },
                        postType = p.optString("postType", "educational"),
                        category = p.optString("category", "التعليم المدرسي"),
                        content = p.optString("content", ""),
                        mediaUrl = mediaUrl,
                        thumbnailUrl = thumb,
                        isVideo = p.optString("mediaType") == "video" || p.optString("postType") == "video" || ytId.isNotBlank(),
                        videoDurationSec = p.optInt("durationSec", 0),
                        eduYoutubeVideoId = ytId,
                        hashtags = parseStringList(p.optJSONArray("hashtags")),
                        pollOptions = pollOpts,
                        userPollVote = p.optString("userPollVote").takeIf { it.isNotBlank() && it != "null" },
                        linkedQuizId = p.optInt("quizId", 0).takeIf { it > 0 },
                        linkedQuizTitle = quizSummary?.optString("title")?.takeIf { it.isNotBlank() },
                        viewsCount = p.optInt("viewsCount", 0),
                        reactions = reactions,
                        userReaction = userReaction,
                        serverCommentsCount = p.optInt("commentsCount", 0),
                        sharesCount = p.optInt("sharesCount", 0),
                        isSaved = p.optBoolean("isSaved", false),
                        isFollowingAuthor = p.optBoolean("isFollowingAuthor", false),
                        createdAgo = formatRelativeTime(p.optString("createdAt")),
                        reasonLabel = p.optString("reasonLabel", "")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    data class HighlightsParsed(
        val trending: List<PostItem>,
        val latest: List<PostItem>
    )

    fun parseHighlights(rawJson: String): HighlightsParsed = runCatching {
        val root = JSONObject(rawJson)
        val tArr = root.optJSONArray("trending") ?: JSONArray()
        val lArr = root.optJSONArray("latest") ?: JSONArray()
        HighlightsParsed(
            trending = parsePosts(JSONObject().put("posts", tArr).toString()),
            latest = parsePosts(JSONObject().put("posts", lArr).toString())
        )
    }.getOrElse { HighlightsParsed(emptyList(), emptyList()) }

    fun parseStories(rawJson: String): List<StoryItem> = runCatching {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("stories") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val author = s.optJSONObject("author")
                val name = author?.optString("displayName").orEmpty()
                    .ifBlank { s.optString("authorName", "عضو YouLearn") }
                add(
                    StoryItem(
                        id = s.optInt("id"),
                        authorName = name,
                        authorUsername = author?.optString("username").orEmpty().ifBlank { s.optString("authorUsername") },
                        authorColorHex = parseColorHex(author?.optString("avatarColor"), name),
                        authorAvatarUrl = YouLearnApiClient.resolveMediaUrl(author?.optString("avatarUrl").orEmpty().ifBlank { s.optString("authorAvatarUrl") }),
                        authorVerified = author?.optBoolean("isVerified", false) ?: false,
                        caption = s.optString("caption", ""),
                        sticker = s.optString("sticker", "✨ قصة"),
                        bgColorHex = parseColorHex(s.optString("bgColor"), name),
                        mediaUrl = YouLearnApiClient.resolveMediaUrl(s.optString("mediaUrl")),
                        hasViewed = s.optBoolean("hasViewed", false),
                        isLive = s.optBoolean("isLive", false),
                        createdAgo = formatRelativeTime(s.optString("createdAt"))
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    data class EduHomeParsed(
        val stages: List<EduStage>,
        val teachers: List<EduTeacher>,
        val videos: List<EduVideo>,
        val teachersCount: Int,
        val videosCount: Int,
        val shortsCount: Int
    )

    fun parseEduHome(rawJson: String): EduHomeParsed = runCatching {
        val root = JSONObject(rawJson)
        val stagesArr = root.optJSONObject("taxonomy")?.optJSONArray("stages")
        val stages = buildList {
            if (stagesArr != null) {
                for (i in 0 until stagesArr.length()) {
                    val s = stagesArr.optJSONObject(i) ?: continue
                    val slug = s.optString("slug")
                    add(
                        EduStage(
                            id = s.optInt("id"),
                            slug = slug,
                            nameAr = s.optString("nameAr").replace("المرحلة ", ""),
                            nameEn = s.optString("nameEn"),
                            description = s.optString("description"),
                            isUniversity = s.optString("kind") == "university" || slug == "university"
                        )
                    )
                }
            }
        }

        val teachersMap = linkedMapOf<Int, EduTeacher>()
        listOf("popularTeachers", "newTeachers", "suggestedChannels").forEach { key ->
            root.optJSONArray(key)?.let { arr ->
                for (i in 0 until arr.length()) {
                    parseTeacherObject(arr.optJSONObject(i))?.let { t ->
                        teachersMap.putIfAbsent(t.id, t)
                    }
                }
            }
        }

        val videosMap = linkedMapOf<Int, EduVideo>()
        listOf("latestVideos", "mostViewedVideos", "latestShorts").forEach { key ->
            root.optJSONArray(key)?.let { arr ->
                for (i in 0 until arr.length()) {
                    parseEduVideoObject(arr.optJSONObject(i))?.let { v ->
                        videosMap.putIfAbsent(v.id, v)
                    }
                }
            }
        }

        val counts = root.optJSONObject("counts")
        EduHomeParsed(
            stages = stages,
            teachers = teachersMap.values.toList(),
            videos = videosMap.values.toList(),
            teachersCount = counts?.optInt("teachersCount", teachersMap.size) ?: teachersMap.size,
            videosCount = counts?.optInt("videosCount", videosMap.size) ?: videosMap.size,
            shortsCount = counts?.optInt("shortsCount", 0) ?: 0
        )
    }.getOrElse {
        EduHomeParsed(emptyList(), emptyList(), emptyList(), 0, 0, 0)
    }

    fun parseTeachers(rawJson: String): List<EduTeacher> = runCatching {
        val arr = JSONObject(rawJson).optJSONArray("teachers") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                parseTeacherObject(arr.optJSONObject(i))?.let { add(it) }
            }
        }
    }.getOrDefault(emptyList())

    private fun parseTeacherObject(t: JSONObject?): EduTeacher? {
        if (t == null) return null
        val name = t.optString("name").ifBlank { t.optString("channelTitle") }
        if (name.isBlank()) return null
        return EduTeacher(
            id = t.optInt("id"),
            name = name,
            handle = t.optString("handle", ""),
            subject = t.optString("subject").ifBlank {
                t.optString("description").take(36).ifBlank { "محتوى تعليمي" }
            },
            stageIds = parseIntList(t.optJSONArray("stageIds")),
            description = t.optString("description", ""),
            subscriberCount = t.optInt("subscriberCount", t.optInt("followersCount", 0)),
            videoCount = t.optInt("videoCount", 0),
            colorHex = parseColorHex(null, name),
            avatarUrl = YouLearnApiClient.resolveMediaUrl(t.optString("avatarUrl")),
            bannerUrl = YouLearnApiClient.resolveMediaUrl(t.optString("bannerUrl")),
            isFollowing = t.optBoolean("isFollowing", false),
            isFavorite = t.optBoolean("isFavorite", false),
            youtubeUrl = t.optString("channelUrl", "")
        )
    }

    private fun parseEduVideoObject(v: JSONObject?): EduVideo? {
        if (v == null) return null
        val ytId = v.optString("youtubeVideoId")
        val teacherObj = v.optJSONObject("teacher")
        return EduVideo(
            id = v.optInt("id"),
            title = v.optString("title", "درس تعليمي"),
            teacherName = teacherObj?.optString("name").orEmpty().ifBlank { "مدرس YouLearn" },
            teacherId = v.optInt("teacherId", teacherObj?.optInt("id") ?: 0),
            subject = teacherObj?.optString("subject").orEmpty().ifBlank { "التعليم المدرسي" },
            durationSec = v.optInt("durationSec", 0),
            viewsCount = v.optInt("viewCount", 0),
            thumbnailUrl = YouLearnApiClient.resolveMediaUrl(v.optString("thumbnailUrl")),
            watchUrl = v.optString("watchUrl").ifBlank {
                if (ytId.isNotBlank()) "https://www.youtube.com/watch?v=$ytId" else ""
            },
            youtubeVideoId = ytId,
            isShort = v.optBoolean("isShort", false)
        )
    }

    fun parseReels(rawJson: String): List<ReelItem> = runCatching {
        val arr = JSONObject(rawJson).optJSONArray("reels") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                val authorName = r.optString("authorName", "مدرس YouLearn")
                val ytId = r.optString("eduYoutubeVideoId")
                add(
                    ReelItem(
                        id = r.optInt("id"),
                        authorName = authorName,
                        authorUsername = r.optString("authorUsername", ""),
                        authorColorHex = parseColorHex(r.optString("authorColor"), authorName),
                        authorAvatarUrl = YouLearnApiClient.resolveMediaUrl(r.optString("authorAvatarUrl")),
                        isVerified = r.optBoolean("isVerified", false),
                        title = r.optString("title", ""),
                        description = r.optString("description", ""),
                        category = r.optString("category", "تعليم"),
                        thumbnailUrl = YouLearnApiClient.resolveMediaUrl(r.optString("thumbnailUrl")),
                        watchUrl = r.optString("coverUrl").ifBlank {
                            if (ytId.isNotBlank()) "https://www.youtube.com/shorts/$ytId" else ""
                        },
                        audioName = r.optString("audioName", authorName),
                        hashtags = parseStringList(r.optJSONArray("hashtags")),
                        durationSec = r.optInt("durationSec", 0),
                        viewsCount = r.optInt("viewsCount", 0),
                        likesCount = r.optInt("likesCount", 0),
                        commentsCount = r.optInt("commentsCount", 0),
                        savesCount = r.optInt("savesCount", 0),
                        sharesCount = r.optInt("sharesCount", 0),
                        isLiked = r.optBoolean("isLiked", false),
                        isSaved = r.optBoolean("isSaved", false),
                        isFollowing = r.optBoolean("isFollowing", false)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun parseQuizzes(rawJson: String): List<QuizItem> = runCatching {
        val arr = JSONObject(rawJson).optJSONArray("quizzes") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val q = arr.optJSONObject(i) ?: continue
                val author = q.optJSONObject("author")
                val questionsCount = q.optInt("questionsCount", 0)
                add(
                    QuizItem(
                        id = q.optInt("id"),
                        title = q.optString("title", "اختبار"),
                        description = q.optString("description", ""),
                        subject = q.optString("subject", "عام"),
                        stage = q.optString("stage").ifBlank { q.optString("grade", "عام") },
                        difficulty = q.optString("difficulty", "medium"),
                        durationMin = q.optInt("durationMin", 10),
                        authorName = author?.optString("displayName").orEmpty().ifBlank { "YouLearn" },
                        isMine = q.optBoolean("isMine", false),
                        questions = emptyList(),
                        participantsCount = q.optInt("participantsCount", 0),
                        sharesCount = q.optInt("sharesCount", 0),
                        bestPercentage = if (q.isNull("userBestPercentage")) null else q.optInt("userBestPercentage"),
                        attemptsCount = q.optInt("userAttemptsCount", questionsCount * 0)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun parseStudyCatalog(rawJson: String): List<StudyGradeItem> = runCatching {
        val arr = JSONObject(rawJson).optJSONArray("grades") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val g = arr.optJSONObject(i) ?: continue
                val tracksArr = g.optJSONArray("tracks")
                val tracks = buildList {
                    if (tracksArr != null) {
                        for (j in 0 until tracksArr.length()) {
                            val tr = tracksArr.optJSONObject(j) ?: continue
                            add(
                                StudyTrackOption(
                                    slug = tr.optString("slug"),
                                    nameAr = tr.optString("nameAr"),
                                    description = tr.optString("description", "")
                                )
                            )
                        }
                    }
                }
                add(
                    StudyGradeItem(
                        slug = g.optString("slug"),
                        stageNameAr = g.optString("stageNameAr"),
                        nameAr = g.optString("nameAr"),
                        hasTracks = g.optBoolean("hasTracks", false),
                        tracks = tracks
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun parseNotifications(rawJson: String): List<NotificationItem> = runCatching {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("notifications") ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val n = arr.optJSONObject(i) ?: continue
                val actor = n.optString("actorName").ifBlank {
                    n.optJSONObject("actor")?.optString("displayName").orEmpty().ifBlank { "YouLearn" }
                }
                val type = n.optString("type", n.optString("category", "system"))
                val target = when {
                    "message" in type -> TabId.MESSAGES
                    "group" in type || "community" in type -> TabId.COMMUNITIES
                    "follow" in type -> TabId.PROFILE
                    else -> TabId.HOME
                }
                add(
                    NotificationItem(
                        id = n.optInt("id"),
                        category = type,
                        actorName = actor,
                        actorColorHex = parseColorHex(null, actor),
                        message = n.optString("message").ifBlank { n.optString("title", "") },
                        timeLabel = formatRelativeTime(n.optString("createdAt")),
                        isRead = n.optBoolean("isRead", false),
                        targetTab = target
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    data class MessagesParsed(
        val conversations: List<ConversationThread>,
        val messages: List<MessageItem>
    )

    fun parseMessages(rawJson: String, myUid: String): MessagesParsed = runCatching {
        val root = JSONObject(rawJson)
        val convArr = root.optJSONArray("conversations") ?: JSONArray()
        val msgArr = root.optJSONArray("messages") ?: JSONArray()
        val convs = buildList {
            for (i in 0 until convArr.length()) {
                val c = convArr.optJSONObject(i) ?: continue
                val title = c.optString("title").ifBlank {
                    c.optJSONObject("peer")?.optString("displayName").orEmpty().ifBlank { "محادثة" }
                }
                add(
                    ConversationThread(
                        threadKey = c.optString("threadKey").ifBlank { c.optString("id") },
                        title = title,
                        subtitle = c.optString("subtitle", ""),
                        isGroup = c.optBoolean("isGroup", false),
                        isFavorite = c.optBoolean("isFavorite", false),
                        isOnline = c.optBoolean("isOnline", false),
                        unreadCount = c.optInt("unreadCount", 0),
                        avatarColorHex = parseColorHex(null, title),
                        isVerified = c.optBoolean("isVerified", false),
                        lastMessage = c.optString("lastMessage", ""),
                        lastTime = formatRelativeTime(c.optString("lastMessageAt").ifBlank { c.optString("updatedAt") })
                    )
                )
            }
        }
        val msgs = buildList {
            for (i in 0 until msgArr.length()) {
                val m = msgArr.optJSONObject(i) ?: continue
                val senderUid = m.optString("senderUid")
                add(
                    MessageItem(
                        id = m.optInt("id"),
                        threadKey = m.optString("threadKey"),
                        senderUid = senderUid,
                        senderName = m.optString("senderName", ""),
                        content = m.optString("content", ""),
                        timeLabel = formatRelativeTime(m.optString("createdAt")),
                        isMe = senderUid.isNotBlank() && senderUid == myUid
                    )
                )
            }
        }
        MessagesParsed(convs, msgs)
    }.getOrElse { MessagesParsed(emptyList(), emptyList()) }

    data class StreakParsed(
        val streakDays: Int,
        val longestStreak: Int,
        val checkedInToday: Boolean
    )

    fun parseStreak(rawJson: String): StreakParsed? = runCatching {
        val root = JSONObject(rawJson)
        val obj = root.optJSONObject("streak") ?: root
        StreakParsed(
            streakDays = obj.optInt("currentStreak", obj.optInt("streakDays", 0)),
            longestStreak = obj.optInt("longestStreak", 0),
            checkedInToday = obj.optBoolean("checkedInToday", false)
        )
    }.getOrNull()

    data class WalletParsed(
        val balance: Int,
        val transactions: List<PointsTransaction>
    )

    fun parseWallet(rawJson: String): WalletParsed? = runCatching {
        val root = JSONObject(rawJson)
        val bal = root.optInt("balance", root.optInt("pointsBalance", 0))
        val txArr = root.optJSONArray("transactions") ?: JSONArray()
        val txs = buildList {
            for (i in 0 until txArr.length()) {
                val t = txArr.optJSONObject(i) ?: continue
                val amt = t.optInt("amount", 0)
                add(
                    PointsTransaction(
                        id = t.optInt("id"),
                        isEarn = amt >= 0,
                        amount = kotlin.math.abs(amt),
                        title = t.optString("title").ifBlank { t.optString("reason", "حركة نقاط") },
                        timeLabel = formatRelativeTime(t.optString("createdAt"))
                    )
                )
            }
        }
        WalletParsed(bal, txs)
    }.getOrNull()

    fun parseTrendingKeywords(rawJson: String): List<String> = runCatching {
        val arr = JSONObject(rawJson).optJSONArray("keywords") ?: return emptyList()
        parseStringList(arr)
    }.getOrDefault(emptyList())

    private fun parseStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val v = arr.optString(i)
                if (v.isNotBlank() && v != "null") add(v)
            }
        }
    }

    private fun parseIntList(arr: JSONArray?): List<Int> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.optInt(i))
            }
        }
    }

    private fun formatRelativeTime(iso: String?): String {
        val clean = iso?.trim().orEmpty()
        if (clean.isEmpty() || clean == "null") return ""
        return runCatching {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(clean.take(19)) ?: return clean.take(10)
            val diffMin = ((System.currentTimeMillis() - parsed.time) / 60_000L).coerceAtLeast(0L)
            when {
                diffMin < 1L -> "الآن"
                diffMin < 60L -> "منذ $diffMin د"
                diffMin < 1440L -> "منذ ${diffMin / 60L} س"
                diffMin < 10080L -> "منذ ${diffMin / 1440L} ي"
                else -> clean.take(10)
            }
        }.getOrDefault(clean.take(10))
    }
}
