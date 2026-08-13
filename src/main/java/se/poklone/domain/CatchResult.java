package se.poklone.domain;

public record CatchResult(
        String creatureName,
        int currentHealth,
        int maxHealth,
        double chance,
        double roll,
        boolean caught
) implements BattleEvent {

    public CatchResult {
        if (creatureName == null || creatureName.isBlank()) {
            throw new IllegalArgumentException("Creature name must not be blank");
        }
        if (maxHealth <= 0 || currentHealth < 0 || currentHealth > maxHealth) {
            throw new IllegalArgumentException("Creature health must be valid");
        }
        if (chance < 0.0 || chance > 1.0) {
            throw new IllegalArgumentException("Catch chance must be between zero and one");
        }
        if (roll < 0.0 || roll >= 1.0) {
            throw new IllegalArgumentException("Catch roll must be between zero inclusive and one exclusive");
        }
    }
}
