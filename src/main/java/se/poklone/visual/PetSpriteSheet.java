package se.poklone.visual;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public final class PetSpriteSheet {

    public static final int CELL_WIDTH = 192;
    public static final int CELL_HEIGHT = 208;
    public static final int COLUMNS = 8;
    public static final int ROWS = 11;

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

    public static PetSpriteSheet load(String resourcePath) {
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

    public static PetSpriteSheet loadSingularity() {
        return load("/assets/pets/singularity/spritesheet.png");
    }

    public int width() {
        return atlas.getWidth();
    }

    public int height() {
        return atlas.getHeight();
    }

    public BufferedImage frame(PetAnimation animation, int frameIndex) {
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

    public void draw(
            Graphics2D graphics,
            PetAnimation animation,
            long elapsedMilliseconds,
            int x,
            int y,
            int width,
            int height
    ) {
        int frameIndex = animation.frameAt(elapsedMilliseconds);
        Graphics2D imageGraphics = (Graphics2D) graphics.create();
        imageGraphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );
        imageGraphics.drawImage(frame(animation, frameIndex), x, y, width, height, null);
        imageGraphics.dispose();
    }
}
