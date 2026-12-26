package com.wurm.model;

import java.util.Objects;
import java.util.Optional;

/**
 * A bet placed by a player on which worm will be the first to reach a viewing
 * window.
 */
public class Bet {
    private final Player bettor;
    private final BetToken token;
    private final Player target;
    private final int windowIndex;
    private final int windowPosition;

    private boolean resolved;
    private Player actualFirst;
    private boolean correct;

    public Bet(Player bettor, BetToken token, Player target,
               int windowIndex, int windowPosition) {
        this.bettor = Objects.requireNonNull(bettor, "bettor must not be null");
        this.token = Objects.requireNonNull(token, "token must not be null");
        this.target = Objects.requireNonNull(target, "target must not be null");
        if (windowIndex < 0) {
            throw new IllegalArgumentException("windowIndex must not be negative: " + windowIndex);
        }
        if (windowPosition < 1) {
            throw new IllegalArgumentException("windowPosition must be at least 1: " + windowPosition);
        }
        this.windowIndex = windowIndex;
        this.windowPosition = windowPosition;
    }

    public Player getBettor() {
        return bettor;
    }

    public BetToken getToken() {
        return token;
    }

    public Player getTarget() {
        return target;
    }

    public int getWindowIndex() {
        return windowIndex;
    }

    public int getWindowPosition() {
        return windowPosition;
    }

    public boolean isResolved() {
        return resolved;
    }

    public Optional<Player> getActualFirst() {
        return Optional.ofNullable(actualFirst);
    }

    public boolean isCorrect() {
        return resolved && correct;
    }

    /**
     * Resolves this bet with the worm that reached the window first.
     */
    void resolve(Player firstPlayer) {
        if (resolved) {
            throw new IllegalStateException("Bet has already been resolved");
        }
        this.actualFirst = Objects.requireNonNull(firstPlayer, "firstPlayer must not be null");
        this.correct = target.equals(firstPlayer);
        this.resolved = true;
    }
}
