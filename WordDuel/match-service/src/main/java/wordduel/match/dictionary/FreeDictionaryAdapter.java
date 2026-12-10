package wordduel.match.dictionary;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import wordduel.match.model.DictionaryWord;

import java.util.Locale;
import java.util.Optional;

/**
 * ADAPTER PATTERN:
 * Translates the external Free Dictionary API's nested JSON array response
 * into our clean internal DictionaryWord domain object, handling 404s gracefully.
 */
@Component("freeDictionaryAdapter")
public class FreeDictionaryAdapter implements DictionaryClient {

    private static final Logger log = LoggerFactory.getLogger(FreeDictionaryAdapter.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public FreeDictionaryAdapter(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${wordduel.dictionary.base-url:https://api.dictionaryapi.dev/api/v2/entries/en}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<DictionaryWord> lookup(String word) {
        if (word == null || word.isBlank()) {
            return Optional.empty();
        }

        String normalized = word.trim().toLowerCase(Locale.ROOT);
        try {
            String rawJson = restClient.get()
                    .uri("/{word}", normalized)
                    .retrieve()
                    .body(String.class);

            return parseResponse(rawJson, normalized);
        } catch (HttpClientErrorException.NotFound e) {
            // The Free Dictionary API returns HTTP 404 when a word does not exist.
            return Optional.empty();
        } catch (RestClientException e) {
            log.warn("Dictionary API lookup failed for '{}': {}", normalized, e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<DictionaryWord> parseResponse(String rawJson, String fallbackWord) {
        if (rawJson == null || rawJson.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            if (!root.isArray() || root.isEmpty()) {
                return Optional.empty();
            }

            JsonNode firstEntry = root.get(0);
            String resolvedWord = firstEntry.path("word").asText(fallbackWord);
            String partOfSpeech = "unknown";
            String definition = "No definition available.";

            JsonNode meanings = firstEntry.path("meanings");
            if (meanings.isArray() && !meanings.isEmpty()) {
                JsonNode firstMeaning = meanings.get(0);
                partOfSpeech = firstMeaning.path("partOfSpeech").asText(partOfSpeech);

                JsonNode definitions = firstMeaning.path("definitions");
                if (definitions.isArray() && !definitions.isEmpty()) {
                    definition = definitions.get(0).path("definition").asText(definition);
                }
            }

            return Optional.of(new DictionaryWord(resolvedWord, partOfSpeech, definition));
        } catch (Exception e) {
            log.warn("Failed to parse Dictionary API response for '{}': {}", fallbackWord, e.getMessage());
            return Optional.empty();
        }
    }
}
