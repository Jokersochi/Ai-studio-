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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivePosition
import com.example.data.model.TradeRecordEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NoColor
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.RiskAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YesColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PortfolioSection {
    ALL,
    POSITIONS_ONLY,
    TRADES_ONLY
}

@Composable
fun PortfolioView(
    positions: List<ActivePosition>,
    trades: List<TradeRecordEntity>,
    onClosePosition: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf(PortfolioSection.ALL) }
    var selectedTradeForDetail by remember { mutableStateOf<TradeRecordEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("portfolio_view"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Segmented filter switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSection == PortfolioSection.ALL,
                    onClick = { selectedSection = PortfolioSection.ALL },
                    label = { Text("Обзор (${positions.size + trades.size})", fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkSurface,
                        labelColor = TextMuted,
                        selectedContainerColor = PolyBlue.copy(alpha = 0.25f),
                        selectedLabelColor = NeonCyan
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (selectedSection == PortfolioSection.ALL) PolyBlue else DarkBorder,
                        selectedBorderColor = NeonCyan,
                        enabled = true,
                        selected = selectedSection == PortfolioSection.ALL
                    )
                )

                FilterChip(
                    selected = selectedSection == PortfolioSection.POSITIONS_ONLY,
                    onClick = { selectedSection = PortfolioSection.POSITIONS_ONLY },
                    label = { Text("В рынке (${positions.size})", fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkSurface,
                        labelColor = TextMuted,
                        selectedContainerColor = PolyBlue.copy(alpha = 0.25f),
                        selectedLabelColor = NeonCyan
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (selectedSection == PortfolioSection.POSITIONS_ONLY) PolyBlue else DarkBorder,
                        selectedBorderColor = NeonCyan,
                        enabled = true,
                        selected = selectedSection == PortfolioSection.POSITIONS_ONLY
                    )
                )

                FilterChip(
                    selected = selectedSection == PortfolioSection.TRADES_ONLY,
                    onClick = { selectedSection = PortfolioSection.TRADES_ONLY },
                    label = { Text("История БД (${trades.size})", fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkSurface,
                        labelColor = TextMuted,
                        selectedContainerColor = PolyBlue.copy(alpha = 0.25f),
                        selectedLabelColor = NeonCyan
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (selectedSection == PortfolioSection.TRADES_ONLY) PolyBlue else DarkBorder,
                        selectedBorderColor = NeonCyan,
                        enabled = true,
                        selected = selectedSection == PortfolioSection.TRADES_ONLY
                    )
                )
            }
        }

        // Active Positions Section
        if (selectedSection == PortfolioSection.ALL || selectedSection == PortfolioSection.POSITIONS_ONLY) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = null,
                            tint = PolyBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ОТКРЫТЫЕ ПОЗИЦИИ АГЕНТА",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = "${positions.size} в рынке",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            if (positions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurface)
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Нет активных позиций",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Команды анализируют новые возможности с положительным EV+",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(positions, key = { it.id }) { pos ->
                    ActivePositionCard(position = pos, onClosePosition = { onClosePosition(pos.id) })
                }
            }
        }

        // Trades Room Database Section
        if (selectedSection == PortfolioSection.ALL || selectedSection == PortfolioSection.TRADES_ONLY) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = PolyBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ЖУРНАЛ СДЕЛОК (ROOM DATABASE)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = "${trades.size} исполнено",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            if (trades.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurface)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Сделки появятся по мере работы автономного агента",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(trades, key = { it.id }) { trade ->
                    TradeDatabaseItemRow(
                        trade = trade,
                        onClick = { selectedTradeForDetail = trade }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal dialog for detailed inspection when a trade is tapped
    selectedTradeForDetail?.let { trade ->
        TradeDetailModalDialog(
            trade = trade,
            onDismiss = { selectedTradeForDetail = null }
        )
    }
}

@Composable
fun ActivePositionCard(
    position: ActivePosition,
    onClosePosition: () -> Unit
) {
    val isProfit = position.pnl >= 0
    val outcomeColor = if (position.outcome == "YES") YesColor else NoColor

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("position_card_${position.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(DarkBorder))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Title + Outcome Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = position.marketTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(outcomeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = position.outcome,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = outcomeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Investment, current value, and real-time PnL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "ВХОД / ТЕКУЩАЯ", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${(position.avgEntryPrice * 100).toInt()}¢  ➔  ${(position.currentPrice * 100).toInt()}¢",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                Column {
                    Text(text = "КОНТРАКТЫ", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${position.shares.toInt()} акций",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "НЕЗАФИКС. PNL", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "$%.2f", position.pnl)} (${if (isProfit) "+" else ""}${String.format(Locale.US, "%.1f", position.pnlPercent)}%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfit) ProfitGreen else RiskAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action row: Target exit, stop-loss info and manual exit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Тейк-профит: ${(position.targetExitPrice * 100).toInt()}¢ • Стоп: ${(position.stopLossPrice * 100).toInt()}¢",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Авто-контроль Capital Guard AI включен",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                OutlinedButton(
                    onClick = onClosePosition,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(text = "Закрыть", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun TradeHistoryCard(trade: TradeRecordEntity) {
    val actionColor = when (trade.actionType) {
        "BUY" -> PolyBlue
        "TAKE_PROFIT" -> ProfitGreen
        "RESOLVED_WIN" -> ProfitGreen
        "STOP_LOSS" -> RiskAmber
        else -> TextSecondary
    }

    val actionRussian = when (trade.actionType) {
        "BUY" -> "ПОКУПКА"
        "TAKE_PROFIT" -> "ТЕЙК-ПРОФИТ"
        "RESOLVED_WIN" -> "ВЫИГРЫШ РЫНКА"
        "STOP_LOSS" -> "СТОП-ЛОСС"
        else -> trade.actionType
    }

    val timeFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val formattedDate = timeFormat.format(Date(trade.timestamp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSurface)
            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(actionColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = actionRussian,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = actionColor
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${trade.outcome} • ${(trade.price * 100).toInt()}¢",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }

                if (trade.effectiveProfitLoss != 0.0) {
                    val isProfit = trade.effectiveProfitLoss > 0
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "$%.2f", trade.effectiveProfitLoss)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isProfit) ProfitGreen else RiskAmber
                    )
                } else {
                    Text(
                        text = String.format(Locale.US, "$%.2f", trade.totalAmount),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = trade.displayEventName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = trade.consensusSummary,
                    fontSize = 10.sp,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formattedDate,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
    }
}
