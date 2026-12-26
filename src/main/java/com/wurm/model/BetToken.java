package com.wurm.model;

/**
 * Betting tokens each player starts with. Each token is tied to one viewing
 * window (checkpoint) of the track.
 */
public enum BetToken {
    DAISY("Daisy", 0),
    STRAWBERRY("Strawberry", 1);

    private final String displayName;
    private final int windowIndex;

    BetToken(String displayName, int windowIndex) {
        this.displayName = displayName;
        this.windowIndex = windowIndex;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Index of the viewing window this token bets on.
     */
    public int getWindowIndex() {
        return windowIndex;
    }
}
