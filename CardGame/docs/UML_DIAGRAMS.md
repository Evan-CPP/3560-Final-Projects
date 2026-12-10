# SpireLite — UML Diagrams

All diagrams below are written in **Mermaid** and render automatically on GitHub and inside IntelliJ IDEA's Markdown preview.

---

## 1. Use Case Diagram

```mermaid
flowchart LR
    Player(["Player"])

    subgraph SpireLite ["SpireLite Terminal Deck-Builder"]
        UC1(("UC-1: Play Card\n(play <#>)"))
        UC2(("UC-2: Undo Turn Action\n(undo)"))
        UC3(("UC-3: End Turn &\nResolve Enemy AI (end)"))
        UC4(("UC-4: Draft or Upgrade Reward\n(pick / upgrade / skip)"))
        UC5(("UC-5: Save & Load Checkpoint\n(save / load)"))
        UC6(("UC-6: Inspect Deck / Help / Quit\n(deck / help / quit)"))
        UC7(("Trigger Passive Relics &\nLog Combat Telemetry"))
    end

    Player --> UC1
    Player --> UC2
    Player --> UC3
    Player --> UC4
    Player --> UC5
    Player --> UC6

    UC1 -. "<<include>>" .-> UC7
    UC3 -. "<<include>>" .-> UC7
    UC3 -. "<<extend>> on Enemy Defeated" .-> UC4
```

---

## 2. Class Diagram (Refactored Architecture & 8 GoF Patterns)

```mermaid
classDiagram
    direction TB

    %% --- IO & Refactored Layer ---
    class ConsoleIO {
        <<interface>>
        +readLine() String
        +println(String) void
        +print(String) void
    }
    class StandardConsoleIO
    class InputParser {
        +parse(String) ParsedCommand
    }
    class ParsedCommand {
        <<record>>
        +type() CommandType
        +primaryIndex() Integer
        +secondaryArg() String
        +isGlobal() boolean
    }
    class ConsoleRenderer {
        +renderWelcome() void
        +renderPlayerTurn(...) void
        +renderRewardDraft(...) void
        +renderGameOver(...) void
        +renderDeck(...) void
        +renderHelp() void
    }

    %% --- Core Engine & Combatants ---
    class GameEngine {
        -ConsoleIO io
        -ConsoleRenderer renderer
        -InputParser inputParser
        -EncounterCatalog encounterCatalog
        -CardRegistry cardRegistry
        -EventBus eventBus
        -CommandHistory commandHistory
        -SaveManager saveManager
        -GameState currentState
        +run() void
        +processInput(String) void
        +saveCheckpoint() void
        +loadCheckpoint() boolean
    }
    class Combatant {
        <<abstract>>
        -String name
        -int maxHp
        -int hp
        -int block
        +takeDamage(int) int
        +gainBlock(int) void
        +heal(int) int
        +applyStatus(StatusEffect, int) void
    }
    class Player {
        -int maxEnergy
        -int energy
        -DeckManager deckManager
        +startTurn() void
        +endTurn() void
    }
    class Enemy {
        -EnemyAI ai
        -EnemyIntent currentIntent
        +executeIntent(Combatant) int
        +advanceIntent() void
    }
    class DeckManager {
        +startEncounter() void
        +drawCards(int) int
        +discardHand() void
    }
    class DamageCalculator {
        <<utility>>
        +calculateDamage(int, int, Combatant)$ int
        +applyDamage(int, int, Combatant)$ int
    }

    %% --- Pattern 1, 2, 3: Prototype, Composite, Decorator ---
    class Card {
        <<interface - Prototype>>
        +getName() String
        +getCost() int
        +play(Player, Enemy, int, int) void
        +copy() Card
    }
    class BaseCard
    class CardRegistry {
        +create(String) Card
        +createStarterDeck() List~Card~
        +draftRewardChoices(int, Random) List~Card~
    }
    class CardEffect {
        <<interface - Composite>>
        +apply(Player, Enemy, int, int) void
    }
    class CompositeEffect {
        -List~CardEffect~ effects
    }
    class DealDamageEffect
    class GainBlockEffect
    class DrawCardEffect
    class ApplyVulnerableEffect
    class CardDecorator {
        <<abstract - Decorator>>
        #Card wrappedCard
    }
    class DamageBoostDecorator
    class BlockBoostDecorator
    class CostReductionDecorator

    %% --- Pattern 4: Command ---
    class GameCommand {
        <<interface - Command>>
        +execute() void
        +undo() void
        +isUndoable() boolean
    }
    class PlayCardCommand
    class EndTurnCommand
    class CommandHistory {
        -Deque~GameCommand~ undoStack
        +executeCommand(GameCommand) void
        +undoLast() Optional~GameCommand~
    }

    %% --- Pattern 5: State ---
    class GameState {
        <<interface - State>>
        +getStateName() String
        +requiresInput() boolean
        +render(GameEngine) void
        +handleCommand(GameEngine, ParsedCommand) void
    }
    class PlayerTurnState
    class EnemyTurnState
    class RewardDraftState
    class GameOverState

    %% --- Pattern 6: Strategy ---
    class EnemyAI {
        <<interface - Strategy>>
        +chooseIntent(Enemy, int) EnemyIntent
    }
    class AggressiveAI
    class DefensiveAI
    class PatternCycleAI
    class EncounterCatalog {
        +createEncounter(int) Enemy
    }

    %% --- Pattern 7: Observer ---
    class EventBus {
        +subscribe(GameEventListener) void
        +publish(GameEvent) void
    }
    class GameEventListener {
        <<interface - Observer>>
        +onEvent(GameEvent) void
    }
    class CombatLogListener
    class RelicListener
    class StatsTrackerListener

    %% --- Pattern 8: Memento ---
    class GameMemento {
        <<Memento>>
        +capture(...)$ GameMemento
        +restorePlayer(Player) void
        +restoreEnemy(Enemy) void
    }
    class SaveManager {
        <<Caretaker>>
        -Deque~GameMemento~ checkpoints
        +save(GameMemento) void
        +loadLatest() GameMemento
    }

    %% --- Relationships ---
    ConsoleIO <|.. StandardConsoleIO
    ConsoleRenderer --> ConsoleIO
    InputParser ..> ParsedCommand

    GameEngine --> ConsoleIO
    GameEngine --> ConsoleRenderer
    GameEngine --> InputParser
    GameEngine --> EncounterCatalog
    GameEngine --> CardRegistry
    GameEngine --> Player
    GameEngine --> Enemy
    GameEngine --> GameState
    GameEngine --> CommandHistory
    GameEngine --> EventBus
    GameEngine --> SaveManager

    Combatant <|-- Player
    Combatant <|-- Enemy
    Player *-- DeckManager
    DeckManager o-- Card

    Card <|.. BaseCard
    Card <|.. CardDecorator
    CardDecorator o-- Card
    CardDecorator <|-- DamageBoostDecorator
    CardDecorator <|-- BlockBoostDecorator
    CardDecorator <|-- CostReductionDecorator
    CardRegistry o-- Card

    BaseCard --> CardEffect
    CardEffect <|.. CompositeEffect
    CardEffect <|.. DealDamageEffect
    CardEffect <|.. GainBlockEffect
    CardEffect <|.. DrawCardEffect
    CardEffect <|.. ApplyVulnerableEffect
    CompositeEffect o-- CardEffect
    DealDamageEffect ..> DamageCalculator
    Enemy ..> DamageCalculator

    Enemy --> EnemyAI
    EnemyAI <|.. AggressiveAI
    EnemyAI <|.. DefensiveAI
    EnemyAI <|.. PatternCycleAI
    EncounterCatalog ..> Enemy

    GameCommand <|.. PlayCardCommand
    GameCommand <|.. EndTurnCommand
    CommandHistory o-- GameCommand

    GameState <|.. PlayerTurnState
    GameState <|.. EnemyTurnState
    GameState <|.. RewardDraftState
    GameState <|.. GameOverState

    EventBus o-- GameEventListener
    GameEventListener <|.. CombatLogListener
    GameEventListener <|.. RelicListener
    GameEventListener <|.. StatsTrackerListener

    SaveManager o-- GameMemento
    GameEngine ..> GameMemento
```

---

## 3. State Diagram (Game Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> PlayerTurnState : Start Floor 1 (Goblin Raider)

    PlayerTurnState --> PlayerTurnState : play <#> / undo / save / load / deck / help
    PlayerTurnState --> EnemyTurnState : end (EndTurnCommand)
    PlayerTurnState --> RewardDraftState : Enemy HP == 0 (Floor 1 or 2)
    PlayerTurnState --> GameOverState : Enemy HP == 0 (Floor 3 - Victory)

    EnemyTurnState --> PlayerTurnState : Player alive (next turn)
    EnemyTurnState --> GameOverState : Player HP == 0 (Defeat)

    RewardDraftState --> RewardDraftState : save / load / deck / help
    RewardDraftState --> PlayerTurnState : pick <1-3> / upgrade / skip (Next Floor)

    PlayerTurnState --> [*] : quit
    RewardDraftState --> [*] : quit
    GameOverState --> [*] : Render Final Summary & Stop
```

---

## 4. Sequence Diagram (Request-to-Response Flow: `play 1` and `end`)

```mermaid
sequenceDiagram
    actor User
    participant IO as ConsoleIO
    participant Engine as GameEngine
    participant Parser as InputParser
    participant State as PlayerTurnState
    participant History as CommandHistory
    participant Cmd as PlayCardCommand
    participant Calc as DamageCalculator
    participant Bus as EventBus
    participant Renderer as ConsoleRenderer

    User->>IO: Types "play 1"
    IO-->>Engine: readLine() returns "play 1"
    Engine->>Parser: parse("play 1")
    Parser-->>Engine: ParsedCommand(PLAY, index=1)
    Engine->>State: handleCommand(engine, command)
    State->>History: executeCommand(PlayCardCommand)
    History->>Cmd: execute()
    Note over Cmd: Captures pre-play snapshot for undo
    Cmd->>Calc: applyDamage(baseDamage, bonusDamage, enemy)
    Calc-->>Cmd: actualHpLost
    Cmd->>Bus: publish(CARD_PLAYED) & publish(DAMAGE_DEALT)
    Bus-->>IO: CombatLogListener prints [LOG] lines
    Note over Bus: StatsTrackerListener increments stats
    History-->>State: Pushed onto undoStack
    Engine->>Renderer: renderPlayerTurn(...)
    Renderer->>IO: Prints updated HUD & Hand
    IO-->>User: Displays updated combat state
```