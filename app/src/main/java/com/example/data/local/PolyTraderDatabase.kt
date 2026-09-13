package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.OrchestrationLogEntity
import com.example.data.model.TradeRecordEntity

@Database(
    entities = [TradeRecordEntity::class, OrchestrationLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PolyTraderDatabase : RoomDatabase() {
    abstract fun tradeDao(): TradeDao

    companion object {
        @Volatile
        private var INSTANCE: PolyTraderDatabase? = null

        fun getDatabase(context: Context): PolyTraderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PolyTraderDatabase::class.java,
                    "poly_trader_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
