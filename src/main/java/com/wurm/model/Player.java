package com.wurm.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * A player taking part in the game. A player has a name, owns one worm, starts
 * with one Daisy and one Strawberry betting token, and collects bonus points
 * for correct bets.
 */
public class Player {
    public static final int MAX_NAME_LENGTH = 20;

    private final String name;
    private final Worm worm;
    private final Set<BetToken> availableTokens = EnumSet.allOf(BetToken.class);
    private int bonusPoints;

    public Player(String name, Worm worm) {
        this.name = validateName(name);
        this.worm = Objects.requireNonNull(worm, "worm must not be null");
    }

    private static String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Player name must not be null");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Player name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    public String getName() {
        return name;
    }

    public Worm getWorm() {
        return worm;
    }

    public boolean hasToken(BetToken token) {
        Objects.requireNonNull(token, "token must not be null");
        return availableTokens.contains(token);
    }

    public Set<BetToken> getAvailableTokens() {
        Set<BetToken> copy = availableTokens.isEmpty()
                ? EnumSet.noneOf(BetToken.class)
                : EnumSet.copyOf(availableTokens);
        return Collections.unmodifiableSet(copy);
    }

    /**
     * Marks a betting token as placed. Each token can only be placed once.
     */
    public void consumeToken(BetToken token) {
        Objects.requireNonNull(token, "token must not be null");
        if (!availableTokens.remove(token)) {
            throw new IllegalStateException(
                    getName() + " has already placed the " + token.getDisplayName() + " token");
        }
    }

    public int getBonusPoints() {
        return bonusPoints;
    }

    public void addBonusPoint() {
        bonusPoints++;
    }

    @Override
    public String toString() {
        return name + " (head at " + worm.getHeadPosition() + ")";
    }
}
