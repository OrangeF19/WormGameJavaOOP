package com.wurm.model;

import java.util.Objects;

/**
 * Immutable outcome of resolving one bet at a viewing window.
 */
public class BetResult {
    private final Player bettor;
    private final BetToken token;
    private final Player predicted;
    private final Player actualFirst;
    private final boolean correct;
    private final int windowPosition;
    private final WormSegment rewardSegment;

    public BetResult(Player bettor, BetToken token, Player predicted,
                     Player actualFirst, boolean correct, int windowPosition,
                     WormSegment rewardSegment) {
        this.bettor = Objects.requireNonNull(bettor, "bettor must not be null");
        this.token = Objects.requireNonNull(token, "token must not be null");
        this.predicted = Objects.requireNonNull(predicted, "predicted must not be null");
        this.actualFirst = Objects.requireNonNull(actualFirst, "actualFirst must not be null");
        this.correct = correct;
        this.windowPosition = windowPosition;
        this.rewardSegment = rewardSegment;
    }

    public Player getBettor() {
        return bettor;
    }

    public BetToken getToken() {
        return token;
    }

    public Player getPredicted() {
        return predicted;
    }

    public Player getActualFirst() {
        return actualFirst;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getWindowPosition() {
        return windowPosition;
    }

    /**
     * Special white block awarded to the bettor for a correct bet, or null if
     * the bet was wrong.
     */
    public WormSegment getRewardSegment() {
        return rewardSegment;
    }

    @Override
    public String toString() {
        return bettor.getName() + "'s " + token.getDisplayName() + " bet on "
                + predicted.getName() + (correct ? " CORRECT" : " MISSED");
    }
}
