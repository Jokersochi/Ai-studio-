package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TradeRecordEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LossRed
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

/**
 * Filter options for completed trade history
 */
enum class CompletedTradeFilter(val label: String) {
    ALL("Все записи"),
    COMPLETED("Завершенные"),
    WINS("Победы (Win)"),
    LOSSES("Убытки (Loss)"),
    TAKE_PROFIT("Take Profit"),
    STOP_LOSS("Stop Loss")
}

/**
 * Secondary tabs on the main dashboard for toggling views
 */
enum class DashboardSecondaryTab(val title: String) {
    ALL("Обзор (Все)"),
    ACTIVE("Активные позиции"),
    COMPLETED("Завершенные сделки")
}

/**
 * Header and Filter controls for the Completed Trades Section
 */
@Composable
fun CompletedTradesHistoricalHeader(
    trades: List<TradeRecordEntity>,
    completedTrades: List<TradeRecordEntity>,
    selectedFilter: CompletedTradeFilter,
    onFilterSelected: (CompletedTradeFilter) -> Unit,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Historical Performance KPIs
    val totalRealizedPnl = remember(completedTrades) { completedTrades.sumOf { it.pnl } }
    val winTradesCount = remember(completedTrades) { completedTrades.count { it.pnl > 0 } }
    val lossTradesCount = remember(completedTrades) { completedTrades.count { it.pnl < 0 } }
    val winRatePercent = remember(completedTrades, winTradesCount) {
        if (completedTrades.isNotEmpty()) {
            (winTradesCount.toDouble() / completedTrades.size.toDouble() * 100).toInt()
        } else 0
    }
    val totalVolume = remember(completedTrades) { completedTrades.sumOf { it.totalAmount } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("completed_trades_header_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header (preserving testTag for existing tests)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("room_trade_history_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonCyan.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ИСТОРИЯ ЗАВЕРШЕННЫХ СДЕЛОК",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Фиксация прибыли, стоп-лоссы и экспирации из Room DB",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${completedTrades.size} закрыто",
                    fontSize = 11.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Performance KPI Summary Strip for Completed Trades
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("completed_trades_kpi_strip"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(
                    listOf(
                        if (totalRealizedPnl >= 0) ProfitGreen.copy(alpha = 0.4f) else LossRed.copy(alpha = 0.4f),
                        PolyBlue.copy(alpha = 0.3f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Realized Net PnL
                Column {
                    Text(
                        text = "ЗАФИКСИРОВАННЫЙ PNL",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (totalRealizedPnl >= 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (totalRealizedPnl >= 0) ProfitGreen else LossRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${if (totalRealizedPnl >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", totalRealizedPnl)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (totalRealizedPnl >= 0) ProfitGreen else LossRed
                        )
                    }
                }

                // Win Rate %
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "WIN RATE",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = ProfitGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$winRatePercent%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (winRatePercent >= 50) ProfitGreen else RiskAmber
                        )
                    }
                    Text(
                        text = "$winTradesCount W / $lossTradesCount L",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }

                // Completed Volume
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ВЫРУЧКА / ОБОРОТ",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format(Locale.US, "$%.2f", totalVolume),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${completedTrades.size} сделок",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }
            }
        }

        // Search and Filter Bar
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("completed_trades_search_input"),
                placeholder = { Text("Поиск в истории по названию или тезису...", fontSize = 11.sp, color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Поиск",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Очистить",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompletedTradeFilter.values().forEach { filter ->
                    val isSelected = selectedFilter == filter
                    val filterCount = when (filter) {
                        CompletedTradeFilter.ALL -> trades.size
                        CompletedTradeFilter.COMPLETED -> completedTrades.size
                        CompletedTradeFilter.WINS -> winTradesCount
                        CompletedTradeFilter.LOSSES -> lossTradesCount
                        CompletedTradeFilter.TAKE_PROFIT -> completedTrades.count { it.actionType == "TAKE_PROFIT" || it.actionType == "RESOLVED_WIN" }
                        CompletedTradeFilter.STOP_LOSS -> completedTrades.count { it.actionType == "STOP_LOSS" }
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterSelected(filter) },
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
                            selectedContainerColor = PolyBlue.copy(alpha = 0.3f),
                            selectedLabelColor = NeonCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) PolyBlue else DarkBorder,
                            selectedBorderColor = NeonCyan,
                            enabled = true,
                            selected = isSelected
                        ),
                        modifier = Modifier.testTag("completed_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }
    }
}

/**
 * Historical Section of Completed Trades for the Dashboard (standalone Composable)
 */
@Composable
fun CompletedTradesHistoricalSection(
    trades: List<TradeRecordEntity>,
    onTradeClick: (TradeRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(CompletedTradeFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val completedTrades = remember(trades) {
        trades.filter { it.actionType != "BUY" }
    }

    val filteredTrades = remember(trades, completedTrades, selectedFilter, searchQuery) {
        trades.filter { trade ->
            val matchesFilter = when (selectedFilter) {
                CompletedTradeFilter.ALL -> true
                CompletedTradeFilter.COMPLETED -> trade.actionType != "BUY"
                CompletedTradeFilter.WINS -> trade.pnl > 0 || trade.effectiveOutcomeStatus == "WIN"
                CompletedTradeFilter.LOSSES -> trade.pnl < 0 || trade.effectiveOutcomeStatus == "LOSS"
                CompletedTradeFilter.TAKE_PROFIT -> trade.actionType == "TAKE_PROFIT" || trade.actionType == "RESOLVED_WIN"
                CompletedTradeFilter.STOP_LOSS -> trade.actionType == "STOP_LOSS"
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                trade.marketTitle.contains(searchQuery, ignoreCase = true) ||
                        trade.consensusSummary.contains(searchQuery, ignoreCase = true) ||
                        trade.outcome.contains(searchQuery, ignoreCase = true)
            }
            matchesFilter && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("completed_trades_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompletedTradesHistoricalHeader(
            trades = trades,
            completedTrades = completedTrades,
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it },
            searchQuery = searchQuery,
            onSearchQueryChanged = { searchQuery = it }
        )

        // List Display or Empty State
        if (completedTrades.isEmpty()) {
            EmptyCompletedTradesCard(modifier = Modifier.testTag("empty_completed_trades_card"))
        } else if (filteredTrades.isEmpty()) {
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
                    text = "Нет завершенных сделок, удовлетворяющих критериям поиска",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("completed_trades_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredTrades.forEach { trade ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trade_item_${trade.id}")
                    ) {
                        HistoricalCompletedTradeCard(
                            trade = trade,
                            onClick = { onTradeClick(trade) },
                            modifier = Modifier.testTag("completed_trade_card_${trade.id}")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Detailed card for an individual completed trade displaying:
 * - Market Title & Outcome Bet (YES/NO)
 * - Outcome Status badge (WIN/LOSS/CLOSED)
 * - Entry Price ($XX.XX / XX¢)
 * - Exit Price ($XX.XX / XX¢)
 * - Price Delta & Spread
 * - Realized Profit/Loss with ROI
 * - Executed Volume & Shares
 * - Timestamp & AI Deliberation summary
 */
@Composable
fun HistoricalCompletedTradeCard(
    trade: TradeRecordEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBuy = trade.actionType == "BUY"
    val isWin = !isBuy && (trade.pnl > 0 || trade.effectiveOutcomeStatus == "WIN")
    val isLoss = !isBuy && (trade.pnl < 0 || trade.effectiveOutcomeStatus == "LOSS")

    val entryPrice = trade.effectiveEntryPrice
    val exitPrice = trade.effectiveExitPrice
    val entryCents = (entryPrice * 100).toInt()
    val exitCents = (exitPrice * 100).toInt()
    val priceDeltaCents = exitCents - entryCents
    val priceDeltaPercent = if (entryPrice > 0) ((exitPrice - entryPrice) / entryPrice) * 100.0 else 0.0

    val outcomeColor = if (trade.outcome.equals("YES", ignoreCase = true)) YesColor else NoColor
    val timeFormat = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault())
    val formattedDate = timeFormat.format(Date(trade.timestamp))

    val statusBadgeColor = when {
        isBuy -> NeonCyan
        isWin -> ProfitGreen
        isLoss -> LossRed
        else -> RiskAmber
    }

    val statusBadgeText = when {
        isBuy -> "ОТКРЫТА (OPEN)"
        trade.effectiveOutcomeStatus == "WIN" -> "ВЫИГРЫШ (WIN)"
        trade.effectiveOutcomeStatus == "LOSS" -> "УБЫТОК (LOSS)"
        trade.effectiveOutcomeStatus == "CLOSED" -> "ЗАКРЫТО (CLOSED)"
        trade.actionType == "TAKE_PROFIT" -> "ТЕЙК-ПРОФИТ"
        trade.actionType == "RESOLVED_WIN" -> "ЭКСПИРАЦИЯ 100¢"
        trade.actionType == "STOP_LOSS" -> "СТОП-ЛОСС"
        else -> trade.effectiveOutcomeStatus
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .semantics(mergeDescendants = false) { }
            .testTag("completed_trade_card_${trade.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    if (isBuy) PolyBlue.copy(alpha = 0.4f) else if (isWin) ProfitGreen.copy(alpha = 0.45f) else LossRed.copy(alpha = 0.4f),
                    DarkBorder
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            // Header Row: Outcome Pill, Status Badge & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Contract Outcome Pill (YES / NO)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(outcomeColor.copy(alpha = 0.18f))
                            .border(1.dp, outcomeColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = trade.outcome.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = outcomeColor
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Outcome Status Badge (WIN / LOSS / CLOSED / OPEN)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusBadgeColor.copy(alpha = 0.18f))
                            .border(1.dp, statusBadgeColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .testTag("outcome_status_badge_${trade.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isBuy) Icons.Default.Shield else if (isWin) Icons.Default.CheckCircle else if (isLoss) Icons.Default.Close else Icons.Default.Shield,
                                contentDescription = null,
                                tint = statusBadgeColor,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = statusBadgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusBadgeColor,
                                modifier = Modifier.testTag("outcome_status_${trade.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Action Type Pill (TAKE_PROFIT, STOP_LOSS, RESOLVED_WIN, BUY)
                    Text(
                        text = trade.actionType,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted
                    )
                }

                Text(
                    text = formattedDate,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Market Title
            Text(
                text = trade.marketTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Critical Spec: Entry Price, Exit Price, and Price Trajectory
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceElevated)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Entry Price Column
                    Column {
                        Text(
                            text = "ЦЕНА ВХОДА (ENTRY)",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${entryCents}¢ ($${String.format(Locale.US, "%.2f", entryPrice)})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.testTag("entry_price_${trade.id}")
                        )
                    }

                    // Spread Delta / Trajectory
                    if (isBuy) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonCyan.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "АКТИВНАЯ ПОЗИЦИЯ",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (isWin) ProfitGreen else LossRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isWin) ProfitGreen.copy(alpha = 0.15f) else LossRed.copy(alpha = 0.15f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${if (priceDeltaCents >= 0) "+" else ""}${priceDeltaCents}¢ (${if (priceDeltaPercent >= 0) "+" else ""}${String.format(Locale.US, "%.1f", priceDeltaPercent)}%)",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWin) ProfitGreen else LossRed
                                )
                            }
                        }
                    }

                    // Exit Price Column
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isBuy) "ТЕКУЩИЙ СТАТУС" else "ЦЕНА ВЫХОДА (EXIT)",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBuy) "В РЫНКЕ" else "${exitCents}¢ ($${String.format(Locale.US, "%.2f", exitPrice)})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBuy) NeonCyan else if (isWin) ProfitGreen else LossRed,
                            modifier = Modifier.testTag("exit_price_${trade.id}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Volume & Realized Financial Outcome (PnL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ОБЪЕМ СДЕЛКИ",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${trade.shares.toInt()} акций • \$${String.format(Locale.US, "%.2f", trade.totalAmount)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isBuy) "ТЕКУЩИЙ PNL" else "ИТОГОВЫЙ PNL",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isBuy) {
                            Icon(
                                imageVector = if (isWin) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (isWin) ProfitGreen else LossRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                        }
                        Text(
                            text = if (isBuy) "0.00" else "${if (trade.pnl >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", trade.pnl)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isBuy) NeonCyan else if (isWin) ProfitGreen else LossRed,
                            modifier = Modifier.testTag("trade_pnl_${trade.id}")
                        )
                    }
                }
            }

            // AI Consensus and Deliberation Summary
            if (trade.consensusSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkSurfaceElevated.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = trade.consensusSummary,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        lineHeight = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Placeholder when no completed trades have been archived yet
 */
@Composable
fun EmptyCompletedTradesCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PolyBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "История завершенных сделок пока пуста",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Когда агент зафиксирует прибыль (Take-Profit), сработает стоп-лосс или завершится исход рынка, сделки с ценами входа/выхода автоматически сохранятся здесь в Room DB.",
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
