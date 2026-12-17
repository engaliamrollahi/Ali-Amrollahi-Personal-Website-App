package com.example.ui.components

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage

fun buildSiteSyncScript(theme: String, lang: String): String = """
    (function() {
        try {
            localStorage.setItem('site-theme', '$theme');
            localStorage.setItem('site-language', '$lang');
            document.body.classList.add('app-embed');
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
    val context = LocalContext.current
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
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val target = request?.url ?: return false
                            val urlStr = target.toString()
                            val clean = urlStr.substringBefore('#').substringBefore('?').trimEnd('/')

                            val matchedPage = when {
                                clean.endsWith("pages/about.html") -> WebsitePage.ABOUT
                                clean.endsWith("pages/projects.html") -> WebsitePage.PROJECTS
                                clean.endsWith("pages/skills.html") -> WebsitePage.SKILLS
                                clean.endsWith("pages/contact.html") -> WebsitePage.CONTACT
                                clean.endsWith("index.html") || clean == "https://engaliamrollahi.github.io" -> WebsitePage.HOME
                                else -> null
                            }

                            if (matchedPage != null && onAppTabRedirect != null) {
                                onAppTabRedirect(matchedPage)
                                return true
                            }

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
