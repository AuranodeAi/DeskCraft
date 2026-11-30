package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseItem
import com.example.ui.budget.MonthlySpendingTrendPoint
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun SpendingTrendsChart(
    trendPoints: List<MonthlySpendingTrendPoint>,
    currentExpenses: List<ExpenseItem>,
    currencySymbol: String,
    onSelectSheet: (Long) -> Unit,
    selectedYear: Int = LocalDate.now().year,
    onYearChange: ((Int) -> Unit)? = null,
    targetBudget: Double = 0.0,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val defaultMonthIdx = remember(trendPoints) {
        val lastActive = trendPoints.indexOfLast { it.totalSpent > 0.0 || it.sheetId > 0L }
        if (lastActive >= 0) lastActive else (LocalDate.now().monthValue - 1).coerceIn(0, (trendPoints.size - 1).coerceAtLeast(0))
    }
    var selectedIndex by remember(selectedYear) { mutableIntStateOf(defaultMonthIdx) }

    LaunchedEffect(trendPoints) {
        if (selectedIndex !in trendPoints.indices && trendPoints.isNotEmpty()) {
            selectedIndex = defaultMonthIdx.coerceIn(0, trendPoints.lastIndex)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("spending_trends_chart_card")
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.55f),
                        Color.Transparent,
                        FintechCyanExpense.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            ),
        color = NavyDark,
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavySurface,
                            NavyDark
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = FintechCyanExpense.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, FintechCyanExpense.copy(alpha = 0.4f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = FintechCyanExpense,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (selectedTab == 0) "YEARLY ANALYTICS • $selectedYear" else "CATEGORY ALLOCATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGoldLight,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedTab == 0) "Monthly Spending Trend" else "Expenses & Savings Mix",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Mode Switcher Pills
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavySurfaceLight)
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selectedTab == 0) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = 0 }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("chart_tab_trends")
                        ) {
                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = "Monthly Trend Chart",
                                tint = if (selectedTab == 0) NavyDark else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selectedTab == 1) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = 1 }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("chart_tab_categories")
                        ) {
                            Icon(
                                Icons.Default.PieChart,
                                contentDescription = "Category Donut Chart",
                                tint = if (selectedTab == 1) NavyDark else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Year selector bar when viewing yearly spending trends
                if (selectedTab == 0 && onYearChange != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val yearlyTotal = remember(trendPoints) { trendPoints.sumOf { it.totalSpent } }
                    val yearlySavings = remember(trendPoints) { trendPoints.sumOf { it.savingsAmount } }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Annual Total: ${CurrencyFormatter.format(yearlyTotal, currencySymbol)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (yearlySavings > 0) {
                                Text(
                                    text = "Saved in $selectedYear: ${CurrencyFormatter.format(yearlySavings, currencySymbol)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FintechEmeraldSavings
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySurfaceLight,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.3f))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onYearChange(selectedYear - 1) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("chart_prev_year")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous Year",
                                        tint = ChampagneGoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "$selectedYear",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGoldLight,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { onYearChange(selectedYear + 1) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("chart_next_year")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next Year",
                                        tint = ChampagneGoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    TrendBarChartContent(
                        trendPoints = trendPoints,
                        currencySymbol = currencySymbol,
                        selectedIndex = selectedIndex.coerceIn(0, (trendPoints.size - 1).coerceAtLeast(0)),
                        onSelectIndex = { idx ->
                            selectedIndex = idx
                            if (idx in trendPoints.indices && trendPoints[idx].sheetId > 0L) {
                                onSelectSheet(trendPoints[idx].sheetId)
                            }
                        }
                    )
                } else {
                    CategoryDonutChartContent(
                        currentExpenses = currentExpenses,
                        targetBudget = targetBudget,
                        currencySymbol = currencySymbol
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendBarChartContent(
    trendPoints: List<MonthlySpendingTrendPoint>,
    currencySymbol: String,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    if (trendPoints.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No monthly sheets recorded yet",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        return
    }

    val activePoint = trendPoints.getOrNull(selectedIndex) ?: trendPoints.last()
    val isOverLimit = activePoint.targetBudget > 0 && activePoint.totalSpent > activePoint.targetBudget
    val usedPercentage = if (activePoint.targetBudget > 0) {
        ((activePoint.totalSpent / activePoint.targetBudget) * 100).toInt()
    } else 0
    val delta = activePoint.targetBudget - activePoint.totalSpent

    Column {
        // Exact-Value Interactive Tooltip Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavySurfaceLight.copy(alpha = 0.92f),
            border = BorderStroke(
                1.dp,
                if (isOverLimit) FintechCoralPending.copy(alpha = 0.55f) else ChampagneGold.copy(alpha = 0.35f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trend_chart_tooltip")
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${activePoint.monthName.uppercase()} ${activePoint.year}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldLight,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        Text(
                            text = CurrencyFormatter.format(activePoint.totalSpent, currencySymbol),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (activePoint.targetBudget > 0) {
                                "Limit: ${CurrencyFormatter.format(activePoint.targetBudget, currencySymbol)} ($usedPercentage%)"
                            } else "No sheet created",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                activePoint.targetBudget <= 0 -> NavyDark
                                isOverLimit -> CrimsonLight
                                else -> EmeraldLight
                            },
                            modifier = Modifier.padding(top = 3.dp)
                        ) {
                            Text(
                                text = when {
                                    activePoint.targetBudget <= 0 -> "NO DATA"
                                    isOverLimit -> "OVER BY ${CurrencyFormatter.format(-delta, currencySymbol)}"
                                    else -> "LEFT ${CurrencyFormatter.format(delta, currencySymbol)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    activePoint.targetBudget <= 0 -> Color.White.copy(alpha = 0.65f)
                                    isOverLimit -> CrimsonUnpaid
                                    else -> EmeraldPaid
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TooltipMiniStat(
                        label = "Paid",
                        value = CurrencyFormatter.format(activePoint.paidAmount, currencySymbol),
                        color = FintechCyanExpense
                    )
                    TooltipMiniStat(
                        label = "Unpaid",
                        value = CurrencyFormatter.format(activePoint.unpaidAmount, currencySymbol),
                        color = FintechCoralPending
                    )
                    TooltipMiniStat(
                        label = "Savings",
                        value = CurrencyFormatter.format(activePoint.savingsAmount, currencySymbol),
                        color = FintechEmeraldSavings
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val maxVal = remember(trendPoints) {
            val maxSpent = trendPoints.maxOfOrNull { it.totalSpent } ?: 1000.0
            val maxLimit = trendPoints.maxOfOrNull { it.targetBudget } ?: 1000.0
            maxOf(maxSpent, maxLimit, 1000.0) * 1.15
        }

        val animProgress by animateFloatAsState(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            label = "chart_bars_anim"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(trendPoints) {
                        detectTapGestures { offset ->
                            val count = trendPoints.size
                            if (count > 0) {
                                val leftGutter = 52.dp.toPx()
                                val plotW = (size.width - leftGutter).coerceAtLeast(1f)
                                val relX = (offset.x - leftGutter).coerceIn(0f, plotW)
                                val itemWidth = plotW / count
                                val tappedIdx = (relX / itemWidth).toInt().coerceIn(0, count - 1)
                                onSelectIndex(tappedIdx)
                            }
                        }
                    }
            ) {
                val leftGutter = 46.dp.toPx()
                val topPad = 10.dp.toPx()
                val bottomLabelH = 26.dp.toPx()
                val chartHeight = (size.height - topPad - bottomLabelH).coerceAtLeast(60f)
                val plotWidth = (size.width - leftGutter).coerceAtLeast(60f)
                val count = trendPoints.size
                val itemWidth = plotWidth / count
                val barWidth = (itemWidth * 0.56f).coerceIn(10f, 28f)

                // 1. Horizontal gridlines + Y-axis compact currency labels
                val gridSteps = 3
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f), 0f)
                val axisPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.argb(145, 255, 255, 255)
                    textSize = 9.5.sp.toPx()
                    textAlign = android.graphics.Paint.Align.RIGHT
                    isAntiAlias = true
                }
                for (i in 0..gridSteps) {
                    val ratio = i.toFloat() / gridSteps
                    val y = topPad + chartHeight * (1f - ratio)
                    drawLine(
                        color = Color.White.copy(alpha = if (i == 0) 0.16f else 0.08f),
                        start = Offset(leftGutter, y),
                        end = Offset(size.width, y),
                        pathEffect = if (i == 0) null else dashEffect,
                        strokeWidth = 1f
                    )
                    val tickVal = maxVal * ratio
                    val label = if (i == 0) "${currencySymbol}0" else CurrencyFormatter.formatCompact(tickVal, currencySymbol)
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        leftGutter - 6.dp.toPx(),
                        y + 3.dp.toPx(),
                        axisPaint
                    )
                }

                // 2. Bars + Savings Highlight + Budget Cap
                val linePoints = mutableListOf<Offset>()
                val monthPaint = android.graphics.Paint().apply {
                    textSize = if (count > 9) 9.sp.toPx() else 11.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }

                trendPoints.forEachIndexed { idx, point ->
                    val centerX = leftGutter + (idx * itemWidth) + (itemWidth / 2f)
                    val isSelected = idx == selectedIndex
                    val isOver = point.targetBudget > 0 && point.totalSpent > point.targetBudget

                    // Subtle slot background
                    drawRoundRect(
                        color = if (isSelected) {
                            ChampagneGold.copy(alpha = 0.12f)
                        } else {
                            NavySurfaceLight.copy(alpha = 0.25f)
                        },
                        topLeft = Offset(centerX - (barWidth / 2f), topPad),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )

                    val spentRatio = (point.totalSpent / maxVal).toFloat().coerceIn(0f, 1f)
                    val barHeight = chartHeight * spentRatio * animProgress
                    val barTop = topPad + chartHeight - barHeight

                    if (point.totalSpent > 0.0) {
                        linePoints.add(Offset(centerX, barTop))
                    }

                    val barBrush = when {
                        isOver -> Brush.verticalGradient(
                            listOf(FintechCoralPending, FintechCoralPending.copy(alpha = 0.45f)),
                            startY = barTop,
                            endY = topPad + chartHeight
                        )
                        isSelected -> Brush.verticalGradient(
                            listOf(ChampagneGoldLight, ChampagneGold),
                            startY = barTop,
                            endY = topPad + chartHeight
                        )
                        else -> Brush.verticalGradient(
                            listOf(FintechCyanExpense, Color(0xFF1D4ED8).copy(alpha = 0.7f)),
                            startY = barTop,
                            endY = topPad + chartHeight
                        )
                    }

                    if (barHeight > 3f) {
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(centerX - (barWidth / 2f), barTop),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )

                        // Bottom Emerald Savings slice inside the bar for instant visual distinction
                        if (point.savingsAmount > 0.0) {
                            val savingsRatio = (point.savingsAmount / maxVal).toFloat().coerceIn(0f, spentRatio)
                            val savHeight = (chartHeight * savingsRatio * animProgress).coerceAtMost(barHeight)
                            if (savHeight > 2f) {
                                drawRoundRect(
                                    color = FintechEmeraldSavings,
                                    topLeft = Offset(centerX - (barWidth / 2f), topPad + chartHeight - savHeight),
                                    size = Size(barWidth, savHeight),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }

                    // Monthly Budget Ceiling indicator
                    if (point.targetBudget > 0) {
                        val limitRatio = (point.targetBudget / maxVal).toFloat().coerceIn(0f, 1f)
                        val limitY = topPad + chartHeight * (1f - limitRatio)
                        val span = barWidth * 1.28f
                        drawLine(
                            color = FintechGoldBudget,
                            start = Offset(centerX - span / 2f, limitY),
                            end = Offset(centerX + span / 2f, limitY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Month short label (Jan–Dec)
                    monthPaint.color = if (isSelected) {
                        ChampagneGoldLight.toArgb()
                    } else {
                        android.graphics.Color.argb(165, 255, 255, 255)
                    }
                    monthPaint.isFakeBoldText = isSelected
                    drawContext.canvas.nativeCanvas.drawText(
                        point.shortName,
                        centerX,
                        size.height - 5.dp.toPx(),
                        monthPaint
                    )
                }

                // 3. Smooth trend curve connecting months with recorded expenses
                if (linePoints.size >= 2) {
                    val trendPath = Path().apply {
                        moveTo(linePoints.first().x, linePoints.first().y)
                        for (i in 1 until linePoints.size) {
                            val prev = linePoints[i - 1]
                            val curr = linePoints[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = trendPath,
                        color = ChampagneGoldLight.copy(alpha = 0.72f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    linePoints.forEach { pt ->
                        drawCircle(color = NavyDark, radius = 3.5.dp.toPx(), center = pt)
                        drawCircle(color = ChampagneGoldLight, radius = 2.2.dp.toPx(), center = pt)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Consistent Multi-series Legend Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = FintechCyanExpense, label = "Expenses")
            ChartLegendItem(color = FintechEmeraldSavings, label = "Savings")
            ChartLegendItem(color = FintechGoldBudget, label = "Budget Cap", isLine = true)
            ChartLegendItem(color = FintechCoralPending, label = "Over Limit")
        }
    }
}

@Composable
private fun CategoryDonutChartContent(
    currentExpenses: List<ExpenseItem>,
    targetBudget: Double,
    currencySymbol: String
) {
    if (currentExpenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No expenses logged in this sheet yet",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        return
    }

    val totalSpent = remember(currentExpenses) { currentExpenses.sumOf { it.amount } }
    val grouped = remember(currentExpenses) {
        currentExpenses.groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    var selectedSliceIdx by remember(grouped) { mutableIntStateOf(0) }
    val safeSelectedIdx = selectedSliceIdx.coerceIn(0, (grouped.size - 1).coerceAtLeast(0))

    val paletteForCategory: (String, Int) -> Color = { category, idx ->
        when {
            category.equals("Savings", ignoreCase = true) -> FintechEmeraldSavings
            category.equals("Housing", ignoreCase = true) -> FintechCyanExpense
            category.equals("Bills", ignoreCase = true) -> FintechGoldBudget
            category.equals("Food", ignoreCase = true) -> Color(0xFFFB923C)
            category.equals("Transport", ignoreCase = true) -> Color(0xFFA78BFA)
            category.equals("Lifestyle", ignoreCase = true) -> FintechCoralPending
            else -> listOf(
                FintechCyanExpense,
                FintechGoldBudget,
                Color(0xFFA78BFA),
                Color(0xFFFB923C),
                Color(0xFF2DD4BF),
                FintechCoralPending
            )[idx % 6]
        }
    }

    val sweepProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )

    val selectedEntry = grouped.getOrNull(safeSelectedIdx)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 460.dp

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DonutRing(
                        grouped = grouped,
                        totalSpent = totalSpent,
                        selectedIdx = safeSelectedIdx,
                        sweepProgress = sweepProgress,
                        currencySymbol = currencySymbol,
                        paletteForCategory = paletteForCategory,
                        onSelectSlice = { selectedSliceIdx = it },
                        modifier = Modifier.size(170.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryLegendList(
                            grouped = grouped,
                            totalSpent = totalSpent,
                            targetBudget = targetBudget,
                            selectedIdx = safeSelectedIdx,
                            currencySymbol = currencySymbol,
                            paletteForCategory = paletteForCategory,
                            onSelect = { selectedSliceIdx = it }
                        )
                    }
                }
            } else {
                // Centered Donut + Interactive Selected Tooltip + Legend Breakdown
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    DonutRing(
                        grouped = grouped,
                        totalSpent = totalSpent,
                        selectedIdx = safeSelectedIdx,
                        sweepProgress = sweepProgress,
                        currencySymbol = currencySymbol,
                        paletteForCategory = paletteForCategory,
                        onSelectSlice = { selectedSliceIdx = it },
                        modifier = Modifier.size(185.dp)
                    )
                }

                // Exact-value selected category tooltip banner
                if (selectedEntry != null) {
                    val (catName, catAmount) = selectedEntry
                    val catColor = paletteForCategory(catName, safeSelectedIdx)
                    val pctOfSpend = if (totalSpent > 0) ((catAmount / totalSpent) * 100).toInt() else 0
                    val pctOfBudget = if (targetBudget > 0) ((catAmount / targetBudget) * 100).toInt() else 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavySurfaceLight.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(catColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = catName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (catName.equals("Savings", ignoreCase = true)) "Savings Allocation" else "Expense Category",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = catColor
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(catAmount, currencySymbol),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (targetBudget > 0) "$pctOfSpend% of spend • $pctOfBudget% of budget" else "$pctOfSpend% of spend",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }

                CategoryLegendList(
                    grouped = grouped,
                    totalSpent = totalSpent,
                    targetBudget = targetBudget,
                    selectedIdx = safeSelectedIdx,
                    currencySymbol = currencySymbol,
                    paletteForCategory = paletteForCategory,
                    onSelect = { selectedSliceIdx = it }
                )
            }
        }
    }
}

@Composable
private fun DonutRing(
    grouped: List<Pair<String, Double>>,
    totalSpent: Double,
    selectedIdx: Int,
    sweepProgress: Float,
    currencySymbol: String,
    paletteForCategory: (String, Int) -> Color,
    onSelectSlice: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = grouped.getOrNull(selectedIdx)
    val activePct = if (active != null && totalSpent > 0) ((active.second / totalSpent) * 100).toInt() else 0

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(grouped, totalSpent) {
                    detectTapGestures { offset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        if (dist > size.width * 0.2f && totalSpent > 0.0) {
                            var angleDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI + 90.0)
                            if (angleDeg < 0) angleDeg += 360.0
                            var acc = 0.0
                            grouped.forEachIndexed { idx, (_, amt) ->
                                val sweep = (amt / totalSpent) * 360.0
                                if (angleDeg >= acc && angleDeg <= acc + sweep) {
                                    onSelectSlice(idx)
                                    return@detectTapGestures
                                }
                                acc += sweep
                            }
                        }
                    }
                }
        ) {
            val baseStroke = 20.dp.toPx()
            val selectedStroke = 25.dp.toPx()
            val inset = selectedStroke / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Track ring
            drawArc(
                color = NavySurfaceLight.copy(alpha = 0.6f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = baseStroke)
            )

            var startAngle = -90f
            grouped.forEachIndexed { idx, (category, amount) ->
                val rawSweep = if (totalSpent > 0) ((amount / totalSpent) * 360.0).toFloat() else 0f
                val animatedSweep = (rawSweep * sweepProgress).coerceAtLeast(0f)
                val gap = if (grouped.size > 1 && animatedSweep > 4f) 2.5f else 0f
                val color = paletteForCategory(category, idx)
                val isSelected = idx == selectedIdx

                if (animatedSweep > 0.5f) {
                    drawArc(
                        color = color,
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = (animatedSweep - gap).coerceAtLeast(0.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) selectedStroke else baseStroke,
                            cap = StrokeCap.Butt
                        )
                    )
                }
                startAngle += rawSweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = active?.first ?: "Total",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGoldLight,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = CurrencyFormatter.formatCompact(active?.second ?: totalSpent, currencySymbol),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$activePct% share",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun CategoryLegendList(
    grouped: List<Pair<String, Double>>,
    totalSpent: Double,
    targetBudget: Double,
    selectedIdx: Int,
    currencySymbol: String,
    paletteForCategory: (String, Int) -> Color,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        grouped.take(6).forEachIndexed { idx, (category, amount) ->
            val ratio = if (totalSpent > 0) (amount / totalSpent).toFloat() else 0f
            val percent = (ratio * 100).toInt()
            val color = paletteForCategory(category, idx)
            val isSelected = idx == selectedIdx

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) NavySurfaceLight.copy(alpha = 0.9f) else Color.Transparent,
                border = if (isSelected) BorderStroke(1.dp, color.copy(alpha = 0.5f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(idx) }
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${CurrencyFormatter.format(amount, currencySymbol)} ($percent%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) ChampagneGoldLight else Color.White.copy(alpha = 0.85f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = color,
                        trackColor = NavySurfaceLight
                    )
                }
            }
        }
    }
}

@Composable
private fun TooltipMiniStat(
    label: String,
    value: String,
    color: Color
) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChartLegendItem(
    color: Color,
    label: String,
    isLine: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isLine) {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}
