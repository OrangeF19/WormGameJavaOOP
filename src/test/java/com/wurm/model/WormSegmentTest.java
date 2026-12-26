package com.wurm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void normalSegmentHasNoPatternAndColorSymbol() {
        WormSegment segment = new WormSegment(WormColor.BLUE, 1);
        assertEquals(SegmentPattern.NONE, segment.getPattern());
        assertFalse(segment.isSpecial());
        assertEquals(WormColor.BLUE, segment.getColor());
        assertEquals('B', segment.getSymbol());
    }

    @Test
    void specialSegmentsAreWhitePatternBlocksWithoutColor() {
        WormSegment daisy = WormSegment.special(SegmentPattern.DAISY, 1);
        assertEquals(SegmentPattern.DAISY, daisy.getPattern());
        assertTrue(daisy.isSpecial());
        assertEquals(1, daisy.getLength());
        assertNull(daisy.getColor());
        assertEquals('D', daisy.getSymbol());

        WormSegment strawberry = WormSegment.special(SegmentPattern.STRAWBERRY, 2);
        assertEquals(SegmentPattern.STRAWBERRY, strawberry.getPattern());
        assertTrue(strawberry.isSpecial());
        assertEquals(2, strawberry.getLength());
        assertNull(strawberry.getColor());
        assertEquals('S', strawberry.getSymbol());
        assertNotEquals(daisy, strawberry);
    }

    @Test
    void specialSegmentValidation() {
        assertThrows(NullPointerException.class, () -> WormSegment.special(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> WormSegment.special(SegmentPattern.NONE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> WormSegment.special(SegmentPattern.DAISY, 0));
    }
}
