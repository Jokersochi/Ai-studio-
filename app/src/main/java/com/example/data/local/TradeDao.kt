package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.OrchestrationLogEntity
import com.example.data.model.TradeRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TradeDao {
    @Query("SELECT * FROM trade_records ORDER BY timestamp DESC")
    fun getAllTrades(): Flow<List<TradeRecordEntity>>

    @Query("SELECT * FROM trade_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTrades(limit: Int): Flow<List<TradeRecordEntity>>

    @Query("SELECT * FROM trade_records WHERE id = :id")
    suspend fun getTradeById(id: Long): TradeRecordEntity?

    @Query("SELECT COUNT(*) FROM trade_records")
    fun getTradeCount(): Flow<Int>

    @Query("SELECT * FROM trade_records WHERE eventName LIKE '%' || :eventName || '%' OR marketTitle LIKE '%' || :eventName || '%' ORDER BY timestamp DESC")
    fun getTradesByEventName(eventName: String): Flow<List<TradeRecordEntity>>

    @Query("SELECT * FROM trade_records WHERE pnl > 0 OR profitLossResult > 0 ORDER BY timestamp DESC")
    fun getProfitableTrades(): Flow<List<TradeRecordEntity>>

    @Query("SELECT SUM(COALESCE(profitLossResult, pnl, 0.0)) FROM trade_records")
    fun getTotalRealizedPnl(): Flow<Double?>

    @Query("SELECT AVG(COALESCE(profitLossResult, pnl, 0.0)) FROM trade_records WHERE exitPrice > 0 OR actionType != 'BUY'")
    fun getAverageProfitLoss(): Flow<Double?>

    @Query("SELECT * FROM trade_records WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getTradesByTimeRange(startTime: Long, endTime: Long): Flow<List<TradeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: TradeRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrades(trades: List<TradeRecordEntity>)

    @Query("DELETE FROM trade_records WHERE id = :id")
    suspend fun deleteTradeById(id: Long)

    @Query("SELECT * FROM orchestration_logs ORDER BY timestamp DESC LIMIT 60")
    fun getRecentLogs(): Flow<List<OrchestrationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: OrchestrationLogEntity): Long

    @Query("DELETE FROM trade_records")
    suspend fun clearTrades()

    @Query("DELETE FROM orchestration_logs")
    suspend fun clearLogs()
}
