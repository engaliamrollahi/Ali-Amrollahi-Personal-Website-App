package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage

fun buildSiteSyncScript(
    theme: String,
    lang: String,
    fontSizeSp: Int = 16,
    headingScalePercent: Int = 100,
    lineHeightRatio: Float = 1.85f,
    highContrast: Boolean = false
): String {
    val lineHeightSetting = (lineHeightRatio * 10f).coerceIn(14f, 24f)
    return """
        (function() {
            try {
                document.documentElement.setAttribute('data-app-embed', '1');
                var visual = {
                    fontSize: $fontSizeSp,
                    headingScale: $headingScalePercent,
                    lineHeight: $lineHeightSetting,
                    highContrast: $highContrast
                };
                if (typeof window.__appSync === 'function') {
                    window.__appSync('$theme', '$lang', visual);
                } else {
                    document.documentElement.dataset.theme = '$theme';
                    document.documentElement.lang = '$lang';
                    document.documentElement.dir = ('$lang' === 'fa') ? 'rtl' : 'ltr';
                    document.documentElement.classList.toggle('high-contrast', $highContrast);
                }
            } catch (err) {}
        })();
    """.trimIndent()
}

fun buildChatHistorySyncScript(chatHistoryJson: String): String {
    val safeArray = chatHistoryJson.ifBlank { "[]" }
    return """
        (function() {
            try {
                var history = $safeArray;
                localStorage.setItem('ali-shared-gemini-history', JSON.stringify(history));
                if (typeof window.__appSyncChatHistory === 'function') {
                    window.__appSyncChatHistory(history);
                }
            } catch (err) {}
        })();
    """.trimIndent()
}

private class SharedChatJsBridge(
    private val getHistoryJson: () -> String,
    private val onHistoryUpdated: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun getSharedChatHistory(): String = getHistoryJson()

    @JavascriptInterface
    fun saveSharedChatHistory(rawJson: String?) {
        val payload = rawJson ?: "[]"
        mainHandler.post {
            onHistoryUpdated(payload)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedPageWebView(
    targetUrl: String,
    reloadNonce: Int,
    useDarkTheme: Boolean,
    language: SiteLanguage,
    enableJavaScript: Boolean,
    fontSizeSp: Int = 16,
    headingScalePercent: Int = 100,
    lineHeightRatio: Float = 1.85f,
    highContrast: Boolean = false,
    chatHistoryJson: String = "[]",
    onChatHistoryFromWeb: ((String) -> Unit)? = null,
    onProgressChange: (Int) -> Unit,
    onAppTabRedirect: ((WebsitePage) -> Unit)? = null,
    onWebViewReady: ((WebView) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    val latestHistoryJson by rememberUpdatedState(chatHistoryJson)
    val latestOnChatHistoryFromWeb by rememberUpdatedState(onChatHistoryFromWeb)

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    val themeArg = if (useDarkTheme) "dark" else "light"
    val langArg = language.code

    LaunchedEffect(useDarkTheme, language, enableJavaScript, fontSizeSp, headingScalePercent, lineHeightRatio, highContrast) {
        val view = webViewRef ?: return@LaunchedEffect
        if (enableJavaScript) {
            view.evaluateJavascript(
                buildSiteSyncScript(themeArg, langArg, fontSizeSp, headingScalePercent, lineHeightRatio, highContrast),
                null
            )
        }
    }

    LaunchedEffect(chatHistoryJson, enableJavaScript) {
        val view = webViewRef ?: return@LaunchedEffect
        if (enableJavaScript) {
            view.evaluateJavascript(buildChatHistorySyncScript(chatHistoryJson), null)
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("portfolio_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = enableJavaScript
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    @Suppress("DEPRECATION")
                    settings.allowFileAccessFromFileURLs = true
                    @Suppress("DEPRECATION")
                    settings.allowUniversalAccessFromFileURLs = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT

                    addJavascriptInterface(
                        SharedChatJsBridge(
                            getHistoryJson = { latestHistoryJson },
                            onHistoryUpdated = { json -> latestOnChatHistoryFromWeb?.invoke(json) }
                        ),
                        "AliAppBridge"
                    )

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
                            if (enableJavaScript) {
                                view?.evaluateJavascript(
                                    buildSiteSyncScript(
                                        themeArg,
                                        langArg,
                                        fontSizeSp,
                                        headingScalePercent,
                                        lineHeightRatio,
                                        highContrast
                                    ),
                                    null
                                )
                                view?.evaluateJavascript(
                                    buildChatHistorySyncScript(latestHistoryJson),
                                    null
                                )
                            }
                            val anchor = targetUrl.substringAfter('#', "")
                            if (anchor.isNotEmpty() && anchor != "home") {
                                view?.evaluateJavascript(
                                    "document.getElementById('$anchor')?.scrollIntoView({behavior:'instant'});",
                                    null
                                )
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

                            if (isInternal) {
                                val fragment = target.fragment
                                if (!fragment.isNullOrEmpty() && fragment != "home") {
                                    val mapped = WebsitePage.entries.firstOrNull { it.anchor == fragment }
                                    if (mapped != null && onAppTabRedirect != null) {
                                        onAppTabRedirect(mapped)
                                    }
                                    view?.evaluateJavascript(
                                        "document.getElementById('$fragment')?.scrollIntoView({behavior:'smooth'});",
                                        null
                                    )
                                    return true
                                }
                                return false
                            }

                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, target))
                            }
                            return true
                        }
                    }

                    webViewRef = this
                    onWebViewReady?.invoke(this)
                    tag = "${targetUrl}_$reloadNonce"
                    loadUrl(targetUrl)
                }
            },
            update = { webView ->
                webView.settings.javaScriptEnabled = enableJavaScript
                val tagKey = "${targetUrl}_$reloadNonce"
                if (webView.tag != tagKey) {
                    webView.tag = tagKey
                    if (webView.url != targetUrl) {
                        webView.loadUrl(targetUrl)
                    }
                }
            }
        )
    }
}
