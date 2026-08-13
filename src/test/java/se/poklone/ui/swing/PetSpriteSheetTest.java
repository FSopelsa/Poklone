package se.poklone.ui.swing;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetSpriteSheetTest {

    @Test
    void singularityAtlasLoadsWithValidV2GeometryAndVisibleIdleArt() {
        PetSpriteSheet sheet = PetSpriteSheet.loadSingularity();

        assertEquals(1_536, sheet.width());
        assertEquals(2_288, sheet.height());

        BufferedImage idleFrame = sheet.frame(PetAnimation.IDLE, 0);
        assertEquals(PetSpriteSheet.CELL_WIDTH, idleFrame.getWidth());
        assertEquals(PetSpriteSheet.CELL_HEIGHT, idleFrame.getHeight());
        assertTrue(hasVisiblePixel(idleFrame));
    }

    private boolean hasVisiblePixel(BufferedImage image) {
        for (int y = 0; y < image.getHeight(); y += 4) {
            for (int x = 0; x < image.getWidth(); x += 4) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    return true;
                }
            }
        }
        return false;
    }
}
