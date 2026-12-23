package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.ui.components.InlinePublicationsCarousel
import com.example.ui.components.InlineVoltageChartCard
import com.example.ui.components.PowerHeroSection
import com.example.ui.components.ProjectIconTile
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.theme.CycleIconBg
import com.example.ui.theme.CycleIconFg
import com.example.ui.theme.InstrumentIconBg
import com.example.ui.theme.InstrumentIconFg
import com.example.ui.theme.SolarIconBg
import com.example.ui.theme.SolarIconFg
import com.example.ui.viewmodel.PortfolioUiState
import com.example.ui.viewmodel.RepoLoadState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: PortfolioUiState,
    playUpdateState: PlayUpdateState,
    scrollTarget: WebsitePage?,
    onScrollTargetConsumed: () -> Unit,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
    onRefreshRepos: () -> Unit,
    onOpenGemini: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()

    fun openUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    // Approximate LazyColumn anchor keys computed dynamically by section order
    val profileKey = "sec_profile"
    val eduKey = "sec_education"
    val expKey = "sec_experience"
    val projKey = "sec_projects"
    val skillKey = "sec_skills"
    val fieldKey = "sec_fields"
    val researchKey = "sec_research"
    val pubKey = "sec_publications"
    val contactKey = "sec_contact"

    fun scrollToIndexOf(target: WebsitePage) {
        val eduStart = 4
        val expStart = eduStart + 1 + uiState.educationItems.size
        val projStart = expStart + 1 + uiState.experienceItems.size
        val skillStart = projStart + 1 + uiState.featuredGitHubProjects.size + 1 + uiState.academicProjects.size + 2
        val researchStart = skillStart + 1 + uiState.skillDomains.size + 1 + uiState.fieldVisualItems.size
        val pubStart = researchStart + 1 + (if (uiState.researchProject != null) 4 else 0) + 2
        val contactStart = pubStart + 2
        val index = when (target) {
            WebsitePage.PROFILE -> 1
            WebsitePage.EDUCATION -> eduStart
            WebsitePage.EXPERIENCE -> expStart
            WebsitePage.PROJECTS -> projStart
            WebsitePage.SKILLS -> skillStart
            WebsitePage.RESEARCH -> researchStart
            WebsitePage.PUBLICATIONS -> pubStart
            WebsitePage.CONTACT -> contactStart
        }
        scope.launch { listState.animateScrollToItem(index.coerceAtLeast(0)) }
    }

    LaunchedEffect(scrollTarget) {
        if (scrollTarget != null) {
            scrollToIndexOf(scrollTarget)
            onScrollTargetConsumed()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .testTag("unified_home_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 0. Hero + 3 Feature Pills
            item(key = "sec_hero") {
                PowerHeroSection(
                    isEnglish = isEnglish,
                    onJumpToProjects = { scrollToIndexOf(WebsitePage.PROJECTS) },
                    onOpenResume = { openUrl("https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3") },
                    onJumpToExperience = { scrollToIndexOf(WebsitePage.EXPERIENCE) },
                    onJumpToResearch = { scrollToIndexOf(WebsitePage.RESEARCH) },
                    onJumpToFields = {
                        val idx = 4 + 1 + uiState.educationItems.size + 1 + uiState.experienceItems.size +
                            1 + uiState.featuredGitHubProjects.size + 1 + uiState.academicProjects.size + 2 +
                            1 + uiState.skillDomains.size
                        scope.launch { listState.animateScrollToItem(idx) }
                    }
                )
            }

            // 1. 01 / PROFILE
            item(key = profileKey) {
                Spacer(modifier = Modifier.height(6.dp))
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
            item(key = "profile_summary") {
                SiteCard {
                    Text(
                        text = if (isEnglish) "Professional Summary" else "خلاصه حرفه‌ای",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isEnglish)
                            "Electrical engineer focused on solar power plant operations and management, control-room work, equipment monitoring, fault follow-up, and technical reporting. Alongside industrial work, I develop Android applications and websites."
                        else
                            "مهندس برق با تمرکز بر بهره‌برداری و مدیریت نیروگاه خورشیدی، کار در اتاق فرمان و کنترل، پایش تجهیزات، پیگیری خطاها و تهیه گزارش‌های فنی. در کنار فعالیت صنعتی، توسعه‌دهنده اپلیکیشن‌های اندرویدی و وب‌سایت‌های مستقل هستم.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "profile_facts_version") {
                SiteCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = CleanEnergyGreen)
                            Text(
                                text = if (isEnglish) "Professional Details • v$versionNatural" else "اطلاعات حرفه‌ای • نسخه $versionNatural",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoLine(if (isEnglish) "Role" else "جایگاه", if (isEnglish) "Solar Plant Manager / Control Room" else "مدیر نیروگاه خورشیدی / اتاق فرمان")
                    InfoLine(if (isEnglish) "University" else "دانشگاه", if (isEnglish) "University of Yazd (PhD)" else "دانشگاه یزد (دکتری)")
                    InfoLine(if (isEnglish) "Software" else "توسعه", if (isEnglish) "Android & Web" else "اندروید و وب", showDivider = false)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (playUpdateState is PlayUpdateState.DownloadedReadyToInstall) {
                        Button(onClick = onInstallDownloadedUpdate, colors = ButtonDefaults.buttonColors(containerColor = CleanEnergyGreen)) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Install Update" else "نصب آپدیت جدید")
                        }
                    } else {
                        OutlinedButton(onClick = onCheckPlayUpdate, modifier = Modifier.testTag("home_check_update_btn")) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Check Play Updates (v$versionNatural)" else "بررسی آپدیت گوگل‌پلی (نسخه $versionNatural)")
                        }
                    }
                }
            }

            // 2. 02 / EDUCATION
            item(key = eduKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "02 / EDUCATION",
                    eyebrow = if (isEnglish) "ACADEMIC BACKGROUND" else "سوابق تحصیلی",
                    titlePrefix = if (isEnglish) "Academic" else "مسیر",
                    titleHighlight = if (isEnglish) "Journey" else "آموزشی",
                    subtitle = if (isEnglish) "Electrical engineering from electronics to power systems." else "تحصیلات دانشگاهی از الکترونیک تا سیستم‌های قدرت."
                )
            }
            items(uiState.educationItems, key = { it.id }) { edu ->
                SiteCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFCCFBF1), Color(0xFFDBEAFE)))),
                            contentAlignment = Alignment.Center
                        ) { Text(edu.symbol, color = Color(0xFF0F766E), fontWeight = FontWeight.Black) }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (edu.isActive) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isEnglish) edu.statusEn else edu.statusFa,
                                color = if (edu.isActive) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(if (isEnglish) edu.degreeEn else edu.degreeFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(if (isEnglish) "${edu.fieldEn} · ${edu.universityEn}" else "${edu.fieldFa} · ${edu.universityFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(if (isEnglish) edu.periodEn else edu.periodFa, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            // 3. 03 / EXPERIENCE
            item(key = expKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "03 / EXPERIENCE",
                    eyebrow = if (isEnglish) "PROFESSIONAL EXPERIENCE" else "تجربه حرفه‌ای",
                    titlePrefix = if (isEnglish) "Working in" else "فعالیت در محیط‌های",
                    titleHighlight = if (isEnglish) "Industrial Environments" else "صنعتی",
                    subtitle = if (isEnglish) "Operations, control, monitoring, and technical support." else "بهره‌برداری، کنترل، پایش و پشتیبانی فنی تجهیزات."
                )
            }
            items(uiState.experienceItems, key = { it.id }) { exp ->
                val (bg, fg) = when (exp.kind) {
                    "solar" -> SolarIconBg to SolarIconFg
                    "cycle" -> CycleIconBg to CycleIconFg
                    else -> InstrumentIconBg to InstrumentIconFg
                }
                SiteCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(bg), contentAlignment = Alignment.Center) {
                            Text(exp.symbol, color = fg, fontSize = 20.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEnglish) exp.eyebrowEn else exp.eyebrowFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Text(if (isEnglish) exp.badgeEn else exp.badgeFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                            Text(if (isEnglish) exp.titleEn else exp.titleFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(if (isEnglish) exp.summaryEn else exp.summaryFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    (if (isEnglish) exp.tasksEn else exp.tasksFa).forEach { task ->
                        Text("✓  $task", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            // 4. 04 / PROJECTS
            item(key = projKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "04 / PROJECTS",
                    eyebrow = if (isEnglish) "SOFTWARE DEVELOPMENT" else "توسعه نرم‌افزار",
                    titlePrefix = if (isEnglish) "Android & Web" else "پروژه‌های",
                    titleHighlight = if (isEnglish) "Projects" else "اندروید و وب",
                    subtitle = if (isEnglish) "Applications, practical utilities, and personal projects." else "مجموعه‌ای از اپلیکیشن‌ها، ابزارهای کاربردی و پروژه‌های شخصی."
                )
            }
            items(uiState.featuredGitHubProjects, key = { it.id }) { proj ->
                SiteCard(padding = 14.dp, modifier = Modifier.clip(RoundedCornerShape(22.dp)).clickable { openUrl(proj.repoUrl) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        ProjectIconTile(glyph = proj.glyph, startHex = proj.startHex, endHex = proj.endHex, tileSize = 58.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEnglish) proj.categoryEn else proj.categoryFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            }
                            Text(if (isEnglish) proj.titleEn else proj.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (isEnglish) proj.descriptionEn else proj.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item(key = "sec_academic_projects") {
                SectionHeadingBlock(
                    numberLabel = "08 / ENGINEERING PROJECTS",
                    eyebrow = if (isEnglish) "ACADEMIC & TECHNICAL" else "پروژه‌های دانشگاهی و فنی",
                    titlePrefix = if (isEnglish) "Design &" else "طراحی، ساخت و",
                    titleHighlight = if (isEnglish) "Analysis" else "تحلیل",
                    subtitle = if (isEnglish) "Electronics, converters, and communications." else "الکترونیک، مبدل‌ها و ارتباطات."
                )
            }
            items(uiState.academicProjects, key = { it.id }) { item ->
                SiteCard(padding = 14.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Text(item.symbol, color = MaterialTheme.colorScheme.primary, fontSize = 19.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isEnglish) item.titleEn else item.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (isEnglish) item.descriptionEn else item.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item(key = "sec_github_live_header") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEnglish) "Live GitHub Repositories" else "مخازن زنده GitHub", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onRefreshRepos) { Icon(Icons.Rounded.Refresh, contentDescription = if (isEnglish) "Refresh" else "بروزرسانی") }
                }
            }
            item(key = "sec_github_live_body") {
                when (val rs = uiState.repoLoadState) {
                    is RepoLoadState.Loading -> Box(Modifier.fillMaxWidth().padding(14.dp), Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp)) }
                    is RepoLoadState.Success -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rs.repos.take(5).forEach { repo ->
                            SiteCard(padding = 12.dp, modifier = Modifier.clip(RoundedCornerShape(22.dp)).clickable { openUrl(repo.htmlUrl) }) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(repo.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                                        Text(repo.stars.toString(), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(repo.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                    is RepoLoadState.Error -> SiteCard(padding = 12.dp) {
                        Text(if (isEnglish) "Offline — live GitHub feed unavailable." else "در حالت آفلاین، فهرست زنده در دسترس نیست.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    RepoLoadState.Idle -> Unit
                }
            }

            // 5. 05 / SKILLS
            item(key = skillKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "05 / SKILLS",
                    eyebrow = if (isEnglish) "CAPABILITIES" else "توانمندی‌ها",
                    titlePrefix = if (isEnglish) "Technical &" else "مهارت‌های",
                    titleHighlight = if (isEnglish) "Professional Skills" else "فنی و حرفه‌ای",
                    subtitle = if (isEnglish) "Industry, electrical engineering, and software development." else "در سه محور صنعت، برق و توسعه نرم‌افزار."
                )
            }
            items(uiState.skillDomains, key = { it.id }) { sk ->
                SiteCard(padding = 14.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Text(sk.symbol, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                        }
                        Text(if (isEnglish) sk.titleEn else sk.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(if (isEnglish) sk.descriptionEn else sk.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(7.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (if (isEnglish) sk.tagsEn else sk.tagsFa).forEach { tag ->
                            Surface(shape = RoundedCornerShape(7.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text(tag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }
                }
            }

            // 6. 07 / FIELDS (featuring new real photos solar_landscape & grid_sunset!)
            item(key = fieldKey) {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeadingBlock(
                    numberLabel = "07 / FIELDS",
                    eyebrow = if (isEnglish) "AREAS OF PRACTICE" else "حوزه‌های فعالیت",
                    titlePrefix = if (isEnglish) "From Power Plants to" else "از نیروگاه تا",
                    titleHighlight = if (isEnglish) "Electronics" else "الکترونیک",
                    subtitle = if (isEnglish) "Visual showcase powered by local repository assets." else "تصاویر محلی داخل مخزن بدون نیاز به اینترنت."
                )
            }
            items(uiState.fieldVisualItems, key = { it.id }) { field ->
                val imgRes = when (field.id) {
                    "fv1" -> R.drawable.img_solar_landscape
                    "fv2" -> R.drawable.img_control_room
                    "fv3" -> R.drawable.img_electronics
                    else -> R.drawable.img_grid_sunset
                }
                SiteCard(padding = 0.dp) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = if (isEnglish) field.titleEn else field.titleFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(135.dp).clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    )
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${field.indexLabel} · ${if (isEnglish) field.titleEn else field.titleFa}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(if (isEnglish) field.descriptionEn else field.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // 7. 06 / RESEARCH & 09 / DATA VISUALIZATION
            item(key = researchKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "06 / RESEARCH",
                    eyebrow = if (isEnglish) "ACADEMIC RESEARCH" else "پژوهش دانشگاهی",
                    titlePrefix = if (isEnglish) "Grid Stability &" else "پایداری شبکه و",
                    titleHighlight = if (isEnglish) "Adaptive Control" else "کنترل تطبیقی",
                    subtitle = if (isEnglish) "Integrating solar generation into distribution networks." else "اتصال نیروگاه خورشیدی به شبکه توزیع."
                )
            }
            uiState.researchProject?.let { rp ->
                item(key = "research_main") {
                    SiteCard(padding = 16.dp) {
                        Text(if (isEnglish) rp.tagEn else rp.tagFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(if (isEnglish) rp.titleEn else rp.titleFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(if (isEnglish) rp.summaryEn else rp.summaryFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(rp.steps, key = { "rstep_${it.indexLabel}" }) { st ->
                    SiteCard(padding = 12.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                                Text(st.indexLabel, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isEnglish) st.titleEn else st.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(if (isEnglish) st.descriptionEn else st.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item(key = "chart_heading") {
                SectionHeadingBlock(
                    numberLabel = "09 / DATA VISUALIZATION",
                    eyebrow = if (isEnglish) "INTERACTIVE CHART" else "نمایش داده مهندسی",
                    titlePrefix = if (isEnglish) "Engineering" else "نمودار تعاملی",
                    titleHighlight = if (isEnglish) "Response" else "ولتاژ",
                    subtitle = if (isEnglish) "Tap the chart to inspect illustrative values." else "برای بررسی مقادیر نمایشی، روی نمودار لمس کنید."
                )
            }
            item(key = "chart_card") { InlineVoltageChartCard(isEnglish = isEnglish) }

            // 8. 09 / PUBLICATIONS
            item(key = pubKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "09 / PUBLICATIONS",
                    eyebrow = if (isEnglish) "KNOWLEDGE & RESEARCH" else "دانش و پژوهش",
                    titlePrefix = if (isEnglish) "Articles &" else "مقالات و",
                    titleHighlight = if (isEnglish) "Research" else "تحقیقات",
                    subtitle = if (isEnglish) "Dedicated space for articles and academic outputs." else "فضای اختصاصی مقاله‌ها، گزارش‌های پژوهشی و دستاوردهای علمی."
                )
            }
            item(key = "publications_carousel") { InlinePublicationsCarousel(isEnglish = isEnglish, items = uiState.publicationItems) }

            // 9. 10 / CONTACT
            item(key = contactKey) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "10 / CONTACT",
                    eyebrow = if (isEnglish) "PROFESSIONAL CONTACT" else "ارتباط حرفه‌ای",
                    titlePrefix = if (isEnglish) "Collaboration in" else "همکاری در حوزه",
                    titleHighlight = if (isEnglish) "Engineering & Software" else "مهندسی و نرم‌افزار",
                    subtitle = if (isEnglish) "Official resume and code repositories." else "پیوندهای رسمی رزومه و مخازن پروژه‌ها."
                )
            }
            item(key = "contact_card") {
                SiteCard(padding = 18.dp, borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_engineering),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { openUrl("https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3") }, shape = RoundedCornerShape(30.dp)) {
                            Icon(Icons.Rounded.Description, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp))
                            Text(if (isEnglish) "Full Resume" else "رزومه آنلاین")
                        }
                        OutlinedButton(onClick = { openUrl("https://github.com/engaliamrollahi") }, shape = RoundedCornerShape(30.dp)) {
                            Icon(Icons.Rounded.Code, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp))
                            Text("GitHub")
                        }
                        OutlinedButton(onClick = { openUrl("https://engaliamrollahi.github.io") }, shape = RoundedCornerShape(30.dp)) {
                            Icon(Icons.Rounded.Language, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp))
                            Text(if (isEnglish) "Website" else "وب‌سایت")
                        }
                        OutlinedButton(onClick = onOpenGemini, shape = RoundedCornerShape(30.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp))
                            Text(if (isEnglish) "Ask Gemini" else "دستیار AI")
                        }
                    }
                }
            }

            item(key = "footer") {
                SiteFooterBar(isEnglish = isEnglish, onBackToTop = { scope.launch { listState.animateScrollToItem(0) } })
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, showDivider: Boolean = true) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
