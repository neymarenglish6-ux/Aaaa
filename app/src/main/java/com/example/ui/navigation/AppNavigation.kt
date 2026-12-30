package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesomeMosaic
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.SetupRequiredJobDialog
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.EffectsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.PromptStudioScreen
import com.example.ui.screens.StudioHubScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.StudioViewModel

object Routes {
    const val HOME = "home"
    const val CREATE = "create"
    const val TEMPLATES = "templates"
    const val EDITOR = "editor"
    const val STUDIO = "studio"
    const val EFFECTS = "effects"
    const val PROMPT_STUDIO = "prompt_studio"
    const val PROJECTS = "projects"
    const val ACCOUNT = "account"
    const val ADMIN = "admin"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val primaryTabs = listOf(
    NavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(Routes.CREATE, "Create", Icons.Filled.AddBox, Icons.Outlined.AddBox),
    NavTab(Routes.TEMPLATES, "Templates", Icons.Filled.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic),
    NavTab(Routes.EDITOR, "Editor", Icons.Filled.Tune, Icons.Outlined.Tune),
    NavTab(Routes.STUDIO, "Studio", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
)

@Composable
fun CricketMotionNavHost(viewModel: StudioViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val createTabIndex by viewModel.createTabIndex.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val latestSetupJob by viewModel.latestSetupJob.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    fun goTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBase)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBase,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianVoid,
                        tonalElevation = 0.dp,
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { goTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = StudioSurfaceElevated,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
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
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianVoid,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { goTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = StudioSurfaceElevated,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                ),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            templates = templates,
                            projects = projects,
                            userProfile = userProfile,
                            onUploadPhotoReady = { uri ->
                                viewModel.updateDraft { it.copy(mediaUri = uri, mode = "PHOTO_TO_VIDEO") }
                                viewModel.setCreateTab(0)
                                goTopLevel(Routes.CREATE)
                            },
                            onOpenCreateTab = { idx ->
                                viewModel.setCreateTab(idx)
                                goTopLevel(Routes.CREATE)
                            },
                            onOpenTemplates = { goTopLevel(Routes.TEMPLATES) },
                            onOpenEffects = { navController.navigate(Routes.EFFECTS) },
                            onOpenPromptStudio = { navController.navigate(Routes.PROMPT_STUDIO) },
                            onOpenEditor = { goTopLevel(Routes.EDITOR) },
                            onOpenProjects = { navController.navigate(Routes.PROJECTS) },
                            onOpenAccount = { navController.navigate(Routes.ACCOUNT) },
                            onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                            onApplyTemplate = { tpl ->
                                viewModel.applyTemplate(tpl)
                                viewModel.setCreateTab(0)
                                goTopLevel(Routes.CREATE)
                            },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenProject = { proj ->
                                viewModel.openProjectInEditor(proj)
                                goTopLevel(Routes.EDITOR)
                            },
                        )
                    }

                    composable(Routes.CREATE) {
                        CreateScreen(
                            draft = draft,
                            selectedTab = createTabIndex,
                            aiState = aiState,
                            onSelectTab = viewModel::setCreateTab,
                            onUpdateDraft = viewModel::updateDraft,
                            onToggleEffect = viewModel::toggleEffect,
                            onEnhancePrompt = viewModel::enhancePromptWithAi,
                            onGenerateStory = viewModel::generateStoryBreakdown,
                            onSaveDraft = { viewModel.saveCurrentDraft() },
                            onSubmitGenerate = viewModel::submitVideoGenerationRequest,
                            onOpenEditor = { goTopLevel(Routes.EDITOR) },
                        )
                    }

                    composable(Routes.TEMPLATES) {
                        TemplatesScreen(
                            templates = templates,
                            favoriteIds = userProfile.favoriteTemplateIds,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onApplyTemplate = { tpl ->
                                viewModel.applyTemplate(tpl)
                                viewModel.setCreateTab(0)
                                goTopLevel(Routes.CREATE)
                            },
                        )
                    }

                    composable(Routes.EDITOR) {
                        VideoEditorScreen(
                            draft = draft,
                            userProfile = userProfile,
                            onUpdateDraft = viewModel::updateDraft,
                            onToggleEffect = viewModel::toggleEffect,
                            onSaveProject = { viewModel.saveCurrentDraft() },
                            onNotify = { msg -> viewModel.showMessage(msg) },
                        )
                    }

                    composable(Routes.STUDIO) {
                        StudioHubScreen(
                            projectsCount = projects.size,
                            jobsCount = jobs.size,
                            reportsCount = reports.size,
                            onOpenPromptStudio = { navController.navigate(Routes.PROMPT_STUDIO) },
                            onOpenEffects = { navController.navigate(Routes.EFFECTS) },
                            onOpenProjects = { navController.navigate(Routes.PROJECTS) },
                            onOpenAccount = { navController.navigate(Routes.ACCOUNT) },
                            onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                        )
                    }

                    composable(Routes.EFFECTS) {
                        EffectsScreen(
                            draft = draft,
                            onToggleEffect = viewModel::toggleEffect,
                            onClearEffects = { viewModel.updateDraft { it.copy(selectedEffects = emptySet()) } },
                            onApplyToEditor = { goTopLevel(Routes.EDITOR) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.PROMPT_STUDIO) {
                        PromptStudioScreen(
                            draft = draft,
                            aiState = aiState,
                            onUpdateDraft = viewModel::updateDraft,
                            onEnhancePrompt = viewModel::enhancePromptWithAi,
                            onSendToCreate = {
                                viewModel.setCreateTab(0)
                                goTopLevel(Routes.CREATE)
                            },
                            onNotify = { viewModel.showMessage(it) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.PROJECTS) {
                        ProjectsScreen(
                            projects = projects,
                            jobs = jobs,
                            onCreateNew = {
                                viewModel.startNewDraft()
                                viewModel.setCreateTab(0)
                                goTopLevel(Routes.CREATE)
                            },
                            onOpenProject = { proj ->
                                viewModel.openProjectInEditor(proj)
                                goTopLevel(Routes.EDITOR)
                            },
                            onDuplicateProject = viewModel::duplicateProject,
                            onDeleteProject = viewModel::deleteProject,
                            onRetryJob = viewModel::retryJob,
                            onDeleteJob = viewModel::deleteJob,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.ACCOUNT) {
                        AccountScreen(
                            userProfile = userProfile,
                            projectsCount = projects.size,
                            onUpdateName = viewModel::updateDisplayName,
                            onSwitchPlan = viewModel::switchPlan,
                            onSubmitReport = viewModel::submitReport,
                            onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                            onOpenFavorites = { goTopLevel(Routes.TEMPLATES) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminScreen(
                            templates = templates,
                            jobs = jobs,
                            reports = reports,
                            userProfile = userProfile,
                            onUnlock = viewModel::unlockAdmin,
                            onLock = viewModel::lockAdmin,
                            onAddTemplate = viewModel::addAdminTemplate,
                            onDeleteTemplate = viewModel::deleteTemplate,
                            onAdjustCredits = viewModel::adjustCredits,
                            onResolveReport = viewModel::resolveReport,
                            onUpdateProviderNote = viewModel::updateProviderLabel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }

    latestSetupJob?.let { job ->
        SetupRequiredJobDialog(
            job = job,
            onDismiss = viewModel::clearLatestSetupJob,
            onOpenEditor = {
                viewModel.clearLatestSetupJob()
                goTopLevel(Routes.EDITOR)
            },
            onViewJobs = {
                viewModel.clearLatestSetupJob()
                navController.navigate(Routes.PROJECTS)
            },
        )
    }
}
