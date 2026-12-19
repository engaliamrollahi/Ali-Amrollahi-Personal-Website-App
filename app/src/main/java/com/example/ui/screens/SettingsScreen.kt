package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.viewmodel.PortfolioUiState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: PortfolioUiState,
    playUpdateState: PlayUpdateState,
    onCheckPlayUpdate: () -> Unit,
    onInstallDownloadedUpdate: () -> Unit,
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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "SETTINGS",
                    eyebrow = if (isEnglish) "PERSONALIZATION & APP" else "تنظیمات و شخصی‌سازی",
                    titlePrefix = if (isEnglish) "Settings &" else "تنظیمات و",
                    titleHighlight = if (isEnglish) "Personalization" else "شخصی‌سازی",
                    subtitle = if (isEnglish)
                        "Make the app and embedded website look and behave the way you like (Version $versionNatural)."
                    else
                        "ظاهر برنامه و وب‌سایت داخلی را مطابق سلیقه خود تنظیم کنید (نسخه $versionNatural)."
                )
            }

            // Personalization Sliders mirroring website #settingsDialog
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Typography & Readability" else "خوانایی و تایپوگرافی (همگام با سایت)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Font Size: 12..22 px/sp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Text size" else "اندازه متن",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isEnglish) s.fontSizeSp.toString() else s.fontSizeSp.toString().toPersianDigits()} sp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = s.fontSizeSp.toFloat(),
                        onValueChange = { onSetFontSizeSp(it.roundToInt()) },
                        valueRange = 12f..22f,
                        steps = 9,
                        modifier = Modifier.testTag("settings_font_size_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Heading Scale: 85..125 %
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Heading size" else "اندازه تیترها",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isEnglish) s.headingScalePercent.toString() else s.headingScalePercent.toString().toPersianDigits()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = s.headingScalePercent.toFloat(),
                        onValueChange = { onSetHeadingScale(((it / 5f).roundToInt() * 5).coerceIn(85, 125)) },
                        valueRange = 85f..125f,
                        steps = 7,
                        modifier = Modifier.testTag("settings_heading_scale_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Line Height: 1.4..2.4
                    val formattedLh = String.format(Locale.US, "%.2f", s.lineHeightRatio)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Line spacing" else "فاصله خطوط",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) formattedLh else formattedLh.toPersianDigits(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = s.lineHeightRatio,
                        onValueChange = { onSetLineHeight((it * 20f).roundToInt() / 20f) },
                        valueRange = 1.4f..2.4f,
                        steps = 19,
                        modifier = Modifier.testTag("settings_line_height_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Increase color contrast" else "افزایش کنتراست رنگ‌ها",
                        subtitle = if (isEnglish) "Stronger borders and text clarity" else "مرزهای واضح‌تر و خوانایی بالاتر در همه بخش‌ها",
                        checked = s.highContrast,
                        onCheckedChange = onSetHighContrast,
                        tag = "settings_high_contrast_switch"
                    )
                }
            }

            // Theme & Language
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Appearance & Language" else "پوسته و زبان",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SiteLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = s.language == lang,
                                onClick = { onSetLanguage(lang) },
                                label = { Text(if (lang == SiteLanguage.FA) "فارسی (RTL)" else "English (LTR)") },
                                modifier = Modifier.testTag("settings_lang_${lang.code}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Dark mode" else "پوسته تاریک (هماهنگ با سایت)",
                        subtitle = if (isEnglish) "Deep navy & cyan electrical theme" else "رنگ‌بندی سرمه‌ای و فیروزه‌ای سایت اصلی",
                        checked = s.darkMode,
                        enabled = !s.followSystemTheme,
                        onCheckedChange = onSetDarkMode,
                        tag = "settings_dark_mode_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Follow system theme" else "پیروی از پوسته سیستم",
                        subtitle = if (isEnglish) "Match Android Light/Dark setting" else "تغییر خودکار مطابق تنظیم گوشی",
                        checked = s.followSystemTheme,
                        onCheckedChange = onSetFollowSystem,
                        tag = "settings_follow_system_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Dynamic colors (Material You)" else "رنگ‌های پویای اندروید",
                        subtitle = if (isEnglish) "Disable to keep exact website colors" else "برای حفظ دقیق رنگ‌بندی سایت خاموش نگه دارید",
                        checked = s.dynamicColors,
                        onCheckedChange = onSetDynamicColors,
                        tag = "settings_dynamic_color_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Reduced motion" else "کاهش انیمیشن‌ها",
                        subtitle = if (isEnglish) "Instant tab transitions" else "جابه‌جایی سریع‌تر و بدون انیمیشن بین تب‌ها",
                        checked = s.reducedMotion,
                        onCheckedChange = onSetReducedMotion,
                        tag = "settings_reduced_motion_switch"
                    )
                }
            }

            // Website Source & Sync
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Website Source & GitHub Sync" else "منبع نمایش وب‌سایت و گیت‌هاب",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsToggleRow(
                        title = if (isEnglish) "Enable JavaScript in Web Preview" else "فعال‌سازی JavaScript در نمای وب",
                        subtitle = if (isEnglish) "Required for live sync & charts inside WebView" else "برای همگام‌سازی تم، زبان و نمودار در نمای وب",
                        checked = s.enableJavaScript,
                        onCheckedChange = onSetEnableJs,
                        tag = "settings_js_switch"
                    )
                    SettingsToggleRow(
                        title = if (isEnglish) "Auto-sync GitHub repositories" else "همگام‌سازی خودکار مخازن GitHub",
                        subtitle = if (isEnglish) "Refresh live repository list at startup" else "بروزرسانی فهرست آنلاین مخازن هنگام اجرا",
                        checked = s.autoSyncGitHubRepos,
                        onCheckedChange = onSetAutoSyncRepos,
                        tag = "settings_auto_sync_switch"
                    )
                }
            }

            // Version 9, Play Updates & Gemini AI
            item {
                SiteCard(
                    padding = 18.dp,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEnglish) "Updates & Gemini AI" else "به‌روزرسانی و هوش مصنوعی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (isEnglish) "Version $versionNatural" else "نسخه $versionNatural",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isEnglish)
                            "Natural integer versioning enabled (Build ${BuildConfig.VERSION_CODE}). Gemini AI runs via Firebase AI Logic without mandatory Google Sign-In."
                        else
                            "نسخه‌گذاری برنامه با اعداد طبیعی (کد ساخت ${BuildConfig.VERSION_CODE.toString().toPersianDigits()}). دستیار Gemini با Firebase AI Logic بدون نیاز به ورود اجباری گوگل فعال است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                modifier = Modifier.testTag("settings_install_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Install Update" else "نصب نسخه جدید")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onCheckPlayUpdate,
                                modifier = Modifier.testTag("settings_check_update_btn")
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Check Play Updates" else "بررسی آپدیت گوگل‌پلی")
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenGeminiTab,
                            modifier = Modifier.testTag("settings_open_gemini_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Open Gemini AI" else "باز کردن ✦ AI")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onResetSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_reset_btn")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEnglish) "Reset All Settings" else "بازنشانی تمام تنظیمات به پیش‌فرض")
                    }
                }
            }
        }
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
