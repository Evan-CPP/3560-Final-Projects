package cardgame.event;

import cardgame.io.ConsoleIO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CombatLogListener implements GameEventListener {
    private final ConsoleIO io;
    private final List<String> entries = new ArrayList<>();

    public CombatLogListener() {
        this(null);
    }

    public CombatLogListener(ConsoleIO io) {
        this.io = io;
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event == null || event.message() == null || event.message().isBlank()) {
            return;
        }
        String prefix = (event.type() == GameEventType.RELIC_TRIGGERED) ? "[RELIC] " : "[LOG] ";
        String formatted = prefix + event.message();
        entries.add(formatted);
        if (io != null) {
            io.println(formatted);
        }
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public List<String> getRecentEntries(int maxCount) {
        if (maxCount <= 0 || entries.isEmpty()) {
            return List.of();
        }
        int start = Math.max(0, entries.size() - maxCount);
        return Collections.unmodifiableList(entries.subList(start, entries.size()));
    }

    public void clear() {
        entries.clear();
    }
}