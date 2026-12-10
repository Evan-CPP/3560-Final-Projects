package cardgame.event;

import cardgame.core.Player;

public class RelicListener implements GameEventListener {
    public static final int IRON_CHARM_BLOCK = 3;
    public static final int BLOOD_VIAL_HEAL = 4;

    private final EventBus eventBus;

    public RelicListener(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event == null || event.player() == null || !event.player().isAlive()) {
            return;
        }

        Player player = event.player();
        if (event.type() == GameEventType.TURN_ENDED && player.getBlock() == 0) {
            player.gainBlock(IRON_CHARM_BLOCK);
            notifyRelicTriggered(player, "Iron Charm", "Gained +" + IRON_CHARM_BLOCK + " Block (ended turn unblocked).");
        } else if (event.type() == GameEventType.ENEMY_DEFEATED) {
            int healed = player.heal(BLOOD_VIAL_HEAL);
            if (healed > 0) {
                notifyRelicTriggered(player, "Blood Vial", "Healed +" + healed + " HP after victory.");
            }
        }
    }

    private void notifyRelicTriggered(Player player, String relicName, String description) {
        if (eventBus != null) {
            eventBus.publish(GameEvent.relicTriggered(player, relicName, description));
        }
    }
}