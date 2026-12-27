package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.data.StoryItem
import com.example.data.TabId
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.YouLearnTheme
import com.example.viewmodel.YouLearnViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: YouLearnViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            YouLearnTheme(
                darkTheme = state.isDarkMode,
                lang = state.lang,
                personalityMode = state.personalityMode
            ) {
                YouLearnAppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun YouLearnAppRoot(vm: YouLearnViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showComposer by remember { mutableStateOf(false) }
    var showPublishMenu by remember { mutableStateOf(false) }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var showCreateStory by remember { mutableStateOf(false) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    val isPrimaryTab = state.activeTab in listOf(
        TabId.HOME, TabId.REELS, TabId.COMMUNITIES, TabId.PROFILE
    )

    BackHandler(enabled = true) {
        if (!vm.navigateBack()) {
            val now = System.currentTimeMillis()
            if (now - lastBackPressMs < 2000L) {
                (context as? ComponentActivity)?.finish()
            } else {
                lastBackPressMs = now
                vm.showToast("اضغط مرة أخرى للخروج")
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (isPrimaryTab && state.openStationNumber == null && state.activeQuizId == null) {
                YouLearnBottomBar(
                    activeTab = state.activeTab,
                    lang = state.lang,
                    onSelect = vm::navigateTo,
                    onOpenCreateMenu = { showPublishMenu = true }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.activeTab) {
                TabId.HOME -> HomeScreen(
                    state = state,
                    onOpenComposer = { showComposer = true },
                    onOpenCreateMenu = { showPublishMenu = true },
                    onSelectStory = {
                        vm.markStoryViewed(it.id)
                        activeStory = it
                    },
                    onOpenCreateStory = { showCreateStory = true },
                    onClaimDailyCheckIn = vm::claimDailyCheckIn,
                    onOpenStudyPlan = { vm.navigateTo(TabId.STUDY_PLAN) },
                    onOpenExploreWithQuery = { q ->
                        vm.commitSearchQuery(q)
                        vm.navigateTo(TabId.EXPLORE)
                    },
                    onSelectFeedMode = vm::setFeedMode,
                    onSelectCategory = vm::setSelectedCategory,
                    onReactPost = vm::toggleReaction,
                    onVotePoll = vm::votePoll,
                    onAddComment = vm::addComment,
                    onToggleSavePost = vm::toggleSavePost,
                    onToggleFollowAuthor = vm::toggleFollowPostAuthor,
                    onToggleTeacherFollow = vm::toggleTeacherFollow,
                    onToggleReelLike = vm::toggleReelLike,
                    onToggleReelSave = vm::toggleReelSave,
                    onHidePost = vm::hidePost,
                    onSharePost = vm::sharePost,
                    onOpenQuiz = { qid ->
                        vm.navigateTo(TabId.QUIZZES)
                        vm.openQuiz(qid)
                    },
                    onRefresh = vm::refreshHomeFeed,
                    onNavigate = vm::navigateTo,
                    onOpenMore = { vm.setShowMoreSheet(true) },
                    onToggleDarkMode = vm::toggleDarkMode,
                    onToast = vm::showToast
                )

                TabId.EXPLORE, TabId.EDU_TEACHERS -> ExploreScreen(
                    state = state,
                    onQueryChange = vm::setSearchQuery,
                    onCommitQuery = vm::commitSearchQuery,
                    onClearHistory = vm::clearSearchHistory,
                    onToggleTeacherFollow = vm::toggleTeacherFollow,
                    onToggleJoinCommunity = vm::toggleJoinCommunity,
                    onOpenCommunity = { id ->
                        vm.navigateTo(TabId.COMMUNITIES)
                        vm.openCommunity(id)
                    },
                    onOpenStudyPlan = { vm.navigateTo(TabId.STUDY_PLAN) },
                    onToast = vm::showToast
                )

                TabId.STUDY_PLAN -> StudyPlanScreen(
                    state = state,
                    onSelectTask = vm::selectStudyTask,
                    onOpenStation = vm::openStudyStation,
                    onCompleteStation1 = vm::completeStation1,
                    onCompleteStation2 = vm::completeStation2,
                    onCompleteStation3 = vm::completeStation3,
                    onCompleteStation4 = vm::completeStation4,
                    onAdvanceNextLesson = vm::advanceToNextStudyLesson,
                    onShowSetupWizard = vm::setShowStudySetupWizard,
                    onSaveSetup = vm::saveStudySetup,
                    onToast = vm::showToast
                )

                TabId.QUIZZES -> QuizzesScreen(
                    state = state,
                    onOpenQuiz = vm::openQuiz,
                    onFinishQuiz = vm::finishQuizAttempt,
                    onCreateQuiz = vm::createQuiz,
                    onSubmitContest = vm::submitContestAnswer
                )

                TabId.REELS -> ReelsScreen(
                    state = state,
                    onToggleLike = vm::toggleReelLike,
                    onToggleSave = vm::toggleReelSave,
                    onToggleFollow = vm::toggleReelFollow,
                    onToast = vm::showToast
                )

                TabId.LIBRARY -> LibraryScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onToggleSave = vm::toggleSaveLibraryItem,
                    onDownload = vm::downloadLibraryItem,
                    onAddResource = vm::addLibraryItem,
                    onToggleEnrollCourse = vm::toggleEnrollCourse
                )

                TabId.COMMUNITIES -> CommunitiesScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onOpenCommunity = vm::openCommunity,
                    onToggleJoin = vm::toggleJoinCommunity,
                    onCreateCommunity = vm::createCommunity
                )

                TabId.MESSAGES -> MessagesScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onOpenThread = vm::openThread,
                    onSendMessage = vm::sendMessage,
                    onToggleReaction = vm::toggleMessageReaction
                )

                TabId.NOTIFICATIONS -> NotificationsScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onMarkRead = vm::markNotificationRead,
                    onMarkAllRead = vm::markAllNotificationsRead,
                    onDelete = vm::deleteNotification,
                    onOpenTarget = vm::navigateTo
                )

                TabId.WALLET -> WalletScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onClaimDaily = vm::claimDailyCheckIn,
                    onRedeemPerk = vm::redeemPerk
                )

                TabId.AI -> AiAssistantScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onSelectTool = vm::selectAiTool,
                    onSelectPersonality = vm::selectAiPersonality,
                    onSendPrompt = vm::sendAiPrompt,
                    onClearChat = vm::clearAiConversation
                )

                TabId.PROFILE -> ProfileScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onOpenSettings = { vm.navigateTo(TabId.SETTINGS) },
                    onOpenWallet = { vm.navigateTo(TabId.WALLET) },
                    onUpdateProfile = vm::updateProfile
                )

                TabId.SETTINGS, TabId.PRIVACY -> SettingsScreen(
                    state = state,
                    onBack = { vm.navigateBack() },
                    onToggleDarkMode = vm::toggleDarkMode,
                    onToggleLanguage = vm::toggleLanguage,
                    onSelectPersonality = vm::setPersonalityMode,
                    onUpdateToggles = vm::updateSettingsToggles,
                    onOpenAuth = { vm.setShowAuthSheet(true) },
                    onSignOut = vm::signOut,
                    onResetDemoData = vm::resetDemoData
                )
            }
        }
    }

    if (showPublishMenu) {
        PublishMenuSheet(
            lang = state.lang,
            onDismiss = { showPublishMenu = false },
            onSelectPost = { showComposer = true },
            onSelectStory = { showCreateStory = true },
            onSelectReels = { vm.navigateTo(TabId.REELS) },
            onNotify = vm::showToast
        )
    }

    if (showComposer) {
        ComposerBottomSheet(
            lang = state.lang,
            onDismiss = { showComposer = false },
            onPublish = vm::createPost
        )
    }

    activeStory?.let { story ->
        StoryViewerDialog(
            story = story,
            lang = state.lang,
            onDismiss = { activeStory = null }
        )
    }

    if (showCreateStory) {
        CreateStoryDialog(
            lang = state.lang,
            onDismiss = { showCreateStory = false },
            onPublish = vm::createStory
        )
    }

    if (state.showMoreSheet) {
        MoreMenuSheet(
            lang = state.lang,
            unreadNotifications = state.unreadNotificationsCount,
            unreadMessages = state.unreadMessagesCount,
            pointsBalance = state.currentUser.pointsBalance,
            isDarkMode = state.isDarkMode,
            onToggleDarkMode = vm::toggleDarkMode,
            onToggleLanguage = vm::toggleLanguage,
            onNavigate = vm::navigateTo,
            onDismiss = { vm.setShowMoreSheet(false) }
        )
    }

    if (state.showAuthSheet) {
        val scope = rememberCoroutineScope()
        AuthBottomSheet(
            lang = state.lang,
            isBusy = state.isAuthBusy,
            authError = state.authError,
            onDismiss = { vm.setShowAuthSheet(false) },
            onGoogleSignIn = {
                scope.launch {
                    vm.setAuthBusy(true, null)
                    when (val outcome = com.example.data.GoogleSignInHelper.signIn(context)) {
                        is com.example.data.GoogleAuthOutcome.Success -> {
                            vm.completeGoogleSignIn(outcome.firebaseIdToken, outcome.displayName)
                        }
                        is com.example.data.GoogleAuthOutcome.Cancelled -> {
                            vm.setAuthBusy(false, null)
                        }
                        is com.example.data.GoogleAuthOutcome.Error -> {
                            vm.setAuthBusy(false, outcome.message)
                        }
                    }
                }
            },
            onRegisterManual = vm::registerManual,
            onContinueGuest = vm::continueAsGuest
        )
    }
}
