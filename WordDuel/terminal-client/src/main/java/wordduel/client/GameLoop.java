package wordduel.client;

import wordduel.client.dto.ClientDtos.*;
import wordduel.client.facade.WordDuelFacade;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive terminal UI for playing Word Duel and viewing live stats.
 */
public class GameLoop {

    private static final long POLL_INTERVAL_MS = 1500;

    private final WordDuelFacade facade;
    private final Scanner scanner;

    public GameLoop(WordDuelFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("==========================================");
        System.out.println("            WELCOME TO WORD DUEL          ");
        System.out.println("==========================================");
        System.out.print("Enter your player name: ");
        String playerName = scanner.nextLine().trim();
        while (playerName.isBlank()) {
            System.out.print("Name cannot be blank. Enter your player name: ");
            playerName = scanner.nextLine().trim();
        }

        boolean running = true;
        while (running) {
            printMenu(playerName);
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleCreateMatch(playerName);
                    case "2" -> handleJoinMatch(playerName);
                    case "3" -> showLeaderboard();
                    case "4" -> showPlayerStats(playerName);
                    case "5" -> showHallOfFame();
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

    private void printMenu(String playerName) {
        System.out.println("\n=== WORD DUEL ===");
        System.out.println("Logged in as: " + playerName);
        System.out.println("[1] Create New Match");
        System.out.println("[2] Join Match by ID");
        System.out.println("[3] View Global Leaderboard");
        System.out.println("[4] View My Stats");
        System.out.println("[5] View Hall of Fame (Best Words)");
        System.out.println("[6] Quit");
        System.out.print("Choose an option: ");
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

        while ("WAITING_FOR_OPPONENT".equals(match.status())) {
            sleepQuietly();
            match = facade.getMatch(match.id());
        }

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
                printMatchBoard(match);
                lastSeenTurn = match.turnCount();
            }

            if (playerName.equalsIgnoreCase(match.currentTurnPlayerName())) {
                System.out.print(">>> YOUR TURN! Enter an English word containing \""
                        + match.currentSyllable() + "\": ");
                String word = scanner.nextLine().trim();

                SubmitWordResponse response = facade.submitWord(match.id(), playerName, word);
                TurnResult result = response.turnResult();
                System.out.println("\n" + result.message());
                if (result.accepted() && result.definition() != null) {
                    System.out.println("Definition: " + result.definition());
                }
                match = response.match();
            } else {
                System.out.println("Waiting for " + match.currentTurnPlayerName() + "'s move...");
                while (!"FINISHED".equals(match.status())
                        && !playerName.equalsIgnoreCase(match.currentTurnPlayerName())) {
                    sleepQuietly();
                    match = facade.getMatch(match.id());
                }
            }
        }

        printMatchBoard(match);
        System.out.println("==========================================");
        System.out.println("  MATCH OVER! WINNER: " + match.winnerName().toUpperCase());
        System.out.println("==========================================");
    }

    private void printMatchBoard(MatchView match) {
        System.out.println("\n==========================================");
        System.out.printf("MATCH %s | Mode: %s | Turn %d%n",
                match.id(), match.scoringMode(), match.turnCount() + 1);
        System.out.printf("%s: %s %d/%d HP   vs   %s: %s %d/%d HP%n",
                match.player1Name(), hpBar(match.player1Hp(), match.player1MaxHp()),
                match.player1Hp(), match.player1MaxHp(),
                match.player2Name(), hpBar(match.player2Hp(), match.player2MaxHp()),
                match.player2Hp(), match.player2MaxHp());
        System.out.println("------------------------------------------");
        System.out.println("Last event: " + match.lastActionSummary());
        if (!"FINISHED".equals(match.status())) {
            System.out.println("SYLLABLE PROMPT:  [ " + match.currentSyllable() + " ]");
            String used = match.usedWords().isEmpty() ? "(none yet)" : String.join(", ", match.usedWords());
            System.out.println("Used words: " + used);
        }
        System.out.println("------------------------------------------");
    }

    private String hpBar(int hp, int maxHp) {
        int slots = 10;
        int filled = maxHp <= 0 ? 0 : (int) Math.round(((double) hp / maxHp) * slots);
        return "[" + "#".repeat(Math.max(0, filled)) + "-".repeat(Math.max(0, slots - filled)) + "]";
    }

    private void showLeaderboard() {
        List<PlayerStatsDto> board = facade.getLeaderboard();
        System.out.println("\n=== GLOBAL LEADERBOARD (stats-service :8082) ===");
        if (board.isEmpty()) {
            System.out.println("No matches recorded yet.");
            return;
        }
        System.out.printf("%-4s %-14s %-6s %-6s %-8s %-8s %-8s%n",
                "#", "Player", "Wins", "Loss", "Win%", "Streak", "Dmg");
        for (int i = 0; i < board.size(); i++) {
            PlayerStatsDto p = board.get(i);
            System.out.printf("%-4d %-14s %-6d %-6d %-7.1f%% %-8d %-8d%n",
                    i + 1, p.playerName(), p.wins(), p.losses(),
                    p.winRatePercent(), p.bestStreak(), p.totalDamageDealt());
        }
    }

    private void showPlayerStats(String playerName) {
        PlayerStatsDto p = facade.getPlayerStats(playerName);
        System.out.println("\n=== STATS FOR " + p.playerName().toUpperCase() + " ===");
        System.out.printf("Record: %dW - %dL (%.1f%% win rate)%n", p.wins(), p.losses(), p.winRatePercent());
        System.out.printf("Streak: %d current | %d best%n", p.currentStreak(), p.bestStreak());
        System.out.printf("Words Played: %d | Avg Length: %.2f | Total Damage: %d%n",
                p.totalWordsPlayed(), p.averageWordLength(), p.totalDamageDealt());
    }

    private void showHallOfFame() {
        List<HallOfFameDto> words = facade.getHallOfFame(10);
        System.out.println("\n=== HALL OF FAME: TOP WORDS (stats-service :8082) ===");
        if (words.isEmpty()) {
            System.out.println("No words recorded yet.");
            return;
        }
        System.out.printf("%-4s %-16s %-12s %-6s %-12s%n", "#", "Word", "Player", "Dmg", "Mode");
        for (int i = 0; i < words.size(); i++) {
            HallOfFameDto w = words.get(i);
            System.out.printf("%-4d %-16s %-12s %-6d %-12s%n",
                    i + 1, w.word(), w.playerName(), w.damageDealt(), w.scoringMode());
        }
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(POLL_INTERVAL_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
