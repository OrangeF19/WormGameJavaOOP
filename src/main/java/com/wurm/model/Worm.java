package com.wurm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A worm growing along its lane. Segments are stored from back to front: the
 * newest segment (added behind the previous block) is the first element, and
 * the oldest segment (closest to the head) is the last. The head position
 * equals the sum of all segment lengths.
 */
public class Worm {
    private final List<WormSegment> segments = new ArrayList<>();

    /**
     * Current head position: sum of all segment lengths. Starts at 0.
     */
    public int getHeadPosition() {
        int total = 0;
        for (WormSegment segment : segments) {
            total += segment.getLength();
        }
        return total;
    }

    /**
     * Adds a segment behind the previous blocks and pushes the head forward by
     * its length.
     */
    public void addSegment(WormSegment segment) {
        segments.add(0, Objects.requireNonNull(segment, "segment must not be null"));
    }

    public List<WormSegment> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    public int getSegmentCount() {
        return segments.size();
    }

    public boolean hasSegments() {
        return !segments.isEmpty();
    }

    /**
     * The most recently added segment (the block at the back), or null if the
     * worm has no segments yet.
     */
    public WormSegment getNewestSegment() {
        return segments.isEmpty() ? null : segments.get(0);
    }

    @Override
    public String toString() {
        return "Worm at " + getHeadPosition() + " with " + segments.size() + " segments";
    }
}
