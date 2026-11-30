package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceLight

// Consistent fintech palette shared across ExecutiveSummaryCard and SpendingTrendsChart
internal val FintechCyanExpense = Color(0xFF38BDF8)
internal val FintechEmeraldSavings = Color(0xFF10B981)
internal val FintechCoralPending = Color(0xFFF43F5E)
internal val FintechGoldBudget = Color(0xFFE8C878)

@Composable
fun ExecutiveSummaryCard(
    sheetTitle: String,
    totalExpenses: Double,
    paidAmount: Double,
    unpaidAmount: Double,
    targetBudget: Double,
    currencySymbol: String,
    paidCount: Int,
    totalCount: Int,
    savingsAmount: Double = 0.0,
    isDefaultTemplate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val settledProgress = if (totalExpenses > 0) {
        (paidAmount / totalExpenses).toFloat().coerceIn(0f, 1f)
    } else 0f

    val denom = maxOf(targetBudget, totalExpenses, 1.0)
    val paidLivingRaw = (paidAmount - savingsAmount).coerceAtLeast(0.0)
    val savingsShare by animateFloatAsState(
        targetValue = (savingsAmount / denom).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "savings_share"
    )
    val paidLivingShare by animateFloatAsState(
        targetValue = (paidLivingRaw / denom).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "paid_living_share"
    )
    val unpaidShare by animateFloatAsState(
        targetValue = (unpaidAmount / denom).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "unpaid_share"
    )
    val headroomShare = (1f - (savingsShare + paidLivingShare + unpaidShare)).coerceAtLeast(0f)

    val percentSettled = (settledProgress * 100).toInt()
    val budgetUsedPercent = if (targetBudget > 0) ((totalExpenses / targetBudget) * 100).toInt() else 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("executive_summary_card")
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(ChampagneGold.copy(alpha = 0.65f), Color.Transparent, FintechCyanExpense.copy(alpha = 0.35f))
                ),
                shape = RoundedCornerShape(22.dp)
            ),
        color = NavyPrimary,
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavyPrimary,
                            NavyDark
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BUDGET SUMMARY",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGoldLight,
                                letterSpacing = 1.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isDefaultTemplate) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ChampagneGold.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("default_template_badge")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkAdded,
                                            contentDescription = "Default Template Active",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "DEFAULT TEMPLATE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChampagneGoldLight
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (targetBudget > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySurfaceLight,
                            border = BorderStroke(1.dp, FintechGoldBudget.copy(alpha = 0.4f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Limit: ${CurrencyFormatter.formatCompact(targetBudget, currencySymbol)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGoldLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$budgetUsedPercent% allocated",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = if (budgetUsedPercent > 100) FintechCoralPending else Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Pillar Summary Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricBox(
                        title = "TOTAL",
                        amountText = CurrencyFormatter.format(totalExpenses, currencySymbol),
                        accentColor = FintechGoldBudget,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryMetricBox(
                        title = "PAID",
                        amountText = CurrencyFormatter.format(paidAmount, currencySymbol),
                        accentColor = FintechCyanExpense,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryMetricBox(
                        title = "PENDING",
                        amountText = CurrencyFormatter.format(unpaidAmount, currencySymbol),
                        accentColor = FintechCoralPending,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (savingsAmount > 0.0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FintechEmeraldSavings.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, FintechEmeraldSavings.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dedicated Savings Allocation",
                                style = MaterialTheme.typography.labelMedium,
                                color = FintechEmeraldSavings,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = CurrencyFormatter.format(savingsAmount, currencySymbol),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Multi-segment Animated Allocation Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$percentSettled% Settled ($paidCount of $totalCount items)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "$percentSettled%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(NavySurfaceLight)
                    ) {
                        if (paidLivingShare > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .weight(paidLivingShare)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(FintechCyanExpense, Color(0xFF0284C7))
                                        )
                                    )
                            )
                        }
                        if (savingsShare > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .weight(savingsShare)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(FintechEmeraldSavings, EmeraldPaid)
                                        )
                                    )
                            )
                        }
                        if (unpaidShare > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .weight(unpaidShare)
                                    .fillMaxHeight()
                                    .background(FintechCoralPending)
                            )
                        }
                        if (headroomShare > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .weight(headroomShare)
                                    .fillMaxHeight()
                                    .background(FintechGoldBudget.copy(alpha = 0.22f))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Compact Allocation Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniLegendDot(color = FintechCyanExpense, label = "Paid")
                        MiniLegendDot(color = FintechEmeraldSavings, label = "Savings")
                        MiniLegendDot(color = FintechCoralPending, label = "Pending")
                        MiniLegendDot(color = FintechGoldBudget.copy(alpha = 0.6f), label = "Headroom")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SummaryMetricBox(
    title: String,
    amountText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceLight.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
