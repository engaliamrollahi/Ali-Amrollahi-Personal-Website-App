package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PublicationItem
import com.example.ui.theme.CleanEnergyGreen
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PowerHeroSection(
    isEnglish: Boolean,
    onJumpToProjects: () -> Unit,
    onOpenResume: () -> Unit,
    onJumpToExperience: () -> Unit,
    onJumpToResearch: () -> Unit,
    onJumpToFields: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteCard(
            padding = 0.dp,
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        ) {
            // Subtle solar landscape header banner matching power-hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_solar_landscape),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x66030D21),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CleanEnergyGreen)
                        )
                        Text(
                            text = if (isEnglish) "Solar Plant Manager · PhD" else "مدیر نیروگاه خورشیدی · دکتری",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                2.dp,
                                Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.primary, Color(0xFFFFCA24))
                                ),
                                RoundedCornerShape(24.dp)
                            )
                            .padding(3.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ali_avatar),
                            contentDescription = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Ali Amrollahi" else "علی امراللهی",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isEnglish)
                                "Electrical Engineer · Power Systems"
                            else
                                "مهندس برق · سیستم‌های قدرت",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isEnglish)
                        "Solar power plant manager and PhD candidate focused on renewable energy, smart power plant operations, and Android/web software development."
                    else
                        "مدیر نیروگاه خورشیدی و دانشجوی دکتری سیستم‌های قدرت با تمرکز بر توسعه انرژی‌های تجدیدپذیر، مدیریت هوشمند نیروگاه‌ها و توسعه نرم‌افزارهای اندروید و وب.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onJumpToProjects,
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFCA24),
                            contentColor = Color(0xFF0A1426)
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
                        modifier = Modifier.testTag("hero_view_projects_btn")
                    ) {
                        Text(
                            text = if (isEnglish) "View Projects" else "مشاهده پروژه‌ها",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenResume,
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
                        modifier = Modifier.testTag("hero_view_resume_btn")
                    ) {
                        Text(
                            text = if (isEnglish) "View Résumé" else "مشاهده رزومه",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompactMetric("10 MW", if (isEnglish) "Solar Capacity" else "نیروگاه خورشیدی", Modifier.weight(1f))
                    CompactMetric("Android", if (isEnglish) "App Dev" else "توسعه اپلیکیشن", Modifier.weight(1f))
                    CompactMetric("PhD", if (isEnglish) "Power Systems" else "سیستم‌های قدرت", Modifier.weight(1f))
                }
            }
        }

        // 3 Quick Power Feature Cards matching website .power-feature-grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PowerFeaturePill(
                icon = Icons.Rounded.Bolt,
                accent = Color(0xFFFFCA24),
                title = if (isEnglish) "Power" else "مهندسی برق",
                subtitle = if (isEnglish) "Industrial O&M" else "سوابق صنعتی",
                onClick = onJumpToExperience,
                modifier = Modifier.weight(1f)
            )
            PowerFeaturePill(
                icon = Icons.Rounded.School,
                accent = Color(0xFF53C8FF),
                title = if (isEnglish) "Research" else "پژوهش",
                subtitle = if (isEnglish) "PhD Control" else "سیستم قدرت",
                onClick = onJumpToResearch,
                modifier = Modifier.weight(1f)
            )
            PowerFeaturePill(
                icon = Icons.Rounded.Eco,
                accent = CleanEnergyGreen,
                title = if (isEnglish) "Solar" else "انرژی پاک",
                subtitle = if (isEnglish) "Fields" else "حوزه‌ها",
                onClick = onJumpToFields,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CompactMetric(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "\u2066$value\u2069",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun PowerFeaturePill(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InlineVoltageChartCard(isEnglish: Boolean) {
    val values = remember { listOf(0.91f, 0.96f, 0.985f, 0.997f, 1.002f, 1.0f, 1.0f) }
    val labels = remember(isEnglish) {
        if (isEnglish) listOf("0 s", "1 s", "2 s", "3 s", "4 s", "5 s", "6 s")
        else listOf("۰ ث", "۱ ث", "۲ ث", "۳ ث", "۴ ث", "۵ ث", "۶ ث")
    }
    var selectedIndex by remember { mutableIntStateOf(3) }
    val lineColor = Color(0xFF22D3EE)
    val refColor = Color(0xFF93A4BA)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val formattedVal = String.format(Locale.US, "%.3f", values[selectedIndex])

    SiteCard(padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnglish) "CONCEPT DEMO" else "نمونه مفهومی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = if (isEnglish) "Illustrative Voltage Response" else "پاسخ فرضی ولتاژ (p.u.)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${if (isEnglish) formattedVal else formattedVal.toPersianDigits()} p.u.",
                style = MaterialTheme.typography.labelLarge,
                color = lineColor,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val pad = 18f
                        val usable = (size.width - 2f * pad).coerceAtLeast(1f)
                        val frac = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                        val idx = (frac * values.lastIndex).toInt().coerceIn(0, values.lastIndex)
                        selectedIndex = if ((frac * values.lastIndex) - idx >= 0.5f && idx < values.lastIndex) idx + 1 else idx
                    }
                }
        ) {
            val minY = 0.88f
            val maxY = 1.04f
            val padH = 12.dp.toPx()
            val padV = 12.dp.toPx()
            val w = (size.width - 2f * padH).coerceAtLeast(1f)
            val h = (size.height - 2f * padV).coerceAtLeast(1f)
            fun xAt(i: Int) = padH + w * (i.toFloat() / values.lastIndex.toFloat())
            fun yAt(v: Float) = padV + h * (1f - ((v - minY) / (maxY - minY)))

            listOf(0.88f, 0.92f, 0.96f, 1.00f, 1.04f).forEach { g ->
                drawLine(gridColor, Offset(padH, yAt(g)), Offset(size.width - padH, yAt(g)), 1.dp.toPx())
            }
            drawLine(
                color = refColor,
                start = Offset(padH, yAt(1f)),
                end = Offset(size.width - padH, yAt(1f)),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
            val pts = values.mapIndexed { i, v -> Offset(xAt(i), yAt(v)) }
            val path = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 0 until pts.lastIndex) {
                    val cx = (pts[i].x + pts[i + 1].x) / 2f
                    cubicTo(cx, pts[i].y, cx, pts[i + 1].y, pts[i + 1].x, pts[i + 1].y)
                }
            }
            val fill = Path().apply {
                addPath(path)
                lineTo(pts.last().x, padV + h)
                lineTo(pts.first().x, padV + h)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.24f), Color.Transparent), padV, padV + h))
            drawPath(path, lineColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            pts.forEachIndexed { i, p ->
                val active = i == selectedIndex
                drawCircle(if (active) Color.White else lineColor, if (active) 6.5.dp.toPx() else 3.5.dp.toPx(), p)
                if (active) drawCircle(lineColor, 4.dp.toPx(), p)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { i, l ->
                Text(
                    text = l,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == selectedIndex) lineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (i == selectedIndex) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isEnglish)
                "Demo values only — not real plant measurements."
            else
                "توجه: داده‌ها صرفاً نمایشی هستند و اندازه واقعی نیروگاه نیستند.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun InlinePublicationsCarousel(
    isEnglish: Boolean,
    items: List<PublicationItem>
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val pub = items[page]
            SiteCard(padding = 18.dp, borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)) {
                Text(
                    text = "${pub.symbol}  ${if (isEnglish) pub.typeEn else pub.typeFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isEnglish) pub.titleEn else pub.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isEnglish) pub.descriptionEn else pub.descriptionFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (isEnglish) pub.statusEn else pub.statusFa,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
                enabled = pagerState.currentPage > 0,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = if (isEnglish) "Previous" else "قبلی")
            }
            Row(modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                repeat(items.size) { i ->
                    val sel = pagerState.currentPage == i
                    Box(
                        modifier = Modifier
                            .size(width = if (sel) 22.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                            .clickable { scope.launch { pagerState.animateScrollToPage(i) } }
                    )
                }
            }
            IconButton(
                onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(items.lastIndex)) } },
                enabled = pagerState.currentPage < items.lastIndex,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = if (isEnglish) "Next" else "بعدی")
            }
        }
    }
}
