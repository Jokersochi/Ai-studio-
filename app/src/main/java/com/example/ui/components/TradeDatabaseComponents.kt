package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TradeRecordEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCanvas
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

enum class TradeFilter(val label: String) {
    ALL("Все"),
    BUY("В рынке (BUY)"),
    PROFIT("Тейк-профит (+TP)"),
    STOP_LOSS("Стоп-лосс (SL)")
}

/**
 * Composable UI component that displays a list of trades from the database,
 * showing current entry prices, status, KPI summary, and filtering capabilities using LazyColumn.
 */
@Composable
fun TradeDatabaseListView(
    trades: List<TradeRecordEntity>,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    var selectedFilter by remember { mutableStateOf(TradeFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedTrade by remember { mutableStateOf<TradeRecordEntity?>(null) }

    // Filter trades according to filter chip and search query
    val filteredTrades = remember(trades, selectedFilter, searchQuery) {
        trades.filter { trade ->
            val matchesFilter = when (selectedFilter) {
                TradeFilter.ALL -> true
                TradeFilter.BUY -> trade.actionType == "BUY"
                TradeFilter.PROFIT -> trade.actionType == "TAKE_PROFIT" || trade.actionType == "RESOLVED_WIN"
                TradeFilter.STOP_LOSS -> trade.actionType == "STOP_LOSS"
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                trade.marketTitle.contains(searchQuery, ignoreCase = true) ||
                        trade.outcome.contains(searchQuery, ignoreCase = true) ||
                        trade.consensusSummary.contains(searchQuery, ignoreCase = true)
            }
            matchesFilter && matchesSearch
        }
    }

    // Performance calculations
    val totalRealizedPnl = trades.sumOf { it.pnl }
    val totalVolume = trades.sumOf { it.totalAmount }
    val closedTrades = trades.filter { it.actionType != "BUY" }
    val winTrades = closedTrades.filter { it.pnl > 0 }
    val winRatePercent = if (closedTrades.isNotEmpty()) {
        (winTrades.size.toDouble() / closedTrades.size.toDouble() * 100).toInt()
    } else 0

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .testTag("trade_database_list_view"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Header summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PolyBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ROOM DATABASE • ИСТОРИЯ СДЕЛОК",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "${trades.size} записей в БД",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeonCyan
                )
            }
        }

        // Performance Metrics Strip
        if (trades.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // PnL KPI
                    Column {
                        Text(text = "ЗАФИКС. PNL", fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        val isPositive = totalRealizedPnl >= 0
                        Text(
                            text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "$%.2f", totalRealizedPnl)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPositive) ProfitGreen else RiskAmber
                        )
                    }

                    // Win Rate KPI
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "ВИНРЕЙТ", fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (closedTrades.isNotEmpty()) "$winRatePercent%" else "—",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (winRatePercent >= 50) ProfitGreen else TextSecondary
                        )
                    }

                    // Total Volume KPI
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "ОБОРОТ СДЕЛОК", fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format(Locale.US, "$%.2f", totalVolume),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Search Bar & Filter Chips
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trade_search_field"),
                        placeholder = { Text("Поиск сделки по названию...", fontSize = 12.sp, color = TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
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
                            focusedContainerColor = DarkSurfaceElevated,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = PolyBlue,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filter Chips Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TradeFilter.values().forEach { filter ->
                            val isSelected = selectedFilter == filter
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = filter },
                                label = {
                                    Text(
                                        text = filter.label,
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
                                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (filteredTrades.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (trades.isEmpty()) "База данных сделок пуста" else "Ничего не найдено по фильтрам",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (trades.isEmpty())
                                "Сделки и ордеры будут сохраняться в Room автоматически"
                            else
                                "Попробуйте изменить запрос поиска или выбрать категорию 'Все'",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(filteredTrades, key = { it.id }) { trade ->
                TradeDatabaseItemRow(
                    trade = trade,
                    onClick = { inspectedTrade = trade }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Detailed Inspection Dialog
    inspectedTrade?.let { trade ->
        TradeDetailModalDialog(
            trade = trade,
            onDismiss = { inspectedTrade = null }
        )
    }
}

/**
 * Individual Trade card displaying entry price, status, outcome, and financial result.
 */
@Composable
fun TradeDatabaseItemRow(
    trade: TradeRecordEntity,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isBuy = trade.actionType == "BUY"
    val isProfit = trade.actionType == "TAKE_PROFIT" || trade.actionType == "RESOLVED_WIN"
    val isStopLoss = trade.actionType == "STOP_LOSS"

    val statusColor = when {
        isBuy -> NeonCyan
        isProfit -> ProfitGreen
        isStopLoss -> RiskAmber
        else -> TextSecondary
    }

    val statusLabel = when (trade.actionType) {
        "BUY" -> "ОТКРЫТА (ПОКУПКА)"
        "TAKE_PROFIT" -> "ТЕЙК-ПРОФИТ"
        "STOP_LOSS" -> "СТОП-ЛОСС"
        "RESOLVED_WIN" -> "ИСХОД ВЫИГРАЛ"
        else -> trade.actionType
    }

    val actionBadgeColor = when {
        isBuy -> PolyBlue
        isProfit -> ProfitGreen
        else -> RiskAmber
    }

    val outcomeColor = if (trade.outcome.uppercase() == "YES") YesColor else NoColor
    val timeFormat = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault())
    val formattedDate = timeFormat.format(Date(trade.timestamp))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .testTag("trade_item_${trade.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top row: Action Type Badge, Outcome Pill, Status Label & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Action Type Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(actionBadgeColor.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = trade.actionType,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = actionBadgeColor
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Outcome Badge (YES/NO)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(outcomeColor.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = trade.outcome,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = outcomeColor
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Status Indicator
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("outcome_status_${trade.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val statusIcon = when {
                                isBuy -> Icons.Default.HourglassTop
                                isProfit -> Icons.Default.CheckCircle
                                else -> Icons.AutoMirrored.Filled.TrendingDown
                            }
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = statusLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                }

                Text(
                    text = formattedDate,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Market title
            Text(
                text = trade.marketTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Prices Grid: Entry / Execution Price, Status / Value, PnL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceElevated)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price (Current Entry or Exit Execution Price)
                Column {
                    Text(
                        text = if (isBuy) "ЦЕНА ВХОДА" else "ЦЕНА ИСПОЛНЕНИЯ",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${(trade.effectiveEntryPrice * 100).toInt()}¢ (${String.format(Locale.US, "$%.2f", trade.effectiveEntryPrice)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.testTag("entry_price_${trade.id}")
                    )
                }

                // Volume / Shares
                Column {
                    Text(
                        text = if (!isBuy) "ЦЕНА ВЫХОДА" else "ОБЪЕМ СДЕЛКИ",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (!isBuy) {
                        Text(
                            text = "${(trade.effectiveExitPrice * 100).toInt()}¢ (${String.format(Locale.US, "$%.2f", trade.effectiveExitPrice)})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (trade.pnl > 0) ProfitGreen else LossRed,
                            modifier = Modifier.testTag("exit_price_${trade.id}")
                        )
                    } else {
                        Text(
                            text = "${trade.shares.toInt()} акций • $${String.format(Locale.US, "%.2f", trade.totalAmount)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                // Financial Impact / Realized PnL / Status
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (trade.pnl != 0.0) "ФИН. РЕЗУЛЬТАТ (PNL)" else "СТАТУС",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (trade.pnl != 0.0) {
                        val pnlWin = trade.pnl > 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (pnlWin) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (pnlWin) ProfitGreen else RiskAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${if (pnlWin) "+" else ""}${String.format(Locale.US, "$%.2f", trade.pnl)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (pnlWin) ProfitGreen else RiskAmber,
                                modifier = Modifier.testTag("trade_pnl_${trade.id}")
                            )
                        }
                    } else {
                        Text(
                            text = "В РЫНКЕ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            modifier = Modifier.testTag("trade_pnl_${trade.id}")
                        )
                    }
                }
            }

            // Consensus and Agent Decision Reasoning
            if (trade.consensusSummary.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "🧠 ",
                        fontSize = 10.sp
                    )
                    Text(
                        text = trade.consensusSummary,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

/**
 * Detailed modal dialog for deep-dive inspection of a trade record from the Room database.
 */
@Composable
fun TradeDetailModalDialog(
    trade: TradeRecordEntity,
    onDismiss: () -> Unit
) {
    val isBuy = trade.actionType == "BUY"
    val isWin = trade.pnl > 0
    val timeFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss", Locale.getDefault())
    val formattedDate = timeFormat.format(Date(trade.timestamp))
    val outcomeColor = if (trade.outcome.uppercase() == "YES") YesColor else NoColor

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface,
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Dialog Title & Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ДЕТАЛИЗАЦИЯ СДЕЛКИ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonCyan,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(outcomeColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ИСХОД: ${trade.outcome}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = outcomeColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Market Question
                Text(
                    text = trade.marketTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Время исполнения: $formattedDate",
                    fontSize = 10.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Financial Breakdown Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Тип операции:", fontSize = 11.sp, color = TextMuted)
                        Text(text = trade.actionType, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Цена входа (Entry):", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = "${(trade.effectiveEntryPrice * 100).toInt()}¢ (${String.format(Locale.US, "$%.3f", trade.effectiveEntryPrice)})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    if (trade.effectiveExitPrice > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Цена выхода (Exit):", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = "${(trade.effectiveExitPrice * 100).toInt()}¢ (${String.format(Locale.US, "$%.3f", trade.effectiveExitPrice)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (trade.effectiveProfitLoss > 0) ProfitGreen else LossRed
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Количество контрактов:", fontSize = 11.sp, color = TextMuted)
                        Text(text = "${trade.shares.toInt()} акций", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Сумма сделки:", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = String.format(Locale.US, "$%.2f", trade.totalAmount),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    if (trade.exitTimestamp != null) {
                        val exitDateStr = timeFormat.format(Date(trade.exitTimestamp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Время выхода:", fontSize = 11.sp, color = TextMuted)
                            Text(text = exitDateStr, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Результат (Profit/Loss):", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = if (trade.effectiveProfitLoss != 0.0) {
                                "${if (trade.effectiveProfitLoss > 0) "+" else ""}${String.format(Locale.US, "$%.2f", trade.effectiveProfitLoss)} (${trade.effectiveOutcomeStatus})"
                            } else {
                                "OPEN (В рынке)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (trade.effectiveProfitLoss > 0) ProfitGreen else if (trade.effectiveProfitLoss < 0) RiskAmber else NeonCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Autonomous Deliberation & Reasoning
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = PolyBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ОБОСНОВАНИЕ АВТОНОМНОГО АГЕНТА",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCanvas)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (trade.consensusSummary.isNotEmpty())
                            trade.consensusSummary
                        else
                            "Консенсус субагентов Scout, Quant, Risk Guard и Oracle подтвердил положительное математическое ожидание (+EV).",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PolyBlue)
                ) {
                    Text("Закрыть", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
