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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: TradeRecordEntity): Long

    @Query("SELECT * FROM orchestration_logs ORDER BY timestamp DESC LIMIT 60")
    fun getRecentLogs(): Flow<List<OrchestrationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: OrchestrationLogEntity): Long

    @Query("DELETE FROM trade_records")
    suspend fun clearTrades()

    @Query("DELETE FROM orchestration_logs")
    suspend fun clearLogs()
}
