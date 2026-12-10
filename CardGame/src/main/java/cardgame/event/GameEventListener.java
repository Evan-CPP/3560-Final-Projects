package cardgame.event;

@FunctionalInterface
public interface GameEventListener {
    void onEvent(GameEvent event);
}