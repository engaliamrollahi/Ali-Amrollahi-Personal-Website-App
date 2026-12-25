package com.example.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.HomeTopHeaderBar
import com.example.SecondaryScreenHeader
import com.example.core.PlayUpdateState
import com.example.data.local.AppSettings
import com.example.data.model.SiteLanguage
import com.example.data.repository.AiChatMessage
import com.example.data.repository.PortfolioRepository
import com.example.ui.components.HubDestination
import com.example.ui.components.HubMenuOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.GeminiAssistantScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AliAmrollahiTheme
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.PortfolioUiState

private fun sampleUiState(withChat: Boolean = false): PortfolioUiState {
    val repo = PortfolioRepository()
    return PortfolioUiState(
        settings = AppSettings(
            language = SiteLanguage.FA,
            darkMode = true,
            followSystemTheme = false,
            notificationsRead = false
        ),
        educationItems = repo.educationItems,
        experienceItems = repo.experienceItems,
        researchProject = repo.researchProject,
        featuredGitHubProjects = repo.featuredGitHubProjects,
        academicProjects = repo.academicProjects,
        fieldVisualItems = repo.fieldVisualItems,
        skillDomains = repo.skillDomains,
        publicationItems = repo.publicationItems,
        siteNotifications = repo.siteNotifications,
        guideSections = repo.guideSections,
        aiMessages = if (withChat) {
            listOf(
                AiChatMessage(
                    id = "p1",
                    isUser = true,
                    text = "تجربه بهره‌برداری نیروگاه خورشیدی ۱۰ مگاواتی چادرملو چیست؟"
                ),
                AiChatMessage(
                    id = "p2",
                    isUser = false,
                    text = "مهندس علی امراللهی مدیر و مسئول بهره‌برداری نیروگاه خورشیدی ۱۰ مگاواتی امید چادرملو است و در اتاق فرمان، پایش اینورترها، عیب‌یابی شبکه تجهیزات، ردیاب‌های خورشیدی و تهیه گزارش‌های فنی فعالیت دارد."
                ),
                AiChatMessage(
                    id = "p3",
                    isUser = true,
                    text = "آیا این گفت‌وگو با نسخه وب هم همگام می‌شود؟"
                ),
                AiChatMessage(
                    id = "p4",
                    isUser = false,
                    text = "بله! در نسخه ۱۶ تمام چت‌های جمنای به‌صورت دوطرفه و ماندگار بین اپلیکیشن اندروید و نمای وب‌سایت همگام‌سازی می‌شوند."
                )
            )
        } else {
            emptyList()
        },
        aiUiState = AiUiState.Idle
    )
}

@Preview(name = "01_home", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun HomeScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                HomeTopHeaderBar(
                    isEnglish = false,
                    unreadCount = 2,
                    onBrandClick = {},
                    onToggleSearch = {},
                    onOpenMenu = {}
                )
                HomeScreen(
                    uiState = sampleUiState(),
                    playUpdateState = PlayUpdateState.UpToDate(16),
                    scrollTarget = null,
                    onScrollTargetConsumed = {},
                    onCheckPlayUpdate = {},
                    onInstallDownloadedUpdate = {},
                    onRefreshRepos = {},
                    onOpenGemini = {},
                    modifier = Modifier.weight(1f)
                )
            }
            // Gemini AI Floating Action Button
            Surface(
                shape = RoundedCornerShape(30.dp),
                shadowElevation = 8.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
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
    }
}

@Preview(name = "02_hub_menu", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun HubMenuScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            HubMenuOverlay(
                visible = true,
                isEnglish = false,
                darkTheme = true,
                activeDestination = HubDestination.HOME,
                unreadNotificationsCount = 2,
                onSelectDestination = {},
                onOpenNotifications = {},
                onClose = {}
            )
        }
    }
}

@Preview(name = "03_settings", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun SettingsScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            SecondaryScreenHeader(
                title = "تنظیمات",
                isEnglish = false,
                unreadCount = 2,
                onBack = {},
                onOpenMenu = {}
            )
            SettingsScreen(
                uiState = sampleUiState(),
                playUpdateState = PlayUpdateState.UpToDate(16),
                onCheckPlayUpdate = {},
                onInstallDownloadedUpdate = {},
                onMarkAllNotificationsRead = {},
                onOpenGeminiTab = {},
                onSetSourceMode = {},
                onSetLanguage = {},
                onSetDarkMode = {},
                onSetFollowSystem = {},
                onSetDynamicColors = {},
                onSetEnableJs = {},
                onSetAutoSyncRepos = {},
                onSetReducedMotion = {},
                onSetFontSizeSp = {},
                onSetHeadingScale = {},
                onSetLineHeight = {},
                onSetHighContrast = {},
                onResetSettings = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(name = "04_gemini_ai", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun GeminiAiScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            SecondaryScreenHeader(
                title = "دستیار جمنای",
                isEnglish = false,
                unreadCount = 2,
                onBack = {},
                onOpenMenu = {}
            )
            GeminiAssistantScreen(
                uiState = sampleUiState(withChat = true),
                onSendPrompt = {},
                onClearChat = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(name = "05_about", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun AboutScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            SecondaryScreenHeader(
                title = "درباره ما",
                isEnglish = false,
                unreadCount = 2,
                onBack = {},
                onOpenMenu = {}
            )
            AboutScreen(
                uiState = sampleUiState(),
                playUpdateState = PlayUpdateState.UpToDate(16),
                onCheckPlayUpdate = {},
                onInstallDownloadedUpdate = {},
                onOpenGemini = {},
                onOpenWebView = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(name = "06_guide", showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF030D21)
@Composable
fun GuideScreenshotPreview() {
    AliAmrollahiTheme(darkTheme = true, language = SiteLanguage.FA) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            SecondaryScreenHeader(
                title = "راهنما",
                isEnglish = false,
                unreadCount = 2,
                onBack = {},
                onOpenMenu = {}
            )
            GuideScreen(
                uiState = sampleUiState(),
                onOpenHome = {},
                onOpenWebPreview = {},
                onOpenGeminiTab = {},
                onOpenSettings = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}
