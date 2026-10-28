package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Prediction market listed on Polymarket
 */
data class PredictionMarket(
    val id: String,
    val title: String,
    val category: String, // "Crypto", "Macro & Fed", "Tech & AI", "Politics & Geopolitics", "Sports & Esports"
    val description: String,
    val yesPrice: Double, // e.g. 0.205 ($0.205 = 20.5¢)
    val noPrice: Double,  // e.g. 0.795
    val volume24h: String, // e.g. "$2.0M"
    val resolutionDate: String,
    val catalystHeadline: String,
    val quantFairValue: Double, // AI estimated true probability (e.g. 0.325)
    val scoutSentiment: Int, // -100 to +100
    val riskScore: Int, // 1 to 10 (10 = highest risk)
    val outcomeNames: List<String> = listOf("YES", "NO"),
    val isRealFeed: Boolean = true,
    val polymarketMarketId: String = id.removePrefix("poly_"),
    val bestBid: Double? = null,
    val bestAsk: Double? = null,
    val lastTradePrice: Double? = null,
    val lastUpdatedTime: Long = System.currentTimeMillis()
)

/**
 * Currently held Polymarket position
 */
data class ActivePosition(
    val id: String,
    val marketId: String,
    val marketTitle: String,
    val outcome: String, // "YES" or "NO"
    val shares: Double,
    val avgEntryPrice: Double,
    val currentPrice: Double,
    val investedAmount: Double,
    val currentValue: Double,
    val pnl: Double,
    val pnlPercent: Double,
    val targetExitPrice: Double,
    val stopLossPrice: Double,
    val entryTimestamp: Long = System.currentTimeMillis()
)

/**
 * Persistent trade record / trade history entity executed by the agent and stored in Room.
 * Tracks event name, entry price, exit price, timestamps (entry & exit), and profit/loss results.
 */
@Entity(
    tableName = "trade_records",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["eventName"]),
        Index(value = ["marketTitle"]),
        Index(value = ["actionType"])
    ]
)
data class TradeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventName: String = "",
    val marketTitle: String = "",
    val entryPrice: Double = 0.0,
    val exitPrice: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val exitTimestamp: Long? = null,
    val profitLossResult: Double = 0.0,
    val pnl: Double = 0.0,
    val outcome: String = "YES", // "YES" / "NO" or outcome name
    val actionType: String = "BUY", // "BUY", "TAKE_PROFIT", "STOP_LOSS", "RESOLVED_WIN"
    val shares: Double = 0.0,
    val price: Double = 0.0,
    val totalAmount: Double = 0.0,
    val consensusSummary: String = "",
    val outcomeStatus: String = "",
) {
    val displayEventName: String
        get() = if (eventName.isNotBlank()) eventName else marketTitle

    val effectiveEntryPrice: Double
        get() = if (entryPrice > 0.0) entryPrice
        else if (actionType == "BUY") price
        else if (shares > 0.0) ((totalAmount - effectiveProfitLoss) / shares).coerceAtLeast(0.01)
        else price

    val effectiveExitPrice: Double
        get() = if (exitPrice > 0.0) exitPrice
        else if (actionType != "BUY") price
        else price

    val effectiveProfitLoss: Double
        get() = if (profitLossResult != 0.0) profitLossResult else pnl

    val effectiveOutcomeStatus: String
        get() = if (outcomeStatus.isNotBlank()) outcomeStatus
        else when (actionType) {
            "RESOLVED_WIN" -> "WIN"
            "TAKE_PROFIT" -> if (effectiveProfitLoss >= 0) "WIN" else "CLOSED"
            "STOP_LOSS" -> "LOSS"
            "BUY" -> "OPEN"
            else -> if (effectiveProfitLoss > 0) "WIN" else if (effectiveProfitLoss < 0) "LOSS" else "CLOSED"
        }
}

/**
 * Direct alias for TradeHistoryEntity to support both conventions seamlessly
 */
typealias TradeHistoryEntity = TradeRecordEntity

/**
 * Deliberation / orchestration log entry
 */
@Entity(tableName = "orchestration_logs")
data class OrchestrationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val teamName: String,
    val teamRole: String,
    val message: String,
    val consensusScore: Int,
    val signalTag: String, // "BULLISH", "BEARISH", "APPROVED", "CAUTION", "EXECUTING"
)

/**
 * Sub-agent specialized team assisting the main trader
 */
data class AgentTeam(
    val id: String,
    val name: String,
    val russianName: String,
    val role: String,
    val status: String, // "SCANNING", "CALCULATING", "OPTIMIZING", "AUDITING", "ACTIVE"
    val signalScore: Int, // 0 to 100
    val latestInsight: String,
    val totalSignalsGenerated: Int = 0,
    val accuracyRate: Double = 0.82,
)

/**
 * 3-Day Challenge State ($1,000 capital -> +$500 target in 72 hours)
 */
data class ChallengeState(
    val initialCapital: Double = 1000.0,
    val targetProfit: Double = 500.0,
    val cashBalance: Double = 1000.0,
    val portfolioValue: Double = 0.0,
    val totalBalance: Double = 1000.0,
    val netProfit: Double = 0.0,
    val roiPercent: Double = 0.0,
    val progressToGoal: Float = 0.0f, // 0.0 to 1.0
    val sprintHoursTotal: Double = 72.0,
    val elapsedHours: Double = 0.0,
    val remainingHours: Double = 72.0,
    val isAutonomousRunning: Boolean = true,
    val speedMultiplier: Int = 1, // 1x, 5x, 25x
    val totalTrades: Int = 0,
    val winningTrades: Int = 0,
    val winRate: Double = 0.0,
    val isGoalAchieved: Boolean = false,
    val isSprintExpired: Boolean = false,
    val currentSprintDay: Int = 1, // 1, 2, 3
)

enum class RiskStrategy(val title: String, val description: String, val maxTradePercent: Double) {
    SPRINT_3_DAYS("3-Day Sprint (+50%)", "Оптимизировано под цель +$500 за 72ч: критерий Келли 8-12% на сделку", 0.12),
    BALANCED_GROWTH("Сбалансированный", "Умеренный риск, макс 6% капитала на позицию", 0.06),
    HIGH_ALPHA("Максимальная Альфа", "Агрессивная экспансия, макс 18% капитала на позицию", 0.18),
}
