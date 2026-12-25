package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AcademicProjectItem
import com.example.data.model.EducationItem
import com.example.data.model.ExperienceItem
import com.example.data.model.FeaturedGitHubProject
import com.example.data.model.FieldVisualItem
import com.example.data.model.GitHubRepo
import com.example.data.model.GuideSection
import com.example.data.model.PublicationItem
import com.example.data.model.ResearchProject
import com.example.data.model.SiteLanguage
import com.example.data.model.SiteNotification
import com.example.data.model.SkillDomain
import com.example.data.model.WebsitePage
import com.example.data.model.WebsiteSourceMode
import com.example.data.repository.AiChatMessage
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.PortfolioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PortfolioViewModel"

sealed interface RepoLoadState {
    data object Idle : RepoLoadState
    data object Loading : RepoLoadState
    data class Success(val repos: List<GitHubRepo>) : RepoLoadState
    data class Error(val message: String) : RepoLoadState
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class PortfolioUiState(
    val settings: AppSettings = AppSettings(),
    val activePage: WebsitePage = WebsitePage.PROFILE,
    val webLoadingProgress: Int = 100,
    val reloadNonce: Int = 0,
    val educationItems: List<EducationItem> = emptyList(),
    val experienceItems: List<ExperienceItem> = emptyList(),
    val researchProject: ResearchProject? = null,
    val featuredGitHubProjects: List<FeaturedGitHubProject> = emptyList(),
    val academicProjects: List<AcademicProjectItem> = emptyList(),
    val fieldVisualItems: List<FieldVisualItem> = emptyList(),
    val skillDomains: List<SkillDomain> = emptyList(),
    val publicationItems: List<PublicationItem> = emptyList(),
    val siteNotifications: List<SiteNotification> = emptyList(),
    val guideSections: List<GuideSection> = emptyList(),
    val repoLoadState: RepoLoadState = RepoLoadState.Idle,
    val aiMessages: List<AiChatMessage> = emptyList(),
    val aiUiState: AiUiState = AiUiState.Idle
) {
    fun urlForPage(page: WebsitePage): String = when (settings.sourceMode) {
        WebsiteSourceMode.LOCAL_GITHUB_SOURCE -> page.assetPath
        WebsiteSourceMode.LIVE_GITHUB_PAGES -> page.liveUrl
    }

    val activeUrl: String
        get() = urlForPage(activePage)

    val unreadNotificationsCount: Int
        get() = if (settings.notificationsRead) 0 else siteNotifications.size
}

class PortfolioViewModel(
    private val repository: PortfolioRepository,
    private val preferences: UserPreferencesRepository,
    private val geminiAiRepository: GeminiAiRepository
) : ViewModel() {

    private val activePage = MutableStateFlow(WebsitePage.PROFILE)
    private val webProgress = MutableStateFlow(100)
    private val reloadNonce = MutableStateFlow(0)
    private val repoLoadState = MutableStateFlow<RepoLoadState>(RepoLoadState.Idle)
    private val aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    private val aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    private var aiJob: Job? = null

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val savedChat = preferences.sharedChatHistoryFlow.first()
            if (savedChat.isNotEmpty() && aiMessages.value.isEmpty()) {
                aiMessages.value = savedChat
            }
            val initialSettings = preferences.settingsFlow.first()
            if (initialSettings.autoSyncGitHubRepos) {
                refreshGitHubRepos()
            }
        }
    }

    val uiState: StateFlow<PortfolioUiState> = combine(
        preferences.settingsFlow,
        activePage,
        webProgress,
        reloadNonce,
        repoLoadState,
        aiMessages,
        aiUiState
    ) { values ->
        val settings = values[0] as AppSettings
        val page = values[1] as WebsitePage
        val progress = values[2] as Int
        val nonce = values[3] as Int
        @Suppress("UNCHECKED_CAST")
        val repos = values[4] as RepoLoadState
        @Suppress("UNCHECKED_CAST")
        val messages = values[5] as List<AiChatMessage>
        val aiState = values[6] as AiUiState

        PortfolioUiState(
            settings = settings,
            activePage = page,
            webLoadingProgress = progress,
            reloadNonce = nonce,
            educationItems = repository.educationItems,
            experienceItems = repository.experienceItems,
            researchProject = repository.researchProject,
            featuredGitHubProjects = repository.featuredGitHubProjects,
            academicProjects = repository.academicProjects,
            fieldVisualItems = repository.fieldVisualItems,
            skillDomains = repository.skillDomains,
            publicationItems = repository.publicationItems,
            siteNotifications = repository.siteNotifications,
            guideSections = repository.guideSections,
            repoLoadState = repos,
            aiMessages = messages,
            aiUiState = aiState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PortfolioUiState(
            educationItems = repository.educationItems,
            experienceItems = repository.experienceItems,
            researchProject = repository.researchProject,
            featuredGitHubProjects = repository.featuredGitHubProjects,
            academicProjects = repository.academicProjects,
            fieldVisualItems = repository.fieldVisualItems,
            skillDomains = repository.skillDomains,
            publicationItems = repository.publicationItems,
            siteNotifications = repository.siteNotifications,
            guideSections = repository.guideSections
        )
    )

    fun selectWebsitePage(page: WebsitePage) {
        activePage.value = page
        reloadNonce.value += 1
    }

    fun resolvePageFromUrl(url: String): WebsitePage? {
        val fragment = url.substringAfter('#', "")
        return WebsitePage.entries.firstOrNull { it.anchor == fragment }
            ?: when (fragment) {
                "home" -> WebsitePage.PROFILE
                "academic-projects" -> WebsitePage.PROJECTS
                "fields" -> WebsitePage.SKILLS
                "engineering-dashboard" -> WebsitePage.RESEARCH
                else -> null
            }
    }

    fun findPageForSearchQuery(query: String): WebsitePage? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null
        val matchers: List<Pair<WebsitePage, String>> = listOf(
            WebsitePage.EDUCATION to buildString {
                append("تحصیلات education phd msc bsc دکتری ارشد کارشناسی یزد اردکان")
                repository.educationItems.forEach { append(" ${it.degreeFa} ${it.degreeEn} ${it.universityFa} ${it.universityEn}") }
            },
            WebsitePage.EXPERIENCE to buildString {
                append("سوابق تجربه experience solar چادرملو نیروگاه سیکل ترکیبی کالیبراسیون ابزار دقیق plc")
                repository.experienceItems.forEach { append(" ${it.titleFa} ${it.titleEn} ${it.summaryFa} ${it.summaryEn}") }
            },
            WebsitePage.PROJECTS to buildString {
                append("پروژه projects github اندروید ویندوز وب شطرنج باشگاه مشاعره اهداف اسم فامیل")
                repository.featuredGitHubProjects.forEach { append(" ${it.titleFa} ${it.titleEn} ${it.descriptionFa} ${it.descriptionEn}") }
                repository.academicProjects.forEach { append(" ${it.titleFa} ${it.titleEn}") }
            },
            WebsitePage.SKILLS to buildString {
                append("مهارت skills kotlin html css javascript matlab قدرت اتاق فرمان")
                repository.skillDomains.forEach { append(" ${it.titleFa} ${it.titleEn} ${it.tagsFa.joinToString(" ")} ${it.tagsEn.joinToString(" ")}") }
            },
            WebsitePage.RESEARCH to buildString {
                append("پژوهش research دکتری تطبیقی کنترل ولتاژ فرکانس نمودار chart matlab simulink")
                append(" ${repository.researchProject.titleFa} ${repository.researchProject.titleEn}")
            },
            WebsitePage.PUBLICATIONS to buildString {
                append("مقالات تحقیقات publications articles conference thesis پایان‌نامه")
                repository.publicationItems.forEach { append(" ${it.titleFa} ${it.titleEn}") }
            },
            WebsitePage.CONTACT to "ارتباط تماس contact cv resume رزومه github همکاری",
            WebsitePage.PROFILE to "معرفی درباره من profile about علی امراللهی ali amrollahi 10 mw"
        )
        return matchers.firstOrNull { (_, haystack) -> haystack.lowercase().contains(q) }?.first
    }

    fun updateWebProgress(progress: Int) {
        webProgress.value = progress
    }

    fun reloadWebsite() {
        reloadNonce.value += 1
    }

    fun toggleSourceMode() {
        val next = if (uiState.value.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE) {
            WebsiteSourceMode.LIVE_GITHUB_PAGES
        } else {
            WebsiteSourceMode.LOCAL_GITHUB_SOURCE
        }
        setSourceMode(next)
    }

    fun refreshGitHubRepos() {
        viewModelScope.launch {
            repoLoadState.value = RepoLoadState.Loading
            val result = repository.fetchPublicRepos()
            repoLoadState.value = result.fold(
                onSuccess = { RepoLoadState.Success(it) },
                onFailure = { RepoLoadState.Error(it.message ?: "خطا در ارتباط با GitHub") }
            )
        }
    }

    // Gemini AI Logic (No Google Sign-In required)
    fun askGemini(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty()) return

        aiJob?.cancel()
        val lang = uiState.value.settings.language
        val priorHistory = aiMessages.value
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        val updatedUserList = priorHistory + userMsg
        aiMessages.value = updatedUserList
        viewModelScope.launch { preferences.saveSharedChatHistory(updatedUserList) }
        aiUiState.value = AiUiState.Loading

        aiJob = viewModelScope.launch {
            try {
                var finalReply = ""
                geminiAiRepository.streamReply(
                    history = priorHistory,
                    userPrompt = trimmed,
                    preferredLanguage = lang
                ).collect { partial ->
                    finalReply = partial
                    aiUiState.value = AiUiState.Streaming(partial)
                }
                if (finalReply.isNotBlank()) {
                    val botMsg = AiChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = finalReply
                    )
                    val updatedList = aiMessages.value + botMsg
                    aiMessages.value = updatedList
                    preferences.saveSharedChatHistory(updatedList)
                    aiUiState.value = AiUiState.Success(finalReply)
                } else {
                    aiUiState.value = AiUiState.Error(
                        if (lang == SiteLanguage.FA) "پاسخی دریافت نشد." else "Empty response from Gemini."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini generation timed out", e)
                aiUiState.value = AiUiState.Error(
                    if (lang == SiteLanguage.FA) "زمان پاسخ‌گویی به پایان رسید؛ لطفاً دوباره تلاش کنید."
                    else "Request timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini generation failed", e)
                aiUiState.value = AiUiState.Error(
                    e.localizedMessage ?: if (lang == SiteLanguage.FA) "خطا در ارتباط با Gemini AI." else "Gemini AI error."
                )
            }
        }
    }

    fun clearAiConversation() {
        aiJob?.cancel()
        aiMessages.value = emptyList()
        aiUiState.value = AiUiState.Idle
        viewModelScope.launch { preferences.saveSharedChatHistory(emptyList()) }
    }

    fun syncChatHistoryFromWeb(rawJson: String) {
        val decoded = com.example.data.local.SharedChatHistoryCodec.decode(rawJson)
        val currentEncoded = com.example.data.local.SharedChatHistoryCodec.encode(aiMessages.value)
        val incomingEncoded = com.example.data.local.SharedChatHistoryCodec.encode(decoded)
        if (currentEncoded == incomingEncoded) return
        aiMessages.value = decoded
        if (decoded.isEmpty() && aiUiState.value !is AiUiState.Loading && aiUiState.value !is AiUiState.Streaming) {
            aiUiState.value = AiUiState.Idle
        }
        viewModelScope.launch { preferences.saveSharedChatHistory(decoded) }
    }

    // Settings & Personalization mutations
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { preferences.setDarkMode(enabled) }
    fun setFollowSystemTheme(enabled: Boolean) = viewModelScope.launch { preferences.setFollowSystemTheme(enabled) }
    fun setDynamicColors(enabled: Boolean) = viewModelScope.launch { preferences.setDynamicColors(enabled) }
    fun setFontSizeSp(size: Int) = viewModelScope.launch { preferences.setFontSizeSp(size) }
    fun setHeadingScalePercent(percent: Int) = viewModelScope.launch { preferences.setHeadingScalePercent(percent) }
    fun setLineHeightRatio(ratio: Float) = viewModelScope.launch { preferences.setLineHeightRatio(ratio) }
    fun setHighContrast(enabled: Boolean) = viewModelScope.launch { preferences.setHighContrast(enabled) }
    fun markAllNotificationsRead() = viewModelScope.launch {
        preferences.setNotificationsRead(true)
        _events.emit(
            if (uiState.value.settings.language == SiteLanguage.FA) "همه اعلان‌ها خوانده شدند"
            else "All notifications marked as read"
        )
    }

    fun setSourceMode(mode: WebsiteSourceMode) = viewModelScope.launch {
        preferences.setSourceMode(mode)
        reloadNonce.value += 1
        _events.emit(
            if (mode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE)
                "منبع سایت روی سورس آفلاین داخل برنامه تنظیم شد"
            else
                "منبع سایت روی نسخه آنلاین GitHub Pages تنظیم شد"
        )
    }

    fun setLanguage(language: SiteLanguage) = viewModelScope.launch {
        preferences.setLanguage(language)
        _events.emit(if (language == SiteLanguage.FA) "زبان برنامه و سایت: فارسی" else "Language set to English")
    }

    fun setEnableJavaScript(enabled: Boolean) = viewModelScope.launch {
        preferences.setEnableJavaScript(enabled)
        reloadNonce.value += 1
    }

    fun setAutoSyncRepos(enabled: Boolean) = viewModelScope.launch { preferences.setAutoSyncRepos(enabled) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { preferences.setReducedMotion(enabled) }
    fun resetSettings() = viewModelScope.launch {
        preferences.resetSettings()
        reloadNonce.value += 1
        _events.emit(
            if (uiState.value.settings.language == SiteLanguage.FA) "تنظیمات به حالت پیش‌فرض بازگشت"
            else "Settings reset to defaults"
        )
    }

    class Factory(
        private val repository: PortfolioRepository,
        private val preferences: UserPreferencesRepository,
        private val geminiAiRepository: GeminiAiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PortfolioViewModel(repository, preferences, geminiAiRepository) as T
        }
    }
}
