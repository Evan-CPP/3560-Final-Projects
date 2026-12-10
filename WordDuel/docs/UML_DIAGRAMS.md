# Word Duel — Architecture & UML Diagrams

All diagrams use **Mermaid** so they render natively on GitHub and in IntelliJ IDEA's Markdown preview.

---

## 1. Distributed System Architecture Diagram

```mermaid
flowchart LR
    subgraph Clients["Terminal Clients (Stateless CLI)"]
        P1["Player 1 Terminal<br/>WordDuelClientApp"]
        P2["Player 2 Terminal<br/>WordDuelClientApp"]
    end

    subgraph MatchSvc["match-service (:8081)"]
        MC["MatchController<br/>(REST API)"]
        MM["MatchManager &amp;<br/>StandardTurnProcessor"]
        DP["CachingDictionaryProxy<br/>-&gt; FreeDictionaryAdapter"]
        MR[("InMemoryMatchRepository<br/>(Active Matches, HP, Turns)")]
        PUB["MatchEventPublisher"]
    end

    subgraph Broker["RabbitMQ Broker (Docker :5672 / UI :15672)"]
        EX{{"Topic Exchange<br/>wordduel.events"}}
        Q1[/"Queue:<br/>wordduel.stats.word-accepted"/]
        Q2[/"Queue:<br/>wordduel.stats.match-finished"/]
    end

    subgraph StatsSvc["stats-service (:8082)"]
        CON["MatchEventConsumer<br/>(@RabbitListener)"]
        ST["StatsTracker"]
        SR[("InMemoryStatsRepository<br/>(Records &amp; Hall of Fame)")]
        SC["StatsController<br/>(Read-Only REST API)"]
    end

    EXT(("Public API:<br/>Free Dictionary API<br/>api.dictionaryapi.dev"))

    P1 & P2 -- "HTTP REST (:8081)<br/>Create / Join / Poll / Submit" --> MC
    P1 & P2 -- "HTTP REST (:8082)<br/>Leaderboard / Stats / Hall of Fame" --> SC

    MC --> MM
    MM --> MR
    MM --> DP
    DP -- "HTTPS GET /en/{word}<br/>(on cache miss)" --> EXT
    MM --> PUB

    PUB -- "routing key:<br/>match.word.accepted" --> EX
    PUB -- "routing key:<br/>match.finished" --> EX
    EX --> Q1
    EX --> Q2

    Q1 --> CON
    Q2 --> CON
    CON --> ST
    ST --> SR
    SC --> ST
```

---

## 2. Core Class Diagram (Highlighting All 8 GoF Design Patterns)

```mermaid
classDiagram
    direction TB

    class WordDuelFacade {
        <<Facade - terminal-client>>
        +createMatch(player, mode) MatchView
        +joinMatch(id, player) MatchView
        +getMatch(id) MatchView
        +submitWord(id, player, word) SubmitWordResponse
        +getLeaderboard() List~PlayerStatsDto~
        +getPlayerStats(name) PlayerStatsDto
        +getHallOfFame(limit) List~HallOfFameDto~
    }

    class MatchController {
        -MatchManager matchManager
        -MatchDtoMapper mapper
    }

    class MatchManager {
        -MatchRepository matchRepository
        -TurnProcessor turnProcessor
    }

    class MatchRepository {
        <<interface>>
        +nextMatchId() String
        +save(Match)
        +findById(String) Optional~Match~
    }

    class TurnProcessor {
        <<Template Method>>
        +processTurn(Match, player, word) TurnResult
        #validateWord(Match, word)* ValidationResult
        #calculateDamage(Match, word)* int
        #pickNextSyllable(prev)* String
        #publishEvents(...)*
    }

    class StandardTurnProcessor {
        -WordValidationHandler validationChain
        -Map~ScoringMode, ScoringStrategy~ strategies
        -MatchEventPublisher eventPublisher
    }

    class Match {
        -String id
        -Player player1
        -Player player2
        -MatchState state
        +join(Player)
    }

    class MatchState {
        <<State>>
        +getStatusName() String
        +handleJoin(Match, Player)
        +assertCanSubmitWord(Match, player)
        +checkMatchCompletion(Match)
    }

    class ScoringStrategy {
        <<Strategy>>
        +getMode() ScoringMode
        +calculateDamage(word) int
    }

    class WordValidationHandler {
        <<Chain Responsibility of>>
        -WordValidationHandler next
        +setNext(WordValidationHandler)
        +validate(Match, word)* ValidationResult
    }

    class DictionaryClient {
        <<interface>>
        +lookup(word) Optional~DictionaryWord~
    }

    class CachingDictionaryProxy {
        <<Proxy>>
        -DictionaryClient delegate
        -Map cache
    }

    class FreeDictionaryAdapter {
        <<Adapter>>
        -RestClient restClient
    }

    class WordAcceptedEvent {
        <<Builder - shared-events>>
        +builder() Builder
    }

    class MatchFinishedEvent {
        <<Builder - shared-events>>
        +builder() Builder
    }

    class PlayerStatsSummary {
        <<Builder - stats-service>>
        +builder() Builder
    }

    WordDuelFacade ..> MatchController : HTTP 8081
    MatchController --> MatchManager
    MatchManager --> MatchRepository
    MatchManager --> TurnProcessor
    TurnProcessor <|-- StandardTurnProcessor
    Match o-- MatchState
    StandardTurnProcessor --> ScoringStrategy
    StandardTurnProcessor --> WordValidationHandler
    WordValidationHandler --> DictionaryClient
    DictionaryClient <|.. CachingDictionaryProxy
    DictionaryClient <|.. FreeDictionaryAdapter
    CachingDictionaryProxy o-- FreeDictionaryAdapter
    StandardTurnProcessor ..> WordAcceptedEvent : builds and publishes
    StandardTurnProcessor ..> MatchFinishedEvent : builds and publishes
```

---

## 3. Sequence Diagram — End-to-End Turn & Asynchronous RabbitMQ Flow

```mermaid
sequenceDiagram
    actor Alice as Player 1 (CLI)
    participant Facade as WordDuelFacade
    participant MC as MatchController (:8081)
    participant TP as StandardTurnProcessor
    participant Chain as Validation Chain
    participant Proxy as CachingDictionaryProxy
    participant DictAPI as Free Dictionary API
    participant RMQ as RabbitMQ (wordduel.events)
    participant Stats as MatchEventConsumer (:8082)

    Alice->>Facade: submitWord("WD-1001", "Alice", "astronaut")
    Facade->>MC: POST /api/matches/WD-1001/submit
    MC->>TP: processTurn(match, "Alice", "astronaut")
    TP->>TP: MatchState.assertCanSubmitWord()
    TP->>Chain: validate(match, "astronaut")
    Chain->>Chain: PromptContainsHandler ("STR" OK)
    Chain->>Chain: NotAlreadyUsedHandler (Not used OK)
    Chain->>Proxy: lookup("astronaut")
    alt Cache Miss
        Proxy->>DictAPI: GET /api/v2/entries/en/astronaut
        DictAPI-->>Proxy: 200 OK (JSON definitions)
        Proxy->>Proxy: Store in ConcurrentHashMap
    end
    Proxy-->>Chain: DictionaryWord("astronaut", "noun", ...)
    Chain-->>TP: ValidationResult.ok
    TP->>TP: ScoringStrategy.calculateDamage("astronaut")
    TP->>TP: Apply damage to Bob, switch turn, rotate syllable
    TP--)RMQ: Publish WordAcceptedEvent (async, non-blocking)
    Note over TP,RMQ: If Bob reaches 0 HP, also publish MatchFinishedEvent
    TP-->>MC: TurnResult + updated MatchView
    MC-->>Facade: 200 OK JSON
    Facade-->>Alice: Display damage, definition & new HP

    RMQ-->>Stats: Deliver WordAcceptedEvent from queue
    Stats->>Stats: StatsTracker updates PlayerRecord & Hall of Fame
```
