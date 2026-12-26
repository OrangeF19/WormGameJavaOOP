package com.wurm.model;

import java.util.Objects;

/**
 * A colored block added to a worm. The length is part of the block itself and
 * comes from the {@link SegmentPool} supply, not from the color.
 */
public class WormSegment {
    private final WormColor color;
    private final int length;

    public WormSegment(WormColor color, int length) {
        this.color = Objects.requireNonNull(color, "color must not be null");
        if (length < 1) {
            throw new IllegalArgumentException("length must be at least 1: " + length);
        }
        this.length = length;
    }

    public WormColor getColor() {
        return color;
    }

    public int getLength() {
        return length;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WormSegment segment)) {
            return false;
        }
        return color == segment.color && length == segment.length;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, length);
    }

    @Override
    public String toString() {
        return color.getDisplayName() + " segment (" + length + ")";
    }
}
