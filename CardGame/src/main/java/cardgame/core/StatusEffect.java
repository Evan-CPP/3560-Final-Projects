package cardgame.core;

public enum StatusEffect {
    VULNERABLE("Vulnerable", "Takes 50% more attack damage");

    private final String displayName;
    private final String description;

    StatusEffect(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}