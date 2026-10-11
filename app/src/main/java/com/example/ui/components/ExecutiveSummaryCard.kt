package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
    modifier: Modifier = Modifier
) {
    val progress = if (totalExpenses > 0) {
        (paidAmount / totalExpenses).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600),
        label = "budget_progress"
    )

    val percentInt = (progress * 100).toInt()
    val remainingTillDate = if (targetBudget > 0) targetBudget - paidAmount else 0.0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("executive_summary_card")
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(ChampagneGold.copy(alpha = 0.6f), Color.Transparent, ChampagneGold.copy(alpha = 0.2f))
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BUDGET SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldLight,
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.Bold
                        )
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
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "Budget: ${CurrencyFormatter.formatCompact(targetBudget, currencySymbol)}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGoldLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3 Pillar Summary Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total Expenses
                    SummaryMetricBox(
                        title = "TOTAL",
                        amountText = CurrencyFormatter.format(totalExpenses, currencySymbol),
                        accentColor = ChampagneGoldLight,
                        modifier = Modifier.weight(1f)
                    )

                    // Paid
                    SummaryMetricBox(
                        title = "PAID",
                        amountText = CurrencyFormatter.format(paidAmount, currencySymbol),
                        accentColor = EmeraldPaid,
                        modifier = Modifier.weight(1f)
                    )

                    // Remaining / Unpaid
                    SummaryMetricBox(
                        title = "REMAINING",
                        amountText = CurrencyFormatter.format(unpaidAmount, currencySymbol),
                        accentColor = CrimsonUnpaid,
                        modifier = Modifier.weight(1f)
                    )
                }

                // If target budget is set, display Remaining Till Date metric
                if (targetBudget > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavySurfaceLight.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Remaining Till Date (Disposable Balance)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = CurrencyFormatter.format(remainingTillDate, currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (remainingTillDate >= 0) EmeraldPaid else CrimsonUnpaid
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Progress Bar & Percentage
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$percentInt% Fulfilled ($paidCount of $totalCount items settled)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Text(
                            text = "$percentInt%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EmeraldPaid,
                        trackColor = NavySurfaceLight
                    )
                }
            }
        }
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
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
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
