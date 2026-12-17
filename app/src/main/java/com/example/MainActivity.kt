package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.PlayUpdateController
import com.example.core.PlayUpdateState
import com.example.core.configureAppCheck
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.PortfolioRepository
import com.example.ui.components.toPersianDigits
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.GeminiAssistantScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.AliAmrollahiTheme
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioViewModel

private sealed class AppTab(
    val route: String,
    val labelFa: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    // 5 Core Website Tabs elevated into Bottom NavigationBar
    data object Home : AppTab("home", "خانه", "Home", Icons.Rounded.Home, Icons.Outlined.Home)
    data object About : AppTab("about", "درباره من", "About", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
    data object Projects : AppTab("projects", "پروژه‌ها", "Projects", Icons.Rounded.Code, Icons.Outlined.Code)
    data object Skills : AppTab("skills", "مهارت‌ها", "Skills", Icons.Rounded.Build, Icons.Outlined.Build)
    data object Contact : AppTab("contact", "تماس", "Contact", Icons.Rounded.MailOutline, Icons.Outlined.MailOutline)

    // Utility & AI Tabs pinned cleanly in the Top Bar (and all 8 in NavigationRail on tablets)
    data object Gemini : AppTab("gemini", "جمنای", "Gemini", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
    data object Guide : AppTab("guide", "راهنما", "Guide", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories)
    data object Settings : AppTab("settings", "تنظیمات", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

private val websiteBottomTabs = listOf(
    AppTab.Home,
    AppTab.About,
    AppTab.Projects,
    AppTab.Skills,
    AppTab.Contact
)

private val utilityTopTabs = listOf(
    AppTab.Gemini,
    AppTab.Guide,
    AppTab.Settings
)

private val allAppTabs = websiteBottomTabs + utilityTopTabs

class MainActivity : ComponentActivity() {

    private lateinit var playUpdateController: PlayUpdateController

    private val updateFlowLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { _ ->
        // Flexible update progress & completion are tracked via InstallStateUpdatedListener.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        playUpdateController = PlayUpdateController(applicationContext)
        playUpdateController.registerListener()
        playUpdateController.checkForUpdate(
            currentVersionCode = BuildConfig.VERSION_CODE,
            launcher = updateFlowLauncher,
            autoStartFlexible = true
        )

        val repository = PortfolioRepository()
        val preferences = UserPreferencesRepository(applicationContext)
        val geminiRepository = GeminiAiRepository()

        setContent {
            val viewModel: PortfolioViewModel = viewModel(
                factory = PortfolioViewModel.Factory(repository, preferences, geminiRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val playUpdateState by playUpdateController.state.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = if (uiState.settings.followSystemTheme) systemDark else uiState.settings.darkMode

            AliAmrollahiTheme(
                darkTheme = useDarkTheme,
                dynamicColor = uiState.settings.dynamicColors,
                language = uiState.settings.language
            ) {
                PortfolioAppShell(
                    viewModel = viewModel,
                    useDarkTheme = useDarkTheme,
                    playUpdateState = playUpdateState,
                    onCheckPlayUpdate = {
                        playUpdateController.checkForUpdate(
                            currentVersionCode = BuildConfig.VERSION_CODE,
                            launcher = updateFlowLauncher,
                            autoStartFlexible = true
                        )
                    },
                    onInstallDownloadedUpdate = {
                        playUpdateController.completeDownloadedUpdate()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::playUpdateController.isInitialized) {
            playUpdateController.resumeIfDownloaded(updateFlowLauncher)
        }
    }

    override fun onDestroy() {
        if (::playUpdateController.isInitialized) {
            playUpdateController.unregisterListener()
        }
        super.onDestroy()
    }
}

@Composable
private fun PortfolioAppShell(
    viewModel: PortfolioViewModel,
    useDarkTheme: Boolean,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit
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

    fun navigateToWebsitePageTab(page: WebsitePage) {
        val targetRoute = when (page) {
            WebsitePage.HOME -> AppTab.Home.route
            WebsitePage.ABOUT -> AppTab.About.route
            WebsitePage.PROJECTS -> AppTab.Projects.route
            WebsitePage.SKILLS -> AppTab.Skills.route
            WebsitePage.CONTACT -> AppTab.Contact.route
        }
        navigateToTab(targetRoute)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    CompactAppTopBar(
                        isEnglish = isEnglish,
                        currentRoute = currentDestination?.route,
                        onBrandClick = { navigateToTab(AppTab.Home.route) },
                        onSelectUtilityTab = { tab -> navigateToTab(tab.route) }
                    )
                    AnimatedVisibility(visible = playUpdateState is PlayUpdateState.DownloadedReadyToInstall) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = SolarAmber)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isEnglish) "New update ready!" else "نسخه جدید آماده نصب است",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = onInstallDownloadedUpdate,
                                    colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isEnglish) "Install" else "نصب", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        websiteBottomTabs.forEach { tab ->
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
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        allAppTabs.forEach { tab ->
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
                    startDestination = AppTab.Home.route,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        if (reducedMotion) EnterTransition.None else fadeIn(tween(180))
                    },
                    exitTransition = {
                        if (reducedMotion) ExitTransition.None else fadeOut(tween(150))
                    }
                ) {
                    composable(AppTab.Home.route) {
                        WebsiteScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onOpenPageTab = { navigateToWebsitePageTab(it) },
                            onToggleSourceMode = { viewModel.toggleSourceMode() },
                            onReload = { viewModel.reloadWebsite() },
                            onProgressChange = { viewModel.updateWebProgress(it) }
                        )
                    }

                    composable(AppTab.About.route) {
                        AboutScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            playUpdateState = playUpdateState,
                            onCheckPlayUpdate = onCheckPlayUpdate,
                            onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                            onNavigatePageTab = { navigateToWebsitePageTab(it) }
                        )
                    }

                    composable(AppTab.Projects.route) {
                        ProjectsScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onRefreshRepos = { viewModel.refreshGitHubRepos() },
                            onNavigatePageTab = { navigateToWebsitePageTab(it) }
                        )
                    }

                    composable(AppTab.Skills.route) {
                        SkillsScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onOpenGeminiTab = { navigateToTab(AppTab.Gemini.route) },
                            onNavigatePageTab = { navigateToWebsitePageTab(it) }
                        )
                    }

                    composable(AppTab.Contact.route) {
                        ContactScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onOpenGeminiTab = { navigateToTab(AppTab.Gemini.route) },
                            onNavigatePageTab = { navigateToWebsitePageTab(it) }
                        )
                    }

                    composable(AppTab.Gemini.route) {
                        GeminiAssistantScreen(
                            uiState = uiState,
                            onSendPrompt = { viewModel.askGemini(it) },
                            onClearChat = { viewModel.clearAiConversation() }
                        )
                    }

                    composable(AppTab.Guide.route) {
                        GuideScreen(
                            uiState = uiState,
                            onOpenHomeTab = { navigateToTab(AppTab.Home.route) },
                            onOpenGeminiTab = { navigateToTab(AppTab.Gemini.route) }
                        )
                    }

                    composable(AppTab.Settings.route) {
                        SettingsScreen(
                            uiState = uiState,
                            playUpdateState = playUpdateState,
                            onCheckPlayUpdate = onCheckPlayUpdate,
                            onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                            onOpenGeminiTab = { navigateToTab(AppTab.Gemini.route) },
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
                }
            }
        }
    }
}

@Composable
private fun CompactAppTopBar(
    isEnglish: Boolean,
    currentRoute: String?,
    onBrandClick: () -> Unit,
    onSelectUtilityTab: (AppTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBrandClick,
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SolarAmber,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ElectricBolt,
                            contentDescription = null,
                            tint = Color(0xFF071426),
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (isEnglish) "v${BuildConfig.VERSION_NAME}" else "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GridCyan
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                utilityTopTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val label = if (isEnglish) tab.labelEn else tab.labelFa
                    Surface(
                        onClick = { onSelectUtilityTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SolarAmber.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) SolarAmber else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_nav_${tab.route}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label,
                                tint = if (selected) SolarAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) SolarAmber else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
