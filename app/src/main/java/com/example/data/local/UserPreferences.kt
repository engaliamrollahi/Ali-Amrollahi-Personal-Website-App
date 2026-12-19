package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsiteSourceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ali_portfolio_prefs")

data class AppSettings(
    val darkMode: Boolean = true,
    val followSystemTheme: Boolean = false,
    val dynamicColors: Boolean = false,
    val sourceMode: WebsiteSourceMode = WebsiteSourceMode.LOCAL_GITHUB_SOURCE,
    val language: SiteLanguage = SiteLanguage.FA,
    val enableJavaScript: Boolean = true,
    val autoSyncGitHubRepos: Boolean = true,
    val reducedMotion: Boolean = false,
    // Website personalization controls (matching settingsDialog)
    val fontSizeSp: Int = 16,
    val headingScalePercent: Int = 100,
    val lineHeightRatio: Float = 1.85f,
    val highContrast: Boolean = false,
    val notificationsRead: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FOLLOW_SYSTEM = booleanPreferencesKey("follow_system_theme")
        val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")
        val SOURCE_MODE = stringPreferencesKey("website_source_mode")
        val LANGUAGE = stringPreferencesKey("site_language")
        val ENABLE_JS = booleanPreferencesKey("enable_javascript")
        val AUTO_SYNC_REPOS = booleanPreferencesKey("auto_sync_github_repos")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val HEADING_SCALE = intPreferencesKey("heading_scale_percent")
        val LINE_HEIGHT = floatPreferencesKey("line_height_ratio")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val NOTIFICATIONS_READ = booleanPreferencesKey("notifications_read")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            followSystemTheme = prefs[Keys.FOLLOW_SYSTEM] ?: false,
            dynamicColors = prefs[Keys.DYNAMIC_COLORS] ?: false,
            sourceMode = when (prefs[Keys.SOURCE_MODE]) {
                WebsiteSourceMode.LIVE_GITHUB_PAGES.name -> WebsiteSourceMode.LIVE_GITHUB_PAGES
                else -> WebsiteSourceMode.LOCAL_GITHUB_SOURCE
            },
            language = when (prefs[Keys.LANGUAGE]) {
                SiteLanguage.EN.name -> SiteLanguage.EN
                else -> SiteLanguage.FA
            },
            enableJavaScript = prefs[Keys.ENABLE_JS] ?: true,
            autoSyncGitHubRepos = prefs[Keys.AUTO_SYNC_REPOS] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 16).coerceIn(12, 22),
            headingScalePercent = (prefs[Keys.HEADING_SCALE] ?: 100).coerceIn(85, 125),
            lineHeightRatio = (prefs[Keys.LINE_HEIGHT] ?: 1.85f).coerceIn(1.4f, 2.4f),
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            notificationsRead = prefs[Keys.NOTIFICATIONS_READ] ?: false
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.DARK_MODE] = enabled
            it[Keys.FOLLOW_SYSTEM] = false
        }
    }

    suspend fun setFollowSystemTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FOLLOW_SYSTEM] = enabled }
    }

    suspend fun setDynamicColors(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLORS] = enabled }
    }

    suspend fun setSourceMode(mode: WebsiteSourceMode) {
        context.dataStore.edit { it[Keys.SOURCE_MODE] = mode.name }
    }

    suspend fun setLanguage(lang: SiteLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang.name }
    }

    suspend fun setEnableJavaScript(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ENABLE_JS] = enabled }
    }

    suspend fun setAutoSyncRepos(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SYNC_REPOS] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setFontSizeSp(size: Int) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = size.coerceIn(12, 22) }
    }

    suspend fun setHeadingScalePercent(percent: Int) {
        context.dataStore.edit { it[Keys.HEADING_SCALE] = percent.coerceIn(85, 125) }
    }

    suspend fun setLineHeightRatio(ratio: Float) {
        context.dataStore.edit { it[Keys.LINE_HEIGHT] = ratio.coerceIn(1.4f, 2.4f) }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setNotificationsRead(read: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_READ] = read }
    }

    suspend fun resetSettings() {
        context.dataStore.edit { it.clear() }
    }
}
