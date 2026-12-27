package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Single source of truth connecting the Android app to https://you-learn.ai.studio
 * with persistent session storage and offline JSON caching.
 */
class YouLearnRepository(val cache: YouLearnCacheStore) {

    val token: String? get() = cache.sessionToken

    fun isOnline(): Boolean = cache.isOnline()

    fun loadCachedUser(): UserProfile? = runCatching {
        val raw = cache.savedUserJson ?: return null
        YouLearnMappers.parseUser(JSONObject(raw))
    }.getOrNull()

    fun saveSession(userObj: JSONObject, sessionToken: String?) {
        if (!sessionToken.isNullOrBlank()) {
            cache.sessionToken = sessionToken
        }
        cache.savedUserJson = userObj.toString()
    }

    // ==================== AUTH ====================

    suspend fun restoreSession(): ApiResult<UserProfile> {
        val savedToken = cache.sessionToken ?: return ApiResult.Unauthorized("لا توجد جلسة محفوظة")
        val body = JSONObject().put("sessionToken", savedToken)
        return when (val res = YouLearnApiClient.post("/api/auth/restore", body, savedToken)) {
            is ApiResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                val userObj = obj?.optJSONObject("user")
                val user = YouLearnMappers.parseUser(userObj)
                if (user != null && userObj != null) {
                    saveSession(userObj, obj.optString("sessionToken").ifBlank { savedToken })
                    ApiResult.Success(user)
                } else {
                    ApiResult.Unauthorized("تعذر استرجاع بيانات الحساب")
                }
            }
            is ApiResult.Unauthorized -> {
                cache.clearPrivateSession()
                res
            }
            is ApiResult.Error -> res
        }
    }

    suspend fun syncGoogleFirebaseToken(
        firebaseIdToken: String,
        displayName: String
    ): ApiResult<UserProfile> {
        val body = JSONObject().apply {
            put("displayName", displayName)
            put("rememberMe", true)
        }
        return when (val res = YouLearnApiClient.post("/api/auth/sync", body, firebaseIdToken)) {
            is ApiResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                val userObj = obj?.optJSONObject("user")
                val user = YouLearnMappers.parseUser(userObj)
                if (user != null && userObj != null) {
                    saveSession(userObj, obj.optString("sessionToken").ifBlank { firebaseIdToken })
                    ApiResult.Success(user)
                } else {
                    ApiResult.Error("لم يرجع السيرفر بيانات الحساب.")
                }
            }
            is ApiResult.Unauthorized -> res
            is ApiResult.Error -> res
        }
    }

    suspend fun checkUsername(username: String): Pair<Boolean, String> {
        val enc = GoogleSignInHelper.encodeQuery(username)
        return when (val res = YouLearnApiClient.get("/api/auth/phone/check-username?username=$enc")) {
            is ApiResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                val available = obj?.optBoolean("available", false) ?: false
                val msg = obj?.optString("error").orEmpty()
                available to msg
            }
            is ApiResult.Error -> false to res.message
            is ApiResult.Unauthorized -> false to res.message
        }
    }

    suspend fun registerManual(
        fullName: String,
        username: String,
        accountType: String
    ): ApiResult<UserProfile> {
        val body = JSONObject().apply {
            put("fullName", fullName.trim())
            put("username", username.trim())
            put("accountType", accountType)
            put("rememberMe", true)
        }
        return when (val res = YouLearnApiClient.post("/api/auth/phone/register-manual", body)) {
            is ApiResult.Success -> {
                val obj = runCatching { JSONObject(res.data) }.getOrNull()
                val userObj = obj?.optJSONObject("user")
                val user = YouLearnMappers.parseUser(userObj)
                if (user != null && userObj != null) {
                    saveSession(userObj, obj.optString("sessionToken"))
                    ApiResult.Success(user)
                } else {
                    ApiResult.Error("تعذر إنشاء الحساب اليدوي.")
                }
            }
            is ApiResult.Unauthorized -> res
            is ApiResult.Error -> res
        }
    }

    suspend fun logout() {
        val t = cache.sessionToken
        if (!t.isNullOrBlank()) {
            runCatching { YouLearnApiClient.post("/api/auth/logout", JSONObject(), t) }
        }
        cache.clearPrivateSession()
    }

    // ==================== PUBLIC FEEDS (WITH OFFLINE CACHE) ====================

    suspend fun loadFeed(): ApiResult<List<PostItem>> {
        return fetchAndCache(YouLearnCacheStore.KEY_FEED, "/api/feed", token) {
            YouLearnMappers.parsePosts(it)
        }
    }

    suspend fun loadHighlights(): ApiResult<YouLearnMappers.HighlightsParsed> {
        return fetchAndCache(YouLearnCacheStore.KEY_HIGHLIGHTS, "/api/home/highlights", token) {
            YouLearnMappers.parseHighlights(it)
        }
    }

    suspend fun loadLiveClassesCount(): ApiResult<Int> {
        return fetchAndCache(YouLearnCacheStore.KEY_LIVE_CLASSES, "/api/live-classes", token) { raw ->
            runCatching { JSONObject(raw).optJSONArray("classes")?.length() ?: 0 }.getOrDefault(0)
        }
    }

    suspend fun loadStories(): ApiResult<List<StoryItem>> {
        return fetchAndCache(YouLearnCacheStore.KEY_STORIES, "/api/stories", token) {
            YouLearnMappers.parseStories(it)
        }
    }

    suspend fun loadEduHome(): ApiResult<YouLearnMappers.EduHomeParsed> {
        return fetchAndCache(YouLearnCacheStore.KEY_EDU_HOME, "/api/edu/home", token) {
            YouLearnMappers.parseEduHome(it)
        }
    }

    suspend fun loadEduTeachers(): ApiResult<List<EduTeacher>> {
        return fetchAndCache(YouLearnCacheStore.KEY_EDU_TEACHERS, "/api/edu/teachers", token) {
            YouLearnMappers.parseTeachers(it)
        }
    }

    suspend fun loadReels(): ApiResult<List<ReelItem>> {
        return fetchAndCache(YouLearnCacheStore.KEY_REELS, "/api/reels", token) {
            YouLearnMappers.parseReels(it)
        }
    }

    suspend fun loadQuizzes(): ApiResult<List<QuizItem>> {
        return fetchAndCache(YouLearnCacheStore.KEY_QUIZZES, "/api/quizzes", token) {
            YouLearnMappers.parseQuizzes(it)
        }
    }

    suspend fun loadStudyCatalog(): ApiResult<List<StudyGradeItem>> {
        return fetchAndCache(YouLearnCacheStore.KEY_STUDY_CATALOG, "/api/study-plan/catalog", token) {
            YouLearnMappers.parseStudyCatalog(it)
        }
    }

    suspend fun loadTrendingKeywords(): ApiResult<List<String>> {
        return fetchAndCache(YouLearnCacheStore.KEY_TRENDING, "/api/search/v2/trending", token) {
            YouLearnMappers.parseTrendingKeywords(it)
        }
    }

    suspend fun searchV2(query: String): ApiResult<Pair<List<EduTeacher>, List<EduVideo>>> {
        val enc = GoogleSignInHelper.encodeQuery(query)
        return when (val res = YouLearnApiClient.get("/api/search/v2/results?q=$enc", token)) {
            is ApiResult.Success -> {
                val root = runCatching { JSONObject(res.data) }.getOrNull() ?: JSONObject()
                val channels = YouLearnMappers.parseTeachers(
                    JSONObject().put("teachers", root.optJSONArray("channels") ?: JSONArray()).toString()
                )
                val videosArr = root.optJSONArray("otherChannelsVideos") ?: root.optJSONArray("items") ?: JSONArray()
                val videos = buildList {
                    for (i in 0 until videosArr.length()) {
                        val v = videosArr.optJSONObject(i) ?: continue
                        val ytId = v.optString("youtubeVideoId")
                        add(
                            EduVideo(
                                id = v.optInt("id", i + 1),
                                title = v.optString("title", "درس"),
                                teacherName = v.optJSONObject("teacher")?.optString("name").orEmpty().ifBlank { "YouLearn" },
                                teacherId = v.optInt("teacherId", 0),
                                subject = v.optString("subject", "عام"),
                                durationSec = v.optInt("durationSec", 0),
                                viewsCount = v.optInt("viewCount", 0),
                                thumbnailUrl = YouLearnApiClient.resolveMediaUrl(v.optString("thumbnailUrl")),
                                watchUrl = v.optString("watchUrl").ifBlank {
                                    if (ytId.isNotBlank()) "https://www.youtube.com/watch?v=$ytId" else ""
                                },
                                youtubeVideoId = ytId,
                                isShort = v.optBoolean("isShort", false)
                            )
                        )
                    }
                }
                ApiResult.Success(channels to videos)
            }
            is ApiResult.Unauthorized -> res
            is ApiResult.Error -> res
        }
    }

    // ==================== AUTH-GATED ACCOUNT DATA ====================

    suspend fun loadNotifications(): ApiResult<List<NotificationItem>> {
        val t = token ?: return ApiResult.Unauthorized()
        return fetchAndCache(YouLearnCacheStore.KEY_NOTIFICATIONS, "/api/notifications", t) {
            YouLearnMappers.parseNotifications(it)
        }
    }

    suspend fun loadMessages(myUid: String): ApiResult<YouLearnMappers.MessagesParsed> {
        val t = token ?: return ApiResult.Unauthorized()
        return fetchAndCache(YouLearnCacheStore.KEY_MESSAGES, "/api/messages", t) {
            YouLearnMappers.parseMessages(it, myUid)
        }
    }

    suspend fun loadStreak(): ApiResult<YouLearnMappers.StreakParsed?> {
        val t = token ?: return ApiResult.Unauthorized()
        return fetchAndCache(YouLearnCacheStore.KEY_STREAK, "/api/learning/streak", t) {
            YouLearnMappers.parseStreak(it)
        }
    }

    suspend fun loadWallet(): ApiResult<YouLearnMappers.WalletParsed?> {
        val t = token ?: return ApiResult.Unauthorized()
        return fetchAndCache(YouLearnCacheStore.KEY_WALLET, "/api/wallet", t) {
            YouLearnMappers.parseWallet(it)
        }
    }

    // ==================== REAL MUTATIONS ====================

    suspend fun dailyCheckIn(): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/learning/streak/checkin", JSONObject(), t)
    }

    suspend fun toggleTeacherFollow(teacherId: Int): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/edu/teachers/$teacherId/follow", JSONObject(), t)
    }

    suspend fun toggleUserFollow(authorUid: String): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/users/$authorUid/follow", JSONObject(), t)
    }

    suspend fun reactPost(postId: Int, reaction: ReactionKey): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post(
            "/api/posts/$postId/react",
            JSONObject().put("reaction", reaction.name.lowercase()),
            t
        )
    }

    suspend fun toggleSavePost(postId: Int): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/posts/$postId/save", JSONObject(), t)
    }

    suspend fun addComment(postId: Int, content: String): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post(
            "/api/posts/$postId/comments",
            JSONObject().put("content", content.trim()),
            t
        )
    }

    suspend fun createPost(
        content: String,
        category: String,
        postType: String,
        hashtags: List<String>,
        pollOptions: List<String>
    ): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        val body = JSONObject().apply {
            put("content", content.trim())
            put("category", category)
            put("postType", postType)
            put("hashtags", JSONArray(hashtags))
            if (postType == "poll" && pollOptions.isNotEmpty()) {
                put("pollOptions", JSONArray(pollOptions.map { JSONObject().put("label", it) }))
            }
        }
        return YouLearnApiClient.post("/api/posts", body, t)
    }

    suspend fun markAllNotificationsRead(): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/notifications/read-all", JSONObject(), t)
    }

    suspend fun markNotificationRead(id: Int): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post("/api/notifications/$id/read", JSONObject(), t)
    }

    suspend fun sendMessage(threadKey: String, content: String): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post(
            "/api/messages",
            JSONObject().put("threadKey", threadKey).put("content", content.trim()),
            t
        )
    }

    suspend fun engageReel(reelId: Int, action: String): ApiResult<String> {
        val t = token ?: return ApiResult.Unauthorized()
        return YouLearnApiClient.post(
            "/api/reels/$reelId/engage",
            JSONObject().put("action", action),
            t
        )
    }

    private suspend fun <T> fetchAndCache(
        cacheKey: String,
        path: String,
        authToken: String?,
        parser: (String) -> T
    ): ApiResult<T> {
        return when (val res = YouLearnApiClient.get(path, authToken)) {
            is ApiResult.Success -> {
                cache.putCache(cacheKey, res.data)
                ApiResult.Success(parser(res.data))
            }
            is ApiResult.Unauthorized -> res
            is ApiResult.Error -> {
                val cached = cache.getCache(cacheKey)
                if (cached != null) {
                    ApiResult.Success(parser(cached))
                } else {
                    res
                }
            }
        }
    }
}
