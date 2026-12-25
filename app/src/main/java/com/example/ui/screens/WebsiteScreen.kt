package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.components.EmbeddedPageWebView
import com.example.ui.viewmodel.PortfolioUiState

@Composable
fun WebsiteScreen(
    uiState: PortfolioUiState,
    useDarkTheme: Boolean,
    onOpenPageTab: (WebsitePage) -> Unit,
    onToggleSourceMode: () -> Unit,
    onReload: () -> Unit,
    onProgressChange: (Int) -> Unit,
    onChatHistoryFromWeb: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val isOffline = uiState.settings.sourceMode == WebsiteSourceMode.LOCAL_GITHUB_SOURCE
    val chatHistoryJson = com.example.data.local.SharedChatHistoryCodec.encode(uiState.aiMessages)

    Column(modifier = modifier.fillMaxSize()) {
        // Slim embedded source status strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onToggleSourceMode,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("webview_toggle_source_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOffline) Icons.Rounded.PhoneAndroid else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isOffline) {
                                if (isEnglish) "Offline GitHub Source" else "سورس آفلاین داخل برنامه"
                            } else {
                                if (isEnglish) "Live GitHub Pages" else "نسخه آنلاین سایت"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onReload,
                    modifier = Modifier.testTag("webview_reload_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = if (isEnglish) "Reload" else "بارگذاری مجدد"
                    )
                }
            }
        }

        AnimatedVisibility(visible = uiState.webLoadingProgress in 1..99) {
            LinearProgressIndicator(
                progress = { uiState.webLoadingProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        EmbeddedPageWebView(
            targetUrl = uiState.activeUrl,
            reloadNonce = uiState.reloadNonce,
            useDarkTheme = useDarkTheme,
            language = uiState.settings.language,
            enableJavaScript = uiState.settings.enableJavaScript,
            fontSizeSp = uiState.settings.fontSizeSp,
            headingScalePercent = uiState.settings.headingScalePercent,
            lineHeightRatio = uiState.settings.lineHeightRatio,
            highContrast = uiState.settings.highContrast,
            chatHistoryJson = chatHistoryJson,
            onChatHistoryFromWeb = onChatHistoryFromWeb,
            onProgressChange = onProgressChange,
            onAppTabRedirect = onOpenPageTab,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
