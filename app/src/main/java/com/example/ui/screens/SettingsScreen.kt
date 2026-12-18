package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.PlayUpdateState
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsiteSourceMode
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CleanEnergyGreen
import com.example.ui.theme.GridCyan
import com.example.ui.viewmodel.PortfolioUiState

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
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = uiState.settings
    val isEnglish = s.language == SiteLanguage.EN

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Settings" else "تنظیمات وب‌سایت و اپلیکیشن",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isEnglish) "v${BuildConfig.VERSION_NAME}" else "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Google Play Lightweight In-App Updates
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = GridCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Google Play In-App Updates (Flexible)" else "سیستم آپدیت کم‌حجم گوگل‌پلی",
                            style = MaterialTheme.typography.titleMedium,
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
                            Text(if (isEnglish) "Install & Restart App" else "نصب آپدیت و راه‌اندازی مجدد", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onCheckPlayUpdate,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_check_update_btn")
                        ) {
                            Text(if (isEnglish) "Check for Updates on Google Play" else "بررسی آپدیت گوگل‌پلی")
                        }
                    }
                }
            }
        }

        // Gemini AI & Firebase Status (No Google Sign-In)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CleanEnergyGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Gemini API & Firebase AI Logic" else "سرویس Gemini AI و Firebase (بدون لاگین)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isEnglish)
                            "Active via Firebase App Check attestation (gemini-4-hydrogen + gemini-3.5-flash-lite failover). No Google Sign-In required."
                        else
                            "متصل به Firebase AI Logic و App Check (مدل‌های gemini-4-hydrogen و پشتیبان gemini-3.5-flash-lite) بدون نیاز به ورود اجباری حساب گوگل.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onOpenGeminiTab,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_gemini_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEnglish) "Open Gemini AI Assistant" else "باز کردن دستیار هوشمند جمنای")
                    }
                }
            }
        }

        // Website Source Mode
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Website Source Mode" else "منبع اجرای صفحات وب‌سایت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish)
                            "Choose between the updated offline /website/ resume bundle (single-page index.html) or live GitHub Pages."
                        else
                            "انتخاب بین نسخه جدید آفلاین در پوشه website/ (رزومه تک‌صفحه‌ای و تصاویر محلی) یا نسخه زنده GitHub Pages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isEnglish) "Active path: ${uiState.activeUrl}" else "مسیر فعال: ${uiState.activeUrl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WebsiteSourceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = s.sourceMode == mode,
                                onClick = { onSetSourceMode(mode) },
                                label = { Text(if (isEnglish) mode.titleEn else mode.titleFa) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("source_mode_${mode.name}")
                            )
                        }
                    }
                }
            }
        }

        // Language
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "App & Website Language" else "زبان اپلیکیشن و وب‌سایت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SiteLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = s.language == lang,
                                onClick = { onSetLanguage(lang) },
                                label = { Text(if (isEnglish) lang.labelEn else lang.labelFa) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Appearance
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Theme & Visuals" else "پوسته و ظاهر",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ToggleItem(
                        icon = Icons.Rounded.DarkMode,
                        title = if (isEnglish) "Follow System Theme" else "هماهنگ با تم سیستم",
                        subtitle = if (isEnglish) "Automatically adapt to Android day/night mode" else "تغییر خودکار بر اساس تنظیمات گوشی",
                        checked = s.followSystemTheme,
                        onCheckedChange = onSetFollowSystem
                    )
                    ToggleItem(
                        icon = Icons.Rounded.DarkMode,
                        title = if (isEnglish) "Power Navy Dark Mode (#071426)" else "تم تاریک سایت (#071426)",
                        subtitle = if (isEnglish) "Synced live with website body.light & TreeWalker script.js" else "همگام‌سازی آنی با پوسته و مترجم جدید سایت (script.js)",
                        checked = s.darkMode,
                        onCheckedChange = onSetDarkMode
                    )
                    ToggleItem(
                        icon = Icons.Rounded.Palette,
                        title = if (isEnglish) "Material You Dynamic Color" else "رنگ پویا (Material You)",
                        subtitle = if (isEnglish) "Use Android 12+ wallpaper palette" else "استفاده از رنگ تصویر زمینه در اندروید ۱۲ به بالا",
                        checked = s.dynamicColors,
                        onCheckedChange = onSetDynamicColors
                    )
                }
            }
        }

        // Engine & Performance
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Web Engine & Performance" else "موتور وب و سرعت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ToggleItem(
                        icon = Icons.Rounded.Code,
                        title = if (isEnglish) "Enable JavaScript" else "فعال‌سازی JavaScript در وب‌سایت",
                        subtitle = if (isEnglish) "Required for theme toggle, language switch & GitHub repos" else "لازم برای تغییر تم، تغییر زبان دوزبانه و لود مخزن‌های گیت‌هاب",
                        checked = s.enableJavaScript,
                        onCheckedChange = onSetEnableJs
                    )
                    ToggleItem(
                        icon = Icons.Rounded.Sync,
                        title = if (isEnglish) "Auto-sync GitHub Repositories" else "دریافت خودکار مخزن‌های GitHub",
                        subtitle = if (isEnglish) "Fetch public repos on launch" else "همگام‌سازی خودکار پروژه‌های عمومی هنگام باز شدن برنامه",
                        checked = s.autoSyncGitHubRepos,
                        onCheckedChange = onSetAutoSyncRepos
                    )
                    ToggleItem(
                        icon = Icons.Rounded.Speed,
                        title = if (isEnglish) "Reduced Motion" else "حالت فوق‌سریع (کاهش انیمیشن)",
                        subtitle = if (isEnglish) "Minimize screen transitions" else "حذف انیمیشن‌های جابه‌جایی برای پاسخ‌گویی آنی",
                        checked = s.reducedMotion,
                        onCheckedChange = onSetReducedMotion
                    )
                }
            }
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.padding(top = 6.dp))
            OutlinedButton(
                onClick = onResetSettings,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEnglish) "Reset to Defaults" else "بازنشانی تنظیمات به پیش‌فرض")
            }
        }
    }
}

@Composable
private fun ToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
