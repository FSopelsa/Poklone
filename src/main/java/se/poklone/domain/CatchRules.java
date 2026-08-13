package se.poklone.domain;

import java.util.Objects;

public final class CatchRules {

    public static final double FULL_HEALTH_CHANCE = 0.15;
    public static final double LOW_HEALTH_CHANCE = 0.90;

    private CatchRules() {
    }

    public static double chanceFor(Creature creature) {
        Objects.requireNonNull(creature, "Creature must not be null");
        double missingHealthRatio = 1.0
                - (double) creature.currentHealth() / creature.maxHealth();
        return FULL_HEALTH_CHANCE
                + missingHealthRatio * (LOW_HEALTH_CHANCE - FULL_HEALTH_CHANCE);
    }
}
