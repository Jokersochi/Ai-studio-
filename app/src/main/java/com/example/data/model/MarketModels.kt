package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Prediction market listed on Polymarket
 */
data class PredictionMarket(
    val id: String,
    val title: String,
    val category: String, // "Crypto", "Macro & Fed", "Tech & AI", "Politics", "Geopolitics"
    val description: String,
    val yesPrice: Double, // e.g. 0.64 ($0.64 = 64%)
    val noPrice: Double,  // e.g. 0.36
    val volume24h: String, // e.g. "$4.8M"
    val resolutionDate: String,
    val catalystHeadline: String,
    val quantFairValue: Double, // AI estimated true probability (e.g. 0.78)
    val scoutSentiment: Int, // -100 to +100
    val riskScore: Int, // 1 to 10 (10 = highest risk)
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
)

/**
 * Persistent trade record executed by the agent
 */
@Entity(tableName = "trade_records")
data class TradeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val marketTitle: String,
    val outcome: String, // "YES" / "NO"
    val actionType: String, // "BUY", "TAKE_PROFIT", "STOP_LOSS", "RESOLVED_WIN"
    val shares: Double,
    val price: Double,
    val totalAmount: Double,
    val pnl: Double,
    val consensusSummary: String,
)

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
