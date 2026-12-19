package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SiteLanguage
import com.example.ui.components.SectionHeadingBlock
import com.example.ui.components.SiteCard
import com.example.ui.components.SiteFooterBar
import com.example.ui.components.toPersianDigits
import com.example.ui.viewmodel.PortfolioUiState
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResearchScreen(
    uiState: PortfolioUiState,
    modifier: Modifier = Modifier
) {
    val isEnglish = uiState.settings.language == SiteLanguage.EN
    val research = uiState.researchProject
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeadingBlock(
                    numberLabel = "06 / RESEARCH",
                    eyebrow = if (isEnglish) "ACADEMIC RESEARCH" else "پژوهش دانشگاهی",
                    titlePrefix = if (isEnglish) "Grid Stability &" else "پایداری شبکه و",
                    titleHighlight = if (isEnglish) "Adaptive Control" else "کنترل تطبیقی",
                    subtitle = if (isEnglish)
                        "Research on integrating solar generation into distribution networks."
                    else
                        "موضوع پژوهش در حوزه اتصال نیروگاه خورشیدی به شبکه توزیع."
                )
            }

            if (research != null) {
                item {
                    SiteCard(padding = 18.dp) {
                        Image(
                            painter = painterResource(id = R.drawable.img_solar_field),
                            contentDescription = if (isEnglish) "Solar plant vector illustration" else "تصویرسازی محلی نیروگاه خورشیدی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isEnglish) research.tagEn else research.tagFa,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isEnglish) research.titleEn else research.titleFa,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isEnglish) research.summaryEn else research.summaryFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            research.tags.forEach { tag ->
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

                // 3 Research Steps (01, 02, 03)
                research.steps.forEach { step ->
                    item(key = "step_${step.indexLabel}") {
                        SiteCard(padding = 16.dp) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = step.indexLabel,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) step.titleEn else step.titleFa,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (isEnglish) step.descriptionEn else step.descriptionFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 09 / DATA VISUALIZATION — Interactive Voltage Response Chart matching Chart.js
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeadingBlock(
                    numberLabel = "09 / DATA VISUALIZATION",
                    eyebrow = if (isEnglish) "ENGINEERING DATA VISUALIZATION" else "نمایش داده مهندسی",
                    titlePrefix = if (isEnglish) "Interactive" else "تحلیل داده با",
                    titleHighlight = if (isEnglish) "Engineering Charts" else "نمودار تعاملی",
                    subtitle = if (isEnglish)
                        "A space for future research and statistical charts. The chart below is illustrative only, not measured plant data."
                    else
                        "جایگاهی برای نمودارهای پژوهشی و آماری آینده. نمودار زیر صرفاً نمونه نمایشی است و داده اندازه‌گیری‌شده نیروگاه نیست."
                )
            }

            item {
                VoltageResponseChartCard(isEnglish = isEnglish)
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

@Composable
private fun VoltageResponseChartCard(isEnglish: Boolean) {
    // Exact demo dataset from website/assets/js/core/library-enhancements.js
    val values = remember { listOf(0.91f, 0.96f, 0.985f, 0.997f, 1.002f, 1.0f, 1.0f) }
    val labels = remember(isEnglish) {
        if (isEnglish) listOf("0 s", "1 s", "2 s", "3 s", "4 s", "5 s", "6 s")
        else listOf("۰ ث", "۱ ث", "۲ ث", "۳ ث", "۴ ث", "۵ ث", "۶ ث")
    }
    var selectedIndex by remember { mutableIntStateOf(3) }

    val lineColor = Color(0xFF22D3EE)
    val refColor = Color(0xFF93A4BA)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val selectedVal = values[selectedIndex]
    val formattedVal = String.format(Locale.US, "%.3f", selectedVal)

    SiteCard(padding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnglish) "CONCEPT DEMO" else "نمونه مفهومی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isEnglish)
                        "Illustrative Voltage Response Under a Control Scenario"
                    else
                        "پاسخ فرضی ولتاژ در یک سناریوی کنترلی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "Demo",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Tooltip Readout
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, lineColor.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish)
                        "t = ${labels[selectedIndex]} · Tap chart to inspect"
                    else
                        "زمان: ${labels[selectedIndex]} · برای بررسی نقاط لمس کنید",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${if (isEnglish) formattedVal else formattedVal.toPersianDigits()} p.u.",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = lineColor
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Legend Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(lineColor)
                )
                Text(
                    text = if (isEnglish) "Controlled response" else "پاسخ کنترلی فرضی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = 2.dp)
                        .background(refColor)
                )
                Text(
                    text = if (isEnglish) "Reference (1.0 p.u.)" else "مرجع فرضی (۱.۰ p.u.)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compose Canvas Chart (min = 0.88, max = 1.04)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val padStart = 18f
                        val padEnd = 18f
                        val usableW = (size.width - padStart - padEnd).coerceAtLeast(1f)
                        val fraction = ((tapOffset.x - padStart) / usableW).coerceIn(0f, 1f)
                        val idx = (fraction * (values.lastIndex)).toInt().coerceIn(0, values.lastIndex)
                        val nearest = if ((fraction * values.lastIndex) - idx >= 0.5f && idx < values.lastIndex) idx + 1 else idx
                        selectedIndex = nearest
                    }
                }
        ) {
            val minY = 0.88f
            val maxY = 1.04f
            val padStart = 14.dp.toPx()
            val padEnd = 14.dp.toPx()
            val padTop = 14.dp.toPx()
            val padBottom = 18.dp.toPx()
            val chartW = (size.width - padStart - padEnd).coerceAtLeast(1f)
            val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

            fun xAt(i: Int): Float = padStart + chartW * (i.toFloat() / values.lastIndex.toFloat())
            fun yAt(v: Float): Float = padTop + chartH * (1f - ((v - minY) / (maxY - minY)))

            // Horizontal grid lines (0.88, 0.92, 0.96, 1.00, 1.04)
            listOf(0.88f, 0.92f, 0.96f, 1.00f, 1.04f).forEach { gridVal ->
                val gy = yAt(gridVal)
                drawLine(
                    color = gridColor,
                    start = Offset(padStart, gy),
                    end = Offset(size.width - padEnd, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Dashed reference line at 1.00 p.u.
            val refY = yAt(1.0f)
            drawLine(
                color = refColor,
                start = Offset(padStart, refY),
                end = Offset(size.width - padEnd, refY),
                strokeWidth = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )

            // Vertical indicator at selectedIndex
            val sx = xAt(selectedIndex)
            drawLine(
                color = lineColor.copy(alpha = 0.35f),
                start = Offset(sx, padTop),
                end = Offset(sx, padTop + chartH),
                strokeWidth = 1.5.dp.toPx()
            )

            // Build smooth curve path
            val points = values.mapIndexed { i, v -> Offset(xAt(i), yAt(v)) }
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }

            // Gradient fill under curve
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, padTop + chartH)
                lineTo(points.first().x, padTop + chartH)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.24f), Color.Transparent),
                    startY = padTop,
                    endY = padTop + chartH
                )
            )

            // Stroke curve
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw data points
            points.forEachIndexed { i, pt ->
                val isSelected = i == selectedIndex
                drawCircle(
                    color = if (isSelected) Color.White else lineColor,
                    radius = if (isSelected) 7.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                if (isSelected) {
                    drawCircle(
                        color = lineColor,
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        // X-axis tick labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { i, lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == selectedIndex) lineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (i == selectedIndex) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isEnglish)
                "Note: values are only for demonstrating the chart feature; do not treat them as simulation or real measurement results."
            else
                "توجه: مقادیر صرفاً برای نمایش قابلیت نمودار هستند؛ از آن‌ها به‌عنوان نتیجه شبیه‌سازی یا اندازه‌گیری واقعی استفاده نکنید.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
