package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.security.configureAppCheck
import com.example.ui.components.AccountSettingsSheet
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.SupportSheet
import com.example.ui.components.UniSyncDrawerContent
import com.example.ui.screens.EntryScreen
import com.example.ui.screens.GpaScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.theme.UniSyncTheme
import com.example.ui.viewmodel.UniSyncViewModel
import kotlinx.coroutines.launch

private const val ROUTE_ROADMAP = "roadmap"
private const val ROUTE_GPA = "gpa"
private const val ROUTE_STUDY_HUB = "study_hub"
private const val ROUTE_SCHEDULE = "schedule"

class MainActivity : ComponentActivity() {

    private val viewModel: UniSyncViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        viewModel.handleIncomingUri(intent?.data)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val layoutDirection = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                UniSyncTheme(
                    role = state.prefs.role,
                    darkTheme = state.prefs.isDarkMode,
                    isRtlScript = state.language.isRtl
                ) {
                    UniSyncRootApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingUri(intent.data)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UniSyncRootApp(viewModel: UniSyncViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showLanguageSheet by rememberSaveable { mutableStateOf(false) }
    var showSupportSheet by rememberSaveable { mutableStateOf(false) }
    var showAccountSettingsSheet by rememberSaveable { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !state.prefs.hasEnteredWorkspace || drawerState.isOpen,
        drawerContent = {
            UniSyncDrawerContent(
                strings = state.strings,
                currentLanguage = state.language,
                role = state.prefs.role,
                isDarkMode = state.prefs.isDarkMode,
                authSession = state.prefs.authSession,
                onOpenAccountSettings = { showAccountSettingsSheet = true },
                onOpenLanguagePicker = { showLanguageSheet = true },
                onOpenSupport = { showSupportSheet = true },
                onRoleChange = viewModel::setRole,
                onToggleDarkMode = viewModel::setDarkMode,
                onBackToEntry = viewModel::returnToEntry,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        if (!state.prefs.hasEnteredWorkspace) {
            EntryScreen(
                strings = state.strings,
                currentLanguage = state.language,
                selectedRole = state.prefs.role,
                authFeedback = state.authFeedback,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onOpenSupport = { showSupportSheet = true },
                onOpenLanguage = { showLanguageSheet = true },
                onSelectRole = viewModel::setRole,
                onSignInEntra = { viewModel.launchMicrosoftEntraSignIn(context) },
                onEnterWorkspace = viewModel::enterWorkspace
            )
        } else {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_ROADMAP

            BackHandler(enabled = true) {
                if (currentRoute != ROUTE_ROADMAP) {
                    navController.navigate(ROUTE_ROADMAP) {
                        popUpTo(ROUTE_ROADMAP) { inclusive = false }
                        launchSingleTop = true
                    }
                } else {
                    viewModel.returnToEntry()
                }
            }

            val tabs = listOf(
                Triple(ROUTE_ROADMAP, state.strings.navRoadmap, Icons.Default.AccountTree),
                Triple(ROUTE_GPA, state.strings.navGpa, Icons.Default.Calculate),
                Triple(ROUTE_STUDY_HUB, state.strings.navStudyHub, Icons.Default.AutoStories),
                Triple(ROUTE_SCHEDULE, state.strings.navSchedule, Icons.Default.CalendarMonth)
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = state.strings.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("workspace_drawer_button")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showSupportSheet = true },
                                    modifier = Modifier.testTag("workspace_support_button")
                                ) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = state.strings.support)
                                }
                                IconButton(
                                    onClick = { showLanguageSheet = true },
                                    modifier = Modifier.testTag("workspace_language_button")
                                ) {
                                    Icon(Icons.Default.Language, contentDescription = state.strings.language)
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar {
                                tabs.forEach { (route, label, icon) ->
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = {
                                            navController.navigate(route) {
                                                popUpTo(ROUTE_ROADMAP) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_tab_$route")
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
                        if (useRail) {
                            NavigationRail {
                                tabs.forEach { (route, label, icon) ->
                                    NavigationRailItem(
                                        selected = currentRoute == route,
                                        onClick = {
                                            navController.navigate(route) {
                                                popUpTo(ROUTE_ROADMAP) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("rail_tab_$route")
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_ROADMAP
                            ) {
                                composable(ROUTE_ROADMAP) {
                                    RoadmapScreen(
                                        strings = state.strings,
                                        isArabic = state.language.isRtl,
                                        role = state.prefs.role,
                                        courses = state.courses,
                                        onUpdateStatus = viewModel::updateCourseStatus,
                                        onUpdateNote = viewModel::updateCourseNote
                                    )
                                }
                                composable(ROUTE_GPA) {
                                    GpaScreen(
                                        strings = state.strings,
                                        gpaCourses = state.gpaCourses,
                                        semesterGpa = state.semesterGpa,
                                        cumulativeGpa = state.cumulativeGpa,
                                        semesterCredits = state.semesterCredits,
                                        priorCredits = state.prefs.priorCredits,
                                        priorGpa = state.prefs.priorGpa,
                                        onAddCourse = viewModel::addGpaCourse,
                                        onUpdateCourse = viewModel::updateGpaCourse,
                                        onDeleteCourse = viewModel::deleteGpaCourse,
                                        onUpdatePrior = viewModel::updatePriorAcademic,
                                        onSyncRoadmap = viewModel::syncGpaFromRoadmap
                                    )
                                }
                                composable(ROUTE_STUDY_HUB) {
                                    StudyHubScreen(
                                        strings = state.strings,
                                        bookSections = state.bookSections,
                                        selectedBookId = state.selectedBookId,
                                        chatMessages = state.chatMessages,
                                        aiUiState = state.aiUiState,
                                        pomodoroPhase = state.pomodoroPhase,
                                        pomodoroSecondsLeft = state.pomodoroSecondsLeft,
                                        isPomodoroRunning = state.isPomodoroRunning,
                                        completedPomodoros = state.prefs.completedPomodoros,
                                        onSelectBook = viewModel::selectBook,
                                        onAddBookSection = viewModel::addBookSection,
                                        onAskQuestion = viewModel::askBookOnlyAssistant,
                                        onSelectPomodoroPhase = viewModel::selectPomodoroPhase,
                                        onTogglePomodoro = viewModel::togglePomodoro,
                                        onResetPomodoro = viewModel::resetPomodoro
                                    )
                                }
                                composable(ROUTE_SCHEDULE) {
                                    ScheduleScreen(
                                        strings = state.strings,
                                        role = state.prefs.role,
                                        deadlines = state.deadlines,
                                        onAddDeadline = viewModel::addDeadline,
                                        onToggleDeadline = viewModel::toggleDeadline,
                                        onDeleteDeadline = viewModel::deleteDeadline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        LanguagePickerSheet(
            strings = state.strings,
            selectedCode = state.language.code,
            onSelectLanguage = viewModel::setLanguage,
            onDismiss = { showLanguageSheet = false }
        )
    }

    if (showSupportSheet) {
        SupportSheet(
            strings = state.strings,
            onDismiss = { showSupportSheet = false }
        )
    }

    if (showAccountSettingsSheet) {
        AccountSettingsSheet(
            strings = state.strings,
            role = state.prefs.role,
            isDarkMode = state.prefs.isDarkMode,
            authSession = state.prefs.authSession,
            onRoleChange = viewModel::setRole,
            onToggleDarkMode = viewModel::setDarkMode,
            onSignInEntra = { viewModel.launchMicrosoftEntraSignIn(context) },
            onSignOut = viewModel::signOut,
            onDismiss = { showAccountSettingsSheet = false }
        )
    }
}
