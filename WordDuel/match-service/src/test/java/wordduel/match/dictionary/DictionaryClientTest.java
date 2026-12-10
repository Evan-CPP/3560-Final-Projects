package wordduel.match.dictionary;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import wordduel.match.model.DictionaryWord;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DictionaryClientTest {

    private static final String BASE_URL = "https://api.dictionaryapi.dev/api/v2/entries/en";

    @Test
    void adapterTranslatesExternalJsonIntoDictionaryWord() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        String sampleJson = """
                [
                  {
                    "word": "astronaut",
                    "meanings": [
                      {
                        "partOfSpeech": "noun",
                        "definitions": [
                          { "definition": "A member of the crew of a spacecraft." }
                        ]
                      }
                    ]
                  }
                ]
                """;

        server.expect(requestTo(BASE_URL + "/astronaut"))
                .andRespond(withSuccess(sampleJson, MediaType.APPLICATION_JSON));

        FreeDictionaryAdapter adapter = new FreeDictionaryAdapter(builder, new ObjectMapper(), BASE_URL);
        Optional<DictionaryWord> result = adapter.lookup("  Astronaut ");

        assertTrue(result.isPresent());
        assertEquals("astronaut", result.get().word());
        assertEquals("noun", result.get().partOfSpeech());
        assertEquals("A member of the crew of a spacecraft.", result.get().definition());
        server.verify();
    }

    @Test
    void adapterReturnsEmptyOn404NotFound() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(BASE_URL + "/strxqz"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        FreeDictionaryAdapter adapter = new FreeDictionaryAdapter(builder, new ObjectMapper(), BASE_URL);
        Optional<DictionaryWord> result = adapter.lookup("strxqz");

        assertTrue(result.isEmpty());
        server.verify();
    }

    @Test
    void adapterReturnsEmptyForBlankWordWithoutCallingApi() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        FreeDictionaryAdapter adapter = new FreeDictionaryAdapter(builder, new ObjectMapper(), BASE_URL);
        assertTrue(adapter.lookup("   ").isEmpty());
        assertTrue(adapter.lookup(null).isEmpty());
        server.verify();
    }

    @Test
    void proxyCachesValidLookupToAvoidRedundantApiCalls() {
        AtomicInteger callCount = new AtomicInteger(0);
        DictionaryClient stubDelegate = word -> {
            callCount.incrementAndGet();
            return Optional.of(new DictionaryWord(word, "noun", "A space traveler."));
        };

        CachingDictionaryProxy proxy = new CachingDictionaryProxy(stubDelegate);

        Optional<DictionaryWord> first = proxy.lookup("astronaut");
        Optional<DictionaryWord> second = proxy.lookup("ASTRONAUT");

        assertTrue(first.isPresent());
        assertEquals(first, second);
        assertEquals(1, callCount.get(), "Underlying API should only be called once");
        assertEquals(1, proxy.getCacheSize());
    }

    @Test
    void proxyCachesUnknownWordLookupsCaseInsensitively() {
        AtomicInteger callCount = new AtomicInteger(0);
        DictionaryClient stubDelegate = word -> {
            callCount.incrementAndGet();
            return Optional.empty();
        };

        CachingDictionaryProxy proxy = new CachingDictionaryProxy(stubDelegate);

        assertTrue(proxy.lookup("zqxj").isEmpty());
        assertTrue(proxy.lookup("  ZQXJ ").isEmpty());
        assertEquals(1, callCount.get(), "Missing words should also be cached");
        assertEquals(1, proxy.getCacheSize());
    }
}
