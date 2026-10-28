package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivePosition
import com.example.data.model.AgentTeam
import com.example.data.model.ChallengeState
import com.example.data.model.OrchestrationLogEntity
import com.example.data.model.PredictionMarket
import com.example.data.model.RiskStrategy
import com.example.data.model.ToastNotification
import com.example.data.model.TradeRecordEntity
import com.example.data.repository.TraderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val title: String, val iconLabel: String) {
    DASHBOARD("Дашборд", "📊"),
    ORCHESTRATION("Агенты", "🤖"),
    MARKETS("Маркеты", "📈"),
    PORTFOLIO("Сделки", "💼"),
    SETTINGS("Спринт", "⚡")
}

class PolyTraderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TraderRepository(application)

    val challengeState: StateFlow<ChallengeState> = repository.challengeState
    val markets: StateFlow<List<PredictionMarket>> = repository.markets
    val positions: StateFlow<List<ActivePosition>> = repository.positions
    val teams: StateFlow<List<AgentTeam>> = repository.teams
    val currentStrategy: StateFlow<RiskStrategy> = repository.currentStrategy
    val toastEvents: SharedFlow<ToastNotification> = repository.toastEventFlow

    // Live Polymarket Real Feed State
    val isLiveSyncing: StateFlow<Boolean> = repository.isLiveSyncing
    val isLiveFeedConnected: StateFlow<Boolean> = repository.isLiveFeedConnected
    val lastSyncTimestamp: StateFlow<Long> = repository.lastSyncTimestamp

    val trades: StateFlow<List<TradeRecordEntity>> = repository.allTradesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val logs: StateFlow<List<OrchestrationLogEntity>> = repository.recentLogsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedMarketForDetail = MutableStateFlow<PredictionMarket?>(null)
    val selectedMarketForDetail: StateFlow<PredictionMarket?> = _selectedMarketForDetail.asStateFlow()

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectMarketForDetail(market: PredictionMarket?) {
        _selectedMarketForDetail.value = market
    }

    fun toggleAutonomous(running: Boolean) {
        repository.toggleAutonomous(running)
    }

    fun setSpeedMultiplier(multiplier: Int) {
        repository.setSpeedMultiplier(multiplier)
    }

    fun setStrategy(strategy: RiskStrategy) {
        repository.setStrategy(strategy)
    }

    fun triggerSingleCycle() {
        repository.triggerSingleCycle()
    }

    fun closePositionManually(positionId: String) {
        repository.closePositionManually(positionId)
    }

    fun resetChallenge(initialCapital: Double = 1000.0, targetProfit: Double = 500.0) {
        repository.resetChallenge(initialCapital, targetProfit)
    }

    fun refreshRealMarketQuotes() {
        viewModelScope.launch {
            repository.refreshRealMarketQuotes()
        }
    }
}
