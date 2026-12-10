# AI Prompts & Development Workflow Log (Part 2 — Word Duel)

This log documents the key prompts, architectural guidance, and iterative workflow used with Gemini to design, build, test, and refactor the distributed Word Duel application.

---

## 1. Architecture & Workflow Kickoff Prompt (Phase 0)
> **Prompt Summary:** Established a fresh session with `CS_2026_Final.docx` attached to prevent context drift. Specified a 2-player turn-based terminal Word Duel (*BombParty*-style) completely unrelated to Part 1's card game, built as a multi-module Maven project (`shared-events`, `match-service` on `:8081`, `stats-service` on `:8082`, `terminal-client`) with Java 21, Spring Boot 3, Docker/RabbitMQ, the Free Dictionary Public API, 7+ GoF design patterns, unit + acceptance tests, small iterative commits (~4–7 files each), and a deliberate `v1.0` -> `v2.0` refactoring pass.

**Key Clarifications Agreed Before Coding:**
- Placed `WordDuel/` as a standalone IntelliJ Maven project alongside `CardGame/` inside the `3560 Final Projects` repository.
- Used Windows + Docker Desktop (WSL 2) + IntelliJ bundled Maven + in-memory storage for clean, zero-database setup.

---

## 2. Environment & Infrastructure Troubleshooting Prompts
- **JDK & Docker Setup:** Verified JDK 21 installation alongside JDK 25, determined Windows `AMD64` architecture, enabled hardware virtualization in UEFI/BIOS to resolve `HCS_E_HYPERV_NOT_INSTALLED` for WSL 2, and verified Docker Desktop + RabbitMQ Management UI (`localhost:15672`) and port availability (`5672`, `15672`, `8081`, `8082`).
- **RabbitMQ Conceptual Explanation:** Requested a beginner-friendly explanation of exchanges, routing keys, durable queues, and why asynchronous messaging decouples `match-service` from `stats-service`.

---

## 3. Iterative Implementation Prompts (Commits 1–10 -> `part2-v1.0-pre-refactor`)
- **Commit 1:** Parent `pom.xml`, `docker-compose.yml`, and `shared-events` (`RabbitConstants`, `WordAcceptedEvent`, `MatchFinishedEvent` using **Builder** + 6 unit tests).
- **Commit 2:** `match-service` module with `FreeDictionaryAdapter` (**Adapter**) and `CachingDictionaryProxy` (**Proxy**) + 5 unit tests using `MockRestServiceServer`.
- **Commit 3:** Core `Match`/`Player`/`ScoringMode` models and `WordLengthStrategy` / `ScrabbleScoreStrategy` (**Strategy**) + 5 unit tests.
- **Commit 4:** `WaitingForOpponentState`, `InProgressState`, `FinishedState` (**State**) + 4 unit tests.
- **Commit 5:** `PromptContainsHandler` -> `NotAlreadyUsedHandler` -> `DictionaryLookupHandler` (**Chain of Responsibility**) + 5 unit tests verifying short-circuiting.
- **Commit 6:** `TurnProcessor` / `StandardTurnProcessor` (**Template Method**) and `MatchEventPublisher` for RabbitMQ + 5 Mockito unit tests (verified harmless Java 21 Mockito agent warning).
- **Commit 7:** `MatchServiceApplication`, `MatchManager`, `MatchController`, and 2 Spring Boot `MockMvc` acceptance tests.
- **Commit 8–9:** `stats-service` module with `PlayerRecord`, `PlayerStatsSummary` (**Builder**), `StatsTracker`, `RabbitConfig`, `MatchEventConsumer` (`@RabbitListener`), `StatsController`, 4 unit tests, and 3 `MockMvc` acceptance tests.
- **Commit 10:** `terminal-client` module with `WordDuelFacade` (**Facade**), `GameLoop`, `WordDuelClientApp`, and 3 unit tests. Verified live 2-terminal play + RabbitMQ queues and tagged `part2-v1.0-pre-refactor`.

---

## 4. Refactoring & Documentation Prompts (Commits 11–13 -> `part2-v2.0-refactored`)
- **Commit 11 (`match-service` refactor):** Extracted `MatchRepository` / `InMemoryMatchRepository`, `MatchDtoMapper`, and `@RestControllerAdvice` `GlobalExceptionHandler` (using clean `ErrorResponse` records + `@ResponseStatus`). Verified all 42 tests passed with zero regressions.
- **Commit 12 (`stats-service` & `terminal-client` refactor):** Extracted `StatsRepository` / `InMemoryStatsRepository`, `StatsExceptionHandler`, `ConsoleRenderer`, and `MatchPoller`. Verified all 42 tests passed and tagged `part2-v2.0-refactored`.
