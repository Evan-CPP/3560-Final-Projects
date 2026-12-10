package cardgame.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EventBus {
    private final List<GameEventListener> globalListeners = new ArrayList<>();
    private final Map<GameEventType, List<GameEventListener>> typedListeners =
            new EnumMap<>(GameEventType.class);

    public void subscribe(GameEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener must not be null.");
        }
        if (!globalListeners.contains(listener)) {
            globalListeners.add(listener);
        }
    }

    public void subscribe(GameEventType type, GameEventListener listener) {
        if (type == null || listener == null) {
            throw new IllegalArgumentException("Event type and listener must not be null.");
        }
        List<GameEventListener> listeners =
                typedListeners.computeIfAbsent(type, k -> new ArrayList<>());
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(GameEventListener listener) {
        if (listener == null) {
            return;
        }
        globalListeners.remove(listener);
        for (List<GameEventListener> listeners : typedListeners.values()) {
            listeners.remove(listener);
        }
    }

    public void publish(GameEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event must not be null.");
        }
        // Snapshot lists before notifying so listeners can safely unsubscribe mid-dispatch
        List<GameEventListener> recipients = new ArrayList<>(globalListeners);
        List<GameEventListener> specific = typedListeners.get(event.type());
        if (specific != null) {
            for (GameEventListener listener : specific) {
                if (!recipients.contains(listener)) {
                    recipients.add(listener);
                }
            }
        }
        for (GameEventListener listener : recipients) {
            listener.onEvent(event);
        }
    }
}