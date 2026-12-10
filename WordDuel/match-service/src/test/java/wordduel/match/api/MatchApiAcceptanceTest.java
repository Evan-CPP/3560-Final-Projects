package wordduel.match.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import wordduel.events.WordAcceptedEvent;
import wordduel.match.dictionary.DictionaryClient;
import wordduel.match.messaging.MatchEventPublisher;
import wordduel.match.model.DictionaryWord;

import java.util.Locale;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MatchApiAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DictionaryClient dictionaryClient;

    @MockitoBean
    private MatchEventPublisher eventPublisher;

    @Test
    void fullHttpLifecycleCreateJoinSubmitValidAndInvalidWords() throws Exception {
        // 1. Alice creates a match
        MvcResult createResult = mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"playerName": "Alice", "scoringMode": "WORD_LENGTH"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING_FOR_OPPONENT"))
                .andExpect(jsonPath("$.player1Name").value("Alice"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String matchId = createdJson.get("id").asText();
        String initialSyllable = createdJson.get("currentSyllable").asText();

        // 2. Bob joins the match
        mockMvc.perform(post("/api/matches/{id}/join", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"playerName": "Bob"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.player2Name").value("Bob"))
                .andExpect(jsonPath("$.currentTurnPlayerName").value("Alice"));

        // 3. Alice submits a valid word containing the current syllable
        String validWord = "super" + initialSyllable.toLowerCase(Locale.ROOT) + "ing";
        when(dictionaryClient.lookup(anyString()))
                .thenReturn(Optional.of(new DictionaryWord(validWord, "noun", "A test dictionary word.")));

        mockMvc.perform(post("/api/matches/{id}/submit", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {"playerName": "Alice", "word": "%s"}
                                """, validWord)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turnResult.accepted").value(true))
                .andExpect(jsonPath("$.turnResult.damageDealt").value(validWord.length()))
                .andExpect(jsonPath("$.match.player2Hp").value(50 - validWord.length()))
                .andExpect(jsonPath("$.match.currentTurnPlayerName").value("Bob"));

        verify(eventPublisher).publishWordAccepted(any(WordAcceptedEvent.class));

        // 4. Alice tries to play out of turn -> HTTP 409 Conflict
        mockMvc.perform(post("/api/matches/{id}/submit", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"playerName": "Alice", "word": "anything"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("Bob's turn")));

        // 5. Polling GET /api/matches/{id} reflects updated state
        mockMvc.perform(get("/api/matches/{id}", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turnCount").value(1))
                .andExpect(jsonPath("$.currentTurnPlayerName").value("Bob"));
    }

    @Test
    void unknownMatchIdReturns404NotFound() throws Exception {
        mockMvc.perform(get("/api/matches/WD-9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("Match not found")));
    }
}
