package wordduel.match.model;

import wordduel.match.state.MatchState;
import wordduel.match.state.WaitingForOpponentState;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Core aggregate owned by match-service.
 * Holds players, HP, turn order, current syllable prompt, and used-word history.
 */
public class Match {

    private final String id;
    private final Player player1;
    private Player player2;
    private final ScoringMode scoringMode;
    private final Set<String> usedWords = new LinkedHashSet<>();

    private String currentTurnPlayerName;
    private String currentSyllable;
    private int turnCount;
    private String winnerName;
    private String lastActionSummary;
    private MatchState state = new WaitingForOpponentState();


    public Match(String id, Player player1, ScoringMode scoringMode, String initialSyllable) {
        this.id = id;
        this.player1 = player1;
        this.scoringMode = scoringMode;
        this.currentSyllable = initialSyllable.toUpperCase(Locale.ROOT);
        this.currentTurnPlayerName = player1.getName();
        this.lastActionSummary = player1.getName() + " created the match. Waiting for an opponent...";
    }

    public void addSecondPlayer(Player player2) {
        if (this.player2 != null) {
            throw new IllegalStateException("Match already has two players");
        }
        if (player2.getName().equalsIgnoreCase(player1.getName())) {
            throw new IllegalArgumentException("Opponent must have a different name than Player 1");
        }
        this.player2 = player2;
        this.lastActionSummary = player2.getName() + " joined! " + player1.getName() + " goes first.";
    }

    public Player getPlayerByName(String playerName) {
        if (player1.getName().equalsIgnoreCase(playerName)) {
            return player1;
        }
        if (player2 != null && player2.getName().equalsIgnoreCase(playerName)) {
            return player2;
        }
        throw new IllegalArgumentException("Player '" + playerName + "' is not in match " + id);
    }

    public Player getOpponentOf(String playerName) {
        if (player2 == null) {
            throw new IllegalStateException("Opponent has not joined yet");
        }
        if (player1.getName().equalsIgnoreCase(playerName)) {
            return player2;
        }
        if (player2.getName().equalsIgnoreCase(playerName)) {
            return player1;
        }
        throw new IllegalArgumentException("Player '" + playerName + "' is not in match " + id);
    }

    public boolean isPlayersTurn(String playerName) {
        return currentTurnPlayerName != null && currentTurnPlayerName.equalsIgnoreCase(playerName);
    }

    public void switchTurn() {
        if (player2 == null) {
            return;
        }
        this.currentTurnPlayerName = currentTurnPlayerName.equalsIgnoreCase(player1.getName())
                ? player2.getName()
                : player1.getName();
    }

    public boolean hasUsedWord(String word) {
        return usedWords.contains(word.trim().toLowerCase(Locale.ROOT));
    }

    public void recordUsedWord(String word) {
        usedWords.add(word.trim().toLowerCase(Locale.ROOT));
    }

    public void incrementTurnCount() {
        this.turnCount++;
    }

    public String getId() {
        return id;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public ScoringMode getScoringMode() {
        return scoringMode;
    }

    public Set<String> getUsedWords() {
        return Collections.unmodifiableSet(usedWords);
    }

    public String getCurrentTurnPlayerName() {
        return currentTurnPlayerName;
    }

    public String getCurrentSyllable() {
        return currentSyllable;
    }

    public void setCurrentSyllable(String currentSyllable) {
        this.currentSyllable = currentSyllable.toUpperCase(Locale.ROOT);
    }

    public int getTurnCount() {
        return turnCount;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public String getLastActionSummary() {
        return lastActionSummary;
    }

    public void setLastActionSummary(String lastActionSummary) {
        this.lastActionSummary = lastActionSummary;
    }

    public void join(Player player2) {
        state.handleJoin(this, player2);
    }

    public MatchState getState() {
        return state;
    }

    public void setState(MatchState state) {
        this.state = state;
    }

    public String getStatusName() {
        return state.getStatusName();
    }

}
