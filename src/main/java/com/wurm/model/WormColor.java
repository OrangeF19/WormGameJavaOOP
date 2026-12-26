package com.wurm.model;

/**
 * The six colors on the color die. A color no longer has a fixed segment
 * length; lengths live on {@link WormSegment} instances supplied by a
 * {@link SegmentPool}.
 */
public enum WormColor {
    BLUE("Blue", 'B'),
    YELLOW("Yellow", 'Y'),
    RED("Red", 'R'),
    GREEN("Green", 'G'),
    ORANGE("Orange", 'O'),
    PURPLE("Purple", 'P');

    private final String displayName;
    private final char symbol;

    WormColor(String displayName, char symbol) {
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
