package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioUiState
import java.util.Locale
import kotlin.math.roundToInt

private enum class SettingsFolder {
    APPEARANCE,
    TYPOGRAPHY,
    WEB_SYNC,
    NOTIFICATIONS_AI,
    SYSTEM_UPDATES
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: PortfolioUiState,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onOpenGeminiTab: () -> Unit,
    onSetSourceMode: (WebsiteSourceMode) -> Unit,
    onSetLanguage: (SiteLanguage) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetFollowSystem: (Boolean) -> Unit,
    onSetDynamicColors: (Boolean) -> Unit,
    onSetEnableJs: (Boolean) -> Unit,
    onSetAutoSyncRepos: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetFontSizeSp: (Int) -> Unit,
    onSetHeadingScale: (Int) -> Unit,
    onSetLineHeight: (Float) -> Unit,
    onSetHighContrast: (Boolean) -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = uiState.settings
    val isEnglish = s.language == SiteLanguage.EN
    val versionNatural = if (isEnglish) BuildConfig.VERSION_NAME else BuildConfig.VERSION_NAME.toPersianDigits()
    val buildNatural = if (isEnglish) BuildConfig.VERSION_CODE.toString() else BuildConfig.VERSION_CODE.toString().toPersianDigits()
    val unread = uiState.unreadNotificationsCount

    var expandedFolder by remember { mutableStateOf<SettingsFolder?>(SettingsFolder.APPEARANCE) }

    fun toggleFolder(folder: SettingsFolder) {
        expandedFolder = if (expandedFolder == folder) null else folder
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .testTag("settings_accordion_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "SETTINGS",
                    eyebrow = if (isEnglish) "ORGANIZED FOLDERS" else "تنظیمات پوشه‌بندی‌شده",
                    titlePrefix = if (isEnglish) "Settings &" else "تنظیمات و",
                    titleHighlight = if (isEnglish) "Preferences" else "سفارشی‌سازی",
                    subtitle = if (isEnglish)
                        "Language, Theme, typography, web sync, shared Gemini history, and updates are all organized here (Version $versionNatural)."
                    else
                        "تنظیمات زبان، تم، تایپوگرافی، نمای وب، تاریخچه مشترک چت جمنای و به‌روزرسانی همگی اینجا مرتب شده‌اند (نسخه $versionNatural)."
                )
            }

            // Folder 1: Appearance, Template & Theme
            item(key = "folder_appearance") {
                SettingsFolderCard(
                    title = if (isEnglish) "Language, Theme & Appearance" else "زبان، تم و ظاهر",
                    subtitle = if (isEnglish)
                        "${if (s.language == SiteLanguage.FA) "Template 1 (FA)" else "Template 2 (EN)"} · ${if (s.followSystemTheme) "System" else if (s.darkMode) "Dark" else "Light"}"
                    else
                        "${if (s.language == SiteLanguage.FA) "قالب ۱ (فارسی)" else "قالب ۲ (EN)"} · ${if (s.followSystemTheme) "هماهنگ با سیستم" else if (s.darkMode) "تاریک" else "روشن"}",
                    icon = Icons.Rounded.Palette,
                    iconTint = Color(0xFF00C7FF),
                    expanded = expandedFolder == SettingsFolder.APPEARANCE,
                    onToggle = { toggleFolder(SettingsFolder.APPEARANCE) },
                    testTag = "settings_folder_appearance"
                ) {
                    Text(
                        text = if (isEnglish) "Language & Website Template" else "زبان و قالب وب‌سایت",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SiteLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = s.language == lang,
                                onClick = { onSetLanguage(lang) },
                                label = {
                                    Text(
                                        if (lang == SiteLanguage.FA) "قالب ۱ — فارسی (RTL)"
                                        else "قالب ۲ — English (LTR)"
                                    )
                                },
                                modifier = Modifier.testTag("settings_lang_${lang.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Dark mode" else "پوسته تاریک (هماهنگ با سایت)",
                        subtitle = if (isEnglish) "Deep navy & cyan electrical dashboard palette" else "پالت سرمه‌ای و فیروزه‌ای داشبورد قدرت سایت",
                        checked = s.darkMode,
                        enabled = !s.followSystemTheme,
                        onCheckedChange = onSetDarkMode,
                        tag = "settings_dark_mode_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Follow system theme" else "پیروی از پوسته سیستم",
                        subtitle = if (isEnglish) "Match Android Light/Dark setting" else "تغییر خودکار مطابق حالت روشن/تاریک گوشی",
                        checked = s.followSystemTheme,
                        onCheckedChange = onSetFollowSystem,
                        tag = "settings_follow_system_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Dynamic colors (Material You)" else "رنگ‌های پویای اندروید (Material You)",
                        subtitle = if (isEnglish) "Keep disabled to preserve exact website colors" else "برای حفظ دقیق رنگ‌بندی سایت خاموش نگه دارید",
                        checked = s.dynamicColors,
                        onCheckedChange = onSetDynamicColors,
                        tag = "settings_dynamic_color_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "High color contrast" else "افزایش کنتراست رنگ‌ها",
                        subtitle = if (isEnglish) "Stronger borders and sharper text clarity" else "مرزهای واضح‌تر و خوانایی بالاتر در همه بخش‌ها",
                        checked = s.highContrast,
                        onCheckedChange = onSetHighContrast,
                        tag = "settings_high_contrast_switch"
                    )
                }
            }

            // Folder 2: Typography & Readability
            item(key = "folder_typography") {
                val formattedLh = String.format(Locale.US, "%.2f", s.lineHeightRatio)
                SettingsFolderCard(
                    title = if (isEnglish) "Typography & Readability" else "تایپوگرافی و خوانایی",
                    subtitle = if (isEnglish)
                        "${s.fontSizeSp} sp · ${s.headingScalePercent}% headings · $formattedLh line spacing"
                    else
                        "${s.fontSizeSp.toString().toPersianDigits()} sp · تیتر ${s.headingScalePercent.toString().toPersianDigits()}٪ · فاصله خط ${formattedLh.toPersianDigits()}",
                    icon = Icons.Rounded.TextFields,
                    iconTint = Color(0xFFF59E0B),
                    expanded = expandedFolder == SettingsFolder.TYPOGRAPHY,
                    onToggle = { toggleFolder(SettingsFolder.TYPOGRAPHY) },
                    testTag = "settings_folder_typography"
                ) {
                    SliderLabelRow(
                        label = if (isEnglish) "Text size" else "اندازه متن",
                        value = "${if (isEnglish) s.fontSizeSp.toString() else s.fontSizeSp.toString().toPersianDigits()} sp"
                    )
                    Slider(
                        value = s.fontSizeSp.toFloat(),
                        onValueChange = { onSetFontSizeSp(it.roundToInt()) },
                        valueRange = 12f..22f,
                        steps = 9,
                        modifier = Modifier.testTag("settings_font_size_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SliderLabelRow(
                        label = if (isEnglish) "Heading scale" else "اندازه تیترها",
                        value = "${if (isEnglish) s.headingScalePercent.toString() else s.headingScalePercent.toString().toPersianDigits()}%"
                    )
                    Slider(
                        value = s.headingScalePercent.toFloat(),
                        onValueChange = { onSetHeadingScale(((it / 5f).roundToInt() * 5).coerceIn(85, 125)) },
                        valueRange = 85f..125f,
                        steps = 7,
                        modifier = Modifier.testTag("settings_heading_scale_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SliderLabelRow(
                        label = if (isEnglish) "Line spacing" else "فاصله خطوط",
                        value = if (isEnglish) formattedLh else formattedLh.toPersianDigits()
                    )
                    Slider(
                        value = s.lineHeightRatio,
                        onValueChange = { onSetLineHeight((it * 20f).roundToInt() / 20f) },
                        valueRange = 1.4f..2.4f,
                        steps = 19,
                        modifier = Modifier.testTag("settings_line_height_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Reduced motion" else "کاهش انیمیشن‌ها",
                        subtitle = if (isEnglish) "Instant transitions across menu and screens" else "جابه‌جایی سریع‌تر بین صفحات و منوی اصلی",
                        checked = s.reducedMotion,
                        onCheckedChange = onSetReducedMotion,
                        tag = "settings_reduced_motion_switch"
                    )
                }
            }

            // Folder 3: Web View & GitHub Sync
            item(key = "folder_web_sync") {
                SettingsFolderCard(
                    title = if (isEnglish) "Web View & Sync" else "نمای وب و همگام‌سازی",
                    subtitle = if (isEnglish) s.sourceMode.titleEn else s.sourceMode.titleFa,
                    icon = Icons.Rounded.Language,
                    iconTint = Color(0xFF10B981),
                    expanded = expandedFolder == SettingsFolder.WEB_SYNC,
                    onToggle = { toggleFolder(SettingsFolder.WEB_SYNC) },
                    testTag = "settings_folder_web_sync"
                ) {
                    Text(
                        text = if (isEnglish) "Website source mode" else "منبع نمایش وب‌سایت",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WebsiteSourceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = s.sourceMode == mode,
                                onClick = { onSetSourceMode(mode) },
                                label = { Text(if (isEnglish) mode.titleEn else mode.titleFa) },
                                modifier = Modifier.testTag("settings_source_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Enable JavaScript in Web View" else "فعال‌سازی JavaScript در نمای وب",
                        subtitle = if (isEnglish) "Required for live theme, template & chart sync" else "برای همگام‌سازی تم، قالب، زبان و نمودار داخل WebView",
                        checked = s.enableJavaScript,
                        onCheckedChange = onSetEnableJs,
                        tag = "settings_js_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Auto-sync GitHub repositories" else "همگام‌سازی خودکار مخازن GitHub",
                        subtitle = if (isEnglish) "Refresh live repository list at app startup" else "بروزرسانی فهرست آنلاین مخازن هنگام اجرای برنامه",
                        checked = s.autoSyncGitHubRepos,
                        onCheckedChange = onSetAutoSyncRepos,
                        tag = "settings_auto_sync_switch"
                    )
                }
            }

            // Folder 4: Notifications & Gemini AI
            item(key = "folder_notifications_ai") {
                SettingsFolderCard(
                    title = if (isEnglish) "Notifications & Gemini AI" else "اعلان‌ها و دستیار هوش مصنوعی",
                    subtitle = if (isEnglish) {
                        if (unread > 0) "$unread unread · Gemini ready (no login)" else "All caught up · Gemini ready"
                    } else {
                        if (unread > 0) "${unread.toString().toPersianDigits()} اعلان خوانده‌نشده · جمنای فعال" else "همه خوانده شده‌اند · جمنای فعال"
                    },
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = Color(0xFFA855F7),
                    badgeCount = unread,
                    expanded = expandedFolder == SettingsFolder.NOTIFICATIONS_AI,
                    onToggle = { toggleFolder(SettingsFolder.NOTIFICATIONS_AI) },
                    testTag = "settings_folder_notifications_ai"
                ) {
                    Text(
                        text = if (isEnglish)
                            "Local notifications are stored on this device. Gemini AI runs via Firebase AI Logic (no mandatory Google Sign-In) with a shared chat history synced with the website."
                        else
                            "اعلان‌های محلی بدون نیاز به حساب ذخیره می‌شوند. دستیار جمنای با Firebase AI Logic فعال است و تاریخچه چت‌های آن به‌صورت مشترک و ماندگار با وب‌سایت همگام می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onMarkAllNotificationsRead,
                            enabled = unread > 0,
                            modifier = Modifier.testTag("settings_mark_all_read_btn")
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Mark all read ($unread)" else "علامت‌گذاری همه به‌عنوان خوانده‌شده")
                        }
                        Button(
                            onClick = onOpenGeminiTab,
                            modifier = Modifier.testTag("settings_open_gemini_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Open Gemini ✦ AI" else "باز کردن دستیار ✦ AI")
                        }
                    }
                }
            }

            // Folder 5: System, Version & Updates
            item(key = "folder_system_updates") {
                SettingsFolderCard(
                    title = if (isEnglish) "System, Version $versionNatural & Updates" else "سیستم، نسخه $versionNatural و به‌روزرسانی",
                    subtitle = if (isEnglish) "Version $versionNatural · Build $buildNatural · Natural integer" else "نسخه $versionNatural · کد ساخت $buildNatural · عدد طبیعی",
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = CleanEnergyGreen,
                    expanded = expandedFolder == SettingsFolder.SYSTEM_UPDATES,
                    onToggle = { toggleFolder(SettingsFolder.SYSTEM_UPDATES) },
                    testTag = "settings_folder_system_updates"
                ) {
                    Text(
                        text = if (isEnglish)
                            "Natural integer versioning is active (Version $versionNatural, Build $buildNatural) with documented screenshots in Readme.MD. Resetting settings preserves your shared Gemini chat history."
                        else
                            "شماره‌گذاری طبیعی فعال است (نسخه $versionNatural، کد ساخت $buildNatural) و تصاویر بخش‌های اصلی برنامه در Readme.MD مستند شده‌اند. بازنشانی تنظیمات، تاریخچه مشترک چت‌های جمنای را پاک نمی‌کند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (playUpdateState is PlayUpdateState.DownloadedReadyToInstall) {
                            Button(
                                onClick = onInstallDownloadedUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = CleanEnergyGreen),
                                modifier = Modifier.testTag("settings_install_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Install Update" else "نصب نسخه جدید")
                            }
                        } else {
                            Button(
                                onClick = onCheckPlayUpdate,
                                modifier = Modifier.testTag("settings_check_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Check Play Updates" else "بررسی آپدیت گوگل‌پلی")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onResetSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_reset_btn")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEnglish) "Reset All Settings to Defaults" else "بازنشانی تمام تنظیمات به پیش‌فرض")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsFolderCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    badgeCount: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (expanded) 1.3.dp else 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (badgeCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = MaterialTheme.colorScheme.error
                            ) {
                                Text(
                                    text = badgeCount.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
private fun SliderLabelRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
