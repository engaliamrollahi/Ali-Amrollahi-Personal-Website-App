package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SiteLanguage
import com.example.ui.components.ProjectIconTile
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.viewmodel.PortfolioUiState
import com.example.ui.viewmodel.RepoLoadState
import kotlinx.coroutines.launch

@Composable
fun ProjectsScreen(
    uiState: PortfolioUiState,
    onRefreshRepos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun openUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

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
                    numberLabel = "04 / PROJECTS",
                    eyebrow = if (isEnglish) "SOFTWARE DEVELOPMENT" else "توسعه نرم‌افزار",
                    titlePrefix = if (isEnglish) "Android & Web" else "پروژه‌های",
                    titleHighlight = if (isEnglish) "Projects" else "اندروید و وب",
                    subtitle = if (isEnglish)
                        "A collection of applications, practical utilities, and personal projects."
                    else
                        "مجموعه‌ای از اپلیکیشن‌ها، ابزارهای کاربردی و پروژه‌های شخصی."
                )
            }

            // 11 Software Projects mirroring website/assets/js/core/site-controller.js
            items(uiState.featuredGitHubProjects, key = { it.id }) { proj ->
                SiteCard(
                    padding = 16.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { openUrl(proj.repoUrl) }
                        .testTag("project_card_${proj.iconKey}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        ProjectIconTile(
                            glyph = proj.glyph,
                            startHex = proj.startHex,
                            endHex = proj.endHex,
                            tileSize = 66.dp
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEnglish) proj.categoryEn else proj.categoryFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = if (isEnglish) "Open repository" else "مشاهده مخزن",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isEnglish) proj.titleEn else proj.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEnglish) proj.descriptionEn else proj.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 08 / ENGINEERING PROJECTS (mirroring #academic-projects in website/index.html)
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "08 / ENGINEERING PROJECTS",
                    eyebrow = if (isEnglish) "ACADEMIC & ENGINEERING PROJECTS" else "پروژه‌های دانشگاهی و فنی",
                    titlePrefix = if (isEnglish) "Design, Development &" else "طراحی، ساخت و",
                    titleHighlight = if (isEnglish) "Analysis" else "تحلیل",
                    subtitle = if (isEnglish)
                        "Known technical projects in electronics, converters, and communications."
                    else
                        "پروژه‌های فنی شناخته‌شده در زمینه الکترونیک، مبدل‌ها و ارتباطات."
                )
            }

            items(uiState.academicProjects, key = { it.id }) { item ->
                SiteCard(padding = 16.dp) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.symbol,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 21.sp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEnglish) item.titleEn else item.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isEnglish) item.descriptionEn else item.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Live GitHub API Feed
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "LIVE GITHUB SYNC" else "همگام‌سازی زنده GitHub",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isEnglish) "Public Repositories" else "مخازن عمومی آنلاین",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onRefreshRepos,
                        modifier = Modifier.testTag("projects_refresh_github_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isEnglish) "Refresh repositories" else "بروزرسانی مخازن"
                        )
                    }
                }
            }

            when (val repoState = uiState.repoLoadState) {
                is RepoLoadState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                        }
                    }
                }
                is RepoLoadState.Success -> {
                    items(repoState.repos.take(8), key = { it.id }) { repo ->
                        SiteCard(
                            padding = 14.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { openUrl(repo.htmlUrl) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = repo.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = repo.stars.toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = repo.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "${repo.language} · ${repo.updatedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
                is RepoLoadState.Error -> {
                    item {
                        SiteCard(padding = 14.dp) {
                            Text(
                                text = if (isEnglish)
                                    "Live GitHub sync unavailable offline (${repoState.message})."
                                else
                                    "اتصال زنده به گیت‌هاب در دسترس نیست (${repoState.message}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                RepoLoadState.Idle -> Unit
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
