package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.PlayUpdateController
import com.example.core.PlayUpdateState
import com.example.core.configureAppCheck
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.PortfolioRepository
import com.example.ui.components.HubDestination
import com.example.ui.components.HubMenuOverlay
import com.example.ui.components.toPersianDigits
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.GeminiAssistantScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.AliAmrollahiTheme
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioViewModel
import kotlinx.coroutines.launch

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
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val reducedMotion = uiState.settings.reducedMotion

    var activeDestination by rememberSaveable { mutableStateOf(HubDestination.HOME) }
    var isHubMenuOpen by remember { mutableStateOf(false) }
    var scrollTargetSection by remember { mutableStateOf<WebsitePage?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back stack priority mirroring Zaban-Eshareh: Hub Overlay -> Search Bar -> Secondary Screen back to Home
    BackHandler(enabled = isHubMenuOpen || showSearchBar || activeDestination != HubDestination.HOME) {
        when {
            isHubMenuOpen -> isHubMenuOpen = false
            showSearchBar -> showSearchBar = false
            else -> activeDestination = HubDestination.HOME
        }
    }

    fun navigateTo(destination: HubDestination) {
        activeDestination = destination
        isHubMenuOpen = false
        if (destination != HubDestination.HOME) {
            showSearchBar = false
        }
    }

    fun jumpToHomeSection(page: WebsitePage) {
        viewModel.selectWebsitePage(page)
        activeDestination = HubDestination.HOME
        isHubMenuOpen = false
        scrollTargetSection = page
    }

    fun runSearch() {
        val match = viewModel.findPageForSearchQuery(searchQuery)
        if (match != null) {
            jumpToHomeSection(match)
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

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                val showFab = !isHubMenuOpen &&
                    activeDestination != HubDestination.GEMINI_AI &&
                    activeDestination != HubDestination.WEB_VIEW
                if (showFab) {
                    Surface(
                        onClick = { navigateTo(HubDestination.GEMINI_AI) },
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
                    if (activeDestination == HubDestination.HOME) {
                        HomeTopHeaderBar(
                            isEnglish = isEnglish,
                            useDarkTheme = useDarkTheme,
                            unreadCount = uiState.unreadNotificationsCount,
                            onBrandClick = { jumpToHomeSection(WebsitePage.PROFILE) },
                            onToggleSearch = { showSearchBar = !showSearchBar },
                            onToggleTheme = { viewModel.setDarkMode(!useDarkTheme) },
                            onOpenMenu = { isHubMenuOpen = true }
                        )
                    } else {
                        SecondaryScreenHeader(
                            title = destinationTitle(activeDestination, isEnglish),
                            isEnglish = isEnglish,
                            useDarkTheme = useDarkTheme,
                            unreadCount = uiState.unreadNotificationsCount,
                            onBack = { activeDestination = HubDestination.HOME },
                            onToggleTheme = { viewModel.setDarkMode(!useDarkTheme) },
                            onOpenMenu = { isHubMenuOpen = true }
                        )
                    }

                    // Collapsible Local Search Bar (only on Home screen)
                    AnimatedVisibility(visible = activeDestination == HubDestination.HOME && showSearchBar) {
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
                                            if (isEnglish) "Jump to a section..." else "جستجو و پرش به بخش...",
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
            Crossfade(
                targetState = activeDestination,
                animationSpec = tween(if (reducedMotion) 0 else 180),
                label = "hub_destination_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { destination ->
                when (destination) {
                    HubDestination.HOME -> HomeScreen(
                        uiState = uiState,
                        playUpdateState = playUpdateState,
                        scrollTarget = scrollTargetSection,
                        onScrollTargetConsumed = { scrollTargetSection = null },
                        onCheckPlayUpdate = onCheckPlayUpdate,
                        onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                        onRefreshRepos = { viewModel.refreshGitHubRepos() },
                        onOpenGemini = { navigateTo(HubDestination.GEMINI_AI) }
                    )

                    HubDestination.WEB_VIEW -> WebsiteScreen(
                        uiState = uiState,
                        useDarkTheme = useDarkTheme,
                        onOpenPageTab = { jumpToHomeSection(it) },
                        onToggleSourceMode = { viewModel.toggleSourceMode() },
                        onReload = { viewModel.reloadWebsite() },
                        onProgressChange = { viewModel.updateWebProgress(it) }
                    )

                    HubDestination.GEMINI_AI -> GeminiAssistantScreen(
                        uiState = uiState,
                        onSendPrompt = { viewModel.askGemini(it) },
                        onClearChat = { viewModel.clearAiConversation() }
                    )

                    HubDestination.GUIDE -> GuideScreen(
                        uiState = uiState,
                        onOpenHome = { navigateTo(HubDestination.HOME) },
                        onOpenWebPreview = { navigateTo(HubDestination.WEB_VIEW) },
                        onOpenGeminiTab = { navigateTo(HubDestination.GEMINI_AI) },
                        onOpenSettings = { navigateTo(HubDestination.SETTINGS) }
                    )

                    HubDestination.ABOUT -> AboutScreen(
                        uiState = uiState,
                        playUpdateState = playUpdateState,
                        onCheckPlayUpdate = onCheckPlayUpdate,
                        onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                        onOpenGemini = { navigateTo(HubDestination.GEMINI_AI) },
                        onOpenWebView = { navigateTo(HubDestination.WEB_VIEW) }
                    )

                    HubDestination.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        playUpdateState = playUpdateState,
                        onCheckPlayUpdate = onCheckPlayUpdate,
                        onInstallDownloadedUpdate = onInstallDownloadedUpdate,
                        onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead() },
                        onOpenGeminiTab = { navigateTo(HubDestination.GEMINI_AI) },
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

        // Full-screen 2x3 Zaban-Eshareh Hub Menu Overlay
        HubMenuOverlay(
            visible = isHubMenuOpen,
            isEnglish = isEnglish,
            darkTheme = useDarkTheme,
            activeDestination = activeDestination,
            unreadNotificationsCount = uiState.unreadNotificationsCount,
            onSelectDestination = { navigateTo(it) },
            onToggleTheme = { viewModel.setDarkMode(!useDarkTheme) },
            onToggleLanguage = {
                viewModel.setLanguage(if (isEnglish) SiteLanguage.FA else SiteLanguage.EN)
            },
            onOpenNotifications = {
                isHubMenuOpen = false
                showNotificationsDialog = true
            },
            onClose = { isHubMenuOpen = false }
        )
    }
}

private fun destinationTitle(destination: HubDestination, isEnglish: Boolean): String = when (destination) {
    HubDestination.HOME -> if (isEnglish) "Home" else "صفحه اصلی"
    HubDestination.WEB_VIEW -> if (isEnglish) "Web View" else "نمای وب"
    HubDestination.GEMINI_AI -> if (isEnglish) "Gemini AI" else "دستیار جمنای"
    HubDestination.GUIDE -> if (isEnglish) "Guide" else "راهنما"
    HubDestination.ABOUT -> if (isEnglish) "About" else "درباره ما"
    HubDestination.SETTINGS -> if (isEnglish) "Settings" else "تنظیمات"
}

@Composable
private fun HomeTopHeaderBar(
    isEnglish: Boolean,
    useDarkTheme: Boolean,
    unreadCount: Int,
    onBrandClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onBrandClick,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_website_logo),
                            contentDescription = if (isEnglish) "App logo" else "لوگوی برنامه",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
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
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isEnglish) "Power Systems · Solar · Android" else "سیستم‌های قدرت · خورشیدی · اندروید",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier.testTag("header_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = if (isEnglish) "Search" else "جستجو",
                            modifier = Modifier.size(21.dp)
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
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    MenuIconButton(
                        unreadCount = unreadCount,
                        isEnglish = isEnglish,
                        onClick = onOpenMenu
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun SecondaryScreenHeader(
    title: String,
    isEnglish: Boolean,
    useDarkTheme: Boolean,
    unreadCount: Int,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenMenu: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("secondary_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isEnglish) "Back to home" else "بازگشت به صفحه اصلی"
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("secondary_theme_btn")
                    ) {
                        Icon(
                            imageVector = if (useDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isEnglish) "Toggle theme" else "تغییر پوسته",
                            tint = if (useDarkTheme) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    MenuIconButton(
                        unreadCount = unreadCount,
                        isEnglish = isEnglish,
                        onClick = onOpenMenu
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun MenuIconButton(
    unreadCount: Int,
    isEnglish: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag("header_menu_btn")
    ) {
        Box {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = if (isEnglish) "Open menu" else "باز کردن منو",
                modifier = Modifier.size(24.dp)
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(BadgeRed)
                )
            }
        }
    }
}
