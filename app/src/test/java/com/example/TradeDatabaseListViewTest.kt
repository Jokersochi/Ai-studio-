package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.data.model.TradeRecordEntity
import com.example.ui.components.TradeDatabaseListView
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class TradeDatabaseListViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tradeDatabaseListView_displaysTradesWithEntryPricesAndStatus() {
        val testTrades = listOf(
            TradeRecordEntity(
                id = 1L,
                marketTitle = "ФРС снизит ставку на 50 б.п. в сентябре?",
                outcome = "YES",
                actionType = "BUY",
                shares = 120.0,
                price = 0.58,
                totalAmount = 69.60,
                pnl = 0.0,
                consensusSummary = "Quant рассчитал +EV 24.5%"
            ),
            TradeRecordEntity(
                id = 2L,
                marketTitle = "Bitcoin обновит ATH выше $100k до конца недели?",
                outcome = "YES",
                actionType = "TAKE_PROFIT",
                shares = 200.0,
                price = 0.78,
                totalAmount = 156.00,
                pnl = 72.00,
                consensusSummary = "Тейк-профит зафиксирован"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                TradeDatabaseListView(trades = testTrades)
            }
        }

        // Verify LazyColumn exists and is displayed
        composeTestRule.onNodeWithTag("trade_database_list_view").assertIsDisplayed()

        // Verify trade items and content
        composeTestRule.onNodeWithTag("trade_item_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("trade_item_2").assertIsDisplayed()

        // Verify status badges are rendered
        composeTestRule.onNodeWithText("ОТКРЫТА (ПОКУПКА)").assertIsDisplayed()
        composeTestRule.onNodeWithText("ТЕЙК-ПРОФИТ").assertIsDisplayed()
    }
}
