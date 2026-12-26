package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackTest {

    @Test
    void defaultTrackHasFinishAtThirtyAndWindowsAtTenAndTwenty() {
        Track track = new Track();
        assertEquals(30, track.getFinishLine());
        assertEquals(List.of(10, 20), track.getWindowPositions());
        assertEquals(2, track.getWindowCount());
        assertEquals(10, track.getWindowPosition(0));
        assertEquals(20, track.getWindowPosition(1));
    }

    @Test
    void customTrackKeepsItsConfiguration() {
        Track track = new Track(12, List.of(4, 8));
        assertEquals(12, track.getFinishLine());
        assertEquals(List.of(4, 8), track.getWindowPositions());
    }

    @Test
    void emptyWindowListIsAllowed() {
        Track track = new Track(5, List.of());
        assertEquals(0, track.getWindowCount());
        assertTrue(track.getWindowPositions().isEmpty());
    }

    @Test
    void invalidFinishLineIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Track(0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Track(-3, List.of()));
    }

    @Test
    void invalidWindowPositionsAreRejected() {
        assertThrows(NullPointerException.class, () -> new Track(30, null));
        assertThrows(IllegalArgumentException.class, () -> new Track(30, List.of(0)));
        assertThrows(IllegalArgumentException.class, () -> new Track(30, List.of(30)));
        assertThrows(IllegalArgumentException.class, () -> new Track(30, List.of(35)));
        assertThrows(IllegalArgumentException.class, () -> new Track(30, List.of(20, 10)));
        assertThrows(IllegalArgumentException.class, () -> new Track(30, List.of(10, 10)));
    }

    @Test
    void windowIsReachedAtOrBeyondPosition() {
        Track track = new Track(30, List.of(10, 20));
        assertFalse(track.isWindowReached(0, 9));
        assertTrue(track.isWindowReached(0, 10));
        assertTrue(track.isWindowReached(0, 11));
        assertFalse(track.isWindowReached(1, 19));
        assertTrue(track.isWindowReached(1, 20));
    }

    @Test
    void finishIsReachedAtOrBeyondFinishLine() {
        Track track = new Track(10, List.of());
        assertFalse(track.isFinishReached(9));
        assertTrue(track.isFinishReached(10));
        assertTrue(track.isFinishReached(12));
    }

    @Test
    void clampKeepsPositionsInRange() {
        Track track = new Track(10, List.of());
        assertEquals(0, track.clamp(-5));
        assertEquals(4, track.clamp(4));
        assertEquals(10, track.clamp(10));
        assertEquals(10, track.clamp(25));
    }
}
