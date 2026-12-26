package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WormTest {

    @Test
    void newWormStartsAtZeroWithNoSegments() {
        Worm worm = new Worm();
        assertEquals(0, worm.getHeadPosition());
        assertEquals(0, worm.getSegmentCount());
        assertFalse(worm.hasSegments());
        assertTrue(worm.getSegments().isEmpty());
        assertNull(worm.getNewestSegment());
    }

    @Test
    void addingSegmentIncreasesHeadPositionByItsOwnLength() {
        Worm worm = new Worm();
        worm.addSegment(new WormSegment(WormColor.BLUE, 3));
        assertEquals(3, worm.getHeadPosition());
        worm.addSegment(new WormSegment(WormColor.PURPLE, 2));
        assertEquals(5, worm.getHeadPosition());
        assertEquals(2, worm.getSegmentCount());
        assertTrue(worm.hasSegments());
    }

    @Test
    void headPositionUsesSegmentLengthsNotColors() {
        Worm worm = new Worm();
        // BLUE would be length 1 in the default pool, but this segment is 4.
        worm.addSegment(new WormSegment(WormColor.BLUE, 4));
        worm.addSegment(new WormSegment(WormColor.BLUE, 2));
        assertEquals(6, worm.getHeadPosition());
    }

    @Test
    void newSegmentsAreAddedBehindPreviousBlocks() {
        Worm worm = new Worm();
        WormSegment first = new WormSegment(WormColor.YELLOW, 2);
        WormSegment second = new WormSegment(WormColor.RED, 5);
        worm.addSegment(first);
        worm.addSegment(second);

        List<WormSegment> segments = worm.getSegments();
        assertEquals(2, segments.size());
        assertSame(second, segments.get(0));
        assertSame(first, segments.get(1));
        assertSame(second, worm.getNewestSegment());
    }

    @Test
    void segmentListIsUnmodifiable() {
        Worm worm = new Worm();
        worm.addSegment(new WormSegment(WormColor.BLUE, 1));
        assertThrows(UnsupportedOperationException.class,
                () -> worm.getSegments().add(new WormSegment(WormColor.RED, 5)));
    }

    @Test
    void nullSegmentIsRejected() {
        Worm worm = new Worm();
        assertThrows(NullPointerException.class, () -> worm.addSegment(null));
        assertEquals(0, worm.getHeadPosition());
    }
}
