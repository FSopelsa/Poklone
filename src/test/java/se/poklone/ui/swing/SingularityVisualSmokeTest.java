package se.poklone.ui.swing;

import org.junit.jupiter.api.Test;
import se.poklone.application.GameContent;
import se.poklone.application.GameSession;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SingularityVisualSmokeTest {

    @Test
    void currentWorldAndBattlePanelsRenderToSnapshots() throws Exception {
        Path outputDirectory = Path.of("target", "visual-smoke");
        Files.createDirectories(outputDirectory);

        BufferedImage world = renderWorld();
        BufferedImage battle = renderBattle();

        Path worldPath = outputDirectory.resolve("latest-world.png");
        Path battlePath = outputDirectory.resolve("latest-battle.png");
        ImageIO.write(world, "png", worldPath.toFile());
        ImageIO.write(battle, "png", battlePath.toFile());

        assertTrue(Files.size(worldPath) > 10_000);
        assertTrue(Files.size(battlePath) > 10_000);
    }

    private BufferedImage renderWorld() throws Exception {
        AtomicReference<WorldPanel> reference = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> reference.set(new WorldPanel(
                GameSession.createDefault(),
                () -> { },
                AudioPlayer.silent()
        )));
        WorldPanel panel = reference.get();
        panel.setSize(920, 740);
        layoutRecursively(panel);
        return paint(panel, 920, 740);
    }

    private BufferedImage renderBattle() throws Exception {
        AtomicReference<BattlePanel> reference = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> reference.set(new BattlePanel(
                () -> GameContent.createBattle(new Random(7))
        )));
        BattlePanel panel = reference.get();
        panel.setSize(920, 740);
        layoutRecursively(panel);
        return paint(panel, 920, 740);
    }

    private BufferedImage paint(JComponent component, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        component.paint(graphics);
        graphics.dispose();
        return image;
    }

    private void layoutRecursively(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                layoutRecursively(nested);
            }
        }
    }
}
