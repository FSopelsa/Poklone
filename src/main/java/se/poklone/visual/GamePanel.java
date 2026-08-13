package se.poklone.visual;

import se.poklone.application.GameContent;
import se.poklone.domain.AttackResult;
import se.poklone.domain.Battle;
import se.poklone.domain.BattleStatus;
import se.poklone.domain.Creature;
import se.poklone.domain.Move;
import se.poklone.domain.TurnResult;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GamePanel extends JPanel {

    enum Scene {
        MAP,
        BATTLE
    }

    private static final int VIEW_WIDTH = 960;
    private static final int VIEW_HEIGHT = 640;
    private static final int TILE_SIZE = 64;
    private static final Color INK = new Color(19, 25, 44);
    private static final Color CREAM = new Color(255, 246, 221);

    private final PetSpriteSheet singularitySprites;
    private final ExplorationModel exploration;
    private final Random random;
    private final Timer repaintTimer;
    private final Rectangle[] moveButtons = {new Rectangle(), new Rectangle()};
    private final List<String> battleLines = new ArrayList<>();

    private Scene scene = Scene.MAP;
    private Battle battle;
    private long animationEpoch = System.currentTimeMillis();
    private String mapMessage = "Find the strange visitor on the eastern path.";

    public GamePanel() {
        this(PetSpriteSheet.loadSingularity(), new ExplorationModel(), new Random());
    }

    GamePanel(PetSpriteSheet singularitySprites, ExplorationModel exploration, Random random) {
        this.singularitySprites = singularitySprites;
        this.exploration = exploration;
        this.random = random;
        this.repaintTimer = new Timer(50, event -> repaint());

        setPreferredSize(new Dimension(VIEW_WIDTH, VIEW_HEIGHT));
        setFocusable(true);
        setBackground(INK);
        installInputHandlers();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        repaintTimer.start();
        requestFocusInWindow();
    }

    @Override
    public void removeNotify() {
        repaintTimer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (scene == Scene.MAP) {
            paintMap(canvas);
        } else {
            paintBattle(canvas);
        }

        canvas.dispose();
    }

    Scene scene() {
        return scene;
    }

    boolean startBattle() {
        if (!exploration.canChallengeEnemy()) {
            return false;
        }

        battle = new Battle(
                GameContent.createPlayer(),
                GameContent.createSingularityOpponent(),
                random
        );
        battleLines.clear();
        battleLines.add("A wild Singularity bends the light around you!");
        battleLines.add("Choose a move with 1 or 2, or click a move card.");
        scene = Scene.BATTLE;
        animationEpoch = System.currentTimeMillis();
        repaint();
        return true;
    }

    private void installInputHandlers() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                handleKey(event.getKeyCode());
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                if (scene != Scene.BATTLE || battle == null
                        || battle.status() != BattleStatus.IN_PROGRESS) {
                    return;
                }

                for (int index = 0; index < moveButtons.length; index++) {
                    if (moveButtons[index].contains(event.getPoint())) {
                        selectMove(index);
                        return;
                    }
                }
            }
        });
    }

    private void handleKey(int keyCode) {
        if (scene == Scene.MAP) {
            switch (keyCode) {
                case KeyEvent.VK_W, KeyEvent.VK_UP -> movePlayer(0, -1);
                case KeyEvent.VK_S, KeyEvent.VK_DOWN -> movePlayer(0, 1);
                case KeyEvent.VK_A, KeyEvent.VK_LEFT -> movePlayer(-1, 0);
                case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> movePlayer(1, 0);
                case KeyEvent.VK_E, KeyEvent.VK_SPACE, KeyEvent.VK_ENTER -> startBattle();
                case KeyEvent.VK_R -> {
                    exploration.resetEncounter();
                    mapMessage = "Singularity is ready for another practice battle.";
                }
                default -> {
                }
            }
        } else {
            switch (keyCode) {
                case KeyEvent.VK_1 -> selectMove(0);
                case KeyEvent.VK_2 -> selectMove(1);
                case KeyEvent.VK_ENTER, KeyEvent.VK_ESCAPE -> leaveBattle();
                default -> {
                }
            }
        }
        repaint();
    }

    private void movePlayer(int horizontal, int vertical) {
        if (exploration.movePlayer(horizontal, vertical)) {
            mapMessage = exploration.canChallengeEnemy()
                    ? "Singularity notices you. Press E or SPACE to battle."
                    : "Explore with WASD or the arrow keys.";
        } else if (exploration.canChallengeEnemy()) {
            mapMessage = "Singularity blocks the path. Press E or SPACE to battle.";
        } else {
            mapMessage = "That way is blocked.";
        }
    }

    private void selectMove(int moveIndex) {
        if (battle == null || battle.status() != BattleStatus.IN_PROGRESS) {
            return;
        }

        List<Move> moves = battle.player().activeCreature().moves();
        if (moveIndex < 0 || moveIndex >= moves.size()) {
            return;
        }

        TurnResult turn = battle.takeTurn(moves.get(moveIndex));
        battleLines.clear();
        for (AttackResult attack : turn.attacks()) {
            battleLines.add(formatAttack(attack));
        }

        if (turn.status() == BattleStatus.PLAYER_WON) {
            battleLines.add("Singularity yields. Press ENTER to return to the map.");
        } else if (turn.status() == BattleStatus.OPPONENT_WON) {
            battleLines.add("Mossling needs a rest. Press ENTER to return to the map.");
        }
        animationEpoch = System.currentTimeMillis();
    }

    private String formatAttack(AttackResult attack) {
        String effectiveness = attack.effectiveness() > 1.0
                ? " Super effective!"
                : attack.effectiveness() < 1.0 ? " Not very effective." : "";
        return attack.attackerName() + " used " + attack.moveName() + " for "
                + attack.damage() + " damage." + effectiveness;
    }

    private void leaveBattle() {
        if (battle == null || battle.status() == BattleStatus.IN_PROGRESS) {
            return;
        }

        if (battle.status() == BattleStatus.PLAYER_WON) {
            exploration.markEnemyDefeated();
            mapMessage = "Singularity is resting. Press R if you want a rematch.";
        } else {
            mapMessage = "You can approach Singularity and try again.";
        }

        scene = Scene.MAP;
        battle = null;
        animationEpoch = System.currentTimeMillis();
    }

    private void paintMap(Graphics2D canvas) {
        paintGround(canvas);
        paintMapDecorations(canvas);
        paintPlayer(canvas);
        paintMapSingularity(canvas);
        paintMapHud(canvas);
    }

    private void paintGround(Graphics2D canvas) {
        Color grassA = new Color(82, 145, 92);
        Color grassB = new Color(76, 136, 86);
        Color pathA = new Color(204, 170, 111);
        Color pathB = new Color(194, 157, 99);

        for (int row = 0; row < exploration.height(); row++) {
            for (int column = 0; column < exploration.width(); column++) {
                boolean path = row == 4 || (column == 10 && row >= 4 && row <= 7);
                Color color = path
                        ? ((column + row) % 2 == 0 ? pathA : pathB)
                        : ((column + row) % 2 == 0 ? grassA : grassB);
                canvas.setColor(color);
                canvas.fillRect(column * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                canvas.setColor(new Color(255, 255, 255, 16));
                canvas.drawRect(column * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    private void paintMapDecorations(Graphics2D canvas) {
        for (ExplorationModel.Cell blocked : exploration.blockedCells()) {
            int centerX = blocked.column() * TILE_SIZE + TILE_SIZE / 2;
            int baseY = blocked.row() * TILE_SIZE + TILE_SIZE - 8;
            canvas.setColor(new Color(72, 63, 50, 90));
            canvas.fillOval(centerX - 22, baseY - 8, 44, 14);
            canvas.setColor(new Color(91, 64, 42));
            canvas.fillRoundRect(centerX - 6, baseY - 34, 12, 30, 6, 6);
            canvas.setColor(new Color(35, 91, 59));
            canvas.fillOval(centerX - 25, baseY - 60, 50, 42);
            canvas.setColor(new Color(55, 117, 70));
            canvas.fillOval(centerX - 18, baseY - 67, 36, 38);
        }

        canvas.setColor(new Color(238, 226, 127));
        for (int column : new int[]{1, 4, 8, 13}) {
            int x = column * TILE_SIZE + 18;
            int y = ((column * 3) % 8) * TILE_SIZE + 23;
            canvas.fillOval(x, y, 5, 5);
            canvas.fillOval(x + 6, y + 3, 5, 5);
        }
    }

    private void paintPlayer(Graphics2D canvas) {
        ExplorationModel.Cell player = exploration.player();
        int centerX = player.column() * TILE_SIZE + TILE_SIZE / 2;
        int baseY = player.row() * TILE_SIZE + TILE_SIZE - 7;

        canvas.setColor(new Color(30, 38, 45, 80));
        canvas.fillOval(centerX - 18, baseY - 6, 36, 11);
        canvas.setColor(new Color(76, 49, 122));
        canvas.fillRoundRect(centerX - 13, baseY - 35, 26, 30, 12, 12);
        canvas.setColor(new Color(241, 194, 146));
        canvas.fillOval(centerX - 10, baseY - 50, 20, 20);
        canvas.setColor(new Color(47, 36, 77));
        canvas.fillArc(centerX - 12, baseY - 53, 24, 19, 0, 180);
        canvas.setColor(CREAM);
        canvas.fillOval(centerX - 6, baseY - 43, 3, 3);
        canvas.fillOval(centerX + 3, baseY - 43, 3, 3);
        canvas.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        canvas.setColor(new Color(40, 45, 68));
        canvas.drawLine(centerX - 7, baseY - 6, centerX - 9, baseY);
        canvas.drawLine(centerX + 7, baseY - 6, centerX + 9, baseY);
    }

    private void paintMapSingularity(Graphics2D canvas) {
        ExplorationModel.Cell enemy = exploration.enemy();
        int x = enemy.column() * TILE_SIZE - 12;
        int y = enemy.row() * TILE_SIZE - 24;
        PetAnimation animation = exploration.enemyDefeated()
                ? PetAnimation.FAILED
                : exploration.isNearEnemy() ? PetAnimation.WAITING : PetAnimation.IDLE;

        canvas.setColor(new Color(18, 26, 48, 70));
        canvas.fillOval(x + 18, y + 82, 70, 16);
        singularitySprites.draw(canvas, animation, elapsed(), x, y, 108, 117);
    }

    private void paintMapHud(Graphics2D canvas) {
        canvas.setColor(new Color(14, 20, 37, 220));
        canvas.fillRoundRect(14, 14, 470, 68, 18, 18);
        canvas.setColor(CREAM);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        canvas.drawString("Verdant Crossing", 30, 41);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        canvas.drawString("Move: WASD / arrows   Interact: E / SPACE", 30, 65);

        canvas.setColor(new Color(14, 20, 37, 225));
        canvas.fillRoundRect(118, VIEW_HEIGHT - 61, 724, 44, 16, 16);
        canvas.setColor(CREAM);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        drawCentered(canvas, mapMessage, VIEW_WIDTH / 2, VIEW_HEIGHT - 34);
    }

    private void paintBattle(Graphics2D canvas) {
        canvas.setPaint(new GradientPaint(
                0, 0, new Color(10, 16, 42),
                0, VIEW_HEIGHT, new Color(63, 40, 89)
        ));
        canvas.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        paintStars(canvas);

        canvas.setColor(new Color(246, 186, 93, 45));
        canvas.fillOval(568, 320, 320, 84);
        canvas.setColor(new Color(132, 204, 126, 45));
        canvas.fillOval(72, 366, 300, 74);

        paintMossling(canvas, 150, 250, 145);
        paintBattleSingularity(canvas);
        paintBattleStatus(canvas);
        paintBattleLog(canvas);
        paintMoveCards(canvas);
    }

    private void paintStars(Graphics2D canvas) {
        canvas.setColor(new Color(255, 244, 202, 180));
        for (int index = 0; index < 38; index++) {
            int x = (index * 137 + 43) % VIEW_WIDTH;
            int y = (index * 83 + 29) % 350;
            int size = index % 5 == 0 ? 3 : 2;
            canvas.fillOval(x, y, size, size);
        }
    }

    private void paintMossling(Graphics2D canvas, int centerX, int centerY, int size) {
        canvas.setColor(new Color(14, 20, 37, 90));
        canvas.fillOval(centerX - 72, centerY + 90, 180, 35);
        canvas.setColor(new Color(78, 155, 82));
        canvas.fillOval(centerX - 42, centerY + 18, size, size - 15);
        canvas.setColor(new Color(109, 191, 101));
        canvas.fillOval(centerX - 24, centerY + 36, size - 42, size - 50);

        Polygon leaf = new Polygon(
                new int[]{centerX + 17, centerX + 72, centerX + 42},
                new int[]{centerY + 25, centerY - 26, centerY + 43},
                3
        );
        canvas.setColor(new Color(78, 173, 86));
        canvas.fillPolygon(leaf);
        canvas.setStroke(new BasicStroke(3f));
        canvas.setColor(new Color(44, 111, 61));
        canvas.drawLine(centerX + 28, centerY + 27, centerX + 60, centerY - 14);

        canvas.setColor(INK);
        canvas.fillOval(centerX + 8, centerY + 68, 9, 13);
        canvas.fillOval(centerX + 48, centerY + 68, 9, 13);
        canvas.setColor(Color.WHITE);
        canvas.fillOval(centerX + 10, centerY + 69, 3, 4);
        canvas.fillOval(centerX + 50, centerY + 69, 3, 4);
    }

    private void paintBattleSingularity(Graphics2D canvas) {
        PetAnimation animation = PetAnimation.IDLE;
        if (battle != null && battle.status() == BattleStatus.PLAYER_WON) {
            animation = PetAnimation.FAILED;
        } else if (battle != null && battle.status() == BattleStatus.OPPONENT_WON) {
            animation = PetAnimation.WAVING;
        }
        singularitySprites.draw(canvas, animation, elapsed(), 596, 115, 280, 303);
    }

    private void paintBattleStatus(Graphics2D canvas) {
        if (battle == null) {
            return;
        }

        paintCreatureCard(canvas, battle.player().activeCreature(), 48, 36, 330);
        paintCreatureCard(canvas, battle.opponent().activeCreature(), 582, 36, 330);
    }

    private void paintCreatureCard(Graphics2D canvas, Creature creature, int x, int y, int width) {
        canvas.setColor(new Color(255, 248, 225, 235));
        canvas.fillRoundRect(x, y, width, 80, 20, 20);
        canvas.setColor(INK);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        canvas.drawString(creature.name(), x + 18, y + 29);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        canvas.drawString(creature.type().name(), x + width - 76, y + 29);

        int barX = x + 18;
        int barY = y + 45;
        int barWidth = width - 104;
        double healthRatio = creature.currentHealth() / (double) creature.maxHealth();
        canvas.setColor(new Color(42, 47, 63));
        canvas.fillRoundRect(barX, barY, barWidth, 16, 10, 10);
        canvas.setColor(healthRatio > 0.45 ? new Color(82, 180, 97) : new Color(218, 89, 74));
        canvas.fillRoundRect(barX, barY, (int) Math.round(barWidth * healthRatio), 16, 10, 10);
        canvas.setColor(INK);
        canvas.drawString(
                creature.currentHealth() + "/" + creature.maxHealth() + " HP",
                x + width - 80,
                y + 59
        );
    }

    private void paintBattleLog(Graphics2D canvas) {
        canvas.setColor(new Color(13, 19, 36, 230));
        canvas.fillRoundRect(40, 430, 880, 82, 18, 18);
        canvas.setColor(CREAM);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        int firstLine = Math.max(0, battleLines.size() - 3);
        int y = 454;
        for (int index = firstLine; index < battleLines.size(); index++) {
            canvas.drawString(battleLines.get(index), 60, y);
            y += 22;
        }
    }

    private void paintMoveCards(Graphics2D canvas) {
        if (battle == null) {
            return;
        }

        if (battle.status() != BattleStatus.IN_PROGRESS) {
            canvas.setColor(new Color(247, 202, 105));
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            drawCentered(canvas, "Press ENTER to return to the map", VIEW_WIDTH / 2, 566);
            return;
        }

        List<Move> moves = battle.player().activeCreature().moves();
        for (int index = 0; index < Math.min(moveButtons.length, moves.size()); index++) {
            int x = 116 + index * 374;
            Rectangle bounds = moveButtons[index];
            bounds.setBounds(x, 530, 350, 78);
            Move move = moves.get(index);

            canvas.setColor(index == 0 ? new Color(232, 219, 182) : new Color(167, 215, 151));
            canvas.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 18, 18);
            canvas.setColor(INK);
            canvas.setStroke(new BasicStroke(2f));
            canvas.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 18, 18);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
            canvas.drawString((index + 1) + "  " + move.name(), x + 18, 559);
            canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            canvas.drawString(move.type() + "  |  power " + move.power(), x + 44, 585);
        }
    }

    private void drawCentered(Graphics2D canvas, String text, int centerX, int baselineY) {
        int width = canvas.getFontMetrics().stringWidth(text);
        canvas.drawString(text, centerX - width / 2, baselineY);
    }

    private long elapsed() {
        return System.currentTimeMillis() - animationEpoch;
    }
}

