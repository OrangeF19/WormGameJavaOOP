package com.wurm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WormColorTest {

    @Test
    void sixColorsExistInOrder() {
        WormColor[] colors = WormColor.values();
        assertEquals(6, colors.length);
        assertEquals(WormColor.BLUE, colors[0]);
        assertEquals(WormColor.YELLOW, colors[1]);
        assertEquals(WormColor.RED, colors[2]);
        assertEquals(WormColor.GREEN, colors[3]);
        assertEquals(WormColor.ORANGE, colors[4]);
        assertEquals(WormColor.PURPLE, colors[5]);
    }

    @Test
    void displayNamesAndSymbolsArePresent() {
        assertEquals("Blue", WormColor.BLUE.getDisplayName());
        assertEquals('B', WormColor.BLUE.getSymbol());
        assertEquals("Yellow", WormColor.YELLOW.getDisplayName());
        assertEquals("Red", WormColor.RED.getDisplayName());
        assertEquals("Green", WormColor.GREEN.getDisplayName());
        assertEquals("Orange", WormColor.ORANGE.getDisplayName());
        assertEquals("Purple", WormColor.PURPLE.getDisplayName());
        assertEquals('P', WormColor.PURPLE.getSymbol());
    }
}
