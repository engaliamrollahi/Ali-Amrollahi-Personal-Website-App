package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SiteLanguage
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.viewmodel.PortfolioUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsScreen(
    uiState: PortfolioUiState,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "05 / SKILLS",
                    eyebrow = if (isEnglish) "CAPABILITIES" else "توانمندی‌ها",
                    titlePrefix = if (isEnglish) "Technical &" else "مهارت‌های",
                    titleHighlight = if (isEnglish) "Professional Skills" else "فنی و حرفه‌ای",
                    subtitle = if (isEnglish)
                        "Skills across industrial operations, electrical engineering, and software development."
                    else
                        "مهارت‌ها در سه محور صنعت، برق و توسعه نرم‌افزار."
                )
            }

            items(uiState.skillDomains, key = { it.id }) { skill ->
                SiteCard(padding = 18.dp) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = skill.symbol,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 21.sp
                            )
                        }
                        Text(
                            text = if (isEnglish) skill.titleEn else skill.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isEnglish) skill.descriptionEn else skill.descriptionFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val tags = if (isEnglish) skill.tagsEn else skill.tagsFa
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 07 / FIELDS (mirroring #fields in website/index.html)
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "07 / FIELDS",
                    eyebrow = if (isEnglish) "AREAS OF PRACTICE" else "حوزه‌های فعالیت",
                    titlePrefix = if (isEnglish) "From Power Plants to" else "از نیروگاه تا",
                    titleHighlight = if (isEnglish) "Electronics" else "الکترونیک",
                    subtitle = if (isEnglish)
                        "Local vector illustrations stored in the repository—no external image downloads required."
                    else
                        "تصویرسازی‌های وکتور داخل مخزن؛ بدون وابستگی به بارگذاری تصاویر اینترنتی."
                )
            }

            items(uiState.fieldVisualItems, key = { it.id }) { field ->
                val imageRes = when (field.drawableKey) {
                    "solar_field" -> R.drawable.img_solar_field
                    "electronics" -> R.drawable.img_electronics
                    else -> R.drawable.img_control_room
                }
                SiteCard(padding = 0.dp) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = if (isEnglish) field.titleEn else field.titleFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = field.indexLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEnglish) field.titleEn else field.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isEnglish) field.descriptionEn else field.descriptionFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
