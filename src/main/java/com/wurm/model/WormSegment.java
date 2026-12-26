package com.wurm.model;

import java.util.Objects;

/**
 * A block added to a worm. Normal blocks come from the {@link SegmentPool}
 * supply and have a {@link WormColor}; special reward blocks won through
 * betting are white blocks with a {@link SegmentPattern} (Daisy or
 * Strawberry) and no die color.
 */
public class WormSegment {
    private final WormColor color;
    private final int length;
    private final SegmentPattern pattern;

    /**
     * Creates a normal colored block.
     */
    public WormSegment(WormColor color, int length) {
        this(Objects.requireNonNull(color, "color must not be null"), length, SegmentPattern.NONE);
    }

    private WormSegment(WormColor color, int length, SegmentPattern pattern) {
        this.pattern = Objects.requireNonNull(pattern, "pattern must not be null");
        if (pattern == SegmentPattern.NONE && color == null) {
            throw new NullPointerException("color must not be null for a normal segment");
        }
        if (length < 1) {
            throw new IllegalArgumentException("length must be at least 1: " + length);
        }
        this.color = color;
        this.length = length;
    }

    /**
     * Creates a special white reward block with the given pattern and length.
     */
    public static WormSegment special(SegmentPattern pattern, int length) {
        Objects.requireNonNull(pattern, "pattern must not be null");
        if (pattern == SegmentPattern.NONE) {
            throw new IllegalArgumentException("A special segment needs a non-NONE pattern");
        }
        return new WormSegment(null, length, pattern);
    }

    /**
     * Die color of a normal block, or null for a special reward block.
     */
    public WormColor getColor() {
        return color;
    }

    public int getLength() {
        return length;
    }

    public SegmentPattern getPattern() {
        return pattern;
    }

    public boolean isSpecial() {
        return pattern != SegmentPattern.NONE;
    }

    /**
     * Short symbol used by the console view (B/Y/R/G/O/P or D/S).
     */
    public char getSymbol() {
        return isSpecial() ? pattern.getSymbol() : color.getSymbol();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WormSegment segment)) {
            return false;
        }
        return color == segment.color && length == segment.length && pattern == segment.pattern;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, length, pattern);
    }

    @Override
    public String toString() {
        if (isSpecial()) {
            return "White " + pattern.getDisplayName() + " block (" + length + ")";
        }
        return color.getDisplayName() + " segment (" + length + ")";
    }
}
