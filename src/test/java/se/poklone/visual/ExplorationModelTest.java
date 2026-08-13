package se.poklone.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplorationModelTest {

    @Test
    void playerCanApproachButCannotWalkThroughSingularity() {
        ExplorationModel model = new ExplorationModel();

        for (int step = 0; step < 7; step++) {
            assertTrue(model.movePlayer(1, 0));
        }

        assertTrue(model.canChallengeEnemy());
        assertFalse(model.movePlayer(1, 0));

        model.markEnemyDefeated();

        assertFalse(model.canChallengeEnemy());
        assertTrue(model.enemyDefeated());
    }

    @Test
    void playerCannotEnterTreesOrLeaveTheMap() {
        ExplorationModel mapEdgeModel = new ExplorationModel();
        assertTrue(mapEdgeModel.movePlayer(-1, 0));
        assertTrue(mapEdgeModel.movePlayer(-1, 0));
        assertFalse(mapEdgeModel.movePlayer(-1, 0));

        ExplorationModel treeModel = new ExplorationModel();
        assertTrue(treeModel.movePlayer(1, 0));
        assertTrue(treeModel.movePlayer(1, 0));
        assertTrue(treeModel.movePlayer(1, 0));
        assertTrue(treeModel.movePlayer(0, -1));
        assertFalse(treeModel.movePlayer(0, -1));
    }
}
