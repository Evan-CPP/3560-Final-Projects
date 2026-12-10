package wordduel.stats.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.stats.messaging.MatchEventConsumer;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StatsApiAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MatchEventConsumer eventConsumer;

    @Test
    void consumingEventsUpdatesLeaderboardPlayerStatsAndHallOfFameEndpoints() throws Exception {
        // Simulate RabbitMQ delivering a WordAcceptedEvent and MatchFinishedEvent
        eventConsumer.onWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-6001")
                .playerName("Alice")
                .word("astronaut")
                .syllablePrompt("STR")
                .damageDealt(9)
                .scoringMode("WORD_LENGTH")
                .build());

        eventConsumer.onMatchFinished(MatchFinishedEvent.builder()
                .matchId("WD-6001")
                .winnerName("Alice")
                .loserName("Bob")
                .totalTurns(5)
                .scoringMode("WORD_LENGTH")
                .build());

        // 1. Verify GET /api/leaderboard
        mockMvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].playerName").value("Alice"))
                .andExpect(jsonPath("$[0].wins").value(1))
                .andExpect(jsonPath("$[1].playerName").value("Bob"))
                .andExpect(jsonPath("$[1].losses").value(1));

        // 2. Verify GET /api/players/{name}/stats
        mockMvc.perform(get("/api/players/Alice/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playerName").value("Alice"))
                .andExpect(jsonPath("$.totalWordsPlayed").value(1))
                .andExpect(jsonPath("$.totalDamageDealt").value(9));

        // 3. Verify GET /api/hall-of-fame
        mockMvc.perform(get("/api/hall-of-fame").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].word").value("astronaut"))
                .andExpect(jsonPath("$[0].playerName").value("Alice"))
                .andExpect(jsonPath("$[0].damageDealt").value(9));
    }

    @Test
    void unknownPlayerReturns404NotFound() throws Exception {
        mockMvc.perform(get("/api/players/GhostPlayer/stats"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("No stats recorded")));
    }

    @Test
    void emptyLeaderboardAndHallOfFameReturnEmptyArrays() throws Exception {
        mockMvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/hall-of-fame"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
