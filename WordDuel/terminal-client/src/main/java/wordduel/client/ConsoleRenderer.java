package wordduel.client;

import wordduel.client.dto.ClientDtos.*;

import java.util.List;

/**
 * Handles all terminal formatting (banners, HP bars, menus, leaderboards, and Hall of Fame tables),
 * keeping presentation logic cleanly separated from GameLoop's control flow.
 */
public class ConsoleRenderer {

    public void printWelcomeBanner() {
        System.out.println("==========================================");
        System.out.println("            WELCOME TO WORD DUEL          ");
        System.out.println("==========================================");
    }

    public void printMenu(String playerName) {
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

    public void printMatchBoard(MatchView match) {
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

    public void printTurnResult(TurnResult result) {
        System.out.println("\n" + result.message());
        if (result.accepted() && result.definition() != null) {
            System.out.println("Definition: " + result.definition());
        }
    }

    public void printWinnerBanner(String winnerName) {
        System.out.println("==========================================");
        System.out.println("  MATCH OVER! WINNER: " + winnerName.toUpperCase());
        System.out.println("==========================================");
    }

    public void printLeaderboard(List<PlayerStatsDto> board) {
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

    public void printPlayerStats(PlayerStatsDto p) {
        System.out.println("\n=== STATS FOR " + p.playerName().toUpperCase() + " ===");
        System.out.printf("Record: %dW - %dL (%.1f%% win rate)%n", p.wins(), p.losses(), p.winRatePercent());
        System.out.printf("Streak: %d current | %d best%n", p.currentStreak(), p.bestStreak());
        System.out.printf("Words Played: %d | Avg Length: %.2f | Total Damage: %d%n",
                p.totalWordsPlayed(), p.averageWordLength(), p.totalDamageDealt());
    }

    public void printHallOfFame(List<HallOfFameDto> words) {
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

    private String hpBar(int hp, int maxHp) {
        int slots = 10;
        int filled = maxHp <= 0 ? 0 : (int) Math.round(((double) hp / maxHp) * slots);
        return "[" + "#".repeat(Math.max(0, filled)) + "-".repeat(Math.max(0, slots - filled)) + "]";
    }
}
