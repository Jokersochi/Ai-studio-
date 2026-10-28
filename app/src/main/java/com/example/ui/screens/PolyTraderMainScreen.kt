package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ToastNotification
import com.example.ui.AppTab
import com.example.ui.PolyTraderViewModel
import com.example.ui.components.GoalAchievedDialog
import com.example.ui.components.MainDashboardView
import com.example.ui.components.MarketDetailDialog
import com.example.ui.components.MarketsListView
import com.example.ui.components.OrchestrationHubView
import com.example.ui.components.PortfolioView
import com.example.ui.components.SettingsView
import com.example.ui.components.SprintHeader
import com.example.ui.components.ToastNotificationBanner
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PolyTraderMainScreen(
    viewModel: PolyTraderViewModel
) {
    val challengeState by viewModel.challengeState.collectAsState()
    val markets by viewModel.markets.collectAsState()
    val positions by viewModel.positions.collectAsState()
    val teams by viewModel.teams.collectAsState()
    val trades by viewModel.trades.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedMarketForDetail by viewModel.selectedMarketForDetail.collectAsState()
    val currentStrategy by viewModel.currentStrategy.collectAsState()
    val isLiveSyncing by viewModel.isLiveSyncing.collectAsState()
    val isLiveFeedConnected by viewModel.isLiveFeedConnected.collectAsState()
    val lastSyncTimestamp by viewModel.lastSyncTimestamp.collectAsState()

    val context = LocalContext.current
    var activeToast by remember { mutableStateOf<ToastNotification?>(null) }

    // Toast notification event listener
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { notification ->
            activeToast = notification
            // Also trigger standard Android Toast
            Toast.makeText(
                context,
                "${notification.title}\n${notification.description}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkCanvas)
                .statusBarsPadding(),
            bottomBar = {
                NavigationBar(
                    containerColor = DarkSurface,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = selectedTab == AppTab.DASHBOARD,
                        onClick = { viewModel.selectTab(AppTab.DASHBOARD) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Dashboard,
                                contentDescription = "Дашборд"
                            )
                        },
                        label = {
                            Text(
                                text = AppTab.DASHBOARD.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == AppTab.DASHBOARD) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PolyBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("nav_dashboard")
                    )

                    NavigationBarItem(
                        selected = selectedTab == AppTab.ORCHESTRATION,
                        onClick = { viewModel.selectTab(AppTab.ORCHESTRATION) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Агенты"
                            )
                        },
                        label = {
                            Text(
                                text = AppTab.ORCHESTRATION.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == AppTab.ORCHESTRATION) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PolyBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("nav_orchestration")
                    )

                    NavigationBarItem(
                        selected = selectedTab == AppTab.MARKETS,
                        onClick = { viewModel.selectTab(AppTab.MARKETS) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.CandlestickChart,
                                contentDescription = "Маркеты"
                            )
                        },
                        label = {
                            Text(
                                text = AppTab.MARKETS.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == AppTab.MARKETS) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PolyBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("nav_markets")
                    )

                    NavigationBarItem(
                        selected = selectedTab == AppTab.PORTFOLIO,
                        onClick = { viewModel.selectTab(AppTab.PORTFOLIO) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Work,
                                contentDescription = "Сделки"
                            )
                        },
                        label = {
                            Text(
                                text = AppTab.PORTFOLIO.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == AppTab.PORTFOLIO) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PolyBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("nav_portfolio")
                    )

                    NavigationBarItem(
                        selected = selectedTab == AppTab.SETTINGS,
                        onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Спринт"
                            )
                        },
                        label = {
                            Text(
                                text = AppTab.SETTINGS.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == AppTab.SETTINGS) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PolyBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkCanvas)
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // SprintHeader is displayed on secondary tabs, while MainDashboardView has its own rich bankroll & goal progress
                if (selectedTab != AppTab.DASHBOARD) {
                    SprintHeader(
                        challengeState = challengeState
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Main Active Tab Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        AppTab.DASHBOARD -> {
                            MainDashboardView(
                                challengeState = challengeState,
                                positions = positions,
                                trades = trades,
                                onClosePosition = { viewModel.closePositionManually(it) },
                                onToggleAutonomous = { viewModel.toggleAutonomous(it) },
                                onTriggerManualCycle = { viewModel.triggerSingleCycle() }
                            )
                        }
                        AppTab.ORCHESTRATION -> {
                            OrchestrationHubView(
                                teams = teams,
                                logs = logs,
                                onTriggerManualCycle = { viewModel.triggerSingleCycle() }
                            )
                        }
                        AppTab.MARKETS -> {
                            MarketsListView(
                                markets = markets,
                                onSelectMarket = { viewModel.selectMarketForDetail(it) },
                                isLiveSyncing = isLiveSyncing,
                                isLiveFeedConnected = isLiveFeedConnected,
                                lastSyncTimestamp = lastSyncTimestamp,
                                onRefreshQuotes = { viewModel.refreshRealMarketQuotes() }
                            )
                        }
                        AppTab.PORTFOLIO -> {
                            PortfolioView(
                                positions = positions,
                                trades = trades,
                                onClosePosition = { viewModel.closePositionManually(it) }
                            )
                        }
                        AppTab.SETTINGS -> {
                            SettingsView(
                                challengeState = challengeState,
                                currentStrategy = currentStrategy,
                                onToggleAutonomous = { viewModel.toggleAutonomous(it) },
                                onSetSpeedMultiplier = { viewModel.setSpeedMultiplier(it) },
                                onSetStrategy = { viewModel.setStrategy(it) },
                                onResetChallenge = { capital, target -> viewModel.resetChallenge(capital, target) }
                            )
                        }
                    }
                }
            }
        }

        // Floating In-App Toast Notification Banner
        ToastNotificationBanner(
            notification = activeToast,
            onDismiss = { activeToast = null },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }

    // Market inspection detail dialog
    selectedMarketForDetail?.let { market ->
        MarketDetailDialog(
            market = market,
            onDismiss = { viewModel.selectMarketForDetail(null) },
            onForceAnalyze = { viewModel.triggerSingleCycle() }
        )
    }

    // Target Achieved Celebration Dialog
    if (challengeState.isGoalAchieved) {
        GoalAchievedDialog(
            challengeState = challengeState,
            onDismiss = { /* dismiss dialog or continue */ }
        )
    }
}

