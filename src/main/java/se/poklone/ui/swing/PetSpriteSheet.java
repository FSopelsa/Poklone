package se.poklone.ui.swing;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

final class PetSpriteSheet {

    static final int CELL_WIDTH = 192;
    static final int CELL_HEIGHT = 208;
    static final int COLUMNS = 8;
    static final int ROWS = 11;
    private static final String SINGULARITY_RESOURCE =
            "/assets/pets/singularity/spritesheet.png";

    private final BufferedImage atlas;

    private PetSpriteSheet(BufferedImage atlas) {
        int expectedWidth = CELL_WIDTH * COLUMNS;
        int expectedHeight = CELL_HEIGHT * ROWS;
        if (atlas.getWidth() != expectedWidth || atlas.getHeight() != expectedHeight) {
            throw new IllegalArgumentException(
                    "Expected a " + expectedWidth + "x" + expectedHeight + " v2 pet atlas, but got "
                            + atlas.getWidth() + "x" + atlas.getHeight()
            );
        }
        this.atlas = atlas;
    }

    static PetSpriteSheet loadSingularity() {
        return load(SINGULARITY_RESOURCE);
    }

    static PetSpriteSheet load(String resourcePath) {
        try (InputStream input = PetSpriteSheet.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalArgumentException("Missing pet sprite resource: " + resourcePath);
            }

            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IllegalArgumentException("Unsupported pet sprite resource: " + resourcePath);
            }
            return new PetSpriteSheet(image);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load pet sprite resource: " + resourcePath, exception);
        }
    }

    int width() {
        return atlas.getWidth();
    }

    int height() {
        return atlas.getHeight();
    }

    BufferedImage frame(PetAnimation animation, int frameIndex) {
        if (frameIndex < 0 || frameIndex >= animation.frameCount()) {
            throw new IllegalArgumentException("Frame index is outside the " + animation + " animation");
        }

        return atlas.getSubimage(
                frameIndex * CELL_WIDTH,
                animation.row() * CELL_HEIGHT,
                CELL_WIDTH,
                CELL_HEIGHT
        );
    }

    void drawContained(
            Graphics2D graphics,
            PetAnimation animation,
            long elapsedMilliseconds,
            int x,
            int y,
            int width,
            int height
    ) {
        double scale = Math.min(width / (double) CELL_WIDTH, height / (double) CELL_HEIGHT);
        int drawWidth = Math.max(1, (int) Math.round(CELL_WIDTH * scale));
        int drawHeight = Math.max(1, (int) Math.round(CELL_HEIGHT * scale));
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + height - drawHeight;

        Graphics2D imageGraphics = (Graphics2D) graphics.create();
        try {
            imageGraphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );
            imageGraphics.drawImage(
                    frame(animation, animation.frameAt(elapsedMilliseconds)),
                    drawX,
                    drawY,
                    drawWidth,
                    drawHeight,
                    null
            );
        } finally {
            imageGraphics.dispose();
        }
    }
}
