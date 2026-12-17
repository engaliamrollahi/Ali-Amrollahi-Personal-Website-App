package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.repository.PortfolioRepository
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.AliAmrollahiTheme
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioViewModel

private sealed class AppTab(
    val route: String,
    val labelFa: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Website : AppTab("website", "وب‌سایت", "Website", Icons.Rounded.Language, Icons.Outlined.Language)
    data object Projects : AppTab("projects", "پروژه‌ها", "Projects", Icons.Rounded.Code, Icons.Outlined.Code)
    data object Guide : AppTab("guide", "راهنما", "Guide", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories)
    data object Settings : AppTab("settings", "تنظیمات", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
    data object About : AppTab("about", "درباره من", "About", Icons.Rounded.Info, Icons.Outlined.Info)
}

private val appTabs = listOf(
    AppTab.Website,
    AppTab.Projects,
    AppTab.Guide,
    AppTab.Settings,
    AppTab.About
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = PortfolioRepository()
        val preferences = UserPreferencesRepository(applicationContext)

        setContent {
            val viewModel: PortfolioViewModel = viewModel(
                factory = PortfolioViewModel.Factory(repository, preferences)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = if (uiState.settings.followSystemTheme) systemDark else uiState.settings.darkMode

            AliAmrollahiTheme(
                darkTheme = useDarkTheme,
                dynamicColor = uiState.settings.dynamicColors,
                language = uiState.settings.language
            ) {
                PortfolioAppShell(
                    viewModel = viewModel,
                    useDarkTheme = useDarkTheme
                )
            }
        }
    }
}

@Composable
private fun PortfolioAppShell(
    viewModel: PortfolioViewModel,
    useDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val reducedMotion = uiState.settings.reducedMotion

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = if (isEnglish) tab.labelEn else tab.labelFa
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SolarAmber,
                                    selectedTextColor = SolarAmber,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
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
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = if (isEnglish) tab.labelEn else tab.labelFa
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppTab.Website.route,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        if (reducedMotion) EnterTransition.None else fadeIn(tween(180))
                    },
                    exitTransition = {
                        if (reducedMotion) ExitTransition.None else fadeOut(tween(150))
                    }
                ) {
                    composable(AppTab.Website.route) {
                        WebsiteScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onSelectPage = { viewModel.selectWebsitePage(it) },
                            onUrlNavigated = { viewModel.syncPageFromUrl(it) },
                            onToggleSourceMode = { viewModel.toggleSourceMode() },
                            onReload = { viewModel.reloadWebsite() },
                            onProgressChange = { viewModel.updateWebProgress(it) }
                        )
                    }

                    composable(AppTab.Projects.route) {
                        ProjectsScreen(
                            uiState = uiState,
                            onRefreshRepos = { viewModel.refreshGitHubRepos() },
                            onOpenWebsiteProjects = {
                                viewModel.selectWebsitePage(WebsitePage.PROJECTS)
                                navigateToTab(AppTab.Website.route)
                            }
                        )
                    }

                    composable(AppTab.Guide.route) {
                        GuideScreen(
                            uiState = uiState,
                            onOpenWebsiteTab = { navigateToTab(AppTab.Website.route) }
                        )
                    }

                    composable(AppTab.Settings.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onSetSourceMode = { viewModel.setSourceMode(it) },
                            onSetLanguage = { viewModel.setLanguage(it) },
                            onSetDarkMode = { viewModel.setDarkMode(it) },
                            onSetFollowSystem = { viewModel.setFollowSystemTheme(it) },
                            onSetDynamicColors = { viewModel.setDynamicColors(it) },
                            onSetEnableJs = { viewModel.setEnableJavaScript(it) },
                            onSetAutoSyncRepos = { viewModel.setAutoSyncRepos(it) },
                            onSetReducedMotion = { viewModel.setReducedMotion(it) },
                            onResetSettings = { viewModel.resetSettings() }
                        )
                    }

                    composable(AppTab.About.route) {
                        AboutScreen(uiState = uiState)
                    }
                }
            }
        }
    }
}
