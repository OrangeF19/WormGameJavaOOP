package com.wurm.model;

/**
 * Betting tokens each player starts with. Each token is tied to one viewing
 * window (checkpoint) of the track and defines the special white reward block
 * awarded when the bet is correct.
 */
public enum BetToken {
    DAISY("Daisy", 0, SegmentPattern.DAISY, 1),
    STRAWBERRY("Strawberry", 1, SegmentPattern.STRAWBERRY, 2);

    private final String displayName;
    private final int windowIndex;
    private final SegmentPattern rewardPattern;
    private final int rewardLength;

    BetToken(String displayName, int windowIndex, SegmentPattern rewardPattern, int rewardLength) {
        this.displayName = displayName;
        this.windowIndex = windowIndex;
        this.rewardPattern = rewardPattern;
        this.rewardLength = rewardLength;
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

    /**
     * White pattern block awarded to a correct bettor.
     */
    public SegmentPattern getRewardPattern() {
        return rewardPattern;
    }

    /**
     * Length of the reward block (Daisy 1, Strawberry 2).
     */
    public int getRewardLength() {
        return rewardLength;
    }
}
