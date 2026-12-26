package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SegmentPoolTest {

    private static Map<WormColor, List<Integer>> distribution() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(1, 2, 3));
        return distribution;
    }

    @Test
    void defaultPoolPileSizesAreRandomBetweenFourAndTen() {
        for (long seed = 0; seed < 25; seed++) {
            SegmentPool pool = new SegmentPool(seed);
            for (WormColor color : WormColor.values()) {
                int count = pool.getAvailableCount(color);
                assertTrue(count >= SegmentPool.MIN_SEGMENTS_PER_COLOR
                                && count <= SegmentPool.MAX_SEGMENTS_PER_COLOR,
                        "seed " + seed + " color " + color + " count " + count);
            }
            assertFalse(pool.isExhausted());
        }
    }

    @Test
    void defaultPoolBlocksHaveRandomLengthsBetweenOneAndSix() {
        for (long seed = 0; seed < 10; seed++) {
            SegmentPool pool = new SegmentPool(seed);
            for (WormColor color : WormColor.values()) {
                int count = pool.getAvailableCount(color);
                for (int i = 0; i < count; i++) {
                    WormSegment segment = pool.drawRandomSegment(color).orElseThrow();
                    assertEquals(color, segment.getColor());
                    assertTrue(segment.getLength() >= SegmentPool.MIN_SEGMENT_LENGTH
                                    && segment.getLength() <= SegmentPool.MAX_SEGMENT_LENGTH,
                            "seed " + seed + " length " + segment.getLength());
                }
                assertTrue(pool.drawRandomSegment(color).isEmpty());
            }
            assertTrue(pool.isExhausted());
        }
    }

    @Test
    void randomDistributionContainsMixedLengths() {
        boolean sawMixedLengths = false;
        for (long seed = 0; seed < 20 && !sawMixedLengths; seed++) {
            Map<WormColor, List<Integer>> distribution =
                    SegmentPool.randomDistribution(new Random(seed));
            for (WormColor color : WormColor.values()) {
                List<Integer> lengths = distribution.get(color);
                assertTrue(lengths.size() >= SegmentPool.MIN_SEGMENTS_PER_COLOR
                        && lengths.size() <= SegmentPool.MAX_SEGMENTS_PER_COLOR);
                long distinct = lengths.stream().distinct().count();
                if (distinct > 1) {
                    sawMixedLengths = true;
                }
            }
        }
        assertTrue(sawMixedLengths, "Expected at least one color to have mixed block lengths");
    }

    @Test
    void randomDistributionVariesBetweenGames() {
        Map<WormColor, List<Integer>> first =
                SegmentPool.randomDistribution(new Random(1));
        Map<WormColor, List<Integer>> second =
                SegmentPool.randomDistribution(new Random(2));
        assertNotEquals(first, second);
    }

    @Test
    void randomDistributionRejectsNullRandom() {
        assertThrows(NullPointerException.class,
                () -> SegmentPool.randomDistribution(null));
    }

    @Test
    void minimumSupplyGuaranteesEnoughTotalLengthForGame() {
        int trackLength = 30;
        for (int players = 2; players <= 4; players++) {
            int minimum = players * (trackLength - 1) + 1;
            for (long seed = 0; seed < 20; seed++) {
                SegmentPool pool = new SegmentPool(players, trackLength, seed);
                assertTrue(pool.getRemainingLength() >= minimum,
                        "players=" + players + " seed=" + seed
                                + " length=" + pool.getRemainingLength());
                for (WormColor color : WormColor.values()) {
                    assertTrue(pool.getAvailableCount(color)
                            >= SegmentPool.MIN_SEGMENTS_PER_COLOR);
                }
            }
        }
    }

    @Test
    void minimumSupplyAddsRandomSegmentsUntilThresholdIsMet() {
        int players = 50;
        int trackLength = 30;
        int minimum = players * (trackLength - 1) + 1;
        SegmentPool pool = new SegmentPool(players, trackLength, 7L);

        assertTrue(pool.getRemainingLength() >= minimum);
        assertTrue(pool.getRemainingLength() <= minimum + SegmentPool.MAX_SEGMENT_LENGTH - 1);

        for (WormColor color : WormColor.values()) {
            int count = pool.getAvailableCount(color);
            for (int i = 0; i < count; i++) {
                WormSegment segment = pool.drawRandomSegment(color).orElseThrow();
                assertTrue(segment.getLength() >= SegmentPool.MIN_SEGMENT_LENGTH
                        && segment.getLength() <= SegmentPool.MAX_SEGMENT_LENGTH);
            }
        }
    }

    @Test
    void invalidPlayerCountOrTrackLengthIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(0, 30, new Random(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(2, 0, new Random(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(2, -5, new Random(1)));
        assertThrows(NullPointerException.class,
                () -> new SegmentPool(2, 30, null));
    }

    @Test
    void customDistributionIsUsedForEachColor() {
        Map<WormColor, List<Integer>> distribution = distribution();
        distribution.put(WormColor.RED, List.of(4, 6));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));

        assertEquals(3, pool.getAvailableCount(WormColor.BLUE));
        assertEquals(2, pool.getAvailableCount(WormColor.RED));
        assertEquals(0, pool.getAvailableCount(WormColor.GREEN));
        assertEquals(5, pool.getRemainingTotal());
    }

    @Test
    void drawRemovesSegmentsFromThePool() {
        SegmentPool pool = new SegmentPool(distribution(), new Random(1));

        List<Integer> drawnLengths = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Optional<WormSegment> drawn = pool.drawRandomSegment(WormColor.BLUE);
            assertTrue(drawn.isPresent());
            assertEquals(WormColor.BLUE, drawn.get().getColor());
            drawnLengths.add(drawn.get().getLength());
            assertEquals(2 - i, pool.getAvailableCount(WormColor.BLUE));
        }

        drawnLengths.sort(Integer::compareTo);
        assertEquals(List.of(1, 2, 3), drawnLengths);
        assertTrue(pool.drawRandomSegment(WormColor.BLUE).isEmpty());
        assertEquals(0, pool.getAvailableCount(WormColor.BLUE));
    }

    @Test
    void colorsMissingFromDistributionStartEmpty() {
        SegmentPool pool = new SegmentPool(distribution(), new Random(1));
        assertTrue(pool.drawRandomSegment(WormColor.PURPLE).isEmpty());
        assertEquals(0, pool.getAvailableCount(WormColor.PURPLE));
    }

    @Test
    void drawingAllSegmentsReturnsTheFullDistribution() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.GREEN, List.of(1, 2, 3, 4, 5, 6, 7, 8));
        SegmentPool pool = new SegmentPool(distribution, new Random(99));

        List<Integer> drawn = new ArrayList<>();
        Optional<WormSegment> next;
        while ((next = pool.drawRandomSegment(WormColor.GREEN)).isPresent()) {
            drawn.add(next.get().getLength());
        }
        drawn.sort(Integer::compareTo);
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8), drawn);
        assertTrue(pool.isExhausted());
    }

    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> new SegmentPool(null, new Random()));
        assertThrows(NullPointerException.class,
                () -> new SegmentPool(distribution(), null));

        Map<WormColor, List<Integer>> zeroLength = new EnumMap<>(WormColor.class);
        zeroLength.put(WormColor.BLUE, List.of(0));
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(zeroLength, new Random()));

        Map<WormColor, List<Integer>> negativeLength = new EnumMap<>(WormColor.class);
        negativeLength.put(WormColor.BLUE, List.of(-1));
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(negativeLength, new Random()));

        Map<WormColor, List<Integer>> nullLength = new EnumMap<>(WormColor.class);
        List<Integer> withNull = new ArrayList<>();
        withNull.add(null);
        nullLength.put(WormColor.BLUE, withNull);
        assertThrows(IllegalArgumentException.class,
                () -> new SegmentPool(nullLength, new Random()));
    }

    @Test
    void nullColorArgumentsAreRejected() {
        SegmentPool pool = new SegmentPool(1L);
        assertThrows(NullPointerException.class, () -> pool.drawRandomSegment(null));
        assertThrows(NullPointerException.class, () -> pool.getAvailableCount(null));
    }
}
