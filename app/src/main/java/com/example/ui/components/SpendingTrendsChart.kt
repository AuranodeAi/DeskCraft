package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseItem
import com.example.ui.budget.MonthlySpendingTrendPoint
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight

@Composable
fun SpendingTrendsChart(
    trendPoints: List<MonthlySpendingTrendPoint>,
    currentExpenses: List<ExpenseItem>,
    currencySymbol: String,
    onSelectSheet: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedIndex by remember { mutableIntStateOf(trendPoints.size - 1) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("spending_trends_chart_card")
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(ChampagneGold.copy(alpha = 0.5f), Color.Transparent, ChampagneGold.copy(alpha = 0.2f))
                ),
                shape = RoundedCornerShape(22.dp)
            ),
        color = NavyDark,
        shadowElevation = 6.dp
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "MONTHLY SPENDING TRENDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGoldLight,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Expenses vs Monthly Limit",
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
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == 0) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = 0 }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = "Trend Bar Chart",
                                tint = if (selectedTab == 0) NavyDark else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == 1) ChampagneGold else Color.Transparent)
                                .clickable { selectedTab = 1 }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.PieChart,
                                contentDescription = "Category Share",
                                tint = if (selectedTab == 1) NavyDark else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    // Trend Bar Chart against Monthly Limit
                    TrendBarChartContent(
                        trendPoints = trendPoints,
                        currencySymbol = currencySymbol,
                        selectedIndex = selectedIndex.coerceIn(0, (trendPoints.size - 1).coerceAtLeast(0)),
                        onSelectIndex = { idx ->
                            selectedIndex = idx
                            if (idx in trendPoints.indices) {
                                onSelectSheet(trendPoints[idx].sheetId)
                            }
                        }
                    )
                } else {
                    // Category Breakdown Content
                    CategoryDistributionContent(
                        currentExpenses = currentExpenses,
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

    Column {
        // Interactive Tooltip Card showing active month metrics
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NavySurfaceLight.copy(alpha = 0.9f),
            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = activePoint.monthName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Spent: ${CurrencyFormatter.format(activePoint.totalSpent, currencySymbol)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (activePoint.targetBudget > 0) {
                            "Limit: ${CurrencyFormatter.formatCompact(activePoint.targetBudget, currencySymbol)} ($usedPercentage%)"
                        } else "Limit: None",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isOverLimit) CrimsonLight else EmeraldLight,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = if (isOverLimit) "OVER LIMIT" else "WITHIN BUDGET",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isOverLimit) CrimsonUnpaid else EmeraldPaid,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // D3 / Recharts-style Native Compose Canvas Chart
        val maxVal = remember(trendPoints) {
            val maxSpent = trendPoints.maxOfOrNull { it.totalSpent } ?: 1000.0
            val maxLimit = trendPoints.maxOfOrNull { it.targetBudget } ?: 1000.0
            maxOf(maxSpent, maxLimit, 1000.0) * 1.15
        }

        val animProgress by animateFloatAsState(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800),
            label = "chart_bars_anim"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(trendPoints) {
                        detectTapGestures { offset ->
                            val count = trendPoints.size
                            if (count > 0) {
                                val itemWidth = size.width / count
                                val tappedIdx = (offset.x / itemWidth).toInt().coerceIn(0, count - 1)
                                onSelectIndex(tappedIdx)
                            }
                        }
                    }
            ) {
                val chartHeight = size.height - 35f // leave room for month labels
                val count = trendPoints.size
                val itemWidth = size.width / count
                val barWidth = (itemWidth * 0.55f).coerceIn(12f, 32f)

                // 1. Draw subtle horizontal grid guidelines
                val gridSteps = 3
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 1..gridSteps) {
                    val y = chartHeight * (1f - (i.toFloat() / gridSteps))
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        pathEffect = dashEffect,
                        strokeWidth = 1f
                    )
                }

                // 2. Draw each month's spending bar and budget limit line
                trendPoints.forEachIndexed { idx, point ->
                    val centerX = (idx * itemWidth) + (itemWidth / 2f)
                    val isSelected = idx == selectedIndex

                    // Spending bar height
                    val spentRatio = (point.totalSpent / maxVal).toFloat().coerceIn(0f, 1f)
                    val barHeight = chartHeight * spentRatio * animProgress
                    val barTop = chartHeight - barHeight

                    // Bar colors (luxury emerald for safe, crimson for over budget, gold for selected)
                    val isOver = point.targetBudget > 0 && point.totalSpent > point.targetBudget
                    val barBrush = if (isOver) {
                        Brush.verticalGradient(
                            listOf(CrimsonUnpaid, CrimsonUnpaid.copy(alpha = 0.6f)),
                            startY = barTop,
                            endY = chartHeight
                        )
                    } else if (isSelected) {
                        Brush.verticalGradient(
                            listOf(ChampagneGoldLight, ChampagneGold),
                            startY = barTop,
                            endY = chartHeight
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(EmeraldPaid, NavySurfaceLight),
                            startY = barTop,
                            endY = chartHeight
                        )
                    }

                    // Background slot pillar (light navy)
                    drawRoundRect(
                        color = NavySurfaceLight.copy(alpha = 0.35f),
                        topLeft = Offset(centerX - (barWidth / 2f), 0f),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(4f, 4f)
                    )

                    // Draw actual Expense Bar
                    if (barHeight > 4f) {
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(centerX - (barWidth / 2f), barTop),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    // 3. Draw Monthly Limit Target Line over the bar
                    if (point.targetBudget > 0) {
                        val limitRatio = (point.targetBudget / maxVal).toFloat().coerceIn(0f, 1f)
                        val limitY = chartHeight * (1f - limitRatio)
                        val lineSpan = barWidth * 1.3f

                        // Gold Budget Ceiling Target Cap
                        drawLine(
                            color = ChampagneGoldLight,
                            start = Offset(centerX - (lineSpan / 2f), limitY),
                            end = Offset(centerX + (lineSpan / 2f), limitY),
                            strokeWidth = 2.5f
                        )

                        // Subtle limit indicator tick
                        drawCircle(
                            color = ChampagneGold,
                            radius = 2.5f,
                            center = Offset(centerX, limitY)
                        )
                    }

                    // 4. Draw Month Text Label (Jan to Dec)
                    drawContext.canvas.nativeCanvas.apply {
                        val textPaint = android.graphics.Paint().apply {
                            color = if (isSelected) ChampagneGoldLight.toArgb() else android.graphics.Color.argb(160, 255, 255, 255)
                            textSize = if (count > 8) 22f else 30f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = isSelected
                        }
                        drawText(
                            point.shortName,
                            centerX,
                            size.height - 6f,
                            textPaint
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Legend row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Spent bar legend
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(EmeraldPaid)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Total Spent",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Limit line legend
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(3.dp)
                        .background(ChampagneGoldLight)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Monthly Limit",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Over limit legend
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(CrimsonUnpaid)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Exceeded",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun CategoryDistributionContent(
    currentExpenses: List<ExpenseItem>,
    currencySymbol: String
) {
    if (currentExpenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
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

    val totalSpent = currentExpenses.sumOf { it.amount }
    val grouped = remember(currentExpenses) {
        currentExpenses.groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    val categoryColors = listOf(
        ChampagneGold,
        EmeraldPaid,
        Color(0xFF3498DB), // Soft blue
        Color(0xFF9B59B6), // Soft purple
        Color(0xFFE67E22), // Soft orange
        Color(0xFF1ABC9C), // Teal
        Color(0xFFE74C3C)  // Red/coral
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        grouped.take(5).forEachIndexed { idx, (category, amount) ->
            val ratio = if (totalSpent > 0) (amount / totalSpent).toFloat() else 0f
            val percent = (ratio * 100).toInt()
            val color = categoryColors.getOrElse(idx) { ChampagneGold }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = category,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${CurrencyFormatter.format(amount, currencySymbol)} ($percent%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = color,
                    trackColor = NavySurfaceLight
                )
            }
        }
    }
}
