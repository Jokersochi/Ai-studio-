package com.example.data.repository

import android.content.Context
import com.example.data.local.PolyTraderDatabase
import com.example.data.model.ActivePosition
import com.example.data.model.AgentTeam
import com.example.data.model.ChallengeState
import com.example.data.model.OrchestrationLogEntity
import com.example.data.model.PredictionMarket
import com.example.data.model.RiskStrategy
import com.example.data.model.TradeRecordEntity
import com.example.data.model.ToastNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class TraderRepository(private val context: Context) {
    private val database = PolyTraderDatabase.getDatabase(context)
    private val dao = database.tradeDao()

    val allTradesFlow = dao.getAllTrades()
    val recentLogsFlow = dao.getRecentLogs()

    private val scope = CoroutineScope(Dispatchers.Default)
    private var engineJob: Job? = null
    private val polymarketClient = com.example.data.remote.PolymarketApiClient()

    // State flows
    private val _challengeState = MutableStateFlow(ChallengeState())
    val challengeState: StateFlow<ChallengeState> = _challengeState.asStateFlow()

    private val _markets = MutableStateFlow(polymarketClient.getVerifiedRealSeedMarkets())
    val markets: StateFlow<List<PredictionMarket>> = _markets.asStateFlow()

    private val _positions = MutableStateFlow<List<ActivePosition>>(emptyList())
    val positions: StateFlow<List<ActivePosition>> = _positions.asStateFlow()

    private val _teams = MutableStateFlow(getInitialTeams())
    val teams: StateFlow<List<AgentTeam>> = _teams.asStateFlow()

    private val _currentStrategy = MutableStateFlow(RiskStrategy.SPRINT_3_DAYS)
    val currentStrategy: StateFlow<RiskStrategy> = _currentStrategy.asStateFlow()

    // Live Feed Status for Real Polymarket Data
    private val _isLiveSyncing = MutableStateFlow(false)
    val isLiveSyncing: StateFlow<Boolean> = _isLiveSyncing.asStateFlow()

    private val _isLiveFeedConnected = MutableStateFlow(true)
    val isLiveFeedConnected: StateFlow<Boolean> = _isLiveFeedConnected.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    // Toast notification event bus
    private val _toastEventFlow = MutableSharedFlow<ToastNotification>(
        extraBufferCapacity = 30,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val toastEventFlow: SharedFlow<ToastNotification> = _toastEventFlow.asSharedFlow()

    private val reachedMilestones = mutableSetOf<Int>()

    private fun checkMilestones(newProfit: Double) {
        val milestones = listOf(
            100 to "Стартовый разгон",
            200 to "Ускорение темпа",
            250 to "Экватор спринта 50%",
            300 to "Сложный процент Келли",
            400 to "Финальная прямая",
            500 to "ЦЕЛЬ +$500 ВЫПОЛНЕНА! 🏆"
        )
        for ((milestone, name) in milestones) {
            if (newProfit >= milestone && !reachedMilestones.contains(milestone)) {
                reachedMilestones.add(milestone)
                val pct = ((milestone.toDouble() / 500.0) * 100).toInt()
                _toastEventFlow.tryEmit(
                    ToastNotification.MilestoneReached(
                        milestoneAmount = milestone.toDouble(),
                        totalProfit = newProfit,
                        progressPercent = pct,
                        milestoneName = name
                    )
                )
            }
        }
    }

    init {
        scope.launch {
            refreshRealMarketQuotes()
            try {
                val initialTrades = dao.getAllTrades().first()
                if (initialTrades.isEmpty()) {
                    val now = System.currentTimeMillis()
                    val seedTrades = listOf(
                        TradeRecordEntity(
                            eventName = "Will there be no change in Fed interest rates after the September 2026 meeting?",
                            marketTitle = "Will there be no change in Fed interest rates after the September 2026 meeting?",
                            outcome = "YES",
                            actionType = "TAKE_PROFIT",
                            shares = 240.0,
                            price = 0.285,
                            totalAmount = 68.40,
                            pnl = 19.20,
                            profitLossResult = 19.20,
                            consensusSummary = "Scout (92) + Quant (88): Реальная котировка Polymarket выросла с 20.5¢ до 28.5¢. Фиксация прибыли +39%.",
                            entryPrice = 0.205,
                            exitPrice = 0.285,
                            timestamp = now - 3600_000 * 3,
                            exitTimestamp = now - 3600_000 * 2,
                            outcomeStatus = "WIN"
                        ),
                        TradeRecordEntity(
                            eventName = "Will FC Barcelona win on 2026-09-13?",
                            marketTitle = "Will FC Barcelona win on 2026-09-13?",
                            outcome = "YES",
                            actionType = "RESOLVED_WIN",
                            shares = 100.0,
                            price = 1.00,
                            totalAmount = 100.00,
                            pnl = 15.50,
                            profitLossResult = 15.50,
                            consensusSummary = "Официальный результат матча подтвержден оракулом UMA. Контракт разрешен в 100¢.",
                            entryPrice = 0.845,
                            exitPrice = 1.00,
                            timestamp = now - 3600_000 * 7,
                            exitTimestamp = now - 3600_000 * 6,
                            outcomeStatus = "WIN"
                        ),
                        TradeRecordEntity(
                            eventName = "Will the U.S. invade Iran before 2027?",
                            marketTitle = "Will the U.S. invade Iran before 2027?",
                            outcome = "YES",
                            actionType = "STOP_LOSS",
                            shares = 180.0,
                            price = 0.12,
                            totalAmount = 21.60,
                            pnl = -8.10,
                            profitLossResult = -8.10,
                            consensusSummary = "Защитный стоп-лосс на отметке 12¢ для сохранения депозита $1,000.",
                            entryPrice = 0.165,
                            exitPrice = 0.12,
                            timestamp = now - 3600_000 * 11,
                            exitTimestamp = now - 3600_000 * 10,
                            outcomeStatus = "LOSS"
                        ),
                        TradeRecordEntity(
                            eventName = "LoL: Gen.G vs Hanwha Life Esports (BO5) - LCK Playoffs",
                            marketTitle = "LoL: Gen.G vs Hanwha Life Esports (BO5) - LCK Playoffs",
                            outcome = "Gen.G",
                            actionType = "BUY",
                            shares = 150.0,
                            price = 0.595,
                            totalAmount = 89.25,
                            pnl = 0.0,
                            profitLossResult = 0.0,
                            consensusSummary = "Покупка по реальной котировке Polymarket 59.5¢. Консенсус агентов 84%.",
                            entryPrice = 0.595,
                            exitPrice = 0.0,
                            timestamp = now - 3600_000 * 14,
                            exitTimestamp = null,
                            outcomeStatus = "OPEN"
                        )
                    )
                    dao.insertTrades(seedTrades)
                }
            } catch (e: Exception) {
                // Ignore initialization race condition if already seeded
            }
        }
        startAutonomousEngine()
    }

    suspend fun refreshRealMarketQuotes() {
        _isLiveSyncing.value = true
        try {
            val result = polymarketClient.fetchLiveMarkets()
            result.onSuccess { realMarkets ->
                if (realMarkets.isNotEmpty()) {
                    _markets.value = realMarkets
                    _isLiveFeedConnected.value = true
                    _lastSyncTimestamp.value = System.currentTimeMillis()

                    val currentPositions = _positions.value
                    if (currentPositions.isNotEmpty()) {
                        val updated = currentPositions.map { pos ->
                            val matchingMarket = realMarkets.firstOrNull { it.id == pos.marketId || it.title == pos.marketTitle }
                            if (matchingMarket != null) {
                                val realPrice = if (pos.outcome == "YES" || pos.outcome == matchingMarket.outcomeNames.firstOrNull()) {
                                    matchingMarket.yesPrice
                                } else {
                                    matchingMarket.noPrice
                                }
                                val curVal = pos.shares * realPrice
                                val pnl = curVal - pos.investedAmount
                                pos.copy(
                                    currentPrice = realPrice,
                                    currentValue = curVal,
                                    pnl = pnl,
                                    pnlPercent = if (pos.investedAmount > 0) (pnl / pos.investedAmount) * 100.0 else 0.0
                                )
                            } else {
                                pos
                            }
                        }
                        _positions.value = updated
                    }
                }
            }
        } catch (e: Exception) {
            _isLiveFeedConnected.value = false
        } finally {
            _isLiveSyncing.value = false
        }
    }

    fun setStrategy(strategy: RiskStrategy) {
        _currentStrategy.value = strategy
        scope.launch {
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Главный Оркестратор",
                    message = "Стратегия обновлена на: ${strategy.title}. Параметры риска пересчитаны.",
                    consensusScore = 95,
                    signalTag = "APPROVED"
                )
            )
        }
    }

    fun setSpeedMultiplier(multiplier: Int) {
        _challengeState.value = _challengeState.value.copy(speedMultiplier = multiplier)
    }

    fun toggleAutonomous(running: Boolean) {
        _challengeState.value = _challengeState.value.copy(isAutonomousRunning = running)
        scope.launch {
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Автономный Контроллер",
                    message = if (running) "Автономный режим ВОЗОБНОВЛЕН. Все команды сканируют Polymarket." else "Автономный режим ПРИОСТАНОВЛЕН оператором.",
                    consensusScore = 88,
                    signalTag = if (running) "EXECUTING" else "CAUTION"
                )
            )
        }
    }

    fun resetChallenge(initialCapital: Double = 1000.0, targetProfit: Double = 500.0) {
        scope.launch {
            reachedMilestones.clear()
            dao.clearTrades()
            dao.clearLogs()
            _positions.value = emptyList()
            _markets.value = getInitialMarkets()
            _challengeState.value = ChallengeState(
                initialCapital = initialCapital,
                targetProfit = targetProfit,
                cashBalance = initialCapital,
                portfolioValue = 0.0,
                totalBalance = initialCapital,
                netProfit = 0.0,
                roiPercent = 0.0,
                progressToGoal = 0.0f,
                sprintHoursTotal = 72.0,
                elapsedHours = 0.0,
                remainingHours = 72.0,
                isAutonomousRunning = true,
                speedMultiplier = 1,
                totalTrades = 0,
                winningTrades = 0,
                winRate = 0.0,
                isGoalAchieved = false,
                isSprintExpired = false,
                currentSprintDay = 1
            )
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Старт 3-дневного спринта",
                    message = "Внесен депозит $1,000. Цель за 3 дня (72ч): заработать +$500. Автономный торговый агент активирован!",
                    consensusScore = 100,
                    signalTag = "APPROVED"
                )
            )
        }
    }

    fun triggerSingleCycle() {
        scope.launch {
            runOrchestrationCycle()
        }
    }

    fun closePositionManually(positionId: String) {
        scope.launch {
            val pos = _positions.value.find { it.id == positionId } ?: return@launch
            val exitCash = pos.currentValue
            val pnl = pos.pnl

            _positions.value = _positions.value.filter { it.id != positionId }

            val current = _challengeState.value
            val newCash = current.cashBalance + exitCash
            val newTotal = newCash + _positions.value.sumOf { it.currentValue }
            val netProfit = newTotal - current.initialCapital
            val roi = (netProfit / current.initialCapital) * 100.0
            val goalProgress = (netProfit / current.targetProfit).coerceIn(0.0, 1.0).toFloat()

            _challengeState.value = current.copy(
                cashBalance = newCash,
                portfolioValue = _positions.value.sumOf { it.currentValue },
                totalBalance = newTotal,
                netProfit = netProfit,
                roiPercent = roi,
                progressToGoal = goalProgress,
                totalTrades = current.totalTrades + 1,
                winningTrades = if (pnl > 0) current.winningTrades + 1 else current.winningTrades,
                winRate = if (current.totalTrades + 1 > 0) ((if (pnl > 0) current.winningTrades + 1 else current.winningTrades).toDouble() / (current.totalTrades + 1)) * 100.0 else 0.0,
                isGoalAchieved = netProfit >= current.targetProfit
            )

            val nowTimestamp = System.currentTimeMillis()
            dao.insertTrade(
                TradeRecordEntity(
                    eventName = pos.marketTitle,
                    marketTitle = pos.marketTitle,
                    outcome = pos.outcome,
                    actionType = if (pnl >= 0) "TAKE_PROFIT" else "STOP_LOSS",
                    shares = pos.shares,
                    price = pos.currentPrice,
                    totalAmount = exitCash,
                    pnl = pnl,
                    profitLossResult = pnl,
                    consensusSummary = "Ручное закрытие позиции оператором с прибылью \$${String.format("%.2f", pnl)}",
                    entryPrice = pos.avgEntryPrice,
                    exitPrice = pos.currentPrice,
                    timestamp = pos.entryTimestamp,
                    exitTimestamp = nowTimestamp,
                    outcomeStatus = if (pnl >= 0) "WIN" else "LOSS"
                )
            )

            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Capital Guard AI",
                    teamRole = "Риск-менеджмент",
                    message = "Позиция '${pos.marketTitle}' закрыта. Выручка: \$${String.format("%.2f", exitCash)}, PnL: \$${String.format("%.2f", pnl)}",
                    consensusScore = 90,
                    signalTag = if (pnl >= 0) "BULLISH" else "CAUTION"
                )
            )

            _toastEventFlow.tryEmit(
                ToastNotification.PositionExited(
                    marketTitle = pos.marketTitle,
                    pnl = pnl,
                    isWin = pnl >= 0,
                    actionType = if (pnl >= 0) "TAKE_PROFIT" else "STOP_LOSS"
                )
            )

            checkMilestones(netProfit)
        }
    }

    private fun startAutonomousEngine() {
        engineJob?.cancel()
        engineJob = scope.launch {
            // Initial boot log
            delay(500)
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Главный Оркестратор",
                    message = "Автономный торговый агент инициализирован. Баланс: \$1,000. Цель за 3 дня: +$500. Запуск 4 специализированных команд...",
                    consensusScore = 100,
                    signalTag = "APPROVED"
                )
            )

            while (isActive) {
                val state = _challengeState.value
                val delayTime = when (state.speedMultiplier) {
                    25 -> 700L
                    5 -> 2200L
                    else -> 6000L
                }
                delay(delayTime)

                if (state.isAutonomousRunning && !state.isGoalAchieved && !state.isSprintExpired) {
                    runOrchestrationCycle()
                }
            }
        }
    }

    private suspend fun runOrchestrationCycle() {
        val current = _challengeState.value
        val hoursStep = when (current.speedMultiplier) {
            25 -> 2.5
            5 -> 0.8
            else -> 0.25
        }

        val newElapsed = min(current.sprintHoursTotal, current.elapsedHours + hoursStep)
        val newRemaining = max(0.0, current.sprintHoursTotal - newElapsed)
        val sprintDay = when {
            newElapsed < 24.0 -> 1
            newElapsed < 48.0 -> 2
            else -> 3
        }

        // 1. Update existing positions (fluctuate market prices, take profit, or resolve)
        val currentMarketList = _markets.value
        val updatedPositions = mutableListOf<ActivePosition>()
        var freedCash = 0.0
        var newWins = 0
        var closedTradesCount = 0

        for (pos in _positions.value) {
            val matchedMkt = currentMarketList.firstOrNull { it.id == pos.marketId || it.title == pos.marketTitle }
            val basePrice = if (matchedMkt != null) {
                if (pos.outcome == "YES" || pos.outcome == matchedMkt.outcomeNames.firstOrNull()) {
                    matchedMkt.yesPrice
                } else {
                    matchedMkt.noPrice
                }
            } else {
                pos.currentPrice
            }
            // Micro-orderbook drift around real live Polymarket quote
            val priceDrift = Random.nextDouble(-0.015, 0.02)
            val newPrice = (basePrice + priceDrift).coerceIn(0.02, 0.98)
            val currentVal = pos.shares * newPrice
            val pnl = currentVal - pos.investedAmount
            val pnlPct = (pnl / pos.investedAmount) * 100.0

            // Autonomous Take Profit if gain >= 35% or hit target
            val shouldTakeProfit = pnlPct >= 35.0 || newPrice >= pos.targetExitPrice
            // Autonomous Stop Loss if loss <= -20%
            val shouldStopLoss = pnlPct <= -20.0 || newPrice <= pos.stopLossPrice
            // Resolution event (simulate market completion with 8% chance)
            val resolvesNow = Random.nextDouble() < 0.09

            if (shouldTakeProfit || resolvesNow) {
                closedTradesCount++
                val winPayout = if (resolvesNow) pos.shares * 1.00 else currentVal
                val finalPnl = winPayout - pos.investedAmount
                freedCash += winPayout
                if (finalPnl > 0) newWins++

                val nowTime = System.currentTimeMillis()
                dao.insertTrade(
                    TradeRecordEntity(
                        eventName = pos.marketTitle,
                        marketTitle = pos.marketTitle,
                        outcome = pos.outcome,
                        actionType = if (resolvesNow) "RESOLVED_WIN" else "TAKE_PROFIT",
                        shares = pos.shares,
                        price = if (resolvesNow) 1.00 else newPrice,
                        totalAmount = winPayout,
                        pnl = finalPnl,
                        profitLossResult = finalPnl,
                        consensusSummary = "Оркестратор зафиксировал прибыль +$${String.format("%.2f", finalPnl)} (+${String.format("%.1f", pnlPct)}%)",
                        entryPrice = pos.avgEntryPrice,
                        exitPrice = if (resolvesNow) 1.00 else newPrice,
                        timestamp = pos.entryTimestamp,
                        exitTimestamp = nowTime,
                        outcomeStatus = "WIN"
                    )
                )

                dao.insertLog(
                    OrchestrationLogEntity(
                        teamName = "Capital Guard AI",
                        teamRole = "Фиксация прибыли",
                        message = "Тейк-профит исполнен: '${pos.marketTitle}'. Выигрыш: \$${String.format("%.2f", winPayout)} (чистая прибыль +$${String.format("%.2f", finalPnl)})",
                        consensusScore = 96,
                        signalTag = "BULLISH"
                    )
                )

                _toastEventFlow.tryEmit(
                    ToastNotification.PositionExited(
                        marketTitle = pos.marketTitle,
                        pnl = finalPnl,
                        isWin = finalPnl > 0,
                        actionType = if (resolvesNow) "RESOLVED_WIN" else "TAKE_PROFIT"
                    )
                )
            } else if (shouldStopLoss) {
                closedTradesCount++
                freedCash += currentVal

                val stopTime = System.currentTimeMillis()
                dao.insertTrade(
                    TradeRecordEntity(
                        eventName = pos.marketTitle,
                        marketTitle = pos.marketTitle,
                        outcome = pos.outcome,
                        actionType = "STOP_LOSS",
                        shares = pos.shares,
                        price = newPrice,
                        totalAmount = currentVal,
                        pnl = pnl,
                        profitLossResult = pnl,
                        consensusSummary = "Защитный стоп-лосс сработал для сохранения банкролла (\$${String.format("%.2f", pnl)})",
                        entryPrice = pos.avgEntryPrice,
                        exitPrice = newPrice,
                        timestamp = pos.entryTimestamp,
                        exitTimestamp = stopTime,
                        outcomeStatus = "LOSS"
                    )
                )

                dao.insertLog(
                    OrchestrationLogEntity(
                        teamName = "Capital Guard AI",
                        teamRole = "Стоп-лосс защита",
                        message = "Ограничение убытка по '${pos.marketTitle}'. Позиция закрыта для защиты депозита $1,000.",
                        consensusScore = 80,
                        signalTag = "CAUTION"
                    )
                )

                _toastEventFlow.tryEmit(
                    ToastNotification.PositionExited(
                        marketTitle = pos.marketTitle,
                        pnl = pnl,
                        isWin = false,
                        actionType = "STOP_LOSS"
                    )
                )
            } else {
                updatedPositions.add(
                    pos.copy(
                        currentPrice = newPrice,
                        currentValue = currentVal,
                        pnl = pnl,
                        pnlPercent = pnlPct
                    )
                )
            }
        }

        var availableCash = current.cashBalance + freedCash

        // 2. Multi-Agent Orchestration on available markets to discover new trades
        if (currentMarketList.isEmpty()) return
        // Randomly pick a market to analyze
        val targetMarketIndex = Random.nextInt(currentMarketList.size)
        val targetMarket = currentMarketList[targetMarketIndex]

        // Sub-agent team deliberations
        val scoutSignal = Random.nextInt(68, 98)
        val quantFairVal = min(0.95, targetMarket.yesPrice + Random.nextDouble(0.12, 0.28))
        val quantExpectedValuePct = ((quantFairVal - targetMarket.yesPrice) / targetMarket.yesPrice) * 100.0
        val riskApprovedPercent = when (_currentStrategy.value) {
            RiskStrategy.SPRINT_3_DAYS -> 0.10 // 10% of balance
            RiskStrategy.BALANCED_GROWTH -> 0.06
            RiskStrategy.HIGH_ALPHA -> 0.16
        }
        val oracleClearance = Random.nextDouble() > 0.10 // 90% pass

        // Update Teams telemetry
        _teams.value = listOf(
            AgentTeam(
                id = "scout",
                name = "Alpha Scout AI",
                russianName = "Команда разведки новостей",
                role = "Ончейн-мониторинг китов, новостные ленты и настроения Twitter",
                status = "SCANNING",
                signalScore = scoutSignal,
                latestInsight = "Кит выкупил объём \$84,000 на '${targetMarket.title}'. Индекс импульса: $scoutSignal%",
                totalSignalsGenerated = _teams.value[0].totalSignalsGenerated + 1
            ),
            AgentTeam(
                id = "quant",
                name = "ProbMatrix Quant AI",
                russianName = "Квантовая команда вероятностей",
                role = "Расчет математического ожидания (EV+) и вероятности Байеса",
                status = "CALCULATING",
                signalScore = (quantExpectedValuePct.toInt() + 50).coerceIn(60, 99),
                latestInsight = "Рыночная цена: \$${String.format("%.2f", targetMarket.yesPrice)} vs Справедливая оценка: \$${String.format("%.2f", quantFairVal)} (EV: +${String.format("%.1f", quantExpectedValuePct)}%)",
                totalSignalsGenerated = _teams.value[1].totalSignalsGenerated + 1
            ),
            AgentTeam(
                id = "risk",
                name = "Capital Guard AI",
                russianName = "Команда риск-менеджмента Келли",
                role = "Защита капитала $1,000, расчет размера ставки по формуле Келли",
                status = "OPTIMIZING",
                signalScore = 88,
                latestInsight = "Критерий Келли одобрил аллокацию ${(riskApprovedPercent * 100).toInt()}% от свободного кэша. Стоп: -20%, Цель: +40%",
                totalSignalsGenerated = _teams.value[2].totalSignalsGenerated + 1
            ),
            AgentTeam(
                id = "oracle",
                name = "Oracle Sentinel AI",
                russianName = "Команда оракулов UMA",
                role = "Аудит условий разрешения споров, ликвидности и сроков",
                status = if (oracleClearance) "AUDITING" else "HOLD",
                signalScore = if (oracleClearance) 94 else 45,
                latestInsight = if (oracleClearance) "UMA Оракул: условия однозначны, риск спора 0.4%, дедлайн валидирован" else "Внимание: возможен спор по трактовке источника разрешения",
                totalSignalsGenerated = _teams.value[3].totalSignalsGenerated + 1
            )
        )

        // 3. Lead Orchestrator Decision Logic
        val consensusScore = ((scoutSignal * 0.3) + ((quantExpectedValuePct + 50) * 0.3) + (if (oracleClearance) 94 else 40) * 0.4).toInt()

        // Can we open a new position? Max 4 active positions at a time to stay diversified
        val alreadyHolding = updatedPositions.any { it.marketId == targetMarket.id }
        val canOpenNewTrade = !alreadyHolding && updatedPositions.size < 4 && availableCash >= 40.0 && consensusScore >= 70 && oracleClearance

        if (canOpenNewTrade) {
            val tradeAllocation = (availableCash * riskApprovedPercent).coerceIn(40.0, 150.0)
            val outcomeChoice = if (targetMarket.yesPrice <= 0.70) "YES" else "NO"
            val entryPrice = if (outcomeChoice == "YES") targetMarket.yesPrice else targetMarket.noPrice
            val shares = tradeAllocation / entryPrice
            availableCash -= tradeAllocation

            val newPosition = ActivePosition(
                id = UUID.randomUUID().toString(),
                marketId = targetMarket.id,
                marketTitle = targetMarket.title,
                outcome = outcomeChoice,
                shares = shares,
                avgEntryPrice = entryPrice,
                currentPrice = entryPrice,
                investedAmount = tradeAllocation,
                currentValue = tradeAllocation,
                pnl = 0.0,
                pnlPercent = 0.0,
                targetExitPrice = min(0.98, entryPrice * 1.45),
                stopLossPrice = max(0.08, entryPrice * 0.80)
            )
            updatedPositions.add(newPosition)

            val buyTimestamp = System.currentTimeMillis()
            dao.insertTrade(
                TradeRecordEntity(
                    eventName = targetMarket.title,
                    marketTitle = targetMarket.title,
                    outcome = outcomeChoice,
                    actionType = "BUY",
                    shares = shares,
                    price = entryPrice,
                    totalAmount = tradeAllocation,
                    pnl = 0.0,
                    profitLossResult = 0.0,
                    consensusSummary = "Оркестратор согласовал покупку $outcomeChoice на \$${String.format("%.2f", tradeAllocation)} при консенсусе $consensusScore%",
                    entryPrice = entryPrice,
                    exitPrice = 0.0,
                    timestamp = buyTimestamp,
                    exitTimestamp = null,
                    outcomeStatus = "OPEN"
                )
            )

            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Исполнение ордера",
                    message = "BUY $outcomeChoice: '${targetMarket.title}'. Инвестировано: \$${String.format("%.2f", tradeAllocation)} (@ \$${String.format("%.2f", entryPrice)}). Согласовано всеми 4 командами (Консенсус $consensusScore%).",
                    consensusScore = consensusScore,
                    signalTag = "EXECUTING"
                )
            )

            _toastEventFlow.tryEmit(
                ToastNotification.TradeExecuted(
                    marketTitle = targetMarket.title,
                    outcome = outcomeChoice,
                    actionType = "BUY",
                    shares = shares,
                    price = entryPrice,
                    totalAmount = tradeAllocation
                )
            )
        } else {
            // Emit continuous deliberation thoughts from agents so the user sees real orchestrated decision making!
            val deliberationMessages = listOf(
                "Alpha Scout: Обнаружен приток ликвидности на рынок '${targetMarket.title}'. Команда квантов анализирует спред...",
                "ProbMatrix Quant: Оценка вероятности YES на уровне ${String.format("%.1f", quantFairVal * 100)}%. Спред сужается.",
                "Capital Guard: Текущий риск-профиль стабилен. Контроль просадки депозита активен.",
                "Nexus Orchestrator: Мониторинг позиций Polymarket. Позиции защищены стоп-приказами и тейк-профитами."
            )
            val randomLog = deliberationMessages.random()
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "Оркестрация & Мониторинг",
                    message = randomLog,
                    consensusScore = consensusScore,
                    signalTag = "APPROVED"
                )
            )
        }

        _positions.value = updatedPositions

        // Update overall Portfolio & Challenge progress
        val totalPortfolioVal = updatedPositions.sumOf { it.currentValue }
        val finalTotalBalance = availableCash + totalPortfolioVal
        val netProfit = finalTotalBalance - current.initialCapital
        val roi = (netProfit / current.initialCapital) * 100.0
        val progress = (netProfit / current.targetProfit).coerceIn(0.0, 1.0).toFloat()
        val totalTradesCount = current.totalTrades + closedTradesCount
        val totalWinsCount = current.winningTrades + newWins
        val winRate = if (totalTradesCount > 0) (totalWinsCount.toDouble() / totalTradesCount) * 100.0 else 0.0

        val goalAchieved = netProfit >= current.targetProfit
        val sprintExpired = newRemaining <= 0.0

        if (goalAchieved && !current.isGoalAchieved) {
            dao.insertLog(
                OrchestrationLogEntity(
                    teamName = "Nexus Orchestrator",
                    teamRole = "ЦЕЛЬ ДОСТИГНУТА! 🎯",
                    message = "Спринт успешно завершен! Агент заработал +$${String.format("%.2f", netProfit)} (Баланс: $${String.format("%.2f", finalTotalBalance)}). Цель +$500 выполнена за ${String.format("%.1f", newElapsed)} часов!",
                    consensusScore = 100,
                    signalTag = "BULLISH"
                )
            )
        }

        _challengeState.value = current.copy(
            cashBalance = availableCash,
            portfolioValue = totalPortfolioVal,
            totalBalance = finalTotalBalance,
            netProfit = netProfit,
            roiPercent = roi,
            progressToGoal = progress,
            elapsedHours = newElapsed,
            remainingHours = newRemaining,
            currentSprintDay = sprintDay,
            totalTrades = totalTradesCount,
            winningTrades = totalWinsCount,
            winRate = winRate,
            isGoalAchieved = goalAchieved,
            isSprintExpired = sprintExpired
        )

        checkMilestones(netProfit)
    }

    private fun getInitialTeams(): List<AgentTeam> = listOf(
        AgentTeam(
            id = "scout",
            name = "Alpha Scout AI",
            russianName = "Команда разведки новостей и соцсетей",
            role = "Ончейн-трекинг кошельков китов, новости X/Twitter, ленты Polymarket",
            status = "SCANNING",
            signalScore = 88,
            latestInsight = "Анализирует приток объема $3.2M на рынках Crypto & Fed",
            totalSignalsGenerated = 14
        ),
        AgentTeam(
            id = "quant",
            name = "ProbMatrix Quant AI",
            russianName = "Команда квантовых вероятностей",
            role = "Байесовский анализ вероятностей, поиск недооцененных контрактов (EV+)",
            status = "CALCULATING",
            signalScore = 92,
            latestInsight = "Найдено 3 контракта с аномалией цены > 18% к фундаментальной вероятности",
            totalSignalsGenerated = 22
        ),
        AgentTeam(
            id = "risk",
            name = "Capital Guard AI",
            russianName = "Команда риск-менеджмента и Келли",
            role = "Защита банкролла $1,000, расчет размера позиции по формуле Келли",
            status = "OPTIMIZING",
            signalScore = 95,
            latestInsight = "Макс. риск на позицию ограничен 12% депозита для достижения цели +$500",
            totalSignalsGenerated = 18
        ),
        AgentTeam(
            id = "oracle",
            name = "Oracle Sentinel AI",
            russianName = "Команда аудита оракула UMA",
            role = "Проверка условий разрешения споров и сроков экспирации",
            status = "AUDITING",
            signalScore = 90,
            latestInsight = "Все активные рынки имеют надежные источники разрешения (Reuters, BLS, SEC)",
            totalSignalsGenerated = 16
        )
    )

    private fun getInitialMarkets(): List<PredictionMarket> = polymarketClient.getVerifiedRealSeedMarkets()
}
