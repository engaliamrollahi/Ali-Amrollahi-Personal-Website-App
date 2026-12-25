package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R

enum class HubDestination {
    HOME,
    WEB_VIEW,
    GEMINI_AI,
    GUIDE,
    ABOUT,
    SETTINGS
}

private data class HubTileSpec(
    val title: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val isActive: Boolean,
    val showDot: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HubMenuOverlay(
    visible: Boolean,
    isEnglish: Boolean,
    darkTheme: Boolean,
    activeDestination: HubDestination,
    unreadNotificationsCount: Int,
    onSelectDestination: (HubDestination) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160)),
        modifier = modifier
    ) {
        val versionLabel = if (isEnglish) "Version ${BuildConfig.VERSION_NAME}" else "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()}"
        val backdropColors = if (darkTheme) {
            listOf(Color(0xF5030D21), Color(0xF5071A35), Color(0xF50A254B))
        } else {
            listOf(Color(0xF20D47A1), Color(0xF21565C0), Color(0xF20284C7))
        }

        val tiles = listOf(
            HubTileSpec(
                title = if (isEnglish) "Home" else "صفحه اصلی",
                icon = Icons.Rounded.Home,
                gradient = listOf(Color(0xFF00C7FF), Color(0xFF0284C7)),
                isActive = activeDestination == HubDestination.HOME,
                testTag = "hub_tile_home",
                onClick = { onSelectDestination(HubDestination.HOME) }
            ),
            HubTileSpec(
                title = if (isEnglish) "Web View" else "نمای وب",
                icon = Icons.Rounded.Language,
                gradient = listOf(Color(0xFF10B981), Color(0xFF059669)),
                isActive = activeDestination == HubDestination.WEB_VIEW,
                testTag = "hub_tile_web",
                onClick = { onSelectDestination(HubDestination.WEB_VIEW) }
            ),
            HubTileSpec(
                title = if (isEnglish) "Gemini AI" else "دستیار جمنای",
                icon = Icons.Rounded.AutoAwesome,
                gradient = listOf(Color(0xFFA855F7), Color(0xFF7C3AED)),
                isActive = activeDestination == HubDestination.GEMINI_AI,
                testTag = "hub_tile_gemini",
                onClick = { onSelectDestination(HubDestination.GEMINI_AI) }
            ),
            HubTileSpec(
                title = if (isEnglish) "Guide" else "راهنما",
                icon = Icons.Rounded.AutoStories,
                gradient = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
                isActive = activeDestination == HubDestination.GUIDE,
                testTag = "hub_tile_guide",
                onClick = { onSelectDestination(HubDestination.GUIDE) }
            ),
            HubTileSpec(
                title = if (isEnglish) "About" else "درباره ما",
                icon = Icons.Rounded.Info,
                gradient = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                isActive = activeDestination == HubDestination.ABOUT,
                testTag = "hub_tile_about",
                onClick = { onSelectDestination(HubDestination.ABOUT) }
            ),
            HubTileSpec(
                title = if (isEnglish) "Settings" else "تنظیمات",
                icon = Icons.Rounded.Settings,
                gradient = listOf(Color(0xFF64748B), Color(0xFF334155)),
                isActive = activeDestination == HubDestination.SETTINGS,
                showDot = unreadNotificationsCount > 0,
                testTag = "hub_tile_settings",
                onClick = { onSelectDestination(HubDestination.SETTINGS) }
            )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(backdropColors))
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
        ) {
            // Top bar: brand badge + close icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.12f else 0.22f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_website_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                        )
                        Text(
                            text = if (isEnglish) "Ali Amrollahi • $versionLabel" else "علی امراللهی • $versionLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("hub_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isEnglish) "Close menu" else "بستن منو",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Centered 2x3 colorful icon grid (exact Zaban-Eshareh layout)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                tiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        pair.forEach { item ->
                            HubIconTile(
                                item = item,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Bottom quick action chips (Theme + Language + Notifications)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HubQuickChip(
                    icon = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    label = if (darkTheme) {
                        if (isEnglish) "Light" else "روشن"
                    } else {
                        if (isEnglish) "Dark" else "تاریک"
                    },
                    onClick = onToggleTheme,
                    tag = "hub_theme_toggle"
                )
                HubQuickChip(
                    icon = Icons.Rounded.Translate,
                    label = if (isEnglish) "فارسی" else "EN",
                    onClick = onToggleLanguage,
                    tag = "hub_lang_toggle"
                )
                HubQuickChip(
                    icon = Icons.Rounded.Notifications,
                    label = if (unreadNotificationsCount > 0) {
                        if (isEnglish) "Alerts ($unreadNotificationsCount)"
                        else "اعلان (${unreadNotificationsCount.toString().toPersianDigits()})"
                    } else {
                        if (isEnglish) "Alerts" else "اعلان‌ها"
                    },
                    onClick = onOpenNotifications,
                    tag = "hub_notifications_btn"
                )
            }
        }
    }
}

@Composable
private fun HubQuickChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HubIconTile(
    item: HubTileSpec,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBg = if (item.isActive) {
        Color.White.copy(alpha = if (darkTheme) 0.18f else 0.26f)
    } else {
        Color.White.copy(alpha = if (darkTheme) 0.06f else 0.10f)
    }
    val activeBorder = if (item.isActive) {
        BorderStroke(1.4.dp, Color.White.copy(alpha = 0.36f))
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    }

    Surface(
        color = activeBg,
        shape = RoundedCornerShape(26.dp),
        border = activeBorder,
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 10.dp)
        ) {
            if (item.showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDE59))
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp), clip = false)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(item.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = Color.White,
                        modifier = Modifier.size(31.dp)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
