package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.ActivePosition
import com.example.data.model.ChallengeState
import com.example.data.model.TradeRecordEntity
import com.example.ui.components.ActivePositionsSection
import com.example.ui.components.TotalProfitLossSummaryCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class DashboardSummaryAndPositionsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun totalProfitLossSummaryCard_displaysMetricsAndProgress() {
        val challengeState = ChallengeState(
            initialCapital = 1000.0,
            targetProfit = 500.0,
            cashBalance = 820.0,
            portfolioValue = 280.0,
            totalBalance = 1100.0,
            netProfit = 100.0,
            roiPercent = 10.0
        )

        val positions = listOf(
            ActivePosition(
                id = "pos_1",
                marketId = "m_1",
                marketTitle = "Fed cuts rates in next FOMC",
                outcome = "YES",
                shares = 200.0,
                avgEntryPrice = 0.60,
                currentPrice = 0.72,
                investedAmount = 120.0,
                currentValue = 144.0,
                pnl = 24.0,
                pnlPercent = 20.0,
                targetExitPrice = 0.85,
                stopLossPrice = 0.45
            )
        )

        val trades = listOf(
            TradeRecordEntity(
                id = 1L,
                marketTitle = "Solana flips Ethereum volume",
                outcome = "YES",
                actionType = "TAKE_PROFIT",
                shares = 100.0,
                price = 0.80,
                totalAmount = 80.0,
                pnl = 35.0,
                consensusSummary = "Profit taken"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                TotalProfitLossSummaryCard(
                    challengeState = challengeState,
                    positions = positions,
                    trades = trades
                )
            }
        }

        // Verify summary card presence
        composeTestRule.onNodeWithTag("total_pnl_summary_card").assertIsDisplayed()

        // Verify total profit/loss value formatted correctly
        composeTestRule.onNodeWithTag("total_pnl_value")
            .assertIsDisplayed()
            .assertTextContains("+$100.00")

        // Verify ROI percentage chip
        composeTestRule.onNodeWithTag("total_pnl_percentage")
            .assertIsDisplayed()
            .assertTextContains("+10.0% ROI")

        // Verify realized PnL breakdown from trades
        composeTestRule.onNodeWithText("+$35.00").assertIsDisplayed()

        // Verify floating PnL breakdown from positions
        composeTestRule.onNodeWithText("+$24.00").assertIsDisplayed()
    }

    @Test
    fun activePositionsSection_displaysPositionsAndTriggerCloseCallback() {
        var closedPositionId: String? = null
        var manualCycleTriggered = false

        val testPositions = listOf(
            ActivePosition(
                id = "pos_abc",
                marketId = "m_fed",
                marketTitle = "Fed rate cut by 50 bps in September",
                outcome = "YES",
                shares = 150.0,
                avgEntryPrice = 0.52,
                currentPrice = 0.68,
                investedAmount = 78.0,
                currentValue = 102.0,
                pnl = 24.0,
                pnlPercent = 30.77,
                targetExitPrice = 0.82,
                stopLossPrice = 0.38
            ),
            ActivePosition(
                id = "pos_xyz",
                marketId = "m_btc",
                marketTitle = "Bitcoin above $100,000 this month",
                outcome = "NO",
                shares = 100.0,
                avgEntryPrice = 0.40,
                currentPrice = 0.35,
                investedAmount = 40.0,
                currentValue = 35.0,
                pnl = -5.0,
                pnlPercent = -12.5,
                targetExitPrice = 0.70,
                stopLossPrice = 0.25
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ActivePositionsSection(
                    positions = testPositions,
                    onClosePosition = { closedPositionId = it },
                    onTriggerManualCycle = { manualCycleTriggered = true }
                )
            }
        }

        // Verify section header and list container
        composeTestRule.onNodeWithTag("active_positions_list_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("active_positions_list").assertIsDisplayed()

        // Verify position cards
        composeTestRule.onNodeWithTag("position_card_pos_abc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("position_card_pos_xyz").assertIsDisplayed()

        // Verify market titles and outcomes
        composeTestRule.onNodeWithText("Fed rate cut by 50 bps in September").assertIsDisplayed()
        composeTestRule.onNodeWithText("YES").assertIsDisplayed()
        composeTestRule.onNodeWithText("NO").assertIsDisplayed()

        // Verify close position button click triggers callback with ID
        composeTestRule.onNodeWithTag("close_position_btn_pos_abc")
            .assertIsDisplayed()
            .performClick()

        assertEquals("pos_abc", closedPositionId)
    }

    @Test
    fun activePositionsSection_displaysEmptyStateWhenNoPositions() {
        var manualCycleTriggered = false

        composeTestRule.setContent {
            MyApplicationTheme {
                ActivePositionsSection(
                    positions = emptyList(),
                    onClosePosition = {},
                    onTriggerManualCycle = { manualCycleTriggered = true }
                )
            }
        }

        // Verify empty state card
        composeTestRule.onNodeWithTag("empty_positions_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Нет активных позиций").assertIsDisplayed()

        // Click scan button in empty state
        composeTestRule.onNodeWithText("Запустить поиск сделки сейчас")
            .assertIsDisplayed()
            .performClick()

        assertTrue(manualCycleTriggered)
    }
}
