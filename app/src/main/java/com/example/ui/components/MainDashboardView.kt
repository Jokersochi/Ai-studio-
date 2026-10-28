package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivePosition
import com.example.data.model.ChallengeState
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
import java.util.Locale

@Composable
fun MainDashboardView(
    challengeState: ChallengeState,
    positions: List<ActivePosition>,
    trades: List<TradeRecordEntity>,
    onClosePosition: (String) -> Unit,
    onToggleAutonomous: (Boolean) -> Unit,
    onTriggerManualCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedTrade by remember { mutableStateOf<TradeRecordEntity?>(null) }
    var selectedDashboardTab by remember { mutableStateOf(DashboardSecondaryTab.ALL) }
    var selectedCompletedFilter by remember { mutableStateOf(CompletedTradeFilter.ALL) }
    var completedSearchQuery by remember { mutableStateOf("") }

    val completedTrades = remember(trades) {
        trades.filter { it.actionType != "BUY" }
    }

    val filteredCompletedTrades = remember(trades, completedTrades, selectedCompletedFilter, completedSearchQuery) {
        trades.filter { trade ->
            val matchesFilter = when (selectedCompletedFilter) {
                CompletedTradeFilter.ALL -> true
                CompletedTradeFilter.COMPLETED -> trade.actionType != "BUY"
                CompletedTradeFilter.WINS -> trade.pnl > 0 || trade.effectiveOutcomeStatus == "WIN"
                CompletedTradeFilter.LOSSES -> trade.pnl < 0 || trade.effectiveOutcomeStatus == "LOSS"
                CompletedTradeFilter.TAKE_PROFIT -> trade.actionType == "TAKE_PROFIT" || trade.actionType == "RESOLVED_WIN"
                CompletedTradeFilter.STOP_LOSS -> trade.actionType == "STOP_LOSS"
            }
            val matchesSearch = if (completedSearchQuery.isBlank()) true else {
                trade.marketTitle.contains(completedSearchQuery, ignoreCase = true) ||
                        trade.consensusSummary.contains(completedSearchQuery, ignoreCase = true) ||
                        trade.outcome.contains(completedSearchQuery, ignoreCase = true)
            }
            matchesFilter && matchesSearch
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("main_dashboard_scroll"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Quick Controls & Autonomous Status
            item {
                DashboardControlsRow(
                    challengeState = challengeState,
                    onToggleAutonomous = onToggleAutonomous,
                    onTriggerManualCycle = onTriggerManualCycle
                )
            }

            // 1. Hero Summary Card for Total Profit/Loss and Capital Performance
            item {
                TotalProfitLossSummaryCard(
                    challengeState = challengeState,
                    positions = positions,
                    trades = trades
                )
            }

            // 2. Secondary Tab Bar: Toggle between All, Active Positions, or Completed Trades
            item {
                val completedCount = remember(trades) { trades.count { it.actionType != "BUY" } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                        .testTag("dashboard_secondary_tab_bar"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DashboardSecondaryTab.values().forEach { tab ->
                        val isSelected = selectedDashboardTab == tab
                        val tabCount = when (tab) {
                            DashboardSecondaryTab.ALL -> positions.size + completedCount
                            DashboardSecondaryTab.ACTIVE -> positions.size
                            DashboardSecondaryTab.COMPLETED -> completedCount
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) PolyBlue.copy(alpha = 0.28f) else Color.Transparent
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) NeonCyan.copy(alpha = 0.7f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedDashboardTab = tab }
                                .padding(vertical = 8.dp)
                                .testTag("tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when (tab) {
                                        DashboardSecondaryTab.ALL -> "Все"
                                        DashboardSecondaryTab.ACTIVE -> "Активные"
                                        DashboardSecondaryTab.COMPLETED -> "Завершенные"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) NeonCyan else TextMuted
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "$tabCount",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) NeonCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Dedicated List View for Active Market Positions (Visible in ALL or ACTIVE tab)
            if (selectedDashboardTab == DashboardSecondaryTab.ALL || selectedDashboardTab == DashboardSecondaryTab.ACTIVE) {
                item {
                    ActivePositionsSection(
                        positions = positions,
                        onClosePosition = onClosePosition,
                        onTriggerManualCycle = onTriggerManualCycle
                    )
                }
            }

            // 4. Historical List of Completed Trades with Entry/Exit Price & Outcome Status (Visible in ALL or COMPLETED tab)
            if (selectedDashboardTab == DashboardSecondaryTab.ALL || selectedDashboardTab == DashboardSecondaryTab.COMPLETED) {
                item {
                    CompletedTradesHistoricalHeader(
                        trades = trades,
                        completedTrades = completedTrades,
                        selectedFilter = selectedCompletedFilter,
                        onFilterSelected = { selectedCompletedFilter = it },
                        searchQuery = completedSearchQuery,
                        onSearchQueryChanged = { completedSearchQuery = it }
                    )
                }

                if (filteredCompletedTrades.isEmpty()) {
                    item {
                        EmptyCompletedTradesCard(modifier = Modifier.testTag("empty_completed_trades_card"))
                    }
                } else {
                    items(filteredCompletedTrades, key = { "dashboard_trade_${it.id}" }) { trade ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("trade_item_${trade.id}")
                        ) {
                            HistoricalCompletedTradeCard(
                                trade = trade,
                                onClick = { inspectedTrade = trade },
                                modifier = Modifier.testTag("completed_trade_card_${trade.id}")
                            )
                        }
                    }
                }
            }
        }

        // Detailed Audit Inspection Dialog
        inspectedTrade?.let { trade ->
            TradeDetailModalDialog(
                trade = trade,
                onDismiss = { inspectedTrade = null }
            )
        }
    }
}

@Composable
fun DashboardControlsRow(
    challengeState: ChallengeState,
    onToggleAutonomous: (Boolean) -> Unit,
    onTriggerManualCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Autonomous Agent Toggle Button
        Button(
            onClick = { onToggleAutonomous(!challengeState.isAutonomousRunning) },
            modifier = Modifier
                .weight(1.3f)
                .testTag("toggle_autonomous_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (challengeState.isAutonomousRunning) ProfitGreen.copy(alpha = 0.18f) else RiskAmber.copy(alpha = 0.18f)
            ),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder().copy(
                brush = Brush.horizontalGradient(
                    listOf(
                        if (challengeState.isAutonomousRunning) ProfitGreen else RiskAmber,
                        PolyBlue
                    )
                )
            )
        ) {
            Icon(
                imageVector = if (challengeState.isAutonomousRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (challengeState.isAutonomousRunning) ProfitGreen else RiskAmber,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (challengeState.isAutonomousRunning) "Автономно: ВКЛ" else "Автономно: ПАУЗА",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (challengeState.isAutonomousRunning) ProfitGreen else RiskAmber
            )
        }

        // Trigger single analysis cycle button
        OutlinedButton(
            onClick = onTriggerManualCycle,
            modifier = Modifier
                .weight(1f)
                .testTag("manual_cycle_btn"),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = DarkSurfaceElevated
            ),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder().copy(
                brush = Brush.horizontalGradient(listOf(PolyBlue, NeonCyan))
            )
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "+1 Цикл",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = NeonCyan
            )
        }
    }
}

@Composable
fun BankrollCard(
    challengeState: ChallengeState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bankroll_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(PolyBlue.copy(alpha = 0.7f), NeonCyan.copy(alpha = 0.35f), DarkBorder)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ТЕКУЩИЙ БАНКРОЛЛ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (challengeState.netProfit >= 0) ProfitGreen.copy(alpha = 0.15f) else LossRed.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = if (challengeState.netProfit >= 0) ProfitGreen else LossRed,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${if (challengeState.roiPercent >= 0) "+" else ""}${String.format(Locale.US, "%.1f", challengeState.roiPercent)}% ROI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (challengeState.netProfit >= 0) ProfitGreen else LossRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main balance amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = String.format(Locale.US, "$%.2f", challengeState.totalBalance),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    fontFamily = FontFamily.SansSerif
                )

                Text(
                    text = "Старт: $${challengeState.initialCapital.toInt()}",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Capital Split Breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BankrollStatBox(
                    label = "СВОБОДНЫЙ КЭШ",
                    value = String.format(Locale.US, "$%.2f", challengeState.cashBalance),
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )

                BankrollStatBox(
                    label = "В ПОЗИЦИЯХ",
                    value = String.format(Locale.US, "$%.2f", challengeState.portfolioValue),
                    color = PolyBlue,
                    modifier = Modifier.weight(1f)
                )

                BankrollStatBox(
                    label = "ЧИСТАЯ ПРИБЫЛЬ",
                    value = "${if (challengeState.netProfit >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", challengeState.netProfit)}",
                    color = if (challengeState.netProfit >= 0) ProfitGreen else LossRed,
                    modifier = Modifier.weight(1.1f)
                )
            }
        }
    }
}

@Composable
fun BankrollStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSurfaceElevated)
            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp)
    ) {
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = TextMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProfitTargetProgressCard(
    challengeState: ChallengeState,
    modifier: Modifier = Modifier
) {
    val targetProfit = challengeState.targetProfit
    val netProfit = challengeState.netProfit
    val remainingNeeded = (targetProfit - netProfit).coerceAtLeast(0.0)
    val progressRatio = (netProfit / targetProfit).coerceIn(0.0, 1.0).toFloat()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("target_progress_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(ProfitGreen.copy(alpha = 0.6f), NeonCyan.copy(alpha = 0.3f), DarkBorder)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header with target badge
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
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ЦЕЛЬ СПРИНТА: +$500 ЗА 3 ДНЯ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfitGreen,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "${String.format(Locale.US, "%.1f", progressRatio * 100)}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = ProfitGreen,
                trackColor = DarkSurfaceElevated
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Profit numbers comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ЗАРАБОТАНО",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Text(
                        text = "${if (netProfit >= 0) "+" else ""}${String.format(Locale.US, "$%.2f", netProfit)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (netProfit >= 0) ProfitGreen else LossRed
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ОСТАЛОСЬ ДО ЦЕЛИ",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Text(
                        text = String.format(Locale.US, "$%.2f", remainingNeeded),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ЦЕЛЬ",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Text(
                        text = "+$500.00",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Milestone Badges Row
            Text(
                text = "РУБЕЖИ ПРИБЫЛИ СПРИНТА",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            val milestones = listOf(
                Triple(100.0, "20%", "Старт"),
                Triple(200.0, "40%", "Темп"),
                Triple(250.0, "50%", "Экватор"),
                Triple(300.0, "60%", "Келли"),
                Triple(400.0, "80%", "Рывок"),
                Triple(500.0, "100%", "Цель 🏆")
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(milestones) { (amount, pct, label) ->
                    val isReached = netProfit >= amount
                    val isCurrentNext = !isReached && (netProfit >= amount - 100.0 || (amount == 100.0 && netProfit < 100.0))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isReached -> ProfitGreen.copy(alpha = 0.2f)
                                    isCurrentNext -> PolyBlue.copy(alpha = 0.2f)
                                    else -> DarkSurfaceElevated
                                }
                            )
                            .border(
                                1.dp,
                                when {
                                    isReached -> ProfitGreen
                                    isCurrentNext -> NeonCyan
                                    else -> DarkBorder
                                },
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isReached) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isReached) ProfitGreen else if (isCurrentNext) NeonCyan else TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "+$${amount.toInt()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isReached) ProfitGreen else if (isCurrentNext) NeonCyan else TextMuted
                                )
                                Text(
                                    text = "$pct • $label",
                                    fontSize = 8.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardPositionCard(
    position: ActivePosition,
    onClosePosition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProfit = position.pnl >= 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("position_card_${position.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    if (isProfit) ProfitGreen.copy(alpha = 0.4f) else LossRed.copy(alpha = 0.3f),
                    DarkBorder
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Market Title & Outcome Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = position.marketTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (position.outcome == "YES") YesColor else NoColor)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = position.outcome,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pricing & Position stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Вход: ${(position.avgEntryPrice * 100).toInt()}¢ • Сейчас: ${(position.currentPrice * 100).toInt()}¢",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${position.shares.toInt()} акций (\$${String.format(Locale.US, "%.2f", position.investedAmount)})",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                // PnL indicator
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "$%.2f", position.pnl)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfit) ProfitGreen else LossRed
                    )
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(Locale.US, "%.1f", position.pnlPercent)}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isProfit) ProfitGreen else LossRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action row: TP/SL limits & Manual Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TP: ${(position.targetExitPrice * 100).toInt()}¢ | SL: ${(position.stopLossPrice * 100).toInt()}¢",
                    fontSize = 10.sp,
                    color = TextMuted
                )

                OutlinedButton(
                    onClick = onClosePosition,
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("close_pos_btn_${position.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextSecondary
                    ),
                    border = ButtonDefaults.outlinedButtonBorder().copy(
                        brush = Brush.horizontalGradient(listOf(DarkBorder, TextMuted))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Закрыть", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyPositionsCard(
    onTriggerManualCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_empty")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_empty"
    )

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
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PolyBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = NeonCyan.copy(alpha = pulseAlpha),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Нет активных позиций",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Автономные субагенты (Scout, Quant, Risk, Oracle) непрерывно анализируют рынки Polymarket для входа с высоким EV+",
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onTriggerManualCycle,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PolyBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Запустить поиск сделки сейчас", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
