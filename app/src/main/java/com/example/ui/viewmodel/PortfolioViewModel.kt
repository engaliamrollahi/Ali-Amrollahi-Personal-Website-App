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
import com.example.data.model.ResearchProject
import com.example.data.model.SiteLanguage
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
    val activePage: WebsitePage = WebsitePage.HOME,
    val webLoadingProgress: Int = 100,
    val reloadNonce: Int = 0,
    val educationItems: List<EducationItem> = emptyList(),
    val experienceItems: List<ExperienceItem> = emptyList(),
    val researchProjects: List<ResearchProject> = emptyList(),
    val featuredGitHubProjects: List<FeaturedGitHubProject> = emptyList(),
    val academicProjects: List<AcademicProjectItem> = emptyList(),
    val fieldVisualItems: List<FieldVisualItem> = emptyList(),
    val skillDomains: List<SkillDomain> = emptyList(),
    val skillKeywords: List<String> = emptyList(),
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
}

class PortfolioViewModel(
    private val repository: PortfolioRepository,
    private val preferences: UserPreferencesRepository,
    private val geminiAiRepository: GeminiAiRepository
) : ViewModel() {

    private val activePage = MutableStateFlow(WebsitePage.HOME)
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
            researchProjects = repository.researchProjects,
            featuredGitHubProjects = repository.featuredGitHubProjects,
            academicProjects = repository.academicProjects,
            fieldVisualItems = repository.fieldVisualItems,
            skillDomains = repository.skillDomains,
            skillKeywords = repository.skillKeywords,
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
            researchProjects = repository.researchProjects,
            featuredGitHubProjects = repository.featuredGitHubProjects,
            academicProjects = repository.academicProjects,
            fieldVisualItems = repository.fieldVisualItems,
            skillDomains = repository.skillDomains,
            skillKeywords = repository.skillKeywords,
            guideSections = repository.guideSections
        )
    )

    fun selectWebsitePage(page: WebsitePage) {
        activePage.value = page
        reloadNonce.value += 1
    }

    fun resolvePageFromUrl(url: String): WebsitePage? {
        val fragment = url.substringAfter('#', "")
        val cleanUrl = url.substringBefore('#').substringBefore('?').trimEnd('/')
        val fromFragment = when (fragment) {
            "profile", "education", "experience" -> WebsitePage.ABOUT
            "projects", "research", "academic-projects" -> WebsitePage.PROJECTS
            "skills", "field-gallery" -> WebsitePage.SKILLS
            "contact" -> WebsitePage.CONTACT
            "home" -> WebsitePage.HOME
            else -> null
        }
        if (fromFragment != null) return fromFragment
        return when {
            cleanUrl.endsWith("index.html") || cleanUrl == "https://engaliamrollahi.github.io" -> WebsitePage.HOME
            else -> null
        }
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
        aiMessages.value = priorHistory + userMsg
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
                    aiMessages.value = aiMessages.value + botMsg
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
    }

    // Settings mutations
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { preferences.setDarkMode(enabled) }
    fun setFollowSystemTheme(enabled: Boolean) = viewModelScope.launch { preferences.setFollowSystemTheme(enabled) }
    fun setDynamicColors(enabled: Boolean) = viewModelScope.launch { preferences.setDynamicColors(enabled) }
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
        _events.emit("تنظیمات به حالت پیش‌فرض بازگشت")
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
