package wordduel.client;

import wordduel.client.dto.ClientDtos.MatchView;
import wordduel.client.dto.ClientDtos.SubmitWordResponse;
import wordduel.client.facade.WordDuelFacade;

import java.util.Scanner;

/**
 * Coordinates interactive menu choices and turn-by-turn gameplay.
 * Delegates terminal formatting to ConsoleRenderer and waiting loops to MatchPoller.
 */
public class GameLoop {

    private final WordDuelFacade facade;
    private final Scanner scanner;
    private final ConsoleRenderer renderer;
    private final MatchPoller poller;

    public GameLoop(WordDuelFacade facade, Scanner scanner) {
        this(facade, scanner, new ConsoleRenderer(), new MatchPoller(facade));
    }

    public GameLoop(WordDuelFacade facade, Scanner scanner, ConsoleRenderer renderer, MatchPoller poller) {
        this.facade = facade;
        this.scanner = scanner;
        this.renderer = renderer;
        this.poller = poller;
    }

    public void start() {
        renderer.printWelcomeBanner();
        String playerName = promptNonBlank("Enter your player name: ");

        boolean running = true;
        while (running) {
            renderer.printMenu(playerName);
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleCreateMatch(playerName);
                    case "2" -> handleJoinMatch(playerName);
                    case "3" -> renderer.printLeaderboard(facade.getLeaderboard());
                    case "4" -> renderer.printPlayerStats(facade.getPlayerStats(playerName));
                    case "5" -> renderer.printHallOfFame(facade.getHallOfFame(10));
                    case "6" -> {
                        System.out.println("Thanks for playing Word Duel! Goodbye.");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-6.");
                }
            } catch (RuntimeException e) {
                System.out.println("\n[Error] " + e.getMessage());
            }
        }
    }

    private void handleCreateMatch(String playerName) {
        System.out.println("\nSelect Scoring Mode:");
        System.out.println("[1] Word Length (1 dmg per letter)");
        System.out.println("[2] Scrabble Points (rare letters hit harder)");
        System.out.print("Choice (default 1): ");
        String modeChoice = scanner.nextLine().trim();
        String mode = "2".equals(modeChoice) ? "SCRABBLE" : "WORD_LENGTH";

        MatchView match = facade.createMatch(playerName, mode);
        System.out.println("\nMatch created! Share this Match ID with your opponent: " + match.id());
        System.out.println("Waiting for opponent to join " + match.id() + "...");

        match = poller.waitForOpponentToJoin(match);
        runMatchLoop(match, playerName);
    }

    private void handleJoinMatch(String playerName) {
        System.out.print("Enter Match ID (e.g., WD-1001): ");
        String matchId = scanner.nextLine().trim();
        MatchView match = facade.joinMatch(matchId, playerName);
        runMatchLoop(match, playerName);
    }

    private void runMatchLoop(MatchView match, String playerName) {
        int lastSeenTurn = -1;

        while (!"FINISHED".equals(match.status())) {
            if (match.turnCount() != lastSeenTurn) {
                renderer.printMatchBoard(match);
                lastSeenTurn = match.turnCount();
            }

            if (playerName.equalsIgnoreCase(match.currentTurnPlayerName())) {
                System.out.print(">>> YOUR TURN! Enter an English word containing \""
                        + match.currentSyllable() + "\": ");
                String word = scanner.nextLine().trim();

                SubmitWordResponse response = facade.submitWord(match.id(), playerName, word);
                renderer.printTurnResult(response.turnResult());
                match = response.match();
            } else {
                System.out.println("Waiting for " + match.currentTurnPlayerName() + "'s move...");
                match = poller.waitForPlayersTurn(match, playerName);
            }
        }

        renderer.printMatchBoard(match);
        renderer.printWinnerBanner(match.winnerName());
    }

    private String promptNonBlank(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        while (value.isBlank()) {
            System.out.print("Input cannot be blank. " + prompt);
            value = scanner.nextLine().trim();
        }
        return value;
    }
}
