package wordduel.client.facade;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import wordduel.client.dto.ClientDtos.*;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * FACADE PATTERN:
 * Provides a single, simple Java interface over both distributed microservices:
 * - match-service (:8081) for live gameplay
 * - stats-service (:8082) for leaderboards, player stats, and Hall of Fame
 */
public class WordDuelFacade {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String matchBaseUrl;
    private final String statsBaseUrl;

    public WordDuelFacade() {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(),
                new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false),
                "http://localhost:8081",
                "http://localhost:8082"
        );
    }

    public WordDuelFacade(HttpClient httpClient, ObjectMapper objectMapper,
                          String matchBaseUrl, String statsBaseUrl) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.matchBaseUrl = matchBaseUrl;
        this.statsBaseUrl = statsBaseUrl;
    }

    public MatchView createMatch(String playerName, String scoringMode) {
        String body = toJson(Map.of("playerName", playerName, "scoringMode", scoringMode));
        String response = sendPost(matchBaseUrl + "/api/matches", body);
        return fromJson(response, MatchView.class);
    }

    public MatchView joinMatch(String matchId, String playerName) {
        String body = toJson(Map.of("playerName", playerName));
        String response = sendPost(matchBaseUrl + "/api/matches/" + encode(matchId) + "/join", body);
        return fromJson(response, MatchView.class);
    }

    public MatchView getMatch(String matchId) {
        String response = sendGet(matchBaseUrl + "/api/matches/" + encode(matchId));
        return fromJson(response, MatchView.class);
    }

    public SubmitWordResponse submitWord(String matchId, String playerName, String word) {
        String body = toJson(Map.of("playerName", playerName, "word", word));
        String response = sendPost(matchBaseUrl + "/api/matches/" + encode(matchId) + "/submit", body);
        return fromJson(response, SubmitWordResponse.class);
    }

    public List<PlayerStatsDto> getLeaderboard() {
        String response = sendGet(statsBaseUrl + "/api/leaderboard");
        return fromJsonList(response, new TypeReference<>() {});
    }

    public PlayerStatsDto getPlayerStats(String playerName) {
        String response = sendGet(statsBaseUrl + "/api/players/" + encode(playerName) + "/stats");
        return fromJson(response, PlayerStatsDto.class);
    }

    public List<HallOfFameDto> getHallOfFame(int limit) {
        String response = sendGet(statsBaseUrl + "/api/hall-of-fame?limit=" + limit);
        return fromJsonList(response, new TypeReference<>() {});
    }

    private String sendGet(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        return execute(request);
    }

    private String sendPost(String url, String jsonBody) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return execute(request);
    }

    private String execute(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new RuntimeException(extractErrorMessage(response.body(), response.statusCode()));
            }
            return response.body();
        } catch (IOException e) {
            throw new RuntimeException("Could not reach service at " + request.uri().getAuthority()
                    + ". Is it running?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request interrupted", e);
        }
    }

    private String extractErrorMessage(String body, int statusCode) {
        try {
            JsonNode node = objectMapper.readTree(body);
            if (node.has("error")) {
                return node.get("error").asText();
            }
        } catch (Exception ignored) {
        }
        return "Server returned HTTP " + statusCode;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize request", e);
        }
    }

    private <T> T fromJson(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse server response", e);
        }
    }

    private <T> T fromJsonList(String json, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse server list response", e);
        }
    }

    private String encode(String segment) {
        return URLEncoder.encode(segment.trim(), StandardCharsets.UTF_8);
    }
}
