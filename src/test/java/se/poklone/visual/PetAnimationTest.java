package se.poklone.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PetAnimationTest {

    @Test
    void idleAnimationUsesItsDeclaredFrameTimingsAndLoops() {
        assertEquals(0, PetAnimation.IDLE.frameAt(0));
        assertEquals(0, PetAnimation.IDLE.frameAt(279));
        assertEquals(1, PetAnimation.IDLE.frameAt(280));
        assertEquals(5, PetAnimation.IDLE.frameAt(799));
        assertEquals(0, PetAnimation.IDLE.frameAt(1_100));
    }
}

