package se.poklone.visual;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamePanelTest {

    @Test
    void mapAndBattleScenesRenderWithoutAWindow() throws IOException {
        ExplorationModel exploration = new ExplorationModel();
        GamePanel panel = new GamePanel(
                PetSpriteSheet.loadSingularity(),
                exploration,
                new Random(7)
        );
        panel.setSize(960, 640);

        BufferedImage mapImage = paint(panel);
        saveSnapshot(mapImage, "map.png");
        assertEquals(GamePanel.Scene.MAP, panel.scene());
        assertTrue(hasVisiblePixel(mapImage, 20, 20));

        for (int step = 0; step < 7; step++) {
            exploration.movePlayer(1, 0);
        }
        assertTrue(panel.startBattle());

        BufferedImage battleImage = paint(panel);
        saveSnapshot(battleImage, "battle.png");
        assertEquals(GamePanel.Scene.BATTLE, panel.scene());
        assertTrue(hasVisiblePixel(battleImage, 620, 180));
    }

    private BufferedImage paint(GamePanel panel) {
        BufferedImage image = new BufferedImage(960, 640, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        return image;
    }

    private boolean hasVisiblePixel(BufferedImage image, int x, int y) {
        return (image.getRGB(x, y) >>> 24) != 0;
    }

    private void saveSnapshot(BufferedImage image, String fileName) throws IOException {
        Path outputDirectory = Path.of("target", "visual-smoke");
        Files.createDirectories(outputDirectory);
        ImageIO.write(image, "png", outputDirectory.resolve(fileName).toFile());
    }
}
