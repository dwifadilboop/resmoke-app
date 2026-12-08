package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.HirupNapasRepository
import com.example.model.UiState
import com.example.security.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.ProfileEditSheet
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.EmergencyBreathingModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.theme.HirupNapasTheme
import com.example.viewmodel.AiCoachViewModel
import com.example.viewmodel.CommunityViewModel
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    EDUCATION("Edukasi", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    MISSIONS("Misi", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    AI_COACH("Tanya AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    COMMUNITY("Komunitas", Icons.Rounded.Forum, Icons.Outlined.Forum)
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            HirupNapasTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedApp(currentUserId = user.uid)
        }
    }
}

@Composable
fun AuthenticatedApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainViewModel(HirupNapasRepository(db), currentUserId)
            }
        }
    )

    val communityViewModel: CommunityViewModel = viewModel(
        key = "community_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                CommunityViewModel(HirupNapasRepository(db), currentUserId)
            }
        }
    )

    val aiCoachViewModel: AiCoachViewModel = viewModel(
        key = "ai_$currentUserId",
        factory = viewModelFactory {
            initializer { AiCoachViewModel() }
        }
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val cravingLogsState by mainViewModel.cravingLogsState.collectAsStateWithLifecycle()
    val missionProgressState by mainViewModel.missionProgressState.collectAsStateWithLifecycle()
    val autoSaveStatus by mainViewModel.autoSaveStatus.collectAsStateWithLifecycle()
    val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()
    val unlockedBadge by mainViewModel.unlockedBadgeCelebration.collectAsStateWithLifecycle()
    val appreciationCount by mainViewModel.missionAppreciationCount.collectAsStateWithLifecycle()

    val postsState by communityViewModel.postsState.collectAsStateWithLifecycle()
    val reviewsState by communityViewModel.reviewsState.collectAsStateWithLifecycle()
    val selectedPostId by communityViewModel.selectedPostIdForComments.collectAsStateWithLifecycle()
    val commentsState by communityViewModel.commentsState.collectAsStateWithLifecycle()
    val feedbackBanner by communityViewModel.feedbackBanner.collectAsStateWithLifecycle()
    val isErrorBanner by communityViewModel.isErrorBanner.collectAsStateWithLifecycle()
    val showCreatorThankYou by communityViewModel.showCreatorThankYou.collectAsStateWithLifecycle()

    val aiMessages by aiCoachViewModel.messages.collectAsStateWithLifecycle()
    val aiStatus by aiCoachViewModel.status.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var showProfileEditSheet by remember { mutableStateOf(false) }
    var showEmergencyBreathing by remember { mutableStateOf(false) }
    var isWorkoutActive by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val mascotColorId = profile?.mascotColorId?.ifBlank { "mint" } ?: "mint"
    val mascotAccessoryId = profile?.mascotAccessoryId?.ifBlank { "none" } ?: "none"
    val logs = (cravingLogsState as? UiState.Success)?.data.orEmpty()
    val (daysSmokeFree, _, moneySavedIdr) = mainViewModel.computeSmokeFreeStats(profile, logs)

    // Otomatis ajak pengguna baru memilih nama samaran & mendandani profil Napi
    LaunchedEffect(profile?.userId, profile?.onboardingCompleted) {
        if (profile != null && !profile.onboardingCompleted) {
            showProfileEditSheet = true
        }
    }

    if (currentTab != MainTab.HOME && !showEmergencyBreathing && !isWorkoutActive) {
        BackHandler { currentTab = MainTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!useNavRail && !isWorkoutActive) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isWorkoutActive) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            profileState = profileState,
                            cravingLogsState = cravingLogsState,
                            actionMessage = actionMessage,
                            onClearActionMessage = mainViewModel::clearActionMessage,
                            onOpenProfileEdit = { showProfileEditSheet = true },
                            onOpenEmergencyBreathing = { showEmergencyBreathing = true },
                            onSubmitCravingLog = mainViewModel::submitDailyCravingLog,
                            onSignOutClick = { signOut(credentialManager, scope) },
                            computeStats = mainViewModel::computeSmokeFreeStats
                        )
                        MainTab.EDUCATION -> EducationScreen(
                            mascotColorId = mascotColorId,
                            mascotAccessoryId = mascotAccessoryId
                        )
                        MainTab.MISSIONS -> MissionsScreen(
                            profileState = profileState,
                            missionProgressState = missionProgressState,
                            unlockedBadge = unlockedBadge,
                            appreciationCount = appreciationCount,
                            onCompleteMission = mainViewModel::completeMission,
                            onDismissCelebration = mainViewModel::dismissCelebration,
                            onWorkoutActiveChange = { isWorkoutActive = it }
                        )
                        MainTab.AI_COACH -> AiCoachScreen(
                            messages = aiMessages,
                            status = aiStatus,
                            onSendMessage = aiCoachViewModel::sendMessage,
                            onDismissError = aiCoachViewModel::dismissError,
                            mascotColorId = mascotColorId,
                            mascotAccessoryId = mascotAccessoryId
                        )
                        MainTab.COMMUNITY -> CommunityScreen(
                            profile = profile,
                            daysSmokeFree = daysSmokeFree,
                            moneySavedIdr = moneySavedIdr,
                            highestBadgeLabel = mainViewModel.highestBadgeLabel(profile),
                            postsState = postsState,
                            reviewsState = reviewsState,
                            selectedPostIdForComments = selectedPostId,
                            commentsState = commentsState,
                            feedbackBanner = feedbackBanner,
                            isErrorBanner = isErrorBanner,
                            showCreatorThankYou = showCreatorThankYou,
                            onDismissCreatorThankYou = communityViewModel::dismissCreatorThankYou,
                            onClearBanner = communityViewModel::clearBanner,
                            onOpenProfileEdit = { showProfileEditSheet = true },
                            onPublishPost = { msg ->
                                if (profile != null) {
                                    communityViewModel.publishProgressPost(
                                        profile = profile,
                                        daysSmokeFree = daysSmokeFree,
                                        moneySavedIdr = moneySavedIdr,
                                        badgeLabel = mainViewModel.highestBadgeLabel(profile),
                                        message = msg
                                    )
                                }
                            },
                            onSupportPost = communityViewModel::supportPost,
                            onToggleComments = communityViewModel::toggleCommentsForPost,
                            onAddTypedComment = { postId, text, onSuccess ->
                                if (profile != null) {
                                    communityViewModel.addTypedComment(postId, profile, text, onSuccess)
                                }
                            },
                            onSubmitReview = { rating, suggestion, onSuccess ->
                                if (profile != null) {
                                    communityViewModel.submitReview(profile, rating, suggestion, onSuccess)
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showProfileEditSheet && profile != null) {
            ProfileEditSheet(
                profile = profile,
                autoSaveStatus = autoSaveStatus,
                onAutoSave = mainViewModel::autoSaveIdentity,
                onDismiss = { showProfileEditSheet = false }
            )
        }

        if (showEmergencyBreathing) {
            EmergencyBreathingModal(
                mascotColorId = mascotColorId,
                mascotAccessoryId = mascotAccessoryId,
                onClose = { showEmergencyBreathing = false }
            )
        }
    }
}
