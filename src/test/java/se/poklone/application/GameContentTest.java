package se.poklone.application;

import org.junit.jupiter.api.Test;
import se.poklone.domain.Battle;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameContentTest {

    @Test
    void eachBattleGetsIndependentCreatureState() {
        Battle first = GameContent.createBattle(new Random(1));
        Battle second = GameContent.createBattle(new Random(1));

        first.opponentActiveCreature().takeDamage(10);

        assertEquals(40, first.opponentActiveCreature().currentHealth());
        assertEquals(50, second.opponentActiveCreature().currentHealth());
    }

    @Test
    void defaultOpponentIsTheSingularityEncounter() {
        Battle battle = GameContent.createBattle(new Random(1));

        assertEquals("Wandering Singularity", battle.opponent().name());
        assertEquals(1, battle.opponent().party().size());
        assertEquals(GameContent.SINGULARITY_NAME, battle.opponentActiveCreature().name());
    }
}
