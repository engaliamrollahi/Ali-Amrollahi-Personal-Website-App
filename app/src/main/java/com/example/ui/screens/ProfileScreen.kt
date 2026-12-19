package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: PortfolioUiState,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
    onNavigateTab: (WebsitePage) -> Unit,
    onOpenGemini: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // HERO SECTION (mirroring .hero in website/index.html)
            item {
                SiteCard(
                    padding = 18.dp,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                    backgroundColor = MaterialTheme.colorScheme.surface
                ) {
                    // Availability Pill
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CleanEnergyGreen)
                            )
                            Text(
                                text = if (isEnglish)
                                    "Electrical Engineer · Solar Plant Manager · Software Developer"
                                else
                                    "مهندس برق · مدیر نیروگاه خورشیدی · توسعه‌دهنده نرم‌افزار",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isEnglish) "PROFESSIONAL & ACADEMIC PROFILE" else "رزومه حرفه‌ای و دانشگاهی",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isEnglish)
                            "Electrical Engineering, Power Plant Operations & Android/Web Development"
                        else
                            "مهندسی برق، مدیریت بهره‌برداری نیروگاه و توسعه اندروید و وب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isEnglish)
                            "Solar power plant manager working in the control room, with hands-on experience in plant monitoring and operational troubleshooting. I also develop Android applications and independent websites, and am pursuing a PhD in Electrical Engineering (Power Systems) at the University of Yazd."
                        else
                            "مدیر نیروگاه خورشیدی و فعال در اتاق فرمان و کنترل، با تجربه پایش تجهیزات نیروگاهی و عیب‌یابی عملیاتی؛ در کنار توسعه اپلیکیشن‌های اندرویدی و وب‌سایت‌های مستقل. دانشجوی دکتری مهندسی برق ـ سیستم‌های قدرت در دانشگاه یزد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // CTA Buttons matching .hero-actions
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigateTab(WebsitePage.EXPERIENCE) },
                            shape = RoundedCornerShape(30.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("hero_experience_btn")
                        ) {
                            Text(
                                text = if (isEnglish) "Explore Experience ↘" else "مشاهده سوابق کاری ↘",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigateTab(WebsitePage.PROJECTS) },
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("hero_projects_btn")
                        ) {
                            Text(
                                text = if (isEnglish) "Selected Projects ✦" else "پروژه‌های منتخب ✦",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Hero Metrics (10 MW / Android / PhD)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetricItem(
                            value = "10 MW",
                            label = if (isEnglish) "Solar Plant Capacity" else "ظرفیت نیروگاه خورشیدی",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricItem(
                            value = "Android",
                            label = if (isEnglish) "App Development" else "توسعه اپلیکیشن",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricItem(
                            value = "PhD",
                            label = if (isEnglish) "Power Systems" else "سیستم‌های قدرت",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Framed 4:5 Portrait matching .hero-photo-frame + floating chips
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .widthIn(max = 320.dp)
                                .clip(RoundedCornerShape(30.dp))
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    ),
                                    shape = RoundedCornerShape(30.dp)
                                )
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(7.dp)
                        ) {
                            Box {
                                Image(
                                    painter = painterResource(id = R.drawable.img_ali_avatar),
                                    contentDescription = if (isEnglish) "Portrait of Ali Amrollahi" else "عکس اصلی علی امراللهی",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(4f / 5f)
                                        .clip(RoundedCornerShape(24.dp))
                                )

                                // Caption Overlay matching .hero-caption
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_website_logo),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Column {
                                            Text(
                                                text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isEnglish) "EE · Energy · Software" else "برق · انرژی · نرم‌افزار",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Floating Expertise Chips matching .chip-solar, .chip-control, .chip-code
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FloatingTagChip("☀", if (isEnglish) "Solar Energy" else "انرژی خورشیدی")
                        FloatingTagChip("⌘", if (isEnglish) "Control Room" else "اتاق فرمان و کنترل")
                        FloatingTagChip("⌘", if (isEnglish) "Software Development" else "توسعه نرم‌افزار")
                    }
                }
            }

            // 01 / PROFILE SECTION HEADING
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeadingBlock(
                    numberLabel = "01 / PROFILE",
                    eyebrow = if (isEnglish) "ABOUT ME" else "درباره من",
                    titlePrefix = if (isEnglish) "Connecting Industry, Research &" else "پیوند صنعت، پژوهش و",
                    titleHighlight = if (isEnglish) "Technology" else "فناوری",
                    subtitle = if (isEnglish)
                        "Combining practical power-plant operations with digital product development."
                    else
                        "ترکیب نگاه عملیاتی نیروگاهی با توانایی توسعه محصول دیجیتال."
                )
            }

            // Professional Summary Card
            item {
                SiteCard {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "✦",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEnglish) "Professional Summary" else "خلاصه حرفه‌ای",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isEnglish)
                            "Electrical engineer focused on solar power plant operations and management, control-room work, equipment monitoring, fault follow-up, and technical reporting. Alongside industrial work, I develop Android applications and websites, with projects spanning productivity, games, Windows utilities, and engineering content."
                        else
                            "مهندس برق با تمرکز بر بهره‌برداری و مدیریت نیروگاه خورشیدی، کار در اتاق فرمان و کنترل، پایش تجهیزات، پیگیری خطاها و تهیه گزارش‌های فنی. در کنار فعالیت صنعتی، توسعه‌دهنده اپلیکیشن‌های اندرویدی و وب‌سایت‌های شخصی و کاربردی هستم و پروژه‌هایی در حوزه بهره‌وری، بازی، ابزارهای ویندوزی و محتوای مهندسی توسعه داده‌ام.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isEnglish)
                            "My doctoral research focuses on how adaptive active- and reactive-power control of a solar plant can improve voltage and frequency stability in distribution networks."
                        else
                            "در مسیر دانشگاهی، پژوهش دکتری من بر اثر کنترل تطبیقی توان اکتیو و راکتیو نیروگاه خورشیدی بر پایداری ولتاژ و فرکانس شبکه توزیع متمرکز است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Professional Details Card (matching .facts-card)
            item {
                SiteCard {
                    Text(
                        text = if (isEnglish) "Professional Details" else "اطلاعات حرفه‌ای",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FactRow(
                        label = if (isEnglish) "Name" else "نام",
                        value = if (isEnglish) "Ali Amrollahi" else "علی امراللهی"
                    )
                    FactRow(
                        label = if (isEnglish) "Specialization" else "حوزه تخصصی",
                        value = if (isEnglish) "Electrical Engineering — Power Systems" else "مهندسی برق ـ سیستم‌های قدرت"
                    )
                    FactRow(
                        label = if (isEnglish) "Industry Role" else "جایگاه صنعتی",
                        value = if (isEnglish) "Solar Plant Manager / Control Room" else "مدیر نیروگاه خورشیدی / اتاق فرمان"
                    )
                    FactRow(
                        label = if (isEnglish) "Software Development" else "توسعه نرم‌افزار",
                        value = if (isEnglish) "Android & Web" else "اندروید و وب"
                    )
                    FactRow(
                        label = if (isEnglish) "University" else "دانشگاه",
                        value = if (isEnglish) "University of Yazd" else "دانشگاه یزد"
                    )
                    FactRow(
                        label = if (isEnglish) "App Version" else "نسخه برنامه",
                        value = if (isEnglish) "Version $versionNatural" else "نسخه $versionNatural",
                        showDivider = false
                    )
                }
            }

            // Version 9 Release Highlights & Play Store Flexible Update Card
            item {
                SiteCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = CleanEnergyGreen
                            )
                            Text(
                                text = if (isEnglish) "Release Notes — Version $versionNatural" else "تغییرات نسخه $versionNatural",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isEnglish) "v$versionNatural" else "نسخه $versionNatural",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isEnglish)
                            "Full visual & structural redesign matching EngAliAmrollahi.github.io with exact 8 tabs, natural integer versioning, new favicon app icon, interactive chart, publications carousel, search, notifications, personalization sliders, Gemini AI (no login), and Play Flexible Updates."
                        else
                            "بازطراحی کامل ظاهر و ساختار دقیقاً مطابق وب‌سایت جدید با هر ۸ تب ناوبری، شماره‌گذاری نسخه با اعداد طبیعی، آیکون جدید سایت، نمودار تعاملی، اسلایدر مقالات، جستجو، اعلان‌ها، تنظیمات شخصی‌سازی، دستیار جمنای بدون ورود گوگل و آپدیت کم‌حجم گوگل‌پلی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    val statusLabel = when (playUpdateState) {
                        is PlayUpdateState.DownloadedReadyToInstall ->
                            if (isEnglish) "Update downloaded — tap Install" else "نسخه جدید دانلود شده و آماده نصب است"
                        is PlayUpdateState.Downloading ->
                            if (isEnglish) "Downloading update (${playUpdateState.progressPercent}%)" else "در حال دانلود آپدیت (${playUpdateState.progressPercent.toString().toPersianDigits()}٪)"
                        is PlayUpdateState.Available ->
                            if (isEnglish) "New update available on Play Store (v${playUpdateState.availableVersionCode})" else "نسخه جدید در گوگل‌پلی در دسترس است (نسخه ${playUpdateState.availableVersionCode.toString().toPersianDigits()})"
                        is PlayUpdateState.Checking ->
                            if (isEnglish) "Checking Google Play..." else "در حال بررسی گوگل‌پلی..."
                        is PlayUpdateState.UpToDate ->
                            if (isEnglish) "App is up to date (Version $versionNatural)" else "برنامه به‌روز است (نسخه $versionNatural)"
                        else ->
                            if (isEnglish) "Lightweight Google Play Flexible Updates ready" else "سیستم به‌روزرسانی کم‌حجم گوگل‌پلی فعال است"
                    }

                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playUpdateState is PlayUpdateState.DownloadedReadyToInstall)
                            CleanEnergyGreen else MaterialTheme.colorScheme.primary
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
                                modifier = Modifier.testTag("profile_install_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Install Now" else "نصب آپدیت")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onCheckPlayUpdate,
                                modifier = Modifier.testTag("profile_check_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Check Play Updates" else "بررسی آپدیت")
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenGemini,
                            modifier = Modifier.testTag("profile_open_gemini_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Ask Gemini AI" else "دستیار Gemini")
                        }
                    }
                }
            }

            item {
                SiteFooterBar(
                    isEnglish = isEnglish,
                    onBackToTop = { scope.launch { listState.animateScrollToItem(0) } }
                )
            }
        }
    }
}

@Composable
private fun HeroMetricItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2
        )
    }
}

@Composable
private fun FloatingTagChip(symbol: String, text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(text = symbol, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FactRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
