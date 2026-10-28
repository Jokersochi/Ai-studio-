package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivePosition
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LossRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NoColor
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YesColor
import java.util.Locale

enum class PositionFilter(val label: String) {
    ALL("Все"),
    YES("YES"),
    NO("NO"),
    IN_PROFIT("В плюсе")
}

/**
 * Section container for Active Market Positions
 */
@Composable
fun ActivePositionsSection(
    positions: List<ActivePosition>,
    onClosePosition: (String) -> Unit,
    onTriggerManualCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(PositionFilter.ALL) }

    val filteredPositions = remember(positions, selectedFilter) {
        when (selectedFilter) {
            PositionFilter.ALL -> positions
            PositionFilter.YES -> positions.filter { it.outcome.equals("YES", ignoreCase = true) }
            PositionFilter.NO -> positions.filter { it.outcome.equals("NO", ignoreCase = true) }
            PositionFilter.IN_PROFIT -> positions.filter { it.pnl > 0 }
        }
    }

    val totalFloatingPnl = remember(positions) { positions.sumOf { it.pnl } }
    val totalInvested = remember(positions) { positions.sumOf { it.investedAmount } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_positions_list_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PolyBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "АКТИВНЫЕ РЫНОЧНЫЕ ПОЗИЦИИ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Инвестировано: ${String.format(Locale.US, "$%.2f", totalInvested)}",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }
            }

            // Status Badge with Live Count & Floating PnL
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (totalFloatingPnl >= 0) ProfitGreen.copy(alpha = 0.15f) else LossRed.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${positions.size} в рынке • ${if (totalFloatingPnl >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", totalFloatingPnl)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totalFloatingPnl >= 0) ProfitGreen else LossRed
                    )
                }
            }
        }

        // Filter chips when positions are available
        if (positions.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PositionFilter.values().forEach { filter ->
                    val isSelected = selectedFilter == filter
                    val filterCount = when (filter) {
                        PositionFilter.ALL -> positions.size
                        PositionFilter.YES -> positions.count { it.outcome.equals("YES", ignoreCase = true) }
                        PositionFilter.NO -> positions.count { it.outcome.equals("NO", ignoreCase = true) }
                        PositionFilter.IN_PROFIT -> positions.count { it.pnl > 0 }
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = "${filter.label} ($filterCount)",
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DarkSurface,
                            labelColor = TextMuted,
                            selectedContainerColor = PolyBlue.copy(alpha = 0.25f),
                            selectedLabelColor = NeonCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) PolyBlue else DarkBorder,
                            selectedBorderColor = NeonCyan,
                            enabled = true,
                            selected = isSelected
                        ),
                        modifier = Modifier.testTag("position_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // List Display or Empty State
        if (positions.isEmpty()) {
            EmptyPositionsCard(
                onTriggerManualCycle = onTriggerManualCycle,
                modifier = Modifier.testTag("empty_positions_card")
            )
        } else if (filteredPositions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет позиций, соответствующих выбранному фильтру",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("active_positions_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredPositions.forEach { position ->
                    ActiveMarketPositionCard(
                        position = position,
                        onClosePosition = { onClosePosition(position.id) }
                    )
                }
            }
        }
    }
}

/**
 * Individual active market position card with entry/current pricing, TP/SL corridor, and close action
 */
@Composable
fun ActiveMarketPositionCard(
    position: ActivePosition,
    onClosePosition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProfit = position.pnl >= 0
    val entryCents = (position.avgEntryPrice * 100).toInt()
    val currentCents = (position.currentPrice * 100).toInt()
    val priceDiffCents = currentCents - entryCents
    val isYes = position.outcome.equals("YES", ignoreCase = true)

    // TP/SL progress calculation (position between SL and TP)
    val slPrice = position.stopLossPrice
    val tpPrice = position.targetExitPrice
    val corridorProgress = remember(position.currentPrice, slPrice, tpPrice) {
        if (tpPrice > slPrice) {
            ((position.currentPrice - slPrice) / (tpPrice - slPrice)).toFloat().coerceIn(0f, 1f)
        } else 0.5f
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("position_card_${position.id}")
            .testTag("active_position_card_${position.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    if (isProfit) ProfitGreen.copy(alpha = 0.45f) else LossRed.copy(alpha = 0.35f),
                    DarkBorder
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Market Title and Contract Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = position.marketTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isYes) YesColor else NoColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = position.outcome.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pricing & Capital Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceElevated)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Entry & Current Price
                Column {
                    Text(
                        text = "ЦЕНА КОНТРАКТА",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${entryCents}¢ → ${currentCents}¢",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "(${if (priceDiffCents >= 0) "+" else ""}${priceDiffCents}¢)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (priceDiffCents >= 0) ProfitGreen else LossRed
                        )
                    }
                    Text(
                        text = "${position.shares.toInt()} акций • \$${String.format(Locale.US, "%.2f", position.investedAmount)}",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }

                // Floating PnL
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ПЛАВАЮЩИЙ PNL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isProfit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (isProfit) ProfitGreen else LossRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "$%.2f", position.pnl)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isProfit) ProfitGreen else LossRed
                        )
                    }
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "%.1f", position.pnlPercent)}% ROI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfit) ProfitGreen else LossRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // TP / SL Safety Corridor Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Стоп-лосс: ${(slPrice * 100).toInt()}¢",
                        fontSize = 9.sp,
                        color = LossRed,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Текущая: ${currentCents}¢",
                        fontSize = 9.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Тейк-профит: ${(tpPrice * 100).toInt()}¢",
                        fontSize = 9.sp,
                        color = ProfitGreen,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { corridorProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isProfit) ProfitGreen else RiskAmber,
                    trackColor = DarkSurfaceElevated
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Current Value & Close Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ТЕКУЩАЯ СТОИМОСТЬ",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = String.format(Locale.US, "$%.2f", position.currentValue),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = onClosePosition,
                    modifier = Modifier
                        .testTag("close_position_btn_${position.id}")
                        .height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LossRed.copy(alpha = 0.08f),
                        contentColor = LossRed
                    ),
                    border = ButtonDefaults.outlinedButtonBorder().copy(
                        brush = Brush.horizontalGradient(listOf(LossRed.copy(alpha = 0.6f), LossRed.copy(alpha = 0.2f)))
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Закрыть позицию",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// Color import fallback
private val RiskAmber = Color(0xFFF59E0B)
