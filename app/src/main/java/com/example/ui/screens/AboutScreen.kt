package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.ui.components.EmbeddedPageWebView
import com.example.ui.components.toPersianDigits
import com.example.ui.components.toPersianNumber
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioUiState

@Composable
fun AboutScreen(
    uiState: PortfolioUiState,
    useDarkTheme: Boolean,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
    onNavigatePageTab: (WebsitePage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    var showWebVersion by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showWebVersion,
                onClick = { showWebVersion = false },
                label = { Text(if (isEnglish) "Native About & App Info" else "نمای بومی درباره من") },
                modifier = Modifier.testTag("about_native_chip")
            )
            FilterChip(
                selected = showWebVersion,
                onClick = { showWebVersion = true },
                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(if (isEnglish) "HTML Page (about.html)" else "صفحه وب (about.html)") },
                modifier = Modifier.testTag("about_web_chip")
            )
        }

        if (showWebVersion) {
            EmbeddedPageWebView(
                targetUrl = uiState.urlForPage(WebsitePage.ABOUT),
                reloadNonce = uiState.reloadNonce,
                useDarkTheme = useDarkTheme,
                language = uiState.settings.language,
                enableJavaScript = uiState.settings.enableJavaScript,
                onProgressChange = {},
                onAppTabRedirect = onNavigatePageTab,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Profile Header Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(SolarAmber.copy(alpha = 0.16f), Color.Transparent)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ali_avatar),
                                contentDescription = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, SolarAmber, CircleShape)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish)
                                    "Electrical Engineer · PhD Student in Power Systems"
                                else
                                    "مهندس برق · دانشجوی دکتری سیستم‌های قدرت (دانشگاه یزد)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GridCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = SolarAmber,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (isEnglish)
                                        "Version ${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}"
                                    else
                                        "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()} • بیلد ${BuildConfig.VERSION_CODE.toPersianNumber()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF071426),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Highlights Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            icon = Icons.Rounded.School,
                            title = if (isEnglish) "Academic" else "تحصیلات",
                            value = if (isEnglish) "PhD Power" else "دکتری قدرت",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            icon = Icons.Rounded.WbSunny,
                            title = if (isEnglish) "Energy" else "انرژی پاک",
                            value = if (isEnglish) "Solar PV" else "نیروگاه خورشیدی",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            icon = Icons.Rounded.ElectricBolt,
                            title = if (isEnglish) "Research" else "پژوهش",
                            value = if (isEnglish) "Grid Stability" else "پایداری شبکه",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Biography & Approach + Version 7.0 Release Notes
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Electrical Engineering with a Practical Perspective" else "مهندسی برق با نگاه کاربردی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish)
                                    "I'm Ali Amrollahi, a PhD student in Electrical Engineering (Power Systems) at the University of Yazd. My interests connect power systems, solar plants, equipment monitoring, active/reactive power control, and voltage/frequency stability."
                                else
                                    "من علی امراللهی هستم؛ دانشجوی دکتری مهندسی برق، گرایش قدرت در دانشگاه یزد. مسیر حرفه‌ای و پژوهشی من بر ارتباط میان سیستم‌های قدرت، نیروگاه‌های خورشیدی، پایش تجهیزات، کنترل توان اکتیو و راکتیو و پایداری ولتاژ و فرکانس متمرکز است.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = if (isEnglish) "Version 7.0 Release Notes" else "تغییرات نسخه ۷.۰ (بیلد ۷)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish)
                                    "• Redesigned personal website monogram icon (AA) matching the #071426 portfolio palette\n• Elevated About, Projects, Skills, and Contact into native App Tabs while streamlining the Home webpage\n• Integrated Gemini API via Firebase AI Logic with App Check & zero mandatory Google Sign-In\n• Added lightweight Google Play Flexible In-App Updates\n• Synced standalone /website/ HTML/CSS/JS and updated About, Settings, Guide & Readme"
                                else
                                    "• طراحی آیکون اختصاصی وب‌سایت شخصی (مونوگرام AA) هماهنگ با رنگ‌سازمانی #071426\n• انتقال تب‌های سایت (درباره من، پروژه‌ها، مهارت‌ها و تماس) به تب‌های اصلی اپلیکیشن و حذف تب‌های تکراری از صفحه اصلی\n• افزودن سرویس Gemini API و Firebase AI Logic با دستیار هوشمند بدون نیاز به ورود اجباری گوگل\n• پیاده‌سازی سیستم آپدیت کم‌حجم Google Play (Flexible In-App Update)\n• همگام‌سازی کامل با پوشه website/ و بروزرسانی تب‌های راهنما، تنظیمات، درباره من و Readme.MD",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Lightweight Play In-App Update card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = GridCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "Google Play In-App Update" else "سیستم به‌روزرسانی گوگل‌پلی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = formatPlayUpdateStatus(playUpdateState, isEnglish),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (playUpdateState is PlayUpdateState.DownloadedReadyToInstall) {
                                Button(
                                    onClick = onInstallDownloadedUpdate,
                                    colors = ButtonDefaults.buttonColors(containerColor = GridCyan),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isEnglish) "Restart & Install Update" else "نصب آپدیت و راه‌اندازی مجدد", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onCheckPlayUpdate,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("about_check_update_btn")
                                ) {
                                    Text(if (isEnglish) "Check Google Play Update" else "بررسی نسخه جدید در گوگل‌پلی")
                                }
                            }
                        }
                    }
                }

                // Direct Links
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://engaliamrollahi.github.io")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEnglish) "Open Live Website (engaliamrollahi.github.io)" else "مشاهده وب‌سایت در مرورگر (engaliamrollahi.github.io)",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/engaliamrollahi/EngAliAmrollahi.github.io")))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isEnglish) "View Source Repository on GitHub" else "مشاهده سورس سایت در GitHub")
                        }
                    }
                }
            }
        }
    }
}

fun formatPlayUpdateStatus(state: PlayUpdateState, isEnglish: Boolean): String = when (state) {
    PlayUpdateState.Idle ->
        if (isEnglish) "Ready to check Google Play Store for lightweight flexible updates."
        else "آماده بررسی نسخه جدید از طریق سرویس سبک Google Play."
    PlayUpdateState.Checking ->
        if (isEnglish) "Checking Google Play Store..."
        else "در حال استعلام نسخه از گوگل‌پلی..."
    is PlayUpdateState.UpToDate ->
        if (isEnglish) "You are on the latest version (Build ${state.versionCode})."
        else "شما از آخرین نسخه استفاده می‌کنید (بیلد ${state.versionCode.toPersianNumber()})."
    is PlayUpdateState.Available ->
        if (isEnglish) "Update available (Build ${state.availableVersionCode}). Flexible download started."
        else "نسخه جدید (بیلد ${state.availableVersionCode.toPersianNumber()}) در گوگل‌پلی موجود است."
    is PlayUpdateState.Downloading ->
        if (isEnglish) "Downloading update in background: ${state.progressPercent}%"
        else "در حال دانلود پس‌زمینه: ${state.progressPercent.toPersianNumber()}٪"
    PlayUpdateState.DownloadedReadyToInstall ->
        if (isEnglish) "Update downloaded! Tap below to finish installation."
        else "آپدیت دانلود شد و آماده نصب و راه‌اندازی مجدد است."
    is PlayUpdateState.UnavailableOrError ->
        if (isEnglish) "Play Store check skipped (${state.reason})."
        else "استعلام گوگل‌پلی روی این دستگاه فعال نیست (${state.reason})."
}

@Composable
private fun MetricBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
