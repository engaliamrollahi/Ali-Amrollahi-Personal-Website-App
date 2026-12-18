package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage

fun buildSiteSyncScript(theme: String, lang: String): String = """
    (function() {
        try {
            document.body.classList.add('app-embed');
            var wantLight = ('$theme' === 'light');
            var wantEn = ('$lang' === 'en');
            if (typeof window.__appSync === 'function') {
                window.__appSync(wantLight, wantEn);
            } else {
                var isCurrentlyLight = document.body.classList.contains('light');
                if (isCurrentlyLight !== wantLight) {
                    var themeBtn = document.getElementById('theme');
                    if (themeBtn) themeBtn.click();
                    else document.body.classList.toggle('light', wantLight);
                }
                var isCurrentlyEn = (document.documentElement.lang === 'en');
                if (isCurrentlyEn !== wantEn) {
                    var langBtn = document.getElementById('language');
                    if (langBtn) langBtn.click();
                }
            }
        } catch (err) {}
    })();
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedPageWebView(
    targetUrl: String,
    reloadNonce: Int,
    useDarkTheme: Boolean,
    language: SiteLanguage,
    enableJavaScript: Boolean,
    onProgressChange: (Int) -> Unit,
    onAppTabRedirect: ((WebsitePage) -> Unit)? = null,
    onWebViewReady: ((WebView) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    val themeArg = if (useDarkTheme) "dark" else "light"
    val langArg = language.code

    LaunchedEffect(useDarkTheme, language, enableJavaScript) {
        val view = webViewRef ?: return@LaunchedEffect
        if (enableJavaScript) {
            view.evaluateJavascript(buildSiteSyncScript(themeArg, langArg), null)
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
                                view?.evaluateJavascript(buildSiteSyncScript(themeArg, langArg), null)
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
                                    // Smoothly scroll inside the active WebView when clicking section links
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
