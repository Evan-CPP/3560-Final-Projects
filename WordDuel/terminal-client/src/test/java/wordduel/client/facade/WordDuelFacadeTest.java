package wordduel.client.facade;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wordduel.client.dto.ClientDtos.HallOfFameDto;
import wordduel.client.dto.ClientDtos.MatchView;
import wordduel.client.dto.ClientDtos.PlayerStatsDto;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WordDuelFacadeTest {

    private HttpClient httpClient;
    private WordDuelFacade facade;

    @BeforeEach
    void setUp() {
        httpClient = mock(HttpClient.class);
        facade = new WordDuelFacade(httpClient, new ObjectMapper(),
                "http://localhost:8081", "http://localhost:8082");
    }

    @Test
    @SuppressWarnings("unchecked")
    void createMatchParsesMatchViewFromMatchService() throws Exception {
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(201);
        when(mockResponse.body()).thenReturn("""
                {
                  "id": "WD-1001",
                  "status": "WAITING_FOR_OPPONENT",
                  "scoringMode": "SCRABBLE",
                  "player1Name": "Alice",
                  "player1Hp": 50,
                  "player1MaxHp": 50,
                  "player2Name": null,
                  "player2Hp": 0,
                  "player2MaxHp": 0,
                  "currentTurnPlayerName": "Alice",
                  "currentSyllable": "STR",
                  "turnCount": 0,
                  "usedWords": [],
                  "winnerName": null,
                  "lastActionSummary": "Alice created the match."
                }
                """);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        MatchView match = facade.createMatch("Alice", "SCRABBLE");

        assertEquals("WD-1001", match.id());
        assertEquals("WAITING_FOR_OPPONENT", match.status());
        assertEquals("STR", match.currentSyllable());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getLeaderboardAndHallOfFameParseStatsServiceResponses() throws Exception {
        HttpResponse<String> leaderboardResp = mock(HttpResponse.class);
        when(leaderboardResp.statusCode()).thenReturn(200);
        when(leaderboardResp.body()).thenReturn("""
                [
                  {
                    "playerName": "Alice", "wins": 2, "losses": 0,
                    "winRatePercent": 100.0, "currentStreak": 2, "bestStreak": 2,
                    "totalWordsPlayed": 6, "averageWordLength": 7.5, "totalDamageDealt": 45
                  }
                ]
                """);

        HttpResponse<String> hofResp = mock(HttpResponse.class);
        when(hofResp.statusCode()).thenReturn(200);
        when(hofResp.body()).thenReturn("""
                [
                  {
                    "word": "quartz", "playerName": "Alice", "damageDealt": 24,
                    "wordLength": 6, "scoringMode": "SCRABBLE",
                    "matchId": "WD-1001", "timestamp": "2026-12-10T20:00:00Z"
                  }
                ]
                """);

        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(leaderboardResp, hofResp);

        List<PlayerStatsDto> board = facade.getLeaderboard();
        List<HallOfFameDto> hof = facade.getHallOfFame(5);

        assertEquals(1, board.size());
        assertEquals("Alice", board.get(0).playerName());
        assertEquals(1, hof.size());
        assertEquals("quartz", hof.get(0).word());
    }

    @Test
    @SuppressWarnings("unchecked")
    void serverErrorJsonIsSurfacedAsCleanExceptionMessage() throws Exception {
        HttpResponse<String> errorResp = mock(HttpResponse.class);
        when(errorResp.statusCode()).thenReturn(404);
        when(errorResp.body()).thenReturn("""
                {"error": "Match not found: WD-9999"}
                """);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(errorResp);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> facade.getMatch("WD-9999"));
        assertEquals("Match not found: WD-9999", ex.getMessage());
    }
}
