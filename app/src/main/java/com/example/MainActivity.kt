package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutGoogle
import com.example.data.MathRepository
import com.example.ui.screens.ArenaHomeScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchPlayScreen
import com.example.ui.screens.MatchResultScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.SkyCanvas
import com.example.ui.theme.ToanRankTheme
import com.example.ui.viewmodel.ToanRankViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    ARENA("arena", R.string.tab_arena, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    LEADERBOARD("leaderboard", R.string.tab_leaderboard, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("profile", R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            ToanRankTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedArenaApp(
                currentUserId = uid,
                suggestedDisplayName = user.displayName,
            )
        }
    }
}

@Composable
private fun AuthenticatedArenaApp(
    currentUserId: String,
    suggestedDisplayName: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: ToanRankViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ToanRankViewModel(
                    repository = MathRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = suggestedDisplayName,
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val historyState by vm.historyState.collectAsStateWithLifecycle()
    val selectedGrade by vm.leaderboardGradeFilter.collectAsStateWithLifecycle()
    val matchState by vm.matchState.collectAsStateWithLifecycle()
    val resultSummary by vm.resultSummary.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val isSavingProfile by vm.isSavingProfile.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.ARENA) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    when {
        matchState.active -> {
            MatchPlayScreen(
                state = matchState,
                onSelectAnswer = vm::submitAnswer,
                onUseFiftyFifty = vm::useFiftyFifty,
                onUseExtraTime = vm::useExtraTime,
                onUseSkip = vm::useSkip,
                onNextOrFinish = vm::advanceOrFinish,
                onAbandon = vm::abandonMatch,
            )
        }

        resultSummary != null -> {
            val summary = resultSummary!!
            MatchResultScreen(
                summary = summary,
                onPlayAgain = {
                    vm.startMatch(summary.mode, summary.topic, summary.gradeFilter)
                },
                onBackHome = {
                    vm.clearResultSummary()
                    currentTab = MainTab.ARENA
                },
            )
        }

        else -> {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SkyCanvas)
            ) {
                val useRail = maxWidth >= 680.dp

                Scaffold(
                    containerColor = SkyCanvas,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = CrispWhite,
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 2.dp,
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AzurePrimary,
                                            selectedTextColor = AzurePrimary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = CrispWhite,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AzurePrimary,
                                            selectedTextColor = AzurePrimary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        ),
                                        modifier = Modifier.testTag("rail_${tab.route}"),
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                MainTab.ARENA -> ArenaHomeScreen(
                                    profileState = profileState,
                                    onRetryProfile = { vm.ensureProfileInitialized(force = true) },
                                    onStartMatch = { mode, topic, grade ->
                                        vm.startMatch(mode, topic, grade)
                                    },
                                )

                                MainTab.LEADERBOARD -> LeaderboardScreen(
                                    leaderboardState = leaderboardState,
                                    selectedGrade = selectedGrade,
                                    currentUserId = currentUserId,
                                    onSelectGrade = vm::setLeaderboardGradeFilter,
                                )

                                MainTab.PROFILE -> ProfileScreen(
                                    profileState = profileState,
                                    historyState = historyState,
                                    isSaving = isSavingProfile,
                                    onSavePreferences = vm::saveProfilePreferences,
                                    onDeleteMatch = vm::deleteMatchRecord,
                                    onSignOut = {
                                        signOutGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
