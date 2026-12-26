package com.wurm.model;

/**
 * Visual pattern of a worm segment. Normal segments from the color piles use
 * {@link #NONE}; special reward blocks from winning bets are white blocks with
 * a {@link #DAISY} or {@link #STRAWBERRY} pattern.
 */
public enum SegmentPattern {
    NONE("", ' '),
    DAISY("Daisy", 'D'),
    STRAWBERRY("Strawberry", 'S');

    private final String displayName;
    private final char symbol;

    SegmentPattern(String displayName, char symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public char getSymbol() {
        return symbol;
    }
}
