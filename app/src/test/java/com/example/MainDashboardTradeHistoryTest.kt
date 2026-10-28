package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.ChallengeState
import com.example.data.model.TradeRecordEntity
import com.example.ui.components.MainDashboardView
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
class MainDashboardTradeHistoryTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainDashboard_displaysRoomTradeHistorySection() {
        val testTrades = listOf(
            TradeRecordEntity(
                id = 101L,
                marketTitle = "Fed cuts rates in September FOMC",
                outcome = "YES",
                actionType = "BUY",
                shares = 120.0,
                price = 0.58,
                totalAmount = 69.60,
                pnl = 0.0,
                consensusSummary = "Kelly 11% allocation"
            ),
            TradeRecordEntity(
                id = 102L,
                marketTitle = "Bitcoin breaks ATH",
                outcome = "YES",
                actionType = "TAKE_PROFIT",
                shares = 200.0,
                price = 0.85,
                totalAmount = 170.0,
                pnl = 50.0,
                consensusSummary = "Target reached"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                MainDashboardView(
                    challengeState = ChallengeState(),
                    positions = emptyList(),
                    trades = testTrades,
                    onClosePosition = {},
                    onToggleAutonomous = {},
                    onTriggerManualCycle = {}
                )
            }
        }

        // Verify dashboard scroll and header
        composeTestRule.onNodeWithTag("main_dashboard_scroll").assertIsDisplayed()
        composeTestRule.onNodeWithTag("room_trade_history_header").assertIsDisplayed()

        // Scroll down to the trade item and verify it is displayed
        composeTestRule.onNodeWithTag("main_dashboard_scroll")
            .performScrollToNode(hasTestTag("trade_item_101"))
        composeTestRule.onNodeWithTag("trade_item_101").assertIsDisplayed()
    }

    @Test
    fun mainDashboard_completedTradesShowEntryExitAndOutcomeStatus() {
        val testTrades = listOf(
            TradeRecordEntity(
                id = 201L,
                marketTitle = "US CPI YoY below 2.8%",
                outcome = "YES",
                actionType = "TAKE_PROFIT",
                shares = 150.0,
                price = 0.82,
                totalAmount = 123.00,
                pnl = 45.00,
                consensusSummary = "CPI cooled faster than projected; target reached",
                entryPrice = 0.52,
                exitPrice = 0.82,
                outcomeStatus = "WIN"
            ),
            TradeRecordEntity(
                id = 202L,
                marketTitle = "Ethereum gas baseline update in Q3",
                outcome = "NO",
                actionType = "STOP_LOSS",
                shares = 100.0,
                price = 0.35,
                totalAmount = 35.00,
                pnl = -20.00,
                consensusSummary = "Invalidation threshold hit",
                entryPrice = 0.55,
                exitPrice = 0.35,
                outcomeStatus = "LOSS"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                MainDashboardView(
                    challengeState = ChallengeState(),
                    positions = emptyList(),
                    trades = testTrades,
                    onClosePosition = {},
                    onToggleAutonomous = {},
                    onTriggerManualCycle = {}
                )
            }
        }

        // Verify secondary tab bar exists
        composeTestRule.onNodeWithTag("dashboard_secondary_tab_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_completed").assertIsDisplayed()

        // Switch to COMPLETED tab
        composeTestRule.onNodeWithTag("tab_completed").performClick()

        // Scroll to and verify entry price, exit price, and outcome status
        composeTestRule.onNodeWithTag("main_dashboard_scroll")
            .performScrollToNode(hasTestTag("completed_trade_card_201"))
        composeTestRule.onNodeWithTag("completed_trade_card_201").assertIsDisplayed()
        composeTestRule.onNodeWithTag("entry_price_201", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("exit_price_201", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("outcome_status_201", useUnmergedTree = true).assertExists()
    }
}
