package com.example.data.model

import java.util.Locale

sealed class ToastNotification(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String,
    val type: NotificationType
) {
    enum class NotificationType {
        TRADE_EXECUTION,
        PROFIT_MILESTONE,
        POSITION_CLOSED
    }

    data class TradeExecuted(
        val marketTitle: String,
        val outcome: String,
        val actionType: String,
        val shares: Double,
        val price: Double,
        val totalAmount: Double
    ) : ToastNotification(
        title = "⚡ Исполнена новая сделка",
        description = "$actionType $outcome • ${(price * 100).toInt()}¢ ($${String.format(Locale.US, "%.2f", price)}) • $${String.format(Locale.US, "%.2f", totalAmount)} • $marketTitle",
        type = NotificationType.TRADE_EXECUTION
    )

    data class MilestoneReached(
        val milestoneAmount: Double,
        val totalProfit: Double,
        val progressPercent: Int,
        val milestoneName: String = ""
    ) : ToastNotification(
        title = "🎯 Достигнут рубеж: +$$milestoneAmount!",
        description = "Чистая прибыль: +$${String.format(Locale.US, "%.2f", totalProfit)} ($progressPercent% от цели $500)${if (milestoneName.isNotEmpty()) " • $milestoneName" else ""}",
        type = NotificationType.PROFIT_MILESTONE
    )

    data class PositionExited(
        val marketTitle: String,
        val pnl: Double,
        val isWin: Boolean,
        val actionType: String
    ) : ToastNotification(
        title = if (isWin) "💰 Прибыль зафиксирована!" else "🛡️ Защитный стоп-лосс",
        description = "${if (pnl >= 0) "+" else ""}$${String.format(Locale.US, "%.2f", pnl)} • $marketTitle",
        type = NotificationType.POSITION_CLOSED
    )
}
