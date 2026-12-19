package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SiteLanguage
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.viewmodel.PortfolioUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactScreen(
    uiState: PortfolioUiState,
    onOpenGemini: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun openExternal(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "10 / CONTACT",
                    eyebrow = if (isEnglish) "PROFESSIONAL CONTACT" else "ارتباط حرفه‌ای",
                    titlePrefix = if (isEnglish) "For Collaboration in" else "برای همکاری در حوزه",
                    titleHighlight = if (isEnglish) "Engineering, Energy & Software" else "مهندسی، انرژی و نرم‌افزار",
                    subtitle = if (isEnglish)
                        "Use the links below to view the full resume and project repositories."
                    else
                        "برای مشاهده جزئیات کامل رزومه و مخازن پروژه‌ها از پیوندهای زیر استفاده کنید."
                )
            }

            // Main .contact-card with hero-engineering.svg
            item {
                SiteCard(
                    padding = 22.dp,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_engineering),
                        contentDescription = if (isEnglish) "Electrical engineering illustration" else "تصویرسازی مهندسی برق",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isEnglish) "Official Resume & Code Repositories" else "رزومه رسمی و مخازن کد",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isEnglish)
                            "Reach out for industrial consulting, solar power plant operations, research collaboration, or Android/web software engineering."
                        else
                            "برای همکاری در پروژه‌های صنعتی، بهره‌برداری نیروگاه‌های خورشیدی، پژوهش‌های سیستم قدرت و توسعه اپلیکیشن و وب‌سایت از مسیرهای رسمی زیر استفاده کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                openExternal("https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3")
                            },
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("contact_cv_btn")
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Full Online Resume" else "رزومه کامل آنلاین", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        }

                        OutlinedButton(
                            onClick = { openExternal("https://github.com/engaliamrollahi") },
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("contact_github_btn")
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "GitHub Repositories" else "مخازن GitHub", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        }

                        OutlinedButton(
                            onClick = { openExternal("https://engaliamrollahi.github.io") },
                            shape = RoundedCornerShape(30.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("contact_website_btn")
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "engaliamrollahi.github.io" else "وب‌سایت رسمی", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Gemini Quick Contact Card (No Login Required)
            item {
                SiteCard(padding = 18.dp) {
                    Text(
                        text = if (isEnglish) "Ask Gemini About Ali's Profile" else "گفت‌وگو با دستیار هوشمند جمنای",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isEnglish)
                            "Have a quick question about power plant experience, PhD research, or Android apps? Ask the built-in Gemini AI assistant—no login required."
                        else
                            "اگر پرسشی درباره سوابق نیروگاهی، پژوهش دکتری یا اپلیکیشن‌ها دارید، بدون نیاز به ورود به حساب کاربری از دستیار هوشمند جمنای بپرسید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenGemini,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("contact_open_gemini_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEnglish) "Open Gemini AI Chat" else "باز کردن دستیار ✦ AI")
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
