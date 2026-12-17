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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LessonUnit
import com.example.firebase.KokQuestRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFromKokQuest
import com.example.ui.components.StickyTopStatusBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DataStudioScreen
import com.example.ui.screens.ExerciseEngineScreen
import com.example.ui.screens.LearnPathScreen
import com.example.ui.screens.PracticeReviewScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.theme.KokQuestTheme
import com.example.ui.theme.LocalKokQuestColors
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.KokQuestViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class KokQuestTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LEARN("Learn", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "tab_learn"),
    SONGS("Songs", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "tab_songs"),
    REVIEW("Review", Icons.Rounded.Psychology, Icons.Outlined.Psychology, "tab_review"),
    STUDIO("Studio", Icons.Rounded.Dataset, Icons.Outlined.Dataset, "tab_studio")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring with launch intent BEFORE Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            KokQuestTheme {
                KokQuestAuthRoot()
            }
        }
    }
}

@Composable
private fun KokQuestAuthRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = currentUser!!.uid
        val displayName = currentUser!!.displayName
        // Scope ViewModel & Firestore listeners cleanly per authenticated Google UID
        key(uid) {
            KokQuestAuthenticatedShell(
                currentUserId = uid,
                displayName = displayName
            )
        }
    }
}

@Composable
private fun KokQuestAuthenticatedShell(
    currentUserId: String,
    displayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val ext = LocalKokQuestColors.current

    val kokQuestViewModel: KokQuestViewModel = viewModel(
        key = "kokquest_$currentUserId",
        factory = viewModelFactory {
            initializer {
                KokQuestViewModel(
                    repository = KokQuestRepository(context.applicationContext),
                    displayName = displayName
                )
            }
        }
    )

    val aiTutorViewModel: AiTutorViewModel = viewModel(
        key = "aitutor_$currentUserId",
        factory = viewModelFactory {
            initializer { AiTutorViewModel() }
        }
    )

    val uiState by kokQuestViewModel.uiState.collectAsStateWithLifecycle()
    val isSaving by kokQuestViewModel.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(KokQuestTab.LEARN) }
    var activeLesson by remember { mutableStateOf<Pair<LessonUnit, Boolean>?>(null) } // lesson + isReviewSession
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner, uiState.errorMessage) {
        val msg = uiState.statusBanner ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            kokQuestViewModel.clearBanner()
        }
    }

    // Return to Learn tab on system Back when on secondary tabs
    if (activeLesson == null && currentTab != KokQuestTab.LEARN) {
        BackHandler { currentTab = KokQuestTab.LEARN }
    }

    // Full-screen interactive Exercise Engine overlay
    val runningLesson = activeLesson
    if (runningLesson != null) {
        ExerciseEngineScreen(
            lesson = runningLesson.first,
            isReviewSession = runningLesson.second,
            hearts = uiState.profile.hearts,
            scriptMode = uiState.scriptMode,
            baseLanguage = uiState.baseLanguage,
            aiTutorViewModel = aiTutorViewModel,
            onMistake = { exId -> kokQuestViewModel.recordMistake(exId) },
            onComplete = { earnedXp, masteredIds ->
                kokQuestViewModel.completeLesson(
                    lessonId = runningLesson.first.lessonId,
                    earnedXp = earnedXp,
                    isReviewSession = runningLesson.second,
                    masteredIds = masteredIds
                )
                activeLesson = null
            },
            onClose = { activeLesson = null }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                StickyTopStatusBar(
                    streakDays = uiState.profile.streakDays,
                    xp = uiState.profile.xp,
                    hearts = uiState.profile.hearts,
                    scriptMode = uiState.scriptMode,
                    baseLanguage = uiState.baseLanguage,
                    onToggleScript = { kokQuestViewModel.setScriptMode(it) },
                    onSelectLanguage = { kokQuestViewModel.setBaseLanguage(it) },
                    onHeartsClicked = { currentTab = KokQuestTab.REVIEW },
                    onSignOutConfirmed = {
                        signOutFromKokQuest(credentialManager = credentialManager, scope = scope)
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        KokQuestTab.entries.forEach { tab ->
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
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ext.crimson,
                                    selectedTextColor = ext.crimson,
                                    indicatorColor = ext.crimsonSoft
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        KokQuestTab.entries.forEach { tab ->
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
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        KokQuestTab.LEARN -> {
                            LearnPathScreen(
                                uiState = uiState,
                                onStartLesson = { lesson ->
                                    if (uiState.profile.hearts <= 0L) {
                                        currentTab = KokQuestTab.REVIEW
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Out of hearts! Refill or review mistakes to continue.")
                                        }
                                    } else {
                                        activeLesson = lesson to false
                                    }
                                },
                                onOpenSongLesson = {
                                    currentTab = KokQuestTab.SONGS
                                },
                                onLockedNodeClicked = { lesson ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Complete earlier lessons to unlock '${lesson.lessonSubtitle.ifBlank { lesson.lessonId }}'!")
                                    }
                                }
                            )
                        }
                        KokQuestTab.SONGS -> {
                            SongsScreen(
                                songLessons = uiState.songLessons,
                                scriptMode = uiState.scriptMode,
                                baseLanguage = uiState.baseLanguage,
                                aiTutorViewModel = aiTutorViewModel,
                                onAwardBonusXp = { xp, missedId ->
                                    kokQuestViewModel.awardSongBonusXp(xp, missedId)
                                },
                                onSaveCustomizedTrack = { updated, onDone ->
                                    kokQuestViewModel.saveCustomizedSongTrack(updated, onDone)
                                }
                            )
                        }
                        KokQuestTab.REVIEW -> {
                            PracticeReviewScreen(
                                reviewExercises = uiState.reviewExercises,
                                hearts = uiState.profile.hearts,
                                scriptMode = uiState.scriptMode,
                                baseLanguage = uiState.baseLanguage,
                                onStartReviewSession = { reviewLesson ->
                                    activeLesson = reviewLesson to true
                                },
                                onRefillHearts = { kokQuestViewModel.refillHeartsForPractice() }
                            )
                        }
                        KokQuestTab.STUDIO -> {
                            DataStudioScreen(
                                contributions = uiState.contributions,
                                isSaving = isSaving,
                                scriptMode = uiState.scriptMode,
                                baseLanguage = uiState.baseLanguage,
                                onBulkImportJson = { json, onDone ->
                                    kokQuestViewModel.bulkImportJson(json, onDone)
                                },
                                onSubmitContribution = { r, b, e, bn, hi, d, tn, cn, nr, onDone ->
                                    kokQuestViewModel.submitContribution(r, b, e, bn, hi, d, tn, cn, nr, onDone)
                                },
                                onFlagContribution = { c, reason, onDone ->
                                    kokQuestViewModel.flagContribution(c, reason, onDone)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
