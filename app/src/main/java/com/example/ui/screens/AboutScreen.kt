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
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.SiteLanguage
import com.example.ui.components.toPersianDigits
import com.example.ui.components.toPersianNumber
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioUiState

@Composable
fun AboutScreen(
    uiState: PortfolioUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnglish = uiState.settings.language == SiteLanguage.EN

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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

        // Biography from about.html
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
                        text = if (isEnglish) "About Me" else "درباره من و مسیر حرفه‌ای",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish)
                            "I'm Ali Amrollahi, a PhD student in Electrical Engineering (Power Systems) at the University of Yazd. My professional and research focus connects solar plant operations and monitoring, power-system analysis, active/reactive power control, and voltage/frequency stability."
                        else
                            "من علی امراللهی هستم؛ دانشجوی دکتری مهندسی برق، گرایش قدرت در دانشگاه یزد. مسیر حرفه‌ای و پژوهشی من بر بهره‌برداری و پایش نیروگاه‌های خورشیدی، تحلیل سیستم‌های قدرت، کنترل توان اکتیو و راکتیو و پایداری ولتاژ و فرکانس در شبکه‌های توزیع متمرکز است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = if (isEnglish) "Version 6.0 Release Notes" else "تغییرات نسخه ۶.۰ (بیلد ۶)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish)
                            "• Created dedicated standalone /website/ directory matching EngAliAmrollahi.github.io for direct browser & GitHub Pages deployment\n• Added Gradle syncWebsiteAssets task so Android assets always mirror /website/ automatically\n• Fixed URL trailing-slash sync between WebView links and native chips\n• Updated Guide, Settings & About tabs for dual Web + Android workflow"
                        else
                            "• ایجاد پوشه مستقل website/ در ریشه پروژه مطابق مخزن گیت‌هاب برای اجرای مستقیم در مرورگر و GitHub Pages\n• افزودن تسک خودکار syncWebsiteAssets در Gradle برای همگام‌سازی همیشگی وب‌سایت و اپلیکیشن\n• رفع باگ تطبیق آدرس ریشه در همگام‌سازی تب‌های ناوبری با WebView\n• بروزرسانی کامل تب‌های راهنما، تنظیمات و درباره من برای توسعه هم‌زمان وب و اندروید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
