package wordduel.match.model;

/**
 * Clean internal representation of a verified English word,
 * decoupled from the external Free Dictionary API's JSON format.
 */
public record DictionaryWord(String word, String partOfSpeech, String definition) {
}
