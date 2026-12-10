package wordduel.client;

import wordduel.client.facade.WordDuelFacade;

import java.util.Scanner;

/**
 * Entry point for the Word Duel terminal client.
 * Run two instances side-by-side for a 2-player head-to-head match.
 */
public class WordDuelClientApp {

    public static void main(String[] args) {
        WordDuelFacade facade = new WordDuelFacade();
        try (Scanner scanner = new Scanner(System.in)) {
            new GameLoop(facade, scanner).start();
        }
    }
}
