package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorDieTest {

    @Test
    void defaultDieHasAllSixColors() {
        ColorDie die = new ColorDie(42L);
        List<WormColor> faces = die.getFaces();
        assertEquals(6, faces.size());
        for (WormColor color : WormColor.values()) {
            assertEquals(1, faces.stream().filter(f -> f == color).count());
        }
    }

    @Test
    void rollAlwaysReturnsOneOfTheFaces() {
        ColorDie die = new ColorDie(123L);
        for (int i = 0; i < 200; i++) {
            assertTrue(die.getFaces().contains(die.roll()));
        }
    }

    @Test
    void rollUsesTheRandomIndex() {
        Random alwaysZero = new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
        ColorDie die = new ColorDie(List.of(WormColor.PURPLE, WormColor.BLUE), alwaysZero);
        assertEquals(WormColor.PURPLE, die.roll());
    }

    @Test
    void invalidDieArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ColorDie(List.of(), new Random()));
        assertThrows(IllegalArgumentException.class,
                () -> new ColorDie(Arrays.asList(WormColor.BLUE, null), new Random()));
        assertThrows(NullPointerException.class,
                () -> new ColorDie(List.of(WormColor.BLUE), null));
        assertThrows(NullPointerException.class,
                () -> new ColorDie(null, new Random()));
    }
}
