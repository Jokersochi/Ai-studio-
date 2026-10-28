# Sub-Agent Configurations & Specialized Task Assignments Room Schema

This plan introduces a relational Room database schema to persist sub-agent strategy configurations and their specialized Polymarket task assignments, paired with interactive configuration and task management controls in the AI Swarm tab.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following architectural and UX decisions have been confirmed and govern this implementation:

- **Relational Schema with Foreign Keys**: Sub-agent configurations and specialized task assignments will be stored in two linked Room tables (`sub_agent_configs` and `sub_agent_tasks`) connected via a foreign key with cascading updates/deletes and Room `@Relation` joins.
- **Full Strategy Parameter Suite**: Each sub-agent configuration persists consensus weight, minimum confidence threshold, risk/Kelly allocation cap, target market categories, execution interval, and active/enabled toggle.
- **Interactive AI Swarm Controls**: Users can inspect, toggle, and tune sub-agent parameters and manage specialized task assignments directly from the AI Swarm (Orchestration) tab, with real-time impact on the autonomous trading engine.

---

## 1. Overview & Core Concept

- **What It Does**: Replaces static in-memory sub-agent definitions with a durable, reactive Room persistence layer that tracks each specialized sub-agent's trading strategy parameters and its queue of assigned specialized tasks (e.g., whale wallet tracking, Bayesian EV calculation, Kelly bankroll protection, UMA oracle verification).
- **Target Audience / Persona**: Quantitative prediction market traders running the 72-hour Polymarket sprint challenge who want fine-grained control over how each AI sub-agent contributes to consensus scoring, category filtering, and task execution.
- **Key Value**: Gives users persistent, customizable control over sub-agent behavior—allowing them to weight specific agents higher, restrict agents to high-edge categories, and assign or reprioritize specialized tasks that persist across app restarts.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Zero-State Seed & Live Inspection**: On launch, if no sub-agent records exist in Room, the database automatically seeds the 4 core Polymarket sub-agents (*Alpha Scout AI*, *ProbMatrix Quant AI*, *Capital Guard AI*, and *Oracle Sentinel AI*) along with their default specialized task assignments.
  2. **Sub-Agent Card & Task Queue Display**: In the **Агенты (AI Swarm)** tab, each sub-agent card displays its live status badge, active/paused switch, consensus weight pill, confidence threshold, target market categories, and a list of assigned specialized tasks with priority and execution status indicators.
  3. **Interactive Configuration Editor Modal**: Tapping **"Настроить"** (Configure) on any sub-agent opens a configuration sheet/dialog where the user can adjust the consensus weight slider (`0.05`–`1.00`), minimum signal threshold (`50%`–`95%`), max risk allocation cap (`2%`–`25%`), polling cadence, and target market category chips.
  4. **Task Assignment Management**: Inside the sub-agent card or editor dialog, users can toggle individual specialized tasks between active/paused, cycle task priority (`CRITICAL`, `HIGH`, `NORMAL`), or add a new specialized task assignment (e.g., *"Track CLOB spread anomalies > 4¢ on Macro markets"*) bound to that sub-agent.
- **Visual Identity & Theme**:
  - *Aesthetic Direction*: High-contrast quantitative terminal dark mode aligned with the existing Polymarket Cyber-Quant theme.
  - *Color Palette & Mood*: Deep obsidian surfaces (`#0B0F19` / `#131A2A`) accented by agent-specific semantic hues: Scout Emerald (`#10B981`), Quant Indigo (`#6366F1`), Risk Amber (`#F59E0B`), Oracle Neon Cyan (`#06B6D4`), and Orchestrator Purple (`#A855F7`).
  - *Typography & Hierarchy*: Bold headers for sub-agent titles and signal scores, crisp monospace-style numeric badges for weights/thresholds, and compact scannable rows for task assignments.
  - *Component Styling & Layout*: Material 3 cards with subtle gradient borders, interactive filter chips for Polymarket categories, smooth sliders for weight/threshold tuning, and minimum `48.dp` touch targets on all action buttons and toggles.
- **Interactive Feedback & Motion**: Animated visibility when expanding task lists, immediate reactive state updates via Kotlin `Flow`, and toast confirmation banners when strategy configurations or task assignments are saved.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Relational One-to-Many Schema (`SubAgentConfigEntity` + `SubAgentTaskEntity`)**
  - *Chosen Approach*: Normalize sub-agent configuration parameters into `sub_agent_configs` and specialized tasks into `sub_agent_tasks` with a `ForeignKey(onDelete = CASCADE, onUpdate = CASCADE)` on `agentId`, queried together using a `@Transaction` `@Relation` POJO (`SubAgentWithTasks`).
  - *Why*: Enables efficient indexing by `agentId`, `taskType`, `priority`, and `isEnabled`, avoids JSON string serialization overhead for task updates, and allows single-statement atomic toggles of individual tasks.
  - *Alternatives Considered*: Embedding tasks as a serialized string inside a single table was passed over because it prevents SQL-level filtering and per-task execution metrics.
- **Decision 2: Live Engine Integration**
  - *Chosen Approach*: Wire the autonomous deliberation cycle in the repository directly to the Room-backed sub-agent configurations and active tasks so disabled agents or adjusted consensus weights immediately alter trade entry consensus and position sizing.
  - *Why*: Ensures the database schema is not merely decorative storage, but actively drives the Polymarket trading strategy.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```
┌───────────────────────────────────────────────────────────────────────────┐
│                         AI Swarm / Orchestration UI                       │
│  ┌─────────────────────────┐  ┌────────────────────┐  ┌─────────────────┐ │
│  │ OrchestrationHubView    │  │ SubAgentTeamCard   │  │ SubAgentConfig  │ │
│  │ (Master Nexus + Stream) │─▶│ (Metrics & Tasks)  │─▶│ & Task Dialog   │ │
│  └────────────┬────────────┘  └─────────┬──────────┘  └────────┬────────┘ │
└───────────────┼─────────────────────────┼──────────────────────┼──────────┘
                │                         │                      │
                ▼                         ▼                      ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                            PolyTraderViewModel                            │
│  • subAgentsWithTasks: StateFlow<List<SubAgentWithTasks>>                 │
│  • updateSubAgentConfig(...) / toggleSubAgentActive(...)                  │
│  • addTaskAssignment(...) / toggleTaskStatus(...) / deleteTask(...)       │
└─────────────────────────────────────────┬─────────────────────────────────┘
                                          │
                                          ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                             TraderRepository                              │
│  • Seeds default 4 sub-agents & specialized Polymarket tasks on first run │
│  • Uses active sub-agent weights, thresholds & tasks in trading cycle     │
└───────────────────┬───────────────────────────────────┬───────────────────┘
                    │                                   │
                    ▼                                   ▼
┌───────────────────────────────────────┐ ┌─────────────────────────────────┐
│             SubAgentDao               │ │            TradeDao             │
│ • observeSubAgentsWithTasks(): Flow   │ │ • getAllTrades(): Flow          │
│ • upsertSubAgentConfig / Task         │ │ • getRecentLogs(): Flow         │
│ • updateTaskStatus / Weight / Active  │ │                                 │
└───────────────────┬───────────────────┘ └─────────────────┬───────────────┘
                    │                                       │
                    └───────────────────┬───────────────────┘
                                        ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                        PolyTraderDatabase (Room v5)                       │
│  ┌───────────────────────────┐         ┌───────────────────────────────┐  │
│  │     sub_agent_configs     │ 1     * │        sub_agent_tasks        │  │
│  │ PK: agentId               │────────▶│ PK: taskId (autoGenerate)     │  │
│  │ • name, russianName, role │         │ FK: agentId -> sub_agent_...  │  │
│  │ • isEnabled               │         │ • taskTitle, taskDescription  │  │
│  │ • consensusWeight         │         │ • taskType, targetCategory    │  │
│  │ • minConfidenceThreshold  │         │ • priority, status, isEnabled │  │
│  │ • maxPositionCapPercent   │         │ • executionIntervalSec        │  │
│  │ • targetCategoriesCsv     │         │ • lastExecutedAt, runsCount   │  │
│  │ • pollingIntervalSec      │         └───────────────────────────────┘  │
│  └───────────────────────────┘                                            │
└───────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

1. **`SubAgentConfigEntity` (`tableName = "sub_agent_configs"`)**:
   - `agentId: String` (`@PrimaryKey`, e.g., `"scout"`, `"quant"`, `"risk"`, `"oracle"`)
   - `name: String` & `russianName: String`
   - `role: String` (Core specialization summary)
   - `status: String` (`"SCANNING"`, `"CALCULATING"`, `"OPTIMIZING"`, `"AUDITING"`, `"PAUSED"`)
   - `isEnabled: Boolean` (Whether this sub-agent participates in autonomous consensus)
   - `consensusWeight: Double` (Weight in `[0.05..1.0]` used when computing weighted multi-agent consensus)
   - `minConfidenceThreshold: Int` (Minimum signal score `50..95` required to approve a trade)
   - `maxPositionCapPercent: Double` (Agent-level Kelly position cap `0.02..0.25`)
   - `targetCategories: String` (Comma-separated Polymarket categories this agent monitors, e.g., `"Crypto,Macro & Fed,Tech & AI"`)
   - `pollingIntervalSec: Int` (Cycle evaluation frequency in seconds)
   - `signalScore: Int`, `latestInsight: String`, `totalSignalsGenerated: Int`, `accuracyRate: Double`, `updatedAt: Long`

2. **`SubAgentTaskEntity` (`tableName = "sub_agent_tasks"`)**:
   - `taskId: Long` (`@PrimaryKey(autoGenerate = true)`)
   - `agentId: String` (Indexed Foreign Key referencing `SubAgentConfigEntity.agentId` with `CASCADE` on delete/update)
   - `taskCode: String` (Identifier such as `"WHALE_FLOW_SCAN"`, `"BAYESIAN_EV_CALC"`, `"KELLY_DRAWDOWN_GUARD"`, `"UMA_DISPUTE_AUDIT"`)
   - `taskTitle: String` (Human-readable specialized task title)
   - `taskDescription: String` (Detailed execution rule for the Polymarket strategy)
   - `taskType: String` (`"SIGNAL_HARVEST"`, `"PROBABILITY_MODEL"`, `"RISK_CONTROL"`, `"ORACLE_VERIFICATION"`)
   - `targetCategory: String` (`"ALL"`, `"Crypto"`, `"Macro & Fed"`, `"Tech & AI"`, `"Politics & Geopolitics"`)
   - `priority: Int` (`1` = Critical, `2` = High, `3` = Normal)
   - `isEnabled: Boolean` (Whether this specific task assignment is active)
   - `executionStatus: String` (`"ACTIVE"`, `"QUEUED"`, `"COMPLETED"`, `"PAUSED"`)
   - `lastOutputSummary: String` (Latest telemetry output produced by this task)
   - `completedRunsCount: Int`, `lastExecutedTimestamp: Long`

3. **`SubAgentWithTasks` (`@Transaction` Relation Model)**:
   - Combines `@Embedded val config: SubAgentConfigEntity` with `@Relation(parentColumn = "agentId", entityColumn = "agentId") val tasks: List<SubAgentTaskEntity>` and provides a converter to keep `AgentTeam` compatibility across all existing UI components.

### Interactive Component & State Mapping

- **Sub-Agent Toggle Switch**: Toggling the switch on `SubAgentTeamCard` calls `viewModel.setSubAgentEnabled(agentId, enabled)`, updating `sub_agent_configs` in Room and recalculating active swarm consensus weights.
- **Configuration & Task Modal (`SubAgentConfigModal`)**:
  - Sliders for `consensusWeight`, `minConfidenceThreshold`, and `maxPositionCapPercent` validate bounds and persist via `SubAgentDao.updateSubAgentConfig(...)`.
  - Category filter chips toggle categories in `targetCategories`.
  - Task Assignment section lists all `SubAgentTaskEntity` rows for that agent with individual enable/disable checkboxes, priority cycle badges, delete action, and an **"Add Specialized Task"** form (`taskTitle`, `taskType`, `targetCategory`, `priority`).
- **Autonomous Cycle Integration**: During each orchestration cycle in `TraderRepository`, the engine reads active `SubAgentWithTasks`, filters markets by enabled agents' `targetCategories`, computes weighted consensus using each agent's `consensusWeight` and `minConfidenceThreshold`, increments `completedRunsCount` on active tasks, and records the active task telemetry into `OrchestrationLogEntity`.
