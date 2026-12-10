package app.codeg.android.feature.main

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.codeg.android.app.AppViewModel
import app.codeg.android.core.datastore.ServerProfile
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.feature.activity.ActivityScreen
import app.codeg.android.feature.projects.ProjectDetailScreen
import app.codeg.android.feature.projects.ProjectListScreen
import app.codeg.android.feature.search.SearchScreen
import app.codeg.android.feature.server.ServerEditorScreen
import app.codeg.android.feature.server.ServerListScreen
import app.codeg.android.feature.sessiondetail.SessionDetailScreen
import app.codeg.android.feature.sessions.LocalAttention
import app.codeg.android.feature.sessions.SessionListViewModel
import app.codeg.android.feature.settings.SettingsScreen
import app.codeg.android.feature.tags.TagsManagerScreen
import app.codeg.android.feature.tasks.TaskDetailScreen
import kotlinx.coroutines.launch

private const val ROUTE_SERVERS = "servers"
private const val ROUTE_EDITOR = "editor"
private const val ROUTE_NEW_TASK = "conversation_new"
private const val ROUTE_TAGS = "tags"
private const val ROUTE_PROJECTS = "projects"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_ACTIVITY = "activity"
private const val ROUTE_SETTINGS = "settings"

/** At this width the sidebar stops being a drawer and becomes a permanent pane. */
private const val PERMANENT_SIDEBAR_MIN_WIDTH_DP = 720

/** The permanent pane's width; the drawer on a phone caps at [SidebarWidth]. */
private val PermanentSidebarWidth = 320.dp

/**
 * The app shell: a sidebar of projects and conversations beside the chat.
 *
 * There is no bottom bar and no tab rail any more — the sidebar is the only
 * navigation surface, the way Mika's is. On a wide screen it sits permanently
 * on the leading edge; on a phone it slides out over the chat as a drawer. Both
 * forms share one `movableContentOf` slot, so the list keeps its scroll position
 * and fold state as it moves between them instead of being rebuilt.
 *
 * The chat pane is the [NavHost]. The conversation list is no longer a
 * destination, because the sidebar *is* that list; opening a conversation
 * pushes it into the pane and on a wide screen the sidebar stays beside it.
 */
@Composable
fun MainShell(appViewModel: AppViewModel, servers: List<ServerProfile>) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedProfile by appViewModel.selectedProfile.collectAsStateWithLifecycle()
    val wide = LocalConfiguration.current.screenWidthDp >= PERMANENT_SIDEBAR_MIN_WIDTH_DP

    // The sidebar's data lives here rather than in a screen, so the permanent pane
    // and the drawer read the same list and the chat pane never has to own it.
    val listViewModel: SessionListViewModel = hiltViewModel()
    val sections by listViewModel.sections.collectAsStateWithLifecycle()
    var collapsed by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var query by rememberSaveable { mutableStateOf("") }

    // The conversation currently in the pane, so the sidebar can mark it. Read off the
    // back stack rather than tracked separately, so a deep link marks the right row.
    val currentConversationId = remember(backStackEntry) {
        val route = backStackEntry?.destination?.route.orEmpty()
        if (route.startsWith("conversation/")) backStackEntry?.arguments?.getInt("id")?.takeIf { it > 0 } else null
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // Navigating anywhere closes the drawer on a phone, so the destination the user
    // picked is never left hidden behind it.
    LaunchedEffect(currentRoute) { if (!wide) drawerState.close() }

    // On a phone the drawer is the only way to reach the sidebar, so the chat pane's
    // root destination needs a way to open it. Null on a wide screen, where the
    // sidebar is already beside the chat and the leading slot stays a back arrow.
    val openSidebar: (() -> Unit)? = if (wide) null else ({ scope.launch { drawerState.open() } })

    // Handle incoming codeg:// deep links.
    val pendingLink by app.codeg.android.core.common.DeepLinkBus.pending.collectAsStateWithLifecycle()
    LaunchedEffect(pendingLink) {
        val route = pendingLink ?: return@LaunchedEffect
        when (route) {
            is app.codeg.android.core.common.DeepLinkRoute.OpenTab -> when (route.tab) {
                "projects", "folders" -> nav.navigate(ROUTE_PROJECTS)
                "activity" -> nav.navigate(ROUTE_ACTIVITY)
                "search" -> nav.navigate(ROUTE_SEARCH)
                "settings" -> nav.navigate(ROUTE_SETTINGS)
                else -> {}
            }
            is app.codeg.android.core.common.DeepLinkRoute.OpenConversation -> nav.navigate("conversation/${route.id}")
            is app.codeg.android.core.common.DeepLinkRoute.OpenProject -> nav.navigate("project/${route.id}")
            is app.codeg.android.core.common.DeepLinkRoute.OpenSettings -> nav.navigate(ROUTE_SETTINGS)
            is app.codeg.android.core.common.DeepLinkRoute.OpenTask -> nav.navigate("task/${route.id}")
        }
        app.codeg.android.core.common.DeepLinkBus.consume(route)
    }

    val sidebarContent: @Composable () -> Unit = {
        Sidebar(
            sections = sections,
            collapsed = collapsed,
            onToggleSection = { id -> collapsed = if (id in collapsed) collapsed - id else collapsed + id },
            serverName = selectedProfile?.name.orEmpty(),
            servers = servers,
            selectedServerId = selectedProfile?.id,
            onSelectServer = appViewModel::selectServer,
            onManageServers = { nav.navigate(ROUTE_SERVERS) },
            query = query,
            onQueryChange = { query = it },
            onNewTask = { nav.navigate(ROUTE_NEW_TASK) },
            onNewTaskInFolder = { folderId ->
                if (folderId > 0) nav.navigate("$ROUTE_NEW_TASK?folderId=$folderId") else nav.navigate(ROUTE_NEW_TASK)
            },
            onOpenConversation = { conv -> nav.navigate("conversation/${conv.id}") },
            onOpenSettings = { nav.navigate(ROUTE_SETTINGS) },
            onOpenSearch = { nav.navigate(ROUTE_SEARCH) },
            onOpenActivity = { nav.navigate(ROUTE_ACTIVITY) },
            onOpenTags = { nav.navigate(ROUTE_TAGS) },
            currentConversationId = currentConversationId,
            permanent = wide,
        )
    }
    // One slot for both forms: moving the sidebar between the permanent pane and the
    // drawer keeps its remembered state instead of tearing it down and rebuilding.
    val latestSidebar = rememberUpdatedState(sidebarContent)
    val sidebar = remember { movableContentOf { latestSidebar.value() } }
    val paneContent: @Composable () -> Unit = {
        ChatPane(nav, appViewModel, servers, selectedProfile?.id, openSidebar)
    }
    val latestPane = rememberUpdatedState(paneContent)
    val pane = remember { movableContentOf { latestPane.value() } }

    val capabilities by appViewModel.capabilities.collectAsStateWithLifecycle()
    val versionNotice = ServerVersionNotice.of(capabilities)
    val attention by appViewModel.attention.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalAttention provides attention) {
        Column(Modifier.fillMaxSize().background(CodegTheme.colors.bg)) {
            if (versionNotice != null) {
                ServerVersionBanner(
                    versionNotice,
                    onRetry = appViewModel::retryServerVersion,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(if (versionNotice != null) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier),
            ) {
                if (wide) {
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.width(PermanentSidebarWidth).fillMaxHeight().clipToBounds()) { sidebar() }
                        Box(Modifier.width(1.dp).fillMaxHeight().background(CodegTheme.colors.hair))
                        Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) { pane() }
                    }
                } else {
                    ModalNavigationDrawer(
                        drawerContent = { sidebar() },
                        drawerState = drawerState,
                        scrimColor = CodegTheme.colors.floatShadow.copy(alpha = 0.28f),
                    ) {
                        pane()
                    }
                }
            }
        }
    }
}

/**
 * The chat pane: every destination that is not the sidebar itself.
 *
 * The start destination is a fresh chat rather than a list, because the sidebar
 * already is the list.
 */
@Composable
private fun ChatPane(
    nav: NavHostController,
    appViewModel: AppViewModel,
    servers: List<ServerProfile>,
    selectedServerId: String?,
    openSidebar: (() -> Unit)?,
) {
    NavHost(
        navController = nav,
        startDestination = ROUTE_NEW_TASK,
        modifier = Modifier.fillMaxSize(),
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(260)) + fadeIn(tween(260))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(260)) + fadeOut(tween(260))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(260)) + fadeIn(tween(260))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(260)) + fadeOut(tween(260))
        },
    ) {
        composable(ROUTE_PROJECTS) {
            ProjectListScreen(onOpenFolder = { id -> nav.navigate("project/$id") })
        }
        composable(ROUTE_ACTIVITY) {
            ActivityScreen(
                onOpenConversation = { id -> nav.navigate("conversation/$id") },
                onOpenTask = { id -> nav.navigate("task/$id") },
                onOpenTaskConversation = { id, taskId -> nav.navigate("conversation/$id?taskId=$taskId") },
            )
        }
        composable(ROUTE_SEARCH) {
            SearchScreen(onOpenConversation = { id -> nav.navigate("conversation/$id") })
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen()
        }

        composable(
            route = "conversation/{id}?taskId={taskId}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("taskId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) {
            SessionDetailScreen(
                onBack = { nav.popBackStack() },
                onOpenSession = { folderId -> nav.navigate("$ROUTE_NEW_TASK?folderId=$folderId") },
                onOpenConversation = { id -> nav.navigate("conversation/$id") },
                onManageTags = { nav.navigate(ROUTE_TAGS) },
            )
        }
        composable(
            route = "$ROUTE_NEW_TASK?folderId={folderId}",
            arguments = listOf(
                navArgument("folderId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) {
            // The start destination has nothing to go back to — popping it would
            // leave the pane empty — so its leading slot opens the sidebar instead.
            // Once a new task is pushed on top of it there is a real back stack again.
            val isRoot = nav.previousBackStackEntry == null
            SessionDetailScreen(
                onBack = { nav.popBackStack() },
                onOpenSession = { folderId -> nav.navigate("$ROUTE_NEW_TASK?folderId=$folderId") },
                onOpenConversation = { id -> nav.navigate("conversation/$id") },
                onManageTags = { nav.navigate(ROUTE_TAGS) },
                onOpenSidebar = if (isRoot) openSidebar else null,
            )
        }

        composable(
            route = "project/{folderId}",
            arguments = listOf(navArgument("folderId") { type = NavType.IntType }),
        ) {
            ProjectDetailScreen(
                onBack = { nav.popBackStack() },
                onOpenTask = { id -> nav.navigate("task/$id") },
                onOpenTaskConversation = { id, taskId -> nav.navigate("conversation/$id?taskId=$taskId") },
            )
        }

        composable(
            route = "task/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) {
            TaskDetailScreen(
                onBack = { nav.popBackStack() },
                onOpenConversation = { id, taskId -> nav.navigate("conversation/$id?taskId=$taskId") },
            )
        }

        composable(ROUTE_TAGS) {
            TagsManagerScreen(onBack = { nav.popBackStack() })
        }

        composable(ROUTE_SERVERS) {
            ServerListScreen(
                servers = servers,
                selectedId = selectedServerId,
                onSelect = appViewModel::selectServer,
                onDelete = appViewModel::deleteServer,
                onAdd = { nav.navigate(ROUTE_EDITOR) },
                onEdit = { id -> nav.navigate("$ROUTE_EDITOR?serverId=$id") },
                onBack = { nav.popBackStack() },
            )
        }
        composable(
            route = "$ROUTE_EDITOR?serverId={serverId}",
            arguments = listOf(
                navArgument("serverId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) {
            ServerEditorScreen(onDone = { nav.popBackStack() })
        }
    }
}
