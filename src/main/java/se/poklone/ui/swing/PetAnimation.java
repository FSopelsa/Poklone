package se.poklone.ui.swing;

import java.util.Arrays;

enum PetAnimation {
    IDLE(0, 280, 110, 110, 140, 140, 320),
    RUNNING_RIGHT(1, 120, 120, 120, 120, 120, 120, 120, 220),
    RUNNING_LEFT(2, 120, 120, 120, 120, 120, 120, 120, 220),
    WAVING(3, 140, 140, 140, 280),
    JUMPING(4, 140, 140, 140, 140, 280),
    FAILED(5, 140, 140, 140, 140, 140, 140, 140, 240),
    WAITING(6, 150, 150, 150, 150, 150, 260),
    WORKING(7, 120, 120, 120, 120, 120, 220),
    REVIEW(8, 150, 150, 150, 150, 150, 280);

    private final int row;
    private final int[] frameDurations;
    private final int cycleDuration;

    PetAnimation(int row, int... frameDurations) {
        this.row = row;
        this.frameDurations = frameDurations;
        this.cycleDuration = Arrays.stream(frameDurations).sum();
    }

    int row() {
        return row;
    }

    int frameCount() {
        return frameDurations.length;
    }

    int frameAt(long elapsedMilliseconds) {
        long timeInCycle = Math.floorMod(elapsedMilliseconds, cycleDuration);
        int accumulated = 0;

        for (int frame = 0; frame < frameDurations.length; frame++) {
            accumulated += frameDurations[frame];
            if (timeInCycle < accumulated) {
                return frame;
            }
        }

        return frameDurations.length - 1;
    }
}
