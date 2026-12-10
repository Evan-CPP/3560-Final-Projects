package cardgame.core;

import cardgame.ai.EncounterCatalog;
import cardgame.card.Card;
import cardgame.card.CardRegistry;
import cardgame.command.CommandHistory;
import cardgame.event.CombatLogListener;
import cardgame.event.EventBus;
import cardgame.event.GameEvent;
import cardgame.event.RelicListener;
import cardgame.event.StatsTrackerListener;
import cardgame.io.CommandType;
import cardgame.io.ConsoleIO;
import cardgame.io.InputParser;
import cardgame.io.ParsedCommand;
import cardgame.memento.GameMemento;
import cardgame.memento.SaveManager;
import cardgame.state.GameOverState;
import cardgame.state.GameState;
import cardgame.state.PlayerTurnState;
import cardgame.state.RewardDraftState;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameEngine {
    public static final int DEFAULT_PLAYER_HP = 60;
    public static final int DEFAULT_PLAYER_ENERGY = 3;

    private final ConsoleIO io;
    private final InputParser inputParser;
    private final Random random;
    private final EncounterCatalog encounterCatalog;
    private final CardRegistry cardRegistry;
    private final EventBus eventBus;
    private final CombatLogListener combatLog;
    private final StatsTrackerListener statsTracker;
    private final CommandHistory commandHistory;
    private final SaveManager saveManager;
    private final Player player;

    private int encounterIndex;
    private int turnNumber;
    private Enemy currentEnemy;
    private List<Card> rewardChoices = List.of();
    private GameState currentState;
    private boolean running;
    private boolean victory;

    public GameEngine(ConsoleIO io) {
        this(io, new Random(), new EncounterCatalog(), new InputParser());
    }

    public GameEngine(ConsoleIO io, Random random) {
        this(io, random, new EncounterCatalog(), new InputParser());
    }

    public GameEngine(ConsoleIO io, Random random, EncounterCatalog encounterCatalog) {
        this(io, random, encounterCatalog, new InputParser());
    }

    public GameEngine(
            ConsoleIO io,
            Random random,
            EncounterCatalog encounterCatalog,
            InputParser inputParser
    ) {
        if (io == null) {
            throw new IllegalArgumentException("ConsoleIO must not be null.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }
        if (encounterCatalog == null) {
            throw new IllegalArgumentException("EncounterCatalog must not be null.");
        }
        if (inputParser == null) {
            throw new IllegalArgumentException("InputParser must not be null.");
        }
        this.io = io;
        this.inputParser = inputParser;
        this.random = random;
        this.encounterCatalog = encounterCatalog;
        this.cardRegistry = new CardRegistry();
        this.eventBus = new EventBus();
        this.combatLog = new CombatLogListener(io);
        this.statsTracker = new StatsTrackerListener();
        this.commandHistory = new CommandHistory();
        this.saveManager = new SaveManager();

        this.eventBus.subscribe(combatLog);
        this.eventBus.subscribe(new RelicListener(eventBus));
        this.eventBus.subscribe(statsTracker);

        this.player = new Player("Hero", DEFAULT_PLAYER_HP, DEFAULT_PLAYER_ENERGY, random);
        for (Card card : cardRegistry.createStarterDeck()) {
            this.player.getDeckManager().addCardToMasterDeck(card);
        }

        startEncounter(0);
    }

    public void run() {
        io.println("=== Welcome to SpireLite (Terminal Deck-Builder) ===");
        io.println("Relics active: Iron Charm (+3 Block on unblocked turn end), Blood Vial (+4 HP on victory)");

        drainAutomaticStates();
        while (running) {
            currentState.render(this);
            io.print("> ");
            String line = io.readLine();
            if (line == null) {
                stop();
                break;
            }
            processInput(line);
        }
    }

    /**
     * Parses raw text into a typed ParsedCommand, handles global commands centrally,
     * delegates phase-specific commands to the active GameState, and drains automatic states.
     */
    public void processInput(String rawInput) {
        if (!running) {
            return;
        }
        ParsedCommand command = inputParser.parse(rawInput);

        if (command.type() == CommandType.INVALID || command.type() == CommandType.UNKNOWN) {
            io.println(command.errorMessage());
            return;
        }

        if (command.isGlobal()) {
            handleGlobalCommand(command);
            drainAutomaticStates();
            return;
        }

        currentState.handleCommand(this, command);
        drainAutomaticStates();
    }

    private void handleGlobalCommand(ParsedCommand command) {
        switch (command.type()) {
            case DECK -> printDeck();
            case SAVE -> saveCheckpoint();
            case LOAD -> loadCheckpoint();
            case HELP -> printHelp();
            case QUIT -> {
                io.println("Exiting SpireLite. Thanks for playing!");
                stop();
            }
            default -> throw new IllegalArgumentException("Unexpected non-global command: " + command.type());
        }
    }

    private void drainAutomaticStates() {
        while (running && currentState != null && !currentState.requiresInput()) {
            currentState.handleCommand(this, ParsedCommand.empty());
        }
    }

    private void startEncounter(int index) {
        this.encounterIndex = index;
        this.turnNumber = 1;
        this.rewardChoices = List.of();
        this.commandHistory.clearUndoStack();
        this.currentEnemy = encounterCatalog.createEncounter(index);
        this.player.startEncounter();
        this.player.startTurn();
        this.currentState = new PlayerTurnState();
        this.running = true;
    }

    public void onEnemyDefeated() {
        commandHistory.clearUndoStack();
        eventBus.publish(GameEvent.enemyDefeated(player, currentEnemy));

        if (encounterCatalog.isFinalEncounter(encounterIndex)) {
            this.victory = true;
            setState(new GameOverState(true));
        } else {
            this.rewardChoices = cardRegistry.draftRewardChoices(3, random);
            setState(new RewardDraftState());
        }
    }

    public void advanceToNextEncounter() {
        if (encounterCatalog.isFinalEncounter(encounterIndex)) {
            this.victory = true;
            setState(new GameOverState(true));
        } else {
            startEncounter(encounterIndex + 1);
        }
    }

    public void saveCheckpoint() {
        String label = "Floor " + (encounterIndex + 1)
                + " - " + currentState.getStateName()
                + " (Turn " + turnNumber + ")";
        Enemy enemyToSave = (currentState instanceof RewardDraftState) ? null : currentEnemy;
        GameMemento memento = GameMemento.capture(
                label,
                encounterIndex,
                turnNumber,
                currentState.getStateName(),
                player,
                enemyToSave,
                rewardChoices,
                statsTracker.snapshot()
        );
        saveManager.save(memento);
        io.println("Saved checkpoint: " + label);
    }

    public boolean loadCheckpoint() {
        if (!saveManager.hasSave()) {
            io.println("No saved checkpoint available to load.");
            return false;
        }

        GameMemento memento = saveManager.loadLatest();
        this.encounterIndex = memento.getEncounterIndex();
        this.turnNumber = memento.getTurnNumber();
        memento.restorePlayer(player);
        memento.restoreStats(statsTracker);
        this.rewardChoices = memento.getRewardChoices();
        this.commandHistory.clearUndoStack();

        if (memento.hasEnemy()) {
            this.currentEnemy = encounterCatalog.createEncounter(encounterIndex);
            memento.restoreEnemy(this.currentEnemy);
        } else {
            this.currentEnemy = null;
        }

        if (RewardDraftState.STATE_NAME.equals(memento.getStateName())) {
            setState(new RewardDraftState());
        } else {
            setState(new PlayerTurnState());
        }

        io.println("Loaded checkpoint: " + memento.getLabel());
        return true;
    }

    public void printDeck() {
        List<Card> masterDeck = player.getDeckManager().getMasterDeck();
        io.println();
        io.println("--- Master Deck (" + masterDeck.size() + " cards) ---");
        for (int i = 0; i < masterDeck.size(); i++) {
            io.println("  " + (i + 1) + ". " + masterDeck.get(i).formatSummary());
        }
    }

    public void printHelp() {
        io.println();
        io.println("--- SpireLite Commands ---");
        io.println("  play <#>                            Play card # from your hand");
        io.println("  end                                 End your turn and let the enemy act");
        io.println("  undo                                Undo the last card played this turn");
        io.println("  deck                                Inspect all cards in your master deck");
        io.println("  save                                Save a checkpoint of the current state");
        io.println("  load                                Restore the most recently saved checkpoint");
        io.println("  pick <1-3>                          Draft a reward card between floors");
        io.println("  upgrade <deck#> <damage|block|cost> Upgrade a master deck card between floors");
        io.println("  skip                                Skip the reward between floors");
        io.println("  help                                Show this help text");
        io.println("  quit                                Exit the game");
    }

    public ConsoleIO getIo() {
        return io;
    }

    public InputParser getInputParser() {
        return inputParser;
    }

    public EncounterCatalog getEncounterCatalog() {
        return encounterCatalog;
    }

    public CardRegistry getCardRegistry() {
        return cardRegistry;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public CombatLogListener getCombatLog() {
        return combatLog;
    }

    public StatsTrackerListener getStatsTracker() {
        return statsTracker;
    }

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public SaveManager getSaveManager() {
        return saveManager;
    }

    public Player getPlayer() {
        return player;
    }

    public Enemy getCurrentEnemy() {
        return currentEnemy;
    }

    public int getEncounterIndex() {
        return encounterIndex;
    }

    public int getTotalEncounters() {
        return encounterCatalog.getTotalEncounters();
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void incrementTurnNumber() {
        this.turnNumber++;
    }

    public List<Card> getRewardChoices() {
        return Collections.unmodifiableList(rewardChoices);
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public void setState(GameState nextState) {
        if (nextState == null) {
            throw new IllegalArgumentException("Next state must not be null.");
        }
        this.currentState = nextState;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        this.running = false;
    }

    public boolean isVictory() {
        return victory;
    }

    public void setVictory(boolean victory) {
        this.victory = victory;
    }
}