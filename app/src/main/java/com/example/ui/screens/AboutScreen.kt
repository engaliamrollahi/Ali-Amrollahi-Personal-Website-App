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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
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
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.CleanEnergyGreen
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
                label = { Text(if (isEnglish) "Native Resume & Profile" else "نمای بومی معرفی و سوابق") },
                modifier = Modifier.testTag("about_native_chip")
            )
            FilterChip(
                selected = showWebVersion,
                onClick = { showWebVersion = true },
                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(if (isEnglish) "Web Section (#profile)" else "بخش وب (#profile)") },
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
                // Hero Profile Card matching index.html hero + portrait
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
                                        listOf(SolarAmber.copy(alpha = 0.16f), AccentPurple.copy(alpha = 0.08f), Color.Transparent)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ali_avatar),
                                contentDescription = if (isEnglish) "Ali Amrollahi Portrait" else "تصویر علی امراللهی",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, GridCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish)
                                    "Electrical Engineer & PhD Student in Power Systems"
                                else
                                    "مهندس برق و دانشجوی دکتری مهندسی برق ـ گرایش قدرت",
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

                // Quick Stats (10 MW, 202 Inverters, PhD) from index.html
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            icon = Icons.Rounded.WbSunny,
                            title = if (isEnglish) "10 MW" else "۱۰ مگاوات",
                            value = if (isEnglish) "Plant Capacity" else "ظرفیت نیروگاه",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            icon = Icons.Rounded.PrecisionManufacturing,
                            title = if (isEnglish) "202" else "۲۰۲",
                            value = if (isEnglish) "Inverters" else "اینورتر فعال",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            icon = Icons.Rounded.School,
                            title = "PhD",
                            value = if (isEnglish) "Power Research" else "پژوهش قدرت",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 01 / PROFILE Overview + Info Table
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
                                text = if (isEnglish) "From Industrial Operations to Grid Research" else "از بهره‌برداری صنعتی تا پژوهش شبکه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish)
                                    "My work connects electrical engineering, solar power plant operations, and power systems research. Monitoring equipment, troubleshooting, investigating inverter communication issues, and preparing technical reports have provided practical insight into plant performance."
                                else
                                    "زمینه فعالیت من در نقطه اتصال مهندسی برق، بهره‌برداری نیروگاه خورشیدی و پژوهش در سیستم‌های قدرت قرار دارد. تجربه پایش تجهیزات، بررسی خطاها، پیگیری مشکلات ارتباطی اینورترها و تهیه گزارش‌های فنی، دیدی عملیاتی نسبت به عملکرد نیروگاه ایجاد کرده است.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = if (isEnglish) "Overview" else "اطلاعات کلی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GridCyan
                            )
                            InfoLine(if (isEnglish) "Full Name" else "نام و نام خانوادگی", if (isEnglish) "Ali Amrollahi" else "علی امراللهی")
                            InfoLine(if (isEnglish) "Field of Study" else "حوزه تحصیلی", if (isEnglish) "Electrical Engineering — Power Systems" else "مهندسی برق ـ قدرت")
                            InfoLine(if (isEnglish) "Academic Status" else "وضعیت تحصیلی", if (isEnglish) "PhD Student" else "دانشجوی دکتری")
                            InfoLine(if (isEnglish) "University" else "دانشگاه", if (isEnglish) "University of Yazd" else "دانشگاه یزد")
                            InfoLine(if (isEnglish) "Professional Field" else "حوزه حرفه‌ای", if (isEnglish) "Solar Power Plant Operations" else "بهره‌برداری نیروگاه خورشیدی")
                        }
                    }
                }

                // 02 / EDUCATION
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = GridCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "Academic Journey" else "مسیر آموزشی و تحصیلات",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            uiState.educationItems.forEachIndexed { idx, edu ->
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEnglish) "${edu.degreeEn} · ${edu.fieldEn}" else "${edu.degreeFa} · ${edu.fieldFa}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (isEnglish) "${edu.universityEn} (${edu.periodEn})" else "${edu.universityFa} (${edu.periodFa})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = if (edu.isActive) GridCyan.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(1.dp, if (edu.isActive) GridCyan else MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Text(
                                            text = if (isEnglish) edu.statusEn else edu.statusFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (edu.isActive) GridCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 03 / EXPERIENCE Header
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = SolarAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Industrial Operations Experience" else "سوابق کاری در محیط واقعی صنعت",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(uiState.experienceItems, key = { it.id }) { exp ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) exp.titleEn else exp.titleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isEnglish) exp.orgSubtitleEn else exp.orgSubtitleFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GridCyan
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(99.dp)
                                ) {
                                    Text(
                                        text = if (isEnglish) exp.badgeEn else exp.badgeFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isEnglish) exp.summaryEn else exp.summaryFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            val tasks = if (isEnglish) exp.tasksEn else exp.tasksFa
                            tasks.forEach { task ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = CleanEnergyGreen,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = task,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Version 8.0 Release Notes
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
                                Icon(Icons.Rounded.ElectricBolt, contentDescription = null, tint = SolarAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "Version 8.0 Release Notes" else "تغییرات نسخه ۸.۰ (بیلد ۸)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isEnglish)
                                    "• Updated app launcher & top-bar brand icon to match website favicon.svg (#0B1C32 chevron)\n• Synced full updated EngAliAmrollahi.github.io single-page resume source into /website/ and native Compose views\n• Added real portrait image, 10 MW / 202 inverters specs, Education table, Chadormalu Industrial Experience, 11 GitHub projects, Field Visuals & Academic projects\n• Updated WebView bilingual/theme sync bridge for the new script.js engine\n• Preserved Gemini AI (no mandatory Google Sign-In) and Play Flexible In-App Updates"
                                else
                                    "• تغییر آیکون اپلیکیشن و نشان نوار بالا دقیقاً مطابق لوگوی سایت (favicon.svg)\n• همگام‌سازی کامل با سورس جدید تک‌صفحه‌ای مخزن گیت‌هاب (index.html، style.css، script.js و تصاویر جدید)\n• افزودن عکس واقعی، آمار ۱۰ مگاوات / ۲۰۲ اینورتر، جدول تحصیلات، سوابق چادرملو، ۱۱ پروژه گیت‌هاب، حوزه‌های فعالیت و پروژه‌های دانشگاهی\n• بروزرسانی پل جاوااسکریپت WebView برای هماهنگی دقیق زبان و پوسته با script.js جدید\n• حفظ سرویس جمنای AI بدون لاگین اجباری و سیستم آپدیت کم‌حجم گوگل‌پلی + بروزرسانی تب‌ها و Readme.MD",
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

                // Direct Links (Website, CV Builder, GitHub Source)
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
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3")))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isEnglish) "Full Online Resume (CV Builder) ↗" else "رزومه کامل آنلاین (CV Builder) ↗")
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

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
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
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GridCyan)
            Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
