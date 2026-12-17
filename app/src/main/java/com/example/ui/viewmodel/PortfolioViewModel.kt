package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.GitHubRepo
import com.example.data.model.GuideSection
import com.example.data.model.ResearchProject
import com.example.data.model.SiteLanguage
import com.example.data.model.SkillDomain
import com.example.data.model.WebsitePage
import com.example.data.model.WebsiteSourceMode
import com.example.data.repository.PortfolioRepository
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

sealed interface RepoLoadState {
    data object Idle : RepoLoadState
    data object Loading : RepoLoadState
    data class Success(val repos: List<GitHubRepo>) : RepoLoadState
    data class Error(val message: String) : RepoLoadState
}

data class PortfolioUiState(
    val settings: AppSettings = AppSettings(),
    val activePage: WebsitePage = WebsitePage.HOME,
    val webLoadingProgress: Int = 100,
    val reloadNonce: Int = 0,
    val researchProjects: List<ResearchProject> = emptyList(),
    val skillDomains: List<SkillDomain> = emptyList(),
    val guideSections: List<GuideSection> = emptyList(),
    val repoLoadState: RepoLoadState = RepoLoadState.Idle
) {
    val activeUrl: String
        get() = when (settings.sourceMode) {
            WebsiteSourceMode.LOCAL_GITHUB_SOURCE -> activePage.assetPath
            WebsiteSourceMode.LIVE_GITHUB_PAGES -> activePage.liveUrl
        }
}

class PortfolioViewModel(
    private val repository: PortfolioRepository,
    private val preferences: UserPreferencesRepository
) : ViewModel() {

    private val activePage = MutableStateFlow(WebsitePage.HOME)
    private val webProgress = MutableStateFlow(100)
    private val reloadNonce = MutableStateFlow(0)
    private val repoLoadState = MutableStateFlow<RepoLoadState>(RepoLoadState.Idle)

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
        repoLoadState
    ) { settings, page, progress, nonce, repos ->
        PortfolioUiState(
            settings = settings,
            activePage = page,
            webLoadingProgress = progress,
            reloadNonce = nonce,
            researchProjects = repository.researchProjects,
            skillDomains = repository.skillDomains,
            guideSections = repository.guideSections,
            repoLoadState = repos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PortfolioUiState(
            researchProjects = repository.researchProjects,
            skillDomains = repository.skillDomains,
            guideSections = repository.guideSections
        )
    )

    fun selectWebsitePage(page: WebsitePage) {
        activePage.value = page
        reloadNonce.value += 1
    }

    fun syncPageFromUrl(url: String) {
        val cleanUrl = url.substringBefore('#').substringBefore('?').trimEnd('/')
        val matched = when {
            cleanUrl.endsWith("pages/about.html") -> WebsitePage.ABOUT
            cleanUrl.endsWith("pages/projects.html") -> WebsitePage.PROJECTS
            cleanUrl.endsWith("pages/skills.html") -> WebsitePage.SKILLS
            cleanUrl.endsWith("pages/contact.html") -> WebsitePage.CONTACT
            cleanUrl.endsWith("index.html") || cleanUrl == "https://engaliamrollahi.github.io" -> WebsitePage.HOME
            else -> null
        }
        if (matched != null && activePage.value != matched) {
            activePage.value = matched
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
        private val preferences: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PortfolioViewModel(repository, preferences) as T
        }
    }
}
