package se.poklone.visual;

import java.util.Set;

public final class ExplorationModel {

    public record Cell(int column, int row) {
        public int distanceTo(Cell other) {
            return Math.abs(column - other.column) + Math.abs(row - other.row);
        }
    }

    private static final int WIDTH = 15;
    private static final int HEIGHT = 10;
    private static final Cell ENEMY = new Cell(10, 4);
    private static final Set<Cell> BLOCKED = Set.of(
            new Cell(5, 1), new Cell(6, 1), new Cell(7, 1),
            new Cell(5, 2), new Cell(7, 2),
            new Cell(3, 7), new Cell(4, 7),
            new Cell(12, 7), new Cell(12, 8)
    );

    private Cell player = new Cell(2, 4);
    private boolean enemyDefeated;

    public int width() {
        return WIDTH;
    }

    public int height() {
        return HEIGHT;
    }

    public Cell player() {
        return player;
    }

    public Cell enemy() {
        return ENEMY;
    }

    public Set<Cell> blockedCells() {
        return BLOCKED;
    }

    public boolean movePlayer(int horizontal, int vertical) {
        if (Math.abs(horizontal) + Math.abs(vertical) != 1) {
            throw new IllegalArgumentException("Movement must be one cardinal grid step");
        }

        Cell destination = new Cell(player.column + horizontal, player.row + vertical);
        if (!isInside(destination) || BLOCKED.contains(destination) || ENEMY.equals(destination)) {
            return false;
        }

        player = destination;
        return true;
    }

    public boolean isNearEnemy() {
        return player.distanceTo(ENEMY) == 1;
    }

    public boolean canChallengeEnemy() {
        return isNearEnemy() && !enemyDefeated;
    }

    public boolean enemyDefeated() {
        return enemyDefeated;
    }

    public void markEnemyDefeated() {
        enemyDefeated = true;
    }

    public void resetEncounter() {
        enemyDefeated = false;
    }

    private boolean isInside(Cell cell) {
        return cell.column >= 0 && cell.column < WIDTH && cell.row >= 0 && cell.row < HEIGHT;
    }
}

