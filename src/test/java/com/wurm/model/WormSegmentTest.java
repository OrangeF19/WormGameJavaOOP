package com.wurm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WormSegmentTest {

    @Test
    void segmentStoresColorAndExplicitLength() {
        WormSegment segment = new WormSegment(WormColor.BLUE, 4);
        assertEquals(WormColor.BLUE, segment.getColor());
        assertEquals(4, segment.getLength());
    }

    @Test
    void sameColorCanHaveDifferentLengths() {
        WormSegment shortBlue = new WormSegment(WormColor.BLUE, 1);
        WormSegment longBlue = new WormSegment(WormColor.BLUE, 5);
        assertEquals(1, shortBlue.getLength());
        assertEquals(5, longBlue.getLength());
        assertNotEquals(shortBlue, longBlue);
    }

    @Test
    void nullColorIsRejected() {
        assertThrows(NullPointerException.class, () -> new WormSegment(null, 1));
    }

    @Test
    void nonPositiveLengthIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WormSegment(WormColor.BLUE, 0));
        assertThrows(IllegalArgumentException.class, () -> new WormSegment(WormColor.BLUE, -2));
    }

    @Test
    void equalSegmentsAreEqual() {
        assertEquals(new WormSegment(WormColor.GREEN, 3), new WormSegment(WormColor.GREEN, 3));
        assertEquals(new WormSegment(WormColor.GREEN, 3).hashCode(),
                new WormSegment(WormColor.GREEN, 3).hashCode());
        assertNotEquals(new WormSegment(WormColor.GREEN, 3), new WormSegment(WormColor.RED, 3));
    }
}
