package se.poklone.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatchBattleTest {

    @Test
    void damagedCreatureIsEasierToCatch() {
        Creature creature = creature("Singularity", 100, new Move("Tap", ElementType.NORMAL, 1));
        double fullHealthChance = CatchRules.chanceFor(creature);

        creature.takeDamage(75);

        assertEquals(0.15, fullHealthChance, 0.0001);
        assertEquals(0.7125, CatchRules.chanceFor(creature), 0.0001);
        assertTrue(CatchRules.chanceFor(creature) > fullHealthChance);
    }

    @Test
    void successfulCatchEndsBattleWithoutOpponentAttack() {
        Battle battle = battle(new FixedRandom(0.0));

        TurnResult turn = battle.takeTurn(new CatchChoice());

        assertEquals(BattleStatus.CREATURE_CAUGHT, turn.status());
        assertEquals(1, turn.events().size());
        CatchResult result = (CatchResult) turn.events().getFirst();
        assertTrue(result.caught());
        assertSame(battle.opponentActiveCreature(), battle.caughtCreature());
        assertEquals(30, battle.playerActiveCreature().currentHealth());
    }

    @Test
    void failedCatchUsesTurnAndOpponentAttacks() {
        Battle battle = battle(new FixedRandom(0.99));

        TurnResult turn = battle.takeTurn(new CatchChoice());

        assertEquals(BattleStatus.IN_PROGRESS, turn.status());
        assertEquals(2, turn.events().size());
        CatchResult result = (CatchResult) turn.events().getFirst();
        assertEquals(false, result.caught());
        assertEquals(1, turn.attacks().size());
        assertEquals(26, battle.playerActiveCreature().currentHealth());
    }

    private static Battle battle(RandomGenerator random) {
        return new Battle(
                new Trainer("Player", creature(
                        "Sprig",
                        30,
                        new Move("Leaf Tap", ElementType.GRASS, 2)
                )),
                new Trainer("Opponent", creature(
                        "Singularity",
                        50,
                        new Move("Gravity Tap", ElementType.NORMAL, 4)
                )),
                random
        );
    }

    private static Creature creature(String name, int health, Move move) {
        return new Creature(
                name,
                ElementType.NORMAL,
                health,
                new Stats(10, 10, 10),
                List.of(move)
        );
    }

    private static final class FixedRandom implements RandomGenerator {
        private final double nextDouble;

        private FixedRandom(double nextDouble) {
            this.nextDouble = nextDouble;
        }

        @Override
        public long nextLong() {
            return 0;
        }

        @Override
        public double nextDouble() {
            return nextDouble;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }
}
