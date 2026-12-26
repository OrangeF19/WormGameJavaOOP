package com.wurm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable description of one roll of the color die, used by views and for
 * history. A roll can end the game either because a worm reached the finish
 * line or because the supply became exhausted (then the farthest worm(s) win;
 * {@link #isSupplyExhausted()} is true).
 */
public class TurnResult {
    private final Player player;
    private final WormColor rolledColor;
    private final WormSegment segment;
    private final int fromPosition;
    private final int toPosition;
    private final List<Integer> resolvedWindowIndices;
    private final List<BetResult> betResults;
    private final List<Player> winners;
    private final boolean supplyExhausted;

    public TurnResult(Player player, WormColor rolledColor, WormSegment segment,
                      int fromPosition, int toPosition,
                      List<Integer> resolvedWindowIndices, List<BetResult> betResults,
                      List<Player> winners, boolean supplyExhausted) {
        this.player = Objects.requireNonNull(player, "player must not be null");
        if (fromPosition < 0 || toPosition < 0) {
            throw new IllegalArgumentException("positions must not be negative");
        }
        this.rolledColor = rolledColor;
        this.segment = segment;
        this.fromPosition = fromPosition;
        this.toPosition = toPosition;
        this.resolvedWindowIndices = Collections.unmodifiableList(
                new ArrayList<>(Objects.requireNonNull(resolvedWindowIndices)));
        this.betResults = Collections.unmodifiableList(
                new ArrayList<>(Objects.requireNonNull(betResults)));
        this.winners = Collections.unmodifiableList(
                new ArrayList<>(Objects.requireNonNull(winners)));
        this.supplyExhausted = supplyExhausted;
    }

    /**
     * Result for a turn that could not draw a segment because the whole supply
     * was already empty before the roll. The farthest worm(s) win immediately.
     */
    public static TurnResult exhaustedBeforeRoll(Player current, int position,
                                                 List<Player> winners) {
        return new TurnResult(current, null, null, position, position,
                List.of(), List.of(), winners, true);
    }

    public Player getPlayer() {
        return player;
    }

    /**
     * The color rolled on the die, or null if the supply was already exhausted
     * before a roll could happen.
     */
    public WormColor getRolledColor() {
        return rolledColor;
    }

    /**
     * The drawn segment, or null if the supply was already exhausted before a
     * roll could happen.
     */
    public WormSegment getSegment() {
        return segment;
    }

    public int getFromPosition() {
        return fromPosition;
    }

    public int getToPosition() {
        return toPosition;
    }

    public int getStepsMoved() {
        return toPosition - fromPosition;
    }

    public List<Integer> getResolvedWindowIndices() {
        return resolvedWindowIndices;
    }

    public List<BetResult> getBetResults() {
        return betResults;
    }

    public boolean isWin() {
        return !winners.isEmpty();
    }

    /**
     * First winner (convenience for single-winner games). Use
     * {@link #getWinners()} when ties are possible.
     */
    public Optional<Player> getWinner() {
        return winners.isEmpty() ? Optional.empty() : Optional.of(winners.get(0));
    }

    public List<Player> getWinners() {
        return winners;
    }

    /**
     * True when the game ended because all segment piles were empty and the
     * farthest worm(s) were declared winners.
     */
    public boolean isSupplyExhausted() {
        return supplyExhausted;
    }

    @Override
    public String toString() {
        if (segment == null) {
            return player.getName() + ": supply exhausted - farthest worm(s) win";
        }
        return player.getName() + " rolled " + rolledColor.getDisplayName()
                + " (" + segment.getLength() + "): head "
                + fromPosition + " -> " + toPosition
                + (isWin() ? " (WIN)" : "");
    }
}
