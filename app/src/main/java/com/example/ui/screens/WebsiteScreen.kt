package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.components.EmbeddedPageWebView
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioUiState

@Composable
fun WebsiteScreen(
    uiState: PortfolioUiState,
    useDarkTheme: Boolean,
    onOpenPageTab: (WebsitePage) -> Unit,
    onToggleSourceMode: () -> Unit,
    onReload: () -> Unit,
    onProgressChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val homeUrl = uiState.urlForPage(WebsitePage.HOME)

    Column(modifier = modifier.fillMaxSize()) {
        // Slim Home Source Strip (tabs removed from home page and placed in App Navigation)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE)
                        MaterialTheme.colorScheme.secondaryContainer
                    else
                        MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleSourceMode)
                        .testTag("website_source_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE)
                                Icons.Rounded.OfflineBolt else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE)
                                CleanEnergyGreen else SolarAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE && !isEnglish ->
                                    "صفحه اصلی سایت (آفلاین)"
                                uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE && isEnglish ->
                                    "Home Website (Offline)"
                                !isEnglish -> "نسخه آنلاین engaliamrollahi.github.io"
                                else -> "Live engaliamrollahi.github.io"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            webViewRef?.reload()
                            onReload()
                        },
                        modifier = Modifier.testTag("website_reload_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isEnglish) "Reload" else "بارگذاری مجدد"
                        )
                    }
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(WebsitePage.HOME.liveUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.testTag("website_open_browser_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = if (isEnglish) "Open in browser" else "باز کردن در مرورگر"
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = uiState.webLoadingProgress in 1..99) {
            LinearProgressIndicator(
                progress = { uiState.webLoadingProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = GridCyan
            )
        }

        EmbeddedPageWebView(
            targetUrl = homeUrl,
            reloadNonce = uiState.reloadNonce,
            useDarkTheme = useDarkTheme,
            language = uiState.settings.language,
            enableJavaScript = uiState.settings.enableJavaScript,
            onProgressChange = onProgressChange,
            onAppTabRedirect = { page ->
                if (page != WebsitePage.HOME) {
                    onOpenPageTab(page)
                }
            },
            onWebViewReady = { webViewRef = it },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}
