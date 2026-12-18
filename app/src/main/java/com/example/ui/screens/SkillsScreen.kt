package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteLanguage
import com.example.data.model.WebsitePage
import com.example.ui.components.EmbeddedPageWebView
import com.example.ui.theme.GridCyan
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PortfolioUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsScreen(
    uiState: PortfolioUiState,
    useDarkTheme: Boolean,
    onOpenGeminiTab: () -> Unit,
    onNavigatePageTab: (WebsitePage) -> Unit,
    modifier: Modifier = Modifier
) {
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
                label = { Text(if (isEnglish) "Native Skills & Fields" else "نمای بومی مهارت‌ها و حوزه‌ها") },
                modifier = Modifier.testTag("skills_native_chip")
            )
            FilterChip(
                selected = showWebVersion,
                onClick = { showWebVersion = true },
                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(if (isEnglish) "Web Section (#skills)" else "بخش وب (#skills)") },
                modifier = Modifier.testTag("skills_web_chip")
            )
        }

        if (showWebVersion) {
            EmbeddedPageWebView(
                targetUrl = uiState.urlForPage(WebsitePage.SKILLS),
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
                                    Brush.linearGradient(
                                        listOf(GridCyan.copy(alpha = 0.14f), SolarAmber.copy(alpha = 0.10f))
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PrecisionManufacturing, contentDescription = null, tint = GridCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "Technical Skills & Operational Fields" else "مهارت‌های فنی و حوزه‌های فعالیت",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isEnglish)
                                    "Practical experience in 10 MW solar PV operations, combined-cycle plants, instrumentation & calibration, and PhD power-grid stability research."
                                else
                                    "توانمندی‌های عملی در بهره‌برداری نیروگاه خورشیدی ۱۰ مگاواتی، نیروگاه سیکل ترکیبی، ابزار دقیق و کالیبراسیون و پژوهش دکتری سیستم‌های قدرت.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenGeminiTab,
                                colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("skills_ask_gemini_btn")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEnglish) "Ask Gemini About Technical Skills" else "پرسش از جمنای درباره تخصص‌ها",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                items(uiState.skillDomains, key = { it.id }) { skill ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (skill.id == "sk2") Icons.Rounded.WbSunny else Icons.Rounded.ElectricBolt,
                                    contentDescription = null,
                                    tint = GridCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) skill.titleEn else skill.titleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SolarAmber
                                )
                            }
                            Text(
                                text = if (isEnglish) skill.descriptionEn else skill.descriptionFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 07 / FIELD VISUALS (5 domains from index.html)
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Engineering, contentDescription = null, tint = SolarAmber)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEnglish) "From Power Plant Equipment to Laboratory" else "از تجهیزات نیروگاهی تا آزمایشگاه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(uiState.fieldVisualItems, key = { it.id }) { field ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = field.kicker,
                                style = MaterialTheme.typography.labelSmall,
                                color = GridCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish) field.titleEn else field.titleFa,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEnglish) field.descriptionEn else field.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Core Keywords & Domains" else "کلیدواژه‌های تخصصی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.skillKeywords.forEach { tag ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(tag, style = MaterialTheme.typography.labelMedium) }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { onNavigatePageTab(WebsitePage.PROJECTS) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isEnglish) "Explore Projects & GitHub" else "مشاهده پروژه‌ها و پژوهش‌ها")
                            }
                        }
                    }
                }
            }
        }
    }
}
