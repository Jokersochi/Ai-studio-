package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PolyTraderDatabase
import com.example.data.local.TradeDao
import com.example.data.model.TradeRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PolyTraderRoomDaoTest {

    private lateinit var db: PolyTraderDatabase
    private lateinit var tradeDao: TradeDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, PolyTraderDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        tradeDao = db.tradeDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndRetrieveTradeRecord() = runBlocking {
        val trade = TradeRecordEntity(
            marketTitle = "Fed cuts rates in September FOMC",
            outcome = "YES",
            actionType = "BUY",
            shares = 150.0,
            price = 0.65,
            totalAmount = 97.50,
            pnl = 0.0,
            consensusSummary = "High conviction EV+ setup approved by Risk Auditor"
        )

        val insertedId = tradeDao.insertTrade(trade)
        assertNotNull(insertedId)

        val trades = tradeDao.getAllTrades().first()
        assertEquals(1, trades.size)
        assertEquals("Fed cuts rates in September FOMC", trades[0].marketTitle)
        assertEquals("BUY", trades[0].actionType)
        assertEquals(0.65, trades[0].price, 0.001)

        val fetchedById = tradeDao.getTradeById(insertedId)
        assertNotNull(fetchedById)
        assertEquals(150.0, fetchedById!!.shares, 0.001)
    }

    @Test
    fun calculateRealizedPnlAndCounts() = runBlocking {
        val trade1 = TradeRecordEntity(
            marketTitle = "Market A",
            outcome = "YES",
            actionType = "TAKE_PROFIT",
            shares = 100.0,
            price = 0.80,
            totalAmount = 80.0,
            pnl = 25.50,
            consensusSummary = "Profit taken"
        )
        val trade2 = TradeRecordEntity(
            marketTitle = "Market B",
            outcome = "NO",
            actionType = "STOP_LOSS",
            shares = 50.0,
            price = 0.30,
            totalAmount = 15.0,
            pnl = -10.00,
            consensusSummary = "Stop loss executed"
        )

        tradeDao.insertTrades(listOf(trade1, trade2))

        val count = tradeDao.getTradeCount().first()
        assertEquals(2, count)

        val totalPnl = tradeDao.getTotalRealizedPnl().first()
        assertNotNull(totalPnl)
        assertEquals(15.50, totalPnl!!, 0.001)

        // Clear all
        tradeDao.clearTrades()
        val emptyList = tradeDao.getAllTrades().first()
        assertEquals(0, emptyList.size)
    }
}
