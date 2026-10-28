package com.example.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivePosition
import com.example.data.model.ChallengeState
import com.example.data.model.TradeRecordEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LossRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

/**
 * Summary card for Total Profit/Loss and Bankroll Performance
 */
@Composable
fun TotalProfitLossSummaryCard(
    challengeState: ChallengeState,
    positions: List<ActivePosition>,
    trades: List<TradeRecordEntity>,
    modifier: Modifier = Modifier
) {
    val totalNetProfit = challengeState.netProfit
    val roiPercent = challengeState.roiPercent
    val isProfitable = totalNetProfit >= 0

    // Realized vs Floating PnL
    val realizedPnl = remember(trades) { trades.sumOf { it.pnl } }
    val floatingPnl = remember(positions) { positions.sumOf { it.pnl } }

    val progressRatio = remember(totalNetProfit, challengeState.targetProfit) {
        if (challengeState.targetProfit > 0) {
            (totalNetProfit / challengeState.targetProfit).toFloat().coerceIn(0f, 1f)
        } else 0f
    }
    val remainingToTarget = (challengeState.targetProfit - totalNetProfit).coerceAtLeast(0.0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("total_pnl_summary_card")
            .testTag("bankroll_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    if (isProfitable) ProfitGreen.copy(alpha = 0.65f) else LossRed.copy(alpha = 0.5f),
                    PolyBlue.copy(alpha = 0.5f),
                    NeonCyan.copy(alpha = 0.35f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header: Category Label & Sprint Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isProfitable) ProfitGreen.copy(alpha = 0.18f) else LossRed.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = if (isProfitable) ProfitGreen else LossRed,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ИТОГОВЫЙ PROFIT / LOSS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "3-дневный спринт • капитал $${challengeState.initialCapital.toInt()}",
                            fontSize = 9.sp,
                            color = TextSecondary
                        )
                    }
                }

                // ROI Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isProfitable) ProfitGreen.copy(alpha = 0.16f) else LossRed.copy(alpha = 0.16f)
                        )
                        .border(
                            1.dp,
                            if (isProfitable) ProfitGreen.copy(alpha = 0.4f) else LossRed.copy(alpha = 0.4f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isProfitable) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = if (isProfitable) ProfitGreen else LossRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${if (roiPercent >= 0) "+" else ""}${String.format(Locale.US, "%.1f", roiPercent)}% ROI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfitable) ProfitGreen else LossRed,
                            modifier = Modifier.testTag("total_pnl_percentage")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Hero Number: Total Profit / Loss
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${if (totalNetProfit >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", totalNetProfit)}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isProfitable) ProfitGreen else LossRed,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.testTag("total_pnl_value")
                    )
                    Text(
                        text = "Баланс: ${String.format(Locale.US, "$%.2f", challengeState.totalBalance)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ЦЕЛЬ СПРИНТА",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                    Text(
                        text = "+$500.00",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonCyan
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", progressRatio * 100)}% достигнуто",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4-Stat Breakdown Grid (Realized, Floating, Free Cash, In Positions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricItem(
                    title = "ЗАФИКСИРОВАНО",
                    amount = "${if (realizedPnl >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", realizedPnl)}",
                    accentColor = if (realizedPnl >= 0) ProfitGreen else LossRed,
                    subtitle = "из Room DB",
                    modifier = Modifier.weight(1f)
                )

                SummaryMetricItem(
                    title = "ПЛАВАЮЩИЙ PNL",
                    amount = "${if (floatingPnl >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", floatingPnl)}",
                    accentColor = if (floatingPnl >= 0) ProfitGreen else LossRed,
                    subtitle = "${positions.size} поз. в рынке",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricItem(
                    title = "СВОБОДНЫЙ КЭШ",
                    amount = String.format(Locale.US, "$%.2f", challengeState.cashBalance),
                    accentColor = NeonCyan,
                    subtitle = "доступно",
                    modifier = Modifier.weight(1f)
                )

                SummaryMetricItem(
                    title = "В ПОЗИЦИЯХ",
                    amount = String.format(Locale.US, "$%.2f", challengeState.portfolioValue),
                    accentColor = PolyBlue,
                    subtitle = "капитал",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sprint Target Progress Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = ProfitGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Прогресс до цели +$500",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = if (remainingToTarget <= 0.0) "Цель достигнута! 🏆" else "Осталось: ${String.format(Locale.US, "$%.2f", remainingToTarget)}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingToTarget <= 0.0) ProfitGreen else NeonCyan
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ProfitGreen,
                    trackColor = DarkSurfaceElevated
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricItem(
    title: String,
    amount: String,
    accentColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurfaceElevated)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted,
                letterSpacing = 0.3.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = amount,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                fontSize = 8.sp,
                color = TextMuted
            )
        }
    }
}
