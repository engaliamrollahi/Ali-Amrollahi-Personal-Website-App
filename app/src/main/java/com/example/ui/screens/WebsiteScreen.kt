package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioUiState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsiteScreen(
    uiState: PortfolioUiState,
    useDarkTheme: Boolean,
    onSelectPage: (WebsitePage) -> Unit,
    onUrlNavigated: (String) -> Unit,
    onToggleSourceMode: () -> Unit,
    onReload: () -> Unit,
    onProgressChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    val themeArg = if (useDarkTheme) "dark" else "light"
    val langArg = uiState.settings.language.code

    fun buildSyncScript(theme: String, lang: String): String = """
        (function() {
            try {
                localStorage.setItem('site-theme', '$theme');
                localStorage.setItem('site-language', '$lang');
                document.body.classList.toggle('light', '$theme' === 'light');
                var icon = document.getElementById('themeIcon');
                if (icon) icon.textContent = '$theme' === 'dark' ? '☾' : '☀';
                document.documentElement.lang = '$lang';
                document.documentElement.dir = '$lang' === 'fa' ? 'rtl' : 'ltr';
                document.querySelectorAll('[data-fa][data-en]').forEach(function(e) {
                    e.textContent = e.dataset['$lang'];
                });
                var flag = document.getElementById('flag');
                if (flag) flag.textContent = '$lang' === 'fa' ? '🇮🇷' : '🇺🇸';
                var lbl = document.getElementById('langLabel');
                if (lbl) lbl.textContent = '$lang' === 'fa' ? 'EN' : 'فا';
            } catch (err) {}
        })();
    """.trimIndent()

    LaunchedEffect(useDarkTheme, uiState.settings.language, uiState.settings.enableJavaScript) {
        val view = webViewRef ?: return@LaunchedEffect
        if (uiState.settings.enableJavaScript) {
            view.evaluateJavascript(buildSyncScript(themeArg, langArg), null)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Compact Website Control Strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                        "سورس کامل GitHub (آفلاین)"
                                    uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE && isEnglish ->
                                        "Bundled GitHub Source (Offline)"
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
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.activePage.liveUrl))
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

                // Quick Page Chips synced with HTML files
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(WebsitePage.entries) { page ->
                        val selected = uiState.activePage == page
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPage(page) },
                            label = {
                                Text(
                                    text = if (isEnglish) page.titleEn else page.titleFa,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarAmber,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("site_page_chip_${page.name.lowercase()}")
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

        // Embedded Website WebView
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("portfolio_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = uiState.settings.enableJavaScript
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        @Suppress("DEPRECATION")
                        settings.allowFileAccessFromFileURLs = true
                        @Suppress("DEPRECATION")
                        settings.allowUniversalAccessFromFileURLs = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                onProgressChange(newProgress)
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                canGoBack = view?.canGoBack() == true
                                onProgressChange(100)
                                if (url != null) {
                                    onUrlNavigated(url)
                                }
                                if (uiState.settings.enableJavaScript) {
                                    view?.evaluateJavascript(buildSyncScript(themeArg, langArg), null)
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url ?: return false
                                val urlStr = target.toString()
                                val isInternal = urlStr.startsWith("file:///android_asset/website/") ||
                                    target.host?.contains("engaliamrollahi.github.io") == true
                                return if (isInternal) {
                                    false
                                } else {
                                    runCatching {
                                        ctx.startActivity(Intent(Intent.ACTION_VIEW, target))
                                    }
                                    true
                                }
                            }
                        }

                        webViewRef = this
                        tag = "${uiState.activeUrl}_${uiState.reloadNonce}"
                        loadUrl(uiState.activeUrl)
                    }
                },
                update = { webView ->
                    webView.settings.javaScriptEnabled = uiState.settings.enableJavaScript
                    val tagKey = "${uiState.activeUrl}_${uiState.reloadNonce}"
                    if (webView.tag != tagKey) {
                        webView.tag = tagKey
                        if (webView.url != uiState.activeUrl) {
                            webView.loadUrl(uiState.activeUrl)
                        }
                    }
                }
            )
        }
    }
}
