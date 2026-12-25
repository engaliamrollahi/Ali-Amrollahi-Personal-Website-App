package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    uiState: PortfolioUiState,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
    onOpenGemini: () -> Unit,
    onOpenWebView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val context = LocalContext.current
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()
    val buildNatural = if (isEnglish) BuildConfig.VERSION_CODE.toString() else BuildConfig.VERSION_CODE.toString().toPersianDigits()

    fun openUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    val highlights = if (isEnglish) {
        listOf(
            "Fixed launcher & in-app icon unification: adaptive icon now uses the rich solar & cooling tower artwork on its exact #000329 background.",
            "Fixed top header overlap with Android status bar clock, notification icons, and display cutouts.",
            "Unified scrollable Home screen with all 8 portfolio sections — zero tab bars (Zaban-Eshareh layout).",
            "Fixed RTL bidirectional order for technical metrics like 10 MW in Persian mode.",
            "Settings organized cleanly into 5 expandable accordion folders with 2×3 Hub Menu.",
            "Gemini AI via Firebase AI Logic (no mandatory login) and Google Play Flexible Updates (Version $versionNatural)."
        )
    } else {
        listOf(
            "رفع مغایرت آیکون لانچر با سورس برنامه: آیکون تطبیقی اندروید اکنون دقیقاً از تصویر اصلی پنل خورشیدی و برج خنک‌کننده روی پس‌زمینه همرنگ (#000329) استفاده می‌کند.",
            "رفع تداخل سربرگ برنامه با ساعت، آیکون‌های نوتیفیکیشن، باتری و بریدگی صفحه‌نمایش گوشی.",
            "اصلاح نمایش عبارت‌های فنی مانند 10 MW در چیدمان راست‌به‌چپ فارسی.",
            "حفظ صفحه اصلی یکپارچه بدون تب، منوی تمام‌صفحه ۲×۳ و ۵ پوشه بازشوی تنظیمات مشابه زبان اشاره.",
            "دستیار هوش مصنوعی Gemini مبتنی بر Firebase AI Logic بدون نیاز به ورود اجباری گوگل.",
            "شماره‌گذاری طبیعی نسخه‌ها (نسخه $versionNatural) و پشتیبانی از آپدیت کم‌حجم گوگل‌پلی."
        )
    }

    val updateStatusText = when (playUpdateState) {
        is PlayUpdateState.DownloadedReadyToInstall ->
            if (isEnglish) "New update downloaded and ready to install." else "نسخه جدید دانلود شده و آماده نصب است."
        is PlayUpdateState.Available ->
            if (isEnglish) "Update available on Google Play." else "به‌روزرسانی جدید در گوگل‌پلی در دسترس است."
        is PlayUpdateState.Downloading ->
            if (isEnglish) "Downloading update..." else "در حال دریافت به‌روزرسانی..."
        is PlayUpdateState.Checking ->
            if (isEnglish) "Checking Google Play..." else "در حال بررسی گوگل‌پلی..."
        is PlayUpdateState.UpToDate ->
            if (isEnglish) "You are on the latest version." else "شما از آخرین نسخه استفاده می‌کنید."
        else ->
            if (isEnglish) "Flexible Play Updates are active." else "سیستم آپدیت کم‌حجم گوگل‌پلی فعال است."
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .testTag("about_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "ABOUT",
                    eyebrow = if (isEnglish) "ABOUT APP & AUTHOR" else "درباره برنامه و سازنده",
                    titlePrefix = if (isEnglish) "Ali Amrollahi — Version" else "علی امراللهی — نسخه",
                    titleHighlight = versionNatural,
                    subtitle = if (isEnglish)
                        "Official portfolio app & synced website source for power systems engineering and software projects."
                    else
                        "اپلیکیشن رسمی پورتفولیو و وب‌سایت شخصی در حوزه مهندسی برق، انرژی خورشیدی و توسعه نرم‌افزار."
                )
            }

            // Brand & Author Hero Card
            item {
                SiteCard(
                    padding = 18.dp,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ali_avatar),
                                contentDescription = if (isEnglish) "Ali Amrollahi portrait" else "تصویر علی امراللهی",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Image(
                                painter = painterResource(id = R.drawable.ic_website_logo),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(2.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (isEnglish)
                                    "Solar Plant Manager · PhD Student in Power Systems · Android & Web Developer"
                                else
                                    "مدیر نیروگاه خورشیدی · دانشجوی دکتری سیستم‌های قدرت · توسعه‌دهنده اندروید و وب",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = CleanEnergyGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isEnglish) "Version $versionNatural (Build $buildNatural)" else "نسخه $versionNatural (ساخت $buildNatural)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // What's new in Version 10
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "What's New in Version $versionNatural" else "ویژگی‌ها و تغییرات نسخه $versionNatural",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        highlights.forEach { point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CleanEnergyGreen,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(17.dp)
                                )
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Technical & Play Updates Card
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Version & Updates" else "اطلاعات نسخه و به‌روزرسانی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AboutMetaRow(
                        label = if (isEnglish) "Version" else "نسخه برنامه",
                        value = if (isEnglish) "Version $versionNatural (natural)" else "نسخه $versionNatural (عدد طبیعی)"
                    )
                    AboutMetaRow(
                        label = if (isEnglish) "Build Code" else "کد ساخت",
                        value = buildNatural
                    )
                    AboutMetaRow(
                        label = if (isEnglish) "AI Engine" else "موتور هوش مصنوعی",
                        value = if (isEnglish) "Firebase AI Logic (Gemini)" else "Firebase AI Logic (جمنای)"
                    )
                    AboutMetaRow(
                        label = if (isEnglish) "Update Status" else "وضعیت آپدیت",
                        value = updateStatusText,
                        showDivider = false
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (playUpdateState is PlayUpdateState.DownloadedReadyToInstall) {
                            Button(
                                onClick = onInstallDownloadedUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = CleanEnergyGreen),
                                modifier = Modifier.testTag("about_install_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isEnglish) "Install Update" else "نصب نسخه جدید")
                            }
                        } else {
                            Button(
                                onClick = onCheckPlayUpdate,
                                modifier = Modifier.testTag("about_check_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isEnglish) "Check Play Updates" else "بررسی آپدیت گوگل‌پلی")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenGemini,
                            modifier = Modifier.testTag("about_open_gemini_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEnglish) "Open Gemini AI" else "دستیار ✦ AI")
                        }
                    }
                }
            }

            // Official Links Card
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Official Links" else "پیوندهای رسمی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { openUrl("https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("about_resume_btn")
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEnglish) "Online Resume" else "رزومه آنلاین")
                        }
                        OutlinedButton(
                            onClick = { openUrl("https://github.com/engaliamrollahi") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("about_github_btn")
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GitHub")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                        OutlinedButton(
                            onClick = { openUrl("https://engaliamrollahi.github.io") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("about_website_btn")
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEnglish) "Website" else "وب‌سایت")
                        }
                        OutlinedButton(
                            onClick = onOpenWebView,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("about_embedded_web_btn")
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEnglish) "Open In-App Web" else "نمای وب داخلی")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutMetaRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
