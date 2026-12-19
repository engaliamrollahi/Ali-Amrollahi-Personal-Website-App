package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.ExperienceScreen
import com.example.ui.screens.GeminiAssistantScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.PublicationsScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.AliAmrollahiTheme
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioViewModel
import kotlinx.coroutines.launch

private sealed class AppDestination(
    val route: String,
    val labelFa: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val websitePage: WebsitePage? = null
) {
    // Exact 8 Website <nav class="main-nav"> tabs
    data object Profile : AppDestination("profile", "معرفی", "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, WebsitePage.PROFILE)
    data object Education : AppDestination("education", "تحصیلات", "Education", Icons.Rounded.School, Icons.Outlined.School, WebsitePage.EDUCATION)
    data object Experience : AppDestination("experience", "سوابق", "Experience", Icons.Rounded.Work, Icons.Outlined.WorkOutline, WebsitePage.EXPERIENCE)
    data object Projects : AppDestination("projects", "پروژه‌ها", "Projects", Icons.Rounded.Code, Icons.Outlined.Code, WebsitePage.PROJECTS)
    data object Skills : AppDestination("skills", "مهارت‌ها", "Skills", Icons.Rounded.Build, Icons.Outlined.Build, WebsitePage.SKILLS)
    data object Research : AppDestination("research", "پژوهش", "Research", Icons.Rounded.Science, Icons.Outlined.Science, WebsitePage.RESEARCH)
    data object Publications : AppDestination("publications", "مقالات و تحقیقات", "Articles & Research", Icons.AutoMirrored.Rounded.Article, Icons.AutoMirrored.Outlined.Article, WebsitePage.PUBLICATIONS)
    data object Contact : AppDestination("contact", "ارتباط حرفه‌ای", "Contact", Icons.Rounded.MailOutline, Icons.Outlined.MailOutline, WebsitePage.CONTACT)

    // Header utility & AI destinations
    data object WebPreview : AppDestination("web_preview", "نمای وب", "Web View", Icons.Rounded.Language, Icons.Outlined.Language)
    data object Gemini : AppDestination("gemini", "جمنای", "Gemini", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
    data object Guide : AppDestination("guide", "راهنما", "Guide", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories)
    data object Settings : AppDestination("settings", "تنظیمات", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

private val websiteNavTabs = listOf(
    AppDestination.Profile,
    AppDestination.Education,
    AppDestination.Experience,
    AppDestination.Projects,
    AppDestination.Skills,
    AppDestination.Research,
    AppDestination.Publications,
    AppDestination.Contact
)

private val railDestinations = websiteNavTabs + listOf(
    AppDestination.WebPreview,
    AppDestination.Gemini,
    AppDestination.Guide,
    AppDestination.Settings
)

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
                highContrast = uiState.settings.highContrast,
                fontSizeSp = uiState.settings.fontSizeSp,
                headingScalePercent = uiState.settings.headingScalePercent,
                lineHeightRatio = uiState.settings.lineHeightRatio,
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
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val reducedMotion = uiState.settings.reducedMotion

    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateToRoute(route: String) {
        val pageMatch = websiteNavTabs.firstOrNull { it.route == route }?.websitePage
        if (pageMatch != null) {
            viewModel.selectWebsitePage(pageMatch)
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToWebsitePage(page: WebsitePage) {
        val target = websiteNavTabs.firstOrNull { it.websitePage == page } ?: AppDestination.Profile
        navigateToRoute(target.route)
    }

    fun runSearch() {
        val match = viewModel.findPageForSearchQuery(searchQuery)
        if (match != null) {
            navigateToWebsitePage(match)
            showSearchBar = false
        } else {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    if (isEnglish) "No results found. Try another search term."
                    else "موردی پیدا نشد. عبارت دیگری را جستجو کنید."
                )
            }
        }
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Notifications" else "اعلان‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.unreadNotificationsCount > 0) {
                        TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                            Text(if (isEnglish) "Mark all read" else "خواندن همه")
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.siteNotifications.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (!uiState.settings.notificationsRead)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = n.symbol, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) n.titleEn else n.titleFa,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isEnglish) n.messageEn else n.messageFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isEnglish) n.metaEn else n.metaFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (isEnglish)
                            "These are local notifications stored on this device."
                        else
                            "این اعلان‌ها محلی هستند و بدون نیاز به ورود ذخیره می‌شوند.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text(if (isEnglish) "Close" else "بستن")
                }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 780.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                // Floating ✦ AI Launcher matching .ai-chat-launcher on the website
                if (currentRoute != AppDestination.Gemini.route) {
                    Surface(
                        onClick = { navigateToRoute(AppDestination.Gemini.route) },
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 8.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("fab_gemini_ai")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "✦",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "AI",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            },
            topBar = {
                Column {
                    WebsiteHeaderBar(
                        isEnglish = isEnglish,
                        useDarkTheme = useDarkTheme,
                        currentRoute = currentRoute,
                        unreadCount = uiState.unreadNotificationsCount,
                        onBrandClick = { navigateToRoute(AppDestination.Profile.route) },
                        onToggleSearch = { showSearchBar = !showSearchBar },
                        onToggleTheme = { viewModel.setDarkMode(!useDarkTheme) },
                        onToggleLanguage = {
                            viewModel.setLanguage(
                                if (isEnglish) SiteLanguage.FA else SiteLanguage.EN
                            )
                        },
                        onOpenNotifications = { showNotificationsDialog = true },
                        onOpenGuide = { navigateToRoute(AppDestination.Guide.route) },
                        onOpenSettings = { navigateToRoute(AppDestination.Settings.route) },
                        onOpenWebPreview = {
                            val next = if (currentRoute == AppDestination.WebPreview.route)
                                AppDestination.Profile.route
                            else AppDestination.WebPreview.route
                            navigateToRoute(next)
                        }
                    )

                    // Collapsible Local Search Bar
                    AnimatedVisibility(visible = showSearchBar) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            if (isEnglish) "Search this site..." else "جستجو در بخش‌های سایت...",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = if (isEnglish) "Clear" else "پاک کردن")
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("header_search_input")
                                )
                                Button(
                                    onClick = { runSearch() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("header_search_submit")
                                ) {
                                    Text(if (isEnglish) "Go" else "بیاب")
                                }
                            }
                        }
                    }

                    // Exact 8 Website Navigation Tabs Bar (<nav class="main-nav">)
                    if (!useRail) {
                        WebsiteTabStrip(
                            isEnglish = isEnglish,
                            currentRoute = currentRoute,
                            onSelectTab = { navigateToRoute(it.route) }
                        )
                    }

                    // Play Flexible Update Install Banner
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
                                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = CleanEnergyGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isEnglish) "New update ready!" else "نسخه جدید آماده نصب است",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = onInstallDownloadedUpdate,
                                    colors = ButtonDefaults.buttonColors(containerColor = CleanEnergyGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isEnglish) "Install" else "نصب", fontWeight = FontWeight.Bold)
                                }
                            }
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
                        railDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = if (isEnglish) dest.labelEn else dest.labelFa
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppDestination.Profile.route,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        if (reducedMotion) EnterTransition.None else fadeIn(tween(180))
                    },
                    exitTransition = {
                        if (reducedMotion) ExitTransition.None else fadeOut(tween(140))
                    }
                ) {
                    composable(AppDestination.Profile.route) {
                        ProfileScreen(
                            uiState = uiState,
                            playUpdateState = playUpdateState,
                            onCheckPlayUpdate = onCheckPlayUpdate,
                            onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                            onNavigateTab = { navigateToWebsitePage(it) },
                            onOpenGemini = { navigateToRoute(AppDestination.Gemini.route) }
                        )
                    }
                    composable(AppDestination.Education.route) {
                        EducationScreen(uiState = uiState)
                    }
                    composable(AppDestination.Experience.route) {
                        ExperienceScreen(uiState = uiState)
                    }
                    composable(AppDestination.Projects.route) {
                        ProjectsScreen(
                            uiState = uiState,
                            onRefreshRepos = { viewModel.refreshGitHubRepos() }
                        )
                    }
                    composable(AppDestination.Skills.route) {
                        SkillsScreen(uiState = uiState)
                    }
                    composable(AppDestination.Research.route) {
                        ResearchScreen(uiState = uiState)
                    }
                    composable(AppDestination.Publications.route) {
                        PublicationsScreen(uiState = uiState)
                    }
                    composable(AppDestination.Contact.route) {
                        ContactScreen(
                            uiState = uiState,
                            onOpenGemini = { navigateToRoute(AppDestination.Gemini.route) }
                        )
                    }
                    composable(AppDestination.WebPreview.route) {
                        WebsiteScreen(
                            uiState = uiState,
                            useDarkTheme = useDarkTheme,
                            onOpenPageTab = { navigateToWebsitePage(it) },
                            onToggleSourceMode = { viewModel.toggleSourceMode() },
                            onReload = { viewModel.reloadWebsite() },
                            onProgressChange = { viewModel.updateWebProgress(it) }
                        )
                    }
                    composable(AppDestination.Gemini.route) {
                        GeminiAssistantScreen(
                            uiState = uiState,
                            onSendPrompt = { viewModel.askGemini(it) },
                            onClearChat = { viewModel.clearAiConversation() }
                        )
                    }
                    composable(AppDestination.Guide.route) {
                        GuideScreen(
                            uiState = uiState,
                            onOpenProfileTab = { navigateToRoute(AppDestination.Profile.route) },
                            onOpenWebPreview = { navigateToRoute(AppDestination.WebPreview.route) },
                            onOpenGeminiTab = { navigateToRoute(AppDestination.Gemini.route) }
                        )
                    }
                    composable(AppDestination.Settings.route) {
                        SettingsScreen(
                            uiState = uiState,
                            playUpdateState = playUpdateState,
                            onCheckPlayUpdate = onCheckPlayUpdate,
                            onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                            onOpenGeminiTab = { navigateToRoute(AppDestination.Gemini.route) },
                            onSetSourceMode = { viewModel.setSourceMode(it) },
                            onSetLanguage = { viewModel.setLanguage(it) },
                            onSetDarkMode = { viewModel.setDarkMode(it) },
                            onSetFollowSystem = { viewModel.setFollowSystemTheme(it) },
                            onSetDynamicColors = { viewModel.setDynamicColors(it) },
                            onSetEnableJs = { viewModel.setEnableJavaScript(it) },
                            onSetAutoSyncRepos = { viewModel.setAutoSyncRepos(it) },
                            onSetReducedMotion = { viewModel.setReducedMotion(it) },
                            onSetFontSizeSp = { viewModel.setFontSizeSp(it) },
                            onSetHeadingScale = { viewModel.setHeadingScalePercent(it) },
                            onSetLineHeight = { viewModel.setLineHeightRatio(it) },
                            onSetHighContrast = { viewModel.setHighContrast(it) },
                            onResetSettings = { viewModel.resetSettings() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WebsiteHeaderBar(
    isEnglish: Boolean,
    useDarkTheme: Boolean,
    currentRoute: String?,
    unreadCount: Int,
    onBrandClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWebPreview: () -> Unit
) {
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand (Logo + Title + Subtitle + natural version badge)
                Surface(
                    onClick = onBrandClick,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_website_logo),
                            contentDescription = if (isEnglish) "Website logo" else "لوگوی وب‌سایت",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (isEnglish) "v$versionNatural" else "نسخه $versionNatural",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isEnglish) "EE · Energy · Software" else "مهندسی برق · انرژی · نرم‌افزار",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Header Controls Row mirroring website .header-controls
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier.testTag("header_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = if (isEnglish) "Search" else "جستجو",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("header_theme_btn")
                    ) {
                        Icon(
                            imageVector = if (useDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isEnglish) "Toggle theme" else "تغییر پوسته",
                            tint = if (useDarkTheme) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("header_lang_btn")
                    ) {
                        Text(
                            text = if (isEnglish) "فا" else "EN",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("header_notifications_btn")
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = if (isEnglish) "Notifications" else "اعلان‌ها",
                                modifier = Modifier.size(20.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-4).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(BadgeRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isEnglish) unreadCount.toString() else unreadCount.toString().toPersianDigits(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onOpenWebPreview,
                        modifier = Modifier.testTag("header_web_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = if (isEnglish) "Web preview" else "نمای وب",
                            tint = if (currentRoute == AppDestination.WebPreview.route)
                                MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenGuide,
                        modifier = Modifier.testTag("header_guide_btn")
                    ) {
                        Icon(
                            imageVector = if (currentRoute == AppDestination.Guide.route)
                                Icons.Rounded.AutoStories else Icons.Outlined.AutoStories,
                            contentDescription = if (isEnglish) "Guide" else "راهنما",
                            tint = if (currentRoute == AppDestination.Guide.route)
                                MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("header_settings_btn")
                    ) {
                        Icon(
                            imageVector = if (currentRoute == AppDestination.Settings.route)
                                Icons.Rounded.Settings else Icons.Outlined.Settings,
                            contentDescription = if (isEnglish) "Settings" else "تنظیمات",
                            tint = if (currentRoute == AppDestination.Settings.route)
                                MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun WebsiteTabStrip(
    isEnglish: Boolean,
    currentRoute: String?,
    onSelectTab: (AppDestination) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                websiteNavTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val label = if (isEnglish) tab.labelEn else tab.labelFa
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .height(3.dp)
                                .width(if (selected) 28.dp else 0.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
