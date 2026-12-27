package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val GUEST_USER = UserProfile(
    uid = "",
    username = "guest",
    displayName = "زائر",
    bio = "",
    city = "",
    avatarColorHex = 0xFF1877F2,
    isGuest = true,
    pointsBalance = 0
)

data class YouLearnUiState(
    val activeTab: TabId = TabId.HOME,
    val previousTab: TabId? = null,
    val isDarkMode: Boolean = false,
    val lang: AppLang = AppLang.AR,
    val personalityMode: PersonalityMode = PersonalityMode.EDUCATIONAL,
    val currentUser: UserProfile = GUEST_USER,
    val isSignedIn: Boolean = false,
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val isLoadingFeed: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val showAuthSheet: Boolean = false,
    val showMoreSheet: Boolean = false,
    val toastMessage: String? = null,

    // Feed Customization
    val feedMode: HomeFeedMode = HomeFeedMode.FOR_YOU,
    val selectedCategory: String = "الكل",
    val autoPlayVideos: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val showStoriesBar: Boolean = true,
    val showStudyMiniCard: Boolean = true,
    val showEduShowcase: Boolean = true,

    // Real Server Data (no mock/placeholder records)
    val stories: List<StoryItem> = emptyList(),
    val posts: List<PostItem> = emptyList(),
    val trendingPosts: List<PostItem> = emptyList(),
    val latestPosts: List<PostItem> = emptyList(),
    val hiddenPostIds: Set<Int> = emptySet(),
    val liveClassesCount: Int = 0,
    val reels: List<ReelItem> = emptyList(),
    val eduStages: List<EduStage> = emptyList(),
    val eduTeachers: List<EduTeacher> = emptyList(),
    val eduVideos: List<EduVideo> = emptyList(),
    val eduTeachersCount: Int = 0,
    val eduVideosCount: Int = 0,
    val eduShortsCount: Int = 0,

    // Search
    val searchQuery: String = "",
    val searchHistory: List<String> = emptyList(),
    val trendingKeywords: List<String> = emptyList(),

    // Study Plan
    val studyGrades: List<StudyGradeItem> = emptyList(),
    val studyConfig: StudyPlanConfig = StudyPlanConfig(
        gradeSlug = "",
        gradeName = "اختر صفك الدراسي",
        trackSlug = "all",
        trackName = "عام",
        selectedSubjects = emptyList(),
        availableDays = listOf(StudyDayKey.SAT, StudyDayKey.SUN, StudyDayKey.MON, StudyDayKey.TUE, StudyDayKey.WED, StudyDayKey.THU),
        dailyMinutes = 60
    ),
    val studyTasks: List<StudyTask> = emptyList(),
    val selectedStudyTaskId: Int = 0,
    val openStationNumber: Int? = null,
    val showStudySetupWizard: Boolean = false,

    // Quizzes & Contests
    val quizzes: List<QuizItem> = emptyList(),
    val activeQuizId: Int? = null,
    val contests: List<ContestItem> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),

    // Library & Courses
    val libraryItems: List<LibraryItem> = emptyList(),
    val courses: List<CourseItem> = emptyList(),

    // Communities
    val communities: List<CommunityItem> = emptyList(),
    val selectedCommunityId: Int? = null,

    // Messaging
    val conversations: List<ConversationThread> = emptyList(),
    val messages: List<MessageItem> = emptyList(),
    val activeThreadKey: String? = null,

    // Notifications
    val notifications: List<NotificationItem> = emptyList(),

    // Points & Streak
    val streakDays: Int = 0,
    val longestStreak: Int = 0,
    val checkedInToday: Boolean = false,
    val transactions: List<PointsTransaction> = emptyList(),

    // AI Assistant
    val aiTools: List<AiToolMeta> = emptyList(),
    val selectedAiToolId: String = "ai_chat",
    val selectedAiPersonality: AiPersonalityId = AiPersonalityId.TEACHER,
    val aiMessages: List<AiMessageItem> = emptyList()
) {
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
    val unreadMessagesCount: Int get() = conversations.sumOf { it.unreadCount }
    val activeStudyTask: StudyTask? get() = studyTasks.find { it.id == selectedStudyTaskId } ?: studyTasks.firstOrNull()
    val overallStudyProgressPct: Int
        get() {
            if (studyTasks.isEmpty()) return 0
            val totalStations = studyTasks.size * 4
            val doneStations = studyTasks.sumOf { it.completedStationsCount }
            return (doneStations * 100) / totalStations
        }
    val completedStudyTasksCount: Int get() = studyTasks.count { it.isCompleted }
}

class YouLearnViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = YouLearnPreferences(application)
    private val cacheStore = YouLearnCacheStore(application)
    private val repo = YouLearnRepository(cacheStore)

    private val _uiState = MutableStateFlow(
        YouLearnUiState(
            isDarkMode = prefs.isDarkMode,
            lang = prefs.language,
            personalityMode = prefs.personalityMode,
            autoPlayVideos = prefs.autoPlayVideos,
            notificationsEnabled = prefs.notificationsEnabled,
            showStoriesBar = prefs.showStoriesBar,
            showStudyMiniCard = prefs.showStudyMiniCard,
            showEduShowcase = prefs.showEduShowcase
        )
    )
    val uiState: StateFlow<YouLearnUiState> = _uiState.asStateFlow()

    init {
        hydrateFromLocalCache()
        bootstrapFromServer()
    }

    /**
     * Loads saved session & last downloaded JSON snapshots immediately so the app opens
     * on the student's account with real cached content even with zero internet connection.
     */
    private fun hydrateFromLocalCache() {
        val cachedUser = repo.loadCachedUser()
        val hasSession = cacheStore.hasSavedSession && cachedUser != null
        val cachedFeed = cacheStore.getCache(YouLearnCacheStore.KEY_FEED)?.let { YouLearnMappers.parsePosts(it) }.orEmpty()
        val cachedHighlights = cacheStore.getCache(YouLearnCacheStore.KEY_HIGHLIGHTS)?.let { YouLearnMappers.parseHighlights(it) }
        val cachedLiveClassesCount = cacheStore.getCache(YouLearnCacheStore.KEY_LIVE_CLASSES)?.let { raw ->
            runCatching { org.json.JSONObject(raw).optJSONArray("classes")?.length() ?: 0 }.getOrDefault(0)
        } ?: 0
        val cachedStories = cacheStore.getCache(YouLearnCacheStore.KEY_STORIES)?.let { YouLearnMappers.parseStories(it) }.orEmpty()
        val cachedEduHome = cacheStore.getCache(YouLearnCacheStore.KEY_EDU_HOME)?.let { YouLearnMappers.parseEduHome(it) }
        val cachedTeachers = cacheStore.getCache(YouLearnCacheStore.KEY_EDU_TEACHERS)?.let { YouLearnMappers.parseTeachers(it) }.orEmpty()
        val cachedReels = cacheStore.getCache(YouLearnCacheStore.KEY_REELS)?.let { YouLearnMappers.parseReels(it) }.orEmpty()
        val cachedQuizzes = cacheStore.getCache(YouLearnCacheStore.KEY_QUIZZES)?.let { YouLearnMappers.parseQuizzes(it) }.orEmpty()
        val cachedCatalog = cacheStore.getCache(YouLearnCacheStore.KEY_STUDY_CATALOG)?.let { YouLearnMappers.parseStudyCatalog(it) }.orEmpty()
        val cachedTrending = cacheStore.getCache(YouLearnCacheStore.KEY_TRENDING)?.let { YouLearnMappers.parseTrendingKeywords(it) }.orEmpty()
        val cachedNotifs = if (hasSession) cacheStore.getCache(YouLearnCacheStore.KEY_NOTIFICATIONS)?.let { YouLearnMappers.parseNotifications(it) }.orEmpty() else emptyList()
        val cachedMsgs = if (hasSession && cachedUser != null) cacheStore.getCache(YouLearnCacheStore.KEY_MESSAGES)?.let { YouLearnMappers.parseMessages(it, cachedUser.uid) } else null
        val cachedStreak = if (hasSession) cacheStore.getCache(YouLearnCacheStore.KEY_STREAK)?.let { YouLearnMappers.parseStreak(it) } else null
        val cachedWallet = if (hasSession) cacheStore.getCache(YouLearnCacheStore.KEY_WALLET)?.let { YouLearnMappers.parseWallet(it) } else null

        _uiState.update { state ->
            state.copy(
                currentUser = if (hasSession && cachedUser != null) cachedUser else GUEST_USER,
                isSignedIn = hasSession,
                posts = cachedFeed,
                trendingPosts = cachedHighlights?.trending.orEmpty(),
                latestPosts = cachedHighlights?.latest.orEmpty(),
                liveClassesCount = cachedLiveClassesCount,
                stories = cachedStories,
                eduStages = cachedEduHome?.stages.orEmpty(),
                eduTeachers = cachedTeachers.ifEmpty { cachedEduHome?.teachers.orEmpty() },
                eduVideos = cachedEduHome?.videos.orEmpty(),
                eduTeachersCount = cachedEduHome?.teachersCount ?: cachedTeachers.size,
                eduVideosCount = cachedEduHome?.videosCount ?: 0,
                eduShortsCount = cachedEduHome?.shortsCount ?: 0,
                reels = cachedReels,
                quizzes = cachedQuizzes,
                studyGrades = cachedCatalog,
                trendingKeywords = cachedTrending,
                notifications = cachedNotifs,
                conversations = cachedMsgs?.conversations.orEmpty(),
                messages = cachedMsgs?.messages.orEmpty(),
                streakDays = cachedStreak?.streakDays ?: 0,
                longestStreak = cachedStreak?.longestStreak ?: 0,
                checkedInToday = cachedStreak?.checkedInToday ?: false,
                transactions = cachedWallet?.transactions.orEmpty(),
                isLoadingFeed = cachedFeed.isEmpty() && cachedEduHome == null,
                isOffline = !repo.isOnline()
            )
        }
    }

    fun bootstrapFromServer() {
        viewModelScope.launch {
            val online = repo.isOnline()
            _uiState.update { it.copy(isOffline = !online) }
            if (!online) {
                _uiState.update { it.copy(isLoadingFeed = false) }
                return@launch
            }

            // Restore session first if token exists
            if (cacheStore.sessionToken != null) {
                when (val restored = repo.restoreSession()) {
                    is ApiResult.Success -> {
                        _uiState.update { it.copy(currentUser = restored.data, isSignedIn = true) }
                    }
                    is ApiResult.Unauthorized -> {
                        _uiState.update { it.copy(currentUser = GUEST_USER, isSignedIn = false) }
                    }
                    is ApiResult.Error -> {
                        _uiState.update { it.copy(isOffline = true) }
                    }
                }
            }

            refreshAllData()
        }
    }

    fun refreshHomeFeed() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshAllData()
    }

    fun hidePost(postId: Int) {
        _uiState.update {
            it.copy(
                hiddenPostIds = it.hiddenPostIds + postId,
                toastMessage = "تم إخفاء المنشور من خلاصتك"
            )
        }
    }

    fun refreshAllData() {
        viewModelScope.launch {
            val feedJob = async { repo.loadFeed() }
            val highlightsJob = async { repo.loadHighlights() }
            val liveClassesJob = async { repo.loadLiveClassesCount() }
            val storiesJob = async { repo.loadStories() }
            val eduHomeJob = async { repo.loadEduHome() }
            val teachersJob = async { repo.loadEduTeachers() }
            val reelsJob = async { repo.loadReels() }
            val quizzesJob = async { repo.loadQuizzes() }
            val catalogJob = async { repo.loadStudyCatalog() }
            val trendingJob = async { repo.loadTrendingKeywords() }

            val feedRes = feedJob.await()
            val highlightsRes = highlightsJob.await()
            val liveClassesRes = liveClassesJob.await()
            val storiesRes = storiesJob.await()
            val eduHomeRes = eduHomeJob.await()
            val teachersRes = teachersJob.await()
            val reelsRes = reelsJob.await()
            val quizzesRes = quizzesJob.await()
            val catalogRes = catalogJob.await()
            val trendingRes = trendingJob.await()

            val anyError = feedRes is ApiResult.Error && eduHomeRes is ApiResult.Error
            _uiState.update { state ->
                val eduHome = (eduHomeRes as? ApiResult.Success)?.data
                val highlights = (highlightsRes as? ApiResult.Success)?.data
                val teachersList = (teachersRes as? ApiResult.Success)?.data
                    ?.takeIf { it.isNotEmpty() }
                    ?: eduHome?.teachers
                    ?: state.eduTeachers

                state.copy(
                    isLoadingFeed = false,
                    isRefreshing = false,
                    isOffline = anyError || !repo.isOnline(),
                    posts = (feedRes as? ApiResult.Success)?.data ?: state.posts,
                    trendingPosts = highlights?.trending ?: state.trendingPosts,
                    latestPosts = highlights?.latest ?: state.latestPosts,
                    liveClassesCount = (liveClassesRes as? ApiResult.Success)?.data ?: state.liveClassesCount,
                    stories = (storiesRes as? ApiResult.Success)?.data ?: state.stories,
                    eduStages = eduHome?.stages ?: state.eduStages,
                    eduTeachers = teachersList,
                    eduVideos = eduHome?.videos ?: state.eduVideos,
                    eduTeachersCount = eduHome?.teachersCount ?: teachersList.size,
                    eduVideosCount = eduHome?.videosCount ?: state.eduVideosCount,
                    eduShortsCount = eduHome?.shortsCount ?: state.eduShortsCount,
                    reels = (reelsRes as? ApiResult.Success)?.data ?: state.reels,
                    quizzes = (quizzesRes as? ApiResult.Success)?.data ?: state.quizzes,
                    studyGrades = (catalogRes as? ApiResult.Success)?.data ?: state.studyGrades,
                    trendingKeywords = (trendingRes as? ApiResult.Success)?.data ?: state.trendingKeywords
                )
            }

            if (_uiState.value.isSignedIn) {
                refreshAccountData()
            }
        }
    }

    private fun refreshAccountData() {
        viewModelScope.launch {
            val myUid = _uiState.value.currentUser.uid
            val notifJob = async { repo.loadNotifications() }
            val msgJob = async { repo.loadMessages(myUid) }
            val streakJob = async { repo.loadStreak() }
            val walletJob = async { repo.loadWallet() }

            val notifRes = notifJob.await()
            val msgRes = msgJob.await()
            val streakRes = streakJob.await()
            val walletRes = walletJob.await()

            _uiState.update { state ->
                val streak = (streakRes as? ApiResult.Success)?.data
                val wallet = (walletRes as? ApiResult.Success)?.data
                val msgs = (msgRes as? ApiResult.Success)?.data
                state.copy(
                    notifications = (notifRes as? ApiResult.Success)?.data ?: state.notifications,
                    conversations = msgs?.conversations ?: state.conversations,
                    messages = msgs?.messages ?: state.messages,
                    streakDays = streak?.streakDays ?: state.streakDays,
                    longestStreak = streak?.longestStreak ?: state.longestStreak,
                    checkedInToday = streak?.checkedInToday ?: state.checkedInToday,
                    currentUser = if (wallet != null) state.currentUser.copy(pointsBalance = wallet.balance) else state.currentUser,
                    transactions = wallet?.transactions ?: state.transactions
                )
            }
        }
    }

    // ==================== NAVIGATION ====================

    fun navigateTo(tab: TabId) {
        _uiState.update { state ->
            state.copy(
                previousTab = if (state.activeTab != tab) state.activeTab else state.previousTab,
                activeTab = tab,
                showMoreSheet = false,
                openStationNumber = if (tab != TabId.STUDY_PLAN) null else state.openStationNumber,
                activeQuizId = if (tab != TabId.QUIZZES) null else state.activeQuizId,
                selectedCommunityId = if (tab != TabId.COMMUNITIES) null else state.selectedCommunityId,
                activeThreadKey = if (tab != TabId.MESSAGES) null else state.activeThreadKey
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        return when {
            state.openStationNumber != null -> {
                _uiState.update { it.copy(openStationNumber = null) }
                true
            }
            state.showStudySetupWizard -> {
                _uiState.update { it.copy(showStudySetupWizard = false) }
                true
            }
            state.activeQuizId != null -> {
                _uiState.update { it.copy(activeQuizId = null) }
                true
            }
            state.selectedCommunityId != null -> {
                _uiState.update { it.copy(selectedCommunityId = null) }
                true
            }
            state.activeThreadKey != null -> {
                _uiState.update { it.copy(activeThreadKey = null) }
                true
            }
            state.activeTab != TabId.HOME -> {
                val target = if (state.activeTab in listOf(
                        TabId.LIBRARY, TabId.COMMUNITIES, TabId.MESSAGES, TabId.NOTIFICATIONS,
                        TabId.WALLET, TabId.AI, TabId.PROFILE, TabId.SETTINGS, TabId.PRIVACY, TabId.EDU_TEACHERS
                    ) && state.previousTab != null && state.previousTab != state.activeTab
                ) state.previousTab else TabId.HOME
                _uiState.update { it.copy(activeTab = target, previousTab = null) }
                true
            }
            else -> false
        }
    }

    fun setShowMoreSheet(show: Boolean) {
        _uiState.update { it.copy(showMoreSheet = show) }
    }

    fun setShowAuthSheet(show: Boolean) {
        _uiState.update { it.copy(showAuthSheet = show, authError = if (show) null else it.authError) }
    }

    fun setAuthBusy(busy: Boolean, error: String? = null) {
        _uiState.update { it.copy(isAuthBusy = busy, authError = error) }
    }

    fun completeGoogleSignIn(firebaseIdToken: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = repo.syncGoogleFirebaseToken(firebaseIdToken, displayName)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            isSignedIn = true,
                            showAuthSheet = false,
                            currentUser = res.data,
                            toastMessage = "مرحباً بك يا ${res.data.displayName}!"
                        )
                    }
                    refreshAllData()
                }
                is ApiResult.Unauthorized -> _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
                is ApiResult.Error -> _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
            }
        }
    }

    fun registerManual(fullName: String, username: String, accountType: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            val (available, err) = repo.checkUsername(username)
            if (!available) {
                _uiState.update {
                    it.copy(isAuthBusy = false, authError = err.ifBlank { "اسم المستخدم غير متاح حالياً." })
                }
                return@launch
            }
            when (val res = repo.registerManual(fullName, username, accountType)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            isSignedIn = true,
                            showAuthSheet = false,
                            currentUser = res.data,
                            toastMessage = "تم إنشاء حسابك وحفظ جلستك بنجاح!"
                        )
                    }
                    refreshAllData()
                }
                is ApiResult.Unauthorized -> _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
                is ApiResult.Error -> _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
            }
        }
    }

    fun continueAsGuest() {
        _uiState.update {
            it.copy(
                showAuthSheet = false,
                authError = null,
                toastMessage = "أنت تتصفح المحتوى العام كزائر"
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repo.logout()
            _uiState.update {
                it.copy(
                    isSignedIn = false,
                    currentUser = GUEST_USER,
                    notifications = emptyList(),
                    conversations = emptyList(),
                    messages = emptyList(),
                    transactions = emptyList(),
                    streakDays = 0,
                    checkedInToday = false,
                    toastMessage = "تم تسجيل الخروج بنجاح"
                )
            }
            refreshAllData()
        }
    }

    private fun requireAuth(): Boolean {
        if (!_uiState.value.isSignedIn) {
            _uiState.update {
                it.copy(
                    showAuthSheet = true,
                    toastMessage = "يرجى تسجيل الدخول لحفظ متابعاتك وتقدمك على حسابك"
                )
            }
            return false
        }
        return true
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    // ==================== THEME & SETTINGS ====================

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        prefs.isDarkMode = next
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun setLanguage(lang: AppLang) {
        prefs.language = lang
        _uiState.update { it.copy(lang = lang) }
    }

    fun toggleLanguage() {
        setLanguage(if (_uiState.value.lang == AppLang.AR) AppLang.EN else AppLang.AR)
    }

    fun setPersonalityMode(mode: PersonalityMode) {
        prefs.personalityMode = mode
        _uiState.update { it.copy(personalityMode = mode) }
    }

    fun updateSettingsToggles(
        autoPlayVideos: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        showStoriesBar: Boolean? = null,
        showStudyMiniCard: Boolean? = null,
        showEduShowcase: Boolean? = null
    ) {
        _uiState.update { state ->
            val ap = autoPlayVideos ?: state.autoPlayVideos
            val ne = notificationsEnabled ?: state.notificationsEnabled
            val sb = showStoriesBar ?: state.showStoriesBar
            val sm = showStudyMiniCard ?: state.showStudyMiniCard
            val es = showEduShowcase ?: state.showEduShowcase
            prefs.autoPlayVideos = ap
            prefs.notificationsEnabled = ne
            prefs.showStoriesBar = sb
            prefs.showStudyMiniCard = sm
            prefs.showEduShowcase = es
            state.copy(
                autoPlayVideos = ap,
                notificationsEnabled = ne,
                showStoriesBar = sb,
                showStudyMiniCard = sm,
                showEduShowcase = es
            )
        }
    }

    fun updateProfile(displayName: String, bio: String, city: String) {
        if (!requireAuth()) return
        val cleanName = displayName.trim().ifEmpty { _uiState.value.currentUser.displayName }
        _uiState.update { state ->
            state.copy(
                currentUser = state.currentUser.copy(
                    displayName = cleanName,
                    bio = bio.trim(),
                    city = city.trim()
                ),
                toastMessage = "تم تحديث الملف الشخصي"
            )
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            refreshAllData()
            showToast("تم تحديث البيانات من السيرفر")
        }
    }

    // ==================== POINTS & STREAK ====================

    fun claimDailyCheckIn() {
        if (!requireAuth()) return
        viewModelScope.launch {
            when (val res = repo.dailyCheckIn()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            checkedInToday = true,
                            streakDays = it.streakDays + 1,
                            currentUser = it.currentUser.copy(pointsBalance = it.currentUser.pointsBalance + 20),
                            toastMessage = "أحسنت! تم تسجيل حضورك اليوم (+20 نقطة)"
                        )
                    }
                    refreshAccountData()
                }
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun redeemPerk(key: String, title: String, cost: Int) {
        if (!requireAuth()) return
        showToast("يمكنك استبدال المكافآت مباشرة من صفحة المحفظة على الحساب.")
    }

    // ==================== HOME FEED & SOCIAL ====================

    fun setFeedMode(mode: HomeFeedMode) {
        _uiState.update { it.copy(feedMode = mode) }
    }

    fun setSelectedCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleReaction(postId: Int, reaction: ReactionKey) {
        if (!requireAuth()) return
        _uiState.update { state ->
            val updated = state.posts.map { post ->
                if (post.id != postId) post
                else {
                    val map = post.reactions.toMutableMap()
                    val prev = post.userReaction
                    if (prev == reaction) {
                        map[reaction] = ((map[reaction] ?: 1) - 1).coerceAtLeast(0)
                        post.copy(reactions = map, userReaction = null)
                    } else {
                        if (prev != null) map[prev] = ((map[prev] ?: 1) - 1).coerceAtLeast(0)
                        map[reaction] = (map[reaction] ?: 0) + 1
                        post.copy(reactions = map, userReaction = reaction)
                    }
                }
            }
            state.copy(posts = updated)
        }
        viewModelScope.launch {
            val res = repo.reactPost(postId, reaction)
            if (res is ApiResult.Error) showToast(res.message)
        }
    }

    fun toggleSavePost(postId: Int) {
        if (!requireAuth()) return
        var nowSaved = false
        _uiState.update { state ->
            state.copy(posts = state.posts.map { post ->
                if (post.id == postId) {
                    nowSaved = !post.isSaved
                    post.copy(isSaved = nowSaved)
                } else post
            })
        }
        viewModelScope.launch {
            when (val res = repo.toggleSavePost(postId)) {
                is ApiResult.Success -> showToast(if (nowSaved) "تم الحفظ في حسابك" else "تمت الإزالة من المحفوظات")
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun votePoll(postId: Int, optionId: String) {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(posts = state.posts.map { post ->
                if (post.id != postId || post.userPollVote != null) post
                else post.copy(
                    pollOptions = post.pollOptions.map { if (it.id == optionId) it.copy(votes = it.votes + 1) else it },
                    userPollVote = optionId
                )
            })
        }
        showToast("تم تسجيل تصويتك")
    }

    fun addComment(postId: Int, text: String) {
        if (!requireAuth()) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            when (val res = repo.addComment(postId, clean)) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        val user = state.currentUser
                        val comment = CommentItem(
                            id = (System.currentTimeMillis() % 100000).toInt(),
                            postId = postId,
                            authorUid = user.uid,
                            authorName = user.displayName,
                            authorUsername = user.username,
                            authorColorHex = user.avatarColorHex,
                            content = clean,
                            createdAgo = "الآن"
                        )
                        state.copy(posts = state.posts.map { p ->
                            if (p.id == postId) p.copy(
                                comments = p.comments + comment,
                                serverCommentsCount = p.displayCommentsCount + 1
                            ) else p
                        })
                    }
                    showToast("تم نشر تعليقك")
                }
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun toggleFollowPostAuthor(authorUid: String) {
        if (!requireAuth()) return
        var nowFollowing = false
        _uiState.update { state ->
            state.copy(posts = state.posts.map { p ->
                if (p.authorUid == authorUid) {
                    nowFollowing = !p.isFollowingAuthor
                    p.copy(isFollowingAuthor = nowFollowing)
                } else p
            })
        }
        viewModelScope.launch {
            when (val res = repo.toggleUserFollow(authorUid)) {
                is ApiResult.Success -> showToast(if (nowFollowing) "تمت المتابعة" else "تم إلغاء المتابعة")
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun toggleTeacherFollow(teacherId: Int) {
        if (!requireAuth()) return
        var toggledName = ""
        var nowFollowing = false
        _uiState.update { state ->
            val updatedTeachers = state.eduTeachers.map { t ->
                if (t.id != teacherId) t
                else {
                    nowFollowing = !t.isFollowing
                    toggledName = t.name
                    t.copy(isFollowing = nowFollowing)
                }
            }
            val updatedPosts = if (toggledName.isNotBlank()) {
                state.posts.map { p ->
                    if (p.authorName == toggledName) p.copy(isFollowingAuthor = nowFollowing) else p
                }
            } else state.posts
            state.copy(eduTeachers = updatedTeachers, posts = updatedPosts)
        }
        viewModelScope.launch {
            when (val res = repo.toggleTeacherFollow(teacherId)) {
                is ApiResult.Success -> showToast(if (nowFollowing) "تمت متابعة $toggledName" else "تم إلغاء متابعة $toggledName")
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun sharePost(postId: Int) {
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { if (it.id == postId) it.copy(sharesCount = it.sharesCount + 1) else it },
                toastMessage = "تم نسخ رابط المنشور للمشاركة"
            )
        }
    }

    fun createPost(
        content: String,
        category: String,
        postType: String,
        hashtagsRaw: String,
        pollOptionsRaw: List<String>,
        attachBanner: Boolean
    ) {
        if (!requireAuth()) return
        val clean = content.trim()
        if (clean.isEmpty()) return
        val hashtags = hashtagsRaw.split(" ", ",", "،")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotEmpty() }
            .distinct()
        val pollOpts = if (postType == "poll") pollOptionsRaw.map { it.trim() }.filter { it.isNotEmpty() } else emptyList()
        viewModelScope.launch {
            when (val res = repo.createPost(clean, category, postType, hashtags, pollOpts)) {
                is ApiResult.Success -> {
                    showToast("تم نشر منشورك على YouLearn!")
                    refreshAllData()
                }
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun markStoryViewed(storyId: Int) {
        _uiState.update { state ->
            state.copy(stories = state.stories.map { if (it.id == storyId) it.copy(hasViewed = true) else it })
        }
    }

    fun createStory(caption: String, sticker: String) {
        if (!requireAuth()) return
        showToast("نشر القصص من التطبيق سيتم ربطه مع رفع الوسائط.")
    }

    // ==================== REELS ====================

    fun toggleReelLike(reelId: Int) {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(reels = state.reels.map { r ->
                if (r.id != reelId) r
                else r.copy(isLiked = !r.isLiked, likesCount = r.likesCount + if (r.isLiked) -1 else 1)
            })
        }
        viewModelScope.launch { repo.engageReel(reelId, "like") }
    }

    fun toggleReelSave(reelId: Int) {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(reels = state.reels.map { r ->
                if (r.id != reelId) r
                else r.copy(isSaved = !r.isSaved, savesCount = r.savesCount + if (r.isSaved) -1 else 1)
            })
        }
        viewModelScope.launch { repo.engageReel(reelId, "save") }
    }

    fun toggleReelFollow(reelId: Int) {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(reels = state.reels.map { r ->
                if (r.id != reelId) r else r.copy(isFollowing = !r.isFollowing)
            })
        }
    }

    // ==================== SEARCH ====================

    fun setSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun commitSearchQuery(q: String) {
        val clean = q.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val history = (listOf(clean) + state.searchHistory.filterNot { it == clean }).take(8)
            state.copy(searchQuery = clean, searchHistory = history)
        }
        viewModelScope.launch {
            when (val res = repo.searchV2(clean)) {
                is ApiResult.Success -> {
                    val (channels, videos) = res.data
                    _uiState.update { state ->
                        state.copy(
                            eduVideos = if (videos.isNotEmpty()) videos else state.eduVideos,
                            eduTeachers = if (channels.isNotEmpty()) (channels + state.eduTeachers).distinctBy { it.id } else state.eduTeachers
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun clearSearchHistory() {
        _uiState.update { it.copy(searchHistory = emptyList()) }
    }

    // ==================== STUDY PLAN ====================

    fun selectStudyTask(taskId: Int) {
        _uiState.update { it.copy(selectedStudyTaskId = taskId) }
    }

    fun openStudyStation(station: Int?) {
        _uiState.update { it.copy(openStationNumber = station) }
    }

    fun setShowStudySetupWizard(show: Boolean) {
        _uiState.update { it.copy(showStudySetupWizard = show) }
    }

    fun saveStudySetup(config: StudyPlanConfig) {
        if (!requireAuth()) return
        _uiState.update { it.copy(studyConfig = config, showStudySetupWizard = false) }
    }

    fun completeStation1(taskId: Int) = Unit
    fun completeStation2(taskId: Int, score: Int, maxScore: Int) = Unit
    fun completeStation3(taskId: Int) = Unit
    fun completeStation4(taskId: Int, score: Int, maxScore: Int) = Unit
    fun advanceToNextStudyLesson() = Unit

    // ==================== QUIZZES ====================

    fun openQuiz(quizId: Int?) {
        _uiState.update { it.copy(activeQuizId = quizId) }
    }

    fun finishQuizAttempt(quizId: Int, score: Int, total: Int) = Unit
    fun createQuiz(title: String, subject: String, stage: String, difficulty: String, questions: List<QuizQuestion>) = Unit
    fun submitContestAnswer(contestId: Int, selectedIndex: Int) = Unit

    // ==================== LIBRARY & COMMUNITIES ====================

    fun toggleSaveLibraryItem(id: Int) = Unit
    fun downloadLibraryItem(id: Int) = Unit
    fun addLibraryItem(title: String, desc: String, itemType: String, category: String, level: String) = Unit
    fun toggleEnrollCourse(courseId: Int) = Unit
    fun openCommunity(id: Int?) { _uiState.update { it.copy(selectedCommunityId = id) } }
    fun toggleJoinCommunity(id: Int) { if (!requireAuth()) return }
    fun createCommunity(name: String, category: String, description: String) { if (!requireAuth()) return }

    // ==================== MESSAGES ====================

    fun openThread(threadKey: String?) {
        _uiState.update { state ->
            val convs = if (threadKey != null) {
                state.conversations.map { if (it.threadKey == threadKey) it.copy(unreadCount = 0) else it }
            } else state.conversations
            state.copy(activeThreadKey = threadKey, conversations = convs)
        }
    }

    fun sendMessage(threadKey: String, text: String) {
        if (!requireAuth()) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            when (val res = repo.sendMessage(threadKey, clean)) {
                is ApiResult.Success -> refreshAccountData()
                is ApiResult.Unauthorized -> requireAuth()
                is ApiResult.Error -> showToast(res.message)
            }
        }
    }

    fun toggleMessageReaction(msgId: Int, emoji: String) = Unit

    // ==================== NOTIFICATIONS ====================

    fun markNotificationRead(id: Int) {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { if (it.id == id) it.copy(isRead = true) else it })
        }
        viewModelScope.launch { repo.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        if (!requireAuth()) return
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
        viewModelScope.launch {
            repo.markAllNotificationsRead()
            showToast("تم تحديد جميع الإشعارات كمقروءة")
        }
    }

    fun deleteNotification(id: Int) {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filterNot { it.id == id })
        }
    }

    // ==================== AI ====================

    fun selectAiTool(toolId: String) { _uiState.update { it.copy(selectedAiToolId = toolId) } }
    fun selectAiPersonality(personality: AiPersonalityId) { _uiState.update { it.copy(selectedAiPersonality = personality) } }
    fun sendAiPrompt(prompt: String) { if (!requireAuth()) return }
    fun clearAiConversation() { _uiState.update { it.copy(aiMessages = emptyList()) } }
}
