package com.wurm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * The finite supply of worm segment blocks, kept as one shuffled pile per
 * color. By default each color's pile gets a random size of 4-10 blocks and
 * each block a random length of 1-6, so both count and length distribution
 * vary per game. A custom distribution can be supplied for tests/configuration.
 */
public class SegmentPool {
    public static final int MIN_SEGMENTS_PER_COLOR = 4;
    public static final int MAX_SEGMENTS_PER_COLOR = 10;
    public static final int MIN_SEGMENT_LENGTH = 1;
    public static final int MAX_SEGMENT_LENGTH = 6;

    private final Map<WormColor, List<WormSegment>> piles = new EnumMap<>(WormColor.class);
    private final Random random;

    public SegmentPool() {
        this(new Random());
    }

    public SegmentPool(long seed) {
        this(new Random(seed));
    }

    public SegmentPool(Random random) {
        this(randomDistribution(Objects.requireNonNull(random, "random must not be null")), random);
    }

    /**
     * Creates a pool for a game with the given number of players and track
     * length. After generating the random piles, guarantees that the sum of
     * all segment lengths is at least {@code playerCount * (trackLength - 1) + 1}
     * by adding random segments until the threshold is met, then shuffles each
     * pile.
     */
    public SegmentPool(int playerCount, int trackLength) {
        this(playerCount, trackLength, new Random());
    }

    public SegmentPool(int playerCount, int trackLength, long seed) {
        this(playerCount, trackLength, new Random(seed));
    }

    public SegmentPool(int playerCount, int trackLength, Random random) {
        Objects.requireNonNull(random, "random must not be null");
        if (playerCount < 1) {
            throw new IllegalArgumentException("playerCount must be at least 1: " + playerCount);
        }
        if (trackLength < 1) {
            throw new IllegalArgumentException("trackLength must be at least 1: " + trackLength);
        }
        this.random = random;
        populatePiles(randomDistribution(random));

        int minimumTotal = playerCount * (trackLength - 1) + 1;
        int totalLength = getRemainingLength();
        while (totalLength < minimumTotal) {
            WormColor color = WormColor.values()[random.nextInt(WormColor.values().length)];
            int length = MIN_SEGMENT_LENGTH
                    + random.nextInt(MAX_SEGMENT_LENGTH - MIN_SEGMENT_LENGTH + 1);
            piles.get(color).add(new WormSegment(color, length));
            totalLength += length;
        }
        shufflePiles();
    }

    /**
     * Creates a pool from a distribution of segment lengths per color. Every
     * entry in a color's list becomes one segment of that color with the given
     * length. Colors missing from the map start with an empty pile.
     */
    public SegmentPool(Map<WormColor, List<Integer>> distribution, Random random) {
        Objects.requireNonNull(distribution, "distribution must not be null");
        this.random = Objects.requireNonNull(random, "random must not be null");
        populatePiles(distribution);
        shufflePiles();
    }

    private void populatePiles(Map<WormColor, List<Integer>> distribution) {
        for (WormColor color : WormColor.values()) {
            List<Integer> lengths = distribution.get(color);
            List<WormSegment> pile = new ArrayList<>();
            if (lengths != null) {
                for (Integer length : lengths) {
                    if (length == null || length < 1) {
                        throw new IllegalArgumentException(
                                "Segment length must be at least 1: " + length);
                    }
                    pile.add(new WormSegment(color, length));
                }
            }
            piles.put(color, pile);
        }
    }

    private void shufflePiles() {
        for (List<WormSegment> pile : piles.values()) {
            Collections.shuffle(pile, random);
        }
    }

    /**
     * Builds a random distribution: each color gets between
     * {@value #MIN_SEGMENTS_PER_COLOR} and {@value #MAX_SEGMENTS_PER_COLOR}
     * blocks, each with a length between {@value #MIN_SEGMENT_LENGTH} and
     * {@value #MAX_SEGMENT_LENGTH}.
     */
    public static Map<WormColor, List<Integer>> randomDistribution(Random random) {
        Objects.requireNonNull(random, "random must not be null");
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        for (WormColor color : WormColor.values()) {
            int count = MIN_SEGMENTS_PER_COLOR
                    + random.nextInt(MAX_SEGMENTS_PER_COLOR - MIN_SEGMENTS_PER_COLOR + 1);
            List<Integer> lengths = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                lengths.add(MIN_SEGMENT_LENGTH
                        + random.nextInt(MAX_SEGMENT_LENGTH - MIN_SEGMENT_LENGTH + 1));
            }
            distribution.put(color, lengths);
        }
        return distribution;
    }

    /**
     * Removes and returns a random block from the given color's pile, or an
     * empty Optional if that color is exhausted.
     */
    public Optional<WormSegment> drawRandomSegment(WormColor color) {
        Objects.requireNonNull(color, "color must not be null");
        List<WormSegment> pile = piles.get(color);
        if (pile == null || pile.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(pile.remove(random.nextInt(pile.size())));
    }

    /**
     * Number of blocks of the given color still left in the supply.
     */
    public int getAvailableCount(WormColor color) {
        Objects.requireNonNull(color, "color must not be null");
        List<WormSegment> pile = piles.get(color);
        return pile == null ? 0 : pile.size();
    }

    public int getRemainingTotal() {
        int total = 0;
        for (List<WormSegment> pile : piles.values()) {
            total += pile.size();
        }
        return total;
    }

    /**
     * Sum of the lengths of all remaining blocks in the supply.
     */
    public int getRemainingLength() {
        int total = 0;
        for (List<WormSegment> pile : piles.values()) {
            for (WormSegment segment : pile) {
                total += segment.getLength();
            }
        }
        return total;
    }

    public boolean isExhausted() {
        return getRemainingTotal() == 0;
    }
}
